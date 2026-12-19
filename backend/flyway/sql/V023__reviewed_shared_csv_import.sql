-- Apply reviewed changes as one transaction. Only the active festival may be edited.
CREATE TABLE public.reviewed_csv_import_requests (
    request_id uuid PRIMARY KEY,
    actor_id uuid NOT NULL REFERENCES public.profiles(id),
    payload jsonb NOT NULL,
    created_at timestamptz NOT NULL DEFAULT now()
);
ALTER TABLE public.reviewed_csv_import_requests ENABLE ROW LEVEL SECURITY;
REVOKE ALL ON public.reviewed_csv_import_requests FROM PUBLIC, anon, authenticated;

CREATE FUNCTION public.apply_reviewed_festival_csv(
    p_request_id uuid, p_festival_id text, p_changes jsonb
) RETURNS jsonb
LANGUAGE plpgsql SECURITY DEFINER SET search_path = ''
AS $function$
#variable_conflict use_variable
DECLARE
    actor uuid := auth.uid();
    previous public.reviewed_csv_import_requests%ROWTYPE;
    payload jsonb := jsonb_build_object('festival_id',p_festival_id,'changes',p_changes);
    change jsonb; old_row jsonb; new_row jsonb; kind text; op text;
    band_id text; stage_id text; from_id text; to_id text; row_id text;
    matches integer; current_row record;
    group_id constant uuid := '00000000-0000-0000-0000-000000000001';
BEGIN
    IF actor IS NULL OR NOT public.is_group_member(group_id) THEN
        RAISE EXCEPTION 'Sign in as a group member before importing.' USING ERRCODE='42501';
    END IF;
    IF p_request_id IS NULL OR jsonb_typeof(p_changes) IS DISTINCT FROM 'array'
       OR jsonb_array_length(p_changes) NOT BETWEEN 1 AND 10000 THEN
        RAISE EXCEPTION 'Invalid reviewed import.';
    END IF;
    PERFORM pg_advisory_xact_lock(hashtextextended('wacken:reviewed-csv-import',0));
    SELECT * INTO previous FROM public.reviewed_csv_import_requests WHERE request_id=p_request_id;
    IF FOUND THEN
        IF previous.actor_id<>actor OR previous.payload<>payload THEN
            RAISE EXCEPTION 'Import request belongs to different data.';
        END IF;
        RETURN jsonb_build_object('success',true);
    END IF;
    IF NOT EXISTS (SELECT 1 FROM public.festivals WHERE id=p_festival_id AND status='ACTIVE' FOR UPDATE) THEN
        RAISE EXCEPTION 'Only the active festival can be imported.';
    END IF;
    IF EXISTS (SELECT 1 FROM jsonb_array_elements(p_changes) c
        WHERE jsonb_typeof(c->'before') IS DISTINCT FROM 'object'
           OR jsonb_typeof(c->'after') IS DISTINCT FROM 'object'
           OR c->>'kind' IS NULL OR c->>'kind' NOT IN ('BAND','STAGE','PERFORMANCE','DISTANCE','FOOD')
           OR (c->'before'='{}'::jsonb AND c->'after'='{}'::jsonb))
       OR EXISTS (SELECT 1 FROM jsonb_array_elements(p_changes) c
           GROUP BY c->>'kind',c->>'identity' HAVING count(*)>1) THEN
        RAISE EXCEPTION 'Invalid or duplicate reviewed changes.';
    END IF;
    -- Global schedule and food master data retain their existing administrator restriction.
    IF NOT public.is_platform_admin() AND EXISTS (
        SELECT 1 FROM jsonb_array_elements(p_changes) c WHERE c->>'kind'<>'BAND'
    ) THEN
        RAISE EXCEPTION 'Schedule and food imports require a platform administrator.' USING ERRCODE='42501';
    END IF;

    -- Delete dependants first, then create dependencies before their references.
    FOR change IN SELECT value FROM jsonb_array_elements(p_changes)
        ORDER BY CASE
            WHEN value->'after'='{}'::jsonb AND value->>'kind' IN ('PERFORMANCE','DISTANCE','FOOD') THEN 1
            WHEN value->'after'='{}'::jsonb AND value->>'kind'='STAGE' THEN 6
            WHEN value->>'kind'='BAND' THEN 3
            WHEN value->>'kind'='STAGE' THEN 4 ELSE 5 END
    LOOP
        old_row:=change->'before'; new_row:=change->'after'; kind:=change->>'kind';
        op:=CASE WHEN old_row='{}'::jsonb THEN 'ADD' WHEN new_row='{}'::jsonb THEN 'REMOVE' ELSE 'CHANGE' END;
        IF kind='BAND' THEN
            IF nullif(btrim(coalesce(new_row->>'name',old_row->>'name')),'') IS NULL
               OR coalesce(new_row->>'name',old_row->>'name') IS DISTINCT FROM change->>'identity'
               OR (op='CHANGE' AND old_row->>'name' IS DISTINCT FROM new_row->>'name') THEN
                RAISE EXCEPTION 'Invalid band identity.';
            END IF;
            SELECT count(*),min(b.id) INTO matches,band_id FROM public.bands b
                WHERE b.name COLLATE "C"=change->>'identity' COLLATE "C" AND b.active;
            IF matches>1 THEN RAISE EXCEPTION 'Band identity is ambiguous. Review again.'; END IF;
            IF op='ADD' THEN
                IF band_id IS NULL THEN
                    band_id:='band-'||gen_random_uuid()::text;
                    INSERT INTO public.bands(id,name,biography_html,image_url,youtube_url,spotify_artist_id)
                    VALUES(band_id,new_row->>'name',nullif(new_row->>'biography',''),nullif(new_row->>'image',''),
                        nullif(new_row->>'youtube',''),nullif(regexp_replace(new_row->>'spotify','^.*/artist/([^?]+).*$','\1'),''));
                END IF;
                IF EXISTS (SELECT 1 FROM public.festival_lineup_entries l WHERE l.festival_id=p_festival_id AND l.band_id=band_id) THEN
                    RAISE EXCEPTION 'Band is already in this lineup. Review again.';
                END IF;
                INSERT INTO public.festival_lineup_entries(festival_id,band_id,uploaded_display_name)
                VALUES(p_festival_id,band_id,coalesce(nullif(change->>'display_name',''),new_row->>'name'));
            ELSE
                IF band_id IS NULL OR NOT EXISTS (SELECT 1 FROM public.festival_lineup_entries l
                    WHERE l.festival_id=p_festival_id AND l.band_id=band_id) THEN
                    RAISE EXCEPTION 'Band is no longer in this lineup. Review again.';
                END IF;
                IF op='REMOVE' THEN
                    DELETE FROM public.festival_lineup_entries l WHERE l.festival_id=p_festival_id AND l.band_id=band_id;
                END IF;
            END IF;
            IF op<>'REMOVE' THEN
                UPDATE public.bands b SET biography_html=coalesce(nullif(b.biography_html,''),nullif(new_row->>'biography','')),
                    image_url=coalesce(nullif(b.image_url,''),nullif(new_row->>'image','')),
                    youtube_url=coalesce(nullif(b.youtube_url,''),nullif(new_row->>'youtube','')),
                    spotify_artist_id=coalesce(nullif(b.spotify_artist_id,''),nullif(regexp_replace(new_row->>'spotify','^.*/artist/([^?]+).*$','\1'),''))
                WHERE b.id=band_id;
            END IF;
        ELSIF kind='STAGE' THEN
            IF coalesce(new_row->>'name',old_row->>'name') IS DISTINCT FROM change->>'identity' THEN RAISE EXCEPTION 'Invalid stage identity.'; END IF;
            SELECT s.id INTO stage_id FROM public.stages s WHERE s.name=change->>'identity';
            IF op='ADD' THEN
                IF stage_id IS NOT NULL THEN RAISE EXCEPTION 'Stage changed. Review again.'; END IF;
                INSERT INTO public.stages(id,name) VALUES('stage-'||gen_random_uuid()::text,new_row->>'name');
            ELSIF op='REMOVE' THEN
                IF stage_id IS NULL OR EXISTS (SELECT 1 FROM public.stage_distances d WHERE d.from_stage_id=stage_id OR d.to_stage_id=stage_id) THEN
                    RAISE EXCEPTION 'Stage is missing or still referenced. Review again.';
                END IF;
                DELETE FROM public.stages WHERE id=stage_id;
            ELSE RAISE EXCEPTION 'Stage identity cannot be changed in place.';
            END IF;
        ELSIF kind='PERFORMANCE' THEN
            IF op<>'ADD' THEN
                SELECT p.id INTO row_id FROM public.performances p JOIN public.bands b ON b.id=p.band_id
                WHERE p.festival_id=p_festival_id AND b.name=old_row->>'band' AND p.start_at=(old_row->>'start')::timestamp;
                IF row_id IS NULL THEN RAISE EXCEPTION 'Performance changed. Review again.'; END IF;
                IF NOT EXISTS (SELECT 1 FROM public.performances p JOIN public.stages s ON s.id=p.stage_id
                    WHERE p.id=row_id AND s.name=old_row->>'stage' AND p.end_at=(old_row->>'end')::timestamp) THEN
                    RAISE EXCEPTION 'Performance changed. Review again.';
                END IF;
                DELETE FROM public.performances WHERE id=row_id AND festival_id=p_festival_id;
            END IF;
            IF op<>'REMOVE' THEN
                SELECT b.id INTO band_id FROM public.bands b WHERE b.name=new_row->>'band' AND b.active;
                SELECT s.id INTO stage_id FROM public.stages s WHERE s.name=new_row->>'stage';
                IF band_id IS NULL OR stage_id IS NULL THEN RAISE EXCEPTION 'Performance references an unknown band or stage.'; END IF;
                INSERT INTO public.performances(id,festival_id,band_id,stage_id,start_at,end_at)
                VALUES('performance-'||gen_random_uuid()::text,p_festival_id,band_id,stage_id,(new_row->>'start')::timestamp,(new_row->>'end')::timestamp);
            END IF;
        ELSIF kind='DISTANCE' THEN
            IF op<>'ADD' THEN
                SELECT a.id,b.id INTO from_id,to_id FROM public.stages a,public.stages b
                WHERE a.name=old_row->>'from' AND b.name=old_row->>'to';
                DELETE FROM public.stage_distances d WHERE d.from_stage_id=from_id AND d.to_stage_id=to_id
                    AND d.walking_minutes=(old_row->>'minutes')::integer;
                IF NOT FOUND THEN RAISE EXCEPTION 'Distance changed. Review again.'; END IF;
            END IF;
            IF op<>'REMOVE' THEN
                SELECT a.id,b.id INTO from_id,to_id FROM public.stages a,public.stages b
                WHERE a.name=new_row->>'from' AND b.name=new_row->>'to';
                IF from_id IS NULL OR to_id IS NULL THEN RAISE EXCEPTION 'Unknown distance stage.'; END IF;
                INSERT INTO public.stage_distances(from_stage_id,to_stage_id,walking_minutes) VALUES(from_id,to_id,(new_row->>'minutes')::integer);
            END IF;
        ELSIF kind='FOOD' THEN
            IF op<>'ADD' THEN
                DELETE FROM public.food_options WHERE name=old_row->>'name';
                IF NOT FOUND THEN RAISE EXCEPTION 'Food option changed. Review again.'; END IF;
            END IF;
            IF op<>'REMOVE' THEN
                INSERT INTO public.food_options(id,name) VALUES('food-'||gen_random_uuid()::text,new_row->>'name');
            END IF;
        END IF;
    END LOOP;
    INSERT INTO public.reviewed_csv_import_requests(request_id,actor_id,payload) VALUES(p_request_id,actor,payload);
    RETURN jsonb_build_object('success',true);
END
$function$;
REVOKE ALL ON FUNCTION public.apply_reviewed_festival_csv(uuid,text,jsonb) FROM PUBLIC,anon;
GRANT EXECUTE ON FUNCTION public.apply_reviewed_festival_csv(uuid,text,jsonb) TO authenticated;
NOTIFY pgrst,'reload schema';
-- Reviewed CSV imports follow the confirmed band-link migration.
