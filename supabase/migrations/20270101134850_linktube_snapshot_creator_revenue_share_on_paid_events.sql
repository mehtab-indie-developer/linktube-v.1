alter table public.linktube_ad_events
    add column if not exists rate_version_id uuid
        references public.linktube_monetization_rate_versions(id) on delete set null,
    add column if not exists creator_share_bps_at_event integer not null default 7100
        check (creator_share_bps_at_event between 0 and 10000),
    add column if not exists platform_share_bps_at_event integer not null default 2900
        check (platform_share_bps_at_event between 0 and 10000);

alter table public.linktube_ad_events
    drop constraint if exists linktube_ad_events_share_snapshot_total_check;
alter table public.linktube_ad_events
    add constraint linktube_ad_events_share_snapshot_total_check
    check (creator_share_bps_at_event + platform_share_bps_at_event = 10000);

create or replace function private.assign_linktube_ad_event_creator()
returns trigger
language plpgsql
security invoker
set search_path = ''
as $function$
declare
    v_creator_id uuid;
    v_rate_id uuid;
    v_creator_share integer;
    v_platform_share integer;
begin
    new.creator_id := null;
    new.rate_version_id := null;

    if new.content_id is null then
        return new;
    end if;

    if new.content_type = 'video' then
        select content.creator_id into v_creator_id
        from public.creator_content as content
        where content.id = new.content_id
          and content.content_type = 'video'
          and content.visibility = 'public';
    elsif new.content_type = 'short' then
        select content.creator_id into v_creator_id
        from public.creator_content as content
        where content.id = new.content_id
          and content.content_type = 'shot'
          and content.visibility = 'public';
    elsif new.content_type = 'meme' then
        select meme.creator_id into v_creator_id
        from public.creator_memes as meme
        where meme.id = new.content_id
          and meme.visibility = 'public';
    end if;

    if v_creator_id is null then
        raise exception 'Ad attribution requires an existing public creator video, Short, or meme.'
            using errcode = '23503';
    end if;
    new.creator_id := v_creator_id;

    if new.event_type = 'paid' then
        select rate.id, rate.creator_share_bps, rate.platform_share_bps
          into v_rate_id, v_creator_share, v_platform_share
          from public.linktube_monetization_rate_versions as rate
         where rate.status = 'active'
           and rate.effective_from <= now()
           and (rate.effective_to is null or rate.effective_to > now())
         order by rate.effective_from desc
         limit 1;
        if v_rate_id is not null then
            new.rate_version_id := v_rate_id;
            new.creator_share_bps_at_event := v_creator_share;
            new.platform_share_bps_at_event := v_platform_share;
        end if;
    end if;

    return new;
end;
$function$;

create or replace function private.get_my_linktube_monetization_dashboard_with_revenue_split()
returns jsonb language plpgsql security definer set search_path = ''
as $function$
declare
    v_creator_id uuid := (select auth.uid());
    v_result jsonb;
    v_actual jsonb;
begin
    if v_creator_id is null then
        raise exception 'Sign in to open Creator Monetization.' using errcode = '28000';
    end if;
    v_result := private.get_my_linktube_monetization_dashboard();

    select coalesce(jsonb_agg(jsonb_build_object(
        'currency_code', paid.currency_code,
        'gross_reported_revenue', paid.gross_revenue,
        'creator_share_revenue', paid.creator_revenue,
        'linktube_share_revenue', paid.platform_revenue,
        'last_30_days_creator_share', paid.last_30_days_creator_revenue,
        'paid_event_count', paid.paid_event_count
    ) order by paid.currency_code), '[]'::jsonb)
    into v_actual
    from (
        select
            event.currency_code,
            round(sum(event.value_micros)::numeric / 1000000, 6) as gross_revenue,
            round(sum(event.value_micros::numeric * event.creator_share_bps_at_event / 10000)::numeric / 1000000, 6) as creator_revenue,
            round(sum(event.value_micros::numeric * event.platform_share_bps_at_event / 10000)::numeric / 1000000, 6) as platform_revenue,
            round(sum(event.value_micros::numeric * event.creator_share_bps_at_event / 10000)
                filter (where event.received_at >= now() - interval '30 days')::numeric / 1000000, 6) as last_30_days_creator_revenue,
            count(*)::bigint as paid_event_count
        from public.linktube_ad_events as event
        where event.creator_id = v_creator_id
          and event.event_type = 'paid'
          and not event.is_test
          and event.currency_code is not null
        group by event.currency_code
    ) as paid;

    return jsonb_set(v_result, '{actual_ad_revenue}', coalesce(v_actual, '[]'::jsonb), true);
end;
$function$;

revoke all on function private.get_my_linktube_monetization_dashboard_with_revenue_split() from public, anon;
grant execute on function private.get_my_linktube_monetization_dashboard_with_revenue_split() to authenticated;

drop function if exists public.get_my_linktube_monetization_dashboard();
create function public.get_my_linktube_monetization_dashboard()
returns table (dashboard jsonb)
language sql security invoker set search_path = ''
as $function$
    select private.get_my_linktube_monetization_dashboard_with_revenue_split();
$function$;
revoke all on function public.get_my_linktube_monetization_dashboard() from public, anon;
grant execute on function public.get_my_linktube_monetization_dashboard() to authenticated;

comment on column public.linktube_ad_events.rate_version_id is
'Rate schedule used when the SDK paid event was first recorded, preserving the applicable creator revenue split.';
comment on column public.linktube_ad_events.creator_share_bps_at_event is
'Creator share in basis points snapshotted on the paid event so future rate changes do not rewrite past revenue splits.';
comment on column public.linktube_ad_events.platform_share_bps_at_event is
'LinkTube share in basis points snapshotted on the paid event.';
