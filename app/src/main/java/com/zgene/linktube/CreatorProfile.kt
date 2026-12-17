package com.zgene.linktube

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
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
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.user.UserInfo
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.launch
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import java.net.URI

private val UniverseBlue = Color(0xFF075FEA)
private val UniverseRed = Color(0xFFE50920)
private val UniversePurple = Color(0xFF8C164D)
private val UniverseNavy = Color(0xFF111D38)
private val UniverseInk = Color(0xFF17233D)
private val UniverseMuted = Color(0xFF78849A)
private val UniverseCanvas = Color(0xFFF4F6FB)

internal fun UserInfo.metadataString(vararg keys: String): String? =
    keys.firstNotNullOfOrNull { key ->
        userMetadata?.get(key)?.jsonPrimitive?.contentOrNull?.takeIf { it.isNotBlank() }
    }

internal data class LinkTubeProfile(
    val id: String,
    val username: String,
    val displayName: String,
    val channelName: String,
    val bio: String,
    val avatarUrl: String?,
    val country: String,
    val websiteUrl: String?,
    val profileComplete: Boolean
)

internal data class LinkTubeSocialLink(
    val platform: String,
    val url: String,
    val isVisible: Boolean,
    val sortOrder: Int
)

internal data class LinkTubeShopProduct(
    val id: String,
    val title: String,
    val affiliateUrl: String,
    val merchantName: String?,
    val description: String?,
    val imageUrl: String?,
    val isVisible: Boolean,
    val sortOrder: Int
)

internal data class LinkTubeProfileModule(
    val moduleKey: String,
    val isEnabled: Boolean,
    val sortOrder: Int
)

internal data class LinkTubeProfileBundle(
    val profile: LinkTubeProfile? = null,
    val links: List<LinkTubeSocialLink> = emptyList(),
    val modules: List<LinkTubeProfileModule> = emptyList(),
    val products: List<LinkTubeShopProduct> = emptyList()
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
    suspend fun load(client: SupabaseClient, userId: String): LinkTubeProfileBundle {
        val profileJson = client.from("profiles")
            .select { filter { eq("id", userId) } }
            .decodeList<JsonObject>()
            .firstOrNull()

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
                    title = it.stringValue("title"),
                    affiliateUrl = it.stringValue("affiliate_url"),
                    merchantName = it.nullableStringValue("merchant_name"),
                    description = it.nullableStringValue("description"),
                    imageUrl = it.nullableStringValue("image_url"),
                    isVisible = it.booleanValue("is_visible"),
                    sortOrder = it.intValue("sort_order")
                )
            }
            .filter { it.isVisible }
            .sortedBy { it.sortOrder }

        val profile = profileJson?.let {
            LinkTubeProfile(
                id = it.stringValue("id"),
                username = it.stringValue("username"),
                displayName = it.stringValue("display_name"),
                channelName = it.stringValue("channel_name"),
                bio = it.stringValue("bio"),
                avatarUrl = it.nullableStringValue("avatar_url"),
                country = it.stringValue("country"),
                websiteUrl = it.nullableStringValue("website_url"),
                profileComplete = it.booleanValue("profile_complete")
            )
        }

        return LinkTubeProfileBundle(profile, links, modules, products)
    }

    suspend fun saveProfile(
        client: SupabaseClient,
        userId: String,
        username: String,
        displayName: String,
        channelName: String,
        bio: String,
        avatarUrl: String?,
        country: String,
        websiteUrl: String?
    ) {
        // Keep the profile private until every requested profile field and social link is saved.
        val payload = buildJsonObject {
            put("id", JsonPrimitive(userId))
            put("username", JsonPrimitive(username.lowercase()))
            put("display_name", JsonPrimitive(displayName))
            put("channel_name", JsonPrimitive(channelName))
            put("bio", JsonPrimitive(bio))
            put("avatar_url", avatarUrl?.let { JsonPrimitive(it) } ?: JsonNull)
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
        title: String,
        affiliateUrl: String
    ) {
        val uri = runCatching { URI(affiliateUrl) }.getOrNull()
        val merchant = uri?.host?.removePrefix("www.")
        val payload = buildJsonObject {
            put("user_id", JsonPrimitive(userId))
            put("title", JsonPrimitive(title.trim()))
            put("affiliate_url", JsonPrimitive(affiliateUrl.trim()))
            put("merchant_name", merchant?.let { JsonPrimitive(it) } ?: JsonNull)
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
    client: SupabaseClient,
    userId: String,
    email: String,
    googleName: String,
    googleAvatarUrl: String?,
    initialProfile: LinkTubeProfile?,
    initialLinks: List<LinkTubeSocialLink>,
    isFirstSetup: Boolean,
    onBack: () -> Unit,
    onSaved: (LinkTubeProfile) -> Unit
) {
    var displayName by remember(userId, initialProfile?.updatedAtKey()) {
        mutableStateOf(initialProfile?.displayName?.takeIf { it.isNotBlank() } ?: googleName)
    }
    var username by remember(userId, initialProfile?.username) { mutableStateOf(initialProfile?.username.orEmpty()) }
    var channelName by remember(userId, initialProfile?.channelName) {
        mutableStateOf(initialProfile?.channelName?.takeIf { it.isNotBlank() } ?: googleName)
    }
    var bio by remember(userId, initialProfile?.bio) { mutableStateOf(initialProfile?.bio.orEmpty()) }
    var country by remember(userId, initialProfile?.country) { mutableStateOf(initialProfile?.country.orEmpty()) }
    var website by remember(userId, initialProfile?.websiteUrl) { mutableStateOf(initialProfile?.websiteUrl.orEmpty()) }
    val avatar = initialProfile?.avatarUrl ?: googleAvatarUrl
    val initialSocialMap = remember(initialLinks) { initialLinks.associate { it.platform to it.url } }
    val socialValues = remember(initialLinks) {
        mutableStateOf(linkTubeSocialPlatforms.associateWith { initialSocialMap[it].orEmpty() })
    }
    var saving by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier.fillMaxSize().background(UniverseCanvas).verticalScroll(rememberScrollState())
    ) {
        Box(
            modifier = Modifier.fillMaxWidth().background(
                Brush.horizontalGradient(listOf(UniverseRed, UniversePurple, UniverseBlue))
            ).padding(horizontal = 16.dp, vertical = 16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        if (isFirstSetup) "Create Your Universe" else "Edit Your Universe",
                        color = Color.White,
                        fontSize = 21.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text("Your identity. Your content. Your space.", color = Color.White.copy(alpha = 0.86f), fontSize = 12.sp)
                }
                Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = Color.White, modifier = Modifier.size(28.dp))
            }
        }

        Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(13.dp)) {
            AnimatedVisibility(visible = true, enter = fadeIn() + slideInVertically { it / 5 }) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = UniverseNavy),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier.size(76.dp).clip(CircleShape).background(Color(0xFF344B78)),
                            contentAlignment = Alignment.Center
                        ) {
                            if (!avatar.isNullOrBlank()) {
                                AsyncImage(
                                    model = avatar,
                                    contentDescription = "Google profile photo",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Icon(Icons.Filled.Person, contentDescription = null, tint = Color.White, modifier = Modifier.size(40.dp))
                            }
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text("Google account connected", color = Color(0xFF9FC1FF), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Text(displayName.ifBlank { "Your name" }, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                            Text(email, color = Color(0xFFD8E2F5), fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("Profile photo comes from Google. No image upload.", color = Color(0xFFBAC9E3), fontSize = 10.sp)
                        }
                    }
                }
            }

            ProfileField("Display name", displayName, { displayName = it }, "Name shown to everyone")
            ProfileField("Unique username", username, { username = it.trimStart('@').lowercase() }, "@yourname (3–30 letters, numbers, _ or .)")
            ProfileField("Channel / creator name", channelName, { channelName = it }, "Your public creator identity")
            ProfileField("About you", bio, { bio = it }, "What do you create? (up to 500 characters)", singleLine = false)
            ProfileField("Country", country, { country = it }, "Country or region")
            ProfileField("Website", website, { website = it }, "https://yourwebsite.com")

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("YOUR SOCIAL CONNECTIONS", color = UniverseInk, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp)
                Text("Add the profiles you want to show in your creator universe.", color = UniverseMuted, fontSize = 11.sp)
                linkTubeSocialPlatforms.forEach { platform ->
                    ProfileField(platform, socialValues.value[platform].orEmpty(), { value ->
                        socialValues.value = socialValues.value.toMutableMap().apply { put(platform, value) }
                    }, "Paste $platform profile URL", singleLine = true)
                }
            }

            if (!error.isNullOrBlank()) {
                Text(error.orEmpty(), color = UniverseRed, fontSize = 12.sp)
            }

            Button(
                onClick = {
                    val cleanUsername = username.trim().removePrefix("@").lowercase()
                    when {
                        displayName.trim().length < 2 -> error = "Please enter a display name (at least 2 characters)."
                        !cleanUsername.matches(Regex("^[a-z0-9_.]{3,30}$")) -> error = "Username must be 3–30 characters: letters, numbers, dots or underscores."
                        channelName.trim().length < 2 -> error = "Please enter your channel or creator name."
                        website.isNotBlank() && !website.startsWith("https://", true) && !website.startsWith("http://", true) ->
                            error = "Website must begin with https:// or http://."
                        else -> {
                            error = null
                            saving = true
                            scope.launch {
                                try {
                                    val avatarToSave = avatar?.takeIf { it.startsWith("https://") || it.startsWith("http://") }
                                    LinkTubeProfileStore.saveProfile(
                                        client, userId, cleanUsername, displayName.trim(), channelName.trim(),
                                        bio.trim().take(500), avatarToSave, country.trim(),
                                        website.trim().takeIf { it.isNotBlank() }
                                    )
                                    LinkTubeProfileStore.saveSocialLinks(client, userId, socialValues.value)
                                    LinkTubeProfileStore.markProfileComplete(client, userId)
                                    val savedProfile = LinkTubeProfile(
                                        userId, cleanUsername, displayName.trim(), channelName.trim(),
                                        bio.trim().take(500), avatarToSave, country.trim(),
                                        website.trim().takeIf { it.isNotBlank() }, true
                                    )
                                    onSaved(savedProfile)
                                } catch (e: Exception) {
                                    error = when {
                                        e.message.orEmpty().contains("profiles_username_lower_unique", true) ||
                                            e.message.orEmpty().contains("duplicate key", true) ->
                                            "That username is already taken. Please choose another."
                                        else -> e.message?.take(260) ?: "Could not save your profile. Please try again."
                                    }
                                } finally {
                                    saving = false
                                }
                            }
                        }
                    }
                },
                enabled = !saving,
                modifier = Modifier.fillMaxWidth().height(54.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = UniverseBlue)
            ) {
                if (saving) CircularProgressIndicator(color = Color.White, modifier = Modifier.size(19.dp), strokeWidth = 2.dp)
                else {
                    Icon(Icons.Filled.CheckCircle, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(if (isFirstSetup) "Save & Create My Universe" else "Save Changes", fontWeight = FontWeight.Bold)
                }
            }
            Text("Your profile is saved to your LinkTube Supabase account. You can edit it later.", color = UniverseMuted, fontSize = 10.sp)
        }
    }
}

@Composable
private fun ProfileField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    hint: String,
    singleLine: Boolean = true
) {
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Text(label, color = UniverseInk, fontWeight = FontWeight.Bold, fontSize = 12.sp)
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            singleLine = singleLine,
            minLines = if (singleLine) 1 else 3,
            maxLines = if (singleLine) 1 else 5,
            placeholder = { Text(hint, fontSize = 12.sp) },
            shape = RoundedCornerShape(13.dp)
        )
    }
}

@Composable
internal fun LinkTubeCreatorUniverseScreen(
    profile: LinkTubeProfile,
    links: List<LinkTubeSocialLink>,
    modules: List<LinkTubeProfileModule>,
    products: List<LinkTubeShopProduct>,
    onBack: () -> Unit,
    onEditProfile: () -> Unit,
    onAddProduct: () -> Unit,
    onOpenProduct: (String) -> Unit
) {
    var selectedSection by remember { mutableStateOf("Universe") }
    val enabledModules = modules.filter { it.isEnabled }.sortedBy { it.sortOrder }

    Column(modifier = Modifier.fillMaxSize().background(UniverseCanvas)) {
        Box(
            modifier = Modifier.fillMaxWidth().background(
                Brush.horizontalGradient(listOf(UniverseRed, UniversePurple, UniverseBlue))
            ).padding(horizontal = 10.dp, vertical = 12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("CREATOR UNIVERSE", color = Color.White.copy(alpha = 0.82f), fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
                    Text(profile.channelName.ifBlank { profile.displayName }, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                IconButton(onClick = onEditProfile) {
                    Icon(Icons.Filled.Edit, contentDescription = "Edit profile", tint = Color.White)
                }
            }
        }

        Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp), verticalArrangement = Arrangement.spacedBy(13.dp)) {
            Card(shape = RoundedCornerShape(21.dp), colors = CardDefaults.cardColors(containerColor = UniverseNavy)) {
                Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(13.dp)) {
                        Box(
                            modifier = Modifier.size(76.dp).clip(CircleShape).background(Color(0xFF344B78)),
                            contentAlignment = Alignment.Center
                        ) {
                            if (!profile.avatarUrl.isNullOrBlank()) {
                                AsyncImage(
                                    model = profile.avatarUrl,
                                    contentDescription = "Creator profile photo",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Icon(Icons.Filled.Person, contentDescription = null, tint = Color.White, modifier = Modifier.size(40.dp))
                            }
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(profile.displayName, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                            Text("@${profile.username}", color = Color(0xFFACC6F4), fontSize = 12.sp)
                            Text("LinkTube Creator", color = Color(0xFFCBD8EF), fontSize = 10.sp)
                        }
                    }
                    Text(profile.bio.ifBlank { "Welcome to my LinkTube universe." }, color = Color(0xFFE2EAF8), fontSize = 12.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        if (profile.country.isNotBlank()) Text(profile.country, color = Color(0xFFB8CAEA), fontSize = 10.sp)
                        profile.websiteUrl?.takeIf { it.isNotBlank() }?.let { url ->
                            TextButton(onClick = { onOpenProduct(url) }) {
                                Icon(Icons.Filled.Language, contentDescription = null, tint = Color(0xFF8DB8FF), modifier = Modifier.size(14.dp))
                                Text("Website", color = Color(0xFF8DB8FF), fontSize = 11.sp)
                            }
                        }
                    }
                    if (links.any { it.isVisible }) {
                        Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                            links.filter { it.isVisible }.sortedBy { it.sortOrder }.forEach { link ->
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = Color.White.copy(alpha = 0.11f),
                                    modifier = Modifier.clickable { onOpenProduct(link.url) }
                                ) {
                                    Text(link.platform, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(horizontal = 9.dp, vertical = 7.dp))
                                }
                            }
                        }
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                listOf("Universe", "Videos", "Shots", "Shop", "Community", "About").forEach { section ->
                    FilterChip(selected = selectedSection == section, onClick = { selectedSection = section }, label = { Text(section, fontSize = 10.sp) })
                }
            }

            when (selectedSection) {
                "Shop" -> {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("MY SHOP", color = UniverseInk, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp)
                            Text("Products I recommend", color = UniverseMuted, fontSize = 11.sp)
                        }
                        Button(
                            onClick = onAddProduct,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = UniverseBlue)
                        ) {
                            Icon(Icons.Filled.AddShoppingCart, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(5.dp))
                            Text("Add link", fontSize = 11.sp)
                        }
                    }
                    if (products.isEmpty()) {
                        UniverseEmptyCard("shop", "Your shop starts here", "Add an affiliate link. Product photos can appear when an approved merchant feed supplies an image.")
                    } else {
                        products.forEach { product ->
                            ProductCard(product, onClick = { onOpenProduct(product.affiliateUrl) })
                        }
                    }
                }
                "About" -> {
                    UniverseSectionCard("ABOUT THIS CREATOR", profile.bio.ifBlank { "This creator hasn't added a bio yet." })
                    UniverseSectionCard("LOCATION", profile.country.ifBlank { "Not added yet" })
                    UniverseSectionCard("WEBSITE", profile.websiteUrl ?: "Not added yet")
                    UniverseSectionCard("USERNAME", "@${profile.username}")
                }
                "Videos" -> UniverseEmptyCard("video", "Your videos will appear here", "Your published LinkTube videos will be connected in the next content integration.")
                "Shots" -> UniverseEmptyCard("shots", "Your Shots will appear here", "Short-form content will appear here when connected.")
                "Community" -> UniverseEmptyCard("community", "Your community space", "Creator updates and community features will be added as future modules.")
                else -> {
                    Text("YOUR CREATOR SPACE", color = UniverseInk, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp)
                    enabledModules.forEach { module ->
                        val title = when (module.moduleKey) {
                            "videos" -> "My Videos"
                            "shots" -> "My Shots"
                            "shop" -> "My Shop"
                            "community" -> "My Community"
                            else -> module.moduleKey.replaceFirstChar { it.uppercase() }
                        }
                        val detail = when (module.moduleKey) {
                            "videos" -> "Your long-form content and featured videos."
                            "shots" -> "Your short videos and quick moments."
                            "shop" -> "Products and affiliate recommendations."
                            "community" -> "Updates, conversations and community."
                            else -> "A new creator module."
                        }
                        UniverseModuleCard(module.moduleKey, title, detail, onClick = {
                            selectedSection = when (module.moduleKey) {
                                "videos" -> "Videos"
                                "shots" -> "Shots"
                                "shop" -> "Shop"
                                "community" -> "Community"
                                else -> "About"
                            }
                        })
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = onEditProfile, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(5.dp))
                            Text("Edit Universe", fontSize = 11.sp)
                        }
                        Button(onClick = onAddProduct, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = UniverseBlue)) {
                            Icon(Icons.Filled.Storefront, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(5.dp))
                            Text("Add to Shop", fontSize = 11.sp)
                        }
                    }
                }
            }
            Text("A LinkTube creator space — more modules can be added over time.", color = UniverseMuted, fontSize = 10.sp)
        }
    }
}

@Composable
private fun UniverseModuleCard(key: String, title: String, detail: String, onClick: () -> Unit) {
    val icon = when (key) {
        "videos" -> Icons.Filled.VideoLibrary
        "shots" -> Icons.Filled.Collections
        "shop" -> Icons.Filled.ShoppingBag
        "community" -> Icons.Filled.People
        else -> Icons.Filled.AutoAwesome
    }
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(17.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(modifier = Modifier.padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(43.dp).clip(RoundedCornerShape(13.dp)).background(Color(0xFFEAF0FF)), contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, tint = UniverseBlue)
            }
            Column(modifier = Modifier.weight(1f).padding(start = 11.dp)) {
                Text(title, color = UniverseInk, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Text(detail, color = UniverseMuted, fontSize = 10.sp)
            }
            Icon(Icons.Filled.OpenInNew, contentDescription = null, tint = UniverseBlue, modifier = Modifier.size(17.dp))
        }
    }
}

@Composable
private fun UniverseSectionCard(title: String, detail: String) {
    Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(15.dp)) {
        Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, color = UniverseMuted, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp)
            Text(detail, color = UniverseInk, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun UniverseEmptyCard(icon: String, title: String, detail: String) {
    val image = when (icon) {
        "shop" -> Icons.Filled.ShoppingBag
        "video" -> Icons.Filled.VideoLibrary
        "shots" -> Icons.Filled.PlayCircle
        "community" -> Icons.Filled.People
        else -> Icons.Filled.Link
    }
    Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(18.dp)) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(23.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            Box(modifier = Modifier.size(56.dp).clip(RoundedCornerShape(18.dp)).background(Color(0xFFEAF0FF)), contentAlignment = Alignment.Center) {
                Icon(image, contentDescription = null, tint = UniverseBlue, modifier = Modifier.size(27.dp))
            }
            Text(title, color = UniverseInk, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Text(detail, color = UniverseMuted, fontSize = 11.sp)
        }
    }
}

@Composable
private fun ProductCard(product: LinkTubeShopProduct, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(modifier = Modifier.padding(11.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier.size(84.dp).clip(RoundedCornerShape(12.dp)).background(Color(0xFFEAF0FF)),
                contentAlignment = Alignment.Center
            ) {
                if (!product.imageUrl.isNullOrBlank()) {
                    AsyncImage(model = product.imageUrl, contentDescription = product.title, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                } else {
                    Icon(Icons.Filled.ShoppingBag, contentDescription = null, tint = UniverseBlue, modifier = Modifier.size(34.dp))
                }
            }
            Column(modifier = Modifier.weight(1f).padding(start = 11.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(product.title, color = UniverseInk, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text(product.merchantName ?: "Affiliate recommendation", color = UniverseMuted, fontSize = 10.sp)
                if (!product.description.isNullOrBlank()) Text(product.description, color = UniverseMuted, fontSize = 10.sp, maxLines = 2)
                Text("View product ↗", color = UniverseBlue, fontWeight = FontWeight.Bold, fontSize = 10.sp)
            }
        }
    }
}

@Composable
internal fun LinkTubeShopEditorScreen(
    client: SupabaseClient,
    userId: String,
    onBack: () -> Unit,
    onSaved: () -> Unit
) {
    var title by remember { mutableStateOf("") }
    var affiliateUrl by remember { mutableStateOf("") }
    var saving by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    Column(modifier = Modifier.fillMaxSize().background(UniverseCanvas)) {
        Row(
            modifier = Modifier.fillMaxWidth().background(
                Brush.horizontalGradient(listOf(UniverseRed, UniversePurple, UniverseBlue))
            ).padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) { Icon(Icons.Filled.ArrowBack, contentDescription = "Back", tint = Color.White) }
            Column {
                Text("ADD TO YOUR SHOP", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
                Text("A product you recommend", color = Color.White.copy(alpha = 0.86f), fontSize = 11.sp)
            }
        }
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(13.dp)) {
            UniverseEmptyCard("shop", "No image uploads", "LinkTube uses product-image URLs supplied by supported affiliate feeds. If no licensed image is available, a branded placeholder is shown.")
            ProfileField("Product name", title, { title = it }, "What are you recommending?")
            ProfileField("Affiliate product link", affiliateUrl, { affiliateUrl = it }, "Paste the complete affiliate URL")
            if (!error.isNullOrBlank()) Text(error.orEmpty(), color = UniverseRed, fontSize = 12.sp)
            Button(
                onClick = {
                    val normalized = affiliateUrl.trim().let {
                        if (it.startsWith("http://", true) || it.startsWith("https://", true)) it else "https://$it"
                    }
                    when {
                        title.trim().isBlank() -> error = "Enter a product name."
                        runCatching { URI(normalized) }.getOrNull()?.host.isNullOrBlank() -> error = "Enter a valid product link."
                        else -> {
                            saving = true
                            error = null
                            scope.launch {
                                try {
                                    LinkTubeProfileStore.addShopProduct(client, userId, title.trim(), normalized)
                                    onSaved()
                                } catch (e: Exception) {
                                    error = e.message?.take(260) ?: "Could not add the product."
                                } finally {
                                    saving = false
                                }
                            }
                        }
                    }
                },
                enabled = !saving,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(15.dp),
                colors = ButtonDefaults.buttonColors(containerColor = UniverseBlue)
            ) {
                if (saving) CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                else {
                    Icon(Icons.Filled.AddShoppingCart, contentDescription = null)
                    Spacer(Modifier.width(7.dp))
                    Text("Add product to my shop", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

private fun LinkTubeProfile.updatedAtKey(): String = listOf(
    displayName, username, channelName, bio, country, websiteUrl.orEmpty(), avatarUrl.orEmpty(), profileComplete.toString()
).joinToString("|")

@Composable
internal fun UniverseAuthRequired(onBack: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().background(UniverseCanvas).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(Icons.Filled.Person, contentDescription = null, tint = UniverseBlue, modifier = Modifier.size(42.dp))
        Spacer(Modifier.height(12.dp))
        Text("Profile session unavailable", color = UniverseInk, fontWeight = FontWeight.Bold)
        Text("Please return to LinkTube and sign in again.", color = UniverseMuted, fontSize = 12.sp)
        TextButton(onClick = onBack) { Text("Back to LinkTube") }
    }
}

