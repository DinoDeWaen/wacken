-- Disposable pre-V020 evidence: a receipt-less/recovered source stays uncertain.
INSERT INTO public.bands(id,name,active) VALUES('legacy-unknown-source','Legacy unknown source',true);
INSERT INTO public.festivals(id,name,status) VALUES('pre-receipt-archive','Pre-receipt archive','ARCHIVED');
INSERT INTO public.festival_lineup_entries(festival_id,band_id,uploaded_display_name)
VALUES('pre-receipt-archive','legacy-unknown-source','Legacy unknown source');
INSERT INTO public.personal_band_ratings(user_id,band_id,rating,source_festival_id,source_festival_name,source_event_id,established_at)
VALUES('11111111-1111-1111-1111-111111111111','legacy-unknown-source',4,'pre-receipt-archive','Original unknown snapshot',
    'cccccccc-cccc-4ccc-8ccc-ccccccccccc1','2026-01-01T12:00:00Z');
INSERT INTO public.festival_after_ratings(user_id,festival_id,band_id,operation_id,rating,recorded_at,requires_review)
VALUES('11111111-1111-1111-1111-111111111111','pre-receipt-archive','legacy-unknown-source',
    'cccccccc-cccc-4ccc-8ccc-ccccccccccc1',4,'2026-01-01T12:00:00Z',true);
CREATE TABLE public._test_pre_review_opinions AS SELECT to_jsonb(p)-'source_assessment_revision' AS body FROM public.personal_band_ratings p;
