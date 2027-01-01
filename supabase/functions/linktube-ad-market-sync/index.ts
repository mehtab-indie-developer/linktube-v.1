import "jsr:@supabase/functions-js/edge-runtime.d.ts";
import { createClient } from "npm:@supabase/supabase-js@2.49.1";

type Json = Record<string, unknown>;

const corsHeaders = {
  "Access-Control-Allow-Origin": "*",
  "Access-Control-Allow-Headers": "content-type, x-linktube-sync-token",
  "Access-Control-Allow-Methods": "POST, OPTIONS",
};

function jsonResponse(status: number, body: Json) {
  return new Response(JSON.stringify(body), {
    status,
    headers: { ...corsHeaders, "Content-Type": "application/json" },
  });
}

function datePartsInTimeZone(date: Date, timeZone: string) {
  const parts = new Intl.DateTimeFormat("en-CA", {
    timeZone,
    year: "numeric",
    month: "2-digit",
    day: "2-digit",
  }).formatToParts(date);
  const value = (type: string) => parts.find((part) => part.type === type)?.value ?? "";
  return value("year") + "-" + value("month") + "-" + value("day");
}

function shiftIsoDate(isoDate: string, days: number) {
  const [year, month, day] = isoDate.split("-").map(Number);
  const shifted = new Date(Date.UTC(year, month - 1, day + days));
  return shifted.getUTCFullYear() + "-" +
    String(shifted.getUTCMonth() + 1).padStart(2, "0") + "-" +
    String(shifted.getUTCDate()).padStart(2, "0");
}

function apiDate(isoDate: string) {
  const [year, month, day] = isoDate.split("-").map(Number);
  return { year, month, day };
}

function numericMetric(value: unknown, currencyMicros = false): number {
  if (value === null || value === undefined) return 0;
  if (typeof value === "number") return currencyMicros ? value / 1_000_000 : value;
  if (typeof value === "string") {
    const parsed = Number(value);
    return Number.isFinite(parsed) ? (currencyMicros ? parsed / 1_000_000 : parsed) : 0;
  }
  if (typeof value === "object") {
    const item = value as Record<string, unknown>;
    if (item.microsValue !== undefined) return Number(item.microsValue) / 1_000_000;
    if (item.integerValue !== undefined) return Number(item.integerValue);
    if (item.doubleValue !== undefined) return Number(item.doubleValue);
    if (item.value !== undefined) return Number(item.value);
  }
  return 0;
}

function normalizeFormat(value: string | undefined) {
  const format = (value ?? "").trim().toLowerCase().replace(/[\s-]+/g, "_");
  const supported = new Set([
    "banner",
    "native",
    "interstitial",
    "rewarded",
    "rewarded_interstitial",
    "app_open",
  ]);
  return supported.has(format) ? format : "other";
}

async function readReportMessages(response: Response): Promise<Record<string, unknown>[]> {
  const raw = await response.text();
  try {
    const parsed = JSON.parse(raw);
    if (Array.isArray(parsed)) return parsed.filter((item) => item && typeof item === "object");
    if (parsed && typeof parsed === "object") return [parsed as Record<string, unknown>];
  } catch {
    // Some streaming transports can return one JSON object per line.
  }

  const messages: Record<string, unknown>[] = [];
  for (const line of raw.split(/\r?\n/).map((item) => item.trim()).filter(Boolean)) {
    try {
      const item = JSON.parse(line);
      if (item && typeof item === "object") messages.push(item as Record<string, unknown>);
    } catch {
      // Ignore non-JSON stream framing lines; the caller checks for report rows.
    }
  }
  return messages;
}

async function exchangeRefreshToken(clientId: string, clientSecret: string, refreshToken: string) {
  const body = new URLSearchParams({
    client_id: clientId,
    client_secret: clientSecret,
    refresh_token: refreshToken,
    grant_type: "refresh_token",
  });
  const response = await fetch("https://oauth2.googleapis.com/token", {
    method: "POST",
    headers: { "Content-Type": "application/x-www-form-urlencoded" },
    body,
  });
  const payload = await response.json().catch(() => ({}));
  if (!response.ok || typeof payload.access_token !== "string") {
    throw new Error("Google OAuth refresh failed (" + response.status + "): " + JSON.stringify(payload).slice(0, 500));
  }
  return payload.access_token as string;
}

async function googleGet(url: string, accessToken: string) {
  const response = await fetch(url, {
    headers: { Authorization: "Bearer " + accessToken },
  });
  const payload = await response.json().catch(() => ({}));
  if (!response.ok) {
    throw new Error("AdMob API request failed (" + response.status + "): " + JSON.stringify(payload).slice(0, 700));
  }
  return payload as Record<string, unknown>;
}

Deno.serve(async (request) => {
  if (request.method === "OPTIONS") {
    return new Response("ok", { headers: corsHeaders });
  }
  if (request.method !== "POST") {
    return jsonResponse(405, { error: "Method not allowed." });
  }

  const supabaseUrl = Deno.env.get("SUPABASE_URL");
  const serviceRoleKey = Deno.env.get("SUPABASE_SERVICE_ROLE_KEY");
  if (!supabaseUrl || !serviceRoleKey) {
    return jsonResponse(500, { error: "Supabase server configuration is unavailable." });
  }

  const syncToken = request.headers.get("x-linktube-sync-token") ?? "";
  if (!syncToken) {
    return jsonResponse(401, { error: "Missing scheduled sync authorization." });
  }

  const supabase = createClient(supabaseUrl, serviceRoleKey, {
    auth: { persistSession: false, autoRefreshToken: false },
  });

  const { data: config, error: configError } = await supabase.rpc(
    "get_linktube_ad_market_sync_config",
    { p_sync_token: syncToken },
  );
  if (configError || !config || typeof config !== "object") {
    return jsonResponse(401, { error: "Invalid scheduled sync authorization." });
  }

  const values = config as Record<string, unknown>;
  const publisherId = String(values.publisher_id ?? "").trim();
  const appId = String(values.app_id ?? "").trim();
  const clientId = String(values.client_id ?? "").trim();
  const clientSecret = String(values.client_secret ?? "").trim();
  const refreshToken = String(values.refresh_token ?? "").trim();

  const runInsert = await supabase
    .from("linktube_ad_market_sync_runs")
    .insert({
      status: "running",
      started_at: new Date().toISOString(),
      publisher_id: publisherId || null,
      app_id: appId || null,
    })
    .select("id")
    .single();

  if (runInsert.error || !runInsert.data?.id) {
    return jsonResponse(500, { error: "Could not create the Ad Market sync record." });
  }
  const runId = runInsert.data.id as string;

  const finishRun = async (runValues: Record<string, unknown>) => {
    await supabase
      .from("linktube_ad_market_sync_runs")
      .update({ ...runValues, finished_at: new Date().toISOString() })
      .eq("id", runId);
  };

  if (!appId || !/^ca-app-pub-[0-9]+~[0-9]+$/.test(appId)) {
    const message = "The LinkTube AdMob App ID is missing or invalid. Add the production App ID (ca-app-pub-...~...) to Supabase Vault so reports cannot include other apps in the publisher account.";
    await finishRun({ status: "configuration_required", error_message: message });
    return jsonResponse(424, { status: "configuration_required", message });
  }

  if (!clientId || !clientSecret || !refreshToken) {
    const message = "AdMob OAuth is not configured. Add the OAuth client ID, OAuth client secret and refresh token to Supabase Vault before the first successful report sync.";
    await finishRun({
      status: "configuration_required",
      error_message: message,
    });
    return jsonResponse(424, { status: "configuration_required", message });
  }

  try {
    const accessToken = await exchangeRefreshToken(clientId, clientSecret, refreshToken);

    let account: Record<string, unknown> = {};
    if (publisherId) {
      account = await googleGet(
        "https://admob.googleapis.com/v1/accounts/" + encodeURIComponent(publisherId),
        accessToken,
      );
    } else {
      const accountsPayload = await googleGet("https://admob.googleapis.com/v1/accounts", accessToken);
      const accounts = Array.isArray(accountsPayload.account) ? accountsPayload.account : [];
      if (accounts.length !== 1) {
        throw new Error("The AdMob Google account has multiple publisher accounts. Add the exact LinkTube publisher ID to Supabase Vault as linktube_admob_publisher_id.");
      }
      account = accounts[0] as Record<string, unknown>;
    }

    const resolvedPublisherId = String(account.publisherId ?? publisherId).trim();
    const accountCurrency = String(account.currencyCode ?? "").trim().toUpperCase();
    const reportingTimeZone = String(account.reportingTimeZone ?? "America/Los_Angeles").trim();

    if (!resolvedPublisherId || !/^[A-Z]{3}$/.test(accountCurrency)) {
      throw new Error("AdMob did not return a valid publisher ID and account currency.");
    }

    const today = datePartsInTimeZone(new Date(), reportingTimeZone);
    const reportEndDate = shiftIsoDate(today, -1);
    const reportStartDate = shiftIsoDate(today, -7);

    const reportUrl = "https://admob.googleapis.com/v1/accounts/" +
      encodeURIComponent(resolvedPublisherId) + "/networkReport:generate";
    const reportResponse = await fetch(reportUrl, {
      method: "POST",
      headers: {
        Authorization: "Bearer " + accessToken,
        "Content-Type": "application/json",
      },
      body: JSON.stringify({
        reportSpec: {
          dateRange: {
            startDate: apiDate(reportStartDate),
            endDate: apiDate(reportEndDate),
          },
          dimensions: ["DATE", "APP", "FORMAT", "COUNTRY"],
          dimensionFilters: [{
            dimension: "APP",
            matchesAny: { values: [appId] },
          }],
          metrics: [
            "ESTIMATED_EARNINGS",
            "IMPRESSIONS",
            "IMPRESSION_RPM",
            "MATCHED_REQUESTS",
            "CLICKS",
            "IMPRESSION_CTR",
            "SHOW_RATE",
          ],
          maxReportRows: 100000,
        },
      }),
    });

    if (!reportResponse.ok) {
      const details = (await reportResponse.text()).slice(0, 900);
      throw new Error("AdMob network report failed (" + reportResponse.status + "): " + details);
    }

    const messages = await readReportMessages(reportResponse);
    const headerMessage = messages.find((message) => message.header)?.header as Record<string, unknown> | undefined;
    const headerSettings = (headerMessage?.localizationSettings ?? {}) as Record<string, unknown>;
    const reportCurrency = String(headerSettings.currencyCode ?? accountCurrency).toUpperCase();

    const rows: Record<string, unknown>[] = [];
    for (const message of messages) {
      const row = message.row as Record<string, unknown> | undefined;
      if (!row) continue;
      const dimensions = (row.dimensionValues ?? {}) as Record<string, unknown>;
      const metrics = (row.metricValues ?? {}) as Record<string, unknown>;
      const dateValue = String((dimensions.DATE as Record<string, unknown> | undefined)?.value ?? "");
      const appValue = String((dimensions.APP as Record<string, unknown> | undefined)?.value ?? "");
      const formatValue = String((dimensions.FORMAT as Record<string, unknown> | undefined)?.value ?? "");
      const countryValue = String((dimensions.COUNTRY as Record<string, unknown> | undefined)?.value ?? "ZZ").toUpperCase();
      if (!/^\d{8}$/.test(dateValue) || appValue !== appId) continue;

      const reportDate = dateValue.slice(0, 4) + "-" + dateValue.slice(4, 6) + "-" + dateValue.slice(6, 8);
      const metric = (name: string) => metrics[name] as Record<string, unknown> | undefined;
      const impressions = Math.max(0, Math.round(numericMetric(metric("IMPRESSIONS"))));
      const earnings = Math.max(0, numericMetric(metric("ESTIMATED_EARNINGS"), true));
      const impressionRpm = Math.max(0, numericMetric(metric("IMPRESSION_RPM"), true));

      rows.push({
        report_date: reportDate,
        ad_format: normalizeFormat(formatValue),
        country_code: /^[A-Z]{2}$/.test(countryValue) ? countryValue : "ZZ",
        currency_code: reportCurrency,
        impressions,
        estimated_earnings: earnings,
        impression_rpm: impressionRpm,
        matched_requests: Math.max(0, Math.round(numericMetric(metric("MATCHED_REQUESTS")))),
        clicks: Math.max(0, Math.round(numericMetric(metric("CLICKS")))),
        impression_ctr: numericMetric(metric("IMPRESSION_CTR")),
        show_rate: numericMetric(metric("SHOW_RATE")),
        reporting_time_zone: reportingTimeZone,
        source: "admob_network_report",
        fetched_at: new Date().toISOString(),
        raw_report: row,
      });
    }

    let upserted = 0;
    if (rows.length > 0) {
      const { error: upsertError } = await supabase
        .from("linktube_ad_market_daily")
        .upsert(rows, { onConflict: "report_date,ad_format,country_code,currency_code" });
      if (upsertError) throw new Error("Could not save AdMob report rows: " + upsertError.message);
      upserted = rows.length;
    }

    await finishRun({
      status: "success",
      report_start_date: reportStartDate,
      report_end_date: reportEndDate,
      report_currency: reportCurrency,
      account_currency: accountCurrency,
      reporting_time_zone: reportingTimeZone,
      rows_received: rows.length,
      rows_upserted: upserted,
      publisher_id: resolvedPublisherId,
      error_message: null,
    });

    return jsonResponse(200, {
      status: "success",
      publisher_id: resolvedPublisherId,
      account_currency: accountCurrency,
      report_currency: reportCurrency,
      reporting_time_zone: reportingTimeZone,
      report_start_date: reportStartDate,
      report_end_date: reportEndDate,
      rows_received: rows.length,
      rows_upserted: upserted,
    });
  } catch (error) {
    const message = error instanceof Error ? error.message : "Unexpected AdMob report error.";
    await finishRun({ status: "failed", error_message: message.slice(0, 1200) });
    return jsonResponse(502, { status: "failed", error: message });
  }
});
