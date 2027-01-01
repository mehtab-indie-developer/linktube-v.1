create table if not exists public.linktube_ad_events (
    id uuid primary key default gen_random_uuid(),
    client_event_id uuid not null,
    ad_instance_id uuid not null,
    viewer_id uuid not null references auth.users(id) on delete cascade,
    creator_id uuid references auth.users(id) on delete set null,
    content_type text,
    content_id uuid,
    ad_provider text not null default 'admob'
        check (ad_provider = 'admob'),
    event_type text not null
        check (event_type in ('impression', 'paid', 'reward_earned', 'clicked', 'dismissed', 'failed')),
    ad_format text not null
        check (ad_format in ('rewarded', 'rewarded_interstitial', 'interstitial', 'banner', 'native', 'app_open')),
    placement text not null
        check (char_length(btrim(placement)) between 1 and 60),
    ad_unit_id text not null
        check (char_length(btrim(ad_unit_id)) between 1 and 200),
    provider_response_id text,
    ad_source_name text,
    ad_source_id text,
    ad_source_instance_name text,
    ad_source_instance_id text,
    value_micros bigint
        check (value_micros is null or value_micros >= 0),
    currency_code text
        check (currency_code is null or currency_code ~ '^[A-Z]{3}$'),
    precision_type text
        check (precision_type is null or precision_type in ('UNKNOWN', 'ESTIMATED', 'PUBLISHER_PROVIDED', 'PRECISE')),
    reward_amount integer
        check (reward_amount is null or reward_amount >= 0),
    reward_type text,
    sdk_event_at timestamptz,
    received_at timestamptz not null default clock_timestamp(),
    is_test boolean not null default false,
    sdk_version text,
    app_version text,
    constraint linktube_ad_events_client_event_id_key unique (client_event_id),
    constraint linktube_ad_events_instance_event_type_key unique (ad_instance_id, event_type),
    constraint linktube_ad_events_content_pair_check check (
        (content_id is null and content_type is null)
        or (content_id is not null and content_type in ('video', 'short', 'meme'))
    ),
    constraint linktube_ad_events_paid_value_check check (
        event_type <> 'paid'
        or (value_micros is not null and currency_code is not null and precision_type is not null)
    ),
    constraint linktube_ad_events_reward_check check (
        event_type <> 'reward_earned'
        or (
            ad_format in ('rewarded', 'rewarded_interstitial')
            and reward_amount is not null
            and nullif(btrim(reward_type), '') is not null
        )
    )
);

comment on table public.linktube_ad_events is
'Append-only SDK ad lifecycle events. Impression callbacks are counted separately from paid-value callbacks and rewarded-user callbacks. Organic content views never create ad impressions.';
comment on column public.linktube_ad_events.value_micros is
'AdMob impression-level value in micro currency units from AdValue.valueMicros; precision_type must be retained because values may be estimated or precise.';
comment on column public.linktube_ad_events.creator_id is
'Derived by a database trigger from the public creator-owned content referenced by content_id/content_type. Clients cannot choose the beneficiary creator.';
comment on column public.linktube_ad_events.is_test is
'Test traffic is excluded from creator monetization summaries. Google sample ad unit IDs are automatically flagged.';

create index if not exists linktube_ad_events_creator_received_idx
    on public.linktube_ad_events (creator_id, received_at desc)
    where creator_id is not null;
create index if not exists linktube_ad_events_viewer_received_idx
    on public.linktube_ad_events (viewer_id, received_at desc);
create index if not exists linktube_ad_events_ad_instance_idx
    on public.linktube_ad_events (ad_instance_id);

alter table public.linktube_ad_events enable row level security;
revoke all on table public.linktube_ad_events from anon, authenticated;
grant select, insert on table public.linktube_ad_events to authenticated;
grant all on table public.linktube_ad_events to service_role;

drop policy if exists "Users can read their own ad event submissions" on public.linktube_ad_events;
create policy "Users can read their own ad event submissions"
    on public.linktube_ad_events for select to authenticated
    using (viewer_id = (select auth.uid()));
drop policy if exists "Users can submit their own ad events" on public.linktube_ad_events;
create policy "Users can submit their own ad events"
    on public.linktube_ad_events for insert to authenticated
    with check (viewer_id = (select auth.uid()));

create or replace function private.assign_linktube_ad_event_creator()
returns trigger language plpgsql security invoker set search_path = ''
as $function$
declare
    v_creator_id uuid;
begin
    new.creator_id := null;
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
        where meme.id = new.content_id and meme.visibility = 'public';
    end if;

    if v_creator_id is null then
        raise exception 'Ad attribution requires an existing public creator video, Short, or meme.'
            using errcode = '23503';
    end if;
    new.creator_id := v_creator_id;
    return new;
end;
$function$;
revoke all on function private.assign_linktube_ad_event_creator() from public, anon, authenticated;

drop trigger if exists assign_linktube_ad_event_creator on public.linktube_ad_events;
create trigger assign_linktube_ad_event_creator
before insert on public.linktube_ad_events
for each row execute function private.assign_linktube_ad_event_creator();

create or replace function public.record_linktube_ad_event(
    p_client_event_id uuid,
    p_ad_instance_id uuid,
    p_event_type text,
    p_ad_format text,
    p_placement text,
    p_ad_unit_id text,
    p_content_type text default null,
    p_content_id uuid default null,
    p_provider_response_id text default null,
    p_value_micros bigint default null,
    p_currency_code text default null,
    p_precision_type text default null,
    p_reward_amount integer default null,
    p_reward_type text default null,
    p_sdk_event_at timestamptz default null,
    p_ad_source_name text default null,
    p_ad_source_id text default null,
    p_ad_source_instance_name text default null,
    p_ad_source_instance_id text default null,
    p_sdk_version text default null,
    p_app_version text default null,
    p_is_test boolean default false
)
returns table (event_id uuid, was_inserted boolean, attributed_creator_id uuid)
language plpgsql security invoker set search_path = ''
as $function$
declare
    v_user_id uuid := (select auth.uid());
    v_event_id uuid;
    v_creator_id uuid;
    v_inserted boolean := false;
    v_rows integer;
    v_is_test boolean;
begin
    if v_user_id is null then
        raise exception 'Sign in before recording LinkTube ad events.' using errcode = '28000';
    end if;

    if p_client_event_id is null or p_ad_instance_id is null
       or p_event_type not in ('impression', 'paid', 'reward_earned', 'clicked', 'dismissed', 'failed')
       or p_ad_format not in ('rewarded', 'rewarded_interstitial', 'interstitial', 'banner', 'native', 'app_open')
       or nullif(btrim(p_placement), '') is null
       or nullif(btrim(p_ad_unit_id), '') is null then
        raise exception 'Invalid LinkTube ad event.' using errcode = '22023';
    end if;

    if (p_content_id is null) <> (p_content_type is null)
       or (p_content_type is not null and p_content_type not in ('video', 'short', 'meme')) then
        raise exception 'Provide a valid creator content type and content ID together.' using errcode = '22023';
    end if;

    if p_event_type = 'paid'
       and (p_value_micros is null or p_value_micros < 0
            or p_currency_code !~ '^[A-Z]{3}$'
            or p_precision_type not in ('UNKNOWN', 'ESTIMATED', 'PUBLISHER_PROVIDED', 'PRECISE')) then
        raise exception 'A paid ad event requires value micros, a three-letter currency code and an AdValue precision type.'
            using errcode = '22023';
    end if;

    if p_event_type = 'reward_earned'
       and (p_ad_format not in ('rewarded', 'rewarded_interstitial')
            or p_reward_amount is null or p_reward_amount < 0
            or nullif(btrim(p_reward_type), '') is null) then
        raise exception 'A rewarded completion requires the SDK reward amount and type.'
            using errcode = '22023';
    end if;

    v_is_test := coalesce(p_is_test, false)
        or btrim(p_ad_unit_id) like 'ca-app-pub-3940256099942544/%';

    insert into public.linktube_ad_events (
        client_event_id, ad_instance_id, viewer_id, content_type, content_id,
        ad_provider, event_type, ad_format, placement, ad_unit_id,
        provider_response_id, ad_source_name, ad_source_id,
        ad_source_instance_name, ad_source_instance_id,
        value_micros, currency_code, precision_type,
        reward_amount, reward_type, sdk_event_at, is_test, sdk_version, app_version
    )
    values (
        p_client_event_id, p_ad_instance_id, v_user_id, p_content_type, p_content_id,
        'admob', p_event_type, p_ad_format, btrim(p_placement), btrim(p_ad_unit_id),
        nullif(btrim(p_provider_response_id), ''),
        nullif(btrim(p_ad_source_name), ''),
        nullif(btrim(p_ad_source_id), ''),
        nullif(btrim(p_ad_source_instance_name), ''),
        nullif(btrim(p_ad_source_instance_id), ''),
        p_value_micros, p_currency_code, p_precision_type,
        p_reward_amount, nullif(btrim(p_reward_type), ''),
        p_sdk_event_at, v_is_test, nullif(btrim(p_sdk_version), ''), nullif(btrim(p_app_version), '')
    )
    on conflict do nothing;

    get diagnostics v_rows = row_count;
    v_inserted := v_rows = 1;

    select saved.id, saved.creator_id into v_event_id, v_creator_id
    from public.linktube_ad_events as saved
    where saved.viewer_id = v_user_id
      and (saved.client_event_id = p_client_event_id
           or (saved.ad_instance_id = p_ad_instance_id and saved.event_type = p_event_type))
    order by (saved.client_event_id = p_client_event_id) desc
    limit 1;

    if v_event_id is null then
        raise exception 'Could not confirm the saved ad event. Retry with the same event and instance IDs.'
            using errcode = 'P0001';
    end if;

    return query select v_event_id, v_inserted, v_creator_id;
end;
$function$;

revoke all on function public.record_linktube_ad_event(
    uuid, uuid, text, text, text, text, text, uuid, text, bigint, text, text,
    integer, text, timestamptz, text, text, text, text, text, text, boolean
) from public, anon;
grant execute on function public.record_linktube_ad_event(
    uuid, uuid, text, text, text, text, text, uuid, text, bigint, text, text,
    integer, text, timestamptz, text, text, text, text, text, text, boolean
) to authenticated;

create or replace function private.get_my_creator_ad_monetization_summary(p_from timestamptz, p_to timestamptz)
returns jsonb language plpgsql security definer set search_path = ''
as $function$
declare
    v_creator_id uuid := (select auth.uid());
    v_summary jsonb;
begin
    if v_creator_id is null then
        raise exception 'Sign in to view creator monetization data.' using errcode = '28000';
    end if;
    if p_from is null or p_to is null or p_from >= p_to then
        raise exception 'Choose a valid monetization reporting period.' using errcode = '22023';
    end if;

    select jsonb_build_object(
        'from', p_from,
        'to', p_to,
        'impression_count', (
            select count(distinct event.ad_instance_id)::bigint
            from public.linktube_ad_events as event
            where event.creator_id = v_creator_id and event.event_type = 'impression'
              and not event.is_test and event.received_at >= p_from and event.received_at < p_to
        ),
        'paid_event_count', (
            select count(distinct event.ad_instance_id)::bigint
            from public.linktube_ad_events as event
            where event.creator_id = v_creator_id and event.event_type = 'paid'
              and not event.is_test and event.received_at >= p_from and event.received_at < p_to
        ),
        'rewarded_completion_count', (
            select count(distinct event.ad_instance_id)::bigint
            from public.linktube_ad_events as event
            where event.creator_id = v_creator_id and event.event_type = 'reward_earned'
              and not event.is_test and event.received_at >= p_from and event.received_at < p_to
        ),
        'revenue_by_currency', coalesce((
            select jsonb_agg(jsonb_build_object(
                'currency_code', totals.currency_code,
                'revenue_micros', totals.revenue_micros,
                'precise_revenue_micros', totals.precise_revenue_micros,
                'estimated_revenue_micros', totals.estimated_revenue_micros,
                'publisher_provided_revenue_micros', totals.publisher_provided_revenue_micros,
                'unknown_precision_event_count', totals.unknown_precision_event_count
            ) order by totals.currency_code)
            from (
                select event.currency_code,
                    coalesce(sum(event.value_micros), 0)::bigint as revenue_micros,
                    coalesce(sum(event.value_micros) filter (where event.precision_type = 'PRECISE'), 0)::bigint as precise_revenue_micros,
                    coalesce(sum(event.value_micros) filter (where event.precision_type = 'ESTIMATED'), 0)::bigint as estimated_revenue_micros,
                    coalesce(sum(event.value_micros) filter (where event.precision_type = 'PUBLISHER_PROVIDED'), 0)::bigint as publisher_provided_revenue_micros,
                    count(*) filter (where event.precision_type = 'UNKNOWN')::bigint as unknown_precision_event_count
                from public.linktube_ad_events as event
                where event.creator_id = v_creator_id and event.event_type = 'paid'
                  and not event.is_test and event.received_at >= p_from and event.received_at < p_to
                  and event.currency_code is not null
                group by event.currency_code
            ) as totals
        ), '[]'::jsonb)
    ) into v_summary;

    return v_summary;
end;
$function$;

revoke all on function private.get_my_creator_ad_monetization_summary(timestamptz, timestamptz) from public, anon;
grant usage on schema private to authenticated;
grant execute on function private.get_my_creator_ad_monetization_summary(timestamptz, timestamptz) to authenticated;

create or replace function public.get_my_creator_ad_monetization_summary(
    p_from timestamptz default (now() - interval '30 days'),
    p_to timestamptz default now()
)
returns jsonb language sql security invoker set search_path = ''
as $function$
    select private.get_my_creator_ad_monetization_summary(p_from, p_to);
$function$;

revoke all on function public.get_my_creator_ad_monetization_summary(timestamptz, timestamptz) from public, anon;
grant execute on function public.get_my_creator_ad_monetization_summary(timestamptz, timestamptz) to authenticated;

comment on function public.record_linktube_ad_event(
    uuid, uuid, text, text, text, text, text, uuid, text, bigint, text, text,
    integer, text, timestamptz, text, text, text, text, text, text, boolean
) is 'Records one idempotent SDK ad lifecycle callback. Impression, paid-value, and user-earned-reward callbacks are distinct event types; creator attribution is derived from public creator content.';
comment on function public.get_my_creator_ad_monetization_summary(timestamptz, timestamptz) is 'Returns only the signed-in creator’s non-test attributed ad impressions, rewarded completions, and impression-level AdValue revenue grouped by currency. Organic views are not used as earnings.';
