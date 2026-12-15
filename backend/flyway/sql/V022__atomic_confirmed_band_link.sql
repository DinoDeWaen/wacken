CREATE TABLE public.confirmed_band_link_operations (
    operation_id uuid PRIMARY KEY,
    actor_id uuid NOT NULL REFERENCES public.profiles(id),
    festival_id text NOT NULL REFERENCES public.festivals(id) ON DELETE CASCADE,
    source_band_id text NOT NULL REFERENCES public.bands(id),
    target_band_id text NOT NULL REFERENCES public.bands(id),
    source_band_name_snapshot text NOT NULL,
    target_band_name_snapshot text NOT NULL,
    uploaded_display_name text NOT NULL,
    confirmed_at timestamptz NOT NULL DEFAULT now(),
    CHECK (source_band_id <> target_band_id)
);

CREATE UNIQUE INDEX confirmed_band_link_one_target_per_source
ON public.confirmed_band_link_operations(festival_id, source_band_id);
CREATE INDEX confirmed_band_link_festival
ON public.confirmed_band_link_operations(festival_id, confirmed_at);

ALTER TABLE public.confirmed_band_link_operations ENABLE ROW LEVEL SECURITY;
CREATE POLICY confirmed_band_link_select_group_members
ON public.confirmed_band_link_operations FOR SELECT TO authenticated
USING (public.is_group_member('00000000-0000-0000-0000-000000000001') OR public.is_platform_admin());

CREATE FUNCTION wacken_private.confirm_festival_band_link(
    p_operation_id uuid, p_festival_id text, p_source_band_name text,
    p_uploaded_display_name text, p_target_band_name text
) RETURNS jsonb
LANGUAGE plpgsql SECURITY DEFINER SET search_path='' AS $function$
DECLARE actor uuid:=auth.uid(); prior public.confirmed_band_link_operations%ROWTYPE;
    source public.bands%ROWTYPE; target public.bands%ROWTYPE; festival public.festivals%ROWTYPE;
    payload jsonb; result jsonb;
BEGIN
    IF actor IS NULL OR NOT public.is_group_member('00000000-0000-0000-0000-000000000001') THEN
        RAISE EXCEPTION 'Sign in as a group member before confirming a band link.' USING ERRCODE='42501';
    END IF;
    IF p_operation_id IS NULL OR nullif(btrim(p_festival_id),'') IS NULL
       OR nullif(btrim(p_source_band_name),'') IS NULL OR nullif(btrim(p_uploaded_display_name),'') IS NULL
       OR nullif(btrim(p_target_band_name),'') IS NULL OR p_source_band_name=p_target_band_name THEN
        RAISE EXCEPTION 'A festival, imported name, uploaded spelling and different canonical target are required.' USING ERRCODE='22023';
    END IF;
    payload:=jsonb_build_object('festival_id',p_festival_id,'source_band_name',p_source_band_name,
        'uploaded_display_name',p_uploaded_display_name,'target_band_name',p_target_band_name);
    PERFORM pg_advisory_xact_lock(hashtextextended('wacken:band-link:operation:'||p_operation_id::text,0));
    SELECT * INTO prior FROM public.confirmed_band_link_operations WHERE operation_id=p_operation_id;
    IF FOUND THEN
        IF prior.actor_id<>actor OR prior.festival_id<>p_festival_id
           OR prior.source_band_name_snapshot<>p_source_band_name
           OR prior.uploaded_display_name<>p_uploaded_display_name
           OR prior.target_band_name_snapshot<>p_target_band_name THEN
            RAISE EXCEPTION 'This confirmation operation was already used for different data.' USING ERRCODE='22023';
        END IF;
        RETURN jsonb_build_object('status','CONFIRMED','operation_id',prior.operation_id,
            'festival_id',prior.festival_id,'source_band_name',prior.source_band_name_snapshot,
            'uploaded_display_name',prior.uploaded_display_name,'target_band_name',prior.target_band_name_snapshot,
            'confirmed_at',prior.confirmed_at);
    END IF;
    SELECT * INTO festival FROM public.festivals WHERE id=p_festival_id FOR UPDATE;
    IF NOT FOUND OR festival.status<>'ACTIVE' THEN
        RAISE EXCEPTION 'The festival is unavailable for band linking.' USING ERRCODE='22023';
    END IF;
    SELECT * INTO source FROM public.bands WHERE name COLLATE "C"=p_source_band_name COLLATE "C" AND active FOR SHARE;
    IF NOT FOUND THEN RAISE EXCEPTION 'The imported band changed; review it again.' USING ERRCODE='22023'; END IF;
    SELECT * INTO target FROM public.bands WHERE name COLLATE "C"=p_target_band_name COLLATE "C" AND active FOR SHARE;
    IF NOT FOUND THEN RAISE EXCEPTION 'The selected canonical band changed; review it again.' USING ERRCODE='22023'; END IF;
    PERFORM pg_advisory_xact_lock(hashtextextended('wacken:band-link:festival:'||p_festival_id,0));
    IF EXISTS (SELECT 1 FROM public.confirmed_band_link_operations WHERE festival_id=p_festival_id AND source_band_id=source.id) THEN
        RAISE EXCEPTION 'This imported band already has a confirmed link.' USING ERRCODE='22023';
    END IF;
    IF NOT EXISTS (SELECT 1 FROM public.festival_lineup_entries WHERE festival_id=p_festival_id AND band_id=source.id FOR UPDATE) THEN
        RAISE EXCEPTION 'The imported band is no longer in this festival lineup.' USING ERRCODE='22023';
    END IF;
    IF EXISTS (SELECT 1 FROM public.festival_lineup_entries WHERE festival_id=p_festival_id AND band_id=target.id) THEN
        RAISE EXCEPTION 'The canonical band is already in this lineup; resolve the lineup conflict first.' USING ERRCODE='22023';
    END IF;
    IF EXISTS (SELECT 1 FROM public.festival_planning_ratings WHERE festival_id=p_festival_id AND band_id=source.id)
       OR EXISTS (SELECT 1 FROM public.festival_after_ratings WHERE festival_id=p_festival_id AND band_id=source.id)
       OR EXISTS (SELECT 1 FROM public.performances WHERE festival_id=p_festival_id AND band_id=source.id) THEN
        RAISE EXCEPTION 'This band has festival data that requires review before linking.' USING ERRCODE='22023';
    END IF;
    INSERT INTO public.confirmed_band_link_operations(operation_id,actor_id,festival_id,source_band_id,target_band_id,
        source_band_name_snapshot,uploaded_display_name,target_band_name_snapshot)
    VALUES(p_operation_id,actor,p_festival_id,source.id,target.id,p_source_band_name,p_uploaded_display_name,p_target_band_name);
    UPDATE public.festival_lineup_entries SET band_id=target.id, uploaded_display_name=p_uploaded_display_name
    WHERE festival_id=p_festival_id AND band_id=source.id;
    RETURN jsonb_build_object('status','CONFIRMED','operation_id',p_operation_id,
        'festival_id',p_festival_id,'source_band_name',p_source_band_name,
        'uploaded_display_name',p_uploaded_display_name,'target_band_name',p_target_band_name,
        'confirmed_at',(SELECT confirmed_at FROM public.confirmed_band_link_operations WHERE operation_id=p_operation_id));
END
$function$;
REVOKE ALL ON FUNCTION wacken_private.confirm_festival_band_link(uuid,text,text,text,text) FROM PUBLIC,anon,authenticated;
GRANT EXECUTE ON FUNCTION wacken_private.confirm_festival_band_link(uuid,text,text,text,text) TO authenticated;

CREATE FUNCTION public.confirm_festival_band_link(
    p_operation_id uuid, p_festival_id text, p_source_band_name text,
    p_uploaded_display_name text, p_target_band_name text
) RETURNS jsonb LANGUAGE sql SECURITY INVOKER SET search_path='' AS $function$
    SELECT wacken_private.confirm_festival_band_link(p_operation_id,p_festival_id,p_source_band_name,p_uploaded_display_name,p_target_band_name)
$function$;
REVOKE ALL ON FUNCTION public.confirm_festival_band_link(uuid,text,text,text,text) FROM PUBLIC,anon;
GRANT EXECUTE ON FUNCTION public.confirm_festival_band_link(uuid,text,text,text,text) TO authenticated;
GRANT SELECT ON public.confirmed_band_link_operations TO authenticated;
NOTIFY pgrst,'reload schema';
