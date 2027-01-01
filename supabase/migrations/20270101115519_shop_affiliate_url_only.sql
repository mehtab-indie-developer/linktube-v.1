alter table public.shop_products
  drop constraint if exists shop_products_title_check,
  drop constraint if exists shop_products_image_url_format,
  drop column if exists title,
  drop column if exists merchant_name,
  drop column if exists description,
  drop column if exists image_url,
  drop column if exists image_source;

create unique index if not exists shop_products_user_affiliate_url_uidx
  on public.shop_products (user_id, affiliate_url);

create or replace function public.enforce_shop_products_limit()
returns trigger
language plpgsql
set search_path = public
as $$
declare
  current_count integer;
begin
  if auth.uid() is not null and new.user_id <> auth.uid() then
    raise exception 'Shop products must belong to the signed-in creator.';
  end if;

  perform pg_advisory_xact_lock(hashtextextended(new.user_id::text, 0));

  select count(*)::integer
    into current_count
    from public.shop_products
   where user_id = new.user_id
     and id <> new.id;

  if current_count >= 10 then
    raise exception 'A creator can save up to 10 shop products.';
  end if;

  return new;
end;
$$;

drop trigger if exists shop_products_limit_before_insert
  on public.shop_products;

create trigger shop_products_limit_before_insert
before insert or update of user_id
on public.shop_products
for each row
execute function public.enforce_shop_products_limit();

comment on table public.shop_products is
  'Stores affiliate URLs only. Product titles, images, descriptions and prices are fetched live from approved marketplace affiliate APIs and are not persisted.';
