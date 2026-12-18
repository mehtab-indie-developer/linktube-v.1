package com.zgene.linktube

import android.app.DownloadManager
import android.content.Context
import android.net.Uri
import android.os.Environment
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import java.net.URL
import java.util.Locale

private data class LinkTubeMediaCandidate(
    val url: String,
    val width: Int = 0,
    val height: Int = 0,
    val mimeType: String = ""
) {
    val qualityLabel: String
        get() = if (width > 0 && height > 0) "${height}p (${width}×${height})" else "Original source"
}

/**
 * Downloads direct media URLs and HTML5 video sources exposed by a page.
 * Quality choices are shown only when the page exposes distinct source URLs.
 * This does not scrape private/protected streams or bypass DRM.
 */
@Composable
internal fun LinkTubeDownloaderScreen() {
    val context = LocalContext.current
    val activity = remember(context) { context.linkTubeActivity() }
    var address by remember { mutableStateOf("") }
    var pageStatus by remember { mutableStateOf("Paste a direct media link or open a page containing a downloadable HTML5 video.") }
    var history by remember { mutableStateOf(emptyList<String>()) }
    val candidates = remember { mutableStateListOf<LinkTubeMediaCandidate>() }
    var selectedUrl by remember { mutableStateOf<String?>(null) }

    fun addCandidate(candidate: LinkTubeMediaCandidate) {
        if (!isDirectMediaUrl(candidate.url)) return
        val existingIndex = candidates.indexOfFirst { it.url == candidate.url }
        if (existingIndex >= 0) {
            val old = candidates[existingIndex]
            candidates[existingIndex] = candidate.copy(
                width = maxOf(old.width, candidate.width),
                height = maxOf(old.height, candidate.height),
                mimeType = candidate.mimeType.ifBlank { old.mimeType }
            )
        } else {
            candidates.add(candidate)
        }
        if (selectedUrl == null) selectedUrl = candidate.url
        pageStatus = if (candidates.size > 1) {
            "${candidates.size} accessible media sources found. Choose the source quality below."
        } else {
            "Video detected. Only the source actually exposed by this page is listed."
        }
    }

    val browser = remember(context) {
        WebView(context).apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.mediaPlaybackRequiresUserGesture = true
            settings.allowFileAccess = false
            settings.allowContentAccess = true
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
                                mimeType = mimeType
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
                }

                override fun onPageFinished(view: WebView, url: String) {
                    super.onPageFinished(view, url)
                    pageStatus = "Page loaded. Checking for accessible HTML5 video sources…"
                    val scanScript = """
                        (function() {
                          function scan() {
                            document.querySelectorAll('video').forEach(function(v) {
                              var w = v.videoWidth || 0;
                              var h = v.videoHeight || 0;
                              if (v.currentSrc) LinkTubeMedia.onMediaFound(v.currentSrc, w, h, v.getAttribute('type') || '');
                              if (v.src && v.src !== v.currentSrc) LinkTubeMedia.onMediaFound(v.src, 0, 0, v.getAttribute('type') || '');
                              v.querySelectorAll('source').forEach(function(s) {
                                var sw = parseInt(s.getAttribute('width') || s.getAttribute('data-width') || '0', 10);
                                var sh = parseInt(s.getAttribute('height') || s.getAttribute('data-height') || '0', 10);
                                LinkTubeMedia.onMediaFound(s.src, sw, sh, s.type || '');
                              });
                            });
                          }
                          document.querySelectorAll('video').forEach(function(v) {
                            ['loadedmetadata', 'loadeddata', 'canplay'].forEach(function(eventName) {
                              v.addEventListener(eventName, scan);
                            });
                          });
                          scan();
                          setTimeout(scan, 1000);
                          setTimeout(scan, 3000);
                          return true;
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

    val selectedCandidate = candidates.firstOrNull { it.url == selectedUrl }

    Column(
        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            "Paste a direct video URL or open a webpage. LinkTube lists only direct media files the page exposes to its HTML5 player.",
            fontSize = 13.sp
        )
        OutlinedTextField(
            value = address,
            onValueChange = { address = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Video or webpage URL") },
            placeholder = { Text("https://…") },
            singleLine = true
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = {
                    val normalized = normalizeWebUrl(address)
                    if (normalized == null) {
                        pageStatus = "Enter a valid http or https URL."
                    } else {
                        candidates.clear()
                        selectedUrl = null
                        if (isDirectMediaUrl(normalized)) {
                            addCandidate(LinkTubeMediaCandidate(normalized))
                        } else {
                            pageStatus = "Opening page and checking for accessible HTML5 video…"
                            browser.loadUrl(normalized)
                        }
                    }
                },
                modifier = Modifier.weight(1f)
            ) { Text("CHECK LINK") }
            OutlinedButton(
                onClick = {
                    val normalized = normalizeWebUrl(address)
                    if (normalized == null) {
                        pageStatus = "Enter a valid http or https URL."
                    } else {
                        candidates.clear()
                        selectedUrl = null
                        pageStatus = "Opening page in LinkTube browser…"
                        browser.loadUrl(normalized)
                    }
                },
                modifier = Modifier.weight(1f)
            ) { Text("OPEN PAGE") }
        }

        Text(pageStatus, fontSize = 12.sp)
        if (candidates.isNotEmpty()) {
            Text("Available media sources", fontSize = 15.sp)
            candidates.forEachIndexed { index, candidate ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = selectedUrl == candidate.url,
                        onClick = { selectedUrl = candidate.url }
                    )
                    Column(Modifier.weight(1f)) {
                        Text(
                            if (candidates.size == 1) candidate.qualityLabel
                            else "Source ${index + 1} · ${candidate.qualityLabel}",
                            fontSize = 13.sp
                        )
                        Text(
                            candidate.mimeType.ifBlank { Uri.parse(candidate.url).lastPathSegment ?: "Direct media file" },
                            fontSize = 10.sp
                        )
                    }
                }
            }
            Text(
                "Only resolutions reported by the webpage are shown. Some pages expose just one source, and some platforms do not expose downloadable media.",
                fontSize = 11.sp
            )
            Button(
                enabled = selectedCandidate != null,
                onClick = {
                    val mediaUrl = selectedCandidate?.url ?: return@Button
                    val host = activity
                    if (host == null) {
                        pageStatus = "Unable to start download from this screen."
                    } else {
                        val started = LinkTubeAds.showRewarded(
                            host,
                            onRewardEarned = { _, _ ->
                                enqueueLinkTubeDownload(context, mediaUrl) { message ->
                                    pageStatus = message
                                }
                            },
                            onDismissedWithoutReward = {
                                pageStatus = "Reward not completed. Download was not started."
                            }
                        )
                        if (!started) pageStatus = "Rewarded ad is loading. Tap download again when it is ready."
                    }
                },
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) { Text("▶ Watch Ad & Download") }
            Text("Watch a full rewarded ad to start your download.", fontSize = 11.sp)
        }

        Text("Built-in browser", fontSize = 16.sp)
        AndroidView(
            factory = { browser },
            modifier = Modifier.fillMaxWidth().height(360.dp)
        )
        Text(
            "Downloads are saved in Downloads/LinkTube. Protected, DRM, private or platform-restricted streams are not bypassed.",
            fontSize = 11.sp
        )
        Button(
            onClick = {
                val manager = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
                val rows = mutableListOf<String>()
                manager.query(DownloadManager.Query()).use { cursor ->
                    val titleColumn = cursor.getColumnIndex(DownloadManager.COLUMN_TITLE)
                    val statusColumn = cursor.getColumnIndex(DownloadManager.COLUMN_STATUS)
                    while (cursor.moveToNext()) {
                        val title = cursor.getString(titleColumn) ?: "LinkTube download"
                        val state = when (cursor.getInt(statusColumn)) {
                            DownloadManager.STATUS_PENDING -> "Waiting"
                            DownloadManager.STATUS_RUNNING -> "Downloading"
                            DownloadManager.STATUS_PAUSED -> "Paused"
                            DownloadManager.STATUS_SUCCESSFUL -> "Completed"
                            else -> "Failed"
                        }
                        rows.add("$title · $state")
                    }
                }
                history = rows
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("REFRESH DOWNLOAD HISTORY") }
        history.forEach { Text(it, fontSize = 12.sp) }
    }
}

private fun normalizeWebUrl(value: String): String? {
    val raw = value.trim()
    if (raw.isEmpty()) return null
    val candidate = if (raw.startsWith("http://", true) || raw.startsWith("https://", true)) raw else "https://$raw"
    return runCatching {
        val parsed = URL(candidate)
        if (parsed.protocol !in listOf("http", "https") || parsed.host.isBlank()) null else parsed.toString()
    }.getOrNull()
}

private fun isDirectMediaUrl(value: String): Boolean {
    val path = runCatching { Uri.parse(value).path.orEmpty().lowercase(Locale.ROOT) }.getOrDefault("")
    return listOf(".mp4", ".m4v", ".webm", ".3gp", ".mp3", ".m4a", ".aac", ".wav", ".ogg").any { path.endsWith(it) }
}

private fun enqueueLinkTubeDownload(context: Context, mediaUrl: String, report: (String) -> Unit) {
    if (!isDirectMediaUrl(mediaUrl) || normalizeWebUrl(mediaUrl) == null) {
        report("This page did not expose a direct downloadable media file.")
        return
    }
    runCatching {
        val uri = Uri.parse(mediaUrl)
        val rawName = uri.lastPathSegment?.takeIf { it.isNotBlank() } ?: "linktube_media.mp4"
        val safeName = rawName.replace(Regex("[^A-Za-z0-9._-]"), "_").take(100)
        val request = DownloadManager.Request(uri)
            .setTitle(safeName)
            .setDescription("Downloading with LinkTube")
            .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
            .setAllowedOverMetered(true)
            .setAllowedOverRoaming(false)
            .setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS + "/LinkTube", safeName)
        val manager = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
        manager.enqueue(request)
        report("Download queued. Check Android notifications for progress and completion.")
    }.onFailure {
        report("Could not start download: ${it.message ?: "unknown error"}")
    }
}
