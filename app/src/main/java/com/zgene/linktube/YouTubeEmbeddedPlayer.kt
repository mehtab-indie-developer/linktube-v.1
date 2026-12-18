package com.zgene.linktube

import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.view.View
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView

/**
 * Loads YouTube's official embedded player directly in the WebView.
 *
 * YouTube requires WebView API clients to send a fully-qualified HTTPS Referer
 * identifying the app. We use loadUrl(..., additionalHttpHeaders), as documented
 * for WebViews that load the embed URL directly without a local HTML wrapper.
 */
@SuppressLint("JavascriptInterface")
@Composable
internal fun YouTubeEmbeddedPlayer(
    url: String,
    modifier: Modifier = Modifier
) {
    val videoId = youtubeVideoId(url) ?: return
    val context = LocalContext.current
    // Load YouTube as the WebView main document (no nested iframe wrapper).
    // YouTube requires the installed Android app ID in the HTTP Referer header.
    val embedUrl = remember(videoId) {
        Uri.Builder()
            .scheme("https")
            .authority("www.youtube.com")
            .appendPath("embed")
            .appendPath(videoId)
            .appendQueryParameter("autoplay", "0")
            .appendQueryParameter("playsinline", "1")
            .appendQueryParameter("controls", "1")
            .appendQueryParameter("rel", "0")
            .build()
            .toString()
    }
    val appReferer = remember(context) { "https://${context.packageName.lowercase()}" }
    val requestHeaders = remember(appReferer) { mapOf("Referer" to appReferer) }
    val loadErrorState = remember(videoId) { mutableStateOf<String?>(null) }
    val loadError = loadErrorState.value

    val webView = remember(context, videoId) {
        WebView(context).apply {
            tag = videoId
            setBackgroundColor(android.graphics.Color.BLACK)
            isFocusable = true
            isFocusableInTouchMode = true
            overScrollMode = View.OVER_SCROLL_NEVER
            isVerticalScrollBarEnabled = false
            isHorizontalScrollBarEnabled = false

            settings.javaScriptEnabled = true
            settings.javaScriptCanOpenWindowsAutomatically = true
            settings.loadsImagesAutomatically = true
            settings.useWideViewPort = true
            settings.loadWithOverviewMode = true
            settings.domStorageEnabled = true
            settings.mediaPlaybackRequiresUserGesture = true
            settings.mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
            settings.setSupportMultipleWindows(false)
            settings.allowFileAccess = false
            settings.allowContentAccess = true

            CookieManager.getInstance().setAcceptCookie(true)
            CookieManager.getInstance().setAcceptThirdPartyCookies(this, true)

            webChromeClient = WebChromeClient()
            webViewClient = object : WebViewClient() {
                override fun onPageStarted(
                    view: WebView?,
                    pageUrl: String?,
                    favicon: android.graphics.Bitmap?
                ) {
                    loadErrorState.value = null
                }

                override fun onReceivedError(
                    view: WebView?,
                    request: android.webkit.WebResourceRequest?,
                    error: android.webkit.WebResourceError?
                ) {
                    if (request?.isForMainFrame == true) {
                        loadErrorState.value = "YouTube could not load this player. Check your internet connection and retry."
                    }
                }

                override fun onReceivedHttpError(
                    view: WebView?,
                    request: android.webkit.WebResourceRequest?,
                    errorResponse: android.webkit.WebResourceResponse?
                ) {
                    if (request?.isForMainFrame == true && (errorResponse?.statusCode ?: 0) >= 400) {
                        loadErrorState.value = "YouTube returned an HTTP error while loading the player."
                    }
                }
            }

            loadUrl(embedUrl, requestHeaders)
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
        key(videoId) {
            AndroidView(
                factory = { webView },
                update = { view ->
                    if (view.tag != videoId) {
                        view.tag = videoId
                        loadErrorState.value = null
                        view.loadUrl(embedUrl, requestHeaders)
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
        }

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
                    loadErrorState.value = null
                    webView.loadUrl(embedUrl, requestHeaders)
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
