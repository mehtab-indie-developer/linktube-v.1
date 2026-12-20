-- LinkTube creator profile photos.
-- Public read is intentional: profile avatars are displayed on public creator pages.
-- Upload and replace permissions are scoped to the signed-in user's own folder.

insert into storage.buckets (
    id,
    name,
    public,
    file_size_limit,
    allowed_mime_types
)
values (
    'avatars',
    'avatars',
    true,
    5242880,
    array['image/jpeg', 'image/png', 'image/webp']::text[]
)
on conflict (id) do update
set
    public = excluded.public,
    file_size_limit = excluded.file_size_limit,
    allowed_mime_types = excluded.allowed_mime_types;

drop policy if exists "LinkTube users upload own avatars" on storage.objects;
create policy "LinkTube users upload own avatars"
on storage.objects
for insert
to authenticated
with check (
    bucket_id = 'avatars'
    and (storage.foldername(name))[1] = (select auth.jwt()->>'sub')
);

drop policy if exists "LinkTube users read own avatar objects" on storage.objects;
create policy "LinkTube users read own avatar objects"
on storage.objects
for select
to authenticated
using (
    bucket_id = 'avatars'
    and (storage.foldername(name))[1] = (select auth.jwt()->>'sub')
);

drop policy if exists "LinkTube users replace own avatars" on storage.objects;
create policy "LinkTube users replace own avatars"
on storage.objects
for update
to authenticated
using (
    bucket_id = 'avatars'
    and (storage.foldername(name))[1] = (select auth.jwt()->>'sub')
)
with check (
    bucket_id = 'avatars'
    and (storage.foldername(name))[1] = (select auth.jwt()->>'sub')
);
