-- One permanent view per signed-in user and published video/Short.
-- Likes remain one active boolean per (content_id, user_id).

-- Older rows from the prior 30-minute view cooldown are normalized to one view.
update public.creator_content_engagement
   set view_count = 1,
       last_viewed_at = coalesce(last_viewed_at, pg_catalog.clock_timestamp())
 where view_count > 1;

alter table public.creator_content_engagement
    drop constraint if exists creator_content_engagement_view_count_once_check;

alter table public.creator_content_engagement
    add constraint creator_content_engagement_view_count_once_check
    check (view_count between 0 and 1) not valid;

alter table public.creator_content_engagement
    validate constraint creator_content_engagement_view_count_once_check;

comment on table public.creator_content_engagement is
    'One row per signed-in user and uploaded video/Short. One permanent view maximum and one active like state.';

create or replace function public.set_creator_content_like(
    p_content_id uuid,
    p_is_liked boolean
)
returns table(content_id uuid, view_count bigint, like_count bigint, is_liked boolean)
language plpgsql
security definer
set search_path = ''
as $function$
declare
    v_user_id uuid := (select auth.uid());
begin
    if v_user_id is null then
        raise exception 'Sign in to like content.' using errcode = '42501';
    end if;

    if p_content_id is null or p_is_liked is null then
        raise exception 'Invalid content like request.' using errcode = '22023';
    end if;

    if not exists (
        select 1
        from public.creator_content as content
        where content.id = p_content_id
          and content.visibility = 'public'
    ) then
        raise exception 'This public content could not be found.' using errcode = 'P0002';
    end if;

    if p_is_liked then
        insert into public.creator_content_engagement as existing_engagement
            (content_id, user_id, is_liked)
        values (p_content_id, v_user_id, true)
        on conflict on constraint creator_content_engagement_pkey
        do update set is_liked = excluded.is_liked;
    else
        delete from public.creator_content_engagement as existing_engagement
         where existing_engagement.content_id = p_content_id
           and existing_engagement.user_id = v_user_id
           and existing_engagement.view_count = 0
           and existing_engagement.last_viewed_at is null;

        update public.creator_content_engagement as existing_engagement
           set is_liked = false
         where existing_engagement.content_id = p_content_id
           and existing_engagement.user_id = v_user_id;
    end if;

    return query
    select
        p_content_id,
        coalesce((
            select pg_catalog.sum(engagement.view_count)::bigint
            from public.creator_content_engagement as engagement
            where engagement.content_id = p_content_id
        ), 0::bigint),
        coalesce((
            select pg_catalog.count(*)::bigint
            from public.creator_content_engagement as engagement
            where engagement.content_id = p_content_id
              and engagement.is_liked
        ), 0::bigint),
        exists (
            select 1
            from public.creator_content_engagement as mine
            where mine.content_id = p_content_id
              and mine.user_id = v_user_id
              and mine.is_liked
        );
end;
$function$;

create or replace function public.record_creator_content_view(p_content_id uuid)
returns table(content_id uuid, view_count bigint, like_count bigint, is_liked boolean)
language plpgsql
security definer
set search_path = ''
as $function$
declare
    v_user_id uuid := (select auth.uid());
    v_now timestamptz := pg_catalog.clock_timestamp();
begin
    if v_user_id is null then
        raise exception 'Sign in to save content views.' using errcode = '42501';
    end if;

    if p_content_id is null then
        raise exception 'Invalid content identifier.' using errcode = '22023';
    end if;

    if not exists (
        select 1
        from public.creator_content as content
        where content.id = p_content_id
          and content.visibility = 'public'
    ) then
        raise exception 'This public content could not be found.' using errcode = 'P0002';
    end if;

    -- Insert or update to one. The named constraint avoids the PL/pgSQL
    -- output-column ambiguity in ON CONFLICT (content_id, user_id).
    insert into public.creator_content_engagement as existing_engagement
        (content_id, user_id, view_count, last_viewed_at)
    values (p_content_id, v_user_id, 1, v_now)
    on conflict on constraint creator_content_engagement_pkey
    do update set
        view_count = 1,
        last_viewed_at = coalesce(
            existing_engagement.last_viewed_at,
            excluded.last_viewed_at
        );

    return query
    select
        p_content_id,
        coalesce((
            select pg_catalog.sum(engagement.view_count)::bigint
            from public.creator_content_engagement as engagement
            where engagement.content_id = p_content_id
        ), 0::bigint),
        coalesce((
            select pg_catalog.count(*)::bigint
            from public.creator_content_engagement as engagement
            where engagement.content_id = p_content_id
              and engagement.is_liked
        ), 0::bigint),
        exists (
            select 1
            from public.creator_content_engagement as mine
            where mine.content_id = p_content_id
              and mine.user_id = v_user_id
              and mine.is_liked
        );
end;
$function$;

-- Backward compatibility: older app builds call the former two-argument RPC.
-- They still get the same one-time behavior; the old playback threshold is no
-- longer the source of a new view.
create or replace function public.record_creator_content_view(
    p_content_id uuid,
    p_played_seconds integer
)
returns table(content_id uuid, view_count bigint, like_count bigint, is_liked boolean)
language sql
security definer
set search_path = ''
as $function$
    select *
    from public.record_creator_content_view(p_content_id);
$function$;

revoke all on function public.set_creator_content_like(uuid, boolean) from public, anon, authenticated;
revoke all on function public.record_creator_content_view(uuid) from public, anon, authenticated;
revoke all on function public.record_creator_content_view(uuid, integer) from public, anon, authenticated;

grant execute on function public.set_creator_content_like(uuid, boolean) to authenticated;
grant execute on function public.record_creator_content_view(uuid) to authenticated;
grant execute on function public.record_creator_content_view(uuid, integer) to authenticated;
