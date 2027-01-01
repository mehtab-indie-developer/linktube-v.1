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
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.launch
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import java.util.UUID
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
import coil.compose.AsyncImage
import kotlinx.coroutines.delay
import org.json.JSONArray
import org.json.JSONObject
import java.net.URI
import java.time.LocalDate
import java.time.ZoneId

internal val LINKTUBE_VIDEO_CATEGORIES = listOf(
    "Gaming", "Music", "Live", "Action", "Education", "Animals", "Technology",
    "Entertainment", "Sports", "News", "Comedy", "Lifestyle", "Travel", "Science", "Other"
)

internal val LINKTUBE_SHORT_CATEGORIES = listOf(
    "Comedy", "Dance", "Gaming", "Music", "Education", "Fitness", "Food",
    "Sports", "Travel", "Lifestyle", "Technology", "DIY", "Other"
)

private val CreateRed = Color(0xFFED102B)
private val CreateBlue = Color(0xFF075CE5)
private val CreateInk get() = LinkTubeAppTheme.text
private val CreateMuted get() = LinkTubeAppTheme.mutedText
private val CreateBackground get() = LinkTubeAppTheme.background

private fun youtubeSourceIdForType(rawUrl: String, contentType: String): String? {
    val normalized = normalizeWebAddress(rawUrl) ?: return null
    val uri = runCatching { URI(normalized) }.getOrNull() ?: return null
    if (!uri.scheme.equals("https", ignoreCase = true)) return null
    val host = uri.host?.lowercase()?.removePrefix("www.") ?: return null
    val segments = uri.path.orEmpty().split('/').filter { it.isNotBlank() }
    val youtubeHosts = setOf("youtube.com", "m.youtube.com")
    if (host !in youtubeHosts && host != "youtu.be") return null

    val watchId = uri.rawQuery.orEmpty().split('&')
        .firstOrNull { it.startsWith("v=") }?.substringAfter('=')
    val candidate = when {
        contentType == "Video" && host == "youtu.be" -> segments.firstOrNull()
        contentType == "Video" && host in youtubeHosts && segments.firstOrNull() == "watch" -> watchId
        contentType != "Video" && host in youtubeHosts && segments.firstOrNull() == "shorts" -> segments.getOrNull(1)
        else -> null
    }
    return candidate?.takeIf { it.matches(Regex("[A-Za-z0-9_-]{11}")) }
}

private fun descriptionWordCount(value: String): Int =
    value.trim().split(Regex("\\s+")).count { it.isNotBlank() }

private fun youtubeThumbnailUrl(rawUrl: String): String? {
    val normalized = normalizeWebAddress(rawUrl) ?: return null
    val uri = runCatching { URI(normalized) }.getOrNull() ?: return null
    if (!uri.scheme.equals("https", ignoreCase = true)) return null
    val host = uri.host?.lowercase()?.removePrefix("www.") ?: return null
    val segments = uri.path.orEmpty().split('/').filter { it.isNotBlank() }
    val videoId = when {
        host == "youtu.be" -> segments.firstOrNull()
        host == "youtube.com" || host.endsWith(".youtube.com") -> {
            val queryId = uri.rawQuery.orEmpty()
                .split('&')
                .firstOrNull { it.startsWith("v=") }
                ?.substringAfter('=')
            queryId ?: run {
                val marker = segments.indexOfFirst { it in setOf("shorts", "embed", "live") }
                if (marker >= 0) segments.getOrNull(marker + 1) else null
            }
        }
        else -> null
    }
    return videoId
        ?.takeIf { it.matches(Regex("[A-Za-z0-9_-]{11}")) }
        ?.let { "https://img.youtube.com/vi/$it/hqdefault.jpg" }
}

@Composable
internal fun LinkTubeCreateScreen(
    online: Boolean,
    client: SupabaseClient,
    creatorId: String?,
    creatorChannelName: String,
    creatorAvatarUrl: String,
    onBack: () -> Unit,
    onPublished: () -> Unit
) {
    val context = LocalContext.current
    val clipboardPrefs = remember {
        context.getSharedPreferences("linktube_create_clipboard", Context.MODE_PRIVATE)
    }
    val uploadPrefs = remember {
        context.getSharedPreferences("linktube_creator_uploads", Context.MODE_PRIVATE)
    }

    // Use the live Supabase-authenticated user passed by MainActivity, not a stale local flag.
    val isLoggedIn = !creatorId.isNullOrBlank()
    val channelName = creatorChannelName
    val avatarUrl = creatorAvatarUrl
    var contentType by remember { mutableStateOf("Video") }
    val sourcePlatform = if (contentType == "Video") "YouTube" else "YouTube Shorts"
    var sourceUrl by remember { mutableStateOf("") }
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var videoCategory by remember { mutableStateOf("") }
    var otherCategoryName by remember { mutableStateOf("") }
    val categoryToPublish = if (videoCategory == "Other") otherCategoryName.trim() else videoCategory
    var guidelinesAccepted by remember { mutableStateOf(false) }
    var playbackVerified by remember { mutableStateOf(false) }
    var previewOpen by remember { mutableStateOf(false) }
    var clipboardOpen by remember { mutableStateOf(false) }
    var validationMessage by remember { mutableStateOf("") }
    var successMessage by remember { mutableStateOf("") }
    var isUploading by remember { mutableStateOf(false) }
    val uploadScope = rememberCoroutineScope()

    var videoUploadsToday by remember { mutableIntStateOf(0) }
    var shortUploadsToday by remember { mutableIntStateOf(0) }
    var usageLoading by remember { mutableStateOf(true) }
    var usageLoaded by remember { mutableStateOf(false) }
    var usageError by remember { mutableStateOf("") }

    suspend fun refreshDailyUsage() {
        val ownerId = creatorId?.takeIf { it.isNotBlank() }
        if (ownerId == null) {
            usageLoading = false
            usageLoaded = false
            videoUploadsToday = 0
            shortUploadsToday = 0
            return
        }

        usageLoading = true
        usageError = ""
        try {
            val indiaDate = LocalDate.now(ZoneId.of("Asia/Kolkata")).toString()
            val usageRow = client.from("creator_daily_upload_usage").select {
                filter {
                    eq("creator_id", ownerId)
                    eq("usage_date", indiaDate)
                }
            }.decodeList<JsonObject>().firstOrNull()

            videoUploadsToday = usageRow?.get("video_count")?.jsonPrimitive?.intOrNull ?: 0
            shortUploadsToday = usageRow?.get("short_count")?.jsonPrimitive?.intOrNull ?: 0
            usageLoaded = true
        } catch (error: Exception) {
            usageLoaded = false
            usageError = error.message?.take(180)
                ?: "Could not load your daily upload allowance."
        } finally {
            usageLoading = false
        }
    }

    LaunchedEffect(creatorId) {
        refreshDailyUsage()
    }

    val contentTypeLabel = if (contentType == "Video") "Video" else "Short"
    val reviewDurationSeconds = if (contentType == "Video") 30 else 15
    val categoriesForType = if (contentType == "Video") LINKTUBE_VIDEO_CATEGORIES else LINKTUBE_SHORT_CATEGORIES
    val selectedDailyUsage = if (contentType == "Video") videoUploadsToday else shortUploadsToday
    val selectedDailyLimit = if (contentType == "Video") 5 else 10
    val dailyLimitReached = usageLoaded && selectedDailyUsage >= selectedDailyLimit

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

    fun pasteSystemClipboard() {
        val manager = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val pasted = runCatching {
            manager.primaryClip?.takeIf { it.itemCount > 0 }?.getItemAt(0)?.coerceToText(context)?.toString()
        }.getOrNull()?.trim().orEmpty()
        if (pasted.isBlank()) {
            validationMessage = "The device clipboard is empty."
            return
        }
        saveClipboardItem(pasted)
        sourceUrl = pasted
        validationMessage = ""
    }

    fun useClipboardItem(value: String) {
        sourceUrl = value
        clipboardOpen = false
        validationMessage = ""
    }

    fun persistSubmission(contentCode: String) {
        val saved = runCatching {
            JSONArray(uploadPrefs.getString("items", "[]") ?: "[]")
        }.getOrElse { JSONArray() }
        saved.put(
            JSONObject()
                .put("id", contentCode)
                .put("content_code", contentCode)
                .put("type", contentType)
                .put("title", title.trim())
                .put("category", categoryToPublish)
                .put("description", description.trim())
                .put("source_platform", sourcePlatform)
                .put("source_url", sourceUrl.trim())
                .put("media_url", sourceUrl.trim())
                .put("thumbnail_url", youtubeThumbnailUrl(sourceUrl))
                .put("featured_platform", sourcePlatform)
                .put("featured_url", sourceUrl.trim())
                .put("show_follow_links", true)
                .put("created_at", System.currentTimeMillis())
                .put("status", "published")
        )
        uploadPrefs.edit().putString("items", saved.toString()).apply()
    }

    fun changeContentType(newType: String) {
        if (newType == contentType) return
        contentType = newType
        videoCategory = ""
        otherCategoryName = ""
        sourceUrl = ""
        playbackVerified = false
        previewOpen = false
        validationMessage = ""
        successMessage = ""
    }

    val sourceValid = youtubeSourceIdForType(sourceUrl, contentType) != null
    val descriptionWords = descriptionWordCount(description)
    BackHandler(enabled = true, onBack = {
        if (contentType == "Meme") changeContentType("Video") else onBack()
    })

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
            visible = entered && contentType != "Meme",
            modifier = Modifier.fillMaxSize(),
            enter = fadeIn(tween(220)) + slideInHorizontally(initialOffsetX = { it / 18 }, animationSpec = tween(280))
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                CreateTopBar(
                    onBack = onBack,
                    onClipboard = { clipboardOpen = true }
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
                        DailyUploadUsageCard(
                            isLoggedIn = isLoggedIn,
                            videoCount = videoUploadsToday,
                            shortCount = shortUploadsToday,
                            loading = usageLoading,
                            loaded = usageLoaded,
                            error = usageError,
                            onRetry = { uploadScope.launch { refreshDailyUsage() } }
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
                        CreateSectionCard(number = "01", heading = "Content details") {
                            OutlinedTextField(
                                value = title,
                                onValueChange = { title = it; validationMessage = "" },
                                modifier = Modifier.fillMaxWidth(),
                                label = { Text("Title") },
                                placeholder = { Text("Give your content a clear title") },
                                singleLine = true,
                                shape = RoundedCornerShape(13.dp)
                            )
                            Spacer(Modifier.height(9.dp))
                            Text(
                                if (contentType == "Video") "Video category" else "Short category",
                                color = CreateInk,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(7.dp)
                            ) {
                                categoriesForType.forEach { category ->
                                    FilterChip(
                                        selected = videoCategory == category,
                                        onClick = {
                                            videoCategory = category
                                            validationMessage = ""
                                        },
                                        label = { Text(category, fontSize = 11.sp) }
                                    )
                                }
                            }
                            if (videoCategory == "Other") {
                                Spacer(Modifier.height(8.dp))
                                OutlinedTextField(
                                    value = otherCategoryName,
                                    onValueChange = { value ->
                                        if (value.length <= 48) {
                                            otherCategoryName = value
                                            validationMessage = ""
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    label = { Text("Write your category") },
                                    placeholder = { Text("e.g. Gardening, Cars, Reviews") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(13.dp)
                                )
                                Text(
                                    "Enter a custom category (up to 48 characters).",
                                    color = CreateMuted,
                                    fontSize = 11.sp
                                )
                            }
                            Spacer(Modifier.height(9.dp))
                            OutlinedTextField(
                                value = description,
                                onValueChange = { next ->
                                    if (descriptionWordCount(next) <= 50) {
                                        description = next
                                        validationMessage = ""
                                    } else {
                                        validationMessage = "Description can contain no more than 50 words."
                                    }
                                },
                                modifier = Modifier.fillMaxWidth(),
                                label = { Text("Description") },
                                placeholder = { Text("Write a short description (maximum 50 words)") },
                                minLines = 4,
                                maxLines = 7,
                                shape = RoundedCornerShape(13.dp)
                            )
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                Text(
                                    "$descriptionWords / 50 words",
                                    color = if (descriptionWords >= 50) CreateRed else CreateMuted,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                    item {
                        CreateSectionCard(
                            number = "02",
                            heading = if (contentType == "Video") "YouTube video link" else "YouTube Short link"
                        ) {
                            LinkInput(
                                label = if (contentType == "Video") "Regular YouTube video URL" else "YouTube Shorts URL",
                                value = sourceUrl,
                                placeholder = if (contentType == "Video") "https://youtube.com/watch?v=..." else "https://youtube.com/shorts/...",
                                onValueChange = {
                                    sourceUrl = it
                                    playbackVerified = false
                                    validationMessage = ""
                                },
                                onPaste = { pasteSystemClipboard() },
                                onHistory = { clipboardOpen = true }
                            )
                            Text(
                                if (contentType == "Video") {
                                    "Regular YouTube watch links and youtu.be links only. Shorts links are rejected in Video mode."
                                } else {
                                    "YouTube /shorts/ links only. Regular watch links are rejected in Short mode."
                                },
                                color = CreateMuted,
                                fontSize = 11.sp
                            )
                        }
                    }
                    item {
                        CreateSectionCard(number = "03", heading = "Review & publish") {
                            Text(
                                "Open the selected YouTube $contentTypeLabel and play it for $reviewDurationSeconds seconds. LinkTube checks actual HTML5 playback where the embedded player exposes its state.",
                                color = CreateMuted,
                                fontSize = 12.sp
                            )
                            Button(
                                onClick = {
                                    playbackVerified = false
                                    previewOpen = true
                                },
                                modifier = Modifier.fillMaxWidth(),
                                enabled = sourceValid,
                                colors = ButtonDefaults.buttonColors(containerColor = CreateBlue),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Filled.PlayArrow, null)
                                Spacer(Modifier.width(6.dp))
                                Text("View $reviewDurationSeconds-second preview")
                            }
                            AnimatedVisibility(
                                visible = playbackVerified,
                                enter = fadeIn(tween(180)) + scaleIn(initialScale = 0.96f)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.CheckCircle, null, tint = Color(0xFF15803D))
                                    Spacer(Modifier.width(6.dp))
                                    Text("$reviewDurationSeconds seconds of $contentTypeLabel playback checked", color = Color(0xFF15803D), fontSize = 12.sp, fontWeight = FontWeight.Bold)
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
                        if (!isLoggedIn) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color(0xFFFFF1F2),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    "Sign in to publish. Your channel name and avatar are loaded from your creator account.",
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
                                when {
                                    !isLoggedIn || creatorId.isNullOrBlank() -> {
                                        validationMessage = "Sign in to your LinkTube account before publishing."
                                    }
                                    !online -> {
                                        validationMessage = "Connect to the internet, then try publishing again."
                                    }
                                    !usageLoaded || usageLoading -> {
                                        validationMessage = "Your daily upload allowance is still loading. Please retry."
                                    }
                                    dailyLimitReached -> {
                                        validationMessage = "Daily $contentTypeLabel limit reached ($selectedDailyLimit per India calendar day). Try again after midnight IST."
                                    }
                                    title.isBlank() -> {
                                        validationMessage = "Add a title before publishing."
                                    }
                                    title.trim().length > 180 -> {
                                        validationMessage = "Title must be 180 characters or fewer."
                                    }
                                    videoCategory.isBlank() -> {
                                        validationMessage = "Choose a video category before publishing."
                                    }
                                    videoCategory == "Other" && categoryToPublish.isBlank() -> {
                                        validationMessage = "Write a category name after choosing Other."
                                    }
                                    descriptionWordCount(description) > 50 -> {
                                        validationMessage = "Description can contain no more than 50 words."
                                    }
                                    !sourceValid -> {
                                        validationMessage = if (contentType == "Video") {
                                            "Enter a valid regular YouTube video link. Shorts links are not accepted here."
                                        } else {
                                            "Enter a valid YouTube Shorts link. Regular video links are not accepted here."
                                        }
                                    }
                                    !playbackVerified -> {
                                        validationMessage = "Complete the $reviewDurationSeconds-second $contentTypeLabel review first."
                                    }
                                    !guidelinesAccepted -> {
                                        validationMessage = "Accept the creator guidelines before creating."
                                    }
                                    else -> {
                                        validationMessage = ""
                                        successMessage = ""
                                        isUploading = true
                                        val ownerId = creatorId.orEmpty()
                                        uploadScope.launch {
                                            try {
                                                val contentCode = "LT-" + UUID.randomUUID()
                                                    .toString()
                                                    .replace("-", "")
                                                    .uppercase()
                                                val payload = buildJsonObject {
                                                    put("creator_id", JsonPrimitive(ownerId))
                                                    put("content_code", JsonPrimitive(contentCode))
                                                    put("content_type", JsonPrimitive(if (contentType == "Video") "video" else "shot"))
                                                    put("title", JsonPrimitive(title.trim()))
                                                    put("category", JsonPrimitive(categoryToPublish))
                                                    put("description", JsonPrimitive(description.trim()))
                                                    put("source_platform", JsonPrimitive(sourcePlatform))
                                                    put("source_url", JsonPrimitive(sourceUrl.trim()))
                                                    put("media_url", JsonPrimitive(sourceUrl.trim()))
                                                    youtubeThumbnailUrl(sourceUrl)?.let { thumbnail ->
                                                        put("thumbnail_url", JsonPrimitive(thumbnail))
                                                    }
                                                    put("featured_platform", JsonPrimitive(sourcePlatform))
                                                    put("featured_url", JsonPrimitive(sourceUrl.trim()))
                                                    put("show_follow_links", JsonPrimitive(true))
                                                    put("visibility", JsonPrimitive("public"))
                                                }
                                                client.from("creator_content").insert(payload)
                                                persistSubmission(contentCode)
                                                refreshDailyUsage()
                                                successMessage = "Published successfully! Your $contentTypeLabel is saved to LinkTube."
                                                onPublished()
                                            } catch (error: Exception) {
                                                validationMessage = error.message?.take(260)
                                                    ?: "Upload failed. Please check your connection and try again."
                                                runCatching { refreshDailyUsage() }
                                            } finally {
                                                isUploading = false
                                            }
                                        }
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth().height(52.dp),
                            enabled = !isUploading && usageLoaded && !usageLoading && !dailyLimitReached &&
                                title.isNotBlank() && videoCategory.isNotBlank() &&
                                (videoCategory != "Other" || categoryToPublish.isNotBlank()) &&
                                descriptionWordCount(description) <= 50 && sourceValid && playbackVerified &&
                                guidelinesAccepted && isLoggedIn,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CreateRed,
                                disabledContainerColor = Color(0xFFCBD5E1)
                            )
                        ) {
                            Icon(Icons.Filled.CloudUpload, null)
                            Spacer(Modifier.width(8.dp))
                            Text(if (isUploading) "Publishing…" else "Publish $contentTypeLabel", fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = entered && contentType == "Meme",
            modifier = Modifier.fillMaxSize(),
            enter = fadeIn(tween(220)) + slideInHorizontally(initialOffsetX = { it / 18 }, animationSpec = tween(280))
        ) {
            LinkTubeMemeUploadScreen(
                online = online,
                client = client,
                creatorId = creatorId,
                onBack = { changeContentType("Video") },
                onPublished = onPublished
            )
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
            url = sourceUrl,
            online = online,
            contentTypeLabel = contentTypeLabel,
            requiredSeconds = reviewDurationSeconds,
            onVerified = { playbackVerified = true },
            onDismiss = { previewOpen = false }
        )
    }
}

@Composable
private fun CreateTopBar(onBack: () -> Unit, onClipboard: () -> Unit) {
    Surface(color = LinkTubeAppTheme.surface, shadowElevation = 2.dp) {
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
private fun DailyUploadUsageCard(
    isLoggedIn: Boolean,
    videoCount: Int,
    shortCount: Int,
    loading: Boolean,
    loaded: Boolean,
    error: String,
    onRetry: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = LinkTubeAppTheme.surface),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(1.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(13.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "Your daily upload usage",
                        color = CreateInk,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        "Free allowance · Resets at midnight IST",
                        color = CreateMuted,
                        fontSize = 10.sp
                    )
                }
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color(0xFFEAF0FF)
                ) {
                    Text(
                        "FREE",
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        color = CreateBlue,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }

            when {
                !isLoggedIn -> Text(
                    "Sign in to load your private daily upload counts.",
                    color = CreateMuted,
                    fontSize = 12.sp
                )
                loading -> Text(
                    "Loading your Supabase usage…",
                    color = CreateMuted,
                    fontSize = 12.sp
                )
                !loaded -> {
                    Text(
                        error.ifBlank { "Your daily upload usage could not be loaded." },
                        color = CreateRed,
                        fontSize = 12.sp
                    )
                    Button(
                        onClick = onRetry,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = CreateBlue),
                        shape = RoundedCornerShape(11.dp)
                    ) {
                        Text("Retry usage check")
                    }
                }
                else -> {
                    Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                        DailyUploadUsageTile(
                            modifier = Modifier.weight(1f),
                            label = "Videos",
                            used = videoCount,
                            limit = 5
                        )
                        DailyUploadUsageTile(
                            modifier = Modifier.weight(1f),
                            label = "Shorts",
                            used = shortCount,
                            limit = 10
                        )
                    }
                    Text(
                        "These counts belong only to your signed-in account. A slot is used after a successful publish.",
                        color = CreateMuted,
                        fontSize = 10.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun DailyUploadUsageTile(
    modifier: Modifier = Modifier,
    label: String,
    used: Int,
    limit: Int
) {
    val safeUsed = used.coerceAtLeast(0)
    val progress = (safeUsed.toFloat() / limit.toFloat()).coerceIn(0f, 1f)
    val reached = safeUsed >= limit
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = CreateBackground)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(11.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Text(label, color = CreateInk, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Text(
                "$safeUsed / $limit",
                color = if (reached) CreateRed else CreateInk,
                fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color(0xFFE2E8F0))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progress)
                        .fillMaxHeight()
                        .background(if (reached) CreateRed else Color(0xFF16A34A))
                )
            }
            Text(
                if (reached) "Daily limit reached" else (limit - safeUsed).toString() + " remaining today",
                color = if (reached) CreateRed else CreateMuted,
                fontSize = 10.sp
            )
        }
    }
}

@Composable
private fun CreatorAccountCard(isLoggedIn: Boolean, channelName: String, avatarUrl: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = LinkTubeAppTheme.surface),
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
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf("Video", "Shot (Reel)", "Meme").forEach { type ->
            val chosen = selected == type
            Surface(
                modifier = Modifier.weight(1f).clickable { onSelect(type) },
                shape = RoundedCornerShape(14.dp),
                color = if (chosen) LinkTubeAppTheme.selectedSurface else LinkTubeAppTheme.surface,
                border = androidx.compose.foundation.BorderStroke(
                    if (chosen) 1.5.dp else 1.dp,
                    if (chosen) CreateBlue else Color(0xFFE1E6EF)
                )
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 13.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        when (type) {
                            "Video" -> Icons.Filled.VideoLibrary
                            "Shot (Reel)" -> Icons.Filled.PlayArrow
                            else -> Icons.Filled.Image
                        },
                        contentDescription = null,
                        tint = if (chosen) CreateBlue else CreateMuted,
                        modifier = Modifier.size(25.dp)
                    )
                    Spacer(Modifier.height(5.dp))
                    Text(
                        when (type) {
                            "Video" -> "Video"
                            "Shot (Reel)" -> "Short"
                            else -> "Meme"
                        },
                        color = if (chosen) CreateBlue else CreateInk,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                    Text(
                        when (type) {
                            "Video" -> "YouTube link"
                            "Shot (Reel)" -> "Shorts link"
                            else -> "Image upload"
                        },
                        color = CreateMuted,
                        fontSize = 9.sp,
                        maxLines = 1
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
        colors = CardDefaults.cardColors(containerColor = LinkTubeAppTheme.surface),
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

@Composable
private fun VideoReviewDialog(
    url: String,
    online: Boolean,
    contentTypeLabel: String,
    requiredSeconds: Int,
    onVerified: () -> Unit,
    onDismiss: () -> Unit
) {
    var reviewWebView by remember { mutableStateOf<WebView?>(null) }
    var pageReady by remember { mutableStateOf(false) }
    var verifiedSeconds by remember { mutableStateOf(0) }
    var playbackDetected by remember { mutableStateOf(false) }
    var pageFailed by remember { mutableStateOf(false) }

    LaunchedEffect(reviewWebView, pageReady, online, requiredSeconds) {
        val view = reviewWebView
        if (view != null && pageReady && online && verifiedSeconds < requiredSeconds) {
            while (verifiedSeconds < requiredSeconds && !pageFailed) {
                delay(1000)
                view.evaluateJavascript(
                    "(function(){var v=document.querySelector('video');if(!v||v.paused||v.readyState<2)return false;var t=v.currentTime;var p=window.__linktubePreviousVideoTime;window.__linktubePreviousVideoTime=t;return typeof p==='number'&&Math.abs(t-p)>0.05;})()"
                ) { result ->
                    if (result == "true") {
                        playbackDetected = true
                        verifiedSeconds = (verifiedSeconds + 1).coerceAtMost(requiredSeconds)
                        if (verifiedSeconds >= requiredSeconds) onVerified()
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
                        Text("Review your $contentTypeLabel", color = CreateInk, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                        Text("$requiredSeconds seconds of active playback required", color = CreateMuted, fontSize = 10.sp)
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
                                CookieManager.getInstance().setAcceptCookie(true)
                                CookieManager.getInstance().setAcceptThirdPartyCookies(this, true)
                                webChromeClient = WebChromeClient()
                                webViewClient = object : WebViewClient() {
                                    override fun onPageFinished(view: WebView?, loadedUrl: String?) {
                                        pageReady = true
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
                                loadUrl(url)
                            }
                        }
                    )
                }
                Column(modifier = Modifier.padding(13.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Playback checked", color = CreateInk, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                        Text("$verifiedSeconds / $requiredSeconds sec", color = CreateBlue, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                    }
                    Box(
                        modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape).background(Color(0xFFE5E7EB))
                    ) {
                        Box(
                            modifier = Modifier.fillMaxWidth(verifiedSeconds.toFloat() / requiredSeconds.toFloat()).fillMaxHeight()
                                .background(Brush.horizontalGradient(listOf(CreateRed, CreateBlue)))
                        )
                    }
                    Text(
                        when {
                            !online -> "Connect to the internet to review this $contentTypeLabel."
                            pageFailed -> "This platform did not allow the preview to load in the embedded player."
                            verifiedSeconds >= requiredSeconds -> "$contentTypeLabel playback was detected for $requiredSeconds seconds."
                            playbackDetected -> "Keep the video playing. Only active video playback counts."
                            else -> "Tap play in the website above. Paused time does not count."
                        },
                        color = if (verifiedSeconds >= requiredSeconds) Color(0xFF15803D) else CreateMuted,
                        fontSize = 11.sp
                    )
                    Button(
                        onClick = onDismiss,
                        enabled = verifiedSeconds >= requiredSeconds,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = CreateBlue)
                    ) {
                        Text(if (verifiedSeconds >= requiredSeconds) "Verification complete" else "Continue watching")
                    }
                }
            }
        }
    }
}
