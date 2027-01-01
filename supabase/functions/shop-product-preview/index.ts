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

const json = (body: unknown, status = 200) =>
  new Response(JSON.stringify(body), {
    status,
    headers: { ...corsHeaders, "Content-Type": "application/json" },
  });

let amazonAccessToken: string | null = null;
let amazonTokenExpiresAt = 0;
const productPreviewCache = new Map<string, { product: ProductPreview; expiresAt: number }>();
const requestRateLimits = new Map<string, { windowStartedAt: number; count: number }>();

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
  if (isShortAmazon && !/(^|\.)amazon\.in$/i.test(resolved.hostname)) {
    throw new Error("This short link does not resolve to an Amazon India product.");
  }
  if (isShortFlipkart && !/(^|\.)flipkart\.com$/i.test(resolved.hostname)) {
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
    return `${currency} ${amount.toLocaleString("en-IN")}`;
  }
}

async function getAmazonToken(): Promise<string> {
  if (amazonAccessToken && Date.now() < amazonTokenExpiresAt - 60_000) {
    return amazonAccessToken;
  }
  const clientId = Deno.env.get("AMAZON_IN_CLIENT_ID");
  const clientSecret = Deno.env.get("AMAZON_IN_CLIENT_SECRET");
  if (!clientId || !clientSecret) {
    throw new Error("Amazon India Creators API credentials are not configured.");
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
    throw new Error("Amazon could not issue an API access token. Check the Creator API credentials and marketplace approval.");
  }
  amazonAccessToken = body.access_token;
  amazonTokenExpiresAt = Date.now() + Number(body.expires_in || 3600) * 1000;
  return amazonAccessToken;
}

async function getAmazonPreview(originalUrl: URL, resolvedUrl: URL): Promise<ProductPreview> {
  const asinMatch = resolvedUrl.pathname.match(/\/(?:dp|gp\/product|gp\/aw\/d)\/([A-Z0-9]{10})/i)
    ?? originalUrl.pathname.match(/\/(?:dp|gp\/product|gp\/aw\/d)\/([A-Z0-9]{10})/i);
  const asin = asinMatch?.[1]?.toUpperCase();
  if (!asin) throw new Error("Amazon product ID was not found in this affiliate URL.");

  const partnerTag = resolvedUrl.searchParams.get("tag")
    || originalUrl.searchParams.get("tag")
    || Deno.env.get("AMAZON_IN_PARTNER_TAG");
  if (!partnerTag) throw new Error("The Amazon affiliate tag is missing from the link.");

  const token = await getAmazonToken();
  const response = await fetch("https://creatorsapi.amazon/catalog/v1/getItems", {
    method: "POST",
    headers: {
      "Authorization": `Bearer ${token}`,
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
    throw new Error("Amazon's Creators API rejected this product lookup. Check affiliate eligibility and API access.");
  }
  const item = payload?.itemsResult?.items?.[0];
  if (!item) throw new Error("Amazon's API did not return this product.");

  const title = item?.itemInfo?.title?.displayValue
    || item?.itemInfo?.title?.displayValues?.[0];
  if (!title) throw new Error("Amazon's API did not provide a product title.");
  const imageUrl = item?.images?.primary?.large?.url
    || item?.images?.primary?.medium?.url;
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

async function getFlipkartPreview(originalUrl: URL, resolvedUrl: URL): Promise<ProductPreview> {
  const productId = resolvedUrl.searchParams.get("pid") || originalUrl.searchParams.get("pid");
  if (!productId) throw new Error("Flipkart product ID (pid) was not found in this link.");

  const affiliateId = Deno.env.get("FLIPKART_AFFILIATE_ID");
  const affiliateToken = Deno.env.get("FLIPKART_AFFILIATE_TOKEN");
  if (!affiliateId || !affiliateToken) {
    throw new Error("Flipkart Affiliate API credentials are not configured.");
  }
  const affiliateTag = resolvedUrl.searchParams.get("affid") || originalUrl.searchParams.get("affid");
  if (!affiliateTag) throw new Error("The Flipkart affiliate ID (affid) is missing from this link.");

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
    throw new Error("Flipkart's Affiliate API rejected this product lookup. Check the affiliate API token.");
  }
  const product = payload?.productBaseInfoV1;
  if (!product?.title) throw new Error("Flipkart's API did not return this product.");
  const images = product.imageUrls || {};
  const imageUrl = images["400x400"] || images["800x800"] || images["200x200"] || images["unknown"];
  const rawPrice = product.flipkartSpecialPrice?.amount
    ?? product.sellingPrice?.amount
    ?? product.maximumRetailPrice?.amount;
  const currency = product.flipkartSpecialPrice?.currency
    || product.sellingPrice?.currency
    || product.maximumRetailPrice?.currency
    || "INR";
  const description = typeof product.productDescription === "string"
    ? product.productDescription
    : undefined;
  return {
    affiliateUrl: originalUrl.toString(),
    provider: "Flipkart",
    title: product.title,
    brand: product.productBrand || undefined,
    description,
    imageUrl: typeof imageUrl === "string" ? imageUrl.replace(/^http:\/\//i, "https://") : undefined,
    price: amountText(rawPrice, currency),
    currency,
  };
}

async function previewOne(raw: string): Promise<ProductPreview> {
  const original = new URL(raw);
  if (original.protocol !== "https:") throw new Error("Use a secure HTTPS affiliate link.");

  const resolved = await resolveShortLink(original);
  const host = resolved.hostname.toLowerCase();
  if (host === "amazon.in" || host.endsWith(".amazon.in")) {
    return await getAmazonPreview(original, resolved);
  }
  if (host === "flipkart.com" || host.endsWith(".flipkart.com")) {
    return await getFlipkartPreview(original, resolved);
  }
  throw new Error("Only Amazon India and Flipkart affiliate product links are supported right now.");
}

Deno.serve(async (req) => {
  if (req.method === "OPTIONS") return new Response("ok", { headers: corsHeaders });
  if (req.method !== "POST") return json({ error: "Method not allowed." }, 405);

  const suppliedKey = req.headers.get("apikey") || "";
  const allowedKeys: string[] = [];
  const publicKeysJson = Deno.env.get("SUPABASE_PUBLISHABLE_KEYS");
  if (publicKeysJson) {
    try {
      const values = Object.values(JSON.parse(publicKeysJson) as Record<string, unknown>);
      for (const value of values) {
        if (typeof value === "string") allowedKeys.push(value);
      }
    } catch {
      // Fall through to the legacy anon key for older Supabase projects.
    }
  }
  const legacyAnonKey = Deno.env.get("SUPABASE_ANON_KEY");
  if (legacyAnonKey) allowedKeys.push(legacyAnonKey);
  if (!suppliedKey || !allowedKeys.includes(suppliedKey)) {
    return json({ error: "LinkTube could not authenticate this Shop request." }, 401);
  }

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

  let body: { affiliateUrl?: string; affiliateUrls?: string[] };
  try {
    body = await req.json();
  } catch {
    return json({ error: "Invalid request body." }, 400);
  }

  const urls = (Array.isArray(body.affiliateUrls) ? body.affiliateUrls : [body.affiliateUrl || ""])
    .map((value) => String(value).trim())
    .filter(Boolean);
  if (urls.length === 0 || urls.length > 10) {
    return json({ error: "Provide between 1 and 10 affiliate product links." }, 400);
  }

  const products = await Promise.all(urls.map(async (affiliateUrl) => {
    const cached = productPreviewCache.get(affiliateUrl);
    if (cached && cached.expiresAt > Date.now()) return cached.product;
    try {
      const product = await previewOne(affiliateUrl);
      if (product.title) {
        productPreviewCache.set(affiliateUrl, {
          product,
          expiresAt: Date.now() + 5 * 60_000,
        });
      }
      return product;
    } catch (error) {
      return {
        affiliateUrl,
        provider: "Unsupported or unavailable",
        error: error instanceof Error ? error.message : "The affiliate product could not be verified.",
      } satisfies ProductPreview;
    }
  }));

  return json({ products });
});
