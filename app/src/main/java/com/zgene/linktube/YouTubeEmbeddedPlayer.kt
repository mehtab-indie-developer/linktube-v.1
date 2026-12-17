package com.zgene.linktube

import android.net.Uri
import android.webkit.CookieManager
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView

/**
 * Receives playback-state events from the official YouTube IFrame Player API.
 * JavaScript callbacks are dispatched onto Android's main thread before reaching Compose.
 */
internal class YouTubePlaybackBridge(
    private val onStateChanged: (Int) -> Unit
) {
    @JavascriptInterface
    fun onPlayerStateChanged(state: Int) {
        android.os.Handler(android.os.Looper.getMainLooper()).post {
            onStateChanged(state)
        }
    }
}

/**
 * Official YouTube IFrame Player wrapper.
 *
 * LinkTube leaves the YouTube player and its controls intact. The IFrame API is
 * used only to observe playback state so LinkTube can react to a user pause.
 */
@Composable
internal fun YouTubeEmbeddedPlayer(
    url: String,
    modifier: Modifier = Modifier,
    onPlaybackStateChanged: ((Int) -> Unit)? = null
) {
    val videoId = youtubeVideoId(url) ?: return
    val context = LocalContext.current
    val latestStateCallback by rememberUpdatedState(onPlaybackStateChanged)
    val bridge = remember(context, videoId) {
        YouTubePlaybackBridge { state -> latestStateCallback?.invoke(state) }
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
            CookieManager.getInstance().setAcceptCookie(true)
            CookieManager.getInstance().setAcceptThirdPartyCookies(this, true)
            addJavascriptInterface(bridge, "LinkTubePlaybackBridge")
            webChromeClient = WebChromeClient()
            webViewClient = WebViewClient()
            loadDataWithBaseURL(
                "https://com.zgene.linktube/",
                youtubePlayerHtml(videoId),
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

    AndroidView(
        factory = { webView },
        update = { view ->
            if (view.tag != videoId) {
                view.tag = videoId
                view.loadDataWithBaseURL(
                    "https://com.zgene.linktube/",
                    youtubePlayerHtml(videoId),
                    "text/html",
                    "UTF-8",
                    null
                )
            }
        },
        modifier = modifier
    )
}

private fun youtubePlayerHtml(videoId: String): String = """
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
        iframe {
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
              rel: 0,
              controls: 1,
              origin: 'https://com.zgene.linktube'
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
        host.endsWith("youtube.com") || host.endsWith("youtube-nocookie.com") -> uri.getQueryParameter("v")
        else -> null
    }?.trim()?.takeIf { it.matches(Regex("[A-Za-z0-9_-]{11}")) }

    return id
}

internal fun youtubeThumbnailUrl(rawUrl: String?): String? =
    youtubeVideoId(rawUrl)?.let { "https://i.ytimg.com/vi/$it/hqdefault.jpg" }
