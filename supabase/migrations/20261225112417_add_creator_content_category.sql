-- Store a searchable category for every creator upload.
-- Existing uploads receive "Other" to keep the new field backward compatible.

alter table public.creator_content
  add column if not exists category text not null default 'Other';

do $$
begin
  if not exists (
    select 1 from pg_constraint
    where conname = 'creator_content_category_check'
      and conrelid = 'public.creator_content'::regclass
  ) then
    alter table public.creator_content
      add constraint creator_content_category_check
      check (category = any (array[
        'Gaming', 'Music', 'Live', 'Action', 'Education', 'Animals',
        'Technology', 'Entertainment', 'Sports', 'News', 'Comedy',
        'Lifestyle', 'Travel', 'Science', 'Other'
      ]::text[]);
  end if;
end
$$;

create index if not exists creator_content_public_category_created_idx
  on public.creator_content (category, created_at desc)
  where visibility = 'public';
