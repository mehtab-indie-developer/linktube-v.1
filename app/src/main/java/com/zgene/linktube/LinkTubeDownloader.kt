package com.zgene.linktube

import android.app.Activity
import android.app.DownloadManager
import android.content.ClipboardManager
import android.content.Context
import android.content.ContextWrapper
import android.net.Uri
import android.os.Environment
import android.webkit.CookieManager
import android.webkit.DownloadListener
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import android.webkit.URLUtil
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.runtime.DisposableEffect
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
import androidx.compose.ui.viewinterop.AndroidView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale

private val DownloaderBackground get() = LinkTubeAppTheme.background
private val DownloaderPanel get() = LinkTubeAppTheme.surface
private val DownloaderBlue = Color(0xFF075CE5)
private val DownloaderText get() = LinkTubeAppTheme.text
private val DownloaderMuted get() = LinkTubeAppTheme.mutedText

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
        connection.connectTimeout = 15_000
        connection.readTimeout = 45_000
        connection.doOutput = true
        connection.setRequestProperty("Accept", "application/json")
        connection.setRequestProperty("Content-Type", "application/json")
        connection.setRequestProperty("User-Agent", "LinkTube-Android/1.0")

        val requestBody = org.json.JSONObject()
            .put("url", sourceUrl)
            .put("videoQuality", "max")
            .put("youtubeVideoCodec", "h264")
            .put("downloadMode", "auto")
            .put("filenameStyle", "pretty")
            .put("localProcessing", "disabled")
            .toString()
            .toByteArray(Charsets.UTF_8)

        connection.outputStream.use { it.write(requestBody) }
        val responseCode = connection.responseCode
        val responseText = (if (responseCode in 200..299) connection.inputStream else connection.errorStream)
            ?.bufferedReader()
            ?.use { it.readText() }
            .orEmpty()

        if (responseCode !in 200..299) {
            val message = when (responseCode) {
                401, 403 -> "The resolver requires access permission or authentication."
                429 -> "The resolver is busy. Try again shortly."
                else -> "Remote resolver returned HTTP " + responseCode + "."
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
                            displayName = fileName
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
                                displayName = fileName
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
                val code = json.optJSONObject("error")?.optString("code").orEmpty()
                LinkTubeRemoteResolveResult.Failed(
                    if (code.isBlank()) "The remote resolver could not process this link."
                    else "The remote resolver could not process this link (" + code + ")."
                )
            }
            else -> LinkTubeRemoteResolveResult.Failed("The resolver returned an unsupported response.")
        }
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
    var pageStatus by remember { mutableStateOf("Paste a link or browse a website. Downloadable media appears here automatically.") }
    var working by remember { mutableStateOf(false) }
    var activeDownloadId by remember { mutableStateOf<Long?>(null) }
    val queuedDownloadIds = remember { mutableStateListOf<Long>() }
    var downloadProgress by remember { mutableStateOf(0f) }
    var downloadLabel by remember { mutableStateOf("") }
    var autoStartAfterDetection by remember { mutableStateOf(false) }
    var history by remember { mutableStateOf(emptyList<String>()) }
    val candidates = remember { mutableStateListOf<LinkTubeMediaCandidate>() }
    val probingUrls = remember { mutableSetOf<String>() }
    var selectedUrl by remember { mutableStateOf<String?>(null) }

    fun addCandidate(candidate: LinkTubeMediaCandidate) {
        val normalized = normalizeLinkTubeMediaUrl(candidate.url) ?: return
        if (!isDownloadableDirectMedia(normalized, candidate.mimeType, candidate.displayName)) return
        val index = candidates.indexOfFirst { it.url == normalized }
        if (index >= 0) {
            val old = candidates[index]
            candidates[index] = old.copy(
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
            "${candidates.size} accessible media sources found. Choose the quality you want."
        } else {
            "A compatible media source is ready. Tap DOWNLOAD VIDEO below."
        }
    }

    fun startDownloadWithAd(candidate: LinkTubeMediaCandidate) {
        autoStartAfterDetection = false

        // Queue the file first. The download runs independently underneath the video ad.
        val id = enqueueLinkTubeDownload(context, candidate) { message ->
            pageStatus = message
        } ?: return
        queuedDownloadIds.remove(id)
        queuedDownloadIds.add(id)
        activeDownloadId = id
        downloadProgress = 0f
        downloadLabel = candidate.displayName ?: candidate.qualityLabel
        pageStatus = "Download started in the background. Playing video ad…"

        val hostActivity = context.findLinkTubeActivity()
        if (hostActivity == null) {
            pageStatus = "Download is running in the background. Return to see its progress."
            return
        }

        val adStarted = LinkTubeAds.showRewardedAndWaitForDismissal(
            activity = hostActivity,
            onCompleted = {
                pageStatus = if (downloadProgress >= 1f) {
                    "Downloaded successfully. Saved in Downloads/LinkTube."
                } else {
                    "Ad finished. Your download is continuing in the background."
                }
            },
            onDismissedWithoutReward = {
                pageStatus = if (downloadProgress >= 1f) {
                    "Downloaded successfully. Saved in Downloads/LinkTube."
                } else {
                    "Ad closed. Your download is continuing in the background."
                }
            }
        )
        if (!adStarted) {
            pageStatus = "Download is running. Video ad is loading; it will not stop the download."
        }
    }

    fun acceptDetectedCandidate(candidate: LinkTubeMediaCandidate) {
        addCandidate(candidate)
        if (autoStartAfterDetection) {
            startDownloadWithAd(candidate)
        }
    }

    fun inspectPageCandidate(candidate: LinkTubeMediaCandidate) {
        val normalized = normalizeLinkTubeMediaUrl(candidate.url) ?: return
        if (isManifestOrSegmentUrl(normalized)) return
        val normalizedCandidate = candidate.copy(url = normalized)
        if (isDownloadableDirectMedia(normalized, candidate.mimeType, candidate.displayName)) {
            acceptDetectedCandidate(normalizedCandidate)
            return
        }
        if (candidates.any { it.url == normalized } || !probingUrls.add(normalized)) return
        scope.launch {
            val verified = withContext(Dispatchers.IO) {
                probeDirectMediaUrl(normalized, candidate.requestHeaders)
            }
            probingUrls.remove(normalized)
            if (verified != null) {
                acceptDetectedCandidate(
                    verified.copy(
                        width = maxOf(verified.width, candidate.width),
                        height = maxOf(verified.height, candidate.height),
                        referrer = candidate.referrer ?: verified.referrer,
                        displayName = candidate.displayName ?: verified.displayName,
                        requestHeaders = candidate.requestHeaders + verified.requestHeaders
                    )
                )
            }
        }
    }

    val browser = remember(context) {
        WebView(context).apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.mediaPlaybackRequiresUserGesture = true
            settings.allowFileAccess = false
            settings.allowContentAccess = true
            settings.loadsImagesAutomatically = true
            webChromeClient = WebChromeClient()
            addJavascriptInterface(object {
                @JavascriptInterface
                fun onMediaFound(mediaUrl: String, width: Int, height: Int, mimeType: String) {
                    val page = this@apply
                    page.post {
                        val headers = buildMap {
                            put("User-Agent", page.settings.userAgentString)
                            page.url?.takeIf { it.isNotBlank() }?.let { put("Referer", it) }
                            CookieManager.getInstance().getCookie(mediaUrl)
                                ?.takeIf { it.isNotBlank() }
                                ?.let { put("Cookie", it) }
                        }
                        inspectPageCandidate(
                            LinkTubeMediaCandidate(
                                url = mediaUrl,
                                width = width.coerceAtLeast(0),
                                height = height.coerceAtLeast(0),
                                mimeType = mimeType,
                                referrer = page.url,
                                requestHeaders = headers
                            )
                        )
                    }
                }
            }, "LinkTubeMedia")
            setDownloadListener(DownloadListener { url, userAgent, contentDisposition, mimeType, _ ->
                val page = this@apply
                val headers = buildMap {
                    userAgent.orEmpty().takeIf { it.isNotBlank() }?.let { put("User-Agent", it) }
                    page.url?.takeIf { it.isNotBlank() }?.let { put("Referer", it) }
                    CookieManager.getInstance().getCookie(url)
                        ?.takeIf { it.isNotBlank() }
                        ?.let { put("Cookie", it) }
                }
                val candidate = LinkTubeMediaCandidate(
                    url = url,
                    mimeType = mimeType.orEmpty(),
                    referrer = page.url,
                    displayName = URLUtil.guessFileName(url, contentDisposition, mimeType),
                    requestHeaders = headers
                )
                page.post {
                    inspectPageCandidate(candidate)
                    pageStatus = "Video detected. Choose a quality and tap DOWNLOAD VIDEO."
                }
            })
            webViewClient = object : WebViewClient() {
                override fun onPageStarted(view: WebView, url: String, favicon: android.graphics.Bitmap?) {
                    super.onPageStarted(view, url, favicon)
                    candidates.clear()
                    probingUrls.clear()
                    selectedUrl = null
                    pageStatus = "Opening page…"
                }

                override fun onPageFinished(view: WebView, url: String) {
                    super.onPageFinished(view, url)
                    pageStatus = "Page opened. Waiting for available video…"
                    val scanScript = """
                        (function() {
                          if (window.__linkTubeMediaScanner) return;
                          window.__linkTubeMediaScanner = true;
                          var seen = new Set();
                          var mediaPattern = /\.(mp4|m4v|mov|webm|3gp|mp3|m4a|aac|wav|ogg|flac)(?:[?#]|$)/i;
                          var blockedPattern = /\.(m3u8|mpd|ts)(?:[?#]|$)/i;

                          function report(raw, width, height, mime) {
                            if (!raw || typeof raw !== 'string' || /^(blob:|data:|javascript:)/i.test(raw)) return;
                            try {
                              var absolute = new URL(raw, document.baseURI).href;
                              if (!/^https?:/i.test(absolute) || blockedPattern.test(absolute) || seen.has(absolute)) return;
                              seen.add(absolute);
                              LinkTubeMedia.onMediaFound(absolute, width || 0, height || 0, mime || '');
                            } catch (e) {}
                          }

                          function scan() {
                            document.querySelectorAll('video').forEach(function(v) {
                              var mime = v.getAttribute('type') || '';
                              report(v.currentSrc, v.videoWidth, v.videoHeight, mime);
                              report(v.getAttribute('src'), v.videoWidth, v.videoHeight, mime);
                              v.querySelectorAll('source').forEach(function(s) {
                                report(s.getAttribute('src') || s.src,
                                  parseInt(s.getAttribute('width') || s.getAttribute('data-width') || '0', 10),
                                  parseInt(s.getAttribute('height') || s.getAttribute('data-height') || '0', 10),
                                  s.type || mime);
                              });
                            });

                            document.querySelectorAll(
                              'meta[property="og:video"],meta[property="og:video:url"],' +
                              'meta[property="og:video:secure_url"],meta[name="twitter:player:stream"]'
                            ).forEach(function(m) { report(m.content, 0, 0, m.getAttribute('type') || ''); });

                            document.querySelectorAll('link[rel="video_src"]').forEach(function(l) {
                              report(l.href, 0, 0, l.type || '');
                            });

                            document.querySelectorAll('a[href]').forEach(function(a) {
                              if (mediaPattern.test(a.href)) report(a.href, 0, 0, a.type || '');
                            });

                            try {
                              performance.getEntriesByType('resource').forEach(function(entry) {
                                if (mediaPattern.test(entry.name)) report(entry.name, 0, 0, '');
                              });
                            } catch (e) {}
                          }

                          scan();
                          document.addEventListener('play', scan, true);
                          document.addEventListener('loadedmetadata', scan, true);
                          document.addEventListener('canplay', scan, true);
                          if (document.documentElement) {
                            new MutationObserver(scan).observe(document.documentElement, {
                              childList: true, subtree: true, attributes: true,
                              attributeFilter: ['src', 'type']
                            });
                          }
                          var attempts = 0;
                          var timer = setInterval(function() {
                            scan();
                            attempts++;
                            if (attempts >= 15) clearInterval(timer);
                          }, 1000);
                        })();
                    """.trimIndent()
                    view.evaluateJavascript(scanScript, null)
                }
            }
        }
    }

    fun headersForUrl(url: String): Map<String, String> = buildMap {
        put("User-Agent", browser.settings.userAgentString)
        browser.url?.takeIf { it.isNotBlank() }?.let { put("Referer", it) }
        CookieManager.getInstance().getCookie(url)
            ?.takeIf { it.isNotBlank() }
            ?.let { put("Cookie", it) }
    }

    fun checkLink(rawValue: String, startWhenDetected: Boolean = false) {
        autoStartAfterDetection = startWhenDetected
        val normalized = normalizeLinkTubeMediaUrl(rawValue)
        if (normalized == null) {
            pageStatus = "Enter a valid public HTTP or HTTPS video link."
            return
        }
        address = normalized
        candidates.clear()
        probingUrls.clear()
        selectedUrl = null
        val route = LinkTubeMediaExtractionEngine.default.route(normalized)
        when (route) {
            is LinkTubeExtractionPlan.Invalid -> {
                autoStartAfterDetection = false
                pageStatus = route.reason
                return
            }
            is LinkTubeExtractionPlan.ProtectedTransport -> {
                autoStartAfterDetection = false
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
                    val resolved = remoteResult.media
                    if (resolved.size == 1) {
                        acceptDetectedCandidate(resolved.first())
                    } else {
                        autoStartAfterDetection = false
                        resolved.forEach(::addCandidate)
                        pageStatus = "The server found " + resolved.size + " videos. Select the one to download."
                    }
                }
                is LinkTubeRemoteResolveResult.Failed -> {
                    // Keep ordinary direct-file downloads working when the resolver does not support a page.
                    if (route is LinkTubeExtractionPlan.DirectMediaFile ||
                        route is LinkTubeExtractionPlan.WebPage
                    ) {
                        val requestHeaders = headersForUrl(normalized)
                        val candidate = withContext(Dispatchers.IO) {
                            probeDirectMediaUrl(normalized, requestHeaders)
                        }
                        if (candidate != null) {
                            acceptDetectedCandidate(candidate)
                        } else {
                            autoStartAfterDetection = false
                            pageStatus = remoteResult.message + " Opening the page for accessible media instead…"
                            browser.loadUrl(normalized)
                        }
                    } else {
                        autoStartAfterDetection = false
                        pageStatus = remoteResult.message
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
            pageStatus = "Copy a video link, then tap PASTE LINK."
            return
        }
        checkLink(pasted)
    }

    DisposableEffect(browser) {
        onDispose {
            browser.stopLoading()
            browser.destroy()
        }
    }

    LaunchedEffect(activeDownloadId) {
        val id = activeDownloadId ?: return@LaunchedEffect
        val manager = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
        while (true) {
            val snapshot = withContext(Dispatchers.IO) {
                runCatching {
                    manager.query(DownloadManager.Query().setFilterById(id)).use { cursor ->
                        if (!cursor.moveToFirst()) null else {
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
                queuedDownloadIds.remove(id)
                pageStatus = "Download status is no longer available. Checking the next queued download…"
                activeDownloadId = queuedDownloadIds.lastOrNull()
                if (activeDownloadId == null) {
                    pageStatus = "Download status is no longer available. Check your Downloads folder."
                } else {
                    downloadProgress = 0f
                    downloadLabel = "Next queued download"
                }
                break
            }
            if (snapshot.totalBytes > 0L) {
                downloadProgress = (snapshot.downloadedBytes.toFloat() / snapshot.totalBytes).coerceIn(0f, 1f)
            }
            when (snapshot.status) {
                DownloadManager.STATUS_PENDING -> pageStatus =
                    "Download waiting in queue… (${queuedDownloadIds.size} tracked)"
                DownloadManager.STATUS_RUNNING -> pageStatus =
                    "Downloading ${formatLinkTubeBytes(snapshot.downloadedBytes)} of ${formatLinkTubeBytes(snapshot.totalBytes)}"
                DownloadManager.STATUS_PAUSED -> pageStatus =
                    "Download paused by Android (reason ${snapshot.reason})."
                DownloadManager.STATUS_SUCCESSFUL -> {
                    queuedDownloadIds.remove(id)
                    activeDownloadId = queuedDownloadIds.lastOrNull()
                    if (activeDownloadId == null) {
                        downloadProgress = 1f
                        pageStatus = "Download completed. Saved in Downloads/LinkTube."
                    } else {
                        downloadProgress = 0f
                        downloadLabel = "Next queued download"
                        pageStatus = "One download completed. Checking the next queued download…"
                    }
                    break
                }
                DownloadManager.STATUS_FAILED -> {
                    queuedDownloadIds.remove(id)
                    activeDownloadId = queuedDownloadIds.lastOrNull()
                    downloadProgress = 0f
                    pageStatus = if (activeDownloadId == null) {
                        "Download failed (Android reason ${snapshot.reason}). Check that the media link is public and directly downloadable."
                    } else {
                        "One download failed (reason ${snapshot.reason}). Checking the next queued download…"
                    }
                    if (activeDownloadId != null) downloadLabel = "Next queued download"
                    break
                }
                else -> pageStatus = "Checking download status…"
            }
            delay(650)
        }
    }

    val selectedCandidate = candidates.firstOrNull { it.url == selectedUrl }

    val screenBackground = Color(0xFF0D1016)
    val panelBackground = Color(0xFF191E28)
    val panelBorder = Color(0xFF2A3240)
    val primaryText = Color(0xFFF5F7FA)
    val secondaryText = Color(0xFF9AA5B5)
    val downloadRed = Color(0xFFE53935)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(screenBackground)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(13.dp)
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
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("LINKTUBE", color = Color(0xFFFF6B61), fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 2.sp)
                Text("Video Downloader", color = primaryText, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Text("Browse · detect · download · watch offline", color = secondaryText, fontSize = 11.sp)
            }
            Surface(
                color = Color(0xFF29202A),
                shape = CircleShape,
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF713B43)),
                modifier = Modifier.size(48.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text("↓", color = Color(0xFFFF625B), fontSize = 27.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        Surface(
            color = panelBackground,
            shape = RoundedCornerShape(18.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, panelBorder)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(13.dp),
                verticalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                Text("VIDEO LINK", color = secondaryText, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
                OutlinedTextField(
                    value = address,
                    onValueChange = {
                        address = it
                        candidates.clear()
                        selectedUrl = null
                        autoStartAfterDetection = false
                    },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Paste a video or website link", color = secondaryText) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                        focusedTextColor = primaryText,
                        unfocusedTextColor = primaryText,
                        focusedBorderColor = Color(0xFFE45A55),
                        unfocusedBorderColor = panelBorder,
                        cursorColor = Color(0xFFFF6B61),
                        focusedLabelColor = Color(0xFFFF6B61),
                        unfocusedLabelColor = secondaryText
                    )
                )
                Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                    OutlinedButton(
                        enabled = !working,
                        onClick = { pasteLink() },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(11.dp),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp, vertical = 11.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = primaryText)
                    ) {
                        Text("▣  PASTE LINK", fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                    }
                    Button(
                        enabled = address.isNotBlank() && !working,
                        onClick = { checkLink(address) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(11.dp),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp, vertical = 11.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = downloadRed, contentColor = Color.White)
                    ) {
                        Text(if (working) "RESOLVING…" else "OPEN LINK  →", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1)
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    androidx.compose.material3.TextButton(
                        onClick = { resolverSettingsVisible = !resolverSettingsVisible }
                    ) {
                        Text(
                            if (resolverSettingsVisible) "HIDE RESOLVER SETTINGS" else "RESOLVER SETTINGS",
                            color = secondaryText,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                if (resolverSettingsVisible) {
                    OutlinedTextField(
                        value = resolverApiUrl,
                        onValueChange = { resolverApiUrl = it },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        label = { Text("Cobalt-compatible API URL", color = secondaryText) },
                        placeholder = { Text("https://your-authorized-instance/", color = secondaryText) },
                        colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                            focusedTextColor = primaryText,
                            unfocusedTextColor = primaryText,
                            focusedBorderColor = Color(0xFFE45A55),
                            unfocusedBorderColor = panelBorder,
                            cursorColor = Color(0xFFFF6B61),
                            focusedLabelColor = Color(0xFFFF6B61),
                            unfocusedLabelColor = secondaryText
                        )
                    )
                    OutlinedButton(
                        onClick = {
                            val valid = normalizeLinkTubeMediaUrl(resolverApiUrl)
                            if (valid != null && valid.startsWith("https://", true)) {
                                resolverApiUrl = if (valid.endsWith("/")) valid else "$valid/"
                                downloaderPreferences.edit().putString("resolver_api_url", resolverApiUrl).apply()
                                pageStatus = "Resolver address saved."
                                resolverSettingsVisible = false
                            } else {
                                pageStatus = "Enter a valid HTTPS resolver address."
                            }
                        },
                        modifier = Modifier.align(Alignment.End),
                        shape = RoundedCornerShape(9.dp),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp, vertical = 5.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = primaryText)
                    ) {
                        Text("SAVE API", fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Surface(
            color = panelBackground,
            shape = RoundedCornerShape(17.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, panelBorder)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 3.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                        Text("BROWSER", color = primaryText, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp)
                        Text("Media is detected automatically while you browse", color = secondaryText, fontSize = 10.sp)
                    }
                    Text("● LIVE", color = Color(0xFF63D69A), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                }
                AndroidView(
                    factory = { browser },
                    modifier = Modifier.fillMaxWidth().height(320.dp).clip(RoundedCornerShape(11.dp))
                )
                Text(
                    pageStatus,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 3.dp, vertical = 2.dp),
                    color = secondaryText,
                    fontSize = 11.sp
                )
            }
        }

        Surface(
            color = panelBackground,
            shape = RoundedCornerShape(17.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, panelBorder)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("VIDEOS FOUND", color = primaryText, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp)
                    Spacer(Modifier.weight(1f))
                    Text(
                        if (candidates.isEmpty()) "WAITING" else "${candidates.size} OPTION${if (candidates.size == 1) "" else "S"}",
                        color = if (candidates.isEmpty()) secondaryText else Color(0xFF63D69A),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                if (candidates.isEmpty()) {
                    Text(
                        "Open a supported webpage above. When LinkTube finds an accessible video file, its quality will appear here.",
                        color = secondaryText,
                        fontSize = 11.sp
                    )
                } else {
                    candidates.forEachIndexed { index, candidate ->
                        Surface(
                            color = if (selectedUrl == candidate.url) Color(0xFF29202A) else Color(0xFF131821),
                            shape = RoundedCornerShape(12.dp),
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                if (selectedUrl == candidate.url) Color(0xFFE45A55) else panelBorder
                            )
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = selectedUrl == candidate.url,
                                    onClick = { selectedUrl = candidate.url }
                                )
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        candidate.qualityLabel.ifBlank { "Video ${index + 1}" },
                                        color = primaryText,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        candidate.mimeType.ifBlank { candidate.displayName ?: Uri.parse(candidate.url).lastPathSegment ?: "Video file" },
                                        color = secondaryText,
                                        fontSize = 10.sp,
                                        maxLines = 1
                                    )
                                }
                                Text("↓", color = Color(0xFFFF625B), fontSize = 21.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
                Button(
                    enabled = address.isNotBlank() && !working,
                    onClick = {
                        val candidate = selectedCandidate
                        if (candidate != null) {
                            startDownloadWithAd(candidate)
                        } else {
                            checkLink(address, startWhenDetected = true)
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(51.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = downloadRed,
                        contentColor = Color.White,
                        disabledContainerColor = Color(0xFF55383A),
                        disabledContentColor = Color(0xFFB9A5A6)
                    )
                ) {
                    Text("⬇  DOWNLOAD VIDEO", fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
                }
            }
        }

        if (activeDownloadId != null || downloadProgress >= 1f) {
            Surface(
                color = panelBackground,
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, panelBorder)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(13.dp),
                    verticalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("DOWNLOAD PROGRESS", color = primaryText, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                        Spacer(Modifier.weight(1f))
                        Text("${(downloadProgress * 100).toInt()}%", color = Color(0xFF63D69A), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    Text(downloadLabel.ifBlank { "Current video" }, color = secondaryText, fontSize = 11.sp, maxLines = 1)
                    Text("Downloads tracked this session: ${queuedDownloadIds.size}", color = secondaryText, fontSize = 9.sp)
                    LinearProgressIndicator(
                        progress = { downloadProgress },
                        modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape),
                        color = Color(0xFFE94F49),
                        trackColor = panelBorder
                    )
                    Text(pageStatus, color = secondaryText, fontSize = 10.sp)
                }
            }
        }

        Surface(
            color = panelBackground,
            shape = RoundedCornerShape(16.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, panelBorder)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("DOWNLOADS", color = primaryText, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp)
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
                                        val title = if (titleColumn >= 0) cursor.getString(titleColumn) ?: "LinkTube download" else "LinkTube download"
                                        val status = when (if (statusColumn >= 0) cursor.getInt(statusColumn) else 0) {
                                            DownloadManager.STATUS_PENDING -> "Waiting"
                                            DownloadManager.STATUS_RUNNING -> "Downloading"
                                            DownloadManager.STATUS_PAUSED -> "Paused"
                                            DownloadManager.STATUS_SUCCESSFUL -> "Completed"
                                            else -> "Failed"
                                        }
                                        rows.add("$title · $status")
                                    }
                                }
                            }.onFailure { pageStatus = "Could not read download history: ${it.message}" }
                            history = rows
                        },
                        shape = RoundedCornerShape(9.dp),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = primaryText)
                    ) {
                        Text("REFRESH", fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    }
                }
                if (history.isEmpty()) {
                    Text("Your downloaded files will appear here after you refresh.", color = secondaryText, fontSize = 10.sp)
                } else {
                    history.forEach { row ->
                        Text(row, color = secondaryText, fontSize = 10.sp)
                    }
                }
            }
        }

        Text(
            "Files are saved in Downloads/LinkTube. LinkTube downloads media files that a website makes directly accessible; it does not bypass DRM, private content, or platform restrictions. Download only content you own or have permission to save.",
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
