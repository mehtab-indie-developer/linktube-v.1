create or replace function private.get_my_linktube_monetization_dashboard_with_revenue_split()
returns jsonb
language plpgsql
security definer
set search_path = ''
as $function$
declare
    v_creator_id uuid := (select auth.uid());
    v_result jsonb;
    v_actual jsonb;
    v_ledger jsonb;
begin
    if v_creator_id is null then
        raise exception 'Sign in to open Creator Monetization.'
            using errcode = '28000';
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

    select coalesce(jsonb_agg(jsonb_build_object(
        'id', ledger.id,
        'event_type', ledger.event_type,
        'amount', ledger.amount,
        'currency_code', ledger.currency_code,
        'status', ledger.status,
        'description', ledger.description,
        'occurred_at', ledger.occurred_at,
        'source_currency_code', ledger.source_currency_code,
        'payout_currency_code', ledger.payout_currency_code,
        'fx_rate', ledger.fx_rate,
        'conversion_fee_amount', ledger.conversion_fee_amount,
        'conversion_fee_currency', ledger.conversion_fee_currency,
        'conversion_fee_bps', ledger.conversion_fee_bps,
        'converted_net_amount', ledger.converted_net_amount,
        'conversion_provider', ledger.conversion_provider
    ) order by ledger.occurred_at desc), '[]'::jsonb)
    into v_ledger
    from (
        select *
        from public.linktube_creator_earnings_ledger as ledger
        where ledger.creator_id = v_creator_id
        order by ledger.occurred_at desc
        limit 100
    ) as ledger;

    v_result := jsonb_set(v_result, '{actual_ad_revenue}', coalesce(v_actual, '[]'::jsonb), true);
    return jsonb_set(v_result, '{ledger}', coalesce(v_ledger, '[]'::jsonb), true);
end;
$function$;
