create table public.creator_subscriptions (
  subscriber_id uuid not null references auth.users(id) on delete cascade,
  creator_id uuid not null references public.profiles(id) on delete cascade,
  constraint creator_subscriptions_pkey primary key (subscriber_id, creator_id),
  constraint creator_subscriptions_not_self check (subscriber_id <> creator_id)
);

create index creator_subscriptions_creator_id_idx
  on public.creator_subscriptions (creator_id);

alter table public.creator_subscriptions enable row level security;

revoke all on table public.creator_subscriptions from anon, authenticated;
grant select, insert, delete on table public.creator_subscriptions to authenticated;

create policy "Users can view their own creator subscriptions"
  on public.creator_subscriptions
  for select
  to authenticated
  using ((select auth.uid()) = subscriber_id);

create policy "Users can subscribe as themselves"
  on public.creator_subscriptions
  for insert
  to authenticated
  with check (
    (select auth.uid()) = subscriber_id
    and subscriber_id <> creator_id
  );

create policy "Users can unsubscribe from their own creators"
  on public.creator_subscriptions
  for delete
  to authenticated
  using ((select auth.uid()) = subscriber_id);
