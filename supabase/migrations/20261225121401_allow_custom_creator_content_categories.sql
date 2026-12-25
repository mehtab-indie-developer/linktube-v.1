-- Allow a creator to replace the "Other" option with a custom category name.
-- Keep category values searchable and bounded so malformed or blank labels cannot be stored.

alter table public.creator_content
  drop constraint if exists creator_content_category_check;

alter table public.creator_content
  add constraint creator_content_category_length_check
  check (char_length(btrim(category)) between 1 and 48);
