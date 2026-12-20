-- Keep creator profile data normalized in public.profiles and social links in public.profile_links.
-- This table stores one published video or Short per creator submission.

alter table public.creator_content
  alter column source_url set not null,
  alter column media_url set not null,
  alter column featured_url set not null,
  alter column thumbnail_url set not null;

do $$
begin
  if not exists (
    select 1 from pg_constraint
    where conrelid = 'public.creator_content'::regclass
      and conname = 'creator_content_source_url_https_check'
  ) then
    alter table public.creator_content
      add constraint creator_content_source_url_https_check
      check (source_url ~* '^https://');
  end if;

  if not exists (
    select 1 from pg_constraint
    where conrelid = 'public.creator_content'::regclass
      and conname = 'creator_content_media_url_https_check'
  ) then
    alter table public.creator_content
      add constraint creator_content_media_url_https_check
      check (media_url ~* '^https://');
  end if;

  if not exists (
    select 1 from pg_constraint
    where conrelid = 'public.creator_content'::regclass
      and conname = 'creator_content_title_trimmed_check'
  ) then
    alter table public.creator_content
      add constraint creator_content_title_trimmed_check
      check (char_length(btrim(title)) > 0);
  end if;

  if not exists (
    select 1 from pg_constraint
    where conrelid = 'public.creator_content'::regclass
      and conname = 'creator_content_description_max_50_lines_check'
  ) then
    alter table public.creator_content
      add constraint creator_content_description_max_50_lines_check
      check (cardinality(regexp_split_to_array(coalesce(description, ''), E'\\r?\\n')) <= 50);
  end if;

  if not exists (
    select 1 from pg_constraint
    where conrelid = 'public.creator_content'::regclass
      and conname = 'creator_content_thumbnail_url_https_check'
  ) then
    alter table public.creator_content
      add constraint creator_content_thumbnail_url_https_check
      check (thumbnail_url is null or thumbnail_url = '' or thumbnail_url ~* '^https://');
  end if;
end $$;

create index if not exists creator_content_creator_created_at_idx
  on public.creator_content (creator_id, created_at desc);

create index if not exists creator_content_public_created_at_idx
  on public.creator_content (visibility, created_at desc);
