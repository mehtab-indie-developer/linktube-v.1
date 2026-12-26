-- Store each creator's daily published-link usage. Counts are private to the creator.
create table if not exists public.creator_daily_upload_usage (
    creator_id uuid not null references auth.users(id) on delete cascade,
    usage_date date not null,
    video_count integer not null default 0 check (video_count >= 0),
    short_count integer not null default 0 check (short_count >= 0),
    updated_at timestamptz not null default now(),
    primary key (creator_id, usage_date)
);

alter table public.creator_daily_upload_usage enable row level security;

drop policy if exists "Creators can read their own daily upload usage"
    on public.creator_daily_upload_usage;

create policy "Creators can read their own daily upload usage"
    on public.creator_daily_upload_usage
    for select
    to authenticated
    using ((select auth.uid()) = creator_id);

-- The Data API now requires explicit grants for newly created public tables.
revoke all on table public.creator_daily_upload_usage from public, anon, authenticated;
grant select on table public.creator_daily_upload_usage to authenticated;

-- Preserve accurate historic counts before the counter trigger starts.
insert into public.creator_daily_upload_usage (
    creator_id, usage_date, video_count, short_count, updated_at
)
select
    creator_id,
    (created_at at time zone 'Asia/Kolkata')::date,
    count(*) filter (where content_type = 'video')::integer,
    count(*) filter (where content_type = 'shot')::integer,
    now()
from public.creator_content
group by creator_id, (created_at at time zone 'Asia/Kolkata')::date
on conflict (creator_id, usage_date) do update
set
    video_count = greatest(public.creator_daily_upload_usage.video_count, excluded.video_count),
    short_count = greatest(public.creator_daily_upload_usage.short_count, excluded.short_count),
    updated_at = now();

-- Descriptions are limited to 50 whitespace-separated words, not 50 lines.
alter table public.creator_content
    drop constraint if exists creator_content_description_max_50_lines_check;

alter table public.creator_content
    drop constraint if exists creator_content_description_max_50_words_check;

alter table public.creator_content
    add constraint creator_content_description_max_50_words_check
    check (
        case
            when btrim(coalesce(description, '')) = '' then 0
            else cardinality(regexp_split_to_array(btrim(description), E'\\s+'))
        end <= 50
    );

-- Keep the trigger implementation in a non-exposed schema.
create schema if not exists private;
revoke all on schema private from public;
revoke all on schema private from anon, authenticated;

create or replace function private.enforce_creator_daily_upload_limit()
returns trigger
language plpgsql
security definer
set search_path = ''
as $function$
declare
    v_auth_user_id uuid := auth.uid();
    v_usage_date date := (statement_timestamp() at time zone 'Asia/Kolkata')::date;
    v_new_count integer;
begin
    if v_auth_user_id is null then
        raise exception 'Sign in before publishing content.'
            using errcode = '28000';
    end if;

    if new.creator_id is distinct from v_auth_user_id then
        raise exception 'You can publish content only to your own creator account.'
            using errcode = '42501';
    end if;

    if new.content_type = 'video' then
        insert into public.creator_daily_upload_usage as current_usage (
            creator_id, usage_date, video_count, short_count, updated_at
        )
        values (new.creator_id, v_usage_date, 1, 0, statement_timestamp())
        on conflict (creator_id, usage_date) do update
        set
            video_count = current_usage.video_count + 1,
            updated_at = statement_timestamp()
        where current_usage.video_count < 5
        returning video_count into v_new_count;

        if not found then
            raise exception 'Daily video link limit reached: Free accounts can publish up to 5 video links per India calendar day.'
                using errcode = 'P0001';
        end if;
    elsif new.content_type = 'shot' then
        insert into public.creator_daily_upload_usage as current_usage (
            creator_id, usage_date, video_count, short_count, updated_at
        )
        values (new.creator_id, v_usage_date, 0, 1, statement_timestamp())
        on conflict (creator_id, usage_date) do update
        set
            short_count = current_usage.short_count + 1,
            updated_at = statement_timestamp()
        where current_usage.short_count < 10
        returning short_count into v_new_count;

        if not found then
            raise exception 'Daily Short link limit reached: Free accounts can publish up to 10 Short links per India calendar day.'
                using errcode = 'P0001';
        end if;
    else
        raise exception 'Unsupported LinkTube content type.'
            using errcode = '22023';
    end if;

    return new;
end;
$function$;

revoke all on function private.enforce_creator_daily_upload_limit() from public, anon, authenticated;

drop trigger if exists creator_content_enforce_daily_upload_limit on public.creator_content;

create trigger creator_content_enforce_daily_upload_limit
before insert on public.creator_content
for each row
execute function private.enforce_creator_daily_upload_limit();
