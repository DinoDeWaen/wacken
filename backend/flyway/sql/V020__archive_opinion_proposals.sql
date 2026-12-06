-- TASK254 / ADR0030: authoritative source order and atomic initialize/propose.
CREATE SEQUENCE wacken_private.band_opinion_archive_order;
REVOKE ALL ON SEQUENCE wacken_private.band_opinion_archive_order FROM PUBLIC,anon,authenticated;
ALTER TABLE public.festival_archive_operations ADD COLUMN archive_order bigint, ADD COLUMN response_v2 jsonb;
WITH ordered AS (SELECT festival_id,row_number() OVER(ORDER BY archived_at,operation_id) AS ordinal
    FROM public.festival_archive_operations)
UPDATE public.festival_archive_operations a SET archive_order=o.ordinal FROM ordered o WHERE o.festival_id=a.festival_id;
SELECT setval('wacken_private.band_opinion_archive_order',greatest(coalesce(max(archive_order),0),1),coalesce(max(archive_order),0)>0)
FROM public.festival_archive_operations;
ALTER TABLE public.festival_archive_operations ALTER COLUMN archive_order SET NOT NULL,
    ALTER COLUMN archive_order SET DEFAULT nextval('wacken_private.band_opinion_archive_order');
CREATE UNIQUE INDEX festival_archive_order_unique ON public.festival_archive_operations(archive_order);
ALTER TABLE public.rating_corrections ADD COLUMN response_v2 jsonb;

CREATE TABLE public.band_opinion_source_heads (
    user_id uuid NOT NULL REFERENCES public.profiles(id) ON DELETE CASCADE,
    band_id text NOT NULL REFERENCES public.bands(id) ON DELETE RESTRICT,
    source_festival_id text,
    source_festival_name text,
    source_event_id uuid,
    assessment_revision bigint,
    source_order bigint,
    archive_operation_id uuid,
    archived_at timestamptz,
    certainty text NOT NULL CHECK(certainty IN ('KNOWN','UNKNOWN')),
    PRIMARY KEY(user_id,band_id),
    CHECK(certainty<>'KNOWN' OR (source_festival_id IS NOT NULL AND source_event_id IS NOT NULL
        AND assessment_revision IS NOT NULL AND assessment_revision>=0 AND source_order IS NOT NULL AND archive_operation_id IS NOT NULL AND archived_at IS NOT NULL))
);
CREATE TABLE public.band_opinion_proposals (
    proposal_id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id uuid NOT NULL REFERENCES public.profiles(id) ON DELETE CASCADE,
    band_id text NOT NULL REFERENCES public.bands(id) ON DELETE RESTRICT,
    source_festival_id text NOT NULL,
    source_festival_name text NOT NULL,
    source_event_id uuid NOT NULL,
    assessment_revision bigint NOT NULL CHECK(assessment_revision>=0),
    source_order bigint NOT NULL,
    expected_opinion_revision bigint NOT NULL CHECK(expected_opinion_revision>=0),
    expected_rating integer NOT NULL CHECK(expected_rating BETWEEN 1 AND 5),
    proposed_rating integer NOT NULL CHECK(proposed_rating BETWEEN 1 AND 5),
    status text NOT NULL CHECK(status IN ('PENDING','ACCEPTED','KEPT','SUPERSEDED','CONFLICT')),
    created_at timestamptz NOT NULL DEFAULT clock_timestamp(),
    resolved_at timestamptz,
    decision_operation_id uuid,
    decision_reason text
);
CREATE UNIQUE INDEX band_opinion_one_pending ON public.band_opinion_proposals(user_id,band_id) WHERE status='PENDING';
CREATE INDEX band_opinion_review_order ON public.band_opinion_proposals(user_id,source_order DESC,band_id);
ALTER TABLE public.band_opinion_source_heads ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.band_opinion_proposals ENABLE ROW LEVEL SECURITY;
REVOKE ALL ON public.band_opinion_source_heads,public.band_opinion_proposals FROM PUBLIC,anon,authenticated;
GRANT SELECT ON public.band_opinion_source_heads,public.band_opinion_proposals TO authenticated;
CREATE POLICY band_opinion_heads_own ON public.band_opinion_source_heads FOR SELECT TO authenticated
USING(user_id=(SELECT auth.uid()) AND public.is_group_member('00000000-0000-0000-0000-000000000001'));
CREATE POLICY band_opinion_proposals_own ON public.band_opinion_proposals FOR SELECT TO authenticated
USING(user_id=(SELECT auth.uid()) AND public.is_group_member('00000000-0000-0000-0000-000000000001'));

-- Metadata backfill is not a new accepted-opinion edit. Flyway executes this
-- migration transactionally; the table lock protects this bounded trigger pause.
ALTER TABLE public.personal_band_ratings DISABLE TRIGGER opinion_revision;
UPDATE public.personal_band_ratings p SET source_assessment_revision=a.revision
FROM public.festival_after_ratings a JOIN public.festival_archive_operations o ON o.festival_id=a.festival_id
JOIN public.festivals f ON f.id=a.festival_id AND f.status='ARCHIVED'
WHERE p.user_id=a.user_id AND p.band_id=a.band_id AND p.source_festival_id=a.festival_id
    AND p.source_event_id=a.operation_id AND p.rating=a.rating AND NOT a.requires_review AND a.rating>0;
ALTER TABLE public.personal_band_ratings ENABLE TRIGGER opinion_revision;
INSERT INTO public.band_opinion_source_heads(user_id,band_id,source_festival_id,source_festival_name,source_event_id,certainty)
SELECT user_id,band_id,source_festival_id,source_festival_name,source_event_id,'UNKNOWN' FROM public.personal_band_ratings;
INSERT INTO public.band_opinion_source_heads(user_id,band_id,source_festival_id,source_festival_name,source_event_id,
    assessment_revision,source_order,archive_operation_id,archived_at,certainty)
SELECT DISTINCT ON(a.user_id,a.band_id) a.user_id,a.band_id,a.festival_id,f.name,a.operation_id,a.revision,
    o.archive_order,o.operation_id,o.archived_at,'KNOWN'
FROM public.festival_after_ratings a JOIN public.festival_archive_operations o ON o.festival_id=a.festival_id
JOIN public.festivals f ON f.id=a.festival_id AND f.status='ARCHIVED'
JOIN public.group_members m ON m.user_id=a.user_id AND m.group_id='00000000-0000-0000-0000-000000000001'
JOIN public.festival_lineup_entries l ON l.festival_id=a.festival_id AND l.band_id=a.band_id
WHERE a.rating>0 AND NOT a.requires_review AND (NOT EXISTS(
    SELECT 1 FROM public.personal_band_ratings p WHERE p.user_id=a.user_id AND p.band_id=a.band_id)
    OR EXISTS(SELECT 1 FROM public.personal_band_ratings p WHERE p.user_id=a.user_id AND p.band_id=a.band_id
        AND p.source_assessment_revision IS NOT NULL))
ORDER BY a.user_id,a.band_id,o.archive_order DESC
ON CONFLICT(user_id,band_id) DO UPDATE SET source_festival_id=excluded.source_festival_id,
    source_festival_name=excluded.source_festival_name,source_event_id=excluded.source_event_id,
    assessment_revision=excluded.assessment_revision,source_order=excluded.source_order,
    archive_operation_id=excluded.archive_operation_id,archived_at=excluded.archived_at,certainty='KNOWN';

CREATE OR REPLACE FUNCTION wacken_private.invalidate_band_opinion_proposals(p_user_id uuid,p_band_id text) RETURNS void
LANGUAGE plpgsql SECURITY INVOKER SET search_path='' AS $function$
BEGIN
    UPDATE public.band_opinion_proposals SET status='CONFLICT',resolved_at=clock_timestamp(),decision_reason='DIRECT_OPINION_EDIT',
        decision_operation_id=(SELECT opinion_operation_id FROM public.personal_band_ratings WHERE user_id=p_user_id AND band_id=p_band_id)
    WHERE user_id=p_user_id AND band_id=p_band_id AND status='PENDING';
END $function$;

-- Internal caller already owns the member/band advisory lock. Never replays an
-- archive or infers eligibility from a client timestamp.
CREATE FUNCTION wacken_private.evaluate_band_opinion_head(p_user_id uuid,p_band_id text,p_initialize boolean DEFAULT true) RETURNS jsonb
LANGUAGE plpgsql SECURITY INVOKER SET search_path='' AS $function$
DECLARE head public.band_opinion_source_heads%ROWTYPE; assessment public.festival_after_ratings%ROWTYPE;
    opinion public.personal_band_ratings%ROWTYPE; pending public.band_opinion_proposals%ROWTYPE;
BEGIN
    SELECT * INTO head FROM public.band_opinion_source_heads WHERE user_id=p_user_id AND band_id=p_band_id;
    IF NOT FOUND OR head.certainty<>'KNOWN' THEN RETURN jsonb_build_object('initialized',0,'proposed',0); END IF;
    SELECT * INTO assessment FROM public.festival_after_ratings WHERE user_id=p_user_id AND band_id=p_band_id AND festival_id=head.source_festival_id;
    IF NOT FOUND OR assessment.requires_review OR assessment.rating<1 THEN RETURN jsonb_build_object('initialized',0,'proposed',0); END IF;
    SELECT * INTO opinion FROM public.personal_band_ratings WHERE user_id=p_user_id AND band_id=p_band_id;
    IF NOT FOUND THEN
        IF NOT p_initialize THEN RETURN jsonb_build_object('initialized',0,'proposed',0); END IF;
        INSERT INTO public.personal_band_ratings(user_id,band_id,rating,source_kind,source_festival_id,source_festival_name,
            source_event_id,source_assessment_revision,established_at,opinion_operation_id,opinion_recorded_at)
        VALUES(p_user_id,p_band_id,assessment.rating,'ARCHIVE',head.source_festival_id,head.source_festival_name,
            assessment.operation_id,assessment.revision,head.archived_at,head.archive_operation_id,assessment.recorded_at);
        UPDATE public.band_opinion_proposals SET status='SUPERSEDED',resolved_at=clock_timestamp(),decision_reason='OPINION_INITIALIZED'
        WHERE user_id=p_user_id AND band_id=p_band_id AND status='PENDING';
        RETURN jsonb_build_object('initialized',1,'proposed',0);
    END IF;
    SELECT * INTO pending FROM public.band_opinion_proposals WHERE user_id=p_user_id AND band_id=p_band_id AND status='PENDING';
    IF FOUND AND pending.source_order=head.source_order AND pending.assessment_revision=assessment.revision
        AND pending.expected_opinion_revision=opinion.revision AND pending.proposed_rating=assessment.rating THEN
        RETURN jsonb_build_object('initialized',0,'proposed',0);
    END IF;
    UPDATE public.band_opinion_proposals SET status='SUPERSEDED',resolved_at=clock_timestamp(),decision_reason='SOURCE_OR_OPINION_CHANGED'
    WHERE user_id=p_user_id AND band_id=p_band_id AND status='PENDING';
    IF opinion.rating=assessment.rating THEN RETURN jsonb_build_object('initialized',0,'proposed',0); END IF;
    INSERT INTO public.band_opinion_proposals(user_id,band_id,source_festival_id,source_festival_name,source_event_id,
        assessment_revision,source_order,expected_opinion_revision,expected_rating,proposed_rating,status)
    VALUES(p_user_id,p_band_id,head.source_festival_id,head.source_festival_name,assessment.operation_id,
        assessment.revision,head.source_order,opinion.revision,opinion.rating,assessment.rating,'PENDING');
    RETURN jsonb_build_object('initialized',0,'proposed',1);
END $function$;
REVOKE ALL ON FUNCTION wacken_private.evaluate_band_opinion_head(uuid,text,boolean) FROM PUBLIC,anon,authenticated;

CREATE FUNCTION wacken_private.list_band_opinion_proposals_v2() RETURNS jsonb
LANGUAGE plpgsql SECURITY DEFINER SET search_path='' AS $function$
DECLARE actor uuid:=auth.uid(); result jsonb;
BEGIN
    IF actor IS NULL OR NOT public.is_group_member('00000000-0000-0000-0000-000000000001') THEN
        RAISE EXCEPTION 'Sign in as a group member before reviewing opinion changes.' USING ERRCODE='42501';
    END IF;
    SELECT coalesce(jsonb_agg(to_jsonb(p)||jsonb_build_object('band_name',b.name,'eligible',
        EXISTS(SELECT 1 FROM public.personal_band_ratings r JOIN public.festival_after_ratings a ON a.user_id=r.user_id AND a.band_id=r.band_id
            WHERE r.user_id=p.user_id AND r.band_id=p.band_id AND r.revision=p.expected_opinion_revision
                AND a.festival_id=p.source_festival_id AND a.revision=p.assessment_revision AND a.operation_id=p.source_event_id
                AND a.rating=p.proposed_rating AND NOT a.requires_review)) ORDER BY p.source_order DESC,b.name,b.id),'[]'::jsonb)
    INTO result FROM public.band_opinion_proposals p JOIN public.bands b ON b.id=p.band_id
    WHERE p.user_id=actor AND p.status='PENDING'
        -- Archived deletion preserves immutable proposal context, but its removed
        -- assessment can never be decided again and must leave the actionable list.
        AND EXISTS(SELECT 1 FROM public.festival_after_ratings a
            WHERE a.user_id=p.user_id AND a.band_id=p.band_id AND a.festival_id=p.source_festival_id);
    RETURN result;
END $function$;
REVOKE ALL ON FUNCTION wacken_private.list_band_opinion_proposals_v2() FROM PUBLIC,anon;
GRANT EXECUTE ON FUNCTION wacken_private.list_band_opinion_proposals_v2() TO authenticated;
CREATE FUNCTION public.list_band_opinion_proposals_v2() RETURNS jsonb
LANGUAGE sql SECURITY INVOKER SET search_path='' AS $function$
SELECT wacken_private.list_band_opinion_proposals_v2()
$function$;
REVOKE ALL ON FUNCTION public.list_band_opinion_proposals_v2() FROM PUBLIC,anon;
GRANT EXECUTE ON FUNCTION public.list_band_opinion_proposals_v2() TO authenticated;

CREATE FUNCTION wacken_private.archive_festival_v2(p_festival_id text) RETURNS jsonb
LANGUAGE plpgsql SECURITY DEFINER SET search_path='' AS $function$
DECLARE actor uuid:=auth.uid(); selected public.festivals%ROWTYPE; prior public.festival_archive_operations%ROWTYPE;
    assessment record; effects jsonb; initialized integer:=0; proposed integer:=0; result jsonb; archive_time timestamptz;
BEGIN
    IF actor IS NULL OR NOT public.is_group_member('00000000-0000-0000-0000-000000000001') THEN
        RAISE EXCEPTION 'Sign in as a group member before archiving.' USING ERRCODE='42501';
    END IF;
    IF (public.rating_model_capabilities_v2()->>'model_version')::integer<>2 THEN
        RAISE EXCEPTION 'Update the backend before archiving with opinion review.' USING ERRCODE='55000';
    END IF;
    IF nullif(btrim(p_festival_id),'') IS NULL THEN RAISE EXCEPTION 'Select an active festival to archive.' USING ERRCODE='22023'; END IF;
    PERFORM pg_advisory_xact_lock(hashtextextended('wacken:festival:create:00000000-0000-0000-0000-000000000001',0));
    SELECT * INTO selected FROM public.festivals WHERE id=p_festival_id FOR UPDATE;
    IF NOT FOUND THEN RAISE EXCEPTION 'Festival is no longer available. Refresh the festival list.' USING ERRCODE='22023'; END IF;
    SELECT * INTO prior FROM public.festival_archive_operations WHERE festival_id=p_festival_id;
    IF FOUND THEN
        IF selected.status<>'ARCHIVED' THEN RAISE EXCEPTION 'Archive state requires administrator review.' USING ERRCODE='22023'; END IF;
        IF prior.response_v2 IS NOT NULL THEN RETURN prior.response_v2; END IF;
        RETURN jsonb_build_object('confirmed',true,'festival_id',selected.id,'operation_id',prior.operation_id,'archived_at',prior.archived_at,
            'festival',jsonb_build_object('id',selected.id,'name',selected.name,'status','ARCHIVED'),
            'legacy_receipt',true,'initialization_count',NULL,'proposal_count',NULL);
    END IF;
    IF selected.status<>'ACTIVE' THEN RAISE EXCEPTION 'This festival is already archived. Refresh the festival list.' USING ERRCODE='22023'; END IF;
    IF EXISTS(SELECT 1 FROM public.festival_after_ratings a JOIN public.group_members m ON m.user_id=a.user_id
        JOIN public.festival_lineup_entries l ON l.festival_id=a.festival_id AND l.band_id=a.band_id
        WHERE a.festival_id=p_festival_id AND a.requires_review AND m.group_id='00000000-0000-0000-0000-000000000001') THEN
        RAISE EXCEPTION 'Members must review recovered assessments before archiving.' USING ERRCODE='22023';
    END IF;
    archive_time:=clock_timestamp();
    INSERT INTO public.festival_archive_operations(festival_id,actor_id,archived_at)
    VALUES(p_festival_id,actor,archive_time) RETURNING * INTO prior;
    FOR assessment IN SELECT a.*,selected.name AS festival_name FROM public.festival_after_ratings a
        JOIN public.group_members m ON m.user_id=a.user_id AND m.group_id='00000000-0000-0000-0000-000000000001'
        JOIN public.festival_lineup_entries l ON l.festival_id=a.festival_id AND l.band_id=a.band_id
        WHERE a.festival_id=p_festival_id AND a.rating>0 AND NOT a.requires_review ORDER BY a.user_id,a.band_id
    LOOP
        PERFORM pg_advisory_xact_lock(hashtextextended('wacken:opinion:key:'||assessment.user_id::text||':'||assessment.band_id,0));
        INSERT INTO public.band_opinion_source_heads(user_id,band_id,source_festival_id,source_festival_name,source_event_id,
            assessment_revision,source_order,archive_operation_id,archived_at,certainty)
        VALUES(assessment.user_id,assessment.band_id,p_festival_id,selected.name,assessment.operation_id,
            assessment.revision,prior.archive_order,prior.operation_id,archive_time,'KNOWN')
        ON CONFLICT(user_id,band_id) DO UPDATE SET source_festival_id=excluded.source_festival_id,source_festival_name=excluded.source_festival_name,
            source_event_id=excluded.source_event_id,assessment_revision=excluded.assessment_revision,source_order=excluded.source_order,
            archive_operation_id=excluded.archive_operation_id,archived_at=excluded.archived_at,certainty='KNOWN';
        effects:=wacken_private.evaluate_band_opinion_head(assessment.user_id,assessment.band_id);
        initialized:=initialized+(effects->>'initialized')::integer; proposed:=proposed+(effects->>'proposed')::integer;
    END LOOP;
    UPDATE public.festivals SET status='ARCHIVED',archived_at=archive_time WHERE id=p_festival_id;
    result:=jsonb_build_object('confirmed',true,'festival_id',p_festival_id,'operation_id',prior.operation_id,'archived_at',archive_time,
        'festival',jsonb_build_object('id',p_festival_id,'name',selected.name,'status','ARCHIVED'),
        'initialization_count',initialized,'proposal_count',proposed);
    UPDATE public.festival_archive_operations SET response_v2=result WHERE festival_id=p_festival_id;
    RETURN result;
END $function$;
REVOKE ALL ON FUNCTION wacken_private.archive_festival_v2(text) FROM PUBLIC,anon,authenticated;
CREATE FUNCTION public.archive_festival_v2(p_festival_id text) RETURNS jsonb
LANGUAGE sql SECURITY INVOKER SET search_path='' AS $function$
SELECT wacken_private.archive_festival_v2(p_festival_id)
$function$;
REVOKE ALL ON FUNCTION public.archive_festival_v2(text) FROM PUBLIC,anon,authenticated;

-- Disable both old public wrappers' mutation implementations before any v2 grant.
CREATE OR REPLACE FUNCTION wacken_private.archive_festival(p_festival_id text) RETURNS jsonb
LANGUAGE plpgsql SECURITY DEFINER SET search_path='' AS $function$
BEGIN RAISE EXCEPTION 'Update the app to archive with overall opinion review.' USING ERRCODE='0A000'; END $function$;

CREATE FUNCTION public.review_archived_rating_v2(p_festival_id text,p_band_id text,p_kind text) RETURNS jsonb
LANGUAGE sql SECURITY INVOKER SET search_path='' AS $function$
SELECT wacken_private.review_archived_rating(p_festival_id,p_band_id,p_kind)
$function$;
REVOKE ALL ON FUNCTION public.review_archived_rating_v2(text,text,text) FROM PUBLIC,anon;
GRANT EXECUTE ON FUNCTION public.review_archived_rating_v2(text,text,text) TO authenticated;

CREATE FUNCTION wacken_private.correct_archived_rating_v2(p_operation_id uuid,p_festival_id text,p_band_id text,
    p_kind text,p_expected_rating integer,p_expected_revision bigint,p_new_rating integer) RETURNS jsonb
LANGUAGE plpgsql SECURITY DEFINER SET search_path='' AS $function$
DECLARE actor uuid:=auth.uid(); command jsonb; prior public.rating_corrections%ROWTYPE; reviewed jsonb;
    target_event uuid; recorded timestamptz; correction_time timestamptz; result jsonb;
    previous_assessment public.festival_after_ratings%ROWTYPE; assessment public.festival_after_ratings%ROWTYPE;
    opinion public.personal_band_ratings%ROWTYPE; head public.band_opinion_source_heads%ROWTYPE;
    source public.festival_archive_operations%ROWTYPE; eligible boolean:=false; had_pending boolean:=false;
BEGIN
    IF actor IS NULL OR NOT public.is_group_member('00000000-0000-0000-0000-000000000001') THEN
        RAISE EXCEPTION 'Sign in as a group member before correcting an archived rating.' USING ERRCODE='42501';
    END IF;
    IF (public.rating_model_capabilities_v2()->>'model_version')::integer<>2 THEN
        RAISE EXCEPTION 'Update the backend before correcting archived ratings with opinion review.' USING ERRCODE='55000';
    END IF;
    IF p_operation_id IS NULL OR p_kind IS NULL OR p_kind NOT IN('PLANNING','AFTER')
        OR p_expected_rating IS NULL OR p_expected_rating NOT BETWEEN 0 AND 5 OR p_expected_revision IS NULL
        OR p_expected_revision< -1 OR p_new_rating IS NULL OR p_new_rating NOT BETWEEN 0 AND 5 OR (p_kind='AFTER' AND p_new_rating=0) THEN
        RAISE EXCEPTION 'Choose a valid archived correction and reviewed value.' USING ERRCODE='22023';
    END IF;
    command:=jsonb_build_object('festival_id',p_festival_id,'band_id',p_band_id,'kind',p_kind,
        'expected_rating',p_expected_rating,'expected_revision',p_expected_revision,'new_rating',p_new_rating);
    PERFORM pg_advisory_xact_lock(hashtextextended('wacken:festival:create:00000000-0000-0000-0000-000000000001',0));
    SELECT * INTO prior FROM public.rating_corrections WHERE operation_id=p_operation_id;
    IF FOUND THEN
        IF prior.user_id<>actor OR prior.payload<>command THEN RAISE EXCEPTION 'This correction operation belongs to different data.' USING ERRCODE='22023'; END IF;
        RETURN coalesce(prior.response_v2,jsonb_build_object('confirmed',true,'legacy_receipt',true,'correction',to_jsonb(prior)-'payload'-'response_v2'));
    END IF;
    PERFORM 1 FROM public.festivals WHERE id=p_festival_id FOR SHARE;
    PERFORM pg_advisory_xact_lock(hashtextextended('wacken:opinion:key:'||actor::text||':'||p_band_id,0));
    reviewed:=wacken_private.review_archived_rating(p_festival_id,p_band_id,p_kind);
    IF (reviewed->>'rating')::integer<>p_expected_rating OR (reviewed->>'revision')::bigint<>p_expected_revision THEN
        RAISE EXCEPTION 'Reload the rating and review the latest value before correcting it.' USING ERRCODE='22023';
    END IF;
    correction_time:=clock_timestamp();recorded:=(reviewed->>'recorded_at')::timestamptz;
    IF p_kind='PLANNING' THEN
        INSERT INTO public.festival_planning_ratings(group_id,user_id,festival_id,band_id,rating)
        VALUES('00000000-0000-0000-0000-000000000001',actor,p_festival_id,p_band_id,p_new_rating)
        ON CONFLICT(group_id,user_id,festival_id,band_id) DO UPDATE SET rating=excluded.rating;
    ELSE
        SELECT * INTO previous_assessment FROM public.festival_after_ratings WHERE user_id=actor AND festival_id=p_festival_id AND band_id=p_band_id;
        target_event:=coalesce(previous_assessment.operation_id,p_operation_id);
        SELECT * INTO opinion FROM public.personal_band_ratings WHERE user_id=actor AND band_id=p_band_id;
        eligible:=FOUND AND opinion.source_kind<>'DIRECT' AND opinion.source_festival_id=p_festival_id
            AND opinion.source_event_id=previous_assessment.operation_id AND opinion.source_assessment_revision=previous_assessment.revision
            AND opinion.rating=previous_assessment.rating AND NOT previous_assessment.requires_review;
        SELECT EXISTS(SELECT 1 FROM public.band_opinion_proposals WHERE user_id=actor AND band_id=p_band_id AND status='PENDING') INTO had_pending;
        INSERT INTO public.festival_after_ratings(user_id,festival_id,band_id,operation_id,rating,recorded_at,requires_review)
        VALUES(actor,p_festival_id,p_band_id,target_event,p_new_rating,coalesce(recorded,correction_time),false)
        ON CONFLICT(user_id,festival_id,band_id) DO UPDATE SET rating=excluded.rating,requires_review=false
        RETURNING * INTO assessment;
        INSERT INTO public.personal_band_rating_events(id,user_id,band_id,festival_id,rating,created_at)
        VALUES(target_event,actor,p_band_id,p_festival_id,p_new_rating,coalesce(recorded,correction_time))
        ON CONFLICT(id) DO UPDATE SET rating=excluded.rating WHERE public.personal_band_rating_events.user_id=actor
            AND public.personal_band_rating_events.band_id=p_band_id AND public.personal_band_rating_events.festival_id=p_festival_id;
        IF NOT FOUND THEN RAISE EXCEPTION 'The original event requires administrator review.' USING ERRCODE='22023'; END IF;
        IF eligible THEN
            UPDATE public.personal_band_ratings SET rating=p_new_rating,source_assessment_revision=assessment.revision
            WHERE user_id=actor AND band_id=p_band_id;
            -- Only an actually pending newer source is reconciled; kept/equal
            -- historical revisions are never resurrected by an older correction.
            IF had_pending THEN PERFORM wacken_private.evaluate_band_opinion_head(actor,p_band_id,false); END IF;
        END IF;
        SELECT * INTO source FROM public.festival_archive_operations WHERE festival_id=p_festival_id;
        IF FOUND THEN
            SELECT * INTO head FROM public.band_opinion_source_heads WHERE user_id=actor AND band_id=p_band_id;
            IF NOT FOUND OR (head.certainty='KNOWN' AND source.archive_order>=head.source_order) THEN
                INSERT INTO public.band_opinion_source_heads(user_id,band_id,source_festival_id,source_festival_name,source_event_id,
                    assessment_revision,source_order,archive_operation_id,archived_at,certainty)
                VALUES(actor,p_band_id,p_festival_id,(SELECT name FROM public.festivals WHERE id=p_festival_id),assessment.operation_id,
                    assessment.revision,source.archive_order,source.operation_id,source.archived_at,'KNOWN')
                ON CONFLICT(user_id,band_id) DO UPDATE SET source_festival_id=excluded.source_festival_id,source_festival_name=excluded.source_festival_name,
                    source_event_id=excluded.source_event_id,assessment_revision=excluded.assessment_revision,source_order=excluded.source_order,
                    archive_operation_id=excluded.archive_operation_id,archived_at=excluded.archived_at,certainty='KNOWN';
                -- Preserve existing correction scope: a correction cannot invent
                -- a previously missing overall opinion outside archive/direct edit.
                PERFORM wacken_private.evaluate_band_opinion_head(actor,p_band_id,false);
            END IF;
        END IF;
    END IF;
    INSERT INTO public.rating_corrections(operation_id,user_id,festival_id,festival_name_snapshot,band_id,band_name_snapshot,
        kind,previous_value,new_value,expected_revision,original_recorded_at,corrected_at,payload)
    VALUES(p_operation_id,actor,p_festival_id,(SELECT name FROM public.festivals WHERE id=p_festival_id),p_band_id,reviewed->>'band_name',
        p_kind,p_expected_rating,p_new_rating,p_expected_revision,recorded,correction_time,command) RETURNING * INTO prior;
    result:=jsonb_build_object('confirmed',true,'correction',to_jsonb(prior)-'payload'-'response_v2',
        'observed_opinion_revision',(SELECT revision FROM public.personal_band_ratings WHERE user_id=actor AND band_id=p_band_id));
    UPDATE public.rating_corrections SET response_v2=result WHERE operation_id=p_operation_id;
    RETURN result;
END $function$;
REVOKE ALL ON FUNCTION wacken_private.correct_archived_rating_v2(uuid,text,text,text,integer,bigint,integer) FROM PUBLIC,anon,authenticated;
CREATE FUNCTION public.correct_archived_rating_v2(p_operation_id uuid,p_festival_id text,p_band_id text,
    p_kind text,p_expected_rating integer,p_expected_revision bigint,p_new_rating integer) RETURNS jsonb
LANGUAGE sql SECURITY INVOKER SET search_path='' AS $function$
SELECT wacken_private.correct_archived_rating_v2(p_operation_id,p_festival_id,p_band_id,p_kind,p_expected_rating,p_expected_revision,p_new_rating)
$function$;
REVOKE ALL ON FUNCTION public.correct_archived_rating_v2(uuid,text,text,text,integer,bigint,integer) FROM PUBLIC,anon,authenticated;
CREATE OR REPLACE FUNCTION wacken_private.correct_archived_rating(p_operation_id uuid,p_festival_id text,p_band_id text,
    p_kind text,p_expected_rating integer,p_expected_revision bigint,p_new_rating integer) RETURNS jsonb
LANGUAGE plpgsql SECURITY DEFINER SET search_path='' AS $function$
BEGIN RAISE EXCEPTION 'Update the app to correct archived ratings with overall opinion review.' USING ERRCODE='0A000'; END $function$;
NOTIFY pgrst,'reload schema';
