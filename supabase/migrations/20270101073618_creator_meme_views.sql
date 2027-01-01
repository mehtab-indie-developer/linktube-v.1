-- Persist the existing Memes-page 10-second timer once per signed-in player and meme.
-- The sample feed uses stable sample keys; uploaded memes can use creator_memes.id.
create table if not exists public.creator_meme_views (
    viewer_id uuid not null references auth.users(id) on delete cascade,
    meme_key text not null,
    started_at timestamptz not null default pg_catalog.clock_timestamp(),
    completed_at timestamptz,
    constraint creator_meme_views_pkey primary key (viewer_id, meme_key),
    constraint creator_meme_views_meme_key_length check (
        pg_catalog.char_length(pg_catalog.btrim(meme_key)) between 1 and 160
    ),
    constraint creator_meme_views_completed_after_10_seconds check (
        completed_at is null or completed_at >= started_at + interval '10 seconds'
    )
);

comment on table public.creator_meme_views is 'One-time 10-second meme view completion per signed-in viewer and stable meme key.';
comment on column public.creator_meme_views.meme_key is 'Stable meme identifier. Use creator_memes.id for uploaded memes; the current sample feed uses stable sample keys.';

alter table public.creator_meme_views enable row level security;
revoke all on table public.creator_meme_views from public, anon, authenticated;

create index if not exists creator_meme_views_meme_key_idx
    on public.creator_meme_views (meme_key);

create or replace function public.start_meme_view(p_meme_key text)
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

    if p_meme_key is null
       or pg_catalog.char_length(pg_catalog.btrim(p_meme_key)) not between 1 and 160 then
        raise exception 'Invalid meme identifier.' using errcode = '22023';
    end if;

    insert into public.creator_meme_views as existing_view
        (viewer_id, meme_key, started_at)
    values
        (auth.uid(), pg_catalog.btrim(p_meme_key), pg_catalog.clock_timestamp())
    on conflict (viewer_id, meme_key)
    do update
       set started_at = case
           when existing_view.completed_at is null then excluded.started_at
           else existing_view.started_at
       end
    returning completed_at into v_completed_at;

    return query select (v_completed_at is not null);
end;
$function$;

create or replace function public.complete_meme_view(p_meme_key text)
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

    if p_meme_key is null
       or pg_catalog.char_length(pg_catalog.btrim(p_meme_key)) not between 1 and 160 then
        raise exception 'Invalid meme identifier.' using errcode = '22023';
    end if;

    update public.creator_meme_views
       set completed_at = pg_catalog.clock_timestamp()
     where viewer_id = auth.uid()
       and meme_key = pg_catalog.btrim(p_meme_key)
       and completed_at is null
       and started_at <= pg_catalog.clock_timestamp() - interval '10 seconds'
    returning completed_at into v_completed_at;

    if not found then
        select existing_view.completed_at
          into v_completed_at
          from public.creator_meme_views as existing_view
         where existing_view.viewer_id = auth.uid()
           and existing_view.meme_key = pg_catalog.btrim(p_meme_key);
    end if;

    return query select (v_completed_at is not null);
end;
$function$;

revoke all on function public.start_meme_view(text) from public, anon, authenticated;
revoke all on function public.complete_meme_view(text) from public, anon, authenticated;
grant execute on function public.start_meme_view(text) to authenticated;
grant execute on function public.complete_meme_view(text) to authenticated;
