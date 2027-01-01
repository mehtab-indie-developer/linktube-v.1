create table public.user_passes (
    user_id uuid primary key references auth.users(id) on delete cascade,
    plan_tier text not null default 'free'
        check (plan_tier in ('free', 'black', 'golden', 'purple')),
    status text not null default 'active'
        check (status in ('active', 'pending', 'expired', 'cancelled')),
    starts_at timestamptz not null default now(),
    expires_at timestamptz,
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now(),
    constraint user_passes_expiry_after_start
        check (expires_at is null or expires_at > starts_at)
);

comment on table public.user_passes is
'Server-managed LinkTube Pass entitlement. Missing rows and expired/inactive rows are treated as Free. Client users may read only their own row; trusted backend/admin processes manage entitlements.';
comment on column public.user_passes.plan_tier is
'free=10, black=50, golden=100, purple=unlimited daily downloads. Black/Golden/Purple map to the existing LinkTube Pass badge artwork.';

create table public.user_daily_download_usage (
    user_id uuid not null references auth.users(id) on delete cascade,
    usage_date date not null,
    download_count integer not null default 0 check (download_count >= 0),
    reserved_count integer not null default 0 check (reserved_count >= 0),
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now(),
    primary key (user_id, usage_date)
);

comment on table public.user_daily_download_usage is
'Per-user download usage by Asia/Kolkata calendar date. Successful downloads and in-flight reservations are tracked separately.';

create table public.user_download_history (
    id uuid primary key default gen_random_uuid(),
    user_id uuid not null references auth.users(id) on delete cascade,
    usage_date date not null,
    download_type text not null
        check (download_type in ('meme_png', 'video', 'short', 'audio', 'other')),
    content_id text,
    content_title text check (content_title is null or char_length(content_title) <= 180),
    mime_type text,
    status text not null default 'reserved'
        check (status in ('reserved', 'completed', 'failed', 'expired')),
    failure_reason text,
    created_at timestamptz not null default now(),
    completed_at timestamptz,
    foreign key (user_id, usage_date)
        references public.user_daily_download_usage(user_id, usage_date)
        on delete cascade
);

create index user_download_history_user_created_idx
    on public.user_download_history (user_id, created_at desc);
create index user_download_history_pending_idx
    on public.user_download_history (user_id, usage_date, created_at)
    where status = 'reserved';

alter table public.user_passes enable row level security;
alter table public.user_daily_download_usage enable row level security;
alter table public.user_download_history enable row level security;

create policy "Users can read their own LinkTube Pass"
    on public.user_passes for select to authenticated
    using ((select auth.uid()) = user_id);

create policy "Users can read their own daily download usage"
    on public.user_daily_download_usage for select to authenticated
    using ((select auth.uid()) = user_id);

create policy "Users can read their own download history"
    on public.user_download_history for select to authenticated
    using ((select auth.uid()) = user_id);

revoke all on table public.user_passes from anon, authenticated;
revoke all on table public.user_daily_download_usage from anon, authenticated;
revoke all on table public.user_download_history from anon, authenticated;
grant select on table public.user_passes to authenticated;
grant select on table public.user_daily_download_usage to authenticated;
grant select on table public.user_download_history to authenticated;
grant all on table public.user_passes to service_role;
grant all on table public.user_daily_download_usage to service_role;
grant all on table public.user_download_history to service_role;

create or replace function public.start_linktube_download(
    p_download_type text,
    p_content_id text default null,
    p_content_title text default null,
    p_mime_type text default null
)
returns table (
    allowed boolean,
    reservation_id uuid,
    plan_tier text,
    daily_limit integer,
    used_count integer,
    reserved_count integer,
    remaining_count integer
)
language plpgsql
security definer
set search_path = ''
as $$
declare
    v_user_id uuid := auth.uid();
    v_now timestamptz := clock_timestamp();
    v_usage_date date := (timezone('Asia/Kolkata', v_now))::date;
    v_tier text;
    v_limit integer;
    v_usage public.user_daily_download_usage%rowtype;
    v_reserved integer;
    v_reservation_id uuid;
begin
    if v_user_id is null then
        raise exception 'Sign in to download with your LinkTube daily allowance.'
            using errcode = '28000';
    end if;

    if p_download_type not in ('meme_png', 'video', 'short', 'audio', 'other') then
        raise exception 'Unsupported LinkTube download type.' using errcode = '22023';
    end if;

    select up.plan_tier
      into v_tier
      from public.user_passes as up
     where up.user_id = v_user_id
       and up.status = 'active'
       and up.starts_at <= v_now
       and (up.expires_at is null or up.expires_at > v_now)
     order by up.updated_at desc
     limit 1;

    v_tier := coalesce(v_tier, 'free');
    v_limit := case v_tier
        when 'black' then 50
        when 'golden' then 100
        when 'purple' then null
        else 10
    end;

    insert into public.user_daily_download_usage (user_id, usage_date)
    values (v_user_id, v_usage_date)
    on conflict (user_id, usage_date) do nothing;

    select *
      into v_usage
      from public.user_daily_download_usage as usage
     where usage.user_id = v_user_id
       and usage.usage_date = v_usage_date
     for update;

    update public.user_download_history as history
       set status = 'expired',
           failure_reason = 'Reservation expired before the download completed.'
     where history.user_id = v_user_id
       and history.usage_date = v_usage_date
       and history.status = 'reserved'
       and history.created_at < v_now - interval '12 hours';

    select count(*)::integer
      into v_reserved
      from public.user_download_history as history
     where history.user_id = v_user_id
       and history.usage_date = v_usage_date
       and history.status = 'reserved';

    update public.user_daily_download_usage as usage
       set reserved_count = v_reserved,
           updated_at = v_now
     where usage.user_id = v_user_id
       and usage.usage_date = v_usage_date;

    select *
      into v_usage
      from public.user_daily_download_usage as usage
     where usage.user_id = v_user_id
       and usage.usage_date = v_usage_date;

    if v_limit is not null and (v_usage.download_count + v_reserved) >= v_limit then
        return query
        select false, null::uuid, v_tier, v_limit,
               v_usage.download_count, v_reserved,
               greatest(v_limit - v_usage.download_count - v_reserved, 0);
        return;
    end if;

    insert into public.user_download_history (
        user_id, usage_date, download_type, content_id,
        content_title, mime_type, status
    )
    values (
        v_user_id, v_usage_date, p_download_type,
        nullif(left(coalesce(p_content_id, ''), 200), ''),
        nullif(left(coalesce(p_content_title, ''), 180), ''),
        nullif(left(coalesce(p_mime_type, ''), 100), ''),
        'reserved'
    )
    returning id into v_reservation_id;

    update public.user_daily_download_usage as usage
       set reserved_count = v_reserved + 1,
           updated_at = v_now
     where usage.user_id = v_user_id
       and usage.usage_date = v_usage_date;

    return query
    select true, v_reservation_id, v_tier, v_limit,
           v_usage.download_count, v_reserved + 1,
           case when v_limit is null then null
                else greatest(v_limit - v_usage.download_count - v_reserved - 1, 0)
           end;
end;
$$;

create or replace function public.complete_linktube_download(p_reservation_id uuid)
returns table (completed boolean)
language plpgsql
security definer
set search_path = ''
as $$
declare
    v_user_id uuid := auth.uid();
    v_history public.user_download_history%rowtype;
begin
    if v_user_id is null then
        raise exception 'Sign in to complete a LinkTube download.'
            using errcode = '28000';
    end if;

    select *
      into v_history
      from public.user_download_history as history
     where history.id = p_reservation_id
       and history.user_id = v_user_id
     for update;

    if not found then
        return query select false;
        return;
    end if;

    if v_history.status = 'completed' then
        return query select true;
        return;
    end if;

    if v_history.status <> 'reserved' then
        return query select false;
        return;
    end if;

    update public.user_daily_download_usage as usage
       set reserved_count = greatest(usage.reserved_count - 1, 0),
           download_count = usage.download_count + 1,
           updated_at = clock_timestamp()
     where usage.user_id = v_user_id
       and usage.usage_date = v_history.usage_date;

    update public.user_download_history as history
       set status = 'completed',
           completed_at = clock_timestamp(),
           failure_reason = null
     where history.id = p_reservation_id
       and history.user_id = v_user_id;

    return query select true;
end;
$$;

create or replace function public.cancel_linktube_download(p_reservation_id uuid)
returns table (cancelled boolean)
language plpgsql
security definer
set search_path = ''
as $$
declare
    v_user_id uuid := auth.uid();
    v_history public.user_download_history%rowtype;
begin
    if v_user_id is null then
        raise exception 'Sign in to cancel a LinkTube download.'
            using errcode = '28000';
    end if;

    select *
      into v_history
      from public.user_download_history as history
     where history.id = p_reservation_id
       and history.user_id = v_user_id
     for update;

    if not found or v_history.status <> 'reserved' then
        return query select false;
        return;
    end if;

    update public.user_daily_download_usage as usage
       set reserved_count = greatest(usage.reserved_count - 1, 0),
           updated_at = clock_timestamp()
     where usage.user_id = v_user_id
       and usage.usage_date = v_history.usage_date;

    update public.user_download_history as history
       set status = 'failed',
           failure_reason = 'Download did not complete.'
     where history.id = p_reservation_id
       and history.user_id = v_user_id;

    return query select true;
end;
$$;

create or replace function public.get_linktube_download_usage()
returns table (
    plan_tier text,
    used_count integer,
    reserved_count integer,
    daily_limit integer,
    remaining_count integer
)
language plpgsql
security definer
set search_path = ''
as $$
declare
    v_user_id uuid := auth.uid();
    v_now timestamptz := clock_timestamp();
    v_usage_date date := (timezone('Asia/Kolkata', v_now))::date;
    v_tier text;
    v_limit integer;
    v_used integer := 0;
    v_reserved integer := 0;
begin
    if v_user_id is null then
        raise exception 'Sign in to view your LinkTube download allowance.'
            using errcode = '28000';
    end if;

    select up.plan_tier
      into v_tier
      from public.user_passes as up
     where up.user_id = v_user_id
       and up.status = 'active'
       and up.starts_at <= v_now
       and (up.expires_at is null or up.expires_at > v_now)
     order by up.updated_at desc
     limit 1;

    v_tier := coalesce(v_tier, 'free');
    v_limit := case v_tier
        when 'black' then 50
        when 'golden' then 100
        when 'purple' then null
        else 10
    end;

    select usage.download_count, usage.reserved_count
      into v_used, v_reserved
      from public.user_daily_download_usage as usage
     where usage.user_id = v_user_id
       and usage.usage_date = v_usage_date;

    v_used := coalesce(v_used, 0);
    v_reserved := coalesce(v_reserved, 0);

    return query
    select v_tier, v_used, v_reserved, v_limit,
           case when v_limit is null then null
                else greatest(v_limit - v_used - v_reserved, 0)
           end;
end;
$$;

revoke all on function public.start_linktube_download(text, text, text, text) from public, anon;
revoke all on function public.complete_linktube_download(uuid) from public, anon;
revoke all on function public.cancel_linktube_download(uuid) from public, anon;
revoke all on function public.get_linktube_download_usage() from public, anon;

grant execute on function public.start_linktube_download(text, text, text, text) to authenticated;
grant execute on function public.complete_linktube_download(uuid) to authenticated;
grant execute on function public.cancel_linktube_download(uuid) to authenticated;
grant execute on function public.get_linktube_download_usage() to authenticated;
