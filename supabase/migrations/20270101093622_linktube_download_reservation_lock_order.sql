create or replace function public.complete_linktube_download(p_reservation_id uuid)
returns table (completed boolean)
language plpgsql
security definer
set search_path = ''
as $$
declare
    v_user_id uuid := auth.uid();
    v_usage_date date;
    v_history public.user_download_history%rowtype;
begin
    if v_user_id is null then
        raise exception 'Sign in to complete a LinkTube download.'
            using errcode = '28000';
    end if;

    select history.usage_date
      into v_usage_date
      from public.user_download_history as history
     where history.id = p_reservation_id
       and history.user_id = v_user_id;

    if not found then
        return query select false;
        return;
    end if;

    -- Lock the daily counter before the history row, matching the reservation function.
    perform 1
      from public.user_daily_download_usage as usage
     where usage.user_id = v_user_id
       and usage.usage_date = v_usage_date
     for update;

    select *
      into v_history
      from public.user_download_history as history
     where history.id = p_reservation_id
       and history.user_id = v_user_id
     for update;

    if not found then
        return query select false;
        return;
    end if;

    if v_history.status = 'completed' then
        return query select true;
        return;
    end if;

    if v_history.status <> 'reserved' then
        return query select false;
        return;
    end if;

    update public.user_daily_download_usage as usage
       set reserved_count = greatest(usage.reserved_count - 1, 0),
           download_count = usage.download_count + 1,
           updated_at = clock_timestamp()
     where usage.user_id = v_user_id
       and usage.usage_date = v_usage_date;

    update public.user_download_history as history
       set status = 'completed',
           completed_at = clock_timestamp(),
           failure_reason = null
     where history.id = p_reservation_id
       and history.user_id = v_user_id;

    return query select true;
end;
$$;

create or replace function public.cancel_linktube_download(p_reservation_id uuid)
returns table (cancelled boolean)
language plpgsql
security definer
set search_path = ''
as $$
declare
    v_user_id uuid := auth.uid();
    v_usage_date date;
    v_history public.user_download_history%rowtype;
begin
    if v_user_id is null then
        raise exception 'Sign in to cancel a LinkTube download.'
            using errcode = '28000';
    end if;

    select history.usage_date
      into v_usage_date
      from public.user_download_history as history
     where history.id = p_reservation_id
       and history.user_id = v_user_id;

    if not found then
        return query select false;
        return;
    end if;

    -- Lock the daily counter before the history row, matching the reservation function.
    perform 1
      from public.user_daily_download_usage as usage
     where usage.user_id = v_user_id
       and usage.usage_date = v_usage_date
     for update;

    select *
      into v_history
      from public.user_download_history as history
     where history.id = p_reservation_id
       and history.user_id = v_user_id
     for update;

    if not found or v_history.status <> 'reserved' then
        return query select false;
        return;
    end if;

    update public.user_daily_download_usage as usage
       set reserved_count = greatest(usage.reserved_count - 1, 0),
           updated_at = clock_timestamp()
     where usage.user_id = v_user_id
       and usage.usage_date = v_usage_date;

    update public.user_download_history as history
       set status = 'failed',
           failure_reason = 'Download did not complete.'
     where history.id = p_reservation_id
       and history.user_id = v_user_id;

    return query select true;
end;
$$;
