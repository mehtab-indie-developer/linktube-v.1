-- Compact engagement records for uploaded LinkTube videos and Shorts.
-- One row per (content,user); views are counters, not event logs.
create table if not exists public.creator_content_engagement (
    content_id uuid not null references public.creator_content(id) on delete cascade,
    user_id uuid not null references auth.users(id) on delete cascade,
    is_liked boolean not null default false,
    view_count integer not null default 0 check (view_count >= 0),
    last_viewed_at timestamptz,
    constraint creator_content_engagement_pkey primary key (content_id, user_id)
);

comment on table public.creator_content_engagement is
    'Compact per-user engagement for uploaded videos and Shorts: current like state and 30-minute-cooled-down view count.';

alter table public.creator_content_engagement enable row level security;
revoke all on table public.creator_content_engagement from public, anon, authenticated;
-- The client reads only the RPC's aggregate result, never individual engagement rows.
revoke select on table public.creator_content_engagement from authenticated;
drop policy if exists "Users can read own creator content engagement"
    on public.creator_content_engagement;
create index if not exists creator_content_engagement_user_id_idx
    on public.creator_content_engagement (user_id);

create or replace function public.get_creator_content_metrics(p_content_ids uuid[])
returns table(content_id uuid, view_count bigint, like_count bigint, is_liked boolean)
language sql stable security definer set search_path = ''
as $function$
    select content.id,
           coalesce(sum(engagement.view_count), 0)::bigint,
           count(*) filter (where engagement.is_liked)::bigint,
           coalesce(bool_or(engagement.is_liked) filter (
               where engagement.user_id = (select auth.uid())
           ), false)
    from public.creator_content as content
    left join public.creator_content_engagement as engagement
        on engagement.content_id = content.id
    where content.id = any(coalesce(p_content_ids, array[]::uuid[]))
      and (content.visibility = 'public' or content.creator_id = (select auth.uid()))
    group by content.id;
$function$;

create or replace function public.set_creator_content_like(p_content_id uuid, p_is_liked boolean)
returns table(content_id uuid, view_count bigint, like_count bigint, is_liked boolean)
language plpgsql security definer set search_path = ''
as $function$
declare
    v_creator_id uuid;
begin
    if (select auth.uid()) is null then
        raise exception 'Sign in to like content.' using errcode = '42501';
    end if;
    if p_content_id is null or p_is_liked is null then
        raise exception 'Invalid content like request.' using errcode = '22023';
    end if;
    select content.creator_id into v_creator_id
    from public.creator_content as content
    where content.id = p_content_id and content.visibility = 'public';
    if not found then
        raise exception 'This public content could not be found.' using errcode = 'P0002';
    end if;
    if v_creator_id = (select auth.uid()) then
        raise exception 'You cannot like your own content.' using errcode = '42501';
    end if;

    if p_is_liked then
        insert into public.creator_content_engagement (content_id, user_id, is_liked)
        values (p_content_id, (select auth.uid()), true)
        on conflict (content_id, user_id) do update set is_liked = true;
    else
        delete from public.creator_content_engagement
        where content_id = p_content_id and user_id = (select auth.uid())
          and view_count = 0 and last_viewed_at is null;
        update public.creator_content_engagement set is_liked = false
        where content_id = p_content_id and user_id = (select auth.uid());
    end if;

    return query
    select p_content_id,
        coalesce((select sum(e.view_count)::bigint from public.creator_content_engagement as e where e.content_id = p_content_id), 0::bigint),
        coalesce((select count(*)::bigint from public.creator_content_engagement as e where e.content_id = p_content_id and e.is_liked), 0::bigint),
        exists (select 1 from public.creator_content_engagement as mine
                where mine.content_id = p_content_id and mine.user_id = (select auth.uid()) and mine.is_liked);
end;
$function$;

create or replace function public.record_creator_content_view(p_content_id uuid, p_played_seconds integer)
returns table(content_id uuid, view_count bigint, like_count bigint, is_liked boolean)
language plpgsql security definer set search_path = ''
as $function$
declare
    v_creator_id uuid;
    v_now timestamptz := pg_catalog.clock_timestamp();
begin
    if (select auth.uid()) is null then
        raise exception 'Sign in to save content views.' using errcode = '42501';
    end if;
    if p_content_id is null or p_played_seconds is null
       or p_played_seconds < 10 or p_played_seconds > 60 then
        raise exception 'A view requires at least 10 seconds of playback.' using errcode = '22023';
    end if;
    select content.creator_id into v_creator_id
    from public.creator_content as content
    where content.id = p_content_id and content.visibility = 'public';
    if not found then
        raise exception 'This public content could not be found.' using errcode = 'P0002';
    end if;

    if v_creator_id <> (select auth.uid()) then
        insert into public.creator_content_engagement as existing
            (content_id, user_id, view_count, last_viewed_at)
        values (p_content_id, (select auth.uid()), 1, v_now)
        on conflict (content_id, user_id) do update set
            view_count = case
                when existing.last_viewed_at is null
                  or existing.last_viewed_at <= v_now - interval '30 minutes'
                then existing.view_count + 1 else existing.view_count end,
            last_viewed_at = case
                when existing.last_viewed_at is null
                  or existing.last_viewed_at <= v_now - interval '30 minutes'
                then v_now else existing.last_viewed_at end;
    end if;

    return query
    select p_content_id,
        coalesce((select sum(e.view_count)::bigint from public.creator_content_engagement as e where e.content_id = p_content_id), 0::bigint),
        coalesce((select count(*)::bigint from public.creator_content_engagement as e where e.content_id = p_content_id and e.is_liked), 0::bigint),
        exists (select 1 from public.creator_content_engagement as mine
                where mine.content_id = p_content_id and mine.user_id = (select auth.uid()) and mine.is_liked);
end;
$function$;

revoke all on function public.get_creator_content_metrics(uuid[]) from public, anon, authenticated;
revoke all on function public.set_creator_content_like(uuid, boolean) from public, anon, authenticated;
revoke all on function public.record_creator_content_view(uuid, integer) from public, anon, authenticated;
grant execute on function public.get_creator_content_metrics(uuid[]) to anon, authenticated;
grant execute on function public.set_creator_content_like(uuid, boolean) to authenticated;
grant execute on function public.record_creator_content_view(uuid, integer) to authenticated;

grant update on table public.watch_later to authenticated;
drop policy if exists "Users can update own Watch Later items" on public.watch_later;
create policy "Users can update own Watch Later items"
    on public.watch_later for update to authenticated
    using (user_id = (select auth.uid()))
    with check (user_id = (select auth.uid()));

drop index if exists public.creator_content_creator_created_idx;
drop index if exists public.creator_content_visibility_idx;
drop index if exists public.playlist_items_playlist_content_code_uq;
drop index if exists public.watch_later_user_content_code_uq;
drop index if exists public.watch_later_user_saved_at_idx;
