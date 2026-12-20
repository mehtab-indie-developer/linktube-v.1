alter table public.creator_content
  add column if not exists featured_platform text not null default 'YouTube',
  add column if not exists featured_url text,
  add column if not exists show_follow_links boolean not null default true;

alter table public.creator_content
  add constraint creator_content_featured_url_http_check
  check (featured_url is null or featured_url = '' or featured_url ~* '^https?://')
  not valid;

alter table public.creator_content
  validate constraint creator_content_featured_url_http_check;
