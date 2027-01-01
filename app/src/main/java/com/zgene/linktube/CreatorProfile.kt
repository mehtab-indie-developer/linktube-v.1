package com.zgene.linktube

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material.icons.filled.Collections
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.ui.window.Dialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.user.UserInfo
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.storage.storage
import kotlinx.coroutines.launch
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.longOrNull
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import java.net.URI

private val UniverseBlue = Color(0xFF075FEA)
private val UniverseRed = Color(0xFFE50920)
private val UniversePurple = Color(0xFF8C164D)
private val UniverseNavy get() = LinkTubeAppTheme.background
private val UniverseInk get() = LinkTubeAppTheme.text
private val UniverseMuted get() = LinkTubeAppTheme.mutedText
private val UniverseCanvas get() = LinkTubeAppTheme.background

// Soft elevation and a moving diagonal sheen keep light profile surfaces from blending together.
private fun Modifier.profileReflectivePanel(panelShape: Shape): Modifier =
    graphicsLayer {
        shadowElevation = if (LinkTubeAppTheme.isDark) 7.dp.toPx() else 11.dp.toPx()
        shape = panelShape
        clip = true
    }.drawWithCache {
        val sheen = if (LinkTubeAppTheme.isDark) 0.10f else 0.22f
        val reflection = Brush.linearGradient(
            colorStops = arrayOf(
                0f to Color.Transparent,
                0.36f to Color.White.copy(alpha = sheen),
                0.46f to Color.White.copy(alpha = sheen * 0.35f),
                0.58f to Color.Transparent,
                1f to Color.Transparent
            ),
            start = Offset(0f, 0f),
            end = Offset(size.width, size.height)
        )
        onDrawWithContent {
            drawContent()
            drawRect(reflection)
        }
    }

internal fun UserInfo.metadataString(vararg keys: String): String? =
    keys.firstNotNullOfOrNull { key ->
        userMetadata?.get(key)?.jsonPrimitive?.contentOrNull?.takeIf { it.isNotBlank() }
    }

internal data class LinkTubeProfile(
    val id: String,
    val channelName: String,
    val profession: String,
    val bio: String,
    val avatarUrl: String?,
    val country: String,
    val websiteUrl: String?,
    val profileComplete: Boolean,
    val totalViews: Long? = null
)

internal data class LinkTubeSocialLink(
    val platform: String,
    val url: String,
    val isVisible: Boolean,
    val sortOrder: Int
)

internal data class LinkTubeShopProduct(
    val id: String,
    val affiliateUrl: String,
    val isVisible: Boolean,
    val sortOrder: Int
)

internal data class LinkTubeProfileModule(
    val moduleKey: String,
    val isEnabled: Boolean,
    val sortOrder: Int
)

internal data class LinkTubeMeme(
    val id: String,
    val memeCode: String,
    val title: String,
    val tags: List<String>,
    val imageUrl: String,
    val createdAt: String,
    val viewCount: Long = 0L,
    val likeCount: Long = 0L
)

internal data class LinkTubeProfileBundle(
    val profile: LinkTubeProfile? = null,
    val links: List<LinkTubeSocialLink> = emptyList(),
    val modules: List<LinkTubeProfileModule> = emptyList(),
    val products: List<LinkTubeShopProduct> = emptyList(),
    val publishedVideos: List<DemoVideo> = emptyList(),
    val publishedShorts: List<DemoVideo> = emptyList(),
    val publishedMemes: List<LinkTubeMeme> = emptyList()
)

private fun JsonObject.stringValue(key: String): String =
    this[key]?.jsonPrimitive?.contentOrNull.orEmpty()

private fun JsonObject.nullableStringValue(key: String): String? =
    this[key]?.jsonPrimitive?.contentOrNull?.takeIf { it.isNotBlank() }

private fun JsonObject.booleanValue(key: String): Boolean =
    this[key]?.jsonPrimitive?.booleanOrNull ?: false

private fun JsonObject.intValue(key: String): Int =
    this[key]?.jsonPrimitive?.intOrNull ?: 0

internal object LinkTubeProfileStore {
    suspend fun loadPublicContent(
        client: SupabaseClient,
        currentCreatorId: String? = null,
        currentCreatorAvatarUrl: String? = null
    ): List<DemoVideo> {
        // Completed creator profiles are public; map their display names to published posts.
        val creatorNames = client.from("profiles")
            .select { filter { eq("profile_complete", true) } }
            .decodeList<JsonObject>()
            .associate { row ->
                row.stringValue("id") to row.stringValue("channel_name")
                    .ifBlank { "LinkTube Creator" }
            }

        // Google keeps each creator's profile photo in Supabase Auth provider metadata.
        // Read only the Google-hosted photo URL for completed public creators. Nothing is
        // copied into LinkTube's profile table or Storage, and failed lookups don't block feed loading.
        val creatorAvatars = runCatching {
            creatorNames.keys.toList().chunked(100).flatMap { batch ->
                client.postgrest.rpc(
                    function = "get_public_creator_google_avatars",
                    parameters = buildJsonObject {
                        put("p_creator_ids", JsonArray(batch.map { JsonPrimitive(it) }))
                    }
                ).decodeList<JsonObject>()
            }.associate { row ->
                row.stringValue("creator_id") to row.stringValue("google_avatar_url")
            }
        }.getOrDefault(emptyMap())

        val publicContentRows = client.from("creator_content")
            .select { filter { eq("visibility", "public") } }
            .decodeList<JsonObject>()
            .sortedByDescending { it.stringValue("created_at") }
            .distinctBy { item ->
                val sourceUrl = item.nullableStringValue("source_url")
                    ?: item.nullableStringValue("media_url").orEmpty()
                "${item.stringValue("content_type")}:$sourceUrl"
            }
        val publicContentMetrics = runCatching {
            LinkTubeContentEngagementStore.loadMetrics(
                client,
                publicContentRows.map { it.stringValue("id") }
            )
        }.getOrDefault(emptyMap())

        return publicContentRows.mapNotNull { item ->
                val contentCode = item.stringValue("content_code").trim()
                    .takeIf { it.isNotBlank() } ?: return@mapNotNull null
                val sourceUrl = item.nullableStringValue("source_url")
                    ?: item.nullableStringValue("media_url")
                    ?: return@mapNotNull null
                val contentType = item.stringValue("content_type").lowercase()
                if (contentType != "video" && contentType != "shot") return@mapNotNull null

                val isShot = contentType == "shot"
                val creatorId = item.stringValue("creator_id")
                val contentId = item.stringValue("id").takeIf { it.isNotBlank() }
                val metric = contentId?.let { publicContentMetrics[it] }
                DemoVideo(
                    id = Int.MIN_VALUE + (contentCode.hashCode() and 0x3fffffff),
                    creator = creatorNames[creatorId] ?: "LinkTube Creator",
                    title = item.stringValue("title").ifBlank { "YouTube video" },
                    views = (metric?.viewCount ?: 0L).toString(),
                    age = "",
                    category = item.stringValue("category").ifBlank { "Other" },
                    source = item.stringValue("source_platform").ifBlank { "YouTube" },
                    duration = "",
                    live = false,
                    first = Color(0xFF1B4B42),
                    second = Color(0xFF4B9E77),
                    thumbnail = R.drawable.home_featured,
                    avatar = R.drawable.short_creator,
                    ratingVotes = listOf(0, 0, 0, 0, 0),
                    connectedPlatforms = listOf("YouTube"),
                    contentUrl = sourceUrl,
                    aspectRatio = if (isShot) 9f / 16f else 16f / 9f,
                    contentCodeOverride = contentCode,
                    contentId = contentId,
                    viewCount = metric?.viewCount ?: 0L,
                    likeCount = metric?.likeCount ?: 0L,
                    isLiked = metric?.isLiked ?: false,
                    description = item.stringValue("description"),
                    // The content row's creator_id is authoritative even if the
                    // channel profile is incomplete; subscriptions reference auth.users.
                    creatorId = creatorId.takeIf { it.isNotBlank() },
                    googleAvatarUrl = if (creatorId == currentCreatorId) {
                        currentCreatorAvatarUrl?.takeIf { it.startsWith("https://") || it.startsWith("http://") }
                            ?: creatorAvatars[creatorId]
                    } else {
                        creatorAvatars[creatorId]
                    }
                )
            }
    }

    suspend fun load(
        client: SupabaseClient,
        userId: String,
        preferredAvatarUrl: String? = null
    ): LinkTubeProfileBundle {
        val profileJson = client.from("profiles")
            .select { filter { eq("id", userId) } }
            .decodeList<JsonObject>()
            .firstOrNull()

        // Resolve the public creator's Google avatar using the same protected RPC
        // used by Home feed cards. Avatar lookup failure must never block a profile.
        val publicGoogleAvatarUrl = preferredAvatarUrl
            ?.takeIf { it.startsWith("https://") || it.startsWith("http://") }
            ?: runCatching {
            client.postgrest.rpc(
                function = "get_public_creator_google_avatars",
                parameters = buildJsonObject {
                    put("p_creator_ids", JsonArray(listOf(JsonPrimitive(userId))))
                }
            ).decodeList<JsonObject>()
                .firstOrNull()
                ?.stringValue("google_avatar_url")
                ?.takeIf { it.startsWith("https://") || it.startsWith("http://") }
        }.getOrNull()

        val links = client.from("profile_links")
            .select { filter { eq("user_id", userId) } }
            .decodeList<JsonObject>()
            .map {
                LinkTubeSocialLink(
                    platform = it.stringValue("platform"),
                    url = it.stringValue("url"),
                    isVisible = it.booleanValue("is_visible"),
                    sortOrder = it.intValue("sort_order")
                )
            }
            .sortedBy { it.sortOrder }

        val modules = client.from("profile_modules")
            .select { filter { eq("user_id", userId) } }
            .decodeList<JsonObject>()
            .map {
                LinkTubeProfileModule(
                    moduleKey = it.stringValue("module_key"),
                    isEnabled = it.booleanValue("is_enabled"),
                    sortOrder = it.intValue("sort_order")
                )
            }
            .sortedBy { it.sortOrder }

        val products = client.from("shop_products")
            .select { filter { eq("user_id", userId) } }
            .decodeList<JsonObject>()
            .map {
                LinkTubeShopProduct(
                    id = it.stringValue("id"),
                    affiliateUrl = it.stringValue("affiliate_url"),
                    isVisible = it.booleanValue("is_visible"),
                    sortOrder = it.intValue("sort_order")
                )
            }
            .filter { it.isVisible }
            .sortedBy { it.sortOrder }

        // Profile Videos and Shorts come from the same creator_content rows that Create publishes.
        // This query is scoped to the signed-in creator and only displays public publications.
        val creatorName = profileJson?.stringValue("channel_name")
            ?.takeIf { it.isNotBlank() } ?: "LinkTube Creator"
        val publishedContentRows = client.from("creator_content")
            .select {
                filter {
                    eq("creator_id", userId)
                    eq("visibility", "public")
                }
            }
            .decodeList<JsonObject>()
            .sortedByDescending { it.stringValue("created_at") }
            .distinctBy { item ->
                val url = item.nullableStringValue("source_url")
                    ?: item.nullableStringValue("media_url").orEmpty()
                "${item.stringValue("content_type")}:$url"
            }
        val publishedContentMetrics = runCatching {
            LinkTubeContentEngagementStore.loadMetrics(
                client,
                publishedContentRows.map { it.stringValue("id") }
            )
        }.getOrDefault(emptyMap())

        val publishedContent = publishedContentRows.mapNotNull { item ->
                val contentCode = item.stringValue("content_code").trim()
                    .takeIf { it.isNotBlank() } ?: return@mapNotNull null
                val sourceUrl = item.nullableStringValue("source_url")
                    ?: item.nullableStringValue("media_url")
                    ?: return@mapNotNull null
                val contentType = item.stringValue("content_type").lowercase()
                if (contentType != "video" && contentType != "shot") return@mapNotNull null

                val isShot = contentType == "shot"
                val contentId = item.stringValue("id").takeIf { it.isNotBlank() }
                val metric = contentId?.let { publishedContentMetrics[it] }
                DemoVideo(
                    id = contentCode.hashCode(),
                    creator = creatorName,
                    title = item.stringValue("title"),
                    views = (metric?.viewCount ?: 0L).toString(),
                    age = "",
                    category = item.stringValue("category").ifBlank { "Other" },
                    source = item.stringValue("source_platform").ifBlank { "YouTube" },
                    duration = "",
                    live = false,
                    first = Color(0xFF1B4B42),
                    second = Color(0xFF4B9E77),
                    thumbnail = R.drawable.home_featured,
                    avatar = R.drawable.short_creator,
                    ratingVotes = listOf(0, 0, 0, 0, 0),
                    connectedPlatforms = listOf("YouTube"),
                    contentUrl = sourceUrl,
                    aspectRatio = if (isShot) 9f / 16f else 16f / 9f,
                    contentCodeOverride = contentCode,
                    contentId = contentId,
                    viewCount = metric?.viewCount ?: 0L,
                    likeCount = metric?.likeCount ?: 0L,
                    isLiked = metric?.isLiked ?: false,
                    description = item.stringValue("description"),
                    creatorId = userId,
                    googleAvatarUrl = publicGoogleAvatarUrl
                )
            }

        // Memes live in a separate table so the existing video/Short publishing
        // constraints and daily upload accounting are not changed.
        val basePublishedMemes = client.from("creator_memes")
            .select {
                filter {
                    eq("creator_id", userId)
                    eq("visibility", "public")
                }
            }
            .decodeList<JsonObject>()
            .sortedByDescending { it.stringValue("created_at") }
            .mapNotNull { item ->
                val imageUrl = item.nullableStringValue("image_url")
                    ?.takeIf { it.startsWith("https://") } ?: return@mapNotNull null
                val tags = (item["tags"] as? JsonArray)
                    ?.mapNotNull { tag -> tag.jsonPrimitive.contentOrNull }
                    .orEmpty()
                LinkTubeMeme(
                    id = item.stringValue("id"),
                    memeCode = item.stringValue("meme_code"),
                    title = item.stringValue("title"),
                    tags = tags,
                    imageUrl = imageUrl,
                    createdAt = item.stringValue("created_at")
                )
            }
        val memeMetrics = runCatching {
            LinkTubeMemeEngagementStore.loadMetrics(client, basePublishedMemes.map { it.id })
        }.getOrDefault(emptyMap())
        val publishedMemes = basePublishedMemes.map { meme ->
            val metrics = memeMetrics[meme.id]
            meme.copy(
                viewCount = metrics?.viewCount ?: 0L,
                likeCount = metrics?.likeCount ?: 0L
            )
        }

        val profile = profileJson?.let {
            LinkTubeProfile(
                id = it.stringValue("id"),
                channelName = it.stringValue("channel_name"),
                profession = it.stringValue("profession"),
                bio = it.stringValue("bio"),
                avatarUrl = publicGoogleAvatarUrl,
                country = it.stringValue("country"),
                websiteUrl = it.nullableStringValue("website_url"),
                profileComplete = it.booleanValue("profile_complete"),
                totalViews = it["total_views"]?.jsonPrimitive?.longOrNull
            )
        }

        return LinkTubeProfileBundle(
            profile = profile,
            links = links,
            modules = modules,
            products = products,
            publishedVideos = publishedContent.filterNot { it.isShortForm },
            publishedShorts = publishedContent.filter { it.isShortForm },
            publishedMemes = publishedMemes
        )
    }

    suspend fun saveProfile(
        client: SupabaseClient,
        userId: String,
        channelName: String,
        profession: String,
        bio: String,
        country: String,
        websiteUrl: String?
    ) {
        // Keep the profile private until every requested profile field and social link is saved.
        val payload = buildJsonObject {
            put("id", JsonPrimitive(userId))
            put("channel_name", JsonPrimitive(channelName))
            put("profession", JsonPrimitive(profession))
            put("bio", JsonPrimitive(bio))
            put("country", JsonPrimitive(country))
            put("website_url", websiteUrl?.let { JsonPrimitive(it) } ?: JsonNull)
            put("profile_complete", JsonPrimitive(false))
        }
        client.from("profiles").upsert(payload) { onConflict = "id" }
    }

    suspend fun saveSocialLinks(
        client: SupabaseClient,
        userId: String,
        values: Map<String, String>
    ) {
        values.entries.forEachIndexed { index, entry ->
            val platform = entry.key
            val url = entry.value.trim()
            if (url.isBlank()) {
                client.from("profile_links").delete {
                    filter {
                        eq("user_id", userId)
                        eq("platform", platform)
                    }
                }
            } else {
                val normalizedUrl = if (url.startsWith("http://", true) || url.startsWith("https://", true)) {
                    url
                } else {
                    "https://$url"
                }
                val payload = buildJsonObject {
                    put("user_id", JsonPrimitive(userId))
                    put("platform", JsonPrimitive(platform))
                    put("url", JsonPrimitive(normalizedUrl))
                    put("is_visible", JsonPrimitive(true))
                    put("sort_order", JsonPrimitive(index * 10))
                }
                client.from("profile_links").upsert(payload) {
                    onConflict = "user_id,platform"
                }
            }
        }
    }

    suspend fun markProfileComplete(client: SupabaseClient, userId: String) {
        val payload = buildJsonObject { put("profile_complete", JsonPrimitive(true)) }
        client.from("profiles").update(payload) { filter { eq("id", userId) } }
    }

    suspend fun addShopProduct(
        client: SupabaseClient,
        userId: String,
        affiliateUrl: String
    ) {
        val uri = runCatching { URI(affiliateUrl.trim()) }.getOrNull()
        require(uri?.scheme == "https" && !uri.host.isNullOrBlank()) {
            "Enter a valid HTTPS affiliate product link."
        }
        val payload = buildJsonObject {
            put("user_id", JsonPrimitive(userId))
            put("affiliate_url", JsonPrimitive(affiliateUrl.trim()))
            put("is_visible", JsonPrimitive(true))
            put("sort_order", JsonPrimitive(0))
        }
        client.from("shop_products").insert(payload)
    }
}

private val linkTubeSocialPlatforms = listOf(
    "YouTube", "Instagram", "Facebook", "TikTok", "X", "LinkedIn", "Twitch", "Discord"
)

@Composable
internal fun LinkTubeProfileEditorScreen(
    client: SupabaseClient, userId: String, email: String, googleName: String,
    googleAvatarUrl: String?, initialProfile: LinkTubeProfile?,
    initialLinks: List<LinkTubeSocialLink>, isFirstSetup: Boolean,
    onBack: () -> Unit, onSaved: (LinkTubeProfile) -> Unit
) {
    var channelName by remember(userId, initialProfile?.channelName) {
        mutableStateOf(initialProfile?.channelName?.takeIf { it.isNotBlank() } ?: googleName)
    }
    var profession by remember(userId, initialProfile?.profession) {
        mutableStateOf(initialProfile?.profession.orEmpty())
    }
    var bio by remember(userId, initialProfile?.bio) { mutableStateOf(initialProfile?.bio.orEmpty()) }
    var country by remember(userId, initialProfile?.country) { mutableStateOf(initialProfile?.country.orEmpty()) }
    var website by remember(userId, initialProfile?.websiteUrl) { mutableStateOf(initialProfile?.websiteUrl.orEmpty()) }
    val avatarModel: Any? = googleAvatarUrl
        ?.takeIf { it.startsWith("https://") || it.startsWith("http://") }
    val initialSocialMap = remember(initialLinks) { initialLinks.associate { it.platform to it.url } }
    val socialValues = remember(initialLinks) {
        mutableStateOf(linkTubeSocialPlatforms.associateWith { initialSocialMap[it].orEmpty() })
    }
    var saving by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var showSocials by remember { mutableStateOf(initialLinks.isNotEmpty()) }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val hostActivity = remember(context) { context.linkTubeActivity() }
    val progress = listOf(channelName, profession).count { it.isNotBlank() } / 2f
    val animatedProgress by animateFloatAsState(progress, tween(420), label = "profile-progress")

    Column(Modifier.fillMaxSize().background(UniverseNavy).verticalScroll(rememberScrollState())) {
        Box(Modifier.fillMaxWidth().background(Brush.linearGradient(listOf(UniverseRed, UniversePurple, UniverseBlue)))) {
            Column(
                Modifier.fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(Color.Transparent, UniverseNavy.copy(alpha = 0.62f))))
                    .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 24.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack) { Icon(Icons.Filled.ArrowBack, "Back", tint = Color.White) }
                    Column(Modifier.weight(1f)) {
                        Text("LINKTUBE / CREATOR", color = Color.White.copy(alpha = 0.78f), fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.6.sp)
                        Text(if (isFirstSetup) "Create your universe" else "Edit your universe", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                    }
                    Icon(Icons.Filled.AutoAwesome, null, tint = Color.White, modifier = Modifier.size(25.dp))
                }
                Spacer(Modifier.height(22.dp))
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(15.dp)) {
                    Box(
                        Modifier.size(88.dp).clip(CircleShape)
                            .background(Brush.linearGradient(listOf(Color.White, Color(0xFF90B7FF), UniverseRed)))
                            .padding(3.dp).clip(CircleShape).background(UniverseNavy),
                        contentAlignment = Alignment.Center
                    ) {
                        if (avatarModel != null) {
                            AsyncImage(avatarModel, "Profile photo", Modifier.fillMaxSize().clip(CircleShape), contentScale = ContentScale.Crop)
                        } else Icon(Icons.Filled.Person, null, tint = Color.White, modifier = Modifier.size(42.dp))
                    }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Surface(shape = RoundedCornerShape(30.dp), color = Color(0xFF0C9F77)) {
                            Text("✓  GOOGLE CONNECTED", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp))
                        }
                        Text(channelName.ifBlank { "Your channel name" }, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(email, color = Color.White.copy(alpha = 0.78f), fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(
                            "Google account photo · managed in Google Account",
                            color = Color.White.copy(alpha = 0.68f),
                            fontSize = 9.sp
                        )
                    }
                }
                Spacer(Modifier.height(18.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("PROFILE COMPLETION", color = Color.White.copy(alpha = 0.80f), fontWeight = FontWeight.Bold, fontSize = 9.sp, letterSpacing = 1.2.sp)
                    Spacer(Modifier.weight(1f))
                    Text("${(animatedProgress * 100).toInt()}%", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 11.sp)
                }
                Spacer(Modifier.height(7.dp))
                Box(Modifier.fillMaxWidth().height(6.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.24f))) {
                    Box(Modifier.fillMaxWidth(animatedProgress).height(6.dp).clip(CircleShape).background(Brush.horizontalGradient(listOf(Color.White, Color(0xFFB9D4FF)))))
                }
            }
        }

        Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 18.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            UniverseFormSection("01", "Your identity", "Choose how viewers will recognise your channel") {
                PremiumProfileField("CHANNEL NAME", channelName, { channelName = it }, "Your channel name")
                PremiumProfileField("PROFESSION", profession, { profession = it.take(80) }, "e.g. Educator, Gamer, Musician")
            }
            UniverseFormSection("02", "Tell your story", "A few details make your universe yours") {
                PremiumProfileField("ABOUT YOU", bio, { bio = it.take(500) }, "What do you create? (500 characters)", multiline = true)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    Text("${bio.length}/500", color = UniverseMuted, fontSize = 10.sp)
                }
                PremiumProfileField("COUNTRY", country, { country = it }, "Country or region")
                PremiumProfileField("WEBSITE", website, { website = it }, "https://yourwebsite.com")
            }

            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)).background(LinkTubeAppTheme.surface)
                    .animateContentSize().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("03  /  YOUR CONNECTIONS", color = UniverseBlue, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.2.sp)
                        Text("Bring your platforms together", color = UniverseInk, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Text("Only links you add will appear on your profile.", color = UniverseMuted, fontSize = 10.sp)
                    }
                    TextButton(onClick = { showSocials = !showSocials }) {
                        Text(if (showSocials) "Hide" else "Add links", color = UniverseBlue, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    }
                }
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    linkTubeSocialPlatforms.forEach { platform ->
                        CreatorPlatformToken(platform, socialValues.value[platform].orEmpty().isNotBlank())
                    }
                }
                AnimatedVisibility(
                    visible = showSocials,
                    enter = fadeIn(tween(220)) + slideInVertically(tween(260)) { it / 8 },
                    exit = fadeOut(tween(160)) + slideOutVertically(tween(160)) { it / 10 }
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        linkTubeSocialPlatforms.forEach { platform ->
                            PremiumProfileField(platform.uppercase(), socialValues.value[platform].orEmpty(), { value ->
                                socialValues.value = socialValues.value.toMutableMap().apply { put(platform, value) }
                            }, "Paste your $platform profile link")
                        }
                    }
                }
            }

            AnimatedVisibility(visible = !error.isNullOrBlank(), enter = fadeIn(tween(160)) + slideInVertically(tween(180)) { it / 5 }) {
                Surface(color = Color(0xFF4A1F32), shape = RoundedCornerShape(14.dp), border = BorderStroke(1.dp, Color(0xFFB44A66).copy(alpha = 0.55f))) {
                    Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Link, null, tint = Color(0xFFFFA4B5))
                        Spacer(Modifier.width(8.dp))
                        Text(error.orEmpty(), color = Color(0xFFFFCED7), fontSize = 11.sp)
                    }
                }
            }

            Button(
                onClick = {
                    val invalidSocial = socialValues.value.entries.firstOrNull { (_, raw) ->
                        raw.isNotBlank() && runCatching {
                            val candidate = if (raw.startsWith("http://", true) || raw.startsWith("https://", true)) raw else "https://$raw"
                            val parsed = URI(candidate)
                            parsed.host.isNullOrBlank() || parsed.scheme !in listOf("https", "http")
                        }.getOrDefault(true)
                    }
                    when {
                        channelName.trim().length < 2 -> error = "Add a channel name with at least 2 characters."
                        website.isNotBlank() && !website.startsWith("https://", true) && !website.startsWith("http://", true) -> error = "Website must start with https:// or http://."
                        invalidSocial != null -> error = "Check the ${invalidSocial.key} link. Enter a valid URL."
                        else -> {
                            error = null
                            val activity = hostActivity
                            if (activity == null) {
                                error = "Unable to open the rewarded ad. Please try again."
                            } else {
                                saving = true
                                val adStarted = LinkTubeAds.showRewarded(activity, onRewardEarned = { _, _ ->
                                    scope.launch {
                                        try {
                                            LinkTubeProfileStore.saveProfile(
                                                client,
                                                userId,
                                                channelName.trim(),
                                                profession.trim(),
                                                bio.trim().take(500),
                                                country.trim(),
                                                website.trim().takeIf { it.isNotBlank() }
                                            )
                                            LinkTubeProfileStore.saveSocialLinks(client, userId, socialValues.value)
                                            LinkTubeProfileStore.markProfileComplete(client, userId)
                                            android.widget.Toast.makeText(activity, "Profile submitted successfully!", android.widget.Toast.LENGTH_LONG).show()
                                            onSaved(LinkTubeProfile(userId, channelName.trim(), profession.trim(), bio.trim().take(500), googleAvatarUrl, country.trim(), website.trim().takeIf { it.isNotBlank() }, true))
                                        } catch (e: Exception) {
                                            error = e.message?.take(240) ?: "Could not save your profile. Please try again."
                                        } finally { saving = false }
                                    }
                                }, onDismissedWithoutReward = {
                                    saving = false
                                })
                                if (!adStarted) saving = false
                            }
                        }
                    }
                },
                enabled = !saving,
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(17.dp),
                colors = ButtonDefaults.buttonColors(containerColor = UniverseBlue)
            ) {
                if (saving) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(19.dp), strokeWidth = 2.dp)
                    Spacer(Modifier.width(9.dp))
                    Text("Creating your universe…", fontWeight = FontWeight.Bold)
                } else {
                    Icon(Icons.Filled.AutoAwesome, null)
                    Spacer(Modifier.width(9.dp))
                    Text(if (isFirstSetup) "▶  Watch ad & Create My Universe" else "▶  Watch ad & Save Changes", fontWeight = FontWeight.ExtraBold)
                }
            }
            Text("Your profile is saved securely to your LinkTube account. You can update it any time.", color = Color(0xFF8294B4), fontSize = 10.sp)
        }
    }
}

@Composable
private fun UniverseFormSection(number: String, title: String, subtitle: String, content: @Composable () -> Unit) {
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)).background(LinkTubeAppTheme.surfaceElevated).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(13.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(11.dp)) {
            Box(Modifier.size(34.dp).clip(RoundedCornerShape(11.dp)).background(Brush.linearGradient(listOf(UniverseBlue, UniversePurple))), contentAlignment = Alignment.Center) {
                Text(number, color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 11.sp)
            }
            Column {
                Text(title, color = UniverseInk, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Text(subtitle, color = UniverseMuted, fontSize = 10.sp)
            }
        }
        content()
    }
}

@Composable
private fun PremiumProfileField(label: String, value: String, onValueChange: (String) -> Unit, hint: String, multiline: Boolean = false) {
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Text(label, color = UniverseMuted, fontWeight = FontWeight.ExtraBold, fontSize = 9.sp, letterSpacing = 0.8.sp)
        OutlinedTextField(
            value = value, onValueChange = onValueChange, modifier = Modifier.fillMaxWidth(),
            singleLine = !multiline, minLines = if (multiline) 3 else 1, maxLines = if (multiline) 5 else 1,
            placeholder = { Text(hint, color = UniverseMuted, fontSize = 12.sp) },
            shape = RoundedCornerShape(13.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = UniverseInk, unfocusedTextColor = UniverseInk,
                focusedBorderColor = UniverseBlue, unfocusedBorderColor = LinkTubeAppTheme.outline,
                focusedContainerColor = LinkTubeAppTheme.surfaceMuted, unfocusedContainerColor = LinkTubeAppTheme.surfaceMuted,
                cursorColor = UniverseBlue, focusedPlaceholderColor = UniverseMuted,
                unfocusedPlaceholderColor = UniverseMuted
            )
        )
    }
}

@Composable
private fun CreatorPlatformToken(platform: String, connected: Boolean) {
    val (initial, tint) = when (platform) {
        "YouTube" -> "▶" to Color(0xFFE50920)
        "Instagram" -> "◎" to Color(0xFFD76DAD)
        "Facebook" -> "f" to Color(0xFF3478E5)
        "TikTok" -> "♪" to Color(0xFF63D8D4)
        "X" -> "X" to LinkTubeAppTheme.text
        "LinkedIn" -> "in" to Color(0xFF3E9BE8)
        "Twitch" -> "T" to Color(0xFF9B7AF0)
        "Discord" -> "◉" to Color(0xFF7289DA)
        else -> platform.take(1) to LinkTubeAppTheme.text
    }
    Surface(shape = RoundedCornerShape(12.dp), color = tint.copy(alpha = if (connected) 0.28f else 0.14f), border = BorderStroke(1.dp, tint.copy(alpha = if (connected) 0.85f else 0.35f))) {
        Row(Modifier.padding(horizontal = 10.dp, vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(initial, color = tint, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
            Spacer(Modifier.width(5.dp))
            Text(if (connected) "Added" else platform, color = LinkTubeAppTheme.text, fontSize = 9.sp, fontWeight = FontWeight.Bold, maxLines = 1)
        }
    }
}

@Composable
internal fun LinkTubeSubscribePill(
    isSubscribed: Boolean,
    busy: Boolean,
    onClick: () -> Unit,
    compact: Boolean = false
) {
    val shineProgress by rememberInfiniteTransition(label = "subscribe-reflection").animateFloat(
        initialValue = -1f,
        targetValue = 2f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1900, delayMillis = 550),
            repeatMode = RepeatMode.Restart
        ),
        label = "subscribe-reflection-progress"
    )
    val shape = RoundedCornerShape(30.dp)
    val reflectionModifier = if (!isSubscribed && !busy) {
        Modifier.drawWithCache {
            val startX = size.width * (shineProgress - 0.58f)
            val reflectionBrush = Brush.linearGradient(
                colorStops = arrayOf(
                    0f to Color.Transparent,
                    0.45f to Color.White.copy(alpha = 0.42f),
                    0.58f to Color.White.copy(alpha = 0.18f),
                    1f to Color.Transparent
                ),
                start = Offset(startX, 0f),
                end = Offset(startX + size.width * 0.62f, size.height)
            )
            onDrawWithContent {
                drawContent()
                drawRect(reflectionBrush)
            }
        }
    } else {
        Modifier
    }

    Box(
        modifier = Modifier
            .height(if (compact) 27.dp else 40.dp)
            .clip(shape)
            .background(
                Brush.horizontalGradient(
                    if (isSubscribed) {
                        listOf(
                            LinkTubeAppTheme.surfaceMuted,
                            LinkTubeAppTheme.surfaceMuted
                        )
                    } else {
                        listOf(Color(0xFF0A70F5), UniverseBlue, Color(0xFF064FC4))
                    }
                )
            )
            .then(reflectionModifier)
            .clickable(enabled = !busy, onClick = onClick)
            .border(
                width = 1.dp,
                color = if (isSubscribed) LinkTubeAppTheme.outline else Color.White.copy(alpha = 0.30f),
                shape = shape
            )
            .padding(horizontal = if (compact) 10.dp else 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(if (compact) 4.dp else 6.dp)
        ) {
            when {
                busy -> CircularProgressIndicator(
                    modifier = Modifier.size(if (compact) 12.dp else 15.dp),
                    color = if (isSubscribed) UniverseInk else Color.White,
                    strokeWidth = 1.6.dp
                )
                isSubscribed -> Icon(
                    Icons.Filled.CheckCircle,
                    contentDescription = null,
                    tint = UniverseInk,
                    modifier = Modifier.size(if (compact) 12.dp else 15.dp)
                )
                else -> Icon(
                    Icons.Filled.PersonAdd,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(if (compact) 13.dp else 16.dp)
                )
            }
            Text(
                when {
                    busy -> "Please wait"
                    isSubscribed -> "Subscribed"
                    else -> "Subscribe"
                },
                color = if (isSubscribed) UniverseInk else Color.White,
                fontSize = if (compact) 9.sp else 11.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
        }
    }
}

@Composable
internal fun LinkTubeCreatorUniverseScreen(
    client: SupabaseClient,
    profile: LinkTubeProfile, links: List<LinkTubeSocialLink>, modules: List<LinkTubeProfileModule>,
    products: List<LinkTubeShopProduct>, publishedVideos: List<DemoVideo>,
    publishedShorts: List<DemoVideo>, publishedMemes: List<LinkTubeMeme> = emptyList(),
    availablePlatforms: List<LinkTubePlatform>,
    onPlatformClick: (LinkTubePlatform) -> Unit, onOpenVideo: (DemoVideo) -> Unit,
    onBack: () -> Unit, onEditProfile: () -> Unit,
    onAddProduct: () -> Unit, onOpenProduct: (String) -> Unit, onShareProfile: () -> Unit,
    totalViews: Long? = profile.totalViews,
    isOwnProfile: Boolean = true,
    isSubscribed: Boolean = false,
    subscriptionBusy: Boolean = false,
    onToggleSubscription: () -> Unit = {},
    onCreatorClick: (String) -> Unit = {},
    onShareVideo: (DemoVideo) -> Unit = {},
    onToggleWatchLater: (DemoVideo) -> Unit = {},
    savedWatchLaterContentCodes: Set<String> = emptySet()
) {
    val context = LocalContext.current
    val canonicalProfileAvatarUrl = profile.avatarUrl
        ?.takeIf { it.startsWith("https://") || it.startsWith("http://") }
    val profileVideos = remember(profile.id, canonicalProfileAvatarUrl, publishedVideos) {
        publishedVideos.map { video ->
            video.copy(googleAvatarUrl = canonicalProfileAvatarUrl ?: video.googleAvatarUrl)
        }
    }
    val profileShorts = remember(profile.id, canonicalProfileAvatarUrl, publishedShorts) {
        publishedShorts.map { short ->
            short.copy(googleAvatarUrl = canonicalProfileAvatarUrl ?: short.googleAvatarUrl)
        }
    }
    var bannerAssetsReady by remember(profile.id) { mutableStateOf(false) }
    val bannerImportScope = rememberCoroutineScope()
    var bannerImportInProgress by remember(profile.id) { mutableStateOf(false) }
    var bannerImportMessage by remember(profile.id) { mutableStateOf<String?>(null) }
    val bannerPackPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            bannerImportScope.launch {
                bannerImportInProgress = true
                bannerImportMessage = null
                try {
                    val count = LinkTubeProfileBannerAssetStore.importZip(context, uri)
                    bannerAssetsReady = true
                    bannerImportMessage = "$count banners imported successfully. The first five are free; banners 6–50 are Pro."
                } catch (error: Exception) {
                    bannerImportMessage = error.message?.take(180)
                        ?: "Could not import the banner pack."
                } finally {
                    bannerImportInProgress = false
                }
            }
        }
    }
    LaunchedEffect(profile.id) {
        bannerAssetsReady = runCatching {
            LinkTubeProfileBannerAssetStore.ensureGenerated(context)
            true
        }.getOrDefault(false)
    }
    val bannerPreferences = remember(profile.id) {
        context.getSharedPreferences("linktube_profile_banners", 0)
    }
    var selectedBanner by remember(profile.id) {
        mutableStateOf(bannerPreferences.getInt(profile.id, 0).coerceIn(0, 4))
    }
    val premiumBannerTransition = rememberInfiniteTransition(label = "profile-pro-banners")
    val premiumBannerPhase by premiumBannerTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2600),
            repeatMode = RepeatMode.Reverse
        ),
        label = "premium-banner-motion"
    )
    val premiumBannerAtmosphere by premiumBannerTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 7600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "premium-banner-atmosphere"
    )
    var showBannerPicker by remember { mutableStateOf(false) }
    var showProBannerMessage by remember { mutableStateOf(false) }
    var selectedSection by remember { mutableStateOf("Videos") }
    val enabledModules = modules.filter { it.isEnabled }.sortedBy { it.sortOrder }
    val visibleLinks = links.filter { it.isVisible }.sortedBy { it.sortOrder }
    val visibleProducts = products.filter { it.isVisible }.sortedBy { it.sortOrder }
    val shopProductKey = visibleProducts.joinToString("|") { "${it.id}:${it.affiliateUrl}" }
    var shopProductPreviews by remember(profile.id) {
        mutableStateOf<Map<String, LinkTubeShopProductPreview>>(emptyMap())
    }
    var shopPreviewLoading by remember(profile.id) { mutableStateOf(false) }
    var shopPreviewError by remember(profile.id) { mutableStateOf<String?>(null) }
    LaunchedEffect(profile.id, shopProductKey) {
        if (visibleProducts.isEmpty()) {
            shopProductPreviews = emptyMap()
            shopPreviewError = null
        } else {
            shopPreviewLoading = true
            shopPreviewError = null
            try {
                shopProductPreviews = LinkTubeShopCatalogStore.fetchPreviews(
                    client,
                    profile.id,
                    visibleProducts.map { it.affiliateUrl }
                )
            } catch (error: Exception) {
                shopPreviewError = error.message?.take(220)
                    ?: "Could not load product details from the affiliate marketplace."
            } finally {
                shopPreviewLoading = false
            }
        }
    }
    val tabs = listOf("Videos", "Shorts", "Memes", "Shop", "About")

    if (showBannerPicker) {
        Dialog(onDismissRequest = { showBannerPicker = false }) {
            Surface(
                modifier = Modifier.fillMaxWidth().heightIn(max = 560.dp),
                shape = RoundedCornerShape(20.dp),
                color = LinkTubeAppTheme.surfaceElevated
            ) {
                Column(
                    Modifier.padding(16.dp).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Choose Banner", color = UniverseInk, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.weight(1f))
                        IconButton(onClick = { showBannerPicker = false }) {
                            Icon(Icons.Filled.Close, "Close", tint = UniverseMuted)
                        }
                    }
                    Text("5 free static banners · 45 animated Pro banners", color = UniverseMuted, fontSize = 11.sp)
                    OutlinedButton(
                        onClick = {
                            bannerPackPicker.launch(arrayOf("application/zip", "application/x-zip-compressed"))
                        },
                        enabled = bannerAssetsReady && !bannerImportInProgress,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            if (bannerImportInProgress) "IMPORTING BANNER PACK…" else "IMPORT 50-BANNER ZIP",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    bannerImportMessage?.let { message ->
                        Text(message, color = UniverseMuted, fontSize = 10.sp, lineHeight = 14.sp)
                    }
                    (0 until 50).toList().chunked(5).forEach { bannerRow ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                            bannerRow.forEach { bannerIndex ->
                                val locked = bannerIndex >= 5
                                Surface(
                                    modifier = Modifier.weight(1f).height(52.dp).clickable {
                                        if (locked) {
                                            showProBannerMessage = true
                                        } else {
                                            selectedBanner = bannerIndex
                                            bannerPreferences.edit().putInt(profile.id, bannerIndex).apply()
                                            showBannerPicker = false
                                        }
                                    },
                                    shape = RoundedCornerShape(9.dp),
                                    color = LinkTubeAppTheme.surfaceMuted,
                                    border = BorderStroke(
                                        if (selectedBanner == bannerIndex) 2.dp else 1.dp,
                                        if (selectedBanner == bannerIndex) UniverseBlue else LinkTubeAppTheme.outline
                                    )
                                ) {
                                    ProfileBannerSwatch(bannerIndex, premiumBannerPhase, premiumBannerAtmosphere, bannerAssetsReady)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showProBannerMessage) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showProBannerMessage = false },
            title = { Text("LinkTube Pro") },
            text = { Text("These 45 animated banners are reserved for the Pro plan.") },
            confirmButton = {
                TextButton(onClick = { showProBannerMessage = false }) { Text("OK") }
            }
        )
    }

    Column(
        Modifier.fillMaxSize().background(
            Brush.verticalGradient(
                listOf(
                    UniverseCanvas,
                    LinkTubeAppTheme.selectedSurface.copy(
                        alpha = if (LinkTubeAppTheme.isDark) 0.12f else 0.38f
                    ),
                    UniverseCanvas
                )
            )
        )
    ) {
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 15.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(13.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Filled.ArrowBack, "Back", tint = UniverseInk)
                }
                LinkTubeOfficialLogo(modifier = Modifier.width(132.dp).height(46.dp))
                Spacer(Modifier.weight(1f))
            }

            // Layered cover + avatar: the 100dp player avatar overlaps the 136dp banner by exactly 50dp.
            Box(Modifier.fillMaxWidth().height(186.dp)) {
                Box(
                    Modifier.fillMaxWidth().height(136.dp).align(Alignment.TopCenter)
                        .clip(RoundedCornerShape(18.dp))
                ) {
                    ProfileBannerArtwork(
                        index = selectedBanner,
                        phase = if (selectedBanner >= 5) premiumBannerPhase else 0f,
                        effectPhase = if (selectedBanner >= 5) premiumBannerAtmosphere else 0f,
                        ready = bannerAssetsReady,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        Modifier.fillMaxSize()
                            .background(Color(0x5506122B))
                    )
                    Column(
                        Modifier.align(Alignment.CenterEnd).fillMaxWidth(0.73f).padding(end = 17.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            "CREATOR SPACE",
                            color = Color.White,
                            fontSize = 21.sp,
                            fontWeight = FontWeight.Black,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            "Create · Share · Grow",
                            color = Color.White.copy(alpha = 0.94f),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                            Box(Modifier.width(48.dp).height(4.dp).clip(RoundedCornerShape(10.dp)).background(UniverseRed))
                            Box(Modifier.width(76.dp).height(4.dp).clip(RoundedCornerShape(10.dp)).background(UniverseBlue))
                        }
                    }
                    if (isOwnProfile) {
                        Surface(
                            Modifier.align(Alignment.TopEnd).padding(8.dp).size(36.dp)
                                .clickable { showBannerPicker = true },
                            shape = CircleShape,
                            color = LinkTubeAppTheme.surfaceElevated
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Filled.Edit, "Edit banner", tint = UniverseBlue, modifier = Modifier.size(17.dp))
                            }
                        }
                    }
                }

                Box(
                    Modifier.align(Alignment.TopStart).padding(start = 12.dp).offset(y = 86.dp)
                        .size(100.dp).clip(CircleShape)
                        .background(LinkTubeAppTheme.surfaceElevated)
                        .padding(4.dp).clip(CircleShape)
                        .background(LinkTubeAppTheme.surfaceMuted),
                    contentAlignment = Alignment.Center
                ) {
                    if (!profile.avatarUrl.isNullOrBlank()) {
                        AsyncImage(
                            profile.avatarUrl,
                            "Profile photo",
                            Modifier.fillMaxSize().clip(CircleShape),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Icon(Icons.Filled.Person, null, tint = Color(0xFF55729D), modifier = Modifier.size(44.dp))
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text(
                            profile.channelName,
                            color = UniverseInk,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Surface(shape = CircleShape, color = LinkTubeAppTheme.selectedSurface) {
                            Text("✓", color = UniverseBlue, fontWeight = FontWeight.ExtraBold, fontSize = 10.sp, modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp))
                        }
                    }
                    if (profile.profession.isNotBlank()) {
                        Text(profile.profession, color = UniverseMuted, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    } else {
                        Text("Creator", color = UniverseMuted, fontSize = 11.sp)
                    }
                }
                if (isOwnProfile) {
                    Surface(
                        modifier = Modifier.size(40.dp).profileReflectivePanel(CircleShape).clickable(onClick = onEditProfile),
                        shape = CircleShape,
                        color = LinkTubeAppTheme.surfaceElevated,
                        border = BorderStroke(1.dp, LinkTubeAppTheme.outline)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Filled.Edit,
                                "Edit profile",
                                tint = UniverseBlue,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
                if (!isOwnProfile) {
                    LinkTubeSubscribePill(
                        isSubscribed = isSubscribed,
                        busy = subscriptionBusy,
                        onClick = onToggleSubscription
                    )
                }
                Surface(
                    modifier = Modifier.size(44.dp).profileReflectivePanel(CircleShape).clickable(onClick = onShareProfile),
                    shape = CircleShape,
                    color = LinkTubeAppTheme.surfaceElevated,
                    border = BorderStroke(1.dp, LinkTubeAppTheme.outline)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Filled.Share, "Share profile", tint = UniverseInk, modifier = Modifier.size(19.dp))
                    }
                }
            }

            Row(
                Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                tabs.forEach { tab ->
                    val selected = selectedSection == tab
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (selected) UniverseBlue else LinkTubeAppTheme.surfaceElevated,
                        border = BorderStroke(1.dp, if (selected) UniverseBlue else LinkTubeAppTheme.outline),
                        modifier = Modifier.profileReflectivePanel(RoundedCornerShape(10.dp)).clickable { selectedSection = tab }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 13.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                tab,
                                color = if (selected) Color.White else UniverseInk,
                                fontSize = 11.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            )
                            val categoryCount = when (tab) {
                                "Videos" -> profileVideos.size
                                "Shorts" -> profileShorts.size
                                "Memes" -> publishedMemes.size
                                else -> null
                            }
                            if (categoryCount != null) {
                                Surface(
                                    shape = CircleShape,
                                    color = if (selected) Color.White.copy(alpha = 0.16f) else LinkTubeAppTheme.surfaceMuted
                                ) {
                                    Text(
                                        categoryCount.toString(),
                                        color = if (selected) Color.White else UniverseMuted,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            when (selectedSection) {
                "Shop" -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text("CREATOR STOREFRONT", color = UniverseBlue, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp)
                            Text("Shop recommendations", color = UniverseInk, fontSize = 19.sp, fontWeight = FontWeight.ExtraBold)
                        }
                        Surface(color = LinkTubeAppTheme.surfaceMuted, shape = CircleShape) {
                            Text(
                                "${visibleProducts.size}/10",
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                                color = UniverseMuted,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Text(
                        "Products selected by ${profile.channelName}",
                        color = UniverseMuted,
                        fontSize = 11.sp
                    )
                    if (shopPreviewLoading) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CircularProgressIndicator(Modifier.size(18.dp), color = UniverseBlue, strokeWidth = 2.dp)
                            Spacer(Modifier.width(9.dp))
                            Text("Loading marketplace products…", color = UniverseMuted, fontSize = 11.sp)
                        }
                    }
                    if (!shopPreviewError.isNullOrBlank()) {
                        Surface(
                            color = LinkTubeAppTheme.surfaceMuted,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, LinkTubeAppTheme.outline)
                        ) {
                            Text(
                                shopPreviewError.orEmpty(),
                                modifier = Modifier.padding(11.dp),
                                color = UniverseMuted,
                                fontSize = 10.sp
                            )
                        }
                    }
                    if (visibleProducts.isEmpty()) {
                        ProfileLightEmptyCard("This creator has not added any shop products yet.")
                        if (isOwnProfile) {
                            Button(
                                onClick = onAddProduct,
                                modifier = Modifier.fillMaxWidth().height(48.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = UniverseBlue)
                            ) {
                                Icon(Icons.Filled.AddShoppingCart, null, modifier = Modifier.size(17.dp))
                                Spacer(Modifier.width(7.dp))
                                Text("Add first product", fontWeight = FontWeight.Bold)
                            }
                        }
                    } else {
                        visibleProducts.chunked(2).forEach { productRow ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                productRow.forEach { product ->
                                    ProfileShopProductCard(
                                        product = product,
                                        preview = shopProductPreviews[product.affiliateUrl],
                                        modifier = Modifier.weight(1f)
                                    ) { onOpenProduct(product.affiliateUrl) }
                                }
                                if (productRow.size == 1) Spacer(Modifier.weight(1f))
                            }
                        }
                        if (isOwnProfile && visibleProducts.size < 10) {
                            OutlinedButton(
                                onClick = onAddProduct,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Filled.AddShoppingCart, null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(7.dp))
                                Text("Add product (${10 - visibleProducts.size} left)")
                            }
                        }
                    }
                }
                "Videos" -> {
                    ProfileLightSectionHeading("Videos")
                    if (profileVideos.isEmpty()) {
                        ProfileLightEmptyCard("Your YouTube videos will appear here.")
                    } else {
                        profileVideos.forEach { video ->
                            if (isOwnProfile) {
                                LinkTubeVideoCard(
                                    video = video,
                                    availablePlatforms = availablePlatforms,
                                    onPlatformClick = onPlatformClick,
                                    onVideoClick = onOpenVideo
                                )
                            } else {
                                LinkTubeHomeVideoCard(
                                    video = video,
                                    onCreatorClick = onCreatorClick,
                                    onSelectClick = onOpenVideo,
                                    onShareClick = onShareVideo,
                                    onSaveClick = onToggleWatchLater,
                                    savedInWatchLater = video.contentCode in savedWatchLaterContentCodes
                                )
                            }
                        }
                    }
                }
                "Shorts" -> {
                    ProfileLightSectionHeading("Shorts")
                    if (profileShorts.isEmpty()) {
                        ProfileLightEmptyCard("Your YouTube Shorts will appear here.")
                    } else {
                        profileShorts.chunked(3).forEach { shortRow ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                shortRow.forEach { video ->
                                    if (isOwnProfile) {
                                        ProfileShortGridCard(
                                            video = video,
                                            modifier = Modifier.weight(1f),
                                            onClick = onOpenVideo
                                        )
                                    } else {
                                        ShortsCard(
                                            short = video.toDemoShort(),
                                            modifier = Modifier.weight(1f).clickable { onOpenVideo(video) }
                                        )
                                    }
                                }
                                repeat(3 - shortRow.size) {
                                    Spacer(Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
                "Memes" -> {
                    ProfileLightSectionHeading("Memes")
                    if (publishedMemes.isEmpty()) {
                        ProfileLightEmptyCard("This creator has not uploaded any memes yet.")
                    } else {
                        publishedMemes.chunked(2).forEach { memeRow ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                memeRow.forEach { meme ->
                                    ProfileMemeCard(meme, Modifier.weight(1f))
                                }
                                if (memeRow.size == 1) Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }
                "About" -> {
                    ProfileLightSectionHeading("About")
                    Surface(
                        modifier = Modifier.fillMaxWidth().profileReflectivePanel(RoundedCornerShape(13.dp)),
                        color = LinkTubeAppTheme.surfaceElevated,
                        shape = RoundedCornerShape(13.dp),
                        border = BorderStroke(1.dp, LinkTubeAppTheme.outline)
                    ) {
                        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("TOTAL VIEWS", color = UniverseBlue, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold)
                            Text(
                                totalViews?.takeIf { it >= 0 }?.let { String.format("%,d", it) } ?: "—",
                                color = UniverseInk,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text("All-time creator views", color = UniverseMuted, fontSize = 10.sp)
                        }
                    }
                    Surface(
                        modifier = Modifier.fillMaxWidth().profileReflectivePanel(RoundedCornerShape(13.dp)),
                        color = LinkTubeAppTheme.surfaceElevated,
                        shape = RoundedCornerShape(13.dp),
                        border = BorderStroke(1.dp, LinkTubeAppTheme.outline)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text("CONTENT TOTALS", color = UniverseBlue, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Text("Videos", color = UniverseMuted, fontSize = 10.sp)
                                    Text(profileVideos.size.toString(), color = UniverseInk, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                                }
                                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Text("Shorts", color = UniverseMuted, fontSize = 10.sp)
                                    Text(profileShorts.size.toString(), color = UniverseInk, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                                }
                                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Text("Memes", color = UniverseMuted, fontSize = 10.sp)
                                    Text(publishedMemes.size.toString(), color = UniverseInk, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                    if (profile.bio.isNotBlank()) ProfileLightInfoCard("BIO", profile.bio)
                    if (profile.country.isNotBlank()) ProfileLightInfoCard("LOCATION", profile.country)
                    if (profile.websiteUrl?.isNotBlank() == true) {
                        ProfileLightInfoCard("WEBSITE", profile.websiteUrl)
                        OutlinedButton(
                            onClick = { onOpenProduct(profile.websiteUrl) },
                            modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(11.dp)
                        ) {
                            Icon(Icons.Filled.Language, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Open Website")
                        }
                    }
                    if (profile.profession.isNotBlank()) ProfileLightInfoCard("PROFESSION", profile.profession)
                    if (visibleLinks.isNotEmpty()) {
                        ProfileLightSectionHeading("Links")
                        visibleLinks.forEach { link ->
                            Surface(
                                modifier = Modifier.fillMaxWidth().profileReflectivePanel(RoundedCornerShape(12.dp)).clickable { onOpenProduct(link.url) },
                                color = LinkTubeAppTheme.surfaceElevated, shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, LinkTubeAppTheme.outline)
                            ) {
                                Row(Modifier.padding(13.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Text(link.platform, color = UniverseInk, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                                    Spacer(Modifier.weight(1f))
                                    Icon(Icons.Filled.OpenInNew, null, tint = UniverseBlue, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
                else -> {
                    if (profile.bio.isNotBlank()) {
                        Surface(
                            modifier = Modifier.fillMaxWidth().profileReflectivePanel(RoundedCornerShape(16.dp)),
                            color = LinkTubeAppTheme.surfaceElevated,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, LinkTubeAppTheme.outline)
                        ) {
                            Column(
                                Modifier.fillMaxWidth().padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(7.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("ABOUT ME", color = UniverseBlue, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
                                    Spacer(Modifier.weight(1f))
                                    TextButton(onClick = { selectedSection = "About" }) {
                                        Text("More", color = UniverseBlue, fontSize = 11.sp)
                                    }
                                }
                                Text(profile.bio, color = UniverseInk, fontSize = 12.sp, lineHeight = 18.sp)
                            }
                        }
                    }

                    if (enabledModules.isNotEmpty()) {
                        ProfileLightSectionHeading("Sections")
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            enabledModules.forEach { module ->
                                val title = when (module.moduleKey) {
                                    "videos" -> "Videos"
                                    "shots" -> "Shorts"
                                    "shop" -> "Shop"
                                    else -> module.moduleKey.replaceFirstChar { it.uppercase() }
                                }
                                Surface(
                                    modifier = Modifier.weight(1f).profileReflectivePanel(RoundedCornerShape(12.dp)).clickable {
                                        selectedSection = when (module.moduleKey) {
                                            "videos" -> "Videos"
                                            "shots" -> "Shorts"
                                            "shop" -> "Shop"
                                            else -> "About"
                                        }
                                    },
                                    color = LinkTubeAppTheme.surfaceElevated, shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, LinkTubeAppTheme.outline)
                                ) {
                                    Column(Modifier.padding(vertical = 14.dp, horizontal = 7.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Icon(
                                            when (module.moduleKey) {
                                                "videos" -> Icons.Filled.VideoLibrary
                                                "shots" -> Icons.Filled.Collections
                                                "shop" -> Icons.Filled.ShoppingBag
                                                else -> Icons.Filled.Person
                                            },
                                            null, tint = UniverseBlue, modifier = Modifier.size(20.dp)
                                        )
                                        Text(title, color = UniverseInk, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                                    }
                                }
                            }
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        ProfileLightSectionHeading("My Videos")
                        Spacer(Modifier.weight(1f))
                        TextButton(onClick = { selectedSection = "Videos" }) {
                            Text("View all", color = UniverseBlue, fontSize = 11.sp)
                        }
                    }
                    if (profileVideos.isEmpty()) {
                        ProfileLightEmptyCard("Your published videos will appear here.")
                    } else {
                        profileVideos.take(2).forEach { video ->
                            if (isOwnProfile) {
                                LinkTubeVideoCard(
                                    video = video,
                                    availablePlatforms = availablePlatforms,
                                    onPlatformClick = onPlatformClick,
                                    onVideoClick = onOpenVideo
                                )
                            } else {
                                LinkTubeHomeVideoCard(
                                    video = video,
                                    onCreatorClick = onCreatorClick,
                                    onSelectClick = onOpenVideo,
                                    onShareClick = onShareVideo,
                                    onSaveClick = onToggleWatchLater,
                                    savedInWatchLater = video.contentCode in savedWatchLaterContentCodes
                                )
                            }
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        ProfileLightSectionHeading("My Memes")
                        Spacer(Modifier.weight(1f))
                        TextButton(onClick = { selectedSection = "Memes" }) {
                            Text("View all", color = UniverseBlue, fontSize = 11.sp)
                        }
                    }
                    if (publishedMemes.isEmpty()) {
                        ProfileLightEmptyCard("Your published memes will appear here.")
                    } else {
                        publishedMemes.take(2).chunked(2).forEach { memeRow ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                memeRow.forEach { meme ->
                                    ProfileMemeCard(meme, Modifier.weight(1f))
                                }
                                if (memeRow.size == 1) Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        ProfileLightSectionHeading("My Shop")
                        Spacer(Modifier.weight(1f))
                        TextButton(onClick = { selectedSection = "Shop" }) { Text("View all", color = UniverseBlue, fontSize = 11.sp) }
                    }
                    if (visibleProducts.isEmpty()) {
                        ProfileLightEmptyCard("No products yet")
                        if (isOwnProfile) {
                            OutlinedButton(onClick = onAddProduct, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(11.dp)) {
                                Icon(Icons.Filled.AddShoppingCart, null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Add Product")
                            }
                        }
                    } else {
                        visibleProducts.take(2).chunked(2).forEach { productRow ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                productRow.forEach { product ->
                                    ProfileShopProductCard(
                                        product = product,
                                        preview = shopProductPreviews[product.affiliateUrl],
                                        modifier = Modifier.weight(1f)
                                    ) { onOpenProduct(product.affiliateUrl) }
                                }
                                if (productRow.size == 1) Spacer(Modifier.weight(1f))
                            }
                        }
                    }

                }
            }
            Spacer(Modifier.height(10.dp))
        }
    }
}

@Composable
private fun ProfileShortGridCard(
    video: DemoVideo,
    modifier: Modifier = Modifier,
    onClick: (DemoVideo) -> Unit
) {
    Column(
        modifier = modifier.fillMaxWidth().clickable { onClick(video) },
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier.fillMaxWidth()
                .aspectRatio(9f / 16f)
                .clip(RoundedCornerShape(10.dp))
                .background(Color.Black)
        ) {
            LinkTubeVideoThumbnail(
                rawUrl = video.contentUrl,
                platformName = "YouTube",
                contentDescription = video.title,
                modifier = Modifier.fillMaxSize()
            )
            Row(
                modifier = Modifier.align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.Transparent, Color.Black.copy(alpha = 0.78f))
                        )
                    )
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    Icons.Filled.PlayCircle,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(13.dp)
                )
                Text(
                    video.views.takeIf { it.isNotBlank() } ?: "Short",
                    color = Color.White,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Text(
            video.title,
            color = UniverseInk,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun ProfileMemeCard(meme: LinkTubeMeme, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth().profileReflectivePanel(RoundedCornerShape(13.dp)),
        shape = RoundedCornerShape(13.dp),
        colors = CardDefaults.cardColors(containerColor = LinkTubeAppTheme.surfaceElevated),
        border = BorderStroke(1.dp, LinkTubeAppTheme.outline)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            AsyncImage(
                model = meme.imageUrl,
                contentDescription = meme.title,
                modifier = Modifier.fillMaxWidth().height(142.dp),
                contentScale = ContentScale.Crop
            )
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 9.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    meme.title,
                    color = UniverseInk,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (meme.tags.isNotEmpty()) {
                    Text(
                        meme.tags.joinToString(" · "),
                        color = UniverseMuted,
                        fontSize = 9.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 9.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "◉ " + formatLinkTubeMemeCount(meme.viewCount) + " views",
                    color = UniverseMuted,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    "♥ " + formatLinkTubeMemeCount(meme.likeCount) + " likes",
                    color = UniverseMuted,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
            LinkTubeMemeDownloadPngButton(meme)
        }
    }
}

@Composable
private fun ProfileBannerArtwork(
    index: Int,
    phase: Float,
    effectPhase: Float = phase,
    ready: Boolean,
    modifier: Modifier = Modifier.fillMaxSize()
) {
    val context = LocalContext.current
    val bannerFile = remember(context, index) {
        LinkTubeProfileBannerAssetStore.bannerFile(context, index)
    }
    val modifiedAt = bannerFile.lastModified()
    val imageRequest = remember(context, index, modifiedAt) {
        ImageRequest.Builder(context)
            .data(bannerFile)
            .memoryCacheKey("linktube-profile-banner-$index-$modifiedAt")
            .diskCacheKey("linktube-profile-banner-$index-$modifiedAt")
            .crossfade(true)
            .build()
    }

    Box(modifier) {
        if (ready && bannerFile.isFile) {
            AsyncImage(
                model = imageRequest,
                contentDescription = "Profile banner ${index + 1}",
                modifier = Modifier.fillMaxSize().graphicsLayer {
                    if (index >= 5) {
                        val zoom = 1.018f + phase * 0.014f
                        scaleX = zoom
                        scaleY = zoom
                        translationX = (phase - 0.5f) * 5.dp.toPx()
                    }
                },
                contentScale = ContentScale.Crop
            )
        } else {
            ProfileBannerFallbackArtwork(index, phase, Modifier.fillMaxSize())
        }

        if (index >= 5) {
            Canvas(Modifier.fillMaxSize()) {
                val bandWidth = size.width * 0.23f
                val centerX = -bandWidth + (size.width + bandWidth * 2f) * phase
                val sheen = Path().apply {
                    moveTo(centerX - bandWidth, 0f)
                    lineTo(centerX - bandWidth * 0.22f, 0f)
                    lineTo(centerX + bandWidth, size.height)
                    lineTo(centerX + bandWidth * 0.12f, size.height)
                    close()
                }
                drawPath(
                    path = sheen,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.White.copy(alpha = 0.24f),
                            Color(0xFFC9DFFF).copy(alpha = 0.18f),
                            Color.White.copy(alpha = 0.08f),
                            Color.Transparent
                        ),
                        start = Offset(centerX - bandWidth, 0f),
                        end = Offset(centerX + bandWidth, size.height)
                    )
                )
                drawLine(
                    color = Color.White.copy(alpha = 0.10f),
                    start = Offset(0f, 1.dp.toPx()),
                    end = Offset(size.width, 1.dp.toPx()),
                    strokeWidth = 1.dp.toPx()
                )
            }
            ProfileBannerAtmosphere(
                index = index,
                phase = effectPhase,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@Composable
private fun ProfileBannerSwatch(
    index: Int,
    phase: Float,
    effectPhase: Float,
    ready: Boolean
) {
    ProfileBannerArtwork(
        index = index,
        phase = if (index >= 5) phase else 0f,
        effectPhase = if (index >= 5) effectPhase else 0f,
        ready = ready,
        modifier = Modifier.fillMaxSize()
    )
}

@Composable
private fun ProfileBannerAtmosphere(index: Int, phase: Float, modifier: Modifier = Modifier) {
    val effect = (index - 5).mod(5)
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val cycle = phase.coerceIn(0f, 1f)

        when (effect) {
            0 -> {
                // Snowfall: soft flakes drift downward with a small sideways breeze.
                for (i in 0 until 30) {
                    val seed = i * 0.173f
                    val y = ((seed + cycle * (0.72f + (i % 4) * 0.07f)) % 1f) * h
                    val sway = kotlin.math.sin((cycle * 6.28318f + i * 1.71f).toDouble()).toFloat()
                    val x = (((i * 0.137f) + sway * 0.035f + 1f) % 1f) * w
                    val radius = w * (0.0024f + (i % 4) * 0.00065f)
                    val alpha = 0.30f + (i % 5) * 0.085f
                    drawCircle(Color.White.copy(alpha = alpha), radius, Offset(x, y))
                    if (i % 3 == 0) {
                        drawLine(
                            Color(0xFFE7F5FF).copy(alpha = alpha * 0.65f),
                            Offset(x - radius * 2.2f, y),
                            Offset(x + radius * 2.2f, y),
                            strokeWidth = radius * 0.55f
                        )
                    }
                }
            }
            1 -> {
                // Wind: long, delicate air currents travel diagonally across the cover.
                for (i in 0 until 7) {
                    val travel = (cycle * 1.25f + i * 0.16f) % 1.35f
                    val y = h * (0.12f + i * 0.13f)
                    val startX = -w * 0.55f + travel * w * 1.75f
                    val path = Path().apply {
                        moveTo(startX, y)
                        cubicTo(
                            startX + w * 0.22f, y - h * 0.20f,
                            startX + w * 0.40f, y + h * 0.22f,
                            startX + w * 0.78f, y - h * 0.025f
                        )
                    }
                    drawPath(
                        path,
                        color = Color(0xFFDDF4FF).copy(alpha = 0.16f + (i % 3) * 0.035f),
                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = h * (0.006f + (i % 2) * 0.002f))
                    )
                }
            }
            2 -> {
                // Air and mist: translucent flowing currents, like moving silk in the wind.
                for (i in 0 until 6) {
                    val drift = cycle * w * 0.48f
                    val baseY = h * (0.20f + i * 0.13f)
                    val path = Path().apply {
                        moveTo(-w * 0.12f + drift, baseY)
                        cubicTo(
                            w * 0.18f + drift, baseY - h * 0.28f,
                            w * 0.38f + drift, baseY + h * 0.26f,
                            w * 0.68f + drift, baseY - h * 0.08f
                        )
                        cubicTo(
                            w * 0.84f + drift, baseY - h * 0.22f,
                            w * 0.95f + drift, baseY + h * 0.10f,
                            w * 1.18f + drift, baseY - h * 0.02f
                        )
                    }
                    drawPath(
                        path,
                        color = Color.White.copy(alpha = 0.075f + (i % 3) * 0.025f),
                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = h * (0.012f + (i % 2) * 0.006f))
                    )
                }
            }
            3 -> {
                // Leaves and petals float across the banner with a gentle rotating drift.
                for (i in 0 until 14) {
                    val travel = (cycle * 0.80f + i * 0.113f) % 1.25f
                    val sway = kotlin.math.sin((cycle * 6.28318f + i * 2.03f).toDouble()).toFloat()
                    val x = (-w * 0.08f + travel * w * 1.16f)
                    val y = (h * (0.16f + (i % 5) * 0.16f) + sway * h * 0.10f)
                    val pivot = Offset(x, y)
                    val leafColor = if (i % 2 == 0) Color(0xFFC7F2A5) else Color(0xFFFFD4E5)
                    rotate(degrees = sway * 42f + i * 19f, pivot = pivot) {
                        drawOval(
                            color = leafColor.copy(alpha = 0.48f),
                            topLeft = Offset(x - h * 0.018f, y - h * 0.007f),
                            size = Size(h * 0.036f, h * 0.014f)
                        )
                        drawLine(
                            color = Color.White.copy(alpha = 0.35f),
                            start = Offset(x - h * 0.014f, y),
                            end = Offset(x + h * 0.014f, y),
                            strokeWidth = h * 0.0018f
                        )
                    }
                }
            }
            else -> {
                // Ember and stardust particles rise and twinkle through the premium artwork.
                for (i in 0 until 32) {
                    val travel = (cycle * (0.82f + (i % 4) * 0.06f) + i * 0.137f) % 1f
                    val x = (((i * 0.193f) + kotlin.math.sin((cycle * 6.28318f + i).toDouble()).toFloat() * 0.035f) % 1f) * w
                    val y = h * (1f - travel)
                    val pulse = 0.35f + 0.45f * kotlin.math.abs(
                        kotlin.math.sin((cycle * 12.566f + i * 0.8f).toDouble()).toFloat()
                    )
                    val color = if (i % 3 == 0) Color(0xFFFFC66D) else Color(0xFFD7D8FF)
                    drawCircle(color.copy(alpha = pulse), w * (0.0018f + (i % 3) * 0.0008f), Offset(x, y))
                    if (i % 4 == 0) {
                        drawLine(
                            color.copy(alpha = pulse * 0.55f),
                            Offset(x, y + h * 0.018f),
                            Offset(x - w * 0.006f, y - h * 0.018f),
                            strokeWidth = h * 0.003f
                        )
                    }
                }
            }
        }
    }
}

/**
 * Artwork-only profile covers. Five scene families × ten restrained colour treatments
 * provide fifty distinct choices without adding a logo, text, badge, or centre icon.
 */
@Composable
private fun ProfileBannerFallbackArtwork(
    index: Int,
    phase: Float,
    modifier: Modifier = Modifier.fillMaxSize()
) {
    val palettes = listOf(
        listOf(Color(0xFF081727), Color(0xFF173D57), Color(0xFFE5B47B), Color(0xFF07111C)),
        listOf(Color(0xFF101B2C), Color(0xFF344B63), Color(0xFFC5D1D8), Color(0xFF09121D)),
        listOf(Color(0xFF092A3B), Color(0xFF14758A), Color(0xFF8ED1D0), Color(0xFF061923)),
        listOf(Color(0xFF211A30), Color(0xFF60465C), Color(0xFFE0A875), Color(0xFF130F1D)),
        listOf(Color(0xFF24201B), Color(0xFF65523D), Color(0xFFD8B88A), Color(0xFF17130F)),
        listOf(Color(0xFF09252B), Color(0xFF236C65), Color(0xFFB5D1B5), Color(0xFF06191C)),
        listOf(Color(0xFF191D36), Color(0xFF424B80), Color(0xFFA9B5E0), Color(0xFF101324)),
        listOf(Color(0xFF2B1724), Color(0xFF783C4B), Color(0xFFF0B58C), Color(0xFF1D1018)),
        listOf(Color(0xFF18272A), Color(0xFF506B64), Color(0xFFC5C2A1), Color(0xFF10191A)),
        listOf(Color(0xFF1C2330), Color(0xFF536174), Color(0xFFD2D8DE), Color(0xFF10161F))
    )
    val colors = palettes[(index / 5).coerceIn(0, palettes.lastIndex)]
    val scene = index.mod(5)

    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val drift = (phase - 0.5f) * w * 0.022f
        val light = 0.12f + (phase * 0.08f)

        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(colors[0], colors[1], colors[3]),
                startY = 0f,
                endY = h
            )
        )

        when (scene) {
            0 -> {
                // Layered glass-city skyline and a calm reflective foreground.
                drawRect(
                    color = Color(0xFF06111B).copy(alpha = 0.34f),
                    topLeft = Offset(0f, h * 0.58f),
                    size = Size(w, h * 0.42f)
                )
                for (i in 0 until 19) {
                    val x = w * i / 19f + drift * (0.25f + (i % 4) * 0.06f)
                    val bw = w * (0.022f + (i % 4) * 0.005f)
                    val bh = h * (0.16f + ((i * 11) % 9) * 0.035f)
                    val top = h * 0.72f - bh
                    drawRect(
                        color = colors[3].copy(alpha = 0.58f),
                        topLeft = Offset(x, top),
                        size = Size(bw, bh)
                    )
                    for (row in 0..3) {
                        for (col in 0..2) {
                            val wx = x + bw * (0.18f + col * 0.27f)
                            val wy = top + h * (0.025f + row * 0.038f)
                            drawRect(
                                color = colors[2].copy(alpha = 0.18f + light * 0.38f),
                                topLeft = Offset(wx, wy),
                                size = Size(bw * 0.09f, h * 0.012f)
                            )
                        }
                    }
                }
                drawRect(
                    brush = Brush.verticalGradient(
                        listOf(Color.Transparent, colors[3].copy(alpha = 0.64f))
                    ),
                    topLeft = Offset(0f, h * 0.72f),
                    size = Size(w, h * 0.28f)
                )
                for (line in 0..7) {
                    val y = h * (0.79f + line * 0.026f)
                    drawLine(
                        color = colors[2].copy(alpha = 0.10f + light * 0.12f),
                        start = Offset(w * 0.05f + drift, y),
                        end = Offset(w * 0.95f + drift, y),
                        strokeWidth = h * 0.003f
                    )
                }
            }

            1 -> {
                // Mountain ridges with a quiet lake reflection.
                val distant = Path().apply {
                    moveTo(0f, h * 0.70f)
                    lineTo(w * 0.14f, h * 0.40f)
                    lineTo(w * 0.27f, h * 0.60f)
                    lineTo(w * 0.43f, h * 0.29f)
                    lineTo(w * 0.58f, h * 0.61f)
                    lineTo(w * 0.76f, h * 0.36f)
                    lineTo(w, h * 0.66f)
                    lineTo(w, h)
                    lineTo(0f, h)
                    close()
                }
                drawPath(distant, colors[3].copy(alpha = 0.76f))
                val near = Path().apply {
                    moveTo(0f, h * 0.73f)
                    lineTo(w * 0.18f, h * 0.56f)
                    lineTo(w * 0.34f, h * 0.73f)
                    lineTo(w * 0.53f, h * 0.50f)
                    lineTo(w * 0.70f, h * 0.72f)
                    lineTo(w * 0.88f, h * 0.54f)
                    lineTo(w, h * 0.68f)
                    lineTo(w, h)
                    lineTo(0f, h)
                    close()
                }
                drawPath(near, colors[1].copy(alpha = 0.88f))
                drawRect(
                    brush = Brush.verticalGradient(
                        listOf(colors[1].copy(alpha = 0.72f), colors[3].copy(alpha = 0.94f))
                    ),
                    topLeft = Offset(0f, h * 0.73f),
                    size = Size(w, h * 0.27f)
                )
                for (line in 0..8) {
                    val y = h * (0.77f + line * 0.026f)
                    drawLine(
                        color = colors[2].copy(alpha = 0.12f),
                        start = Offset(w * 0.12f + drift * 0.3f, y),
                        end = Offset(w * 0.90f + drift * 0.3f, y + h * 0.003f),
                        strokeWidth = h * 0.0035f
                    )
                }
            }

            2 -> {
                // Open coast, distant horizon and layered water.
                drawCircle(
                    color = colors[2].copy(alpha = 0.22f + light * 0.18f),
                    radius = h * 0.12f,
                    center = Offset(w * 0.78f - drift * 0.15f, h * 0.30f)
                )
                drawCircle(
                    color = colors[2].copy(alpha = 0.82f),
                    radius = h * 0.052f,
                    center = Offset(w * 0.78f - drift * 0.15f, h * 0.30f)
                )
                drawRect(
                    color = colors[3].copy(alpha = 0.68f),
                    topLeft = Offset(0f, h * 0.56f),
                    size = Size(w, h * 0.44f)
                )
                for (line in 0..11) {
                    val y = h * (0.60f + line * 0.032f)
                    val inset = (line % 3) * w * 0.025f
                    drawLine(
                        color = colors[2].copy(alpha = 0.11f + (line % 4) * 0.025f),
                        start = Offset(inset + drift * (line % 2), y),
                        end = Offset(w - inset + drift * (line % 2), y),
                        strokeWidth = h * (0.0025f + (line % 2) * 0.001f)
                    )
                }
                val shoreline = Path().apply {
                    moveTo(0f, h * 0.63f)
                    quadraticTo(w * 0.25f, h * 0.58f, w * 0.48f, h * 0.64f)
                    quadraticTo(w * 0.76f, h * 0.71f, w, h * 0.60f)
                    lineTo(w, h * 0.70f)
                    quadraticTo(w * 0.72f, h * 0.78f, w * 0.46f, h * 0.70f)
                    quadraticTo(w * 0.22f, h * 0.64f, 0f, h * 0.72f)
                    close()
                }
                drawPath(shoreline, colors[1].copy(alpha = 0.60f))
            }

            3 -> {
                // Refined creative-studio architecture with warm indirect lighting.
                for (i in 0..27) {
                    val x = w * i / 27f + drift * 0.18f
                    drawLine(
                        color = colors[2].copy(alpha = if (i % 4 == 0) 0.16f else 0.055f),
                        start = Offset(x, h * 0.06f),
                        end = Offset(x, h * 0.76f),
                        strokeWidth = if (i % 4 == 0) h * 0.008f else h * 0.002f
                    )
                }
                val lightBeam = Path().apply {
                    moveTo(w * 0.23f, 0f)
                    lineTo(w * 0.70f, 0f)
                    lineTo(w * 0.59f, h * 0.82f)
                    lineTo(w * 0.38f, h * 0.82f)
                    close()
                }
                drawPath(lightBeam, colors[2].copy(alpha = 0.045f + light * 0.12f))
                drawRect(
                    brush = Brush.verticalGradient(
                        listOf(Color.Transparent, colors[3].copy(alpha = 0.82f))
                    ),
                    topLeft = Offset(0f, h * 0.78f),
                    size = Size(w, h * 0.22f)
                )
                for (line in 0..5) {
                    val y = h * (0.84f + line * 0.027f)
                    drawLine(
                        color = colors[2].copy(alpha = 0.10f),
                        start = Offset(w * 0.08f, y),
                        end = Offset(w * 0.92f, y),
                        strokeWidth = h * 0.0025f
                    )
                }
            }

            else -> {
                // Architectural glass planes and fine structural detailing.
                val leftPlane = Path().apply {
                    moveTo(0f, 0f)
                    lineTo(w * 0.40f, 0f)
                    lineTo(w * 0.28f, h)
                    lineTo(0f, h)
                    close()
                }
                val rightPlane = Path().apply {
                    moveTo(w * 0.61f, 0f)
                    lineTo(w, 0f)
                    lineTo(w, h)
                    lineTo(w * 0.75f, h)
                    close()
                }
                drawPath(leftPlane, colors[2].copy(alpha = 0.07f + light * 0.15f))
                drawPath(rightPlane, colors[3].copy(alpha = 0.26f))
                for (i in 0..9) {
                    val x = w * (0.10f + i * 0.085f) + drift * 0.25f
                    drawLine(
                        color = Color.White.copy(alpha = 0.055f + (i % 3) * 0.018f),
                        start = Offset(x, 0f),
                        end = Offset(x - w * 0.09f, h),
                        strokeWidth = h * 0.002f
                    )
                }
                drawLine(
                    color = colors[2].copy(alpha = 0.30f),
                    start = Offset(0f, h * 0.76f),
                    end = Offset(w, h * 0.64f),
                    strokeWidth = h * 0.004f
                )
                drawLine(
                    color = Color.White.copy(alpha = 0.12f),
                    start = Offset(0f, h * 0.81f),
                    end = Offset(w, h * 0.69f),
                    strokeWidth = h * 0.0018f
                )
            }
        }

        // A soft edge vignette keeps the cover artwork composed without a centre overlay.
        drawRect(
            brush = Brush.horizontalGradient(
                listOf(
                    Color.Black.copy(alpha = 0.13f),
                    Color.Transparent,
                    Color.Black.copy(alpha = 0.13f)
                )
            )
        )
    }
}

@Composable
private fun ProfileLightSectionHeading(title: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            Modifier.width(3.dp).height(16.dp).clip(CircleShape)
                .background(Brush.verticalGradient(listOf(UniverseRed, UniverseBlue)))
        )
        Text(title, color = UniverseInk, fontSize = 14.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun ProfileLightEmptyCard(message: String) {
    Surface(
        modifier = Modifier.fillMaxWidth().profileReflectivePanel(RoundedCornerShape(12.dp)),
        color = LinkTubeAppTheme.surfaceElevated, shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, LinkTubeAppTheme.outline)
    ) {
        Text(message, color = UniverseMuted, fontSize = 11.sp, modifier = Modifier.padding(15.dp))
    }
}

@Composable
private fun ProfileLightInfoCard(label: String, value: String) {
    Surface(
        modifier = Modifier.fillMaxWidth().profileReflectivePanel(RoundedCornerShape(12.dp)),
        color = LinkTubeAppTheme.surfaceElevated, shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, LinkTubeAppTheme.outline)
    ) {
        Column(Modifier.padding(13.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(label, color = UniverseBlue, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold)
            Text(value, color = UniverseInk, fontSize = 12.sp)
        }
    }
}

@Composable
private fun ProfileShopProductCard(
    product: LinkTubeShopProduct,
    preview: LinkTubeShopProductPreview?,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier.clickable(onClick = onClick),
        color = LinkTubeAppTheme.surfaceElevated,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, LinkTubeAppTheme.outline),
        shadowElevation = if (LinkTubeAppTheme.isDark) 0.dp else 2.dp
    ) {
        Column {
            Box(
                modifier = Modifier.fillMaxWidth().height(148.dp)
                    .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                    .background(LinkTubeAppTheme.surfaceMuted),
                contentAlignment = Alignment.Center
            ) {
                if (!preview?.imageUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = preview?.imageUrl,
                        contentDescription = preview?.title ?: "Shop product",
                        modifier = Modifier.fillMaxSize().padding(8.dp),
                        contentScale = ContentScale.Fit
                    )
                } else {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(Icons.Filled.ShoppingBag, null, tint = UniverseBlue, modifier = Modifier.size(34.dp))
                        Text("PRODUCT", color = UniverseMuted, fontSize = 8.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp)
                    }
                }
                if (!preview?.provider.isNullOrBlank()) {
                    Surface(
                        modifier = Modifier.align(Alignment.TopStart).padding(8.dp),
                        color = Color.Black.copy(alpha = 0.72f),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            preview?.provider.orEmpty(),
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
                            color = Color.White,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                }
            }
            Column(
                modifier = Modifier.fillMaxWidth().padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(
                    preview?.title ?: "Product details unavailable",
                    color = UniverseInk,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    minLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (!preview?.brand.isNullOrBlank()) {
                    Text(preview?.brand.orEmpty(), color = UniverseMuted, fontSize = 9.sp, maxLines = 1)
                }
                if (!preview?.price.isNullOrBlank()) {
                    Text(
                        preview?.price.orEmpty(),
                        color = UniverseInk,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1
                    )
                } else if (!preview?.error.isNullOrBlank()) {
                    Text("Live details unavailable", color = UniverseMuted, fontSize = 9.sp, maxLines = 1)
                }
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = UniverseBlue,
                    shape = RoundedCornerShape(9.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 9.dp, horizontal = 8.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("BUY NOW", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 0.5.sp)
                        Spacer(Modifier.width(5.dp))
                        Icon(Icons.Filled.OpenInNew, null, tint = Color.White, modifier = Modifier.size(13.dp))
                    }
                }
            }
        }
    }
}


@Composable
private fun CreatorSocialBadge(platform: String, onClick: () -> Unit) {
    val (initial, tint) = when (platform) {
        "YouTube" -> "▶" to Color(0xFFE50920)
        "Instagram" -> "◎" to Color(0xFFD76DAD)
        "Facebook" -> "f" to Color(0xFF3478E5)
        "TikTok" -> "♪" to if (LinkTubeAppTheme.isDark) Color.White else Color(0xFF252D3D)
        "X" -> "X" to if (LinkTubeAppTheme.isDark) Color.White else Color(0xFF252D3D)
        "LinkedIn" -> "in" to Color(0xFF3E9BE8)
        "Twitch" -> "T" to Color(0xFF7952B3)
        "Discord" -> "◉" to Color(0xFF5865F2)
        else -> platform.take(1) to UniverseBlue
    }
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = LinkTubeAppTheme.surfaceElevated,
        border = BorderStroke(1.dp, LinkTubeAppTheme.outline),
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Row(Modifier.padding(horizontal = 11.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(initial, color = tint, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
            Spacer(Modifier.width(5.dp))
            Text(platform, color = UniverseInk, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun UniverseEmptyCard(icon: String, title: String, detail: String) {
    val image = when (icon) {
        "shop" -> Icons.Filled.ShoppingBag
        "video" -> Icons.Filled.VideoLibrary
        "shots" -> Icons.Filled.PlayCircle
        else -> Icons.Filled.Link
    }
    Card(colors = CardDefaults.cardColors(containerColor = LinkTubeAppTheme.surface), shape = RoundedCornerShape(21.dp), border = BorderStroke(1.dp, LinkTubeAppTheme.outline)) {
        Column(Modifier.fillMaxWidth().padding(25.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(Modifier.size(58.dp).clip(RoundedCornerShape(18.dp)).background(Brush.linearGradient(listOf(UniverseBlue.copy(alpha = 0.3f), UniversePurple.copy(alpha = 0.3f)))), contentAlignment = Alignment.Center) {
                Icon(image, null, tint = UniverseBlue, modifier = Modifier.size(28.dp))
            }
            Text(title, color = UniverseInk, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Text(detail, color = UniverseMuted, fontSize = 11.sp, lineHeight = 16.sp)
        }
    }
}

@Composable
internal fun LinkTubeShopEditorScreen(
    client: SupabaseClient,
    userId: String,
    existingProductCount: Int,
    onBack: () -> Unit,
    onSaved: () -> Unit
) {
    var affiliateUrl by remember(userId) { mutableStateOf("") }
    var preview by remember(userId) { mutableStateOf<LinkTubeShopProductPreview?>(null) }
    var previewing by remember(userId) { mutableStateOf(false) }
    var saving by remember(userId) { mutableStateOf(false) }
    var error by remember(userId) { mutableStateOf<String?>(null) }
    var showMarketplaceApiSettings by remember(userId) { mutableStateOf(false) }
    var amazonClientId by remember(userId) { mutableStateOf("") }
    var amazonClientSecret by remember(userId) { mutableStateOf("") }
    var flipkartAffiliateId by remember(userId) { mutableStateOf("") }
    var flipkartAffiliateToken by remember(userId) { mutableStateOf("") }
    var savingApiCredentials by remember(userId) { mutableStateOf(false) }
    var apiCredentialsMessage by remember(userId) { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val remaining = (10 - existingProductCount).coerceAtLeast(0)

    fun normalizedAffiliateUrl(): String {
        val raw = affiliateUrl.trim()
        return if (raw.startsWith("http://", true) || raw.startsWith("https://", true)) {
            raw
        } else {
            "https://$raw"
        }
    }

    val detectedMerchant = remember(affiliateUrl) {
        runCatching {
            val host = URI(normalizedAffiliateUrl()).host?.lowercase()?.removePrefix("www.")
            when {
                host == "amazon.in" || host == "amzn.in" || host == "amzn.to" -> "Amazon India"
                host == "flipkart.com" || host?.endsWith(".flipkart.com") == true || host == "fkrt.it" -> "Flipkart"
                else -> null
            }
        }.getOrNull()
    }

    Column(Modifier.fillMaxSize().background(UniverseNavy).verticalScroll(rememberScrollState())) {
        Box(Modifier.fillMaxWidth().background(Brush.linearGradient(listOf(UniverseRed, UniversePurple, UniverseBlue)))) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) { Icon(Icons.Filled.ArrowBack, "Back", tint = Color.White) }
                Column(Modifier.weight(1f)) {
                    Text("CREATOR SHOP", color = Color.White.copy(alpha = 0.75f), fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.3.sp)
                    Text("Add a product link", color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.ExtraBold)
                }
                Icon(Icons.Filled.Storefront, null, tint = Color.White, modifier = Modifier.size(24.dp))
            }
        }
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Surface(
                color = LinkTubeAppTheme.surfaceElevated,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, LinkTubeAppTheme.outline)
            ) {
                Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.ShoppingBag, null, tint = UniverseBlue, modifier = Modifier.size(23.dp))
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("Your storefront", color = UniverseInk, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                        Text("$existingProductCount of 10 products added · $remaining slots left", color = UniverseMuted, fontSize = 10.sp)
                    }
                }
            }

            UniverseFormSection("01", "Paste your affiliate link", "LinkTube saves your link only. Product details are fetched using your own API access, when connected.") {
                PremiumProfileField(
                    "AMAZON INDIA OR FLIPKART AFFILIATE URL",
                    affiliateUrl,
                    {
                        affiliateUrl = it
                        preview = null
                        error = null
                    },
                    "Paste the complete affiliate product link"
                )
                if (detectedMerchant != null) {
                    Surface(
                        color = Color(0xFF0D765F).copy(alpha = 0.2f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, Color(0xFF27B28A).copy(alpha = 0.35f))
                    ) {
                        Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.CheckCircle, null, tint = Color(0xFF5DE0B5), modifier = Modifier.size(17.dp))
                            Spacer(Modifier.width(7.dp))
                            Text("$detectedMerchant link detected", color = Color(0xFFB8F4DF), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            UniverseEmptyCard(
                "shop",
                "No manual product details or image uploads",
                "LinkTube stores only your affiliate URL. Product title, image and price are fetched live only when your own marketplace API access is connected."
            )

            Surface(
                color = LinkTubeAppTheme.surfaceElevated,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, LinkTubeAppTheme.outline)
            ) {
                Column(
                    Modifier.fillMaxWidth().padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    Row(
                        Modifier.fillMaxWidth().clickable { showMarketplaceApiSettings = !showMarketplaceApiSettings },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text("My marketplace API access (optional)", color = UniverseInk, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                            Text("Connect your own Amazon or Flipkart API account", color = UniverseMuted, fontSize = 10.sp)
                        }
                        Text(if (showMarketplaceApiSettings) "−" else "+", color = UniverseBlue, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    }

                    if (showMarketplaceApiSettings) {
                        Text(
                            "Use credentials from your own approved affiliate account. They are encrypted in Supabase Vault, are not visible to other creators and are never stored with your product links. You can still save affiliate URLs without connecting an API.",
                            color = UniverseMuted,
                            fontSize = 10.sp,
                            lineHeight = 15.sp
                        )
                        Text("AMAZON INDIA CREATORS API", color = UniverseBlue, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
                        OutlinedTextField(
                            value = amazonClientId,
                            onValueChange = { amazonClientId = it; apiCredentialsMessage = null },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            label = { Text("Your Amazon Client ID") }
                        )
                        OutlinedTextField(
                            value = amazonClientSecret,
                            onValueChange = { amazonClientSecret = it; apiCredentialsMessage = null },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation(),
                            label = { Text("Your Amazon Client Secret") }
                        )
                        Text("FLIPKART AFFILIATE API", color = UniverseBlue, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
                        OutlinedTextField(
                            value = flipkartAffiliateId,
                            onValueChange = { flipkartAffiliateId = it; apiCredentialsMessage = null },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            label = { Text("Your Flipkart Affiliate ID") }
                        )
                        OutlinedTextField(
                            value = flipkartAffiliateToken,
                            onValueChange = { flipkartAffiliateToken = it; apiCredentialsMessage = null },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation(),
                            label = { Text("Your Flipkart API Token") }
                        )
                        Text(
                            "Enter both fields for a provider. Leave a provider blank if you do not use it. Saving another provider does not erase credentials already connected.",
                            color = UniverseMuted,
                            fontSize = 9.sp,
                            lineHeight = 13.sp
                        )
                        Button(
                            onClick = {
                                val amazonAny = amazonClientId.isNotBlank() || amazonClientSecret.isNotBlank()
                                val flipkartAny = flipkartAffiliateId.isNotBlank() || flipkartAffiliateToken.isNotBlank()
                                when {
                                    amazonAny && (amazonClientId.isBlank() || amazonClientSecret.isBlank()) ->
                                        apiCredentialsMessage = "Enter both your Amazon Client ID and Client Secret."
                                    flipkartAny && (flipkartAffiliateId.isBlank() || flipkartAffiliateToken.isBlank()) ->
                                        apiCredentialsMessage = "Enter both your Flipkart Affiliate ID and API Token."
                                    !amazonAny && !flipkartAny ->
                                        apiCredentialsMessage = "Enter credentials for at least one marketplace."
                                    else -> {
                                        savingApiCredentials = true
                                        apiCredentialsMessage = null
                                        scope.launch {
                                            try {
                                                LinkTubeShopCatalogStore.saveApiCredentials(
                                                    client,
                                                    amazonClientId,
                                                    amazonClientSecret,
                                                    flipkartAffiliateId,
                                                    flipkartAffiliateToken
                                                )
                                                amazonClientId = ""
                                                amazonClientSecret = ""
                                                flipkartAffiliateId = ""
                                                flipkartAffiliateToken = ""
                                                apiCredentialsMessage = "Your marketplace API access is saved securely for your account."
                                            } catch (e: Exception) {
                                                apiCredentialsMessage = e.message?.take(220)
                                                    ?: "Could not save your marketplace API access."
                                            } finally {
                                                savingApiCredentials = false
                                            }
                                        }
                                    }
                                }
                            },
                            enabled = !savingApiCredentials,
                            modifier = Modifier.fillMaxWidth().height(46.dp),
                            shape = RoundedCornerShape(11.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = UniverseBlue)
                        ) {
                            if (savingApiCredentials) {
                                CircularProgressIndicator(Modifier.size(17.dp), color = Color.White, strokeWidth = 2.dp)
                                Spacer(Modifier.width(8.dp))
                                Text("Saving securely…", fontWeight = FontWeight.Bold)
                            } else {
                                Text("Save my API access securely", fontWeight = FontWeight.ExtraBold)
                            }
                        }
                        if (!apiCredentialsMessage.isNullOrBlank()) {
                            Text(apiCredentialsMessage.orEmpty(), color = if (apiCredentialsMessage!!.startsWith("Your marketplace")) Color(0xFF15976E) else Color(0xFFE07183), fontSize = 10.sp)
                        }
                    }
                }
            }

            Button(
                onClick = {
                    val normalized = normalizedAffiliateUrl()
                    val uri = runCatching { URI(normalized) }.getOrNull()
                    when {
                        existingProductCount >= 10 -> error = "Your Shop already has 10 products."
                        uri?.scheme != "https" || uri.host.isNullOrBlank() -> error = "Enter a valid HTTPS affiliate product URL."
                        detectedMerchant == null -> error = "Only Amazon India and Flipkart affiliate links are supported right now."
                        else -> {
                            previewing = true
                            error = null
                            scope.launch {
                                try {
                                    preview = LinkTubeShopCatalogStore.preview(client, userId, normalized)
                                } catch (e: Exception) {
                                    error = e.message?.take(240)
                                        ?: "The marketplace API could not verify this affiliate link."
                                    preview = null
                                } finally {
                                    previewing = false
                                }
                            }
                        }
                    }
                },
                enabled = !previewing && !saving && remaining > 0 && affiliateUrl.isNotBlank(),
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(13.dp),
                colors = ButtonDefaults.buttonColors(containerColor = UniverseBlue)
            ) {
                if (previewing) {
                    CircularProgressIndicator(Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                    Spacer(Modifier.width(8.dp))
                    Text("Checking marketplace API…", fontWeight = FontWeight.Bold)
                } else {
                    Icon(Icons.Filled.CheckCircle, null)
                    Spacer(Modifier.width(8.dp))
                    Text("Verify link and preview", fontWeight = FontWeight.ExtraBold)
                }
            }

            preview?.let { item ->
                Surface(
                    color = LinkTubeAppTheme.surfaceElevated,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, LinkTubeAppTheme.outline)
                ) {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                        Text("LIVE MARKETPLACE PREVIEW", color = UniverseBlue, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 0.8.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                Modifier.size(104.dp).clip(RoundedCornerShape(11.dp)).background(LinkTubeAppTheme.surfaceMuted),
                                contentAlignment = Alignment.Center
                            ) {
                                if (!item.imageUrl.isNullOrBlank()) {
                                    AsyncImage(
                                        item.imageUrl,
                                        item.title,
                                        Modifier.fillMaxSize().padding(5.dp),
                                        contentScale = ContentScale.Fit
                                    )
                                } else {
                                    Icon(Icons.Filled.ShoppingBag, null, tint = UniverseBlue, modifier = Modifier.size(32.dp))
                                }
                            }
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Text(item.provider, color = UniverseMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                Text(item.title?.takeIf { it.isNotBlank() } ?: "Product details unavailable", color = UniverseInk, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, maxLines = 3, overflow = TextOverflow.Ellipsis)
                                if (!item.brand.isNullOrBlank()) Text(item.brand.orEmpty(), color = UniverseMuted, fontSize = 10.sp)
                                if (!item.price.isNullOrBlank()) Text(item.price.orEmpty(), color = UniverseInk, fontSize = 17.sp, fontWeight = FontWeight.Black)
                            }
                        }
                        if (!item.description.isNullOrBlank()) {
                            Text(item.description.orEmpty(), color = UniverseMuted, fontSize = 10.sp, maxLines = 3, overflow = TextOverflow.Ellipsis)
                        }
                        if (!item.error.isNullOrBlank()) {
                            Text(item.error.orEmpty(), color = Color(0xFFE07183), fontSize = 9.sp, lineHeight = 13.sp)
                        }
                        Text("Product data is live and is not saved in LinkTube.", color = UniverseMuted, fontSize = 9.sp)
                    }
                }
            }

            AnimatedVisibility(!error.isNullOrBlank(), enter = fadeIn(tween(150))) {
                Surface(color = Color(0xFF6F2433).copy(alpha = 0.18f), shape = RoundedCornerShape(10.dp)) {
                    Text(error.orEmpty(), modifier = Modifier.padding(11.dp), color = Color(0xFFFFA4B5), fontSize = 11.sp)
                }
            }

            Button(
                onClick = {
                    val normalized = normalizedAffiliateUrl()
                    val parsed = runCatching { URI(normalized) }.getOrNull()
                    when {
                        remaining <= 0 -> error = "Your Shop already has 10 products."
                        parsed?.scheme != "https" || parsed.host.isNullOrBlank() ->
                            error = "Enter a valid HTTPS affiliate product URL."
                        detectedMerchant == null ->
                            error = "Only Amazon India and Flipkart affiliate links are supported right now."
                        else -> {
                            saving = true
                            error = null
                            scope.launch {
                                try {
                                    LinkTubeProfileStore.addShopProduct(client, userId, normalized)
                                    onSaved()
                                } catch (e: Exception) {
                                    error = e.message?.take(240) ?: "Could not add this affiliate link."
                                } finally {
                                    saving = false
                                }
                            }
                        }
                    }
                },
                enabled = !saving && !previewing && remaining > 0 && affiliateUrl.isNotBlank(),
                modifier = Modifier.fillMaxWidth().height(54.dp),
                shape = RoundedCornerShape(15.dp),
                colors = ButtonDefaults.buttonColors(containerColor = UniverseBlue)
            ) {
                if (saving) {
                    CircularProgressIndicator(Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                    Spacer(Modifier.width(8.dp))
                    Text("Saving affiliate URL…", fontWeight = FontWeight.Bold)
                } else {
                    Icon(Icons.Filled.AddShoppingCart, null)
                    Spacer(Modifier.width(8.dp))
                    Text("Save affiliate link to my Shop", fontWeight = FontWeight.ExtraBold)
                }
            }
        }
    }
}

@Composable
internal fun UniverseAuthRequired(onBack: () -> Unit) {
    Column(Modifier.fillMaxSize().background(UniverseNavy).padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Icon(Icons.Filled.Person, null, tint = Color(0xFF8DB8FF), modifier = Modifier.size(42.dp))
        Spacer(Modifier.height(12.dp))
        Text("Profile session unavailable", color = UniverseInk, fontWeight = FontWeight.Bold)
        Text("Please return to LinkTube and sign in again.", color = UniverseMuted, fontSize = 12.sp)
        TextButton(onClick = onBack) { Text("Back to LinkTube", color = UniverseBlue) }
    }
}

private fun LinkTubeProfile.updatedAtKey(): String = listOf(
    channelName, profession, bio, country, websiteUrl.orEmpty(), avatarUrl.orEmpty(), profileComplete.toString()
).joinToString("|")
