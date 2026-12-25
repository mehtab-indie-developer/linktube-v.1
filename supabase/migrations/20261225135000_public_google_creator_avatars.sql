create or replace function public.get_public_creator_google_avatars(p_creator_ids uuid[])
returns table (
    creator_id uuid,
    google_avatar_url text
)
language sql
stable
security definer
set search_path = ''
as $$
    select
        u.id as creator_id,
        coalesce(
            nullif(u.raw_user_meta_data ->> 'avatar_url', ''),
            nullif(u.raw_user_meta_data ->> 'picture', '')
        ) as google_avatar_url
    from auth.users as u
    inner join public.profiles as p
        on p.id = u.id
    where p.profile_complete is true
      and u.raw_app_meta_data ->> 'provider' = 'google'
      and u.id = any(coalesce(p_creator_ids, array[]::uuid[]))
      and coalesce(
            nullif(u.raw_user_meta_data ->> 'avatar_url', ''),
            nullif(u.raw_user_meta_data ->> 'picture', '')
          ) ~ '^https://lh[0-9]+\.googleusercontent\.com/'
    limit 100;
$$;

revoke all on function public.get_public_creator_google_avatars(uuid[]) from public;
revoke all on function public.get_public_creator_google_avatars(uuid[]) from anon, authenticated;
grant execute on function public.get_public_creator_google_avatars(uuid[]) to anon, authenticated;
