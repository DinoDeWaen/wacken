BEGIN;
UPDATE public.festivals SET status='ARCHIVED';
INSERT INTO public.festivals(id,name,status) VALUES('link-active','Link Active','ACTIVE');
INSERT INTO public.bands(id,name,active,youtube_url) VALUES
 ('link-source','Imported Source',true,'https://example.invalid/source'),
 ('link-target','Canonical Target',true,'https://example.invalid/target'),
 ('link-conflict-target','Already in line-up',true,null),
 ('link-busy-source','Busy Source',true,null);
INSERT INTO public.festival_lineup_entries(festival_id,band_id,uploaded_display_name) VALUES
 ('link-active','link-source','Imported Source'),('link-active','link-conflict-target','Already in line-up'),
 ('link-active','link-busy-source','Busy Source');
INSERT INTO public.personal_band_ratings(user_id,band_id,rating,source_festival_id,source_festival_name,source_event_id,established_at)
VALUES('11111111-1111-1111-1111-111111111111','link-source',5,'link-active','Link Active',gen_random_uuid(),now());
INSERT INTO public.festival_after_ratings(user_id,festival_id,band_id,operation_id,rating,recorded_at,requires_review)
VALUES('11111111-1111-1111-1111-111111111111','link-active','link-source',gen_random_uuid(),3,now(),false);
SET LOCAL ROLE authenticated;
SELECT set_config('request.jwt.claim.sub','11111111-1111-1111-1111-111111111111',true);
DO $test$
DECLARE rejected boolean;
BEGIN
    -- Existing source opinion data blocks linking; no row or metadata may move.
    rejected:=false;
    BEGIN
      PERFORM public.confirm_festival_band_link('aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaa1','link-active','Imported Source','Uploaded Source','Canonical Target');
    EXCEPTION WHEN SQLSTATE '22023' THEN rejected:=true; END;
    ASSERT rejected;
    ASSERT EXISTS(SELECT 1 FROM public.festival_lineup_entries WHERE festival_id='link-active' AND band_id='link-source');
    ASSERT NOT EXISTS(SELECT 1 FROM public.confirmed_band_link_operations WHERE festival_id='link-active');
END
$test$;
RESET ROLE;
DELETE FROM public.festival_after_ratings WHERE band_id='link-source';
SET LOCAL ROLE authenticated;
DO $test$
DECLARE first jsonb; repeated jsonb; rejected boolean;
BEGIN
    first:=public.confirm_festival_band_link('aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaa2','link-active','Imported Source','Uploaded Source','Canonical Target');
    ASSERT first->>'status'='CONFIRMED';
    ASSERT (SELECT band_id FROM public.festival_lineup_entries WHERE festival_id='link-active' AND uploaded_display_name='Uploaded Source')='link-target';
    ASSERT (SELECT youtube_url FROM public.bands WHERE id='link-target')='https://example.invalid/target';
    ASSERT EXISTS(SELECT 1 FROM public.personal_band_ratings WHERE band_id='link-source' AND rating=5);
    -- Replay is bound to the acknowledged operation payload, even if a canonical name changes later.
    UPDATE public.bands SET name='Renamed Imported Source' WHERE id='link-source';
    UPDATE public.bands SET name='Renamed Canonical Target' WHERE id='link-target';
    repeated:=public.confirm_festival_band_link('aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaa2','link-active','Imported Source','Uploaded Source','Canonical Target');
    ASSERT repeated=first;
    ASSERT repeated->>'source_band_name'='Imported Source';
    ASSERT repeated->>'target_band_name'='Canonical Target';
    ASSERT (SELECT count(*) FROM public.confirmed_band_link_operations WHERE festival_id='link-active')=1;
    rejected:=false;
    BEGIN
      PERFORM public.confirm_festival_band_link('aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaa2','link-active','Imported Source','Changed','Canonical Target');
    EXCEPTION WHEN SQLSTATE '22023' THEN rejected:=true; END;
    ASSERT rejected;
    rejected:=false;
    BEGIN
      PERFORM public.confirm_festival_band_link('aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaa3','link-active','Busy Source','Busy Source','Already in line-up');
    EXCEPTION WHEN SQLSTATE '22023' THEN rejected:=true; END;
    ASSERT rejected;
    ASSERT EXISTS(SELECT 1 FROM public.festival_lineup_entries WHERE festival_id='link-active' AND band_id='link-busy-source');
    BEGIN
      INSERT INTO public.confirmed_band_link_operations(operation_id,actor_id,festival_id,source_band_id,target_band_id,uploaded_display_name)
      VALUES(gen_random_uuid(),auth.uid(),'link-active','link-busy-source','link-target','forged');
      RAISE EXCEPTION 'Direct operation write unexpectedly succeeded';
    EXCEPTION WHEN insufficient_privilege THEN NULL; END;
END
$test$;
SELECT set_config('request.jwt.claim.sub','33333333-3333-3333-3333-333333333333',true);
DO $outsider$ BEGIN
  BEGIN
    PERFORM public.confirm_festival_band_link(gen_random_uuid(),'link-active','Busy Source','Busy Source','Canonical Target');
    RAISE EXCEPTION 'Non-member confirmation unexpectedly succeeded';
  EXCEPTION WHEN insufficient_privilege THEN NULL; END;
END $outsider$;
RESET ROLE;
ROLLBACK;
SELECT 'Confirmed band links: auth, conflict safety, atomic acknowledgement, replay and direct-write denial passed' AS result;
