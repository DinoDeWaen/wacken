-- Run against a disposable migrated database. All fixture writes roll back.
BEGIN;
INSERT INTO auth.users(id,email) VALUES
 ('11111111-1111-1111-1111-111111111111','import-member@example.invalid'),
 ('22222222-2222-2222-2222-222222222222','import-admin@example.invalid'),
 ('33333333-3333-3333-3333-333333333333','import-outsider@example.invalid');
UPDATE public.profiles SET is_admin=true WHERE id='22222222-2222-2222-2222-222222222222';
DELETE FROM public.group_members WHERE user_id='33333333-3333-3333-3333-333333333333';
INSERT INTO public.bands(id,name,biography_html) VALUES ('csv-known','CSV Known','Original biography');
INSERT INTO public.festival_lineup_entries(festival_id,band_id,uploaded_display_name)
 VALUES ('wacken-2026','csv-known','CSV Known');
INSERT INTO public.personal_band_rating_events(user_id,band_id,rating)
 VALUES ('11111111-1111-1111-1111-111111111111','csv-known',4);
SET LOCAL ROLE authenticated;
SELECT set_config('request.jwt.claim.sub','11111111-1111-1111-1111-111111111111',true);
DO $test$
DECLARE
 changes jsonb := '[{"kind":"BAND","identity":"CSV New","before":{},"after":{"name":"CSV New"},"display_name":"CSV NEW"},
                    {"kind":"BAND","identity":"CSV Known","before":{"name":"CSV Known"},"after":{}}]';
 response jsonb;
BEGIN
 response:=public.apply_reviewed_festival_csv('aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa','wacken-2026',changes);
 ASSERT response->>'success'='true';
 ASSERT EXISTS (SELECT 1 FROM public.festival_lineup_entries l JOIN public.bands b ON b.id=l.band_id
   WHERE l.festival_id='wacken-2026' AND b.name='CSV New' AND l.uploaded_display_name='CSV NEW');
 ASSERT NOT EXISTS (SELECT 1 FROM public.festival_lineup_entries WHERE festival_id='wacken-2026' AND band_id='csv-known');
 ASSERT (SELECT biography_html FROM public.bands WHERE id='csv-known')='Original biography';
 ASSERT EXISTS (SELECT 1 FROM public.personal_band_rating_events WHERE band_id='csv-known' AND rating=4);
 -- A retry must not duplicate the lineup.
 ASSERT public.apply_reviewed_festival_csv('aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa','wacken-2026',changes)->>'success'='true';
 BEGIN
  PERFORM public.apply_reviewed_festival_csv(gen_random_uuid(),'wacken-2026',
   '[{"kind":"BAND","identity":"Rollback New","before":{},"after":{"name":"Rollback New"}},
     {"kind":"BAND","identity":"Missing","before":{"name":"Missing"},"after":{}}]');
  RAISE EXCEPTION 'Expected stale import failure' USING ERRCODE='XX000';
 EXCEPTION WHEN SQLSTATE 'P0001' THEN ASSERT SQLERRM LIKE '%no longer%'; END;
 ASSERT NOT EXISTS (SELECT 1 FROM public.bands WHERE name='Rollback New');
 BEGIN
  PERFORM public.apply_reviewed_festival_csv(gen_random_uuid(),'wacken-2026',
   '[{"kind":"STAGE","identity":"Unauthorized","before":{},"after":{"name":"Unauthorized"}}]');
  RAISE EXCEPTION 'Expected schedule permission denial' USING ERRCODE='XX000';
 EXCEPTION WHEN insufficient_privilege THEN NULL; END;
 PERFORM set_config('request.jwt.claim.sub','22222222-2222-2222-2222-222222222222',true);
 PERFORM public.apply_reviewed_festival_csv(gen_random_uuid(),'wacken-2026',
  '[{"kind":"STAGE","identity":"CSV Main","before":{},"after":{"name":"CSV Main"}},
    {"kind":"STAGE","identity":"CSV Second","before":{},"after":{"name":"CSV Second"}},
    {"kind":"PERFORMANCE","identity":"CSV New @ 2027-08-01T18:00","before":{},"after":{"band":"CSV New","stage":"CSV Main","start":"2027-08-01T18:00","end":"2027-08-01T19:00"}},
    {"kind":"DISTANCE","identity":"main to second","before":{},"after":{"from":"CSV Main","to":"CSV Second","minutes":"5"}},
    {"kind":"FOOD","identity":"CSV Food","before":{},"after":{"name":"CSV Food"}}]');
 ASSERT EXISTS (SELECT 1 FROM public.performances p JOIN public.bands b ON b.id=p.band_id
   WHERE p.festival_id='wacken-2026' AND b.name='CSV New' AND p.start_at='2027-08-01 18:00');
 ASSERT EXISTS (SELECT 1 FROM public.stage_distances d JOIN public.stages s ON s.id=d.from_stage_id
   WHERE s.name='CSV Main' AND d.walking_minutes=5);
 ASSERT EXISTS (SELECT 1 FROM public.food_options WHERE name='CSV Food');
 PERFORM set_config('request.jwt.claim.sub','33333333-3333-3333-3333-333333333333',true);
 BEGIN
  PERFORM public.apply_reviewed_festival_csv(gen_random_uuid(),'wacken-2026',changes);
  RAISE EXCEPTION 'Expected outsider denial' USING ERRCODE='XX000';
 EXCEPTION WHEN insufficient_privilege THEN NULL; END;
END
$test$;
ROLLBACK;
