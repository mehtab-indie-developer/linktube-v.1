revoke insert, update, delete on public.linktube_ad_events from authenticated;
grant select on public.linktube_ad_events to authenticated;
grant all on public.linktube_ad_events to service_role;

create or replace function public.record_linktube_ad_event(
    p_client_event_id uuid,
    p_ad_instance_id uuid,
    p_event_type text,
    p_ad_format text,
    p_placement text,
    p_ad_unit_id text,
    p_content_type text default null,
    p_content_id uuid default null,
    p_provider_response_id text default null,
    p_value_micros bigint default null,
    p_currency_code text default null,
    p_precision_type text default null,
    p_reward_amount integer default null,
    p_reward_type text default null,
    p_sdk_event_at timestamptz default null,
    p_ad_source_name text default null,
    p_ad_source_id text default null,
    p_ad_source_instance_name text default null,
    p_ad_source_instance_id text default null,
    p_sdk_version text default null,
    p_app_version text default null,
    p_is_test boolean default false
)
returns table (event_id uuid, was_inserted boolean, attributed_creator_id uuid)
language plpgsql
security definer
set search_path = ''
as $function$
declare
    v_user_id uuid := (select auth.uid());
    v_event_id uuid;
    v_creator_id uuid;
    v_inserted boolean := false;
    v_rows integer;
    v_is_test boolean;
begin
    if v_user_id is null then
        raise exception 'Sign in before recording LinkTube ad events.' using errcode = '28000';
    end if;

    if p_client_event_id is null or p_ad_instance_id is null
       or p_event_type not in ('impression', 'paid', 'reward_earned', 'clicked', 'dismissed', 'failed')
       or p_ad_format not in ('rewarded', 'rewarded_interstitial', 'interstitial', 'banner', 'native', 'app_open')
       or nullif(btrim(p_placement), '') is null
       or nullif(btrim(p_ad_unit_id), '') is null then
        raise exception 'Invalid LinkTube ad event.' using errcode = '22023';
    end if;

    if (p_content_id is null) <> (p_content_type is null)
       or (p_content_type is not null and p_content_type not in ('video', 'short', 'meme')) then
        raise exception 'Provide a valid creator content type and content ID together.' using errcode = '22023';
    end if;

    if p_event_type = 'paid'
       and (p_value_micros is null or p_value_micros < 0
            or p_currency_code !~ '^[A-Z]{3}$'
            or p_precision_type not in ('UNKNOWN', 'ESTIMATED', 'PUBLISHER_PROVIDED', 'PRECISE')) then
        raise exception 'A paid ad event requires value micros, a three-letter currency code and an AdValue precision type.'
            using errcode = '22023';
    end if;

    if p_event_type = 'reward_earned'
       and (p_ad_format not in ('rewarded', 'rewarded_interstitial')
            or p_reward_amount is null or p_reward_amount < 0
            or nullif(btrim(p_reward_type), '') is null) then
        raise exception 'A rewarded completion requires the SDK reward amount and type.'
            using errcode = '22023';
    end if;

    v_is_test := coalesce(p_is_test, false)
        or btrim(p_ad_unit_id) like 'ca-app-pub-3940256099942544/%';

    insert into public.linktube_ad_events (
        client_event_id, ad_instance_id, viewer_id, content_type, content_id,
        ad_provider, event_type, ad_format, placement, ad_unit_id,
        provider_response_id, ad_source_name, ad_source_id,
        ad_source_instance_name, ad_source_instance_id,
        value_micros, currency_code, precision_type,
        reward_amount, reward_type, sdk_event_at, is_test,
        sdk_version, app_version
    )
    values (
        p_client_event_id, p_ad_instance_id, v_user_id, p_content_type, p_content_id,
        'admob', p_event_type, p_ad_format, btrim(p_placement), btrim(p_ad_unit_id),
        nullif(btrim(p_provider_response_id), ''),
        nullif(btrim(p_ad_source_name), ''),
        nullif(btrim(p_ad_source_id), ''),
        nullif(btrim(p_ad_source_instance_name), ''),
        nullif(btrim(p_ad_source_instance_id), ''),
        p_value_micros, p_currency_code, p_precision_type,
        p_reward_amount, nullif(btrim(p_reward_type), ''),
        p_sdk_event_at, v_is_test,
        nullif(btrim(p_sdk_version), ''),
        nullif(btrim(p_app_version), '')
    )
    on conflict do nothing;

    get diagnostics v_rows = row_count;
    v_inserted := v_rows = 1;

    select saved.id, saved.creator_id
      into v_event_id, v_creator_id
      from public.linktube_ad_events as saved
     where saved.viewer_id = v_user_id
       and (
            saved.client_event_id = p_client_event_id
            or (saved.ad_instance_id = p_ad_instance_id and saved.event_type = p_event_type)
       )
     order by (saved.client_event_id = p_client_event_id) desc
     limit 1;

    if v_event_id is null then
        raise exception 'Could not confirm the saved ad event. Retry with the same event and instance IDs.'
            using errcode = 'P0001';
    end if;

    return query select v_event_id, v_inserted, v_creator_id;
end;
$function$;

revoke all on function public.record_linktube_ad_event(
    uuid, uuid, text, text, text, text, text, uuid, text, bigint, text, text,
    integer, text, timestamptz, text, text, text, text, text, text, boolean
) from public, anon;
grant execute on function public.record_linktube_ad_event(
    uuid, uuid, text, text, text, text, text, uuid, text, bigint, text, text,
    integer, text, timestamptz, text, text, text, text, text, text, boolean
) to authenticated;
