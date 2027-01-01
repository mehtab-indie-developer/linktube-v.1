
create extension if not exists pg_cron;
create extension if not exists pg_net;

create table if not exists public.linktube_ad_market_daily (
    id uuid primary key default gen_random_uuid(),
    report_date date not null,
    ad_format text not null check (ad_format in (
        'banner','native','interstitial','rewarded','rewarded_interstitial','app_open','other'
    )),
    country_code text not null check (char_length(country_code) between 2 and 8),
    currency_code text not null check (currency_code ~ '^[A-Z]{3}$'),
    impressions bigint not null default 0 check (impressions >= 0),
    estimated_earnings numeric(20,8) not null default 0 check (estimated_earnings >= 0),
    impression_rpm numeric(20,8),
    matched_requests bigint not null default 0 check (matched_requests >= 0),
    clicks bigint not null default 0 check (clicks >= 0),
    impression_ctr numeric(12,8),
    show_rate numeric(12,8),
    reporting_time_zone text not null default 'America/Los_Angeles',
    source text not null default 'admob_network_report',
    fetched_at timestamptz not null default now(),
    raw_report jsonb not null default '{}'::jsonb,
    constraint linktube_ad_market_daily_unique
        unique (report_date, ad_format, country_code, currency_code)
);

create index if not exists linktube_ad_market_daily_format_date_idx
    on public.linktube_ad_market_daily(ad_format, report_date desc, country_code);
create index if not exists linktube_ad_market_daily_date_country_idx
    on public.linktube_ad_market_daily(report_date desc, country_code, ad_format);

create table if not exists public.linktube_ad_market_sync_runs (
    id uuid primary key default gen_random_uuid(),
    status text not null check (status in ('running','success','partial','failed','configuration_required')),
    started_at timestamptz not null default now(),
    finished_at timestamptz,
    report_start_date date,
    report_end_date date,
    report_currency text,
    account_currency text,
    reporting_time_zone text,
    rows_received integer not null default 0,
    rows_upserted integer not null default 0,
    publisher_id text,
    error_message text,
    warnings jsonb not null default '[]'::jsonb
);

create index if not exists linktube_ad_market_sync_runs_started_idx
    on public.linktube_ad_market_sync_runs(started_at desc);

create table if not exists public.linktube_ad_market_conversion_rules (
    id uuid primary key default gen_random_uuid(),
    source_currency text not null check (source_currency ~ '^[A-Z]{3}$'),
    payout_currency text not null check (payout_currency ~ '^[A-Z]{3}$'),
    conversion_fee_bps integer check (conversion_fee_bps between 0 and 10000),
    fixed_fee_amount numeric(18,6) check (fixed_fee_amount is null or fixed_fee_amount >= 0),
    fixed_fee_currency text check (fixed_fee_currency is null or fixed_fee_currency ~ '^[A-Z]{3}$'),
    fee_bearer text not null default 'not_set'
        check (fee_bearer in ('creator','linktube','shared','not_set')),
    provider_name text,
    effective_from timestamptz not null default now(),
    effective_to timestamptz,
    active boolean not null default true,
    notes text,
    created_at timestamptz not null default now(),
    constraint linktube_ad_market_conversion_pair_dates
        check (source_currency <> payout_currency and (effective_to is null or effective_to > effective_from))
);

create unique index if not exists linktube_ad_market_conversion_one_active_pair
    on public.linktube_ad_market_conversion_rules(source_currency, payout_currency)
    where active and effective_to is null;

alter table public.linktube_creator_earnings_ledger
    add column if not exists source_currency_code text
        check (source_currency_code is null or source_currency_code ~ '^[A-Z]{3}$'),
    add column if not exists payout_currency_code text
        check (payout_currency_code is null or payout_currency_code ~ '^[A-Z]{3}$'),
    add column if not exists fx_rate numeric(24,12)
        check (fx_rate is null or fx_rate > 0),
    add column if not exists conversion_fee_amount numeric(18,6)
        check (conversion_fee_amount is null or conversion_fee_amount >= 0),
    add column if not exists conversion_fee_currency text
        check (conversion_fee_currency is null or conversion_fee_currency ~ '^[A-Z]{3}$'),
    add column if not exists conversion_fee_bps integer
        check (conversion_fee_bps is null or conversion_fee_bps between 0 and 10000),
    add column if not exists converted_net_amount numeric(18,6)
        check (converted_net_amount is null or converted_net_amount >= 0),
    add column if not exists conversion_provider text;

comment on table public.linktube_ad_market_daily is
'Daily AdMob Network report facts grouped by AdMob ad-unit format and country. Earnings and impression RPM remain in the AdMob account reporting/payment currency returned by the account API.';
comment on table public.linktube_ad_market_conversion_rules is
'Optional, explicitly configured payout FX/conversion fee rules. No default fee is assumed; actual provider/bank fees must be recorded from the payout transaction.';
comment on column public.linktube_creator_earnings_ledger.source_currency_code is
'Original AdMob/ledger currency before any payout conversion.';
comment on column public.linktube_creator_earnings_ledger.payout_currency_code is
'Currency actually paid to the creator, if different from the source currency.';
comment on column public.linktube_creator_earnings_ledger.fx_rate is
'The actual FX rate used by the payout provider for this transaction, not a guessed market rate.';
comment on column public.linktube_creator_earnings_ledger.conversion_fee_amount is
'Actual payout conversion fee assessed by the bank or payout provider. Kept separate from the 71/29 revenue split.';

alter table public.linktube_ad_market_daily enable row level security;
alter table public.linktube_ad_market_sync_runs enable row level security;
alter table public.linktube_ad_market_conversion_rules enable row level security;

revoke all on public.linktube_ad_market_daily from anon, authenticated;
revoke all on public.linktube_ad_market_sync_runs from anon, authenticated;
revoke all on public.linktube_ad_market_conversion_rules from anon, authenticated;
grant all on public.linktube_ad_market_daily to service_role;
grant all on public.linktube_ad_market_sync_runs to service_role;
grant all on public.linktube_ad_market_conversion_rules to service_role;

-- Retire the old static view-count estimate. The new model is based on AdMob
-- daily eCPM by format and LinkTube-attributed ad impressions.
update public.linktube_monetization_rate_versions
   set status = 'retired',
       effective_to = coalesce(effective_to, now()),
       notes = concat_ws(E'\n', notes, 'Retired: replaced by daily AdMob format-level reporting.')
 where status = 'active';

create or replace function public.get_linktube_ad_market_sync_config(p_sync_token text)
returns jsonb
language plpgsql
security definer
set search_path = ''
as $function$
declare
    v_expected_token text;
begin
    select secret.decrypted_secret
      into v_expected_token
      from vault.decrypted_secrets as secret
     where secret.name = 'linktube_ad_market_sync_token'
     limit 1;

    if v_expected_token is null or p_sync_token is null
       or extensions.digest(convert_to(v_expected_token, 'UTF8'), 'sha256')
          <> extensions.digest(convert_to(p_sync_token, 'UTF8'), 'sha256') then
        raise exception 'Invalid LinkTube Ad Market sync token.' using errcode = '42501';
    end if;

    return jsonb_build_object(
        'publisher_id', (select secret.decrypted_secret from vault.decrypted_secrets as secret where secret.name = 'linktube_admob_publisher_id' limit 1),
        'client_id', (select secret.decrypted_secret from vault.decrypted_secrets as secret where secret.name = 'linktube_admob_oauth_client_id' limit 1),
        'client_secret', (select secret.decrypted_secret from vault.decrypted_secrets as secret where secret.name = 'linktube_admob_oauth_client_secret' limit 1),
        'refresh_token', (select secret.decrypted_secret from vault.decrypted_secrets as secret where secret.name = 'linktube_admob_oauth_refresh_token' limit 1)
    );
end;
$function$;

revoke all on function public.get_linktube_ad_market_sync_config(text) from public, anon, authenticated;
grant execute on function public.get_linktube_ad_market_sync_config(text) to service_role;

create or replace function public.get_linktube_ad_market_admin_dashboard()
returns table(dashboard jsonb)
language plpgsql
stable
security definer
set search_path = ''
as $function$
declare
    v_metadata jsonb := coalesce((select auth.jwt() -> 'app_metadata'), '{}'::jsonb);
begin
    if auth.uid() is null
       or not (
           coalesce(v_metadata ->> 'role', '') = 'admin'
           or coalesce(v_metadata ->> 'linktube_admin', 'false') = 'true'
       ) then
        raise exception 'LinkTube administrator access is required.' using errcode = '42501';
    end if;

    return query
    select jsonb_build_object(
        'account_currency', (
            select daily.currency_code
            from public.linktube_ad_market_daily as daily
            order by daily.report_date desc, daily.fetched_at desc
            limit 1
        ),
        'last_sync', (
            select jsonb_build_object(
                'status', run.status,
                'started_at', run.started_at,
                'finished_at', run.finished_at,
                'report_start_date', run.report_start_date,
                'report_end_date', run.report_end_date,
                'report_currency', run.report_currency,
                'account_currency', run.account_currency,
                'reporting_time_zone', run.reporting_time_zone,
                'rows_received', run.rows_received,
                'rows_upserted', run.rows_upserted,
                'error_message', run.error_message,
                'warnings', run.warnings
            )
            from public.linktube_ad_market_sync_runs as run
            order by run.started_at desc
            limit 1
        ),
        'formats', coalesce((
            select jsonb_agg(to_jsonb(format_row) order by format_row.ad_format)
            from (
                select
                    daily.ad_format,
                    daily.currency_code,
                    coalesce(sum(daily.impressions) filter (where daily.report_date >= current_date - 1), 0)::bigint as impressions_1d,
                    coalesce(sum(daily.estimated_earnings) filter (where daily.report_date >= current_date - 1), 0)::numeric(20,8) as earnings_1d,
                    case when coalesce(sum(daily.impressions) filter (where daily.report_date >= current_date - 1), 0) > 0
                         then round(
                             coalesce(sum(daily.estimated_earnings) filter (where daily.report_date >= current_date - 1), 0)
                             * 1000 / nullif(sum(daily.impressions) filter (where daily.report_date >= current_date - 1), 0), 8
                         ) else null end as ecpm_1d,
                    coalesce(sum(daily.impressions) filter (where daily.report_date >= current_date - 6), 0)::bigint as impressions_7d,
                    coalesce(sum(daily.estimated_earnings) filter (where daily.report_date >= current_date - 6), 0)::numeric(20,8) as earnings_7d,
                    case when coalesce(sum(daily.impressions) filter (where daily.report_date >= current_date - 6), 0) > 0
                         then round(
                             coalesce(sum(daily.estimated_earnings) filter (where daily.report_date >= current_date - 6), 0)
                             * 1000 / nullif(sum(daily.impressions) filter (where daily.report_date >= current_date - 6), 0), 8
                         ) else null end as ecpm_7d,
                    coalesce(sum(daily.impressions) filter (where daily.report_date >= current_date - 29), 0)::bigint as impressions_30d,
                    coalesce(sum(daily.estimated_earnings) filter (where daily.report_date >= current_date - 29), 0)::numeric(20,8) as earnings_30d,
                    case when coalesce(sum(daily.impressions) filter (where daily.report_date >= current_date - 29), 0) > 0
                         then round(
                             coalesce(sum(daily.estimated_earnings) filter (where daily.report_date >= current_date - 29), 0)
                             * 1000 / nullif(sum(daily.impressions) filter (where daily.report_date >= current_date - 29), 0), 8
                         ) else null end as ecpm_30d,
                    max(daily.report_date) as latest_report_date,
                    max(daily.fetched_at) as last_fetched_at
                from public.linktube_ad_market_daily as daily
                where daily.report_date >= current_date - 29
                group by daily.ad_format, daily.currency_code
            ) as format_row
        ), '[]'::jsonb),
        'countries', coalesce((
            select jsonb_agg(to_jsonb(country_row) order by country_row.country_code, country_row.ad_format)
            from (
                select
                    daily.country_code,
                    daily.ad_format,
                    daily.currency_code,
                    coalesce(sum(daily.impressions) filter (where daily.report_date >= current_date - 6), 0)::bigint as impressions_7d,
                    coalesce(sum(daily.estimated_earnings) filter (where daily.report_date >= current_date - 6), 0)::numeric(20,8) as earnings_7d,
                    case when coalesce(sum(daily.impressions) filter (where daily.report_date >= current_date - 6), 0) > 0
                         then round(
                             coalesce(sum(daily.estimated_earnings) filter (where daily.report_date >= current_date - 6), 0)
                             * 1000 / nullif(sum(daily.impressions) filter (where daily.report_date >= current_date - 6), 0), 8
                         ) else null end as ecpm_7d,
                    max(daily.report_date) as latest_report_date
                from public.linktube_ad_market_daily as daily
                where daily.report_date >= current_date - 29
                group by daily.country_code, daily.ad_format, daily.currency_code
            ) as country_row
        ), '[]'::jsonb),
        'conversion_rules', coalesce((
            select jsonb_agg(jsonb_build_object(
                'source_currency', rule.source_currency,
                'payout_currency', rule.payout_currency,
                'conversion_fee_bps', rule.conversion_fee_bps,
                'fixed_fee_amount', rule.fixed_fee_amount,
                'fixed_fee_currency', rule.fixed_fee_currency,
                'fee_bearer', rule.fee_bearer,
                'provider_name', rule.provider_name,
                'effective_from', rule.effective_from,
                'notes', rule.notes
            ) order by rule.source_currency, rule.payout_currency)
            from public.linktube_ad_market_conversion_rules as rule
            where rule.active and rule.effective_from <= now()
              and (rule.effective_to is null or rule.effective_to > now())
        ), '[]'::jsonb),
        'revenue_split', jsonb_build_object('creator_percent', 71, 'linktube_percent', 29),
        'fx_disclosure', 'AdMob reporting currency is kept separate from creator payout currency. Actual exchange rates and bank/provider conversion fees are recorded from payout confirmations; no fee is assumed when none is configured.'
    );
end;
$function$;

revoke all on function public.get_linktube_ad_market_admin_dashboard() from public, anon, authenticated;
grant execute on function public.get_linktube_ad_market_admin_dashboard() to authenticated;

create or replace function public.get_my_linktube_creator_ad_format_summary()
returns table(summary jsonb)
language plpgsql
stable
security definer
set search_path = ''
as $function$
declare
    v_creator_id uuid := (select auth.uid());
    v_eligibility text;
begin
    if v_creator_id is null then
        raise exception 'Sign in to view creator advertising data.' using errcode = '28000';
    end if;

    select coalesce(eligibility.status, 'not_reviewed')
      into v_eligibility
      from (select 1) as seed
      left join public.linktube_creator_monetization_eligibility as eligibility
        on eligibility.creator_id = v_creator_id;

    return query
    with market_rates as (
        select
            daily.ad_format,
            daily.currency_code,
            sum(daily.estimated_earnings) / nullif(sum(daily.impressions), 0) * 1000 as ecpm_7d,
            sum(daily.impressions)::bigint as network_impressions_7d,
            max(daily.report_date) as latest_report_date,
            max(daily.fetched_at) as last_fetched_at
        from public.linktube_ad_market_daily as daily
        where daily.report_date >= current_date - 6
          and daily.report_date < current_date
        group by daily.ad_format, daily.currency_code
    ),
    creator_impressions as (
        select
            event.ad_format,
            count(distinct event.ad_instance_id)::bigint as attributed_impressions_7d
        from public.linktube_ad_events as event
        where event.creator_id = v_creator_id
          and event.event_type = 'impression'
          and not event.is_test
          and event.received_at >= now() - interval '7 days'
        group by event.ad_format
    ),
    paid_actual as (
        select
            event.ad_format,
            event.currency_code,
            count(distinct event.ad_instance_id)::bigint as paid_event_count_30d,
            round(coalesce(sum(event.value_micros), 0)::numeric / 1000000, 6) as gross_reported_30d,
            round(coalesce(sum(event.value_micros::numeric * event.creator_share_bps_at_event / 10000), 0) / 1000000, 6) as creator_reported_30d,
            round(coalesce(sum(event.value_micros::numeric * event.platform_share_bps_at_event / 10000), 0) / 1000000, 6) as linktube_reported_30d
        from public.linktube_ad_events as event
        where event.creator_id = v_creator_id
          and event.event_type = 'paid'
          and not event.is_test
          and event.received_at >= now() - interval '30 days'
          and event.currency_code is not null
        group by event.ad_format, event.currency_code
    ),
    estimates as (
        select
            market.ad_format,
            market.currency_code,
            coalesce(impressions.attributed_impressions_7d, 0)::bigint as attributed_impressions_7d,
            market.ecpm_7d,
            market.network_impressions_7d,
            market.latest_report_date,
            market.last_fetched_at,
            case when v_eligibility = 'eligible' and market.ecpm_7d is not null
                 then round(coalesce(impressions.attributed_impressions_7d, 0)::numeric * market.ecpm_7d / 1000, 6)
                 else null end as estimated_gross_7d,
            case when v_eligibility = 'eligible' and market.ecpm_7d is not null
                 then round(coalesce(impressions.attributed_impressions_7d, 0)::numeric * market.ecpm_7d / 1000 * 0.71, 6)
                 else null end as estimated_creator_share_7d,
            case when v_eligibility = 'eligible' and market.ecpm_7d is not null
                 then round(coalesce(impressions.attributed_impressions_7d, 0)::numeric * market.ecpm_7d / 1000 * 0.29, 6)
                 else null end as estimated_linktube_share_7d
        from market_rates as market
        left join creator_impressions as impressions
          on impressions.ad_format = market.ad_format
    )
    select jsonb_build_object(
        'eligibility_status', v_eligibility,
        'estimate_basis', 'LinkTube-attributed ad impressions multiplied by the latest seven-day AdMob network eCPM for that ad format. This is an estimate, not a payable amount.',
        'estimated_formats', coalesce((
            select jsonb_agg(jsonb_build_object(
                'ad_format', estimates.ad_format,
                'currency_code', estimates.currency_code,
                'attributed_impressions_7d', estimates.attributed_impressions_7d,
                'network_impressions_7d', estimates.network_impressions_7d,
                'network_ecpm_7d', estimates.ecpm_7d,
                'estimated_gross_7d', estimates.estimated_gross_7d,
                'estimated_creator_share_7d', estimates.estimated_creator_share_7d,
                'estimated_linktube_share_7d', estimates.estimated_linktube_share_7d,
                'latest_report_date', estimates.latest_report_date,
                'last_fetched_at', estimates.last_fetched_at
            ) order by estimates.ad_format)
            from estimates
        ), '[]'::jsonb),
        'reported_paid_formats', coalesce((
            select jsonb_agg(jsonb_build_object(
                'ad_format', paid.ad_format,
                'currency_code', paid.currency_code,
                'paid_event_count_30d', paid.paid_event_count_30d,
                'gross_reported_30d', paid.gross_reported_30d,
                'creator_reported_30d', paid.creator_reported_30d,
                'linktube_reported_30d', paid.linktube_reported_30d
            ) order by paid.ad_format, paid.currency_code)
            from paid_actual as paid
        ), '[]'::jsonb)
    ) as summary;
end;
$function$;

revoke all on function public.get_my_linktube_creator_ad_format_summary() from public, anon, authenticated;
grant execute on function public.get_my_linktube_creator_ad_format_summary() to authenticated;

-- This creates a private scheduler token and stores only non-public endpoints
-- and public publishable key values in Vault. AdMob OAuth secrets are added
-- by the operator after completing Google's OAuth consent flow.
do $vault$
begin
    if not exists (select 1 from vault.secrets where name = 'linktube_ad_market_sync_token') then
        perform vault.create_secret(
            encode(extensions.gen_random_bytes(32), 'hex'),
            'linktube_ad_market_sync_token',
            'Private bearer token for the scheduled LinkTube Ad Market sync.',
            null::uuid
        );
    end if;

    if not exists (select 1 from vault.secrets where name = 'linktube_ad_market_project_url') then
        perform vault.create_secret(
            'https://kvlwgoskzhfaxrawfczv.supabase.co',
            'linktube_ad_market_project_url',
            'Supabase project URL used by the scheduled LinkTube Ad Market sync.',
            null::uuid
        );
    end if;

    if not exists (select 1 from vault.secrets where name = 'linktube_ad_market_publishable_key') then
        perform vault.create_secret(
            'sb_publishable_e98WkkVXH6A9okQbQrW65w_DCfNbg3F',
            'linktube_ad_market_publishable_key',
            'Public publishable key used only to route the scheduled Edge Function request.',
            null::uuid
        );
    end if;
end;
$vault$;

do $schedule$
declare
    v_job_id bigint;
begin
    select jobid into v_job_id
      from cron.job
     where jobname = 'linktube-ad-market-daily-sync'
     limit 1;

    if v_job_id is not null then
        perform cron.unschedule(v_job_id);
    end if;

    perform cron.schedule(
        'linktube-ad-market-daily-sync',
        '15 9 * * *',
        $cron$
        select net.http_post(
            url := (select decrypted_secret from vault.decrypted_secrets where name = 'linktube_ad_market_project_url')
                   || '/functions/v1/linktube-ad-market-sync',
            headers := jsonb_build_object(
                'Content-Type', 'application/json',
                'apikey', (select decrypted_secret from vault.decrypted_secrets where name = 'linktube_ad_market_publishable_key'),
                'x-linktube-sync-token', (select decrypted_secret from vault.decrypted_secrets where name = 'linktube_ad_market_sync_token')
            ),
            body := jsonb_build_object('trigger', 'daily-schedule')
        ) as request_id;
        $cron$
    );
end;
$schedule$;
