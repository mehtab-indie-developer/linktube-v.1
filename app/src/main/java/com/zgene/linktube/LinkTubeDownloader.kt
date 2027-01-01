package com.zgene.linktube

import android.app.Activity
import android.app.DownloadManager
import android.content.ClipboardManager
import android.content.Context
import android.content.ContextWrapper
import android.net.Uri
import android.os.Environment
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale

private data class LinkTubeMediaCandidate(
    val url: String,
    val width: Int = 0,
    val height: Int = 0,
    val mimeType: String = "",
    val referrer: String? = null,
    val displayName: String? = null,
    val requestHeaders: Map<String, String> = emptyMap()
) {
    val qualityLabel: String
        get() = if (width > 0 && height > 0) "${height}p  ·  ${width}×${height}" else "Original source"
}

private data class LinkTubeDownloadSnapshot(
    val status: Int,
    val downloadedBytes: Long,
    val totalBytes: Long,
    val reason: Int
)

private sealed interface LinkTubeRemoteResolveResult {
    data class Ready(val media: List<LinkTubeMediaCandidate>) : LinkTubeRemoteResolveResult
    data class Failed(val message: String) : LinkTubeRemoteResolveResult
}

// Default Cobalt-compatible instance used by the BlackHole-style resolver flow.
private const val DEFAULT_LINKTUBE_RESOLVER_URL = "https://api.cobalt.liubquanti.click/"

private fun resolveLinkTubeRemote(
    sourceUrl: String,
    resolverUrl: String
): LinkTubeRemoteResolveResult {
    val endpoint = normalizeLinkTubeMediaUrl(resolverUrl)
        ?: return LinkTubeRemoteResolveResult.Failed("Enter a valid HTTPS resolver address.")
    if (!endpoint.startsWith("https://", ignoreCase = true)) {
        return LinkTubeRemoteResolveResult.Failed("The resolver must use HTTPS.")
    }

    val connection = runCatching {
        (URL(if (endpoint.endsWith("/")) endpoint else endpoint + "/").openConnection() as HttpURLConnection)
    }.getOrElse {
        return LinkTubeRemoteResolveResult.Failed("Could not open the remote resolver.")
    }

    return try {
        connection.requestMethod = "POST"
        connection.connectTimeout = 30_000
        connection.readTimeout = 60_000
        connection.doOutput = true
        connection.setRequestProperty("Accept", "application/json")
        connection.setRequestProperty("Content-Type", "application/json")
        connection.setRequestProperty("User-Agent", "LinkTube-Android/1.0")

        // Keep the request compatible with BlackHole's minimal Cobalt request:
        // only the source URL and desired quality. Do not force proxy/local-processing.
        val requestBody = org.json.JSONObject()
            .put("url", sourceUrl)
            .put("videoQuality", "max")
            .toString()
            .toByteArray(Charsets.UTF_8)
        connection.setFixedLengthStreamingMode(requestBody.size)

        connection.outputStream.use { it.write(requestBody) }
        val responseCode = connection.responseCode
        val responseText = (if (responseCode in 200..299) connection.inputStream else connection.errorStream)
            ?.bufferedReader()
            ?.use { it.readText() }
            .orEmpty()

        if (responseCode !in 200..299) {
            val errorObject = runCatching {
                org.json.JSONObject(responseText).optJSONObject("error")
            }.getOrNull()
            val errorCode = errorObject?.optString("code").orEmpty()
            val service = errorObject?.optJSONObject("context")?.optString("service").orEmpty()
            val isYouTubeSource = isYouTubePageUrl(sourceUrl)
            val youtubeSessionProblem = isYouTubeSource && (
                service.equals("youtube", ignoreCase = true) ||
                    errorCode.contains("youtube", ignoreCase = true) ||
                    errorCode.contains("session", ignoreCase = true) ||
                    errorCode.contains("cookie", ignoreCase = true) ||
                    errorCode.contains("token", ignoreCase = true) ||
                    errorCode.contains("login", ignoreCase = true)
                )

            val message = when {
                errorCode.startsWith("api.auth", ignoreCase = true) ->
                    "The remote resolver requires its API key or an authorization session."
                youtubeSessionProblem ->
                    "This remote resolver cannot access this YouTube video. Its server needs valid YouTube session cookies/tokens; changing the Android downloader cannot fix that server-side requirement."
                responseCode == 401 || responseCode == 403 ->
                    "The remote resolver refused access (HTTP " + responseCode + "). It may require an API key or verification."
                responseCode == 404 ->
                    "The remote resolver endpoint was not found (HTTP 404). Check the saved API URL."
                responseCode == 429 ->
                    "The remote resolver is rate-limited. Try again later."
                errorCode.isNotBlank() ->
                    "The remote resolver returned HTTP " + responseCode + " (" + errorCode + ")."
                else ->
                    "The remote resolver returned HTTP " + responseCode + "."
            }
            return LinkTubeRemoteResolveResult.Failed(message)
        }

        val json = runCatching { org.json.JSONObject(responseText) }.getOrNull()
            ?: return LinkTubeRemoteResolveResult.Failed("The resolver returned an unreadable response.")

        when (json.optString("status")) {
            "tunnel", "redirect" -> {
                val mediaUrl = normalizeLinkTubeMediaUrl(json.optString("url"))
                    ?: return LinkTubeRemoteResolveResult.Failed("The resolver did not return a valid media URL.")
                val fileName = safeLinkTubeFileName(json.optString("filename"), "linktube_video.mp4")
                LinkTubeRemoteResolveResult.Ready(
                    listOf(
                        LinkTubeMediaCandidate(
                            url = mediaUrl,
                            mimeType = mimeTypeForLinkTubeFile(fileName),
                            displayName = fileName,
                            requestHeaders = mapOf(
                                "User-Agent" to "LinkTube-Android/1.0"
                            )
                        )
                    )
                )
            }
            "picker" -> {
                val picker = json.optJSONArray("picker")
                    ?: return LinkTubeRemoteResolveResult.Failed("The resolver returned no downloadable options.")
                val media = buildList {
                    for (index in 0 until picker.length()) {
                        val item = picker.optJSONObject(index) ?: continue
                        if (item.optString("type") != "video") continue
                        val mediaUrl = normalizeLinkTubeMediaUrl(item.optString("url")) ?: continue
                        val fallbackName = "linktube_video_" + (index + 1) + ".mp4"
                        val fileName = safeLinkTubeFileName(
                            android.net.Uri.parse(mediaUrl).lastPathSegment.orEmpty(),
                            fallbackName
                        )
                        add(
                            LinkTubeMediaCandidate(
                                url = mediaUrl,
                                mimeType = mimeTypeForLinkTubeFile(fileName),
                                displayName = fileName,
                                requestHeaders = mapOf(
                                    "User-Agent" to "LinkTube-Android/1.0"
                                )
                            )
                        )
                    }
                }
                if (media.isEmpty()) LinkTubeRemoteResolveResult.Failed("The resolver returned no video options.")
                else LinkTubeRemoteResolveResult.Ready(media)
            }
            "local-processing" ->
                LinkTubeRemoteResolveResult.Failed("This result requires local media processing, which is not enabled.")
            "error" -> {
                val errorObject = json.optJSONObject("error")
                val code = errorObject?.optString("code").orEmpty()
                val service = errorObject?.optJSONObject("context")?.optString("service").orEmpty()
                val isYouTubeSource = isYouTubePageUrl(sourceUrl)
                val message = when {
                    code.startsWith("api.auth", ignoreCase = true) ->
                        "The remote resolver requires an API key or authorization session."
                    isYouTubeSource && (
                        service.equals("youtube", ignoreCase = true) ||
                            code.contains("youtube", ignoreCase = true) ||
                            code.contains("session", ignoreCase = true) ||
                            code.contains("cookie", ignoreCase = true) ||
                            code.contains("token", ignoreCase = true) ||
                            code.contains("login", ignoreCase = true)
                        ) ->
                        "This remote resolver cannot access this YouTube video. Its server needs valid YouTube session cookies/tokens; changing the Android downloader cannot fix that server-side requirement."
                    code.isBlank() ->
                        "The remote resolver could not process this link."
                    else ->
                        "The remote resolver could not process this link (" + code + ")."
                }
                LinkTubeRemoteResolveResult.Failed(message)
            }
            else -> LinkTubeRemoteResolveResult.Failed("The resolver returned an unsupported response.")
        }
    } catch (_: java.net.UnknownHostException) {
        LinkTubeRemoteResolveResult.Failed(
            "The remote resolver host could not be found. Check the API URL or use a reachable resolver instance."
        )
    } catch (_: java.net.SocketTimeoutException) {
        LinkTubeRemoteResolveResult.Failed("The remote resolver timed out. Try again.")
    } catch (error: Exception) {
        LinkTubeRemoteResolveResult.Failed(
            error.message?.take(160) ?: "Could not contact the remote resolver."
        )
    } finally {
        connection.disconnect()
    }
}

private fun safeLinkTubeFileName(raw: String, fallback: String): String {
    val name = raw.substringAfterLast('/').substringAfterLast('\\')
        .replace(Regex("[^A-Za-z0-9._-]"), "_")
        .trim('.', '_')
        .take(100)
    return name.takeIf { it.contains('.') && it.length > 4 } ?: fallback
}

private fun mimeTypeForLinkTubeFile(fileName: String): String =
    when (fileName.substringAfterLast('.', "").lowercase(Locale.ROOT)) {
        "webm" -> "video/webm"
        "mov" -> "video/quicktime"
        "m4v" -> "video/x-m4v"
        "3gp" -> "video/3gpp"
        "mp3" -> "audio/mpeg"
        "m4a" -> "audio/mp4"
        "aac" -> "audio/aac"
        "ogg" -> "audio/ogg"
        "flac" -> "audio/flac"
        else -> "video/mp4"
    }

/**
 * Resolves supported public links through a Cobalt-compatible remote API and
 * downloads the returned media URL. Direct accessible media remains a fallback.
 * It does not decrypt DRM, access private content, or bypass access controls.
 */
@Composable
internal fun LinkTubeDownloaderScreen(onBack: () -> Unit = {}) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val downloaderPreferences = remember(context) {
        context.getSharedPreferences("linktube_downloader", Context.MODE_PRIVATE)
    }

    var resolverApiUrl by remember {
        mutableStateOf(
            downloaderPreferences.getString("resolver_api_url", DEFAULT_LINKTUBE_RESOLVER_URL)
                ?: DEFAULT_LINKTUBE_RESOLVER_URL
        )
    }
    var resolverSettingsVisible by remember { mutableStateOf(false) }
    var address by remember { mutableStateOf("") }
    var pageStatus by remember { mutableStateOf("Paste a video link and tap GET DOWNLOAD.") }
    var working by remember { mutableStateOf(false) }
    var activeDownloadId by remember { mutableStateOf<Long?>(null) }
    val queuedDownloadIds = remember { mutableStateListOf<Long>() }
    var downloadProgress by remember { mutableStateOf(0f) }
    var downloadLabel by remember { mutableStateOf("") }
    var history by remember { mutableStateOf(emptyList<String>()) }
    var quotaLabel by remember { mutableStateOf("Checking daily downloads…") }
    val candidates = remember { mutableStateListOf<LinkTubeMediaCandidate>() }
    var selectedUrl by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        runCatching {
            LinkTubeDownloadCompletionStore.reconcilePending(context)
            LinkTubeDownloadQuotaStore.loadUsage(LinkTubeAuth.client)
        }.onSuccess { usage ->
            quotaLabel = usage.displayLabel
        }.onFailure {
            quotaLabel = "Sign in to use your daily download allowance."
        }
    }

    fun addCandidate(candidate: LinkTubeMediaCandidate) {
        val normalized = normalizeLinkTubeMediaUrl(candidate.url) ?: return
        if (!isDownloadableDirectMedia(normalized, candidate.mimeType, candidate.displayName)) return

        val existingIndex = candidates.indexOfFirst { it.url == normalized }
        if (existingIndex >= 0) {
            val old = candidates[existingIndex]
            candidates[existingIndex] = old.copy(
                width = maxOf(old.width, candidate.width),
                height = maxOf(old.height, candidate.height),
                mimeType = candidate.mimeType.ifBlank { old.mimeType },
                referrer = candidate.referrer ?: old.referrer,
                displayName = candidate.displayName ?: old.displayName,
                requestHeaders = old.requestHeaders + candidate.requestHeaders
            )
        } else {
            candidates.add(candidate.copy(url = normalized))
        }

        if (selectedUrl == null) selectedUrl = normalized
        pageStatus = if (candidates.size > 1) {
            candidates.size.toString() + " downloadable options found. Choose a quality."
        } else {
            "Video is ready. Watch the rewarded ad to unlock the download."
        }
    }

    fun queueDownloadAfterReward(candidate: LinkTubeMediaCandidate) {
        scope.launch {
            var reservationId: String? = null
            try {
                val downloadType = when {
                    candidate.mimeType.startsWith("audio/", ignoreCase = true) -> "audio"
                    address.contains("/shorts/", ignoreCase = true) -> "short"
                    else -> "video"
                }
                val reservation = withContext(Dispatchers.IO) {
                    LinkTubeDownloadQuotaStore.reserve(
                        client = LinkTubeAuth.client,
                        downloadType = downloadType,
                        contentTitle = candidate.displayName ?: candidate.qualityLabel,
                        mimeType = candidate.mimeType
                    )
                }

                if (!reservation.allowed || reservation.reservationId.isNullOrBlank()) {
                    quotaLabel = if (reservation.dailyLimit == null) {
                        "Your download allowance is unavailable."
                    } else {
                        "Downloads today: ${reservation.usedCount + reservation.reservedCount} / ${reservation.dailyLimit}"
                    }
                    pageStatus = if (reservation.dailyLimit == null) {
                        "Your LinkTube download allowance could not be checked. Please try again."
                    } else {
                        "Daily download limit reached (${reservation.usedCount + reservation.reservedCount}/${reservation.dailyLimit}). " +
                            "Your allowance resets at midnight IST."
                    }
                    return@launch
                }

                reservationId = reservation.reservationId
                val id = enqueueLinkTubeDownload(context, candidate) { message ->
                    pageStatus = message
                }
                if (id == null) {
                    withContext(Dispatchers.IO) {
                        LinkTubeDownloadQuotaStore.cancel(LinkTubeAuth.client, reservationId!!)
                    }
                    return@launch
                }

                LinkTubeDownloadCompletionStore.rememberReservation(context, id, reservationId!!)
                queuedDownloadIds.remove(id)
                queuedDownloadIds.add(id)
                activeDownloadId = id
                downloadProgress = 0f
                downloadLabel = candidate.displayName ?: candidate.qualityLabel
                quotaLabel = if (reservation.dailyLimit == null) {
                    "Downloads today: ${reservation.usedCount + reservation.reservedCount} · Unlimited"
                } else {
                    "Downloads today: ${reservation.usedCount + reservation.reservedCount} / ${reservation.dailyLimit} · " +
                        "${reservation.remainingCount ?: 0} left"
                }
                pageStatus = "Reward earned. Download started directly in the background."

                // Covers the rare race where a very small file finishes before the receiver
                // sees its saved reservation mapping.
                LinkTubeDownloadCompletionStore.reconcilePending(context)
            } catch (error: Exception) {
                if (reservationId != null) {
                    withContext(Dispatchers.IO) {
                        runCatching {
                            LinkTubeDownloadQuotaStore.cancel(LinkTubeAuth.client, reservationId!!)
                        }
                    }
                }
                pageStatus = error.message?.take(180) ?: "Could not start this download."
            }
        }
    }

    fun startDownloadWithAd(candidate: LinkTubeMediaCandidate) {
        val hostActivity = context.findLinkTubeActivity()
        if (hostActivity == null) {
            pageStatus = "Could not open the rewarded ad. Return to the app screen and try again."
            return
        }

        pageStatus = "Opening rewarded video ad…"
        val adStarted = LinkTubeAds.showRewardedAndWaitForDismissal(
            activity = hostActivity,
            onCompleted = {
                // The actual file is queued only after Google reports an earned reward.
                queueDownloadAfterReward(candidate)
            },
            onDismissedWithoutReward = {
                pageStatus = "No reward was earned. Complete the rewarded ad to unlock this download."
            }
        )

        if (!adStarted) {
            pageStatus = "Rewarded ad is not ready yet. Wait for it to load, then tap again."
        }
    }

    fun checkLink(rawValue: String) {
        val normalized = normalizeLinkTubeMediaUrl(rawValue)
        if (normalized == null) {
            pageStatus = "Enter a valid public HTTP or HTTPS video link."
            return
        }

        address = normalized
        candidates.clear()
        selectedUrl = null

        val route = LinkTubeMediaExtractionEngine.default.route(normalized)
        when (route) {
            is LinkTubeExtractionPlan.Invalid -> {
                pageStatus = route.reason
                return
            }
            is LinkTubeExtractionPlan.ProtectedTransport -> {
                pageStatus = route.message
                return
            }
            else -> Unit
        }

        working = true
        pageStatus = "Sending link to remote resolver…"
        scope.launch {
            val remoteResult = withContext(Dispatchers.IO) {
                resolveLinkTubeRemote(normalized, resolverApiUrl)
            }
            working = false

            when (remoteResult) {
                is LinkTubeRemoteResolveResult.Ready -> {
                    remoteResult.media.forEach(::addCandidate)
                    if (candidates.isEmpty()) {
                        pageStatus = "The resolver returned no directly downloadable media for this link."
                    } else {
                        pageStatus = if (candidates.size == 1) {
                            "Video is ready. Watch the rewarded ad to unlock the download."
                        } else {
                            "The remote server found " + candidates.size + " options. Select one."
                        }
                    }
                }
                is LinkTubeRemoteResolveResult.Failed -> {
                    val canProbeDirectFile =
                        route is LinkTubeExtractionPlan.DirectMediaFile ||
                            route is LinkTubeExtractionPlan.WebPage

                    val directCandidate = if (canProbeDirectFile) {
                        withContext(Dispatchers.IO) {
                            probeDirectMediaUrl(
                                normalized,
                                mapOf("User-Agent" to "LinkTube-Android/1.0")
                            )
                        }
                    } else {
                        null
                    }

                    if (directCandidate != null) {
                        addCandidate(directCandidate)
                        pageStatus = "Direct media link found. Watch the rewarded ad to download."
                    } else {
                        pageStatus = remoteResult.message +
                            " This link needs a supported, authorized remote resolver."
                    }
                }
            }
        }
    }

    fun pasteLink() {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        val pasted = runCatching {
            clipboard?.primaryClip
                ?.takeIf { it.itemCount > 0 }
                ?.getItemAt(0)
                ?.coerceToText(context)
                ?.toString()
                ?.trim()
                .orEmpty()
        }.getOrDefault("")

        if (pasted.isBlank()) {
            pageStatus = "Copy a video link first, then tap PASTE LINK."
            return
        }
        checkLink(pasted)
    }

    LaunchedEffect(activeDownloadId) {
        val id = activeDownloadId ?: return@LaunchedEffect
        val manager = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager

        while (true) {
            val snapshot = withContext(Dispatchers.IO) {
                runCatching {
                    manager.query(DownloadManager.Query().setFilterById(id)).use { cursor ->
                        if (!cursor.moveToFirst()) {
                            null
                        } else {
                            fun longColumn(name: String): Long {
                                val index = cursor.getColumnIndex(name)
                                return if (index >= 0) cursor.getLong(index) else 0L
                            }
                            fun intColumn(name: String): Int {
                                val index = cursor.getColumnIndex(name)
                                return if (index >= 0) cursor.getInt(index) else 0
                            }
                            LinkTubeDownloadSnapshot(
                                status = intColumn(DownloadManager.COLUMN_STATUS),
                                downloadedBytes = longColumn(DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR),
                                totalBytes = longColumn(DownloadManager.COLUMN_TOTAL_SIZE_BYTES),
                                reason = intColumn(DownloadManager.COLUMN_REASON)
                            )
                        }
                    }
                }.getOrNull()
            }

            if (snapshot == null) {
                runCatching {
                    LinkTubeDownloadCompletionStore.finish(context, id, successful = false)
                }
                queuedDownloadIds.remove(id)
                activeDownloadId = queuedDownloadIds.lastOrNull()
                pageStatus = "Download status is unavailable. Check Downloads/LinkTube."
                if (activeDownloadId != null) {
                    downloadProgress = 0f
                    downloadLabel = "Next queued download"
                }
                break
            }

            if (snapshot.totalBytes > 0L) {
                downloadProgress = (
                    snapshot.downloadedBytes.toFloat() / snapshot.totalBytes
                ).coerceIn(0f, 1f)
            }

            when (snapshot.status) {
                DownloadManager.STATUS_PENDING -> {
                    pageStatus = "Download waiting in Android's queue…"
                }
                DownloadManager.STATUS_RUNNING -> {
                    pageStatus = "Downloading " +
                        formatLinkTubeBytes(snapshot.downloadedBytes) + " of " +
                        formatLinkTubeBytes(snapshot.totalBytes)
                }
                DownloadManager.STATUS_PAUSED -> {
                    pageStatus = "Download paused by Android (reason " + snapshot.reason + ")."
                }
                DownloadManager.STATUS_SUCCESSFUL -> {
                    runCatching {
                        LinkTubeDownloadCompletionStore.finish(context, id, successful = true)
                    }
                    runCatching {
                        quotaLabel = LinkTubeDownloadQuotaStore.loadUsage(LinkTubeAuth.client).displayLabel
                    }
                    queuedDownloadIds.remove(id)
                    activeDownloadId = queuedDownloadIds.lastOrNull()
                    if (activeDownloadId == null) {
                        downloadProgress = 1f
                        pageStatus = "Download completed. Saved in Downloads/LinkTube."
                        break
                    } else {
                        downloadProgress = 0f
                        downloadLabel = "Next queued download"
                        pageStatus = "One download completed. Checking the next queued download…"
                    }
                    break
                }
                DownloadManager.STATUS_FAILED -> {
                    runCatching {
                        LinkTubeDownloadCompletionStore.finish(context, id, successful = false)
                    }
                    runCatching {
                        quotaLabel = LinkTubeDownloadQuotaStore.loadUsage(LinkTubeAuth.client).displayLabel
                    }
                    queuedDownloadIds.remove(id)
                    activeDownloadId = queuedDownloadIds.lastOrNull()
                    downloadProgress = 0f
                    pageStatus = "Download failed (Android reason " + snapshot.reason + ")."
                    if (activeDownloadId != null) downloadLabel = "Next queued download"
                    break
                }
                else -> {
                    pageStatus = "Checking download status…"
                }
            }
            delay(650)
        }
    }

    val selectedCandidate = candidates.firstOrNull { it.url == selectedUrl }

    val screenBackground = LinkTubeAppTheme.background
    val panelBackground = LinkTubeAppTheme.surface
    val panelBorder = LinkTubeAppTheme.outline
    val primaryText = LinkTubeAppTheme.text
    val secondaryText = LinkTubeAppTheme.mutedText
    val mutedSurface = LinkTubeAppTheme.surfaceMuted
    val selectedSurface = LinkTubeAppTheme.selectedSurface
    val downloadRed = Color(0xFFED1837)
    val linkBlue = Color(0xFF155EEF)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(screenBackground)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(
                onClick = onBack,
                modifier = Modifier.size(42.dp),
                shape = CircleShape,
                contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = primaryText)
            ) {
                Text("←", color = primaryText, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            }
            Column(
                modifier = Modifier.weight(1f).padding(start = 11.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    "Downloads",
                    color = primaryText,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    "LinkTube video downloader",
                    color = secondaryText,
                    fontSize = 11.sp
                )
                Text(
                    quotaLabel,
                    color = linkBlue,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Surface(
                color = selectedSurface,
                shape = CircleShape,
                border = androidx.compose.foundation.BorderStroke(1.dp, panelBorder),
                modifier = Modifier.size(46.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text("↓", color = linkBlue, fontSize = 27.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        Surface(
            color = panelBackground,
            shape = RoundedCornerShape(19.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, panelBorder)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(15.dp),
                verticalArrangement = Arrangement.spacedBy(11.dp)
            ) {
                Text(
                    "PASTE VIDEO LINK",
                    color = secondaryText,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.1.sp
                )
                OutlinedTextField(
                    value = address,
                    onValueChange = {
                        address = it
                        candidates.clear()
                        selectedUrl = null
                    },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Paste your video URL here…", color = secondaryText) },
                    singleLine = true,
                    shape = RoundedCornerShape(13.dp),
                    colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                        focusedTextColor = primaryText,
                        unfocusedTextColor = primaryText,
                        focusedBorderColor = linkBlue,
                        unfocusedBorderColor = panelBorder,
                        cursorColor = linkBlue
                    )
                )
                Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                    OutlinedButton(
                        enabled = !working,
                        onClick = { pasteLink() },
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(
                            horizontal = 8.dp,
                            vertical = 9.dp
                        ),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = linkBlue)
                    ) {
                        Text("▣  PASTE LINK", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    Button(
                        enabled = address.isNotBlank() && !working,
                        onClick = { checkLink(address) },
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(
                            horizontal = 8.dp,
                            vertical = 9.dp
                        ),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = downloadRed,
                            contentColor = Color.White,
                            disabledContainerColor = mutedSurface,
                            disabledContentColor = secondaryText
                        )
                    ) {
                        Text(
                            if (working) "RESOLVING…" else "GET DOWNLOAD",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }

                Text(
                    pageStatus,
                    color = secondaryText,
                    fontSize = 11.sp
                )

                androidx.compose.material3.TextButton(
                    onClick = { resolverSettingsVisible = !resolverSettingsVisible },
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(
                        horizontal = 2.dp,
                        vertical = 2.dp
                    )
                ) {
                    Text(
                        if (resolverSettingsVisible) "HIDE REMOTE RESOLVER SETTINGS"
                        else "REMOTE RESOLVER SETTINGS",
                        color = linkBlue,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                if (resolverSettingsVisible) {
                    OutlinedTextField(
                        value = resolverApiUrl,
                        onValueChange = { resolverApiUrl = it },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        label = { Text("Remote resolver API URL", color = secondaryText) },
                        placeholder = { Text("https://your-authorized-instance/", color = secondaryText) },
                        colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                            focusedTextColor = primaryText,
                            unfocusedTextColor = primaryText,
                            focusedBorderColor = linkBlue,
                            unfocusedBorderColor = panelBorder,
                            cursorColor = linkBlue,
                            focusedLabelColor = linkBlue,
                            unfocusedLabelColor = secondaryText
                        )
                    )
                    OutlinedButton(
                        onClick = {
                            val valid = normalizeLinkTubeMediaUrl(resolverApiUrl)
                            if (valid != null && valid.startsWith("https://", true)) {
                                resolverApiUrl = if (valid.endsWith("/")) valid else valid + "/"
                                downloaderPreferences.edit()
                                    .putString("resolver_api_url", resolverApiUrl)
                                    .apply()
                                pageStatus = "Remote resolver address saved."
                                resolverSettingsVisible = false
                            } else {
                                pageStatus = "Enter a valid HTTPS resolver address."
                            }
                        },
                        modifier = Modifier.align(Alignment.End),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = linkBlue)
                    ) {
                        Text("SAVE API", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Surface(
            color = panelBackground,
            shape = RoundedCornerShape(19.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, panelBorder)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "AVAILABLE DOWNLOADS",
                        color = primaryText,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.6.sp
                    )
                    Spacer(Modifier.weight(1f))
                    Text(
                        if (candidates.isEmpty()) "WAITING" else candidates.size.toString() + " FOUND",
                        color = if (candidates.isEmpty()) secondaryText else linkBlue,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                if (candidates.isEmpty()) {
                    Text(
                        "Paste a link above and tap GET DOWNLOAD. The remote server will check for available video files.",
                        color = secondaryText,
                        fontSize = 11.sp
                    )
                } else {
                    candidates.forEachIndexed { index, candidate ->
                        val isSelected = selectedUrl == candidate.url
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            color = if (isSelected) selectedSurface else mutedSurface,
                            shape = RoundedCornerShape(13.dp),
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                if (isSelected) linkBlue else panelBorder
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { selectedUrl = candidate.url }
                                    .padding(horizontal = 9.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = isSelected,
                                    onClick = { selectedUrl = candidate.url }
                                )
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        candidate.qualityLabel.ifBlank { "Video " + (index + 1) },
                                        color = primaryText,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        candidate.displayName
                                            ?: candidate.mimeType.ifBlank { "Video file" },
                                        color = secondaryText,
                                        fontSize = 10.sp,
                                        maxLines = 1
                                    )
                                }
                                Text("↓", color = downloadRed, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                Button(
                    enabled = selectedCandidate != null &&
                        !working &&
                        LinkTubeAds.isRewardedAdReady,
                    onClick = {
                        selectedCandidate?.let { startDownloadWithAd(it) }
                    },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(13.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = downloadRed,
                        contentColor = Color.White,
                        disabledContainerColor = mutedSurface,
                        disabledContentColor = secondaryText
                    )
                ) {
                    Text(
                        if (LinkTubeAds.isRewardedAdReady) "▶  WATCH AD & DOWNLOAD"
                        else "LOADING REWARDED AD…",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
                if (selectedCandidate != null && !LinkTubeAds.isRewardedAdReady) {
                    Text(
                        "The rewarded ad must finish loading before the download can start.",
                        color = secondaryText,
                        fontSize = 10.sp
                    )
                }
            }
        }

        if (activeDownloadId != null || downloadProgress >= 1f) {
            Surface(
                color = panelBackground,
                shape = RoundedCornerShape(17.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, panelBorder)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "DOWNLOAD PROGRESS",
                            color = primaryText,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Spacer(Modifier.weight(1f))
                        Text(
                            (downloadProgress * 100).toInt().toString() + "%",
                            color = linkBlue,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        downloadLabel.ifBlank { "Current video" },
                        color = secondaryText,
                        fontSize = 11.sp,
                        maxLines = 1
                    )
                    LinearProgressIndicator(
                        progress = { downloadProgress },
                        modifier = Modifier.fillMaxWidth().height(7.dp).clip(CircleShape),
                        color = linkBlue,
                        trackColor = mutedSurface
                    )
                    Text(pageStatus, color = secondaryText, fontSize = 10.sp)
                }
            }
        }

        Surface(
            color = panelBackground,
            shape = RoundedCornerShape(17.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, panelBorder)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(13.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "YOUR DOWNLOADS",
                        color = primaryText,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Spacer(Modifier.weight(1f))
                    OutlinedButton(
                        onClick = {
                            val manager = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
                            val rows = mutableListOf<String>()
                            runCatching {
                                manager.query(DownloadManager.Query()).use { cursor ->
                                    val titleColumn = cursor.getColumnIndex(DownloadManager.COLUMN_TITLE)
                                    val statusColumn = cursor.getColumnIndex(DownloadManager.COLUMN_STATUS)
                                    while (cursor.moveToNext()) {
                                        val title = if (titleColumn >= 0) {
                                            cursor.getString(titleColumn) ?: "LinkTube download"
                                        } else {
                                            "LinkTube download"
                                        }
                                        val status = when (
                                            if (statusColumn >= 0) cursor.getInt(statusColumn) else 0
                                        ) {
                                            DownloadManager.STATUS_PENDING -> "Waiting"
                                            DownloadManager.STATUS_RUNNING -> "Downloading"
                                            DownloadManager.STATUS_PAUSED -> "Paused"
                                            DownloadManager.STATUS_SUCCESSFUL -> "Completed"
                                            else -> "Failed"
                                        }
                                        rows.add(title + " · " + status)
                                    }
                                }
                            }.onFailure {
                                pageStatus = "Could not read download history: " + (it.message ?: "unknown error")
                            }
                            history = rows
                        },
                        shape = RoundedCornerShape(9.dp),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(
                            horizontal = 10.dp,
                            vertical = 6.dp
                        ),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = linkBlue)
                    ) {
                        Text("REFRESH", fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    }
                }

                if (history.isEmpty()) {
                    Text(
                        "Downloaded files will appear here after you refresh.",
                        color = secondaryText,
                        fontSize = 10.sp
                    )
                } else {
                    history.forEach { row ->
                        Text(row, color = secondaryText, fontSize = 10.sp)
                    }
                }
            }
        }

        Text(
            "Files are saved in Downloads/LinkTube. Only download media you own or have permission to save. This app does not bypass DRM, private content, or access restrictions.",
            color = secondaryText,
            fontSize = 10.sp
        )
    }
}

@Composable
private fun LinkTubeBlackHoleAnimation() {
    val transition = rememberInfiniteTransition(label = "linkTubeBlackHole")
    val rotation by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(8500, easing = LinearEasing), RepeatMode.Restart),
        label = "diskRotation"
    )
    val counterRotation by transition.animateFloat(
        initialValue = 360f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(tween(6100, easing = LinearEasing), RepeatMode.Restart),
        label = "innerDiskRotation"
    )
    val pulse by transition.animateFloat(
        initialValue = 0.82f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(tween(2100), RepeatMode.Reverse),
        label = "photonPulse"
    )
    val darkTheme = LinkTubeAppTheme.isDark
    val blackHoleBackdrop = if (darkTheme) Color(0xFF101318) else Color.White

    Box(
        modifier = Modifier.fillMaxWidth().height(194.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(blackHoleBackdrop),
        contentAlignment = Alignment.Center
    ) {
        Canvas(Modifier.fillMaxWidth().height(194.dp)) {
            drawRect(Brush.radialGradient(if (darkTheme) listOf(Color(0xFF263244), Color(0xFF171D27), Color(0xFF101318)) else listOf(Color(0xFFF0F5FF), Color(0xFFFAFCFF), Color.White)))
            for (i in 0 until 44) {
                val x = (i * 73 % size.width.toInt().coerceAtLeast(1)).toFloat()
                val y = (i * 41 % size.height.toInt().coerceAtLeast(1)).toFloat()
                drawCircle((if (darkTheme) Color.White else Color(0xFF64748B)).copy(alpha = if (i % 3 == 0) 0.45f else 0.18f), radius = if (i % 5 == 0) 1.5f else 0.8f, center = androidx.compose.ui.geometry.Offset(x, y))
            }
            val c = androidx.compose.ui.geometry.Offset(size.width / 2f, size.height / 2f)
            val outer = androidx.compose.ui.geometry.Size(size.width * 0.70f, size.height * 0.55f)
            val topLeft = androidx.compose.ui.geometry.Offset(c.x - outer.width / 2f, c.y - outer.height / 2f)
            rotate(rotation, pivot = c) {
                drawOval(
                    brush = Brush.sweepGradient(listOf(Color.Transparent, Color(0xFF236DCA), Color(0xFFFFC37B), Color(0xFFE95A30), Color.Transparent), center = c),
                    topLeft = topLeft,
                    size = outer,
                    style = Stroke(width = 8.dp.toPx())
                )
                drawArc(
                    brush = Brush.sweepGradient(listOf(Color.Transparent, Color(0xFFFFA85C), Color(0xFFFF6236), Color.Transparent), center = c),
                    startAngle = 24f,
                    sweepAngle = 118f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = outer,
                    style = Stroke(width = 4.dp.toPx())
                )
            }
            rotate(counterRotation, pivot = c) {
                val inner = androidx.compose.ui.geometry.Size(size.width * 0.48f, size.height * 0.34f)
                drawOval(
                    brush = Brush.sweepGradient(listOf(Color.Transparent, Color(0xFF5AB8FF), Color(0xFFFFE0AC), Color(0xFFFF6F3D), Color.Transparent), center = c),
                    topLeft = androidx.compose.ui.geometry.Offset(c.x - inner.width / 2f, c.y - inner.height / 2f),
                    size = inner,
                    style = Stroke(width = 5.dp.toPx())
                )
            }
            drawCircle(Color(0xFF02040A), radius = 27.dp.toPx() * pulse, center = c)
            drawCircle(
                brush = Brush.radialGradient(listOf(Color.Transparent, Color(0xFFFF9653).copy(alpha = 0.65f), Color.Transparent)),
                radius = 40.dp.toPx() * pulse,
                center = c,
                style = Stroke(width = 2.dp.toPx())
            )
        }
        Column(
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 9.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text("LINKTUBE", color = LinkTubeAppTheme.text, fontSize = 8.sp, fontWeight = FontWeight.Bold, letterSpacing = 3.sp)
            Text("VIDEO DOWNLOADER", color = LinkTubeAppTheme.mutedText, fontSize = 9.sp, letterSpacing = 1.6.sp)
        }
    }
}

private fun isManifestOrSegmentUrl(value: String): Boolean =
    LinkTubeMediaExtractionEngine.default.route(value) is LinkTubeExtractionPlan.AdaptiveStream

private fun normalizeLinkTubeMediaUrl(value: String): String? {
    val raw = value.trim()
    if (raw.isEmpty() || raw.any(Char::isWhitespace)) return null
    val candidate = if (raw.startsWith("http://", true) || raw.startsWith("https://", true)) raw else "https://$raw"
    return runCatching {
        val uri = Uri.parse(candidate)
        val scheme = uri.scheme?.lowercase(Locale.ROOT)
        if ((scheme != "http" && scheme != "https") || uri.host.isNullOrBlank() || uri.userInfo != null) null
        else uri.toString()
    }.getOrNull()
}

private fun isYouTubePageUrl(value: String): Boolean =
    LinkTubeMediaExtractionEngine.default.route(value) is LinkTubeExtractionPlan.OfficialPlatformDownload

private fun isDownloadableDirectMedia(
    value: String,
    mimeType: String = "",
    displayName: String? = null
): Boolean {
    val route = LinkTubeMediaExtractionEngine.default.route(value)
    if (
        route is LinkTubeExtractionPlan.OfficialPlatformDownload ||
        route is LinkTubeExtractionPlan.ProtectedTransport ||
        route is LinkTubeExtractionPlan.AdaptiveStream ||
        route is LinkTubeExtractionPlan.Invalid
    ) return false
    val path = runCatching { Uri.parse(value).path.orEmpty().lowercase(Locale.ROOT) }.getOrDefault("")
    if (isManifestOrSegmentUrl(value)) return false
    val extension = listOf(
        ".mp4", ".m4v", ".mov", ".webm", ".3gp",
        ".mp3", ".m4a", ".aac", ".wav", ".ogg", ".flac"
    ).any { path.endsWith(it) || displayName.orEmpty().lowercase(Locale.ROOT).endsWith(it) }
    val mime = mimeType.substringBefore(';').trim().lowercase(Locale.ROOT)
    if (mime.contains("mpegurl") || mime.contains("dash+xml")) return false
    return extension || mime.startsWith("video/") || mime.startsWith("audio/")
}

private fun probeDirectMediaUrl(
    value: String,
    requestHeaders: Map<String, String> = emptyMap()
): LinkTubeMediaCandidate? {
    if (isYouTubePageUrl(value) || isManifestOrSegmentUrl(value)) return null

    fun probe(method: String): LinkTubeMediaCandidate? {
        val connection = (URL(value).openConnection() as HttpURLConnection)
        return try {
            connection.requestMethod = method
            connection.instanceFollowRedirects = true
            connection.connectTimeout = 6500
            connection.readTimeout = 6500
            connection.setRequestProperty("User-Agent", requestHeaders["User-Agent"] ?: "LinkTube Android")
            connection.setRequestProperty("Accept", requestHeaders["Accept"] ?: "video/*,audio/*,application/octet-stream;q=0.9,*/*;q=0.5")
            requestHeaders.forEach { (name, headerValue) ->
                if (name.equals("Cookie", true) || name.equals("Referer", true)) {
                    if (headerValue.isNotBlank()) connection.setRequestProperty(name, headerValue)
                }
            }
            if (method == "GET") connection.setRequestProperty("Range", "bytes=0-0")

            val response = connection.responseCode
            val type = connection.contentType.orEmpty()
            val finalUrl = connection.url.toString()
            val disposition = connection.getHeaderField("Content-Disposition")
            val filename = disposition
                ?.substringAfter("filename=", "")
                ?.substringBefore(';')
                ?.trim()
                ?.trim('"')
                ?.takeIf { it.isNotBlank() }

            if (response in 200..299 && isDownloadableDirectMedia(finalUrl, type, filename)) {
                LinkTubeMediaCandidate(
                    url = finalUrl,
                    mimeType = type.substringBefore(';').ifBlank { "Direct media file" },
                    displayName = filename,
                    referrer = requestHeaders["Referer"],
                    requestHeaders = requestHeaders
                )
            } else null
        } catch (_: Throwable) {
            null
        } finally {
            connection.disconnect()
        }
    }

    // Some hosts reject HEAD; retry with a one-byte Range GET without reading the file.
    return probe("HEAD") ?: probe("GET")
}


private fun Context.findLinkTubeActivity(): Activity? {
    var current: Context = this
    while (current is ContextWrapper) {
        if (current is Activity) return current
        val next = current.baseContext
        if (next === current) break
        current = next
    }
    return current as? Activity
}

private fun enqueueLinkTubeDownload(
    context: Context,
    candidate: LinkTubeMediaCandidate,
    report: (String) -> Unit
): Long? {
    val normalized = normalizeLinkTubeMediaUrl(candidate.url)
    if (normalized == null || !isDownloadableDirectMedia(normalized, candidate.mimeType, candidate.displayName)) {
        report("The selected source is not a supported direct media file.")
        return null
    }
    return runCatching {
        val uri = Uri.parse(normalized)
        val fallback = when {
            candidate.mimeType.contains("audio") -> "linktube_audio"
            else -> "linktube_video"
        }
        val rawName = candidate.displayName?.substringAfterLast('/')?.takeIf { it.isNotBlank() }
            ?: uri.lastPathSegment?.takeIf { it.contains('.') }
            ?: "$fallback.${extensionForMediaType(candidate.mimeType)}"
        val safeName = rawName.replace(Regex("[^A-Za-z0-9._-]"), "_").take(120)
        val request = DownloadManager.Request(uri)
            .setTitle(safeName)
            .setDescription("Downloading with LinkTube")
            .setMimeType(candidate.mimeType.takeIf { it.contains('/') })
            .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
            .setAllowedOverMetered(true)
            .setAllowedOverRoaming(false)
            .setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS + "/LinkTube", safeName)
        candidate.requestHeaders.forEach { (name, value) ->
            if ((name.equals("User-Agent", true) || name.equals("Referer", true) || name.equals("Cookie", true)) && value.isNotBlank()) {
                request.addRequestHeader(name, value)
            }
        }
        if (candidate.requestHeaders.keys.none { it.equals("Referer", true) }) {
            candidate.referrer?.let { request.addRequestHeader("Referer", it) }
        }
        val id = (context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager).enqueue(request)
        report("Download queued. Android will show progress and completion in notifications.")
        id
    }.onFailure {
        report("Could not start download: ${it.message ?: "unknown error"}")
    }.getOrNull()
}

private fun extensionForMediaType(mime: String): String = when (mime.substringBefore(';').lowercase(Locale.ROOT)) {
    "video/webm" -> "webm"
    "video/3gpp" -> "3gp"
    "video/quicktime" -> "mov"
    "audio/mpeg" -> "mp3"
    "audio/mp4" -> "m4a"
    "audio/aac" -> "aac"
    "audio/wav", "audio/x-wav" -> "wav"
    "audio/ogg" -> "ogg"
    "audio/flac" -> "flac"
    else -> "mp4"
}

private fun formatLinkTubeBytes(bytes: Long): String {
    if (bytes <= 0L) return "—"
    val mb = bytes / (1024f * 1024f)
    return if (mb >= 1024f) String.format(Locale.US, "%.1f GB", mb / 1024f)
    else String.format(Locale.US, "%.1f MB", mb)
}
