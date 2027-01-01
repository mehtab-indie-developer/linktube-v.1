import { createClient, type SupabaseClient } from "npm:@supabase/supabase-js@2";

const corsHeaders = {
  "Access-Control-Allow-Origin": "*",
  "Access-Control-Allow-Headers": "authorization, x-client-info, apikey, content-type",
  "Access-Control-Allow-Methods": "POST, OPTIONS",
};

type ProductPreview = {
  affiliateUrl: string;
  provider: string;
  title?: string;
  brand?: string;
  description?: string;
  imageUrl?: string;
  price?: string;
  currency?: string;
  error?: string;
};

type CreatorCredentials = {
  amazon?: { client_id?: string; client_secret?: string } | null;
  flipkart?: { affiliate_id?: string; affiliate_token?: string } | null;
};

const json = (body: unknown, status = 200) =>
  new Response(JSON.stringify(body), {
    status,
    headers: { ...corsHeaders, "Content-Type": "application/json" },
  });

function parseDefaultSecret(raw: string | undefined): string | null {
  if (!raw) return null;
  try {
    const parsed = JSON.parse(raw) as Record<string, unknown>;
    const value = parsed.default;
    return typeof value === "string" && value.length > 0 ? value : null;
  } catch {
    return null;
  }
}

const supabaseUrl = Deno.env.get("SUPABASE_URL") || "";
const supabasePublishableKeys: string[] = [];
const publishableKeysRaw = Deno.env.get("SUPABASE_PUBLISHABLE_KEYS");
if (publishableKeysRaw) {
  try {
    for (const value of Object.values(JSON.parse(publishableKeysRaw) as Record<string, unknown>)) {
      if (typeof value === "string") supabasePublishableKeys.push(value);
    }
  } catch {
    // Older projects may expose the legacy anon key instead.
  }
}
const legacyAnonKey = Deno.env.get("SUPABASE_ANON_KEY");
if (legacyAnonKey) supabasePublishableKeys.push(legacyAnonKey);

const serviceRoleKey =
  parseDefaultSecret(Deno.env.get("SUPABASE_SECRET_KEYS")) ||
  Deno.env.get("SUPABASE_SERVICE_ROLE_KEY") ||
  "";

const admin: SupabaseClient | null =
  supabaseUrl && serviceRoleKey
    ? createClient(supabaseUrl, serviceRoleKey, {
        auth: { persistSession: false, autoRefreshToken: false, detectSessionInUrl: false },
      })
    : null;

async function resolveShortLink(input: URL): Promise<URL> {
  const host = input.hostname.toLowerCase();
  const isShortAmazon = host === "amzn.in" || host === "amzn.to";
  const isShortFlipkart = host === "fkrt.it";
  if (!isShortAmazon && !isShortFlipkart) return input;

  let response = await fetch(input.toString(), {
    method: "HEAD",
    redirect: "follow",
    signal: AbortSignal.timeout(8000),
  }).catch(() => null);

  if (!response || !response.ok || new URL(response.url).hostname.toLowerCase() === host) {
    response = await fetch(input.toString(), {
      method: "GET",
      headers: { Range: "bytes=0-0" },
      redirect: "follow",
      signal: AbortSignal.timeout(8000),
    });
  }

  const resolved = new URL(response.url);
  const resolvedHost = resolved.hostname.toLowerCase();
  if (isShortAmazon && resolvedHost !== "amazon.in" && !resolvedHost.endsWith(".amazon.in")) {
    throw new Error("This short link does not resolve to an Amazon India product.");
  }
  if (isShortFlipkart && resolvedHost !== "flipkart.com" && !resolvedHost.endsWith(".flipkart.com")) {
    throw new Error("This short link does not resolve to a Flipkart product.");
  }
  return resolved;
}

function amountText(value: unknown, currency = "INR"): string | undefined {
  if (value === null || value === undefined || value === "") return undefined;
  const amount = Number(value);
  if (!Number.isFinite(amount)) return undefined;
  try {
    return new Intl.NumberFormat("en-IN", {
      style: "currency",
      currency,
      maximumFractionDigits: 2,
    }).format(amount);
  } catch {
    return currency + " " + amount.toLocaleString("en-IN");
  }
}

function extractAsin(url: URL): string | null {
  const segments = url.pathname.split("/").filter(Boolean);
  for (let index = 0; index < segments.length - 1; index += 1) {
    const marker = segments[index].toLowerCase();
    const candidate = segments[index + 1].toUpperCase();
    if ((marker === "dp" || marker === "product" || marker === "d") &&
        candidate.length === 10 &&
        [...candidate].every((char) => "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789".includes(char))) {
      return candidate;
    }
  }
  return null;
}

async function getAmazonToken(credentials: CreatorCredentials["amazon"]): Promise<string> {
  const clientId = credentials?.client_id;
  const clientSecret = credentials?.client_secret;
  if (!clientId || !clientSecret) {
    throw new Error("Connect your own Amazon Creators API credentials in your Shop settings. You can still save this affiliate link.");
  }

  const response = await fetch("https://api.amazon.co.uk/auth/o2/token", {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({
      grant_type: "client_credentials",
      client_id: clientId,
      client_secret: clientSecret,
      scope: "creatorsapi::default",
    }),
    signal: AbortSignal.timeout(12_000),
  });
  const body = await response.json().catch(() => ({}));
  if (!response.ok || typeof body.access_token !== "string") {
    throw new Error("Amazon did not accept this creator's API credentials or the account is not approved for Creators API.");
  }
  return body.access_token;
}

async function getAmazonPreview(
  originalUrl: URL,
  resolvedUrl: URL,
  credentials: CreatorCredentials["amazon"]
): Promise<ProductPreview> {
  const asin = extractAsin(resolvedUrl) || extractAsin(originalUrl);
  if (!asin) throw new Error("Amazon product ID was not found in this affiliate URL.");

  const partnerTag =
    resolvedUrl.searchParams.get("tag") || originalUrl.searchParams.get("tag");
  if (!partnerTag) {
    throw new Error("This Amazon affiliate link has no Partner Tag. Use your own tagged affiliate link; LinkTube will not substitute another creator's tag.");
  }

  const token = await getAmazonToken(credentials);
  const response = await fetch("https://creatorsapi.amazon/catalog/v1/getItems", {
    method: "POST",
    headers: {
      Authorization: "Bearer " + token,
      "Content-Type": "application/json",
      "x-marketplace": "www.amazon.in",
    },
    body: JSON.stringify({
      itemIds: [asin],
      itemIdType: "ASIN",
      marketplace: "www.amazon.in",
      partnerTag,
      resources: [
        "images.primary.large",
        "images.primary.medium",
        "itemInfo.title",
        "itemInfo.features",
        "offersV2.listings.price",
      ],
    }),
    signal: AbortSignal.timeout(15_000),
  });
  const payload = await response.json().catch(() => ({}));
  if (!response.ok) {
    throw new Error("Amazon's Creators API rejected this creator's product lookup. Check their account eligibility and API access.");
  }

  const item = payload?.itemsResult?.items?.[0];
  if (!item) throw new Error("Amazon's API did not return this product.");

  const title =
    item?.itemInfo?.title?.displayValue || item?.itemInfo?.title?.displayValues?.[0];
  if (!title) throw new Error("Amazon's API did not provide a product title.");

  const imageUrl = item?.images?.primary?.large?.url || item?.images?.primary?.medium?.url;
  const offerPrice = item?.offersV2?.listings?.[0]?.price?.money;
  const price = amountText(offerPrice?.amount, offerPrice?.currencyCode || "INR");
  const features = item?.itemInfo?.features?.displayValues;

  return {
    affiliateUrl: originalUrl.toString(),
    provider: "Amazon India",
    title,
    description: Array.isArray(features) ? features.slice(0, 3).join(" • ") : undefined,
    imageUrl,
    price,
    currency: offerPrice?.currencyCode || (price ? "INR" : undefined),
  };
}

async function getFlipkartPreview(
  originalUrl: URL,
  resolvedUrl: URL,
  credentials: CreatorCredentials["flipkart"]
): Promise<ProductPreview> {
  const productId = resolvedUrl.searchParams.get("pid") || originalUrl.searchParams.get("pid");
  if (!productId) throw new Error("Flipkart product ID (pid) was not found in this affiliate URL.");

  const affiliateId = credentials?.affiliate_id;
  const affiliateToken = credentials?.affiliate_token;
  if (!affiliateId || !affiliateToken) {
    throw new Error("Connect your own Flipkart Affiliate ID and API Token in your Shop settings. You can still save this affiliate link.");
  }

  const affiliateTag = resolvedUrl.searchParams.get("affid") || originalUrl.searchParams.get("affid");
  if (!affiliateTag) {
    throw new Error("This Flipkart link has no affiliate tracking ID (affid). Use your own tagged affiliate link.");
  }

  const apiUrl = new URL("https://affiliate-api.flipkart.net/affiliate/1.0/product.json");
  apiUrl.searchParams.set("id", productId);
  const response = await fetch(apiUrl, {
    headers: {
      "Fk-Affiliate-Id": affiliateId,
      "Fk-Affiliate-Token": affiliateToken,
    },
    signal: AbortSignal.timeout(15_000),
  });
  const payload = await response.json().catch(() => ({}));
  if (!response.ok) {
    throw new Error("Flipkart's Affiliate API rejected this creator's credentials. Check their affiliate API access.");
  }

  const product = payload?.productBaseInfoV1;
  if (!product?.title) throw new Error("Flipkart's API did not return this product.");

  const images = product.imageUrls || {};
  let imageUrl = images["400x400"] || images["800x800"] || images["200x200"] || images["unknown"];
  if (typeof imageUrl === "string" && imageUrl.startsWith("http://")) {
    imageUrl = "https://" + imageUrl.slice(7);
  }

  const rawPrice =
    product.flipkartSpecialPrice?.amount ??
    product.sellingPrice?.amount ??
    product.maximumRetailPrice?.amount;
  const currency =
    product.flipkartSpecialPrice?.currency ||
    product.sellingPrice?.currency ||
    product.maximumRetailPrice?.currency ||
    "INR";
  const description = typeof product.productDescription === "string"
    ? product.productDescription
    : undefined;

  return {
    affiliateUrl: originalUrl.toString(),
    provider: "Flipkart",
    title: product.title,
    brand: product.productBrand || undefined,
    description,
    imageUrl: typeof imageUrl === "string" ? imageUrl : undefined,
    price: amountText(rawPrice, currency),
    currency,
  };
}

async function previewOne(raw: string, credentials: CreatorCredentials): Promise<ProductPreview> {
  const original = new URL(raw);
  if (original.protocol !== "https:") throw new Error("Use a secure HTTPS affiliate link.");

  const resolved = await resolveShortLink(original);
  const host = resolved.hostname.toLowerCase();

  if (host === "amazon.in" || host.endsWith(".amazon.in")) {
    return await getAmazonPreview(original, resolved, credentials.amazon);
  }
  if (host === "flipkart.com" || host.endsWith(".flipkart.com")) {
    return await getFlipkartPreview(original, resolved, credentials.flipkart);
  }
  throw new Error("Only Amazon India and Flipkart affiliate product links are supported right now.");
}

function isUuid(value: string): boolean {
  if (value.length !== 36) return false;
  return [8, 13, 18, 23].every((position) => value[position] === "-") &&
    [...value].every((char, index) =>
      [8, 13, 18, 23].includes(index) || "0123456789abcdefABCDEF".includes(char)
    );
}

const requestRateLimits = new Map<string, { windowStartedAt: number; count: number }>();

Deno.serve(async (req) => {
  if (req.method === "OPTIONS") return new Response("ok", { headers: corsHeaders });
  if (req.method !== "POST") return json({ error: "Method not allowed." }, 405);

  const suppliedKey = req.headers.get("apikey") || "";
  if (!suppliedKey || !supabasePublishableKeys.includes(suppliedKey)) {
    return json({ error: "LinkTube could not authenticate this Shop request." }, 401);
  }
  if (!admin) return json({ error: "Shop product lookup is temporarily unavailable." }, 503);

  const clientKey = req.headers.get("x-forwarded-for")?.split(",")[0]?.trim() || "unknown";
  const now = Date.now();
  const rateLimit = requestRateLimits.get(clientKey);
  if (!rateLimit || now - rateLimit.windowStartedAt >= 60_000) {
    requestRateLimits.set(clientKey, { windowStartedAt: now, count: 1 });
  } else {
    rateLimit.count += 1;
    if (rateLimit.count > 30) {
      return json({ error: "Shop product preview limit reached. Try again in a minute." }, 429);
    }
  }

  let body: { creatorId?: string; affiliateUrl?: string; affiliateUrls?: string[] };
  try {
    body = await req.json();
  } catch {
    return json({ error: "Invalid request body." }, 400);
  }

  const creatorId = String(body.creatorId || "").trim();
  if (!isUuid(creatorId)) return json({ error: "A valid creator ID is required." }, 400);

  const urls = (Array.isArray(body.affiliateUrls) ? body.affiliateUrls : [body.affiliateUrl || ""])
    .map((value) => String(value).trim())
    .filter(Boolean);
  if (urls.length === 0 || urls.length > 10) {
    return json({ error: "Provide between 1 and 10 affiliate product links." }, 400);
  }

  const authorization = req.headers.get("authorization") || "";
  let authenticatedUserId: string | null = null;
  if (authorization.toLowerCase().startsWith("bearer ")) {
    const token = authorization.slice(7).trim();
    const userClient = createClient(supabaseUrl, suppliedKey, {
      global: { headers: { Authorization: "Bearer " + token } },
      auth: { persistSession: false, autoRefreshToken: false, detectSessionInUrl: false },
    });
    const { data, error } = await userClient.auth.getUser();
    if (error || !data.user) return json({ error: "Your LinkTube sign-in session is invalid. Sign in again." }, 401);
    authenticatedUserId = data.user.id;
  }

  const isCreator = authenticatedUserId === creatorId;
  if (!isCreator) {
    const { data: profile, error: profileError } = await admin
      .from("profiles")
      .select("profile_complete")
      .eq("id", creatorId)
      .maybeSingle();
    if (profileError || profile?.profile_complete !== true) {
      return json({ error: "This creator Shop is not publicly available." }, 403);
    }

    const { data: savedProducts, error: productsError } = await admin
      .from("shop_products")
      .select("affiliate_url")
      .eq("user_id", creatorId)
      .eq("is_visible", true)
      .in("affiliate_url", urls);
    if (productsError) return json({ error: "Could not verify this creator's public Shop links." }, 500);

    const allowedUrls = new Set((savedProducts || []).map((row: { affiliate_url: string }) => row.affiliate_url));
    if (urls.some((url) => !allowedUrls.has(url))) {
      return json({ error: "Only products already visible in this creator's Shop can be previewed publicly." }, 403);
    }
  }

  const { data: credentials, error: credentialError } = await admin.rpc(
    "get_shop_api_credentials_for_edge",
    { p_creator_id: creatorId }
  );
  if (credentialError) {
    return json({ error: "Could not securely load this creator's own marketplace API settings." }, 500);
  }

  const creatorCredentials = (credentials || {}) as CreatorCredentials;
  const products = await Promise.all(urls.map(async (affiliateUrl) => {
    try {
      return await previewOne(affiliateUrl, creatorCredentials);
    } catch (error) {
      let provider = "Affiliate product";
      try {
        const host = new URL(affiliateUrl).hostname.toLowerCase();
        if (host.includes("amazon") || host === "amzn.in" || host === "amzn.to") provider = "Amazon India";
        else if (host.includes("flipkart") || host === "fkrt.it") provider = "Flipkart";
      } catch {
        // Keep generic provider label for invalid URLs.
      }
      return {
        affiliateUrl,
        provider,
        error: error instanceof Error ? error.message : "The affiliate product could not be verified.",
      } satisfies ProductPreview;
    }
  }));

  return json({ products });
});
