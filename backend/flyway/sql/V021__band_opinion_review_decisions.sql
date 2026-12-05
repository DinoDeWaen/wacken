-- TASK255 / ADR0030: explicit snapshot decisions, immutable batch receipts,
-- then activate the complete v2 policy. No old unconditional writer is restored.
CREATE FUNCTION wacken_private.decide_band_opinion_proposals_v2(p_operation_id uuid,p_items jsonb) RETURNS jsonb
LANGUAGE plpgsql SECURITY DEFINER SET search_path='' AS $function$
DECLARE actor uuid:=auth.uid(); item jsonb; prior public.band_opinion_operations%ROWTYPE;
    proposal public.band_opinion_proposals%ROWTYPE; opinion public.personal_band_ratings%ROWTYPE;
    assessment public.festival_after_ratings%ROWTYPE; locked_band text; payload jsonb;
    results jsonb:='[]'::jsonb; outcome jsonb; reason text; result jsonb; seen uuid[]:='{}'::uuid[]; target_proposal_id uuid;
BEGIN
    IF actor IS NULL OR NOT public.is_group_member('00000000-0000-0000-0000-000000000001') THEN
        RAISE EXCEPTION 'Sign in as a group member before deciding opinion changes.' USING ERRCODE='42501';
    END IF;
    IF (public.rating_model_capabilities_v2()->>'model_version')::integer<>2 THEN
        RAISE EXCEPTION 'Update the backend before deciding opinion changes.' USING ERRCODE='55000';
    END IF;
    IF p_operation_id IS NULL OR p_items IS NULL OR jsonb_typeof(p_items)<>'array' THEN
        RAISE EXCEPTION 'A review operation and reviewed list are required.' USING ERRCODE='22023';
    END IF;
    IF jsonb_array_length(p_items)<1 OR jsonb_array_length(p_items)>200 THEN
        RAISE EXCEPTION 'Choose between1 and200 reviewed opinion changes per batch.' USING ERRCODE='22023';
    END IF;
    FOR item IN SELECT value FROM jsonb_array_elements(p_items) LOOP
        IF jsonb_typeof(item)<>'object' THEN RAISE EXCEPTION 'Each reviewed change must be an object.' USING ERRCODE='22023'; END IF;
        IF NOT(item ?& ARRAY['proposal_id','expected_opinion_revision','assessment_revision','decision'])
            OR (SELECT count(*) FROM jsonb_object_keys(item))<>4
            OR jsonb_typeof(item->'proposal_id')<>'string'
            OR (item->>'proposal_id')!~'^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$'
            OR jsonb_typeof(item->'expected_opinion_revision')<>'number' OR (item->>'expected_opinion_revision')!~'^[0-9]+$'
            OR jsonb_typeof(item->'assessment_revision')<>'number' OR (item->>'assessment_revision')!~'^[0-9]+$'
            OR jsonb_typeof(item->'decision')<>'string' OR item->>'decision' NOT IN('ACCEPT','KEEP') THEN
            RAISE EXCEPTION 'Each change requires its exact proposal, reviewed revisions and Accept or Keep.' USING ERRCODE='22023';
        END IF;
        BEGIN
            PERFORM (item->>'expected_opinion_revision')::bigint;PERFORM (item->>'assessment_revision')::bigint;
        EXCEPTION WHEN numeric_value_out_of_range THEN RAISE EXCEPTION 'Reviewed revisions are out of range.' USING ERRCODE='22023'; END;
        target_proposal_id:=(item->>'proposal_id')::uuid;
        IF target_proposal_id=ANY(seen) THEN RAISE EXCEPTION 'A proposal can appear only once in a review batch.' USING ERRCODE='22023'; END IF;
        seen:=array_append(seen,target_proposal_id);
    END LOOP;
    payload:=jsonb_build_object('items',p_items);
    PERFORM pg_advisory_xact_lock(hashtextextended('wacken:opinion:operation:'||p_operation_id::text,0));
    SELECT * INTO prior FROM public.band_opinion_operations WHERE operation_id=p_operation_id;
    IF FOUND THEN
        IF prior.user_id<>actor OR prior.operation_kind<>'BATCH' OR prior.request<>payload THEN
            RAISE EXCEPTION 'This review operation belongs to different data.' USING ERRCODE='22023';
        END IF;
        RETURN prior.response;
    END IF;
    -- Acquire all cooperative mutation locks in stable identity order, never UI order.
    FOR locked_band IN SELECT DISTINCT p.band_id FROM public.band_opinion_proposals p
        WHERE p.user_id=actor AND p.proposal_id=ANY(seen) ORDER BY p.band_id
    LOOP
        PERFORM pg_advisory_xact_lock(hashtextextended('wacken:opinion:key:'||actor::text||':'||locked_band,0));
    END LOOP;
    FOREACH target_proposal_id IN ARRAY seen LOOP
        item:=p_items->(array_position(seen,target_proposal_id)-1);
        reason:=NULL;
        SELECT * INTO proposal FROM public.band_opinion_proposals p WHERE p.proposal_id=target_proposal_id AND p.user_id=actor;
        IF NOT FOUND THEN reason:='PROPOSAL_UNAVAILABLE';
        ELSIF proposal.status<>'PENDING' THEN reason:='PROPOSAL_CHANGED';
        ELSIF proposal.expected_opinion_revision<>(item->>'expected_opinion_revision')::bigint
            OR proposal.assessment_revision<>(item->>'assessment_revision')::bigint THEN reason:='REVIEW_CHANGED';
        ELSE
            SELECT * INTO opinion FROM public.personal_band_ratings WHERE user_id=actor AND band_id=proposal.band_id FOR UPDATE;
            IF NOT FOUND OR opinion.revision<>proposal.expected_opinion_revision OR opinion.rating<>proposal.expected_rating THEN
                reason:='OPINION_CHANGED';
            ELSE
                SELECT * INTO assessment FROM public.festival_after_ratings
                WHERE user_id=actor AND band_id=proposal.band_id AND festival_id=proposal.source_festival_id;
                IF NOT FOUND OR assessment.requires_review OR assessment.revision<>proposal.assessment_revision
                    OR assessment.operation_id<>proposal.source_event_id OR assessment.rating<>proposal.proposed_rating
                    OR NOT EXISTS(SELECT 1 FROM public.festivals f JOIN public.festival_lineup_entries l ON l.festival_id=f.id
                        WHERE f.id=proposal.source_festival_id AND f.status='ARCHIVED' AND l.band_id=proposal.band_id)
                    OR NOT EXISTS(SELECT 1 FROM public.band_opinion_source_heads h WHERE h.user_id=actor AND h.band_id=proposal.band_id
                        AND h.certainty='KNOWN' AND h.source_order=proposal.source_order AND h.source_festival_id=proposal.source_festival_id) THEN
                    reason:='ASSESSMENT_CHANGED';
                END IF;
            END IF;
            IF reason IS NOT NULL THEN
                UPDATE public.band_opinion_proposals p SET status='CONFLICT',resolved_at=clock_timestamp(),
                    decision_operation_id=p_operation_id,decision_reason=reason WHERE p.proposal_id=target_proposal_id;
            END IF;
        END IF;
        IF reason IS NOT NULL THEN
            outcome:=jsonb_build_object('proposal_id',target_proposal_id,'decision',item->>'decision','status','CONFLICT','conflict_reason',reason);
        ELSIF item->>'decision'='ACCEPT' THEN
            UPDATE public.personal_band_ratings SET rating=proposal.proposed_rating,source_kind='ARCHIVE',
                source_festival_id=proposal.source_festival_id,source_festival_name=proposal.source_festival_name,
                source_event_id=assessment.operation_id,source_assessment_revision=assessment.revision,
                established_at=clock_timestamp(),opinion_operation_id=p_operation_id,opinion_recorded_at=assessment.recorded_at
            WHERE user_id=actor AND band_id=proposal.band_id RETURNING * INTO opinion;
            UPDATE public.band_opinion_proposals p SET status='ACCEPTED',resolved_at=clock_timestamp(),
                decision_operation_id=p_operation_id,decision_reason='ACCEPTED' WHERE p.proposal_id=target_proposal_id;
            outcome:=jsonb_build_object('proposal_id',target_proposal_id,'decision','ACCEPT','status','APPLIED','applied_revision',opinion.revision);
        ELSE
            UPDATE public.band_opinion_proposals p SET status='KEPT',resolved_at=clock_timestamp(),
                decision_operation_id=p_operation_id,decision_reason='KEPT_CURRENT' WHERE p.proposal_id=target_proposal_id;
            outcome:=jsonb_build_object('proposal_id',target_proposal_id,'decision','KEEP','status','KEPT','opinion_revision',opinion.revision);
        END IF;
        results:=results||jsonb_build_array(outcome);
    END LOOP;
    result:=jsonb_build_object('operation_id',p_operation_id,'confirmed',true,'status','COMPLETED','results',results);
    INSERT INTO public.band_opinion_operations(operation_id,user_id,operation_kind,request,response)
    VALUES(p_operation_id,actor,'BATCH',payload,result);
    RETURN result;
END $function$;
REVOKE ALL ON FUNCTION wacken_private.decide_band_opinion_proposals_v2(uuid,jsonb) FROM PUBLIC,anon,authenticated;
CREATE FUNCTION public.decide_band_opinion_proposals_v2(p_operation_id uuid,p_items jsonb) RETURNS jsonb
LANGUAGE sql SECURITY INVOKER SET search_path='' AS $function$
SELECT wacken_private.decide_band_opinion_proposals_v2(p_operation_id,p_items)
$function$;
REVOKE ALL ON FUNCTION public.decide_band_opinion_proposals_v2(uuid,jsonb) FROM PUBLIC,anon,authenticated;

DO $guard$
BEGIN
    IF to_regprocedure('wacken_private.archive_festival_v2(text)') IS NULL
        OR to_regprocedure('wacken_private.correct_archived_rating_v2(uuid,text,text,text,integer,bigint,integer)') IS NULL
        OR to_regprocedure('wacken_private.evaluate_band_opinion_head(uuid,text,boolean)') IS NULL THEN
        RAISE EXCEPTION 'Install all review authority before activating band opinions.';
    END IF;
END $guard$;
GRANT EXECUTE ON FUNCTION public.set_band_opinion_v2(uuid,text,integer,bigint,timestamptz),
    wacken_private.set_band_opinion_v2(uuid,text,integer,bigint,timestamptz),public.archive_festival_v2(text),
    wacken_private.archive_festival_v2(text),public.correct_archived_rating_v2(uuid,text,text,text,integer,bigint,integer),
    wacken_private.correct_archived_rating_v2(uuid,text,text,text,integer,bigint,integer),
    public.decide_band_opinion_proposals_v2(uuid,jsonb),wacken_private.decide_band_opinion_proposals_v2(uuid,jsonb) TO authenticated;
CREATE OR REPLACE FUNCTION public.rating_model_capabilities_v2() RETURNS jsonb
LANGUAGE sql SECURITY INVOKER SET search_path='' AS $function$
SELECT jsonb_build_object('model_version',2,'opinion_writes',true,'review',true,'max_review_batch',200)
$function$;
NOTIFY pgrst,'reload schema';
