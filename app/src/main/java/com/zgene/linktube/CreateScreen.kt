package com.zgene.linktube

import android.content.ClipboardManager
import android.content.Context
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.core.tween
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import coil.ImageLoader
import coil.decode.SvgDecoder
import coil.compose.AsyncImage
import kotlinx.coroutines.delay
import org.json.JSONArray
import org.json.JSONObject
import java.net.URI

private val CreateRed = Color(0xFFED102B)
private val CreateBlue = Color(0xFF075CE5)
private val CreateInk = Color(0xFF111827)
private val CreateMuted = Color(0xFF687386)
private val CreateBackground = Color(0xFFF7F8FC)

private data class CreatePlatform(
    val label: String,
    val hosts: List<String>,
    val badge: String,
    val iconUrl: String
)

private val videoSources = listOf(
    CreatePlatform("YouTube", listOf("youtube.com", "youtu.be"), "YT", "https://cdn.simpleicons.org/youtube/FF0033"),
    CreatePlatform("Instagram", listOf("instagram.com"), "IG", "https://cdn.simpleicons.org/instagram/E4405F"),
    CreatePlatform("Facebook", listOf("facebook.com", "fb.watch"), "f", "https://cdn.simpleicons.org/facebook/0866FF"),
    CreatePlatform("TikTok", listOf("tiktok.com"), "TT", "https://cdn.simpleicons.org/tiktok/111111"),
    CreatePlatform("X", listOf("x.com", "twitter.com"), "X", "https://cdn.simpleicons.org/x/111111"),
    CreatePlatform("Vimeo", listOf("vimeo.com"), "V", "https://cdn.simpleicons.org/vimeo/1AB7EA"),
    CreatePlatform("Reddit", listOf("reddit.com", "redd.it"), "R", "https://cdn.simpleicons.org/reddit/FF4500"),
    CreatePlatform("Twitch", listOf("twitch.tv"), "T", "https://cdn.simpleicons.org/twitch/9146FF")
)

private val reelSources = listOf(
    CreatePlatform("YouTube Shorts", listOf("youtube.com", "youtu.be"), "YT", "https://cdn.simpleicons.org/youtube/FF0033"),
    CreatePlatform("Instagram Reels", listOf("instagram.com"), "IG", "https://cdn.simpleicons.org/instagram/E4405F"),
    CreatePlatform("Facebook Reels", listOf("facebook.com", "fb.watch"), "f", "https://cdn.simpleicons.org/facebook/0866FF"),
    CreatePlatform("TikTok", listOf("tiktok.com"), "TT", "https://cdn.simpleicons.org/tiktok/111111"),
    CreatePlatform("Moj", listOf("mojapp.in", "sharechat.com"), "M", "https://play-lh.googleusercontent.com/LAroFz9Kjl8wHNTUqbkoeuec6klY7D3TvbEQpzO0UioaDuoNXIBEZcRSC90hQ-ZVE2xsWY6lXMQPYSQK1kamHJg=w256-h256"),
    CreatePlatform("Josh", listOf("myjosh.in", "josh.com"), "J", "https://play-lh.googleusercontent.com/bwv3t-90pl8B0-sgrlle2ntdBT-jaWh5Pwwe_zwNof8k8qT6DHq2AWUI3sQq8zm_Hmt6kE0GC0uQC-kxIa46DA=w256-h256")
)

private data class CreatorFollowLink(
    val name: String,
    val url: String,
    val iconUrl: String
)

@Composable
internal fun LinkTubeCreateScreen(
    online: Boolean,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val brandImageLoader = remember(context) {
        ImageLoader.Builder(context)
            .components { add(SvgDecoder.Factory()) }
            .build()
    }
    val sessionPrefs = remember {
        context.getSharedPreferences("linktube_account_session", Context.MODE_PRIVATE)
    }
    val profilePrefs = remember {
        context.getSharedPreferences("linktube_creator_profile", Context.MODE_PRIVATE)
    }
    val clipboardPrefs = remember {
        context.getSharedPreferences("linktube_create_clipboard", Context.MODE_PRIVATE)
    }
    val uploadPrefs = remember {
        context.getSharedPreferences("linktube_creator_uploads", Context.MODE_PRIVATE)
    }

    // Auth/session bridge: login code should write these values after a successful sign-in.
    // The current app branch has no auth provider yet, so an absent session is never shown as logged in.
    val isLoggedIn = remember {
        sessionPrefs.getBoolean("is_logged_in", false) &&
            !sessionPrefs.getString("user_id", null).isNullOrBlank()
    }
    val channelName = remember {
        sessionPrefs.getString("channel_name", null)
            ?: profilePrefs.getString("channel_name", null)
            ?: ""
    }
    val avatarUrl = remember {
        sessionPrefs.getString("avatar_url", null)
            ?: profilePrefs.getString("avatar_url", null)
            ?: ""
    }
    val followLinks = remember {
        val raw = profilePrefs.getString("follow_links", "[]") ?: "[]"
        val array = runCatching { JSONArray(raw) }.getOrElse { JSONArray() }
        buildList {
            for (index in 0 until array.length()) {
                val item = array.optJSONObject(index) ?: continue
                val name = item.optString("name").trim()
                val url = normalizeWebAddress(item.optString("url")) ?: continue
                val icon = item.optString("iconUrl").takeIf { it.isNotBlank() && it != "null" } ?: ""
                if (name.isNotBlank()) add(CreatorFollowLink(name, url, icon))
            }
        }
    }

    var contentType by remember { mutableStateOf("Video") }
    // Keep all supported sources available after the detected aspect ratio changes
    // a submission between Video and Shorts.
    val availablePlatforms = (videoSources + reelSources).distinctBy { it.label }
    var sourcePlatform by remember { mutableStateOf("YouTube") }
    var sourceUrl by remember { mutableStateOf("") }
    var featuredPlatform by remember { mutableStateOf("YouTube") }
    var featuredUrl by remember { mutableStateOf("") }
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var showFollowLinks by remember { mutableStateOf(true) }
    var guidelinesAccepted by remember { mutableStateOf(false) }
    var playbackVerified by remember { mutableStateOf(false) }
    var previewOpen by remember { mutableStateOf(false) }
    var detectedVideoWidth by remember { mutableStateOf(0) }
    var detectedVideoHeight by remember { mutableStateOf(0) }
    var clipboardOpen by remember { mutableStateOf(false) }
    var clipboardTarget by remember { mutableStateOf("source") }
    var validationMessage by remember { mutableStateOf("") }
    var successMessage by remember { mutableStateOf("") }

    val clipboardHistory = remember {
        mutableStateListOf<String>().apply {
            val saved = runCatching {
                JSONArray(clipboardPrefs.getString("items", "[]") ?: "[]")
            }.getOrElse { JSONArray() }
            for (index in 0 until saved.length()) {
                val value = saved.optString(index).trim()
                if (value.isNotBlank() && value !in this) add(value)
            }
        }
    }

    fun saveClipboardItem(value: String) {
        val normalized = value.trim()
        if (normalized.isBlank()) return
        clipboardHistory.remove(normalized)
        clipboardHistory.add(0, normalized)
        while (clipboardHistory.size > 20) clipboardHistory.removeAt(clipboardHistory.lastIndex)
        val array = JSONArray()
        clipboardHistory.forEach(array::put)
        clipboardPrefs.edit().putString("items", array.toString()).apply()
    }

    fun pasteSystemClipboard(target: String) {
        val manager = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val pasted = runCatching {
            manager.primaryClip?.takeIf { it.itemCount > 0 }?.getItemAt(0)?.coerceToText(context)?.toString()
        }.getOrNull()?.trim().orEmpty()
        if (pasted.isBlank()) {
            validationMessage = "The device clipboard is empty."
            return
        }
        saveClipboardItem(pasted)
        if (target == "source") sourceUrl = pasted else featuredUrl = pasted
        validationMessage = ""
    }

    fun useClipboardItem(value: String) {
        if (clipboardTarget == "source") sourceUrl = value else featuredUrl = value
        clipboardOpen = false
        validationMessage = ""
    }

    fun persistSubmission() {
        val saved = runCatching {
            JSONArray(uploadPrefs.getString("items", "[]") ?: "[]")
        }.getOrElse { JSONArray() }
        saved.put(
            JSONObject()
                .put("id", System.currentTimeMillis().toString())
                .put("type", contentType)
                .put("title", title.trim())
                .put("description", description.trim())
                .put("source_platform", sourcePlatform)
                .put("source_url", sourceUrl.trim())
                .put("featured_platform", featuredPlatform)
                .put("featured_url", featuredUrl.trim())
                .put("video_width", detectedVideoWidth)
                .put("video_height", detectedVideoHeight)
                .put("show_follow_links", showFollowLinks)
                .put("created_at", System.currentTimeMillis())
                .put("status", "pending_account_sync")
        )
        uploadPrefs.edit().putString("items", saved.toString()).apply()
        successMessage = "Saved on this device. Cloud publishing is waiting for account/backend connection."
    }

    fun resetDetectedDimensions() {
        detectedVideoWidth = 0
        detectedVideoHeight = 0
    }

    fun recordDetectedDimensions(width: Int, height: Int) {
        if (width <= 0 || height <= 0) return
        detectedVideoWidth = width
        detectedVideoHeight = height
        contentType = linkTubeContentTypeForDimensions(width, height) ?: contentType
    }

    fun changeContentType(newType: String) {
        if (newType == contentType) return
        contentType = newType
        sourcePlatform = if (newType == "Video") "YouTube" else "YouTube Shorts"
        featuredPlatform = sourcePlatform
        sourceUrl = ""
        featuredUrl = ""
        playbackVerified = false
        guidelinesAccepted = false
        validationMessage = ""
    }

    fun platformUrlIsValid(platformName: String, rawUrl: String): Boolean {
        val normalized = normalizeWebAddress(rawUrl) ?: return false
        val uri = runCatching { URI(normalized) }.getOrNull() ?: return false
        if (uri.scheme?.equals("https", ignoreCase = true) != true) return false
        val host = uri.host?.lowercase()?.removePrefix("www.") ?: return false
        val platform = (videoSources + reelSources).firstOrNull { it.label == platformName } ?: return false
        return platform.hosts.any { host == it || host.endsWith(".$it") }
    }

    val sourceValid = platformUrlIsValid(sourcePlatform, sourceUrl)
    val featuredValid = platformUrlIsValid(featuredPlatform, featuredUrl)
    val descriptionLines = if (description.isBlank()) 0 else description.lines().size
    BackHandler(enabled = true, onBack = onBack)

    var entered by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(30)
        entered = true
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CreateBackground)
            .imePadding()
    ) {
        AnimatedVisibility(
            visible = entered,
            modifier = Modifier.fillMaxSize(),
            enter = fadeIn(tween(220)) + slideInHorizontally(initialOffsetX = { it / 18 }, animationSpec = tween(280))
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                CreateTopBar(
                    onBack = onBack,
                    onClipboard = { clipboardTarget = "source"; clipboardOpen = true }
                )
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(
                        start = 15.dp,
                        end = 15.dp,
                        top = 10.dp,
                        bottom = 30.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(13.dp)
                ) {
                    item {
                        CreatorAccountCard(
                            isLoggedIn = isLoggedIn,
                            channelName = channelName,
                            avatarUrl = avatarUrl
                        )
                    }
                    item {
                        AnimatedContent(
                            targetState = contentType,
                            transitionSpec = {
                                (slideInHorizontally { it / 5 } + fadeIn(tween(180))) togetherWith
                                    (slideOutHorizontally { -it / 5 } + fadeOut(tween(140)))
                            },
                            label = "createTypeSwitch"
                        ) { selectedType ->
                            ContentTypeSelector(
                                selected = selectedType,
                                onSelect = ::changeContentType
                            )
                        }
                    }
                    item {
                        CreateSectionCard(number = "01", heading = "Video details") {
                            OutlinedTextField(
                                value = title,
                                onValueChange = { title = it; validationMessage = "" },
                                modifier = Modifier.fillMaxWidth(),
                                label = { Text("Video title") },
                                placeholder = { Text("Give your video a clear title") },
                                singleLine = true,
                                shape = RoundedCornerShape(13.dp)
                            )
                            Spacer(Modifier.height(9.dp))
                            OutlinedTextField(
                                value = description,
                                onValueChange = { next ->
                                    if (next.lines().size <= 50) description = next
                                    else validationMessage = "Description can contain up to 50 lines."
                                },
                                modifier = Modifier.fillMaxWidth(),
                                label = { Text("Description") },
                                placeholder = { Text("Write a short description (maximum 50 lines)") },
                                minLines = 4,
                                maxLines = 7,
                                shape = RoundedCornerShape(13.dp)
                            )
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                Text(
                                    "$descriptionLines / 50 lines",
                                    color = if (descriptionLines > 50) CreateRed else CreateMuted,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                    item {
                        CreateSectionCard(number = "02", heading = "Where did you upload it?") {
                            PlatformPicker(
                                label = "Original upload platform",
                                options = availablePlatforms,
                                imageLoader = brandImageLoader,
                                selected = sourcePlatform,
                                onSelect = { selected ->
                                    val playerFollowedSource = featuredPlatform == sourcePlatform
                                    sourcePlatform = selected
                                    if (playerFollowedSource) {
                                        featuredPlatform = selected
                                        featuredUrl = sourceUrl
                                    }
                                    playbackVerified = false
                                }
                            )
                            LinkInput(
                                label = "$sourcePlatform video link",
                                value = sourceUrl,
                                placeholder = "Paste the original uploaded link",
                                onValueChange = {
                                    sourceUrl = it
                                    if (featuredPlatform == sourcePlatform) featuredUrl = it
                                    resetDetectedDimensions()
                                    playbackVerified = false
                                },
                                onPaste = { clipboardTarget = "source"; pasteSystemClipboard("source") },
                                onHistory = { clipboardTarget = "source"; clipboardOpen = true }
                            )
                            if (sourcePlatform == "Moj" || sourcePlatform == "Josh") {
                                Text(
                                    "LinkTube opens public Moj/Josh share pages in a portrait mobile browser and preloads available HTML5 video. If the provider requires sign-in or blocks embedded playback, use a direct MP4/WebM link or open it in that platform.",
                                    color = CreateMuted,
                                    fontSize = 10.sp
                                )
                            }
                            Text(
                                "LinkTube detects the actual frame shape during preview: landscape goes to Videos; portrait or square goes to Shorts.",
                                color = CreateMuted,
                                fontSize = 11.sp
                            )
                        }
                    }
                    item {
                        CreateSectionCard(number = "03", heading = "Choose the video shown on your profile") {
                            PlatformPicker(
                                label = "Featured player platform",
                                options = availablePlatforms,
                                imageLoader = brandImageLoader,
                                selected = featuredPlatform,
                                onSelect = { selected ->
                                    featuredPlatform = selected
                                    playbackVerified = false
                                    resetDetectedDimensions()
                                    if (selected == sourcePlatform && sourceUrl.isNotBlank()) featuredUrl = sourceUrl
                                    else if (selected != sourcePlatform) featuredUrl = ""
                                }
                            )
                            LinkInput(
                                label = "$featuredPlatform player link",
                                value = featuredUrl,
                                placeholder = "Paste the one link visitors will watch",
                                onValueChange = { featuredUrl = it; resetDetectedDimensions(); playbackVerified = false },
                                onPaste = { clipboardTarget = "featured"; pasteSystemClipboard("featured") },
                                onHistory = { clipboardTarget = "featured"; clipboardOpen = true }
                            )
                            if (featuredPlatform == "Moj" || featuredPlatform == "Josh") {
                                Text(
                                    "LinkTube tries the public share page in a portrait mobile browser. A direct public MP4/WebM link remains the most reliable fallback when the provider blocks embedded playback.",
                                    color = CreateMuted,
                                    fontSize = 10.sp
                                )
                            }
                            if (featuredPlatform == sourcePlatform) {
                                TextButton(onClick = { featuredUrl = sourceUrl; playbackVerified = false }) {
                                    Icon(Icons.Filled.Link, null, modifier = Modifier.size(15.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Use original upload link")
                                }
                            }
                            Text(
                                "Exactly one video player link will be displayed on the creator profile.",
                                color = CreateMuted,
                                fontSize = 11.sp
                            )
                        }
                    }
                    item {
                        CreateSectionCard(number = "04", heading = "Follow links under your video") {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(
                                    checked = showFollowLinks,
                                    onCheckedChange = { showFollowLinks = it },
                                    enabled = followLinks.isNotEmpty()
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Show all my connected social profiles", color = CreateInk, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                    Text("Small platform icons appear below the video card.", color = CreateMuted, fontSize = 11.sp)
                                }
                            }
                            if (followLinks.isEmpty()) {
                                Text(
                                    "No creator follow links are saved in the account profile yet. Add them to the creator profile to show icons here.",
                                    color = CreateMuted,
                                    fontSize = 11.sp
                                )
                            } else {
                                Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                                    followLinks.take(9).forEach { link ->
                                        FollowIcon(link)
                                    }
                                }
                            }
                        }
                    }
                    item {
                        CreateSectionCard(number = "05", heading = "Review your video") {
                            Text(
                                "Open the selected video and play it for 30 seconds. LinkTube counts actual HTML5 video playback where the platform exposes its player state.",
                                color = CreateMuted,
                                fontSize = 12.sp
                            )
                            Button(
                                onClick = {
                                    playbackVerified = false
                                    previewOpen = true
                                },
                                modifier = Modifier.fillMaxWidth(),
                                enabled = featuredValid,
                                colors = ButtonDefaults.buttonColors(containerColor = CreateBlue),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Filled.PlayArrow, null)
                                Spacer(Modifier.width(6.dp))
                                Text("View 30-second preview")
                            }
                            if (detectedVideoWidth > 0 && detectedVideoHeight > 0) {
                                val detectedType = linkTubeContentTypeForDimensions(
                                    detectedVideoWidth,
                                    detectedVideoHeight
                                ) ?: contentType
                                Text(
                                    "Detected ${detectedVideoWidth}×${detectedVideoHeight} · $detectedType",
                                    color = CreateBlue,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            } else {
                                Text(
                                    "LinkTube will read the video's actual frame dimensions when the provider exposes them.",
                                    color = CreateMuted,
                                    fontSize = 10.sp
                                )
                            }
                            AnimatedVisibility(
                                visible = playbackVerified,
                                enter = fadeIn(tween(180)) + scaleIn(initialScale = 0.96f)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.CheckCircle, null, tint = Color(0xFF15803D))
                                    Spacer(Modifier.width(6.dp))
                                    Text("30 seconds of video playback checked", color = Color(0xFF15803D), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            Row(verticalAlignment = Alignment.Top) {
                                Checkbox(
                                    checked = guidelinesAccepted,
                                    onCheckedChange = { guidelinesAccepted = it }
                                )
                                Text(
                                    "I have reviewed this content and agree to follow LinkTube's creator guidelines.",
                                    modifier = Modifier.padding(top = 11.dp),
                                    color = CreateInk,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                    item {
                        CreateSectionCard(number = "06", heading = "Profile card preview") {
                            Column(
                                modifier = Modifier.fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Color.White)
                                    .padding(10.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    CreatorAvatarView(channelName, avatarUrl, isLoggedIn)
                                    Spacer(Modifier.width(9.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(channelName.ifBlank { "Your channel name" }, color = CreateInk, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                        Text(if (isLoggedIn) "Creator" else "Account not connected", color = CreateMuted, fontSize = 10.sp)
                                    }
                                    Text(featuredPlatform, color = CreateBlue, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                                Spacer(Modifier.height(10.dp))
                                Box(
                                    modifier = Modifier.fillMaxWidth().height(150.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Brush.linearGradient(listOf(CreateRed, CreateBlue))),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Filled.PlayArrow, null, tint = Color.White, modifier = Modifier.size(48.dp))
                                }
                                Spacer(Modifier.height(9.dp))
                                Text(title.ifBlank { "Your video title" }, color = CreateInk, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                if (description.isNotBlank()) {
                                    Text(description, color = CreateMuted, fontSize = 11.sp, maxLines = 3, overflow = TextOverflow.Ellipsis)
                                }
                                if (showFollowLinks && followLinks.isNotEmpty()) {
                                    Divider(Modifier.padding(vertical = 9.dp), color = Color(0xFFE5E7EB))
                                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        followLinks.take(9).forEach { FollowIcon(it) }
                                    }
                                }
                            }
                        }
                    }
                    item {
                        if (!isLoggedIn) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color(0xFFFFF1F2),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    "Sign in is required to publish. Your account is not connected in this app build, so the Create button will not pretend to publish.",
                                    modifier = Modifier.padding(12.dp),
                                    color = Color(0xFF9F1239),
                                    fontSize = 12.sp
                                )
                            }
                        }
                        if (validationMessage.isNotBlank()) {
                            Text(validationMessage, color = CreateRed, fontSize = 12.sp)
                        }
                        if (successMessage.isNotBlank()) {
                            Text(successMessage, color = Color(0xFF15803D), fontSize = 12.sp)
                        }
                        Button(
                            onClick = {
                                if (!isLoggedIn) {
                                    validationMessage = "Sign in to your LinkTube account before publishing."
                                } else if (!sourceValid || !featuredValid) {
                                    validationMessage = "Check that both links match their selected platforms."
                                } else if (!playbackVerified) {
                                    validationMessage = "Complete the 30-second video review first."
                                } else if (!guidelinesAccepted) {
                                    validationMessage = "Accept the creator guidelines before creating."
                                } else {
                                    persistSubmission()
                                    validationMessage = ""
                                }
                            },
                            modifier = Modifier.fillMaxWidth().height(52.dp),
                            enabled = title.isNotBlank() && descriptionLines <= 50 &&
                                sourceValid && featuredValid && playbackVerified &&
                                guidelinesAccepted && isLoggedIn,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CreateRed,
                                disabledContainerColor = Color(0xFFCBD5E1)
                            )
                        ) {
                            Icon(Icons.Filled.CloudUpload, null)
                            Spacer(Modifier.width(8.dp))
                            Text("Create $contentType", fontWeight = FontWeight.ExtraBold)
                        }
                        Text(
                            "One featured player link only. Follow icons are separate profile links.",
                            color = CreateMuted,
                            fontSize = 10.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth().padding(top = 6.dp)
                        )
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = clipboardOpen,
            modifier = Modifier.align(Alignment.BottomCenter),
            enter = fadeIn(tween(160)) + slideInVertically(initialOffsetY = { it }),
            exit = fadeOut(tween(120))
        ) {
            ClipboardHistoryPanel(
                items = clipboardHistory,
                onSelect = ::useClipboardItem,
                onClose = { clipboardOpen = false }
            )
        }
    }

    if (previewOpen) {
        VideoReviewDialog(
            url = featuredUrl,
            online = online,
            onVerified = { playbackVerified = true },
            onDimensionsDetected = ::recordDetectedDimensions,
            onDismiss = { previewOpen = false }
        )
    }
}

@Composable
private fun CreateTopBar(onBack: () -> Unit, onClipboard: () -> Unit) {
    Surface(color = Color.White, shadowElevation = 2.dp) {
        Row(
            modifier = Modifier.fillMaxWidth().height(58.dp).padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Filled.ArrowBack, contentDescription = "Back", tint = CreateInk)
            }
            Text("Create", modifier = Modifier.weight(1f), color = CreateInk, fontSize = 19.sp, fontWeight = FontWeight.ExtraBold)
            IconButton(onClick = onClipboard) {
                Icon(Icons.Filled.ContentCopy, contentDescription = "LinkTube clipboard history", tint = CreateBlue)
            }
        }
    }
}

@Composable
private fun CreatorAccountCard(isLoggedIn: Boolean, channelName: String, avatarUrl: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(1.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(13.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CreatorAvatarView(channelName, avatarUrl, isLoggedIn)
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    channelName.ifBlank { if (isLoggedIn) "Creator account" else "Creator account not connected" },
                    color = CreateInk,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
                Text(
                    if (isLoggedIn) "Your signed-in channel details" else "Sign in to load your avatar and channel name",
                    color = CreateMuted,
                    fontSize = 11.sp
                )
            }
            Icon(
                if (isLoggedIn) Icons.Filled.CheckCircle else Icons.Filled.AccountCircle,
                contentDescription = null,
                tint = if (isLoggedIn) Color(0xFF16A34A) else CreateMuted
            )
        }
    }
}

@Composable
private fun CreatorAvatarView(name: String, avatarUrl: String, isLoggedIn: Boolean) {
    Surface(
        modifier = Modifier.size(42.dp),
        shape = CircleShape,
        color = Color(0xFFEAF0FF)
    ) {
        Box(contentAlignment = Alignment.Center) {
            if (isLoggedIn && avatarUrl.startsWith("https://")) {
                AsyncImage(
                    model = avatarUrl,
                    contentDescription = "Creator avatar",
                    modifier = Modifier.fillMaxSize().clip(CircleShape),
                    contentScale = ContentScale.Crop
                )
            } else {
                Text(
                    if (isLoggedIn) name.firstOrNull()?.uppercase() ?: "C" else "?",
                    color = CreateBlue,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
    }
}

@Composable
private fun ContentTypeSelector(selected: String, onSelect: (String) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        listOf("Video", "Shot (Reel)").forEach { type ->
            val chosen = selected == type
            Surface(
                modifier = Modifier.weight(1f).clickable { onSelect(type) },
                shape = RoundedCornerShape(14.dp),
                color = if (chosen) Color(0xFFEAF0FF) else Color.White,
                border = androidx.compose.foundation.BorderStroke(
                    if (chosen) 1.5.dp else 1.dp,
                    if (chosen) CreateBlue else Color(0xFFE1E6EF)
                )
            ) {
                Column(
                    modifier = Modifier.padding(13.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        if (type == "Video") Icons.Filled.VideoLibrary else Icons.Filled.PlayArrow,
                        contentDescription = null,
                        tint = if (chosen) CreateBlue else CreateMuted,
                        modifier = Modifier.size(25.dp)
                    )
                    Spacer(Modifier.height(5.dp))
                    Text(type, color = if (chosen) CreateBlue else CreateInk, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text(
                        if (type == "Video") "Regular video" else "Short-form reel",
                        color = CreateMuted,
                        fontSize = 10.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun CreateSectionCard(number: String, heading: String, content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(1.dp)
    ) {
        Column(modifier = Modifier.padding(13.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(shape = CircleShape, color = Color(0xFFEAF0FF)) {
                    Box(modifier = Modifier.size(28.dp), contentAlignment = Alignment.Center) {
                        Text(number, color = CreateBlue, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
                    }
                }
                Spacer(Modifier.width(8.dp))
                Text(heading, color = CreateInk, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
            }
            Spacer(Modifier.height(11.dp))
            content()
        }
    }
}

@Composable
private fun PlatformPicker(
    label: String,
    options: List<CreatePlatform>,
    imageLoader: ImageLoader,
    selected: String,
    onSelect: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(label, color = CreateMuted, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
        options.chunked(3).forEach { rowOptions ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                rowOptions.forEach { platform ->
                    val isSelected = selected == platform.label
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .height(82.dp)
                            .clickable { onSelect(platform.label) },
                        shape = RoundedCornerShape(13.dp),
                        color = if (isSelected) Color(0xFFEAF0FF) else Color(0xFFF8FAFC),
                        border = androidx.compose.foundation.BorderStroke(
                            if (isSelected) 1.8.dp else 1.dp,
                            if (isSelected) CreateBlue else Color(0xFFE2E8F0)
                        ),
                        shadowElevation = if (isSelected) 2.dp else 0.dp
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize().padding(horizontal = 5.dp, vertical = 7.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            AsyncImage(
                                model = platform.iconUrl,
                                imageLoader = imageLoader,
                                contentDescription = "${platform.label} logo",
                                modifier = Modifier.size(31.dp).clip(RoundedCornerShape(7.dp)),
                                contentScale = ContentScale.Fit
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                platform.label,
                                color = if (isSelected) CreateBlue else CreateInk,
                                fontSize = 10.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center
                            )
                            if (isSelected) {
                                Text("Selected", color = CreateBlue, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
                repeat(3 - rowOptions.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
private fun LinkInput(
    label: String,
    value: String,
    placeholder: String,
    onValueChange: (String) -> Unit,
    onPaste: () -> Unit,
    onHistory: () -> Unit
) {
    Column {
        Text(label, color = CreateMuted, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(5.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text(placeholder, fontSize = 12.sp) },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            trailingIcon = {
                Row {
                    IconButton(onClick = onPaste) {
                        Icon(Icons.Filled.ContentPaste, contentDescription = "Paste current clipboard", tint = CreateBlue)
                    }
                    IconButton(onClick = onHistory) {
                        Icon(Icons.Filled.ContentCopy, contentDescription = "Clipboard history", tint = CreateMuted)
                    }
                }
            }
        )
    }
}

@Composable
private fun FollowIcon(link: CreatorFollowLink) {
    val normalizedName = link.name.lowercase().replace(" ", "")
    val resolvedBrandIcon = when {
        normalizedName.contains("youtube") -> "https://cdn.simpleicons.org/youtube/FF0033"
        normalizedName.contains("instagram") -> "https://cdn.simpleicons.org/instagram/E4405F"
        normalizedName.contains("facebook") -> "https://cdn.simpleicons.org/facebook/0866FF"
        normalizedName.contains("tiktok") -> "https://cdn.simpleicons.org/tiktok/111111"
        normalizedName == "x" || normalizedName.contains("twitter") -> "https://cdn.simpleicons.org/x/111111"
        normalizedName.contains("linkedin") -> "https://cdn.simpleicons.org/linkedin/0A66C2"
        normalizedName.contains("reddit") -> "https://cdn.simpleicons.org/reddit/FF4500"
        normalizedName.contains("twitch") -> "https://cdn.simpleicons.org/twitch/9146FF"
        normalizedName.contains("vimeo") -> "https://cdn.simpleicons.org/vimeo/1AB7EA"
        normalizedName.contains("discord") -> "https://cdn.simpleicons.org/discord/5865F2"
        normalizedName.contains("whatsapp") -> "https://cdn.simpleicons.org/whatsapp/25D366"
        normalizedName.contains("telegram") -> "https://cdn.simpleicons.org/telegram/26A5E4"
        normalizedName.contains("moj") -> "https://play-lh.googleusercontent.com/LAroFz9Kjl8wHNTUqbkoeuec6klY7D3TvbEQpzO0UioaDuoNXIBEZcRSC90hQ-ZVE2xsWY6lXMQPYSQK1kamHJg=w256-h256"
        normalizedName.contains("josh") -> "https://play-lh.googleusercontent.com/bwv3t-90pl8B0-sgrlle2ntdBT-jaWh5Pwwe_zwNof8k8qT6DHq2AWUI3sQq8zm_Hmt6kE0GC0uQC-kxIa46DA=w256-h256"
        else -> ""
    }
    val iconToShow = link.iconUrl.ifBlank { resolvedBrandIcon }
    val fallbackColor = when (link.name.lowercase()) {
        "youtube" -> Color(0xFFFF0033)
        "instagram" -> Color(0xFFE4405F)
        "facebook" -> Color(0xFF0866FF)
        "tiktok" -> Color(0xFF111111)
        "x" -> Color(0xFF111111)
        "linkedin" -> Color(0xFF0A66C2)
        else -> CreateBlue
    }
    Surface(
        modifier = Modifier.size(29.dp),
        shape = CircleShape,
        color = Color(0xFFF1F5F9)
    ) {
        Box(contentAlignment = Alignment.Center) {
            if (iconToShow.startsWith("https://")) {
                AsyncImage(
                    model = iconToShow,
                    contentDescription = link.name,
                    modifier = Modifier.size(20.dp),
                    contentScale = ContentScale.Fit
                )
            } else {
                Text(link.name.take(1).uppercase(), color = fallbackColor, fontWeight = FontWeight.ExtraBold, fontSize = 11.sp)
            }
        }
    }
}

@Composable
private fun ClipboardHistoryPanel(
    items: List<String>,
    onSelect: (String) -> Unit,
    onClose: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth().fillMaxHeight(0.56f),
        shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp),
        color = Color.White,
        shadowElevation = 18.dp
    ) {
        Column(modifier = Modifier.padding(15.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.ContentCopy, null, tint = CreateBlue)
                Spacer(Modifier.width(8.dp))
                Text("LinkTube clipboard", color = CreateInk, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.weight(1f))
                IconButton(onClick = onClose) {
                    Icon(Icons.Filled.Close, contentDescription = "Close clipboard")
                }
            }
            Text("Links pasted or saved inside LinkTube on this device.", color = CreateMuted, fontSize = 11.sp)
            Spacer(Modifier.height(10.dp))
            if (items.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No saved links yet. Paste a link to add it here.", color = CreateMuted, textAlign = TextAlign.Center)
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    items(items, key = { it }) { item ->
                        Surface(
                            modifier = Modifier.fillMaxWidth().clickable { onSelect(item) },
                            shape = RoundedCornerShape(11.dp),
                            color = CreateBackground
                        ) {
                            Row(
                                modifier = Modifier.padding(11.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Filled.Link, null, tint = CreateBlue)
                                Spacer(Modifier.width(8.dp))
                                Text(item, color = CreateInk, fontSize = 11.sp, maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                                Icon(Icons.Filled.ContentPaste, null, tint = CreateMuted)
                            }
                        }
                    }
                }
            }
        }
    }
}

private val videoDimensionDetectionScript = """
    (function() {
      function reportHtml5Video() {
        if (window.__linkTubeDimensionsSent) return true;
        var videos = Array.prototype.slice.call(document.querySelectorAll('video'));
        // Same-origin provider frames can expose their source dimensions safely.
        document.querySelectorAll('iframe').forEach(function(frame) {
          try {
            var frameVideos = frame.contentDocument.querySelectorAll('video');
            Array.prototype.forEach.call(frameVideos, function(video) { videos.push(video); });
          } catch (e) {
            // Cross-origin players intentionally remain under their provider's control.
          }
        });
        for (var i = 0; i < videos.length; i++) {
          var video = videos[i];
          if (video.videoWidth > 0 && video.videoHeight > 0) {
            window.__linkTubeDimensionsSent = true;
            console.info('LINKTUBE_VIDEO_DIMENSIONS:' + video.videoWidth + 'x' + video.videoHeight);
            return true;
          }
        }
        return false;
      }
      function discoverDirectMedia() {
        if (document.querySelector('video') || window.__linkTubeMetadataVideoCreated) return;
        var selectors = [
          'meta[property="og:video:secure_url"]',
          'meta[property="og:video:url"]',
          'meta[property="og:video"]',
          'meta[name="twitter:player:stream"]'
        ];
        for (var i = 0; i < selectors.length; i++) {
          var node = document.querySelector(selectors[i]);
          var value = node && node.content ? node.content.trim() : '';
          if (!value) continue;
          try {
            var mediaUrl = new URL(value, location.href);
            if (mediaUrl.protocol !== 'https:' && mediaUrl.protocol !== 'http:') continue;
            var signature = mediaUrl.pathname + mediaUrl.search;
            if (!/\.(mp4|webm)(?:$|[?#])/i.test(signature) &&
                !/[?&](?:mime_type|type|content_type)=video%2F(?:mp4|webm)/i.test(signature)) continue;
            var video = document.createElement('video');
            video.controls = true;
            video.playsInline = true;
            video.preload = 'auto';
            video.style.cssText = 'display:block;width:100%;height:100%;object-fit:contain;background:#000;';
            video.src = mediaUrl.href;
            video.addEventListener('loadedmetadata', function() {
              if (video.videoWidth > 0 && video.videoHeight > 0) {
                window.__linkTubeDimensionsSent = true;
                console.info('LINKTUBE_VIDEO_DIMENSIONS:' + video.videoWidth + 'x' + video.videoHeight);
              }
            });
            document.body.appendChild(video);
            window.__linkTubeMetadataVideoCreated = true;
            return;
          } catch (e) {}
        }
      }
      function reportVimeo() {
        if (window.__linkTubeDimensionsSent) return;
        var frame = document.querySelector('iframe[src*="player.vimeo.com"]');
        if (!frame) return;
        if (!window.Vimeo) {
          if (!window.__linkTubeVimeoSdkRequested) {
            window.__linkTubeVimeoSdkRequested = true;
            var script = document.createElement('script');
            script.src = 'https://player.vimeo.com/api/player.js';
            script.onload = reportVimeo;
            document.head.appendChild(script);
          }
          return;
        }
        if (window.__linkTubeVimeoReviewPlayer) return;
        window.__linkTubeVimeoReviewPlayer = new Vimeo.Player(frame);
        Promise.all([
          window.__linkTubeVimeoReviewPlayer.getVideoWidth(),
          window.__linkTubeVimeoReviewPlayer.getVideoHeight()
        ]).then(function(dimensions) {
          if (window.__linkTubeDimensionsSent) return;
          window.__linkTubeDimensionsSent = true;
          console.info('LINKTUBE_VIDEO_DIMENSIONS:' + dimensions[0] + 'x' + dimensions[1]);
        }).catch(function() {});
      }
      discoverDirectMedia();
      reportHtml5Video();
      reportVimeo();
      if (!window.__linkTubeDimensionTimer) {
        window.__linkTubeDimensionTimer = setInterval(function() {
          discoverDirectMedia();
          if (!reportHtml5Video()) reportVimeo();
        }, 1000);
      }
    })();
""".trimIndent()

@Composable
private fun VideoReviewDialog(
    url: String,
    online: Boolean,
    onVerified: () -> Unit,
    onDimensionsDetected: (Int, Int) -> Unit,
    onDismiss: () -> Unit
) {
    var reviewWebView by remember { mutableStateOf<WebView?>(null) }
    var pageReady by remember { mutableStateOf(false) }
    var verifiedSeconds by remember { mutableStateOf(0) }
    var playbackDetected by remember { mutableStateOf(false) }
    var pageFailed by remember { mutableStateOf(false) }

    LaunchedEffect(reviewWebView, pageReady, online) {
        val view = reviewWebView
        if (view != null && pageReady && online && verifiedSeconds < 30) {
            while (verifiedSeconds < 30 && !pageFailed) {
                delay(1000)
                view.evaluateJavascript(
                    "(function(){var v=document.querySelector('video');if(!v||v.paused||v.readyState<2)return false;var t=v.currentTime;var p=window.__linktubePreviousVideoTime;window.__linktubePreviousVideoTime=t;return typeof p==='number'&&Math.abs(t-p)>0.05;})()"
                ) { result ->
                    if (result == "true") {
                        playbackDetected = true
                        verifiedSeconds = (verifiedSeconds + 1).coerceAtMost(30)
                        if (verifiedSeconds >= 30) onVerified()
                    }
                }
            }
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier.fillMaxWidth().fillMaxHeight(0.84f),
            shape = RoundedCornerShape(20.dp),
            color = Color.White
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(start = 14.dp, end = 5.dp, top = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Review your video", color = CreateInk, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                        Text("30 seconds of active playback required", color = CreateMuted, fontSize = 10.sp)
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = "Close review")
                    }
                }
                Box(modifier = Modifier.weight(1f).fillMaxWidth().background(Color.Black)) {
                    AndroidView(
                        modifier = Modifier.fillMaxSize(),
                        factory = { viewContext ->
                            WebView(viewContext).apply {
                                settings.javaScriptEnabled = true
                                settings.domStorageEnabled = true
                                settings.mediaPlaybackRequiresUserGesture = false
                                settings.loadsImagesAutomatically = true
                                // Use the normal Android mobile-browser UA for providers
                                // that block embedded WebView clients such as Josh/Moj.
                                settings.userAgentString = settings.userAgentString
                                    .replace("; wv)", ")")
                                    .replace(" Version/4.0", "")
                                CookieManager.getInstance().setAcceptCookie(true)
                                CookieManager.getInstance().setAcceptThirdPartyCookies(this, true)
                                webChromeClient = object : WebChromeClient() {
                                    override fun onConsoleMessage(consoleMessage: android.webkit.ConsoleMessage): Boolean {
                                        val dimensions = Regex("LINKTUBE_VIDEO_DIMENSIONS:(\\d+)x(\\d+)")
                                            .find(consoleMessage.message())
                                        val width = dimensions?.groupValues?.getOrNull(1)?.toIntOrNull()
                                        val height = dimensions?.groupValues?.getOrNull(2)?.toIntOrNull()
                                        if (width != null && height != null && width > 0 && height > 0) {
                                            onDimensionsDetected(width, height)
                                        }
                                        return true
                                    }
                                }
                                webViewClient = object : WebViewClient() {
                                    override fun onPageFinished(view: WebView?, loadedUrl: String?) {
                                        pageReady = true
                                        view?.evaluateJavascript(videoDimensionDetectionScript, null)
                                    }
                                    override fun onReceivedError(
                                        view: WebView?,
                                        request: android.webkit.WebResourceRequest?,
                                        error: android.webkit.WebResourceError?
                                    ) {
                                        if (request?.isForMainFrame == true) pageFailed = true
                                    }
                                }
                                reviewWebView = this
                                if (mediaMimeType(url) != null) {
                                    val escapedUrl = url.replace("&", "&amp;").replace("\"", "&quot;")
                                    val previewHtml = """
                                        <!doctype html>
                                        <html><head><meta name="viewport" content="width=device-width, initial-scale=1">
                                        <style>html,body,video{width:100%;height:100%;margin:0;background:#000}video{object-fit:contain}</style>
                                        </head><body>
                                        <video id="linktube-review-video" src="$escapedUrl" controls autoplay playsinline preload="auto"></video>
                                        <script>
                                          var v=document.getElementById('linktube-review-video');
                                          function report(){if(v.videoWidth>0&&v.videoHeight>0){console.info('LINKTUBE_VIDEO_DIMENSIONS:'+v.videoWidth+'x'+v.videoHeight);}}
                                          v.addEventListener('loadedmetadata',report);
                                          v.addEventListener('canplay',report);
                                          report();
                                        </script></body></html>
                                    """.trimIndent()
                                    loadDataWithBaseURL("https://linktube.local/", previewHtml, "text/html", "UTF-8", null)
                                } else {
                                    loadUrl(url)
                                }
                            }
                        }
                    )
                }
                Column(modifier = Modifier.padding(13.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Playback checked", color = CreateInk, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                        Text("$verifiedSeconds / 30 sec", color = CreateBlue, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                    }
                    Box(
                        modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape).background(Color(0xFFE5E7EB))
                    ) {
                        Box(
                            modifier = Modifier.fillMaxWidth(verifiedSeconds / 30f).fillMaxHeight()
                                .background(Brush.horizontalGradient(listOf(CreateRed, CreateBlue)))
                        )
                    }
                    Text(
                        when {
                            !online -> "Connect to the internet to review this video."
                            pageFailed -> "This platform did not allow the preview to load in the embedded player."
                            verifiedSeconds >= 30 -> "Video playback was detected for 30 seconds."
                            playbackDetected -> "Keep the video playing. Only active video playback counts."
                            else -> "Tap play in the website above. Paused time does not count."
                        },
                        color = if (verifiedSeconds >= 30) Color(0xFF15803D) else CreateMuted,
                        fontSize = 11.sp
                    )
                    Button(
                        onClick = onDismiss,
                        enabled = verifiedSeconds >= 30,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = CreateBlue)
                    ) {
                        Text(if (verifiedSeconds >= 30) "Verification complete" else "Continue watching")
                    }
                }
            }
        }
    }
}
