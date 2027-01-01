create or replace function public.ensure_linktube_free_pass_for_new_user()
returns trigger
language plpgsql
security definer
set search_path = ''
as $$
begin
    insert into public.user_passes (user_id, plan_tier, status, starts_at)
    values (new.id, 'free', 'active', coalesce(new.created_at, clock_timestamp()))
    on conflict (user_id) do nothing;
    return new;
end;
$$;

revoke all on function public.ensure_linktube_free_pass_for_new_user() from public, anon, authenticated;

drop trigger if exists on_auth_user_created_linktube_pass on auth.users;
create trigger on_auth_user_created_linktube_pass
    after insert on auth.users
    for each row
    execute function public.ensure_linktube_free_pass_for_new_user();

insert into public.user_passes (user_id, plan_tier, status, starts_at)
select users.id, 'free', 'active', coalesce(users.created_at, clock_timestamp())
  from auth.users as users
on conflict (user_id) do nothing;
