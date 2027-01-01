create or replace function private.get_my_linktube_monetization_dashboard()
returns jsonb
language plpgsql
security definer
set search_path = ''
as $function$
declare
    v_creator_id uuid := (select auth.uid());
    v_eligibility_status text;
    v_eligibility_reason text;
    v_rate public.linktube_monetization_rate_versions%rowtype;
    v_content jsonb := '[]'::jsonb;
    v_actual jsonb := '[]'::jsonb;
    v_ledger jsonb := '[]'::jsonb;
    v_totals jsonb := '{}'::jsonb;
begin
    if v_creator_id is null then
        raise exception 'Sign in to open Creator Monetization.' using errcode = '28000';
    end if;

    select eligibility.status, eligibility.reason
      into v_eligibility_status, v_eligibility_reason
      from public.linktube_creator_monetization_eligibility as eligibility
     where eligibility.creator_id = v_creator_id;
    v_eligibility_status := coalesce(v_eligibility_status, 'not_reviewed');

    select rate.* into v_rate
    from public.linktube_monetization_rate_versions as rate
    where rate.status = 'active'
      and rate.effective_from <= now()
      and (rate.effective_to is null or rate.effective_to > now())
    order by rate.effective_from desc
    limit 1;

    with content_metrics as (
        select
            content.id,
            content.title,
            content.content_type,
            content.category,
            content.created_at,
            coalesce(sum(engagement.view_count), 0)::bigint as view_count,
            count(*) filter (where engagement.is_liked)::bigint as like_count
        from public.creator_content as content
        left join public.creator_content_engagement as engagement
          on engagement.content_id = content.id
        where content.creator_id = v_creator_id and content.visibility = 'public'
        group by content.id, content.title, content.content_type, content.category, content.created_at
    ),
    priced as (
        select
            metrics.*,
            coalesce(category_rate.gross_min_per_unit, fallback_rate.gross_min_per_unit, v_rate.base_gross_min_per_unit) as gross_min_per_unit,
            coalesce(category_rate.gross_max_per_unit, fallback_rate.gross_max_per_unit, v_rate.base_gross_max_per_unit) as gross_max_per_unit,
            case
                when category_rate.engagement_threshold_likes_per_1000 is not null
                 and metrics.view_count > 0
                 and (metrics.like_count * 1000.0 / metrics.view_count) >= category_rate.engagement_threshold_likes_per_1000
                then category_rate.engagement_bonus_bps
                when fallback_rate.engagement_threshold_likes_per_1000 is not null
                 and metrics.view_count > 0
                 and (metrics.like_count * 1000.0 / metrics.view_count) >= fallback_rate.engagement_threshold_likes_per_1000
                then fallback_rate.engagement_bonus_bps
                else 0
            end as engagement_bonus_bps
        from content_metrics as metrics
        left join public.linktube_monetization_category_rates as category_rate
          on category_rate.rate_version_id = v_rate.id
         and category_rate.category_key = lower(btrim(metrics.category))
        left join public.linktube_monetization_category_rates as fallback_rate
          on fallback_rate.rate_version_id = v_rate.id
         and fallback_rate.category_key = '*'
    )
    select
        coalesce(jsonb_agg(
            jsonb_build_object(
                'content_id', priced.id,
                'title', priced.title,
                'content_type', priced.content_type,
                'category', priced.category,
                'created_at', priced.created_at,
                'view_count', priced.view_count,
                'like_count', priced.like_count,
                'likes_per_1000_views', case when priced.view_count > 0
                    then round(priced.like_count * 1000.0 / priced.view_count, 2) else 0 end,
                'gross_estimate_min', case when v_eligibility_status = 'eligible' and v_rate.id is not null
                    then round(priced.view_count::numeric / v_rate.base_views_per_unit
                        * priced.gross_min_per_unit
                        * (10000 + priced.engagement_bonus_bps)::numeric / 10000, 2) else null end,
                'gross_estimate_max', case when v_eligibility_status = 'eligible' and v_rate.id is not null
                    then round(priced.view_count::numeric / v_rate.base_views_per_unit
                        * priced.gross_max_per_unit
                        * (10000 + priced.engagement_bonus_bps)::numeric / 10000, 2) else null end,
                'creator_estimate_min', case when v_eligibility_status = 'eligible' and v_rate.id is not null
                    then round(priced.view_count::numeric / v_rate.base_views_per_unit
                        * priced.gross_min_per_unit
                        * (10000 + priced.engagement_bonus_bps)::numeric / 10000
                        * v_rate.creator_share_bps / 10000, 2) else null end,
                'creator_estimate_max', case when v_eligibility_status = 'eligible' and v_rate.id is not null
                    then round(priced.view_count::numeric / v_rate.base_views_per_unit
                        * priced.gross_max_per_unit
                        * (10000 + priced.engagement_bonus_bps)::numeric / 10000
                        * v_rate.creator_share_bps / 10000, 2) else null end,
                'currency_code', v_rate.currency_code
            ) order by priced.created_at desc
        ), '[]'::jsonb),
        jsonb_build_object(
            'published_content_count', count(*),
            'video_count', count(*) filter (where priced.content_type = 'video'),
            'short_count', count(*) filter (where priced.content_type = 'shot'),
            'view_count', coalesce(sum(priced.view_count), 0),
            'like_count', coalesce(sum(priced.like_count), 0),
            'estimated_creator_min', case when v_eligibility_status = 'eligible' and v_rate.id is not null
                then coalesce(sum(priced.view_count::numeric / v_rate.base_views_per_unit
                    * priced.gross_min_per_unit
                    * (10000 + priced.engagement_bonus_bps)::numeric / 10000
                    * v_rate.creator_share_bps / 10000), 0) else null end,
            'estimated_creator_max', case when v_eligibility_status = 'eligible' and v_rate.id is not null
                then coalesce(sum(priced.view_count::numeric / v_rate.base_views_per_unit
                    * priced.gross_max_per_unit
                    * (10000 + priced.engagement_bonus_bps)::numeric / 10000
                    * v_rate.creator_share_bps / 10000), 0) else null end
        )
    into v_content, v_totals
    from priced;

    select coalesce(jsonb_agg(jsonb_build_object(
        'currency_code', paid.currency_code,
        'total_reported_revenue', paid.total_revenue,
        'last_30_days_revenue', paid.last_30_days_revenue,
        'paid_event_count', paid.paid_event_count
    ) order by paid.currency_code), '[]'::jsonb)
    into v_actual
    from (
        select
            event.currency_code,
            round(sum(event.value_micros)::numeric / 1000000, 6) as total_revenue,
            round(sum(event.value_micros) filter (where event.received_at >= now() - interval '30 days')::numeric / 1000000, 6) as last_30_days_revenue,
            count(*)::bigint as paid_event_count
        from public.linktube_ad_events as event
        where event.creator_id = v_creator_id
          and event.event_type = 'paid'
          and not event.is_test
          and event.currency_code is not null
        group by event.currency_code
    ) as paid;

    select coalesce(jsonb_agg(jsonb_build_object(
        'id', ledger.id,
        'event_type', ledger.event_type,
        'amount', ledger.amount,
        'currency_code', ledger.currency_code,
        'status', ledger.status,
        'description', ledger.description,
        'occurred_at', ledger.occurred_at
    ) order by ledger.occurred_at desc), '[]'::jsonb)
    into v_ledger
    from (
        select *
        from public.linktube_creator_earnings_ledger as ledger
        where ledger.creator_id = v_creator_id
        order by ledger.occurred_at desc
        limit 100
    ) as ledger;

    return jsonb_build_object(
        'eligibility_status', v_eligibility_status,
        'eligibility_reason', v_eligibility_reason,
        'rate', case when v_rate.id is null then null else jsonb_build_object(
            'rate_version_id', v_rate.id,
            'version_number', v_rate.version_number,
            'rate_name', v_rate.rate_name,
            'currency_code', v_rate.currency_code,
            'base_views_per_unit', v_rate.base_views_per_unit,
            'base_gross_min_per_unit', v_rate.base_gross_min_per_unit,
            'base_gross_max_per_unit', v_rate.base_gross_max_per_unit,
            'creator_share_bps', v_rate.creator_share_bps,
            'platform_share_bps', v_rate.platform_share_bps,
            'effective_from', v_rate.effective_from
        ) end,
        'totals', v_totals,
        'content', v_content,
        'actual_ad_revenue', v_actual,
        'ledger', v_ledger
    );
end;
$function$;

drop function if exists public.get_my_linktube_monetization_dashboard();
create function public.get_my_linktube_monetization_dashboard()
returns table (dashboard jsonb)
language sql
security invoker
set search_path = ''
as $function$
    select private.get_my_linktube_monetization_dashboard();
$function$;
revoke all on function public.get_my_linktube_monetization_dashboard() from public, anon;
grant execute on function public.get_my_linktube_monetization_dashboard() to authenticated;
