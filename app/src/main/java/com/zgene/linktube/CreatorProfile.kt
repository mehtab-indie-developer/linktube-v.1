package com.zgene.linktube

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.platform.LocalContext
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
    client: SupabaseClient, userId: String, email: String, googleName: String,
    googleAvatarUrl: String?, initialProfile: LinkTubeProfile?,
    initialLinks: List<LinkTubeSocialLink>, isFirstSetup: Boolean,
    onBack: () -> Unit, onSaved: (LinkTubeProfile) -> Unit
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
    var showSocials by remember { mutableStateOf(initialLinks.isNotEmpty()) }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val hostActivity = remember(context) { context.linkTubeActivity() }
    val progress = listOf(displayName, username, channelName).count { it.isNotBlank() } / 3f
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
                        if (!avatar.isNullOrBlank()) {
                            AsyncImage(avatar, "Google profile photo", Modifier.fillMaxSize().clip(CircleShape), contentScale = ContentScale.Crop)
                        } else Icon(Icons.Filled.Person, null, tint = Color.White, modifier = Modifier.size(42.dp))
                    }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Surface(shape = RoundedCornerShape(30.dp), color = Color(0xFF0C9F77)) {
                            Text("✓  GOOGLE CONNECTED", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp))
                        }
                        Text(displayName.ifBlank { "Your creator name" }, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(email, color = Color.White.copy(alpha = 0.78f), fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text("Google photo used automatically · no uploads", color = Color.White.copy(alpha = 0.68f), fontSize = 9.sp)
                    }
                }
                Spacer(Modifier.height(22.dp))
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
            UniverseFormSection("01", "Your identity", "How people will recognise you") {
                PremiumProfileField("DISPLAY NAME", displayName, { displayName = it }, "Your name")
                PremiumProfileField("UNIQUE USERNAME", username, { username = it.trimStart('@').lowercase() }, "Choose @username · 3–30 characters")
                Text("Letters, numbers, dots and underscores only.", color = Color(0xFF8FA3C6), fontSize = 10.sp)
                PremiumProfileField("CHANNEL / CREATOR NAME", channelName, { channelName = it }, "Your creator or channel name")
            }
            UniverseFormSection("02", "Tell your story", "A few details make your universe yours") {
                PremiumProfileField("ABOUT YOU", bio, { bio = it.take(500) }, "What do you create? (500 characters)", multiline = true)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    Text("${bio.length}/500", color = Color(0xFF8FA3C6), fontSize = 10.sp)
                }
                PremiumProfileField("COUNTRY", country, { country = it }, "Country or region")
                PremiumProfileField("WEBSITE", website, { website = it }, "https://yourwebsite.com")
            }

            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)).background(Color(0xFF172746))
                    .animateContentSize().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("03  /  YOUR CONNECTIONS", color = Color(0xFF8FB7FF), fontSize = 9.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.2.sp)
                        Text("Bring your platforms together", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Text("Only links you add will appear on your profile.", color = Color(0xFF9DAFCC), fontSize = 10.sp)
                    }
                    TextButton(onClick = { showSocials = !showSocials }) {
                        Text(if (showSocials) "Hide" else "Add links", color = Color(0xFF8DB8FF), fontWeight = FontWeight.Bold, fontSize = 11.sp)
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
                    val cleanUsername = username.trim().removePrefix("@").lowercase()
                    val invalidSocial = socialValues.value.entries.firstOrNull { (_, raw) ->
                        raw.isNotBlank() && runCatching {
                            val candidate = if (raw.startsWith("http://", true) || raw.startsWith("https://", true)) raw else "https://$raw"
                            val parsed = URI(candidate)
                            parsed.host.isNullOrBlank() || parsed.scheme !in listOf("https", "http")
                        }.getOrDefault(true)
                    }
                    when {
                        displayName.trim().length < 2 -> error = "Add a display name with at least 2 characters."
                        !cleanUsername.matches(Regex("^[a-z0-9_.]{3,30}$")) -> error = "Username must be 3–30 characters: letters, numbers, dots or underscores."
                        channelName.trim().length < 2 -> error = "Add your channel or creator name."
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
                                            val avatarToSave = avatar?.takeIf { it.startsWith("https://") || it.startsWith("http://") }
                                            LinkTubeProfileStore.saveProfile(client, userId, cleanUsername, displayName.trim(), channelName.trim(), bio.trim().take(500), avatarToSave, country.trim(), website.trim().takeIf { it.isNotBlank() })
                                            LinkTubeProfileStore.saveSocialLinks(client, userId, socialValues.value)
                                            LinkTubeProfileStore.markProfileComplete(client, userId)
                                            android.widget.Toast.makeText(activity, "Profile submitted successfully!", android.widget.Toast.LENGTH_LONG).show()
                                            onSaved(LinkTubeProfile(userId, cleanUsername, displayName.trim(), channelName.trim(), bio.trim().take(500), avatarToSave, country.trim(), website.trim().takeIf { it.isNotBlank() }, true))
                                        } catch (e: Exception) {
                                            error = when {
                                                e.message.orEmpty().contains("profiles_username_lower_unique", true) || e.message.orEmpty().contains("duplicate key", true) -> "That username is already taken. Choose another."
                                                else -> e.message?.take(240) ?: "Could not save your profile. Please try again."
                                            }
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
        Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)).background(Color(0xFF172746)).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(13.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(11.dp)) {
            Box(Modifier.size(34.dp).clip(RoundedCornerShape(11.dp)).background(Brush.linearGradient(listOf(UniverseBlue, UniversePurple))), contentAlignment = Alignment.Center) {
                Text(number, color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 11.sp)
            }
            Column {
                Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Text(subtitle, color = Color(0xFF9DAFCC), fontSize = 10.sp)
            }
        }
        content()
    }
}

@Composable
private fun PremiumProfileField(label: String, value: String, onValueChange: (String) -> Unit, hint: String, multiline: Boolean = false) {
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Text(label, color = Color(0xFFB9C9E3), fontWeight = FontWeight.ExtraBold, fontSize = 9.sp, letterSpacing = 0.8.sp)
        OutlinedTextField(
            value = value, onValueChange = onValueChange, modifier = Modifier.fillMaxWidth(),
            singleLine = !multiline, minLines = if (multiline) 3 else 1, maxLines = if (multiline) 5 else 1,
            placeholder = { Text(hint, color = Color(0xFF8192B0), fontSize = 12.sp) },
            shape = RoundedCornerShape(13.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.White, unfocusedTextColor = Color(0xFFF0F4FC),
                focusedBorderColor = Color(0xFF5A9BFF), unfocusedBorderColor = Color(0xFF405477),
                focusedContainerColor = Color(0xFF111F3B), unfocusedContainerColor = Color(0xFF111F3B),
                cursorColor = Color(0xFF8DB8FF), focusedPlaceholderColor = Color(0xFF8192B0),
                unfocusedPlaceholderColor = Color(0xFF8192B0)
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
        "X" -> "X" to Color.White
        "LinkedIn" -> "in" to Color(0xFF3E9BE8)
        "Twitch" -> "T" to Color(0xFF9B7AF0)
        "Discord" -> "◉" to Color(0xFF7289DA)
        else -> platform.take(1) to Color.White
    }
    Surface(shape = RoundedCornerShape(12.dp), color = tint.copy(alpha = if (connected) 0.28f else 0.14f), border = BorderStroke(1.dp, tint.copy(alpha = if (connected) 0.85f else 0.35f))) {
        Row(Modifier.padding(horizontal = 10.dp, vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(initial, color = tint, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
            Spacer(Modifier.width(5.dp))
            Text(if (connected) "Added" else platform, color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold, maxLines = 1)
        }
    }
}

@Composable
internal fun LinkTubeCreatorUniverseScreen(
    profile: LinkTubeProfile, links: List<LinkTubeSocialLink>, modules: List<LinkTubeProfileModule>,
    products: List<LinkTubeShopProduct>, onBack: () -> Unit, onEditProfile: () -> Unit,
    onAddProduct: () -> Unit, onOpenProduct: (String) -> Unit
) {
    var selectedSection by remember { mutableStateOf("Universe") }
    val enabledModules = modules.filter { it.isEnabled }.sortedBy { it.sortOrder }
    val tabs = listOf("Universe", "Videos", "Shots", "Shop", "About")
    Column(Modifier.fillMaxSize().background(UniverseNavy)) {
        Box(Modifier.fillMaxWidth().background(Brush.linearGradient(listOf(UniverseRed, UniversePurple, UniverseBlue)))) {
            Column(Modifier.fillMaxWidth().background(Brush.verticalGradient(listOf(Color.Transparent, UniverseNavy.copy(alpha = 0.8f)))).padding(horizontal = 16.dp, vertical = 12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack) { Icon(Icons.Filled.ArrowBack, "Back", tint = Color.White) }
                    Column(Modifier.weight(1f)) {
                        Text("LINKTUBE / CREATOR SPACE", color = Color.White.copy(alpha = 0.76f), fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.7.sp)
                        Text("Your universe", color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.ExtraBold)
                    }
                    IconButton(onClick = onEditProfile) { Icon(Icons.Filled.Edit, "Edit profile", tint = Color.White) }
                }
                Spacer(Modifier.height(18.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(84.dp).clip(CircleShape).background(Brush.linearGradient(listOf(Color.White, Color(0xFF78AEFF), UniverseRed))).padding(3.dp).clip(CircleShape).background(UniverseNavy), contentAlignment = Alignment.Center) {
                        if (!profile.avatarUrl.isNullOrBlank()) {
                            AsyncImage(profile.avatarUrl, "Creator avatar", Modifier.fillMaxSize().clip(CircleShape), contentScale = ContentScale.Crop)
                        } else Icon(Icons.Filled.Person, null, tint = Color.White, modifier = Modifier.size(42.dp))
                    }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(profile.displayName, color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Surface(shape = CircleShape, color = Color(0xFF1769E8)) { Text("✓", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 10.sp, modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)) }
                        }
                        Text("@${profile.username}", color = Color(0xFFD3E1F8), fontSize = 12.sp)
                        Surface(shape = RoundedCornerShape(30.dp), color = Color(0xFF0C9F77)) {
                            Text("✦  CREATOR", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp))
                        }
                    }
                }
                Spacer(Modifier.height(13.dp))
                Text(profile.bio.ifBlank { "Your world. Your content. Your LinkTube." }, color = Color.White.copy(alpha = 0.9f), fontSize = 12.sp, lineHeight = 17.sp)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (profile.country.isNotBlank()) Text(profile.country, color = Color(0xFFD2E1F8), fontSize = 10.sp)
                    profile.websiteUrl?.takeIf { it.isNotBlank() }?.let { url ->
                        Text("•", color = Color.White.copy(alpha = 0.5f))
                        TextButton(onClick = { onOpenProduct(url) }) {
                            Icon(Icons.Filled.Language, null, tint = Color(0xFFACD0FF), modifier = Modifier.size(13.dp))
                            Spacer(Modifier.width(3.dp))
                            Text("Website", color = Color(0xFFACD0FF), fontSize = 10.sp)
                        }
                    }
                }
                if (links.any { it.isVisible }) {
                    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                        links.filter { it.isVisible }.sortedBy { it.sortOrder }.forEach { link ->
                            CreatorSocialBadge(link.platform) { onOpenProduct(link.url) }
                        }
                    }
                }
            }
        }

        Row(Modifier.fillMaxWidth().background(Color(0xFF101A31)).horizontalScroll(rememberScrollState()).padding(horizontal = 10.dp, vertical = 9.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            tabs.forEach { tab ->
                val selected = selectedSection == tab
                val tabColor by animateColorAsState(if (selected) UniverseBlue else Color(0xFF1C2A46), tween(220), label = "tab-$tab")
                Surface(
                    shape = RoundedCornerShape(12.dp), color = tabColor,
                    border = BorderStroke(1.dp, if (selected) Color(0xFF85B5FF).copy(alpha = 0.6f) else Color.White.copy(alpha = 0.06f)),
                    modifier = Modifier.clickable { selectedSection = tab }
                ) {
                    Text(tab, color = Color.White, fontSize = 10.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium, modifier = Modifier.padding(horizontal = 13.dp, vertical = 9.dp))
                }
            }
        }

        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(15.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            AnimatedVisibility(visible = true, enter = fadeIn(tween(360)) + slideInVertically(tween(380)) { it / 12 }) {
                when (selectedSection) {
                    "Shop" -> Column(verticalArrangement = Arrangement.spacedBy(13.dp)) {
                        UniverseSectionTitle("MY SHOP", "Products I personally recommend")
                        if (products.isEmpty()) {
                            UniverseEmptyCard("shop", "Your shop starts here", "Add an affiliate product link. A real product image appears when a supported affiliate feed provides one.")
                            Button(onClick = onAddProduct, modifier = Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(15.dp), colors = ButtonDefaults.buttonColors(containerColor = UniverseBlue)) {
                                Icon(Icons.Filled.AddShoppingCart, null)
                                Spacer(Modifier.width(8.dp))
                                Text("Add your first product", fontWeight = FontWeight.Bold)
                            }
                        } else {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("${products.size} recommendations", color = Color(0xFF9DAFCC), fontSize = 11.sp)
                                Spacer(Modifier.weight(1f))
                                Button(onClick = onAddProduct, shape = RoundedCornerShape(12.dp), colors = ButtonDefaults.buttonColors(containerColor = UniverseBlue)) {
                                    Icon(Icons.Filled.AddShoppingCart, null, modifier = Modifier.size(15.dp))
                                    Spacer(Modifier.width(5.dp))
                                    Text("Add link", fontSize = 10.sp)
                                }
                            }
                            products.forEachIndexed { index, product ->
                                AnimatedVisibility(visible = true, enter = fadeIn(tween(250, delayMillis = index * 55)) + slideInVertically(tween(280, delayMillis = index * 55)) { it / 10 }) {
                                    ProductCard(product) { onOpenProduct(product.affiliateUrl) }
                                }
                            }
                        }
                    }
                    "Videos" -> UniverseEmptyCard("video", "Your videos live here", "Your published LinkTube videos will appear in this space.")
                    "Shots" -> UniverseEmptyCard("shots", "Your Shots live here", "Short-form creator content will appear in this space.")
                    "About" -> Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        UniverseSectionTitle("ABOUT THE CREATOR", "A little more about this universe")
                        UniverseSectionCard("CREATOR BIO", profile.bio.ifBlank { "No bio added yet." })
                        UniverseSectionCard("LOCATION", profile.country.ifBlank { "Not added yet." })
                        UniverseSectionCard("WEBSITE", profile.websiteUrl ?: "Not added yet.")
                        UniverseSectionCard("USERNAME", "@${profile.username}")
                    }
                    else -> Column(verticalArrangement = Arrangement.spacedBy(13.dp)) {
                        UniverseSectionTitle("EXPLORE MY UNIVERSE", "Everything I create, recommend and share")
                        enabledModules.forEachIndexed { index, module ->
                            val title = when (module.moduleKey) {
                                "videos" -> "My Videos"
                                "shots" -> "My Shots"
                                "shop" -> "My Shop"
                                else -> module.moduleKey.replaceFirstChar { it.uppercase() }
                            }
                            val detail = when (module.moduleKey) {
                                "videos" -> "Long-form content and featured videos"
                                "shots" -> "Short videos and quick moments"
                                "shop" -> "My curated product recommendations"
                                else -> "A new creator section"
                            }
                            AnimatedVisibility(visible = true, enter = fadeIn(tween(260, delayMillis = index * 65)) + slideInVertically(tween(300, delayMillis = index * 65)) { it / 9 }) {
                                UniverseModuleCard(module.moduleKey, title, detail) {
                                    selectedSection = when (module.moduleKey) {
                                        "videos" -> "Videos"
                                        "shots" -> "Shots"
                                        "shop" -> "Shop"
                                        else -> "About"
                                    }
                                }
                            }
                        }
                        if (products.isNotEmpty()) {
                            UniverseSectionTitle("FROM MY SHOP", "A few things I recommend")
                            products.take(2).forEach { ProductCard(it) { onOpenProduct(it.affiliateUrl) } }
                            TextButton(onClick = { selectedSection = "Shop" }) { Text("Explore all products  →", color = Color(0xFF8DB8FF), fontWeight = FontWeight.Bold) }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                            OutlinedButton(onClick = onEditProfile, modifier = Modifier.weight(1f), shape = RoundedCornerShape(14.dp), border = BorderStroke(1.dp, Color(0xFF4B628A))) {
                                Icon(Icons.Filled.Edit, null, modifier = Modifier.size(15.dp), tint = Color.White)
                                Spacer(Modifier.width(5.dp))
                                Text("Edit profile", color = Color.White, fontSize = 11.sp)
                            }
                            Button(onClick = onAddProduct, modifier = Modifier.weight(1f), shape = RoundedCornerShape(14.dp), colors = ButtonDefaults.buttonColors(containerColor = UniverseBlue)) {
                                Icon(Icons.Filled.Storefront, null, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(5.dp))
                                Text("Add to shop", fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
            Text("YOUR WORLD. YOUR CONTENT. YOUR LINKTUBE.", color = Color(0xFF657A9E), fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.1.sp)
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun CreatorSocialBadge(platform: String, onClick: () -> Unit) {
    val (initial, tint) = when (platform) {
        "YouTube" -> "▶" to Color(0xFFE50920)
        "Instagram" -> "◎" to Color(0xFFD76DAD)
        "Facebook" -> "f" to Color(0xFF3478E5)
        "TikTok" -> "♪" to Color(0xFF63D8D4)
        "X" -> "X" to Color.White
        "LinkedIn" -> "in" to Color(0xFF3E9BE8)
        "Twitch" -> "T" to Color(0xFF9B7AF0)
        "Discord" -> "◉" to Color(0xFF7289DA)
        else -> platform.take(1) to Color.White
    }
    Surface(shape = CircleShape, color = Color.White.copy(alpha = 0.09f), border = BorderStroke(1.dp, tint.copy(alpha = 0.38f)), modifier = Modifier.clickable(onClick = onClick)) {
        Row(Modifier.padding(horizontal = 11.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(initial, color = tint, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
            Spacer(Modifier.width(5.dp))
            Text(platform, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun UniverseSectionTitle(title: String, subtitle: String) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(title, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp)
        Text(subtitle, color = Color(0xFF93A5C4), fontSize = 10.sp)
    }
}

@Composable
private fun UniverseModuleCard(key: String, title: String, detail: String, onClick: () -> Unit) {
    val icon = when (key) {
        "videos" -> Icons.Filled.VideoLibrary
        "shots" -> Icons.Filled.Collections
        "shop" -> Icons.Filled.ShoppingBag
        else -> Icons.Filled.AutoAwesome
    }
    val accent = when (key) {
        "videos" -> UniverseBlue
        "shots" -> UniverseRed
        "shop" -> Color(0xFF0A9F7A)
        else -> UniverseBlue
    }
    Card(
        Modifier.fillMaxWidth().clickable(onClick = onClick).animateContentSize(),
        shape = RoundedCornerShape(19.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF182946)),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.06f))
    ) {
        Row(Modifier.padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(46.dp).clip(RoundedCornerShape(14.dp)).background(accent.copy(alpha = 0.20f)), contentAlignment = Alignment.Center) {
                Icon(icon, null, tint = accent, modifier = Modifier.size(23.dp))
            }
            Column(Modifier.weight(1f).padding(start = 12.dp)) {
                Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Text(detail, color = Color(0xFF9AACC9), fontSize = 10.sp)
            }
            Icon(Icons.Filled.OpenInNew, null, tint = Color(0xFF91B8F7), modifier = Modifier.size(17.dp))
        }
    }
}

@Composable
private fun UniverseSectionCard(title: String, detail: String) {
    Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF182946)), shape = RoundedCornerShape(17.dp), border = BorderStroke(1.dp, Color.White.copy(alpha = 0.06f))) {
        Column(Modifier.fillMaxWidth().padding(15.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(title, color = Color(0xFF8FB7FF), fontSize = 9.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp)
            Text(detail, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Medium)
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
    Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF182946)), shape = RoundedCornerShape(21.dp), border = BorderStroke(1.dp, Color.White.copy(alpha = 0.06f))) {
        Column(Modifier.fillMaxWidth().padding(25.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(Modifier.size(58.dp).clip(RoundedCornerShape(18.dp)).background(Brush.linearGradient(listOf(UniverseBlue.copy(alpha = 0.3f), UniversePurple.copy(alpha = 0.3f)))), contentAlignment = Alignment.Center) {
                Icon(image, null, tint = Color(0xFF9DC2FF), modifier = Modifier.size(28.dp))
            }
            Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Text(detail, color = Color(0xFF9AACC9), fontSize = 11.sp, lineHeight = 16.sp)
        }
    }
}

@Composable
private fun ProductCard(product: LinkTubeShopProduct, onClick: () -> Unit) {
    Card(Modifier.fillMaxWidth().clickable(onClick = onClick).animateContentSize(), shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFF182946)), border = BorderStroke(1.dp, Color.White.copy(alpha = 0.07f))) {
        Row(Modifier.padding(11.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(100.dp).clip(RoundedCornerShape(14.dp)).background(Brush.linearGradient(listOf(Color(0xFF213D72), Color(0xFF482449)))), contentAlignment = Alignment.Center) {
                if (!product.imageUrl.isNullOrBlank()) {
                    AsyncImage(product.imageUrl, product.title, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                } else Icon(Icons.Filled.ShoppingBag, null, tint = Color.White.copy(alpha = 0.9f), modifier = Modifier.size(35.dp))
            }
            Column(Modifier.weight(1f).padding(start = 12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(product.title, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text(product.merchantName ?: "CREATOR RECOMMENDATION", color = Color(0xFF9FB3D4), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                if (!product.description.isNullOrBlank()) Text(product.description, color = Color(0xFF9AACC9), fontSize = 10.sp, maxLines = 2)
                Text("VIEW PRODUCT  ↗", color = Color(0xFF8DB8FF), fontWeight = FontWeight.ExtraBold, fontSize = 9.sp, letterSpacing = 0.6.sp)
            }
        }
    }
}

@Composable
internal fun LinkTubeShopEditorScreen(client: SupabaseClient, userId: String, onBack: () -> Unit, onSaved: () -> Unit) {
    var title by remember { mutableStateOf("") }
    var affiliateUrl by remember { mutableStateOf("") }
    var saving by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val detectedMerchant = remember(affiliateUrl) {
        runCatching {
            val candidate = if (affiliateUrl.startsWith("http://", true) || affiliateUrl.startsWith("https://", true)) affiliateUrl else "https://$affiliateUrl"
            URI(candidate).host?.removePrefix("www.")
        }.getOrNull()
    }
    Column(Modifier.fillMaxSize().background(UniverseNavy).verticalScroll(rememberScrollState())) {
        Box(Modifier.fillMaxWidth().background(Brush.linearGradient(listOf(UniverseRed, UniversePurple, UniverseBlue)))) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) { Icon(Icons.Filled.ArrowBack, "Back", tint = Color.White) }
                Column(Modifier.weight(1f)) {
                    Text("CREATOR SHOP", color = Color.White.copy(alpha = 0.75f), fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.3.sp)
                    Text("Add a recommendation", color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.ExtraBold)
                }
                Icon(Icons.Filled.Storefront, null, tint = Color.White, modifier = Modifier.size(24.dp))
            }
        }
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(15.dp)) {
            UniverseFormSection("01", "Product details", "Tell people what you recommend") {
                PremiumProfileField("PRODUCT NAME", title, { title = it }, "e.g. Wireless headphones")
                PremiumProfileField("AFFILIATE PRODUCT URL", affiliateUrl, { affiliateUrl = it }, "Paste your complete affiliate link")
                AnimatedVisibility(detectedMerchant != null, enter = fadeIn(tween(180)) + slideInVertically(tween(220)) { it / 8 }) {
                    Surface(color = Color(0xFF0D765F).copy(alpha = 0.25f), shape = RoundedCornerShape(12.dp), border = BorderStroke(1.dp, Color(0xFF27B28A).copy(alpha = 0.4f))) {
                        Row(Modifier.padding(11.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.CheckCircle, null, tint = Color(0xFF5DE0B5), modifier = Modifier.size(17.dp))
                            Spacer(Modifier.width(7.dp))
                            Text("Merchant detected: ${detectedMerchant.orEmpty()}", color = Color(0xFFB8F4DF), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
            UniverseEmptyCard("shop", "No image uploads needed", "LinkTube uses approved affiliate-feed product images. When a source does not provide an image, your LinkTube-branded tile is shown.")
            AnimatedVisibility(!error.isNullOrBlank(), enter = fadeIn(tween(150))) { Text(error.orEmpty(), color = Color(0xFFFFA4B5), fontSize = 11.sp) }
            Button(
                onClick = {
                    val raw = affiliateUrl.trim()
                    val normalized = if (raw.startsWith("http://", true) || raw.startsWith("https://", true)) raw else "https://$raw"
                    val parsed = runCatching { URI(normalized) }.getOrNull()
                    when {
                        title.trim().isBlank() -> error = "Enter a product name."
                        parsed?.host.isNullOrBlank() || parsed?.scheme !in listOf("http", "https") -> error = "Enter a valid affiliate product URL."
                        else -> {
                            saving = true
                            error = null
                            scope.launch {
                                try {
                                    LinkTubeProfileStore.addShopProduct(client, userId, title.trim(), normalized)
                                    onSaved()
                                } catch (e: Exception) {
                                    error = e.message?.take(240) ?: "Could not add the product."
                                } finally { saving = false }
                            }
                        }
                    }
                },
                enabled = !saving,
                modifier = Modifier.fillMaxWidth().height(55.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = UniverseBlue)
            ) {
                if (saving) {
                    CircularProgressIndicator(Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                    Spacer(Modifier.width(8.dp))
                    Text("Adding to your shop…", fontWeight = FontWeight.Bold)
                } else {
                    Icon(Icons.Filled.AddShoppingCart, null)
                    Spacer(Modifier.width(8.dp))
                    Text("Add to my shop", fontWeight = FontWeight.ExtraBold)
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
        Text("Profile session unavailable", color = Color.White, fontWeight = FontWeight.Bold)
        Text("Please return to LinkTube and sign in again.", color = Color(0xFF9DAFCC), fontSize = 12.sp)
        TextButton(onClick = onBack) { Text("Back to LinkTube", color = Color(0xFF8DB8FF)) }
    }
}

private fun LinkTubeProfile.updatedAtKey(): String = listOf(
    displayName, username, channelName, bio, country, websiteUrl.orEmpty(), avatarUrl.orEmpty(), profileComplete.toString()
).joinToString("|")
