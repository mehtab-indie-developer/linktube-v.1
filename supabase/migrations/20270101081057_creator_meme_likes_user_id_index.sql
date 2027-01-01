-- Index the likes user foreign key for efficient user deletion and cleanup.
create index if not exists creator_meme_likes_user_id_idx
    on public.creator_meme_likes (user_id);
