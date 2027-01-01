
alter table public.linktube_ad_market_sync_runs
    add column if not exists app_id text;

create or replace function public.get_linktube_ad_market_sync_config(p_sync_token text)
returns jsonb
language plpgsql
security definer
set search_path = ''
as $function$
declare
    v_expected_token text;
begin
    select secret.decrypted_secret
      into v_expected_token
      from vault.decrypted_secrets as secret
     where secret.name = 'linktube_ad_market_sync_token'
     limit 1;

    if v_expected_token is null or p_sync_token is null
       or extensions.digest(convert_to(v_expected_token, 'UTF8'), 'sha256')
          <> extensions.digest(convert_to(p_sync_token, 'UTF8'), 'sha256') then
        raise exception 'Invalid LinkTube Ad Market sync token.' using errcode = '42501';
    end if;

    return jsonb_build_object(
        'publisher_id', (select secret.decrypted_secret from vault.decrypted_secrets as secret where secret.name = 'linktube_admob_publisher_id' limit 1),
        'app_id', (select secret.decrypted_secret from vault.decrypted_secrets as secret where secret.name = 'linktube_admob_app_id' limit 1),
        'client_id', (select secret.decrypted_secret from vault.decrypted_secrets as secret where secret.name = 'linktube_admob_oauth_client_id' limit 1),
        'client_secret', (select secret.decrypted_secret from vault.decrypted_secrets as secret where secret.name = 'linktube_admob_oauth_client_secret' limit 1),
        'refresh_token', (select secret.decrypted_secret from vault.decrypted_secrets as secret where secret.name = 'linktube_admob_oauth_refresh_token' limit 1)
    );
end;
$function$;

revoke all on function public.get_linktube_ad_market_sync_config(text) from public, anon, authenticated;
grant execute on function public.get_linktube_ad_market_sync_config(text) to service_role;

comment on function public.get_linktube_ad_market_sync_config(text) is
'Returns LinkTube AdMob publisher ID, LinkTube AdMob App ID and OAuth values only to service_role after validating the private sync token. Reports must be filtered to the LinkTube App ID to prevent data from other apps in the publisher account being included.';
