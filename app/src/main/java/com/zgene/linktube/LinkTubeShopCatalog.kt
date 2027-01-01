package com.zgene.linktube

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import java.net.HttpURLConnection
import java.net.URL

/**
 * Product fields returned by a creator-authorized marketplace API.
 * These values are transient and are never written to shop_products.
 */
internal data class LinkTubeShopProductPreview(
    val affiliateUrl: String,
    val provider: String,
    val title: String?,
    val brand: String?,
    val description: String?,
    val imageUrl: String?,
    val price: String?,
    val currency: String?,
    val error: String?
)

internal object LinkTubeShopCatalogStore {
    suspend fun preview(
        client: SupabaseClient,
        creatorId: String,
        affiliateUrl: String
    ): LinkTubeShopProductPreview {
        return fetchPreviews(client, creatorId, listOf(affiliateUrl))[affiliateUrl]
            ?: error("The marketplace API did not return a product preview.")
    }

    suspend fun fetchPreviews(
        client: SupabaseClient,
        creatorId: String,
        affiliateUrls: List<String>
    ): Map<String, LinkTubeShopProductPreview> = withContext(Dispatchers.IO) {
        val urls = affiliateUrls.map(String::trim).filter(String::isNotBlank).distinct().take(10)
        if (urls.isEmpty()) return@withContext emptyMap()

        val requestBody = buildJsonObject {
            put("creatorId", JsonPrimitive(creatorId))
            put("affiliateUrls", JsonArray(urls.map { url -> JsonPrimitive(url) }))
        }

        val endpoint = BuildConfig.SUPABASE_URL.trimEnd('/') + "/functions/v1/shop-product-preview"
        val accessToken = client.auth.currentSessionOrNull()?.accessToken
        val connection = (URL(endpoint).openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = 12_000
            readTimeout = 22_000
            doOutput = true
            setRequestProperty("Content-Type", "application/json")
            setRequestProperty("apikey", BuildConfig.SUPABASE_PUBLISHABLE_KEY)
            if (!accessToken.isNullOrBlank()) {
                setRequestProperty("Authorization", "Bearer $accessToken")
            }
        }

        try {
            connection.outputStream.bufferedWriter(Charsets.UTF_8).use { writer ->
                writer.write(requestBody.toString())
            }

            val status = connection.responseCode
            val responseStream = if (status in 200..299) connection.inputStream else connection.errorStream
            val responseText = responseStream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
            val response = runCatching { Json.parseToJsonElement(responseText).jsonObject }
                .getOrElse { error("The Shop API returned an unreadable response (HTTP $status).") }

            if (status !in 200..299) {
                val message = response["error"]?.jsonPrimitive?.contentOrNull
                error(message ?: "The Shop API request failed (HTTP $status).")
            }

            val products = response["products"]?.jsonArray ?: JsonArray(emptyList())
            products.mapNotNull { element ->
                val item = element as? JsonObject ?: return@mapNotNull null
                val affiliateUrl = item["affiliateUrl"]?.jsonPrimitive?.contentOrNull
                    ?: return@mapNotNull null
                LinkTubeShopProductPreview(
                    affiliateUrl = affiliateUrl,
                    provider = item["provider"]?.jsonPrimitive?.contentOrNull.orEmpty(),
                    title = item["title"]?.jsonPrimitive?.contentOrNull,
                    brand = item["brand"]?.jsonPrimitive?.contentOrNull,
                    description = item["description"]?.jsonPrimitive?.contentOrNull,
                    imageUrl = item["imageUrl"]?.jsonPrimitive?.contentOrNull,
                    price = item["price"]?.jsonPrimitive?.contentOrNull,
                    currency = item["currency"]?.jsonPrimitive?.contentOrNull,
                    error = item["error"]?.jsonPrimitive?.contentOrNull
                )
            }.associateBy { it.affiliateUrl }
        } finally {
            connection.disconnect()
        }
    }

    suspend fun saveApiCredentials(
        client: SupabaseClient,
        amazonClientId: String,
        amazonClientSecret: String,
        flipkartAffiliateId: String,
        flipkartAffiliateToken: String
    ) {
        client.postgrest.rpc(
            function = "save_my_shop_api_credentials",
            parameters = buildJsonObject {
                if (amazonClientId.isNotBlank()) {
                    put("p_amazon_client_id", JsonPrimitive(amazonClientId.trim()))
                }
                if (amazonClientSecret.isNotBlank()) {
                    put("p_amazon_client_secret", JsonPrimitive(amazonClientSecret.trim()))
                }
                if (flipkartAffiliateId.isNotBlank()) {
                    put("p_flipkart_affiliate_id", JsonPrimitive(flipkartAffiliateId.trim()))
                }
                if (flipkartAffiliateToken.isNotBlank()) {
                    put("p_flipkart_affiliate_token", JsonPrimitive(flipkartAffiliateToken.trim()))
                }
            }
        )
    }
}
