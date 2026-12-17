package com.zgene.linktube

import android.net.Uri
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView

/**
 * Official YouTube embedded-player wrapper.
 *
 * LinkTube displays the unmodified YouTube player with its own controls and branding.
 * Playback starts when a user opens a video; LinkTube UI stays outside the YouTube player.
 */
@Composable
internal fun YouTubeEmbeddedPlayer(
    url: String,
    modifier: Modifier = Modifier
) {
    val videoId = youtubeVideoId(url) ?: return
    val context = LocalContext.current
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
            CookieManager.getInstance().setAcceptCookie(true)
            CookieManager.getInstance().setAcceptThirdPartyCookies(this, true)
            settings.setSupportMultipleWindows(false)
            webChromeClient = WebChromeClient()
            webViewClient = WebViewClient()
            val html = """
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
                  <div id="player">
                    <iframe
                      src="https://www.youtube.com/embed/$videoId?autoplay=1&amp;playsinline=1&amp;rel=0&amp;controls=1&amp;enablejsapi=1&amp;origin=https%3A%2F%2Fcom.zgene.linktube"
                      title="YouTube video player"
                      frameborder="0"
                      allow="autoplay; encrypted-media; gyroscope; picture-in-picture; web-share"
                      referrerpolicy="strict-origin-when-cross-origin"
                      allowfullscreen>
                    </iframe>
                  </div>
                </body>
                </html>
            """.trimIndent()
            loadDataWithBaseURL(
                "https://com.zgene.linktube/",
                html,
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
                val html = """
                    <!doctype html>
                    <html>
                    <head>
                      <meta name="referrer" content="strict-origin-when-cross-origin">
                  <meta name="viewport" content="width=device-width, initial-scale=1, maximum-scale=1">
                      <style>
                        html, body, #player { margin:0; padding:0; width:100%; height:100%; overflow:hidden; background:#000; }
                        iframe { position:absolute; inset:0; width:100%; height:100%; border:0; }
                      </style>
                    </head>
                    <body>
                      <div id="player">
                        <iframe
                          src="https://www.youtube.com/embed/$videoId?autoplay=1&amp;playsinline=1&amp;rel=0&amp;controls=1&amp;enablejsapi=1&amp;origin=https%3A%2F%2Fcom.zgene.linktube"
                          title="YouTube video player"
                          frameborder="0"
                          allow="autoplay; encrypted-media; gyroscope; picture-in-picture; web-share"
                          referrerpolicy="strict-origin-when-cross-origin"
                          allowfullscreen>
                        </iframe>
                      </div>
                    </body>
                    </html>
                """.trimIndent()
                view.loadDataWithBaseURL("https://com.zgene.linktube/", html, "text/html", "UTF-8", null)
            }
        },
        modifier = modifier
    )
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
        host.endsWith("youtube.com") || host.endsWith("youtube-nocookie.com") -> uri.getQueryParameter("v")
        else -> null
    }?.trim()?.takeIf { it.matches(Regex("[A-Za-z0-9_-]{11}")) }

    return id
}

internal fun youtubeThumbnailUrl(rawUrl: String?): String? =
    youtubeVideoId(rawUrl)?.let { "https://i.ytimg.com/vi/$it/hqdefault.jpg" }
