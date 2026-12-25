alter table public.creator_subscriptions
  drop constraint creator_subscriptions_creator_id_fkey;

alter table public.creator_subscriptions
  add constraint creator_subscriptions_creator_id_fkey
  foreign key (creator_id) references auth.users(id) on delete cascade;
