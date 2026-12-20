package com.zgene.linktube

import android.app.DownloadManager
import android.content.Context
import android.net.Uri
import android.os.Environment
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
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

private val DownloaderBackground = Color(0xFF080D19)
private val DownloaderPanel = Color(0xFF121D30)
private val DownloaderBlue = Color(0xFF075CE5)
private val DownloaderText = Color(0xFFF5F7FC)
private val DownloaderMuted = Color(0xFF9AABC5)

private data class LinkTubeMediaCandidate(
    val url: String,
    val width: Int = 0,
    val height: Int = 0,
    val mimeType: String = "",
    val referrer: String? = null,
    val displayName: String? = null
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

/**
 * Downloads only direct media files or media sources explicitly exposed by a page's
 * HTML5 video element. It does not extract YouTube streams, HLS/DASH segments,
 * DRM-protected media, private streams, or platform-restricted content.
 */
@Composable
internal fun LinkTubeDownloaderScreen() {
    val context = LocalContext.current
    val activity = remember(context) { context.linkTubeActivity() }
    val scope = rememberCoroutineScope()
    var address by remember { mutableStateOf("") }
    var pageStatus by remember { mutableStateOf("Paste a direct media URL or check a page that exposes a downloadable HTML5 video source.") }
    var working by remember { mutableStateOf(false) }
    var activeDownloadId by remember { mutableStateOf<Long?>(null) }
    var downloadProgress by remember { mutableStateOf(0f) }
    var downloadLabel by remember { mutableStateOf("") }
    var history by remember { mutableStateOf(emptyList<String>()) }
    val candidates = remember { mutableStateListOf<LinkTubeMediaCandidate>() }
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
                displayName = candidate.displayName ?: old.displayName
            )
        } else {
            candidates.add(candidate.copy(url = normalized))
        }
        if (selectedUrl == null) selectedUrl = normalized
        pageStatus = if (candidates.size > 1) {
            "${candidates.size} accessible media sources found. Choose the quality you want."
        } else {
            "A direct media file is available. Tap WATCH TO DOWNLOAD below."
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
                    post {
                        addCandidate(
                            LinkTubeMediaCandidate(
                                url = mediaUrl,
                                width = width.coerceAtLeast(0),
                                height = height.coerceAtLeast(0),
                                mimeType = mimeType,
                                referrer = this@apply.url
                            )
                        )
                    }
                }
            }, "LinkTubeMedia")
            webViewClient = object : WebViewClient() {
                override fun onPageStarted(view: WebView, url: String, favicon: android.graphics.Bitmap?) {
                    super.onPageStarted(view, url, favicon)
                    candidates.clear()
                    selectedUrl = null
                    pageStatus = "Opening page and checking its exposed video sources…"
                }

                override fun onPageFinished(view: WebView, url: String) {
                    super.onPageFinished(view, url)
                    pageStatus = "Page loaded. Scanning accessible HTML5 video sources…"
                    val scanScript = """
                        (function() {
                          function scan() {
                            document.querySelectorAll('video').forEach(function(v) {
                              var w = v.videoWidth || 0;
                              var h = v.videoHeight || 0;
                              var mime = v.getAttribute('type') || '';
                              if (v.currentSrc) LinkTubeMedia.onMediaFound(v.currentSrc, w, h, mime);
                              if (v.src && v.src !== v.currentSrc) LinkTubeMedia.onMediaFound(v.src, 0, 0, mime);
                              v.querySelectorAll('source').forEach(function(s) {
                                var sw = parseInt(s.getAttribute('width') || s.getAttribute('data-width') || '0', 10);
                                var sh = parseInt(s.getAttribute('height') || s.getAttribute('data-height') || '0', 10);
                                LinkTubeMedia.onMediaFound(s.src, sw, sh, s.type || mime);
                              });
                            });
                          }
                          scan();
                          document.querySelectorAll('video').forEach(function(v) {
                            ['loadedmetadata','loadeddata','canplay'].forEach(function(e) {
                              v.addEventListener(e, scan);
                            });
                          });
                          setTimeout(scan, 900);
                          setTimeout(scan, 2400);
                        })();
                    """.trimIndent()
                    view.evaluateJavascript(scanScript, null)
                }
            }
        }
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
                pageStatus = "Download status is no longer available. Check your Downloads folder."
                activeDownloadId = null
                break
            }
            if (snapshot.totalBytes > 0L) {
                downloadProgress = (snapshot.downloadedBytes.toFloat() / snapshot.totalBytes).coerceIn(0f, 1f)
            }
            when (snapshot.status) {
                DownloadManager.STATUS_PENDING -> pageStatus = "Download waiting in queue…"
                DownloadManager.STATUS_RUNNING -> pageStatus =
                    "Downloading ${formatLinkTubeBytes(snapshot.downloadedBytes)} of ${formatLinkTubeBytes(snapshot.totalBytes)}"
                DownloadManager.STATUS_PAUSED -> pageStatus = "Download paused by Android (reason ${snapshot.reason})."
                DownloadManager.STATUS_SUCCESSFUL -> {
                    downloadProgress = 1f
                    pageStatus = "Download completed. Saved in Downloads/LinkTube."
                    activeDownloadId = null
                    break
                }
                DownloadManager.STATUS_FAILED -> {
                    pageStatus = "Download failed (Android reason ${snapshot.reason}). Check that the media link is public and directly downloadable."
                    activeDownloadId = null
                    break
                }
                else -> pageStatus = "Checking download status…"
            }
            delay(650)
        }
    }

    val selectedCandidate = candidates.firstOrNull { it.url == selectedUrl }

    Column(
        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        LinkTubeBlackHoleAnimation()
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text("VIDEO DOWNLOADER", color = Color(0xFF65B5FF), fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.4.sp)
            Text("Save accessible videos", color = DownloaderText, fontSize = 21.sp, fontWeight = FontWeight.Bold)
            Text("Choose from the media sources the webpage actually makes available.", color = DownloaderMuted, fontSize = 12.sp)
        }

        OutlinedTextField(
            value = address,
            onValueChange = { address = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Video URL", color = DownloaderMuted) },
            placeholder = { Text("Paste a direct media or webpage URL", color = DownloaderMuted) },
            singleLine = true,
            shape = RoundedCornerShape(13.dp),
            colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                focusedTextColor = DownloaderText,
                unfocusedTextColor = DownloaderText,
                focusedBorderColor = Color(0xFF3297FF),
                unfocusedBorderColor = Color(0xFF31435E),
                cursorColor = Color(0xFF69B8FF),
                focusedLabelColor = Color(0xFF69B8FF),
                unfocusedLabelColor = DownloaderMuted
            )
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                enabled = !working,
                onClick = {
                    val normalized = normalizeLinkTubeMediaUrl(address)
                    if (normalized == null) {
                        pageStatus = "Enter a valid public HTTP or HTTPS URL."
                    } else if (isYouTubePageUrl(normalized)) {
                        candidates.clear()
                        selectedUrl = null
                        pageStatus = "YouTube does not expose a direct downloadable media file here. Open this video in YouTube and use its official Download option when available. LinkTube can download public direct MP4/WebM files you have permission to save."
                    } else {
                        candidates.clear()
                        selectedUrl = null
                        working = true
                        pageStatus = "Checking the link…"
                        scope.launch {
                            val candidate = withContext(Dispatchers.IO) { probeDirectMediaUrl(normalized) }
                            working = false
                            if (candidate != null) {
                                addCandidate(candidate)
                            } else {
                                pageStatus = "No direct media response found. Checking whether the page exposes an HTML5 video source…"
                                browser.loadUrl(normalized)
                            }
                        }
                    }
                },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = DownloaderBlue)
            ) { Text(if (working) "CHECKING…" else "CHECK LINK", fontSize = 12.sp, fontWeight = FontWeight.Bold) }
            OutlinedButton(
                enabled = !working,
                onClick = {
                    val normalized = normalizeLinkTubeMediaUrl(address)
                    if (normalized == null) {
                        pageStatus = "Enter a valid public HTTP or HTTPS URL."
                    } else if (isYouTubePageUrl(normalized)) {
                        pageStatus = "YouTube downloads must use YouTube’s own Download feature when offered. Protected YouTube streams are not extracted by LinkTube."
                    } else {
                        candidates.clear()
                        selectedUrl = null
                        pageStatus = "Opening page and scanning exposed video sources…"
                        browser.loadUrl(normalized)
                    }
                },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(10.dp)
            ) { Text("OPEN PAGE", fontSize = 12.sp, fontWeight = FontWeight.Bold) }
        }

        Button(
            enabled = activeDownloadId == null,
            onClick = {
                val candidate = selectedCandidate
                if (candidate == null) {
                    pageStatus = if (isYouTubePageUrl(address)) {
                        "YouTube does not provide a direct media file to this downloader. Use YouTube’s official Download option when available."
                    } else {
                        "Paste a public direct MP4/WebM link and tap CHECK LINK first, or open a page that exposes a direct HTML5 video source."
                    }
                    return@Button
                }
                val host = activity
                if (host == null) {
                    pageStatus = "Could not open the rewarded download action. Try again from the app screen."
                    return@Button
                }
                pageStatus = "Preparing download…"
                val started = LinkTubeAds.showRewarded(
                    host,
                    onRewardEarned = { _, _ ->
                        val id = enqueueLinkTubeDownload(context, candidate) { message ->
                            pageStatus = message
                        }
                        if (id != null) {
                            activeDownloadId = id
                            downloadProgress = 0f
                            downloadLabel = candidate.displayName ?: candidate.qualityLabel
                            pageStatus = "Download added to Android’s download queue."
                        }
                    },
                    onDismissedWithoutReward = {
                        pageStatus = "Reward not completed. Download was not started."
                    }
                )
                if (!started) {
                    pageStatus = "Rewarded ad is loading. Tap WATCH TO DOWNLOAD again when it is ready."
                }
            },
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = DownloaderBlue)
        ) {
            Text("▶  WATCH TO DOWNLOAD", fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
        }

        Surface(color = DownloaderPanel, shape = RoundedCornerShape(12.dp)) {
            Text(pageStatus, modifier = Modifier.fillMaxWidth().padding(12.dp), color = DownloaderMuted, fontSize = 12.sp)
        }

        if (candidates.isNotEmpty()) {
            Text("AVAILABLE DOWNLOADS", color = DownloaderText, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            candidates.forEachIndexed { index, candidate ->
                Surface(
                    color = if (selectedUrl == candidate.url) Color(0xFF152B49) else DownloaderPanel,
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        if (selectedUrl == candidate.url) Color(0xFF348DFF) else Color(0xFF28374D)
                    )
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = selectedUrl == candidate.url,
                            onClick = { selectedUrl = candidate.url }
                        )
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                candidate.qualityLabel.ifBlank { "Source ${index + 1}" },
                                color = DownloaderText,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                candidate.mimeType.ifBlank { candidate.displayName ?: Uri.parse(candidate.url).lastPathSegment ?: "Direct media file" },
                                color = DownloaderMuted,
                                fontSize = 10.sp,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        Button(
            enabled = activeDownloadId == null,
            onClick = {
                val candidate = selectedCandidate
                if (candidate == null) {
                    pageStatus = if (isYouTubePageUrl(address)) {
                        "YouTube does not provide a direct media file to this downloader. Use YouTube’s official Download option when available."
                    } else {
                        "Paste a public direct MP4/WebM link and tap CHECK LINK first, or open a page that exposes a direct HTML5 video source."
                    }
                    return@Button
                }
                val host = activity
                if (host == null) {
                    pageStatus = "Could not open the rewarded download action. Try again from the app screen."
                    return@Button
                }
                pageStatus = "Preparing download…"
                val started = LinkTubeAds.showRewarded(
                    host,
                    onRewardEarned = { _, _ ->
                        val id = enqueueLinkTubeDownload(context, candidate) { message ->
                            pageStatus = message
                        }
                        if (id != null) {
                            activeDownloadId = id
                            downloadProgress = 0f
                            downloadLabel = candidate.displayName ?: candidate.qualityLabel
                            pageStatus = "Download added to Android’s download queue."
                        }
                    },
                    onDismissedWithoutReward = {
                        pageStatus = "Reward not completed. Download was not started."
                    }
                )
                if (!started) {
                    pageStatus = "Rewarded ad is loading. Tap WATCH TO DOWNLOAD again when it is ready."
                }
            },
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = DownloaderBlue)
        ) {
            Text("▶  WATCH TO DOWNLOAD", fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
        }

        if (activeDownloadId != null || downloadProgress >= 1f) {
            Column(
                modifier = Modifier.fillMaxWidth().background(DownloaderPanel, RoundedCornerShape(12.dp)).padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(downloadLabel.ifBlank { "Current download" }, color = DownloaderText, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                LinearProgressIndicator(
                    progress = { downloadProgress },
                    modifier = Modifier.fillMaxWidth(),
                    color = Color(0xFF38A1FF),
                    trackColor = Color(0xFF2A3B55)
                )
                Text("${(downloadProgress * 100).toInt()}%  ·  ${pageStatus}", color = DownloaderMuted, fontSize = 11.sp)
            }
        }

        Text("PAGE SOURCE SCAN", color = DownloaderText, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        AndroidView(
            factory = { browser },
            modifier = Modifier.fillMaxWidth().height(230.dp).clip(RoundedCornerShape(12.dp))
        )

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
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp)
        ) { Text("REFRESH DOWNLOAD HISTORY", fontSize = 11.sp) }
        history.forEach { row ->
            Text(row, color = DownloaderMuted, fontSize = 11.sp)
        }
        Text(
            "Downloads are saved to Downloads/LinkTube. YouTube streams, DRM media, private streams and HLS/DASH playlists are not bypassed.",
            color = DownloaderMuted,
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

    Box(
        modifier = Modifier.fillMaxWidth().height(194.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(Color(0xFF050914)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(Modifier.fillMaxWidth().height(194.dp)) {
            drawRect(Brush.radialGradient(listOf(Color(0xFF172B4A), Color(0xFF0B1425), Color(0xFF050914))))
            for (i in 0 until 44) {
                val x = (i * 73 % size.width.toInt().coerceAtLeast(1)).toFloat()
                val y = (i * 41 % size.height.toInt().coerceAtLeast(1)).toFloat()
                drawCircle(Color.White.copy(alpha = if (i % 3 == 0) 0.50f else 0.22f), radius = if (i % 5 == 0) 1.5f else 0.8f, center = androidx.compose.ui.geometry.Offset(x, y))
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
            Text("LINKTUBE", color = Color.White.copy(alpha = 0.86f), fontSize = 8.sp, fontWeight = FontWeight.Bold, letterSpacing = 3.sp)
            Text("VIDEO DOWNLOADER", color = Color(0xFF9FB4D4), fontSize = 9.sp, letterSpacing = 1.6.sp)
        }
    }
}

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

private fun isYouTubePageUrl(value: String): Boolean {
    val host = runCatching { Uri.parse(value).host.orEmpty().lowercase(Locale.ROOT) }.getOrDefault("")
    return host == "youtu.be" ||
        host == "youtube.com" ||
        host.endsWith(".youtube.com") ||
        host == "youtube-nocookie.com" ||
        host.endsWith(".youtube-nocookie.com")
}

private fun isDownloadableDirectMedia(
    value: String,
    mimeType: String = "",
    displayName: String? = null
): Boolean {
    if (isYouTubePageUrl(value)) return false
    val path = runCatching { Uri.parse(value).path.orEmpty().lowercase(Locale.ROOT) }.getOrDefault("")
    if (path.endsWith(".m3u8") || path.endsWith(".mpd") || path.endsWith(".ts")) return false
    val extension = listOf(
        ".mp4", ".m4v", ".mov", ".webm", ".3gp",
        ".mp3", ".m4a", ".aac", ".wav", ".ogg", ".flac"
    ).any { path.endsWith(it) || displayName.orEmpty().lowercase(Locale.ROOT).endsWith(it) }
    val mime = mimeType.substringBefore(';').trim().lowercase(Locale.ROOT)
    if (mime.contains("mpegurl") || mime.contains("dash+xml")) return false
    return extension || mime.startsWith("video/") || mime.startsWith("audio/")
}

private fun probeDirectMediaUrl(value: String): LinkTubeMediaCandidate? {
    if (isYouTubePageUrl(value)) return null

    fun probe(method: String): LinkTubeMediaCandidate? {
        val connection = (URL(value).openConnection() as HttpURLConnection)
        return try {
            connection.requestMethod = method
            connection.instanceFollowRedirects = true
            connection.connectTimeout = 9000
            connection.readTimeout = 9000
            connection.setRequestProperty("User-Agent", "LinkTube Android")
            connection.setRequestProperty("Accept", "video/*,audio/*,application/octet-stream;q=0.9,*/*;q=0.5")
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
                    displayName = filename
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
        candidate.referrer?.let { request.addRequestHeader("Referer", it) }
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
