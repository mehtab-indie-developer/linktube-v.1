-- Return aggregate completed PNG download counts for public creator memes only.
-- Individual download history remains private to each downloading user.
create or replace function public.get_creator_meme_download_counts(
    p_meme_ids uuid[]
)
returns table (
    meme_id uuid,
    download_count bigint
)
language sql
stable
security definer
set search_path to ''
as $function$
    select
        meme.id,
        (
            select pg_catalog.count(*)::bigint
            from public.user_download_history as downloads
            where downloads.download_type = 'meme_png'
              and downloads.status = 'completed'
              and downloads.content_id = meme.id::text
        )
    from public.creator_memes as meme
    where meme.visibility = 'public'
      and (p_meme_ids is null or meme.id = any(p_meme_ids));
$function$;

revoke all on function public.get_creator_meme_download_counts(uuid[]) from public;
grant execute on function public.get_creator_meme_download_counts(uuid[]) to anon, authenticated;
