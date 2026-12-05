-- TASK253: typed provenance upgrade keeps every established source intact.
BEGIN;
DO $test$
DECLARE r public.personal_band_ratings%ROWTYPE;
BEGIN
    SELECT * INTO STRICT r FROM public.personal_band_ratings
    WHERE user_id='11111111-1111-1111-1111-111111111111' AND band_id='rating-band';
    IF r.rating<>4 OR r.source_kind<>'LEGACY' OR r.revision<>0
        OR r.source_festival_id<>'rating-archived'
        OR r.source_event_id<>'11111111-1111-4111-8111-111111111111'
        OR r.established_at<>'2026-08-01T12:00:00Z'::timestamptz THEN
        RAISE EXCEPTION 'Opinion migration altered accepted legacy provenance/value/date';
    END IF;
    IF has_table_privilege('authenticated','public.band_opinion_operations','INSERT,UPDATE,DELETE') THEN
        RAISE EXCEPTION 'Authenticated clients can bypass opinion operation authority';
    END IF;
    IF has_function_privilege('anon','public.set_band_opinion_v2(uuid,text,integer,bigint,timestamptz)','EXECUTE') THEN
        RAISE EXCEPTION 'Anonymous opinion mutation is exposed';
    END IF;
    IF public.rating_model_capabilities_v2()->>'model_version'='0' AND
        has_function_privilege('authenticated','public.set_band_opinion_v2(uuid,text,integer,bigint,timestamptz)','EXECUTE') THEN
        RAISE EXCEPTION 'Direct writes enabled before proposal policy activation';
    END IF;
END $test$;
SET LOCAL ROLE authenticated;
SELECT set_config('request.jwt.claim.sub','11111111-1111-1111-1111-111111111111',true);
DO $test$
DECLARE rows jsonb;
BEGIN
    rows:=public.read_band_opinions_v2();
    IF jsonb_array_length(rows)<>1 OR rows->0->>'band_id'<>'rating-band'
        OR rows->0->>'source_kind'<>'LEGACY' OR (rows->0->>'rating')::integer<>4 THEN
        RAISE EXCEPTION 'Own opinion snapshot lost source or canonical identity: %',rows;
    END IF;
END $test$;
SELECT set_config('request.jwt.claim.sub','22222222-2222-2222-2222-222222222222',true);
DO $test$ BEGIN
    IF public.read_band_opinions_v2()<>'[]'::jsonb THEN RAISE EXCEPTION 'Another member opinion leaked'; END IF;
END $test$;
RESET ROLE;
-- Isolated transaction-only activation exercises the DIRECT implementation.
-- Rollback restores V019's disabled capability; no live rollout is performed.
CREATE OR REPLACE FUNCTION public.rating_model_capabilities_v2() RETURNS jsonb
LANGUAGE sql SECURITY INVOKER SET search_path='' AS $function$
SELECT jsonb_build_object('model_version',2,'opinion_writes',true,'review',false)
$function$;
GRANT EXECUTE ON FUNCTION public.set_band_opinion_v2(uuid,text,integer,bigint,timestamptz) TO authenticated;
GRANT EXECUTE ON FUNCTION wacken_private.set_band_opinion_v2(uuid,text,integer,bigint,timestamptz) TO authenticated;
SET LOCAL ROLE authenticated;
SELECT set_config('request.jwt.claim.sub','11111111-1111-1111-1111-111111111111',true);
INSERT INTO public.festival_planning_ratings(group_id,user_id,festival_id,band_id,rating)
VALUES('00000000-0000-0000-0000-000000000001','11111111-1111-1111-1111-111111111111','rating-active','rating-band',5);
SELECT public.save_festival_after_rating('bbbbbbbb-bbbb-4bbb-8bbb-bbbbbbbbbba1','rating-active','rating-band',4,'2026-12-05T20:00:00Z');
DO $test$
DECLARE first jsonb; repeated jsonb; outcome jsonb; r public.personal_band_ratings%ROWTYPE; failed boolean;
BEGIN
    first:=public.set_band_opinion_v2('aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaa1','rating-band',3,0,'2026-12-05T20:00:00Z');
    IF first->>'status'<>'APPLIED' OR first->>'applied_revision'<>'1' THEN RAISE EXCEPTION 'Direct edit failed: %',first; END IF;
    SELECT * INTO STRICT r FROM public.personal_band_ratings WHERE band_id='rating-band';
    IF r.rating<>3 OR r.source_kind<>'DIRECT' OR r.source_festival_id IS NOT NULL OR r.source_event_id IS NOT NULL
        OR r.opinion_operation_id<>'aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaa1' OR r.opinion_recorded_at<>'2026-12-05T20:00:00Z' THEN
        RAISE EXCEPTION 'Direct edit fabricated provenance or lost the real operation';
    END IF;
    IF (SELECT rating FROM public.festival_planning_ratings WHERE festival_id='rating-active' AND band_id='rating-band')<>5
        OR (SELECT rating FROM public.festival_after_ratings WHERE festival_id='rating-active' AND band_id='rating-band')<>4 THEN
        RAISE EXCEPTION 'Direct opinion edit changed independent5/4 festival values';
    END IF;
    outcome:=public.set_band_opinion_v2('aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaa2','rating-band',3,1,'2026-12-05T20:01:00Z');
    IF outcome->>'applied_revision'<>'2' THEN RAISE EXCEPTION 'Same-value edit did not record a new direct revision'; END IF;
    repeated:=public.set_band_opinion_v2('aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaa1','rating-band',3,0,'2026-12-05T20:00:00Z');
    IF repeated<>first OR (SELECT revision FROM public.personal_band_ratings WHERE band_id='rating-band')<>2 THEN
        RAISE EXCEPTION 'Replay changed a newer opinion or recomputed its receipt';
    END IF;
    outcome:=public.set_band_opinion_v2('aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaa3','rating-band',1,0,'2026-12-05T20:02:00Z');
    IF outcome->>'status'<>'CONFLICT' OR (SELECT rating FROM public.personal_band_ratings WHERE band_id='rating-band')<>3 THEN
        RAISE EXCEPTION 'Stale direct edit overwrote the current opinion';
    END IF;
    failed:=false;
    BEGIN PERFORM public.set_band_opinion_v2('aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaa1','rating-band',5,0,'2026-12-05T20:00:00Z');
    EXCEPTION WHEN invalid_parameter_value THEN failed:=true; END;
    IF NOT failed THEN RAISE EXCEPTION 'Changed operation payload was accepted'; END IF;
    failed:=false;
    BEGIN UPDATE public.personal_band_ratings SET rating=1;
    EXCEPTION WHEN insufficient_privilege THEN failed:=true; END;
    IF NOT failed THEN RAISE EXCEPTION 'Direct table mutation bypassed opinion authority'; END IF;
END $test$;
SELECT set_config('request.jwt.claim.sub','22222222-2222-2222-2222-222222222222',true);
DO $test$
DECLARE failed boolean:=false; outcome jsonb;
BEGIN
    BEGIN PERFORM public.set_band_opinion_v2('aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaa1','rating-band',3,0,'2026-12-05T20:00:00Z');
    EXCEPTION WHEN invalid_parameter_value THEN failed:=true; END;
    IF NOT failed THEN RAISE EXCEPTION 'Another member claimed the first member operation'; END IF;
    outcome:=public.set_band_opinion_v2('aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaa4','rating-band',5,-1,'2026-12-05T20:00:00Z');
    IF outcome->>'status'<>'APPLIED' OR public.read_band_opinions_v2()->0->>'rating'<>'5' THEN
        RAISE EXCEPTION 'Independent member opinion failed';
    END IF;
END $test$;
SELECT set_config('request.jwt.claim.sub','33333333-3333-3333-3333-333333333333',true);
DO $test$
DECLARE failed boolean:=false;
BEGIN
    BEGIN PERFORM public.set_band_opinion_v2('aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaa5','rating-band',5,-1,'2026-12-05T20:00:00Z');
    EXCEPTION WHEN insufficient_privilege THEN failed:=true; END;
    IF NOT failed THEN RAISE EXCEPTION 'Outsider changed an opinion'; END IF;
END $test$;
RESET ROLE;
CREATE FUNCTION pg_temp.fail_opinion_receipt() RETURNS trigger LANGUAGE plpgsql AS $function$
BEGIN RAISE EXCEPTION 'Injected receipt persistence failure'; END $function$;
CREATE TRIGGER test_fail_opinion_receipt BEFORE INSERT ON public.band_opinion_operations
FOR EACH ROW EXECUTE FUNCTION pg_temp.fail_opinion_receipt();
SET LOCAL ROLE authenticated;
SELECT set_config('request.jwt.claim.sub','11111111-1111-1111-1111-111111111111',true);
DO $test$
DECLARE failed boolean:=false;
BEGIN
    BEGIN PERFORM public.set_band_opinion_v2('aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaa6','rating-band',1,2,'2026-12-05T20:03:00Z');
    EXCEPTION WHEN raise_exception THEN failed:=true; END;
    IF NOT failed OR (SELECT rating FROM public.personal_band_ratings WHERE band_id='rating-band')<>3
        OR (SELECT revision FROM public.personal_band_ratings WHERE band_id='rating-band')<>2 THEN
        RAISE EXCEPTION 'Receipt failure left a partial opinion write';
    END IF;
END $test$;
RESET ROLE;
ROLLBACK;
SELECT 'Opinion provenance upgrade, owner reads and gated mutation assertions passed' AS result;
