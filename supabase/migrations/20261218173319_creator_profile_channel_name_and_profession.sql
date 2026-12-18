-- Creator profile identity uses one public-facing channel name and an optional profession.
-- Username and separate display_name are no longer part of the LinkTube profile model.

alter table public.profiles
  add column profession text not null default ''
    constraint profiles_profession_length_check
    check (char_length(profession) <= 80);

alter table public.profiles
  drop column if exists username,
  drop column if exists display_name;
