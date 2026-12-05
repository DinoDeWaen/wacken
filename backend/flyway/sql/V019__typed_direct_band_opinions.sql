-- TASK253 / accepted ADR0030: additive provenance and immutable operations.
-- New mutations remain disabled until V021 activates the complete review policy.
ALTER TABLE public.personal_band_ratings
    ADD COLUMN source_kind text NOT NULL DEFAULT 'LEGACY' CHECK(source_kind IN ('LEGACY','DIRECT','ARCHIVE')),
    ADD COLUMN revision bigint NOT NULL DEFAULT 0 CHECK(revision>=0),
    ADD COLUMN source_assessment_revision bigint CHECK(source_assessment_revision>=0),
    ADD COLUMN opinion_operation_id uuid,
    ADD COLUMN opinion_recorded_at timestamptz,
    ALTER COLUMN source_festival_id DROP NOT NULL,
    ALTER COLUMN source_festival_name DROP NOT NULL,
    ALTER COLUMN source_event_id DROP NOT NULL;
ALTER TABLE public.personal_band_ratings ADD CONSTRAINT personal_band_rating_source CHECK (
    (source_kind='DIRECT' AND source_festival_id IS NULL AND source_festival_name IS NULL
        AND source_event_id IS NULL AND source_assessment_revision IS NULL
        AND opinion_operation_id IS NOT NULL AND opinion_recorded_at IS NOT NULL)
    OR (source_kind IN ('LEGACY','ARCHIVE') AND nullif(btrim(source_festival_id),'') IS NOT NULL
        AND source_event_id IS NOT NULL AND (source_kind<>'ARCHIVE' OR source_assessment_revision IS NOT NULL))
);
CREATE TRIGGER opinion_revision BEFORE INSERT OR UPDATE ON public.personal_band_ratings
FOR EACH ROW EXECUTE FUNCTION wacken_private.bump_rating_revision();

CREATE TABLE public.band_opinion_operations (
    operation_id uuid PRIMARY KEY,
    user_id uuid NOT NULL REFERENCES public.profiles(id) ON DELETE CASCADE,
    operation_kind text NOT NULL CHECK(operation_kind IN ('DIRECT','BATCH')),
    band_id text REFERENCES public.bands(id) ON DELETE RESTRICT,
    request jsonb NOT NULL,
    response jsonb NOT NULL,
    accepted_at timestamptz NOT NULL DEFAULT clock_timestamp(),
    CHECK(operation_kind<>'DIRECT' OR band_id IS NOT NULL)
);
CREATE INDEX band_opinion_operations_owner ON public.band_opinion_operations(user_id,accepted_at);
ALTER TABLE public.band_opinion_operations ENABLE ROW LEVEL SECURITY;
REVOKE ALL ON public.band_opinion_operations FROM PUBLIC,anon,authenticated;
GRANT SELECT ON public.band_opinion_operations TO authenticated;
CREATE POLICY band_opinion_operations_own_read ON public.band_opinion_operations FOR SELECT TO authenticated
USING(user_id=(SELECT auth.uid()) AND public.is_group_member('00000000-0000-0000-0000-000000000001'));

CREATE FUNCTION public.rating_model_capabilities_v2() RETURNS jsonb
LANGUAGE sql SECURITY INVOKER SET search_path='' AS $function$
    SELECT jsonb_build_object('model_version',0,'opinion_writes',false,'review',false)
$function$;
REVOKE ALL ON FUNCTION public.rating_model_capabilities_v2() FROM PUBLIC,anon;
GRANT EXECUTE ON FUNCTION public.rating_model_capabilities_v2() TO authenticated;

CREATE FUNCTION wacken_private.read_band_opinions_v2() RETURNS jsonb
LANGUAGE plpgsql SECURITY DEFINER SET search_path='' AS $function$
DECLARE actor uuid:=auth.uid(); result jsonb;
BEGIN
    IF actor IS NULL OR NOT public.is_group_member('00000000-0000-0000-0000-000000000001') THEN
        RAISE EXCEPTION 'Sign in as a group member before reading band opinions.' USING ERRCODE='42501';
    END IF;
    SELECT coalesce(jsonb_agg(to_jsonb(r)||jsonb_build_object('band_name',b.name) ORDER BY b.name,b.id),'[]'::jsonb)
    INTO result FROM public.personal_band_ratings r JOIN public.bands b ON b.id=r.band_id WHERE r.user_id=actor;
    RETURN result;
END $function$;
REVOKE ALL ON FUNCTION wacken_private.read_band_opinions_v2() FROM PUBLIC,anon;
GRANT EXECUTE ON FUNCTION wacken_private.read_band_opinions_v2() TO authenticated;
CREATE FUNCTION public.read_band_opinions_v2() RETURNS jsonb
LANGUAGE sql SECURITY INVOKER SET search_path='' AS $function$
    SELECT wacken_private.read_band_opinions_v2()
$function$;
REVOKE ALL ON FUNCTION public.read_band_opinions_v2() FROM PUBLIC,anon;
GRANT EXECUTE ON FUNCTION public.read_band_opinions_v2() TO authenticated;

-- V020 replaces this hook atomically with proposal invalidation. It cannot be
-- reached by authenticated mutation while the capability remains disabled.
CREATE FUNCTION wacken_private.invalidate_band_opinion_proposals(p_user_id uuid,p_band_id text) RETURNS void
LANGUAGE plpgsql SECURITY INVOKER SET search_path='' AS $function$
BEGIN RETURN; END $function$;
REVOKE ALL ON FUNCTION wacken_private.invalidate_band_opinion_proposals(uuid,text) FROM PUBLIC,anon,authenticated;

CREATE FUNCTION wacken_private.set_band_opinion_v2(p_operation_id uuid,p_band_id text,p_rating integer,
    p_expected_revision bigint,p_recorded_at timestamptz) RETURNS jsonb
LANGUAGE plpgsql SECURITY DEFINER SET search_path='' AS $function$
DECLARE actor uuid:=auth.uid(); prior public.band_opinion_operations%ROWTYPE;
    accepted public.personal_band_ratings%ROWTYPE; observed_revision bigint; payload jsonb; result jsonb;
BEGIN
    IF actor IS NULL OR NOT public.is_group_member('00000000-0000-0000-0000-000000000001') THEN
        RAISE EXCEPTION 'Sign in as a group member before editing a band opinion.' USING ERRCODE='42501';
    END IF;
    IF (public.rating_model_capabilities_v2()->>'model_version')::integer<>2 THEN
        RAISE EXCEPTION 'Update the backend before editing band opinions.' USING ERRCODE='55000';
    END IF;
    IF p_operation_id IS NULL OR nullif(btrim(p_band_id),'') IS NULL OR p_rating IS NULL OR p_rating<1 OR p_rating>5
        OR p_expected_revision IS NULL OR p_expected_revision< -1 OR p_recorded_at IS NULL THEN
        RAISE EXCEPTION 'A band, overall rating1–5, reviewed revision, operation and date are required.' USING ERRCODE='22023';
    END IF;
    payload:=jsonb_build_object('band_id',p_band_id,'rating',p_rating,'expected_revision',p_expected_revision,'recorded_at',p_recorded_at);
    PERFORM pg_advisory_xact_lock(hashtextextended('wacken:opinion:operation:'||p_operation_id::text,0));
    SELECT * INTO prior FROM public.band_opinion_operations WHERE operation_id=p_operation_id;
    IF FOUND THEN
        IF prior.user_id<>actor OR prior.operation_kind<>'DIRECT' OR prior.request<>payload THEN
            RAISE EXCEPTION 'This opinion operation belongs to different data.' USING ERRCODE='22023';
        END IF;
        RETURN prior.response;
    END IF;
    IF NOT EXISTS(SELECT 1 FROM public.bands WHERE id=p_band_id) THEN
        RAISE EXCEPTION 'Refresh and choose a known catalog band before editing its opinion.' USING ERRCODE='22023';
    END IF;
    PERFORM pg_advisory_xact_lock(hashtextextended('wacken:opinion:key:'||actor::text||':'||p_band_id,0));
    SELECT * INTO accepted FROM public.personal_band_ratings WHERE user_id=actor AND band_id=p_band_id FOR UPDATE;
    observed_revision:=CASE WHEN FOUND THEN accepted.revision ELSE -1 END;
    IF observed_revision<>p_expected_revision THEN
        result:=jsonb_build_object('operation_id',p_operation_id,'confirmed',true,'status','CONFLICT',
            'conflict_reason','OPINION_CHANGED','expected_revision',p_expected_revision,
            'observed_opinion',CASE WHEN observed_revision<0 THEN NULL ELSE to_jsonb(accepted) END);
    ELSE
        INSERT INTO public.personal_band_ratings(user_id,band_id,rating,source_kind,source_festival_id,
            source_festival_name,source_event_id,established_at,opinion_operation_id,opinion_recorded_at)
        VALUES(actor,p_band_id,p_rating,'DIRECT',NULL,NULL,NULL,clock_timestamp(),p_operation_id,p_recorded_at)
        ON CONFLICT(user_id,band_id) DO UPDATE SET rating=excluded.rating,source_kind='DIRECT',
            source_festival_id=NULL,source_festival_name=NULL,source_event_id=NULL,source_assessment_revision=NULL,
            established_at=excluded.established_at,opinion_operation_id=p_operation_id,opinion_recorded_at=p_recorded_at
        RETURNING * INTO accepted;
        PERFORM wacken_private.invalidate_band_opinion_proposals(actor,p_band_id);
        result:=jsonb_build_object('operation_id',p_operation_id,'confirmed',true,'status','APPLIED',
            'applied_revision',accepted.revision,'observed_opinion',to_jsonb(accepted));
    END IF;
    INSERT INTO public.band_opinion_operations(operation_id,user_id,operation_kind,band_id,request,response)
    VALUES(p_operation_id,actor,'DIRECT',p_band_id,payload,result);
    RETURN result;
END $function$;
REVOKE ALL ON FUNCTION wacken_private.set_band_opinion_v2(uuid,text,integer,bigint,timestamptz) FROM PUBLIC,anon,authenticated;
CREATE FUNCTION public.set_band_opinion_v2(p_operation_id uuid,p_band_id text,p_rating integer,
    p_expected_revision bigint,p_recorded_at timestamptz) RETURNS jsonb
LANGUAGE sql SECURITY INVOKER SET search_path='' AS $function$
    SELECT wacken_private.set_band_opinion_v2(p_operation_id,p_band_id,p_rating,p_expected_revision,p_recorded_at)
$function$;
REVOKE ALL ON FUNCTION public.set_band_opinion_v2(uuid,text,integer,bigint,timestamptz) FROM PUBLIC,anon,authenticated;
NOTIFY pgrst,'reload schema';
