-- Persist engagement against real uploaded meme UUIDs.
-- Legacy sample-key view rows are retained and remain separate.
alter table public.creator_meme_views
    add column if not exists meme_id uuid;

do $migration$
begin
    if not exists (
        select 1 from pg_catalog.pg_constraint
        where conname = 'creator_meme_views_meme_id_fkey'
          and conrelid = 'public.creator_meme_views'::regclass
    ) then
        alter table public.creator_meme_views
            add constraint creator_meme_views_meme_id_fkey
            foreign key (meme_id) references public.creator_memes(id)
            on delete cascade;
    end if;
end;
$migration$;

create unique index if not exists creator_meme_views_viewer_meme_unique
    on public.creator_meme_views (viewer_id, meme_id)
    where meme_id is not null;

create index if not exists creator_meme_views_completed_meme_idx
    on public.creator_meme_views (meme_id)
    where meme_id is not null and completed_at is not null;

create table if not exists public.creator_meme_likes (
    meme_id uuid not null references public.creator_memes(id) on delete cascade,
    user_id uuid not null references auth.users(id) on delete cascade,
    created_at timestamptz not null default pg_catalog.clock_timestamp(),
    constraint creator_meme_likes_pkey primary key (meme_id, user_id)
);

comment on table public.creator_meme_likes is
    'One active like per signed-in user per uploaded meme. Ownership is derived through creator_memes.creator_id.';

alter table public.creator_meme_likes enable row level security;
revoke all on table public.creator_meme_likes from public, anon, authenticated;

create or replace function public.start_creator_meme_view(p_meme_id uuid)
returns table(is_completed boolean)
language plpgsql
security definer
set search_path = ''
as $function$
declare
    v_completed_at timestamptz;
begin
    if auth.uid() is null then
        raise exception 'Sign in to save meme views.' using errcode = '42501';
    end if;

    if p_meme_id is null or not exists (
        select 1 from public.creator_memes as meme
        where meme.id = p_meme_id and meme.visibility = 'public'
    ) then
        raise exception 'This public meme could not be found.' using errcode = 'P0002';
    end if;

    insert into public.creator_meme_views as existing_view
        (viewer_id, meme_key, meme_id, started_at)
    values (
        auth.uid(),
        'creator-meme:' || p_meme_id::text,
        p_meme_id,
        pg_catalog.clock_timestamp()
    )
    on conflict (viewer_id, meme_id) where meme_id is not null
    do update
       set started_at = case
           when existing_view.completed_at is null then excluded.started_at
           else existing_view.started_at
       end
    returning completed_at into v_completed_at;

    return query select (v_completed_at is not null);
end;
$function$;

create or replace function public.complete_creator_meme_view(p_meme_id uuid)
returns table(is_completed boolean)
language plpgsql
security definer
set search_path = ''
as $function$
declare
    v_completed_at timestamptz;
begin
    if auth.uid() is null then
        raise exception 'Sign in to save meme views.' using errcode = '42501';
    end if;

    if p_meme_id is null then
        raise exception 'Invalid meme identifier.' using errcode = '22023';
    end if;

    update public.creator_meme_views
       set completed_at = pg_catalog.clock_timestamp()
     where viewer_id = auth.uid()
       and meme_id = p_meme_id
       and completed_at is null
       and started_at <= pg_catalog.clock_timestamp() - interval '10 seconds'
       and exists (
           select 1 from public.creator_memes as meme
           where meme.id = p_meme_id and meme.visibility = 'public'
       )
    returning completed_at into v_completed_at;

    if not found then
        select existing_view.completed_at into v_completed_at
        from public.creator_meme_views as existing_view
        where existing_view.viewer_id = auth.uid()
          and existing_view.meme_id = p_meme_id;
    end if;

    return query select (v_completed_at is not null);
end;
$function$;

create or replace function public.set_creator_meme_like(
    p_meme_id uuid,
    p_is_liked boolean
)
returns table(is_liked boolean, like_count bigint)
language plpgsql
security definer
set search_path = ''
as $function$
begin
    if auth.uid() is null then
        raise exception 'Sign in to like memes.' using errcode = '42501';
    end if;

    if p_meme_id is null or p_is_liked is null then
        raise exception 'Invalid meme like request.' using errcode = '22023';
    end if;

    if not exists (
        select 1 from public.creator_memes as meme
        where meme.id = p_meme_id and meme.visibility = 'public'
    ) then
        raise exception 'This public meme could not be found.' using errcode = 'P0002';
    end if;

    if p_is_liked then
        insert into public.creator_meme_likes (meme_id, user_id)
        values (p_meme_id, auth.uid())
        on conflict (meme_id, user_id) do nothing;
    else
        delete from public.creator_meme_likes
        where meme_id = p_meme_id and user_id = auth.uid();
    end if;

    return query
    select
        exists (
            select 1 from public.creator_meme_likes as mine
            where mine.meme_id = p_meme_id and mine.user_id = auth.uid()
        ),
        (
            select pg_catalog.count(*)::bigint
            from public.creator_meme_likes as likes
            where likes.meme_id = p_meme_id
        );
end;
$function$;

create or replace function public.get_creator_meme_metrics(p_meme_ids uuid[])
returns table(
    meme_id uuid,
    creator_id uuid,
    view_count bigint,
    like_count bigint,
    is_liked boolean
)
language sql
stable
security definer
set search_path = ''
as $function$
    select
        meme.id,
        meme.creator_id,
        (
            select pg_catalog.count(*)::bigint
            from public.creator_meme_views as views
            where views.meme_id = meme.id and views.completed_at is not null
        ),
        (
            select pg_catalog.count(*)::bigint
            from public.creator_meme_likes as likes
            where likes.meme_id = meme.id
        ),
        (
            auth.uid() is not null
            and exists (
                select 1 from public.creator_meme_likes as mine
                where mine.meme_id = meme.id and mine.user_id = auth.uid()
            )
        )
    from public.creator_memes as meme
    where meme.visibility = 'public'
      and (p_meme_ids is null or meme.id = any(p_meme_ids));
$function$;

revoke all on function public.start_creator_meme_view(uuid) from public, anon, authenticated;
revoke all on function public.complete_creator_meme_view(uuid) from public, anon, authenticated;
revoke all on function public.set_creator_meme_like(uuid, boolean) from public, anon, authenticated;
revoke all on function public.get_creator_meme_metrics(uuid[]) from public, anon, authenticated;

grant execute on function public.start_creator_meme_view(uuid) to authenticated;
grant execute on function public.complete_creator_meme_view(uuid) to authenticated;
grant execute on function public.set_creator_meme_like(uuid, boolean) to authenticated;
grant execute on function public.get_creator_meme_metrics(uuid[]) to anon, authenticated;
