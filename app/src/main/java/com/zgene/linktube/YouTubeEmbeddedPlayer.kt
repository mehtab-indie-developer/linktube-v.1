package com.zgene.linktube

import android.content.Intent
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.webkit.CookieManager
import android.webkit.JavascriptInterface
import androidx.annotation.Keep
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView

/**
 * Receives official YouTube IFrame Player API callbacks on the Android main thread.
 * Player states: -1 unstarted, 0 ended, 1 playing, 2 paused, 3 buffering, 5 cued.
 */
@Keep
class LinkTubeYouTubePlaybackBridge(
    private val onStateChanged: (Int) -> Unit,
    private val onPlayerError: (Int) -> Unit
) {
    @JavascriptInterface
    fun onPlayerStateChanged(state: Int) {
        Handler(Looper.getMainLooper()).post { onStateChanged(state) }
    }

    @JavascriptInterface
    fun onPlayerError(errorCode: Int) {
        Handler(Looper.getMainLooper()).post { onPlayerError(errorCode) }
    }
}

/**
 * Official YouTube embedded player with pause/resume event observation.
 * The original YouTube iframe is created directly from its embed URL; the
 * IFrame API attaches to that existing iframe rather than replacing it.
 */
@Composable
internal fun YouTubeEmbeddedPlayer(
    url: String,
    modifier: Modifier = Modifier,
    onPlaybackStateChanged: ((Int) -> Unit)? = null
) {
    val videoId = youtubeVideoId(url) ?: return
    val context = LocalContext.current
    val latestPlaybackCallback = rememberUpdatedState(onPlaybackStateChanged)
    var loadError by remember(videoId) { mutableStateOf<String?>(null) }
    var playerErrorCode by remember(videoId) { mutableStateOf<Int?>(null) }
    val appOrigin = remember(context) { "https://${context.packageName}/" }
    val bridge = remember(context, videoId) {
        LinkTubeYouTubePlaybackBridge(
            onStateChanged = { state -> latestPlaybackCallback.value?.invoke(state) },
            onPlayerError = { code -> playerErrorCode = code }
        )
    }
    val requestHeaders = remember(appOrigin) { mapOf("Referer" to appOrigin) }
    val html = remember(videoId, appOrigin) { youtubePlayerHtml(videoId, appOrigin) }

    val webView = remember(context, videoId) {
        WebView(context).apply {
            tag = videoId
            setBackgroundColor(android.graphics.Color.BLACK)
            isVerticalScrollBarEnabled = false
            isHorizontalScrollBarEnabled = false
            settings.javaScriptEnabled = true
            settings.javaScriptCanOpenWindowsAutomatically = true
            settings.loadsImagesAutomatically = true
            settings.useWideViewPort = true
            settings.loadWithOverviewMode = true
            settings.domStorageEnabled = true
            settings.mediaPlaybackRequiresUserGesture = false
            settings.mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
            settings.setSupportMultipleWindows(false)
            settings.allowFileAccess = false
            settings.allowContentAccess = true
            CookieManager.getInstance().setAcceptCookie(true)
            CookieManager.getInstance().setAcceptThirdPartyCookies(this, true)
            addJavascriptInterface(bridge, "LinkTubePlaybackBridge")
            webChromeClient = WebChromeClient()
            webViewClient = object : WebViewClient() {
                override fun onPageStarted(
                    view: WebView?,
                    pageUrl: String?,
                    favicon: android.graphics.Bitmap?
                ) {
                    loadError = null
                    playerErrorCode = null
                }

                override fun onReceivedError(
                    view: WebView?,
                    request: android.webkit.WebResourceRequest?,
                    error: android.webkit.WebResourceError?
                ) {
                    if (request?.isForMainFrame == true) {
                        loadError = "YouTube could not load this player. Check your internet connection and retry."
                    }
                }

                override fun onReceivedHttpError(
                    view: WebView?,
                    request: android.webkit.WebResourceRequest?,
                    errorResponse: android.webkit.WebResourceResponse?
                ) {
                    if (request?.isForMainFrame == true && (errorResponse?.statusCode ?: 0) >= 400) {
                        loadError = "YouTube returned an HTTP error while loading the player."
                    }
                }
            }
            loadDataWithBaseURL(appOrigin, html, "text/html", "UTF-8", null)
        }
    }

    DisposableEffect(webView) {
        onDispose {
            runCatching { webView.stopLoading() }
            runCatching { webView.loadUrl("about:blank") }
            runCatching { webView.destroy() }
        }
    }

    Box(modifier = modifier.background(Color.Black)) {
        AndroidView(
            factory = { webView },
            update = { view ->
                if (view.tag != videoId) {
                    view.tag = videoId
                    loadError = null
                    playerErrorCode = null
                    view.loadDataWithBaseURL(appOrigin, html, "text/html", "UTF-8", null)
                }
            },
            modifier = Modifier.fillMaxSize()
        )

        if (loadError != null || playerErrorCode != null) {
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                val message = loadError ?: when (playerErrorCode) {
                    2 -> "YouTube rejected the video URL (error 2)."
                    5 -> "This video cannot be played in the embedded HTML5 player (error 5)."
                    100 -> "This YouTube video was removed or is private (error 100)."
                    101, 150 -> "The video owner does not allow playback in embedded players (error $playerErrorCode)."
                    153 -> "YouTube did not receive LinkTube's app identity (error 153)."
                    else -> "YouTube player error ${playerErrorCode}."
                }
                Text(
                    text = message.orEmpty(),
                    color = Color.White,
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(modifier = Modifier.height(10.dp))
                Button(onClick = {
                    loadError = null
                    playerErrorCode = null
                    webView.loadDataWithBaseURL(appOrigin, html, "text/html", "UTF-8", null)
                }) {
                    Text("Retry YouTube player")
                }
                Button(onClick = {
                    runCatching {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                    }
                }) {
                    Text("Open in YouTube")
                }
            }
        }
    }
}

private fun youtubePlayerHtml(videoId: String, appOrigin: String): String {
    val encodedOrigin = Uri.encode(appOrigin.trimEnd('/'))
    return """
        <!doctype html>
        <html>
        <head>
          <meta name="referrer" content="strict-origin-when-cross-origin">
          <meta name="viewport" content="width=device-width, initial-scale=1, maximum-scale=1">
          <style>
            html, body, #player {
              margin: 0;
              padding: 0;
              width: 100%;
              height: 100%;
              overflow: hidden;
              background: #000;
            }
            #player {
              position: relative;
              min-width: 200px;
              min-height: 200px;
            }
            #player iframe {
              position: absolute;
              inset: 0;
              width: 100%;
              height: 100%;
              border: 0;
            }
          </style>
        </head>
        <body>
          <iframe
            id="player"
            title="YouTube video player"
            src="https://www.youtube.com/embed/$videoId?autoplay=1&amp;playsinline=1&amp;controls=1&amp;rel=0&amp;enablejsapi=1&amp;origin=$encodedOrigin"
            frameborder="0"
            allow="autoplay; encrypted-media; gyroscope; picture-in-picture; web-share"
            referrerpolicy="strict-origin-when-cross-origin"
            allowfullscreen>
          </iframe>
          <script>
            var player;
            function onYouTubeIframeAPIReady() {
              player = new YT.Player('player', {
                events: {
                  onStateChange: function(event) {
                    if (window.LinkTubePlaybackBridge) {
                      window.LinkTubePlaybackBridge.onPlayerStateChanged(event.data);
                    }
                  },
                  onError: function(event) {
                    if (window.LinkTubePlaybackBridge) {
                      window.LinkTubePlaybackBridge.onPlayerError(event.data);
                    }
                  }
                }
              });
            }
            var tag = document.createElement('script');
            tag.src = 'https://www.youtube.com/iframe_api';
            var firstScriptTag = document.getElementsByTagName('script')[0];
            firstScriptTag.parentNode.insertBefore(tag, firstScriptTag);
          </script>
        </body>
        </html>
    """.trimIndent()
}

internal fun youtubeVideoId(rawUrl: String?): String? {
    val value = rawUrl?.trim()?.takeIf { it.isNotEmpty() } ?: return null
    val uri = runCatching { Uri.parse(value) }.getOrNull() ?: return null
    val host = uri.host?.lowercase().orEmpty()
    val path = uri.path.orEmpty()

    val id = when {
        host == "youtu.be" -> path.trim('/').substringBefore('/')
        path.startsWith("/shorts/") -> path.removePrefix("/shorts/").substringBefore('/')
        path.startsWith("/embed/") -> path.removePrefix("/embed/").substringBefore('/')
        path.startsWith("/live/") -> path.removePrefix("/live/").substringBefore('/')
        host == "youtube.com" || host.endsWith(".youtube.com") ||
            host == "youtube-nocookie.com" || host.endsWith(".youtube-nocookie.com") ->
            uri.getQueryParameter("v")
        else -> null
    }?.trim()?.takeIf { it.matches(Regex("[A-Za-z0-9_-]{11}")) }

    return id
}

internal fun youtubeThumbnailUrl(rawUrl: String?): String? =
    youtubeVideoId(rawUrl)?.let { "https://i.ytimg.com/vi/$it/hqdefault.jpg" }
