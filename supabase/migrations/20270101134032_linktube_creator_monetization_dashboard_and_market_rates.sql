create table if not exists public.linktube_monetization_rate_versions (
    id uuid primary key default gen_random_uuid(),
    version_number bigint generated always as identity unique,
    rate_name text not null default 'Standard market estimate',
    currency_code text not null default 'INR' check (currency_code ~ '^[A-Z]{3}$'),
    base_views_per_unit integer not null default 2000 check (base_views_per_unit > 0),
    base_gross_min_per_unit numeric(14,4) not null default 10 check (base_gross_min_per_unit >= 0),
    base_gross_max_per_unit numeric(14,4) not null default 50 check (base_gross_max_per_unit >= base_gross_min_per_unit),
    creator_share_bps integer not null default 7100 check (creator_share_bps between 0 and 10000),
    platform_share_bps integer not null default 2900 check (platform_share_bps between 0 and 10000),
    status text not null default 'draft' check (status in ('draft','active','retired')),
    effective_from timestamptz not null default now(),
    effective_to timestamptz,
    created_by uuid references auth.users(id) on delete set null,
    created_at timestamptz not null default now(),
    notes text,
    constraint linktube_monetization_rate_share_total_check check (creator_share_bps + platform_share_bps = 10000),
    constraint linktube_monetization_rate_dates_check check (effective_to is null or effective_to > effective_from)
);

create unique index if not exists linktube_one_active_monetization_rate
    on public.linktube_monetization_rate_versions ((status))
    where status = 'active';

create table if not exists public.linktube_monetization_category_rates (
    id uuid primary key default gen_random_uuid(),
    rate_version_id uuid not null references public.linktube_monetization_rate_versions(id) on delete cascade,
    category_key text not null check (char_length(btrim(category_key)) between 1 and 64),
    gross_min_per_unit numeric(14,4) check (gross_min_per_unit is null or gross_min_per_unit >= 0),
    gross_max_per_unit numeric(14,4) check (gross_max_per_unit is null or gross_max_per_unit >= 0),
    engagement_threshold_likes_per_1000 numeric(10,3) check (
        engagement_threshold_likes_per_1000 is null or engagement_threshold_likes_per_1000 >= 0
    ),
    engagement_bonus_bps integer not null default 0 check (engagement_bonus_bps between 0 and 10000),
    created_at timestamptz not null default now(),
    constraint linktube_monetization_category_key_unique unique (rate_version_id, category_key),
    constraint linktube_monetization_category_rate_range_check check (
        gross_min_per_unit is null or gross_max_per_unit is null or gross_max_per_unit >= gross_min_per_unit
    ),
    constraint linktube_monetization_category_bonus_requires_threshold check (
        engagement_bonus_bps = 0 or engagement_threshold_likes_per_1000 is not null
    )
);

create table if not exists public.linktube_creator_monetization_eligibility (
    creator_id uuid primary key references auth.users(id) on delete cascade,
    status text not null default 'not_reviewed'
        check (status in ('not_reviewed','eligible','paused','rejected')),
    reason text,
    reviewed_by uuid references auth.users(id) on delete set null,
    reviewed_at timestamptz,
    effective_from timestamptz,
    updated_at timestamptz not null default now(),
    constraint linktube_creator_eligibility_review_check check (
        status = 'not_reviewed' or reviewed_at is not null
    )
);

create table if not exists public.linktube_creator_earnings_ledger (
    id uuid primary key default gen_random_uuid(),
    creator_id uuid not null references auth.users(id) on delete cascade,
    event_type text not null
        check (event_type in ('reported_ad_revenue','estimate_adjustment','admin_adjustment','payout','reversal')),
    amount numeric(18,6) not null,
    currency_code text not null check (currency_code ~ '^[A-Z]{3}$'),
    status text not null
        check (status in ('estimated','pending','approved','paid','reversed')),
    description text not null default '',
    content_id uuid references public.creator_content(id) on delete set null,
    ad_event_id uuid references public.linktube_ad_events(id) on delete set null,
    rate_version_id uuid references public.linktube_monetization_rate_versions(id) on delete set null,
    occurred_at timestamptz not null default now(),
    created_at timestamptz not null default now(),
    metadata jsonb not null default '{}'::jsonb
);

create unique index if not exists linktube_creator_ledger_ad_event_unique
    on public.linktube_creator_earnings_ledger(ad_event_id)
    where ad_event_id is not null;
create index if not exists linktube_creator_ledger_creator_date_idx
    on public.linktube_creator_earnings_ledger(creator_id, occurred_at desc);
create index if not exists linktube_rate_versions_active_idx
    on public.linktube_monetization_rate_versions(status, effective_from desc);

comment on table public.linktube_monetization_rate_versions is
'Versioned gross market estimate configuration. Amounts are gross estimates per configured view unit; creator share and LinkTube share are stored in basis points.';
comment on table public.linktube_monetization_category_rates is
'Optional per-topic overrides for market estimate rates and like-engagement thresholds. A category_key of * is the fallback.';
comment on table public.linktube_creator_monetization_eligibility is
'Server-managed creator eligibility. Creators are not monetized unless status is eligible.';
comment on table public.linktube_creator_earnings_ledger is
'Append-only financial ledger for reported ad revenue, adjustments and actual payouts. Estimates are not withdrawable until approved.';

alter table public.linktube_monetization_rate_versions enable row level security;
alter table public.linktube_monetization_category_rates enable row level security;
alter table public.linktube_creator_monetization_eligibility enable row level security;
alter table public.linktube_creator_earnings_ledger enable row level security;

revoke all on public.linktube_monetization_rate_versions from anon, authenticated;
revoke all on public.linktube_monetization_category_rates from anon, authenticated;
revoke all on public.linktube_creator_monetization_eligibility from anon, authenticated;
revoke all on public.linktube_creator_earnings_ledger from anon, authenticated;

grant select on public.linktube_monetization_rate_versions to authenticated;
grant select on public.linktube_monetization_category_rates to authenticated;
grant select on public.linktube_creator_monetization_eligibility to authenticated;
grant select on public.linktube_creator_earnings_ledger to authenticated;
grant all on public.linktube_monetization_rate_versions to service_role;
grant all on public.linktube_monetization_category_rates to service_role;
grant all on public.linktube_creator_monetization_eligibility to service_role;
grant all on public.linktube_creator_earnings_ledger to service_role;

drop policy if exists "Authenticated users can read active LinkTube market rates" on public.linktube_monetization_rate_versions;
create policy "Authenticated users can read active LinkTube market rates"
    on public.linktube_monetization_rate_versions for select to authenticated
    using (status = 'active' and effective_from <= now() and (effective_to is null or effective_to > now()));

drop policy if exists "Authenticated users can read active LinkTube category rates" on public.linktube_monetization_category_rates;
create policy "Authenticated users can read active LinkTube category rates"
    on public.linktube_monetization_category_rates for select to authenticated
    using (exists (
        select 1 from public.linktube_monetization_rate_versions as rate
        where rate.id = rate_version_id and rate.status = 'active'
          and rate.effective_from <= now() and (rate.effective_to is null or rate.effective_to > now())
    ));

drop policy if exists "Creators can read their own monetization eligibility" on public.linktube_creator_monetization_eligibility;
create policy "Creators can read their own monetization eligibility"
    on public.linktube_creator_monetization_eligibility for select to authenticated
    using (creator_id = (select auth.uid()));

drop policy if exists "Creators can read their own earnings ledger" on public.linktube_creator_earnings_ledger;
create policy "Creators can read their own earnings ledger"
    on public.linktube_creator_earnings_ledger for select to authenticated
    using (creator_id = (select auth.uid()));

insert into public.linktube_monetization_rate_versions (
    rate_name, currency_code, base_views_per_unit, base_gross_min_per_unit,
    base_gross_max_per_unit, creator_share_bps, platform_share_bps,
    status, effective_from, notes
)
select 'Initial market estimate', 'INR', 2000, 10, 50, 7100, 2900, 'active', now(),
       'Initial configurable gross estimate supplied for the LinkTube launch model. This is an estimate, not a guaranteed ad yield.'
where not exists (select 1 from public.linktube_monetization_rate_versions where status = 'active');

insert into public.linktube_monetization_category_rates (
    rate_version_id, category_key, gross_min_per_unit, gross_max_per_unit,
    engagement_threshold_likes_per_1000, engagement_bonus_bps
)
select id, '*', null, null, null, 0
from public.linktube_monetization_rate_versions as rate
where rate.status = 'active'
  and not exists (
      select 1 from public.linktube_monetization_category_rates as existing
      where existing.rate_version_id = rate.id and existing.category_key = '*'
  );

create or replace function private.get_my_linktube_monetization_dashboard()
returns jsonb language plpgsql security definer set search_path = ''
as $function$
begin
    if auth.uid() is null then
        raise exception 'Sign in to open Creator Monetization.' using errcode = '28000';
    end if;
    return '{}'::jsonb;
end;
$function$;
revoke all on function private.get_my_linktube_monetization_dashboard() from public, anon;
grant usage on schema private to authenticated;
grant execute on function private.get_my_linktube_monetization_dashboard() to authenticated;

create or replace function public.get_my_linktube_monetization_dashboard()
returns jsonb language sql security invoker set search_path = ''
as $function$
    select private.get_my_linktube_monetization_dashboard();
$function$;
revoke all on function public.get_my_linktube_monetization_dashboard() from public, anon;
grant execute on function public.get_my_linktube_monetization_dashboard() to authenticated;
