-- LinkTube uses the Google account photo directly.
-- Stop all LinkTube avatar uploads and remove legacy stored avatar URLs.
-- The empty Storage bucket is left for deletion through the Supabase Storage API;
-- Supabase intentionally blocks direct SQL deletion from storage.buckets.

drop policy if exists "LinkTube users upload own avatars" on storage.objects;
drop policy if exists "LinkTube users read own avatar objects" on storage.objects;
drop policy if exists "LinkTube users replace own avatars" on storage.objects;

update public.profiles
set avatar_url = null
where avatar_url is not null;
