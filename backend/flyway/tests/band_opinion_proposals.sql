-- Current policy fixture. Entire fixture rolls back; initial legacy data survives.
BEGIN;
DO $upgrade$
DECLARE function_row record; table_row record;
BEGIN
    IF public.rating_model_capabilities_v2()->>'model_version'<>'2' THEN RAISE EXCEPTION 'Incomplete v2 activation'; END IF;
    FOR function_row IN SELECT p.oid,p.prosecdef,p.proname FROM pg_proc p JOIN pg_namespace n ON n.oid=p.pronamespace
        WHERE n.nspname='public' AND p.proname IN('set_band_opinion_v2','archive_festival_v2','correct_archived_rating_v2','decide_band_opinion_proposals_v2')
    LOOP
        IF function_row.prosecdef OR has_function_privilege('anon',function_row.oid,'EXECUTE') THEN
            RAISE EXCEPTION 'Unsafe public opinion function authority: %',function_row.proname; END IF;
    END LOOP;
    FOR table_row IN SELECT c.oid,c.relrowsecurity,c.relname FROM pg_class c JOIN pg_namespace n ON n.oid=c.relnamespace
        WHERE n.nspname='public' AND c.relname IN('band_opinion_operations','band_opinion_proposals','band_opinion_source_heads')
    LOOP
        IF NOT table_row.relrowsecurity OR has_table_privilege('authenticated',table_row.oid,'INSERT,UPDATE,DELETE') THEN
            RAISE EXCEPTION 'Unsafe opinion table grants/RLS: %',table_row.relname; END IF;
    END LOOP;
    IF EXISTS((SELECT body FROM public._test_pre_review_opinions EXCEPT SELECT to_jsonb(p)-'source_assessment_revision' FROM public.personal_band_ratings p)
        UNION ALL (SELECT to_jsonb(p)-'source_assessment_revision' FROM public.personal_band_ratings p EXCEPT SELECT body FROM public._test_pre_review_opinions)) THEN
        RAISE EXCEPTION 'V020/21 changed an accepted value/date/provenance/revision during upgrade';
    END IF;
    IF (SELECT certainty FROM public.band_opinion_source_heads WHERE user_id='11111111-1111-1111-1111-111111111111'
        AND band_id='legacy-unknown-source')<>'UNKNOWN' OR (SELECT source_assessment_revision FROM public.personal_band_ratings
        WHERE user_id='11111111-1111-1111-1111-111111111111' AND band_id='legacy-unknown-source') IS NOT NULL THEN
        RAISE EXCEPTION 'Unknown legacy provenance was fabricated as confirmed'; END IF;
    IF (SELECT tgenabled FROM pg_trigger WHERE tgrelid='public.personal_band_ratings'::regclass AND tgname='opinion_revision')<>'O' THEN
        RAISE EXCEPTION 'Opinion revision trigger was left disabled'; END IF;
END $upgrade$;
UPDATE public.festivals SET status='ARCHIVED';
INSERT INTO public.festivals(id,name,status) VALUES('review-old','Old source','ARCHIVED'),('review-active','Review festival','ACTIVE');
INSERT INTO public.bands(id,name,active) VALUES('review-band','Review Band',true),('review-equal','Equal Band',true),('review-reset','Reset Band',true),('review-missing','Missing Band',true);
INSERT INTO public.festival_lineup_entries(festival_id,band_id,uploaded_display_name)
SELECT 'review-active',id,name FROM public.bands WHERE id IN('review-band','review-equal','review-reset','review-missing');
INSERT INTO public.personal_band_ratings(user_id,band_id,rating,source_festival_id,source_festival_name,source_event_id,established_at)
VALUES('11111111-1111-1111-1111-111111111111','review-band',3,'review-old','Old source','dddddddd-dddd-4ddd-8ddd-ddddddddddd1','2026-08-01T12:00:00Z'),
('11111111-1111-1111-1111-111111111111','review-equal',4,'review-old','Old source','dddddddd-dddd-4ddd-8ddd-ddddddddddd2','2026-08-01T12:00:00Z'),
('11111111-1111-1111-1111-111111111111','review-reset',2,'review-old','Old source','dddddddd-dddd-4ddd-8ddd-ddddddddddd3','2026-08-01T12:00:00Z'),
('11111111-1111-1111-1111-111111111111','review-missing',3,'review-old','Old source','dddddddd-dddd-4ddd-8ddd-ddddddddddd4','2026-08-01T12:00:00Z');
CREATE FUNCTION pg_temp.fail_review_archive() RETURNS trigger LANGUAGE plpgsql AS $function$
BEGIN
    IF current_setting('wacken.test.archive_fail',true)='1' THEN RAISE EXCEPTION 'Injected proposal persistence failure'; END IF;
    RETURN NEW;
END $function$;
CREATE TRIGGER test_fail_review_archive BEFORE INSERT ON public.band_opinion_proposals
FOR EACH ROW EXECUTE FUNCTION pg_temp.fail_review_archive();
-- Observation helpers read actual actor-scoped state; they contain no rating policy.
CREATE FUNCTION pg_temp.observe_roles(case_name text, target text) RETURNS void LANGUAGE plpgsql AS $f$
DECLARE overall_value integer; intent_value integer; performance_value integer; pending jsonb;
BEGIN
 SELECT rating INTO overall_value FROM public.personal_band_ratings WHERE band_id=target AND user_id=auth.uid();
 SELECT rating INTO intent_value FROM public.festival_planning_ratings WHERE festival_id='review-active' AND band_id=target AND user_id=auth.uid();
 SELECT rating INTO performance_value FROM public.festival_after_ratings WHERE festival_id='review-active' AND band_id=target AND user_id=auth.uid();
 SELECT coalesce(jsonb_agg(value),'[]'::jsonb) INTO pending FROM jsonb_array_elements(public.list_band_opinion_proposals_v2()) WHERE value->>'band_id'=target;
 RAISE NOTICE 'WACKEN_BDD|%|overall=%|intent=%|performance=%|proposals=%|proposal=%',case_name,coalesce(overall_value::text,'none'),coalesce(intent_value::text,'none'),coalesce(performance_value::text,'none'),jsonb_array_length(pending),coalesce(pending->0->>'proposed_rating','none');
END $f$;
CREATE FUNCTION pg_temp.observe_seed(case_name text, festival text) RETURNS void LANGUAGE plpgsql AS $f$
BEGIN
 RAISE NOTICE 'WACKEN_BDD|%|overall=%|seeded=%',case_name,
 (SELECT rating FROM public.personal_band_ratings WHERE band_id='review-band' AND user_id=auth.uid()),
 (SELECT rating FROM public.festival_planning_ratings WHERE festival_id=festival AND band_id='review-band' AND user_id=auth.uid());
END $f$;
CREATE FUNCTION pg_temp.review_item(proposal jsonb,decision text) RETURNS jsonb LANGUAGE sql AS $function$
SELECT jsonb_build_object('proposal_id',proposal->>'proposal_id','expected_opinion_revision',proposal->'expected_opinion_revision',
    'assessment_revision',proposal->'assessment_revision','decision',decision)
$function$;
SET LOCAL ROLE authenticated;
SELECT set_config('request.jwt.claim.sub','11111111-1111-1111-1111-111111111111',true);
INSERT INTO public.festival_planning_ratings(group_id,user_id,festival_id,band_id,rating)
VALUES('00000000-0000-0000-0000-000000000001','11111111-1111-1111-1111-111111111111','review-active','review-band',5);
SELECT public.save_festival_after_rating('eeeeeeee-eeee-4eee-8eee-eeeeeeeeeee1','review-active','review-band',4,'2026-12-05T20:00:00Z');
SELECT public.save_festival_after_rating('eeeeeeee-eeee-4eee-8eee-eeeeeeeeeee2','review-active','review-equal',4,'2026-12-05T20:00:00Z');
SELECT public.save_festival_after_rating('eeeeeeee-eeee-4eee-8eee-eeeeeeeeeee3','review-active','review-reset',0,'2026-12-05T20:00:00Z');
SELECT set_config('request.jwt.claim.sub','22222222-2222-2222-2222-222222222222',true);
SELECT public.save_festival_after_rating('eeeeeeee-eeee-4eee-8eee-eeeeeeeeeee4','review-active','review-band',2,'2026-12-05T20:00:00Z');
SELECT set_config('request.jwt.claim.sub','11111111-1111-1111-1111-111111111111',true);
DO $test$
DECLARE first jsonb; repeated jsonb; proposals jsonb; source_order bigint; rejected boolean:=false;
BEGIN
    PERFORM set_config('wacken.test.archive_fail','1',true);
    BEGIN PERFORM public.archive_festival_v2('review-active');
    EXCEPTION WHEN raise_exception THEN rejected:=true; END;
    IF NOT rejected OR (SELECT status FROM public.festivals WHERE id='review-active')<>'ACTIVE'
        OR (SELECT rating FROM public.personal_band_ratings WHERE band_id='review-band')<>3
        OR public.list_band_opinion_proposals_v2()<>'[]'::jsonb THEN
        RAISE EXCEPTION 'Proposal failure left partial archive effects'; END IF;
    RAISE NOTICE 'WACKEN_BDD|archive_rollback|overall=%|proposals=%|active=%',
      (SELECT rating FROM public.personal_band_ratings WHERE band_id='review-band'),jsonb_array_length(public.list_band_opinion_proposals_v2()),
      (SELECT (status='ACTIVE')::text FROM public.festivals WHERE id='review-active');
    PERFORM set_config('wacken.test.archive_fail','0',true);
    first:=public.archive_festival_v2('review-active');
    IF first->>'initialization_count'<>'1' OR first->>'proposal_count'<>'1' THEN RAISE EXCEPTION 'Wrong atomic archive effects: %',first; END IF;
    IF (SELECT rating FROM public.personal_band_ratings WHERE band_id='review-band')<>3
        OR (SELECT rating FROM public.festival_planning_ratings WHERE festival_id='review-active' AND band_id='review-band')<>5
        OR (SELECT rating FROM public.festival_after_ratings WHERE festival_id='review-active' AND band_id='review-band')<>4 THEN
        RAISE EXCEPTION 'Archive overwrote independent3/5/4 values';
    END IF;
    proposals:=public.list_band_opinion_proposals_v2();
    IF jsonb_array_length(proposals)<>1 OR proposals->0->>'band_id'<>'review-band'
        OR proposals->0->>'expected_rating'<>'3' OR proposals->0->>'proposed_rating'<>'4' THEN
        RAISE EXCEPTION 'Equal/reset proposals appeared or change context was wrong: %',proposals;
    END IF;
    repeated:=public.archive_festival_v2('review-active');
    IF repeated<>first OR public.list_band_opinion_proposals_v2()<>proposals THEN
        RAISE EXCEPTION 'Archive replay duplicated/recomputed proposal or receipt';
    END IF;
    PERFORM pg_temp.observe_roles('differing','review-band');
    PERFORM pg_temp.observe_roles('equal','review-equal');
    PERFORM pg_temp.observe_roles('reset','review-reset');
    PERFORM pg_temp.observe_roles('missing_performance','review-missing');
    -- Roll back only this acceptance example, preserving the original Keep scenario.
    BEGIN
      PERFORM public.decide_band_opinion_proposals_v2('ffffffff-ffff-4fff-8fff-ffffffffffa1',jsonb_build_array(pg_temp.review_item(proposals->0,'ACCEPT')));
      PERFORM pg_temp.observe_roles('accepted_four','review-band');
      RAISE SQLSTATE 'ZB001';
    EXCEPTION WHEN SQLSTATE 'ZB001' THEN NULL; END;
    IF (SELECT status FROM public.festivals WHERE id='review-active')<>'ARCHIVED' THEN RAISE EXCEPTION 'Missing archived status'; END IF;
    -- An old API cannot bypass review semantics after activation.
    BEGIN PERFORM public.archive_festival('review-active'); RAISE EXCEPTION 'Old archive API bypassed update gate';
    EXCEPTION WHEN feature_not_supported THEN NULL; END;
END $test$;
SELECT set_config('request.jwt.claim.sub','22222222-2222-2222-2222-222222222222',true);
DO $test$ BEGIN
    IF (SELECT rating FROM public.personal_band_ratings WHERE band_id='review-band')<>2
        OR (SELECT source_kind FROM public.personal_band_ratings WHERE band_id='review-band')<>'ARCHIVE'
        OR public.list_band_opinion_proposals_v2()<>'[]'::jsonb THEN
        RAISE EXCEPTION 'Missing opinion initialization or member isolation failed';
    END IF;
    PERFORM pg_temp.observe_roles('initialized','review-band');
END $test$;
SELECT set_config('request.jwt.claim.sub','11111111-1111-1111-1111-111111111111',true);
-- Before review, creation uses accepted3 rather than pending4, exactly once.
DO $test$
DECLARE created jsonb;
BEGIN
    created:=public.create_festival_from_bands('ffffffff-ffff-4fff-8fff-fffffffffff1',
        '00000000-0000-0000-0000-000000000001','review-next','Next Review',ARRAY['Review Band','Reset Band']);
    IF NOT EXISTS(SELECT 1 FROM jsonb_array_elements(created->'planning_ratings') r WHERE r->>'band_name'='Review Band' AND r->>'rating'='3') THEN RAISE EXCEPTION 'Creation seeded an unaccepted proposal: %',created; END IF;
    PERFORM pg_temp.observe_seed('seed_before_review','review-next');
END $test$;
SET LOCAL ROLE authenticated;
SELECT set_config('request.jwt.claim.sub','11111111-1111-1111-1111-111111111111',true);
DO $test$
DECLARE row jsonb; outcome jsonb; batch jsonb; first jsonb; current_revision bigint; review jsonb; rejected boolean:=false;
BEGIN
    row:=public.list_band_opinion_proposals_v2()->0;
    BEGIN PERFORM public.decide_band_opinion_proposals_v2('ffffffff-ffff-4fff-8fff-ffffffffffe0',
        jsonb_build_array(pg_temp.review_item(row,'ACCEPT')||jsonb_build_object('decision',NULL)));
    EXCEPTION WHEN invalid_parameter_value THEN rejected:=true; END;
    IF NOT rejected THEN RAISE EXCEPTION 'A null decision was silently applied as Keep'; END IF;
    rejected:=false;
    BEGIN PERFORM public.decide_band_opinion_proposals_v2('ffffffff-ffff-4fff-8fff-ffffffffffd1',
        jsonb_build_array(pg_temp.review_item(row,'ACCEPT'),pg_temp.review_item(row,'KEEP')));
    EXCEPTION WHEN invalid_parameter_value THEN rejected:=true; END;
    IF NOT rejected THEN RAISE EXCEPTION 'Duplicate proposal could be applied twice'; END IF;
    rejected:=false;
    BEGIN PERFORM public.decide_band_opinion_proposals_v2('ffffffff-ffff-4fff-8fff-ffffffffffd2','[]'::jsonb);
    EXCEPTION WHEN invalid_parameter_value THEN rejected:=true; END;
    IF NOT rejected THEN RAISE EXCEPTION 'Empty batch was accepted'; END IF;
    outcome:=public.decide_band_opinion_proposals_v2('ffffffff-ffff-4fff-8fff-ffffffffffd3',
        jsonb_build_array(pg_temp.review_item(row,'ACCEPT')||jsonb_build_object('expected_opinion_revision',99)));
    IF outcome->'results'->0->>'conflict_reason'<>'REVIEW_CHANGED' OR public.list_band_opinion_proposals_v2()->0<>row THEN
        RAISE EXCEPTION 'Wrong review revisions changed an otherwise eligible proposal'; END IF;
    outcome:=public.decide_band_opinion_proposals_v2('ffffffff-ffff-4fff-8fff-fffffffffff2' ,jsonb_build_array(pg_temp.review_item(row,'KEEP')));
    IF outcome->'results'->0->>'status'<>'KEPT' OR public.list_band_opinion_proposals_v2()<>'[]'::jsonb
        OR (SELECT rating FROM public.personal_band_ratings WHERE band_id='review-band')<>3 THEN RAISE EXCEPTION 'Keep changed or failed to resolve opinion'; END IF;
    PERFORM public.archive_festival_v2('review-active');
    IF public.list_band_opinion_proposals_v2()<>'[]'::jsonb THEN RAISE EXCEPTION 'Archive replay resurrected kept proposal'; END IF;
    PERFORM pg_temp.observe_roles('kept','review-band');
    review:=public.review_archived_rating_v2('review-active','review-band','AFTER');
    PERFORM public.correct_archived_rating_v2('ffffffff-ffff-4fff-8fff-fffffffffff3','review-active','review-band','AFTER',4,(review->>'revision')::bigint,5);
    row:=public.list_band_opinion_proposals_v2()->0;
    IF row->>'proposed_rating'<>'5' THEN RAISE EXCEPTION 'Latest corrected revision did not offer new proposal'; END IF;
    outcome:=public.decide_band_opinion_proposals_v2('ffffffff-ffff-4fff-8fff-fffffffffff4',jsonb_build_array(pg_temp.review_item(row,'ACCEPT')));
    IF outcome->'results'->0->>'status'<>'APPLIED' OR (SELECT rating FROM public.personal_band_ratings WHERE band_id='review-band')<>5 THEN RAISE EXCEPTION 'Individual acceptance failed'; END IF;
    IF (SELECT rating FROM public.festival_planning_ratings WHERE festival_id='review-next' AND band_id='review-band' AND user_id=auth.uid())<>3 THEN
        RAISE EXCEPTION 'Acceptance refreshed an existing intent snapshot'; END IF;
    PERFORM pg_temp.observe_seed('seed_after_accept','review-next');
    SELECT p.revision INTO current_revision FROM public.personal_band_ratings p WHERE band_id='review-band';
    PERFORM public.set_band_opinion_v2('ffffffff-ffff-4fff-8fff-fffffffffff5','review-band',2,current_revision,'2026-12-05T20:01:00Z');
    PERFORM pg_temp.observe_seed('seed_after_direct','review-next');
    review:=public.review_archived_rating_v2('review-active','review-band','AFTER');
    PERFORM public.correct_archived_rating_v2('ffffffff-ffff-4fff-8fff-fffffffffff6','review-active','review-band','AFTER',5,(review->>'revision')::bigint,4);
    IF (SELECT rating FROM public.personal_band_ratings WHERE band_id='review-band')<>2 THEN RAISE EXCEPTION 'Correction overwrote direct opinion'; END IF;
    PERFORM pg_temp.observe_seed('seed_after_correction','review-next');
    review:=public.review_archived_rating_v2('review-active','review-equal','AFTER');
    PERFORM public.correct_archived_rating_v2('ffffffff-ffff-4fff-8fff-fffffffffff7','review-active','review-equal','AFTER',4,(review->>'revision')::bigint,5);
    SELECT jsonb_agg(pg_temp.review_item(value,'ACCEPT') ORDER BY value->>'band_id') INTO batch
        FROM jsonb_array_elements(public.list_band_opinion_proposals_v2());
    -- A separate subtransaction proves all-fresh acceptance and retry, then restores
    -- the exact reviewed snapshot for the mixed stale/fresh case below.
    BEGIN
      first:=public.decide_band_opinion_proposals_v2('ffffffff-ffff-4fff-8fff-ffffffffffa2',batch);
      outcome:=public.decide_band_opinion_proposals_v2('ffffffff-ffff-4fff-8fff-ffffffffffa2',batch);
      RAISE NOTICE 'WACKEN_BDD|all_fresh|overall=%|second_overall=%|applied=%|replay_safe=%',
       (SELECT rating FROM public.personal_band_ratings WHERE band_id='review-band'),
       (SELECT rating FROM public.personal_band_ratings WHERE band_id='review-equal'),
       (SELECT count(*) FROM jsonb_array_elements(first->'results') r WHERE r->>'status'='APPLIED'),(outcome=first)::text;
      RAISE SQLSTATE 'ZB001';
    EXCEPTION WHEN SQLSTATE 'ZB001' THEN NULL; END;
    SELECT p.revision INTO current_revision FROM public.personal_band_ratings p WHERE band_id='review-band';
    PERFORM public.set_band_opinion_v2('ffffffff-ffff-4fff-8fff-fffffffffff8','review-band',1,current_revision,'2026-12-05T20:02:00Z');
    first:=public.decide_band_opinion_proposals_v2('ffffffff-ffff-4fff-8fff-fffffffffff9',batch);
    IF (SELECT count(*) FROM jsonb_array_elements(first->'results') r WHERE r->>'status'='APPLIED')<>1
        OR (SELECT count(*) FROM jsonb_array_elements(first->'results') r WHERE r->>'status'='CONFLICT')<>1 THEN
        RAISE EXCEPTION 'Bulk did not report mixed stale/fresh rows: %',first;
    END IF;
    IF (SELECT rating FROM public.personal_band_ratings WHERE band_id='review-band')<>1
        OR (SELECT rating FROM public.personal_band_ratings WHERE band_id='review-equal')<>5 THEN RAISE EXCEPTION 'Bulk overwrote direct/newer opinion'; END IF;
    outcome:=public.decide_band_opinion_proposals_v2('ffffffff-ffff-4fff-8fff-fffffffffff9',batch);
    IF outcome<>first OR (SELECT revision FROM public.personal_band_ratings WHERE band_id='review-equal')<>1 THEN RAISE EXCEPTION 'Bulk retry applied a decision twice'; END IF;
END $test$;
-- Newer archive B supersedes older candidates, while eligible source A
-- correction can still update its accepted opinion and reconcile pending B.
SELECT public.save_festival_after_rating('eeeeeeee-eeee-4eee-8eee-eeeeeeeeeee7','review-next','review-reset',2,'2026-12-05T20:03:00Z');
SELECT public.save_festival_after_rating('eeeeeeee-eeee-4eee-8eee-eeeeeeeeeee5','review-next','review-band',5,'2026-12-05T20:03:00Z');
SELECT set_config('request.jwt.claim.sub','22222222-2222-2222-2222-222222222222',true);
SELECT public.save_festival_after_rating('eeeeeeee-eeee-4eee-8eee-eeeeeeeeeee6','review-next','review-band',4,'2026-12-05T20:03:00Z');
SELECT public.archive_festival_v2('review-next');
DO $test$
DECLARE row jsonb; old_id uuid; old_order bigint; established timestamptz; review jsonb;
BEGIN
    row:=public.list_band_opinion_proposals_v2()->0; old_id:=(row->>'proposal_id')::uuid;old_order:=(row->>'source_order')::bigint;
    SELECT established_at INTO established FROM public.personal_band_ratings WHERE band_id='review-band';
    review:=public.review_archived_rating_v2('review-active','review-band','AFTER');
    PERFORM public.correct_archived_rating_v2('ffffffff-ffff-4fff-8fff-ffffffffffe1','review-active','review-band','AFTER',2,(review->>'revision')::bigint,3);
    IF (SELECT rating FROM public.personal_band_ratings WHERE band_id='review-band')<>3
        OR (SELECT established_at FROM public.personal_band_ratings WHERE band_id='review-band')<>established THEN
        RAISE EXCEPTION 'Source-aware correction did not preserve original establishment order'; END IF;
    row:=public.list_band_opinion_proposals_v2()->0;
    IF row->>'source_festival_id'<>'review-next' OR (row->>'source_order')::bigint<>old_order
        OR row->>'expected_rating'<>'3' OR row->>'proposed_rating'<>'4' OR (row->>'proposal_id')::uuid=old_id THEN
        RAISE EXCEPTION 'Pending newer B was not reconciled against corrected A: %',row; END IF;
    IF (SELECT status FROM public.band_opinion_proposals WHERE proposal_id=old_id)<>'SUPERSEDED' THEN RAISE EXCEPTION 'Old B revision remained actionable'; END IF;
END $test$;
SELECT set_config('request.jwt.claim.sub','11111111-1111-1111-1111-111111111111',true);
DO $test$
DECLARE before jsonb; review jsonb;
BEGIN
    before:=public.list_band_opinion_proposals_v2();
    review:=public.review_archived_rating_v2('review-active','review-band','AFTER');
    PERFORM public.correct_archived_rating_v2('ffffffff-ffff-4fff-8fff-ffffffffffe2','review-active','review-band','AFTER',4,(review->>'revision')::bigint,3);
    IF public.list_band_opinion_proposals_v2()<>before OR (SELECT rating FROM public.personal_band_ratings WHERE band_id='review-band')<>1 THEN
        RAISE EXCEPTION 'Older correction displaced newer B or direct opinion'; END IF;
    review:=public.review_archived_rating_v2('review-active','review-reset','AFTER');
    PERFORM public.correct_archived_rating_v2('ffffffff-ffff-4fff-8fff-ffffffffffe3','review-active','review-reset','AFTER',0,(review->>'revision')::bigint,5);
    IF public.list_band_opinion_proposals_v2()<>before OR (SELECT rating FROM public.personal_band_ratings WHERE band_id='review-reset')<>2
        OR (SELECT source_festival_id FROM public.band_opinion_source_heads WHERE band_id='review-reset')<>'review-next' THEN
        RAISE EXCEPTION 'Older A outranked newer equal B that had no proposal'; END IF;
    review:=public.review_archived_rating_v2('pre-receipt-archive','legacy-unknown-source','AFTER');
    PERFORM public.correct_archived_rating_v2('ffffffff-ffff-4fff-8fff-ffffffffffe4','pre-receipt-archive','legacy-unknown-source','AFTER',4,(review->>'revision')::bigint,5);
    IF (SELECT rating FROM public.personal_band_ratings WHERE band_id='legacy-unknown-source')<>4
        OR (SELECT certainty FROM public.band_opinion_source_heads WHERE band_id='legacy-unknown-source')<>'UNKNOWN'
        OR public.list_band_opinion_proposals_v2()<>before THEN
        RAISE EXCEPTION 'Unknown older provenance silently overwrote accepted legacy opinion'; END IF;

    PERFORM public.create_festival_from_bands('ffffffff-ffff-4fff-8fff-ffffffffffa3',
      '00000000-0000-0000-0000-000000000001','review-newest','Newest Review',ARRAY['Review Band']);
    PERFORM pg_temp.observe_seed('seed_latest_accepted','review-newest');
END $test$;
-- Archived deletion must not leave an ineligible proposal forever in the actionable list.
DO $deleted_source$
DECLARE original jsonb;
BEGIN
    original:=public.list_band_opinion_proposals_v2();
    IF NOT EXISTS(SELECT 1 FROM jsonb_array_elements(original) r WHERE r->>'source_festival_id'='review-next') THEN
      RAISE EXCEPTION 'Deletion control requires a pending proposal'; END IF;
    BEGIN
      DELETE FROM public.festivals WHERE id='review-next';
      IF EXISTS(SELECT 1 FROM jsonb_array_elements(public.list_band_opinion_proposals_v2()) r WHERE r->>'source_festival_id'='review-next') THEN
        RAISE EXCEPTION 'Deleted assessment left an unresolvable actionable proposal'; END IF;
      IF NOT EXISTS(SELECT 1 FROM public.band_opinion_proposals WHERE source_festival_id='review-next') THEN
        RAISE EXCEPTION 'Deleted source lost immutable proposal evidence'; END IF;
      RAISE SQLSTATE 'ZB001';
    EXCEPTION WHEN SQLSTATE 'ZB001' THEN NULL; END;
    IF public.list_band_opinion_proposals_v2()<>original THEN RAISE EXCEPTION 'Deletion example did not restore outer fixture'; END IF;
END $deleted_source$;
RESET ROLE;
CREATE FUNCTION pg_temp.fail_review_receipt() RETURNS trigger LANGUAGE plpgsql AS $function$
BEGIN
    IF NEW.operation_kind='BATCH' THEN RAISE EXCEPTION 'Injected review receipt failure'; END IF;
    RETURN NEW;
END $function$;
CREATE TRIGGER test_fail_review_receipt BEFORE INSERT ON public.band_opinion_operations
FOR EACH ROW EXECUTE FUNCTION pg_temp.fail_review_receipt();
SET LOCAL ROLE authenticated;
SELECT set_config('request.jwt.claim.sub','11111111-1111-1111-1111-111111111111',true);
DO $test$
DECLARE before_opinions jsonb; before_proposals jsonb; items jsonb; rejected boolean:=false;
BEGIN
    before_opinions:=public.read_band_opinions_v2();before_proposals:=public.list_band_opinion_proposals_v2();
    SELECT jsonb_agg(pg_temp.review_item(value,'ACCEPT')) INTO items FROM jsonb_array_elements(before_proposals);
    BEGIN PERFORM public.decide_band_opinion_proposals_v2('ffffffff-ffff-4fff-8fff-ffffffffffc1',items);
    EXCEPTION WHEN raise_exception THEN rejected:=true; END;
    IF NOT rejected OR public.read_band_opinions_v2()<>before_opinions OR public.list_band_opinion_proposals_v2()<>before_proposals THEN
        RAISE EXCEPTION 'Receipt failure left partial accepted opinions/decisions'; END IF;
    RAISE NOTICE 'WACKEN_BDD|bulk_rollback|opinions_same=%|proposals_same=%|receipt_absent=%',
      (public.read_band_opinions_v2()=before_opinions)::text,(public.list_band_opinion_proposals_v2()=before_proposals)::text,
      (NOT EXISTS(SELECT 1 FROM public.band_opinion_operations WHERE operation_id='ffffffff-ffff-4fff-8fff-ffffffffffc1'))::text;
END $test$;
RESET ROLE;
ROLLBACK;
SELECT 'Review archive: independent3/5/4, initialization, equal/reset, owner scope and replay passed' AS result;
