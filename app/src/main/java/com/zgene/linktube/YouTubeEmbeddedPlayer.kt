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
 * Receives official YouTube IFrame Player API state changes and dispatches
 * them onto the Android main thread before updating Compose state.
 */
@Keep
class LinkTubeYouTubePlaybackBridge(
    private val onStateChanged: (Int) -> Unit
) {
    @JavascriptInterface
    fun onPlayerStateChanged(state: Int) {
        Handler(Looper.getMainLooper()).post {
            onStateChanged(state)
        }
    }
}

/**
 * Loads the official YouTube embedded player and observes its playback state.
 * The YouTube player and its controls remain inside the unmodified player frame.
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
    val appOrigin = remember(context) { "https://${context.packageName}" }
    val requestHeaders = remember(appOrigin) { mapOf("Referer" to appOrigin) }
    var loadError by remember(videoId) { mutableStateOf<String?>(null) }

    val playbackBridge = remember(context, videoId) {
        LinkTubeYouTubePlaybackBridge { state ->
            latestPlaybackCallback.value?.invoke(state)
        }
    }

    val playerHtml = remember(videoId, appOrigin) {
        youtubePlayerHtml(videoId, appOrigin)
    }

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
            addJavascriptInterface(playbackBridge, "LinkTubePlaybackBridge")
            webChromeClient = WebChromeClient()
            webViewClient = object : WebViewClient() {
                override fun onPageStarted(
                    view: WebView?,
                    pageUrl: String?,
                    favicon: android.graphics.Bitmap?
                ) {
                    loadError = null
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
            loadDataWithBaseURL(
                appOrigin,
                playerHtml,
                "text/html",
                "UTF-8",
                null
            )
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
                    view.loadDataWithBaseURL(
                        appOrigin,
                        playerHtml,
                        "text/html",
                        "UTF-8",
                        null
                    )
                }
            },
            modifier = Modifier.fillMaxSize()
        )

        if (loadError != null) {
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = loadError.orEmpty(),
                    color = Color.White,
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(modifier = Modifier.height(10.dp))
                Button(onClick = {
                    loadError = null
                    webView.loadDataWithBaseURL(
                        appOrigin,
                        playerHtml,
                        "text/html",
                        "UTF-8",
                        null
                    )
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
    val safeOrigin = appOrigin.replace("'", "")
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
          <div id="player"></div>
          <script>
            function onYouTubeIframeAPIReady() {
              new YT.Player('player', {
                width: '100%',
                height: '100%',
                videoId: '$videoId',
                playerVars: {
                  autoplay: 1,
                  playsinline: 1,
                  controls: 1,
                  rel: 0,
                  origin: '$safeOrigin'
                },
                events: {
                  onStateChange: function(event) {
                    if (window.LinkTubePlaybackBridge) {
                      window.LinkTubePlaybackBridge.onPlayerStateChanged(event.data);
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
