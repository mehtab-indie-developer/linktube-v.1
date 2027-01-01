-- Meme uploads are isolated from creator_content so Video and Short publishing
-- contracts, daily counters, and the existing trigger remain unchanged.

create table if not exists public.creator_memes (
    id uuid primary key default gen_random_uuid(),
    creator_id uuid not null references auth.users(id) on delete cascade,
    meme_code text not null unique,
    title text not null check (char_length(btrim(title)) between 1 and 180),
    tags text[] not null default '{}'::text[]
        check (cardinality(tags) between 1 and 10 and array_position(tags, null) is null),
    image_url text not null check (image_url ~* '^https://'),
    image_path text not null check (image_path <> ''),
    image_format text not null default 'webp' check (image_format = 'webp'),
    visibility text not null default 'public' check (visibility = 'public'),
    created_at timestamptz not null default now(),
    constraint creator_memes_path_owner_check
        check (image_path like creator_id::text || '/%.webp')
);

create index if not exists creator_memes_creator_created_idx
    on public.creator_memes (creator_id, created_at desc);
create index if not exists creator_memes_public_created_idx
    on public.creator_memes (created_at desc)
    where visibility = 'public';

alter table public.creator_memes enable row level security;
revoke all on table public.creator_memes from public, anon, authenticated;
grant select on table public.creator_memes to anon, authenticated;
grant insert on table public.creator_memes to authenticated;

drop policy if exists "Anyone can read public creator memes" on public.creator_memes;
create policy "Anyone can read public creator memes"
    on public.creator_memes for select to anon, authenticated
    using (visibility = 'public');

drop policy if exists "Creators can publish their own memes" on public.creator_memes;
create policy "Creators can publish their own memes"
    on public.creator_memes for insert to authenticated
    with check (
        (select auth.uid()) = creator_id
        and visibility = 'public'
        and image_format = 'webp'
        and image_path like creator_id::text || '/%.webp'
    );

insert into storage.buckets (id, name, public, file_size_limit, allowed_mime_types)
values ('creator-memes', 'creator-memes', true, 8388608, array['image/webp']::text[])
on conflict (id) do update
set public = excluded.public,
    file_size_limit = excluded.file_size_limit,
    allowed_mime_types = excluded.allowed_mime_types;

drop policy if exists "Creators can upload their own meme images" on storage.objects;
create policy "Creators can upload their own meme images"
    on storage.objects for insert to authenticated
    with check (
        bucket_id = 'creator-memes'
        and (storage.foldername(name))[1] = (select auth.uid()::text)
        and storage.extension(name) = 'webp'
    );
