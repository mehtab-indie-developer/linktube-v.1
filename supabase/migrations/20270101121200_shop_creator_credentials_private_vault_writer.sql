create schema if not exists private;
revoke all on schema private from public, anon;
grant usage on schema private to authenticated;

create or replace function private.save_my_shop_api_credentials(
  p_amazon_client_id text default null,
  p_amazon_client_secret text default null,
  p_flipkart_affiliate_id text default null,
  p_flipkart_affiliate_token text default null
)
returns jsonb
language plpgsql
security definer
set search_path = ''
as $$
declare
  v_user_id uuid := auth.uid();
  v_secret_name text;
  v_secret_id uuid;
  v_secret_value text;
begin
  if v_user_id is null then
    raise exception 'Sign in to save your own marketplace API credentials.';
  end if;

  if (nullif(btrim(p_amazon_client_id), '') is null)
     <> (nullif(btrim(p_amazon_client_secret), '') is null) then
    raise exception 'Enter both your Amazon Client ID and Client Secret.';
  end if;
  if (nullif(btrim(p_flipkart_affiliate_id), '') is null)
     <> (nullif(btrim(p_flipkart_affiliate_token), '') is null) then
    raise exception 'Enter both your Flipkart Affiliate ID and API Token.';
  end if;

  if nullif(btrim(p_amazon_client_id), '') is not null then
    v_secret_name := 'linktube_shop_amazon_' || v_user_id::text;
    v_secret_value := jsonb_build_object(
      'client_id', btrim(p_amazon_client_id),
      'client_secret', btrim(p_amazon_client_secret)
    )::text;
    select id into v_secret_id from vault.decrypted_secrets where name = v_secret_name limit 1;
    if v_secret_id is null then
      perform vault.create_secret(v_secret_value, v_secret_name,
        'Creator-owned Amazon India Creators API credentials for LinkTube Shop');
    else
      perform vault.update_secret(v_secret_id, v_secret_value, v_secret_name,
        'Creator-owned Amazon India Creators API credentials for LinkTube Shop');
    end if;
  end if;

  if nullif(btrim(p_flipkart_affiliate_id), '') is not null then
    v_secret_name := 'linktube_shop_flipkart_' || v_user_id::text;
    v_secret_value := jsonb_build_object(
      'affiliate_id', btrim(p_flipkart_affiliate_id),
      'affiliate_token', btrim(p_flipkart_affiliate_token)
    )::text;
    select id into v_secret_id from vault.decrypted_secrets where name = v_secret_name limit 1;
    if v_secret_id is null then
      perform vault.create_secret(v_secret_value, v_secret_name,
        'Creator-owned Flipkart Affiliate API credentials for LinkTube Shop');
    else
      perform vault.update_secret(v_secret_id, v_secret_value, v_secret_name,
        'Creator-owned Flipkart Affiliate API credentials for LinkTube Shop');
    end if;
  end if;

  return jsonb_build_object(
    'amazonConfigured', exists (select 1 from vault.decrypted_secrets
      where name = 'linktube_shop_amazon_' || v_user_id::text),
    'flipkartConfigured', exists (select 1 from vault.decrypted_secrets
      where name = 'linktube_shop_flipkart_' || v_user_id::text)
  );
end;
$$;

revoke all on function private.save_my_shop_api_credentials(text, text, text, text) from public, anon;
grant execute on function private.save_my_shop_api_credentials(text, text, text, text) to authenticated;

create or replace function public.save_my_shop_api_credentials(
  p_amazon_client_id text default null,
  p_amazon_client_secret text default null,
  p_flipkart_affiliate_id text default null,
  p_flipkart_affiliate_token text default null
)
returns jsonb
language sql
security invoker
set search_path = ''
as $$
  select private.save_my_shop_api_credentials(
    p_amazon_client_id,
    p_amazon_client_secret,
    p_flipkart_affiliate_id,
    p_flipkart_affiliate_token
  );
$$;

revoke all on function public.save_my_shop_api_credentials(text, text, text, text) from public, anon;
grant execute on function public.save_my_shop_api_credentials(text, text, text, text) to authenticated;
