package com.zgene.linktube

import android.annotation.SuppressLint
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.util.Log
import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.ConsoleMessage
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.media3.common.MediaItem
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import java.net.URI
import java.net.URLDecoder
import java.util.Locale
import kotlinx.coroutines.delay

private data class LinkTubeVideoTarget(
    val key: String,
    val platformName: String,
    val sourceUrl: String,
    val pageUrl: String? = null,
    val html: String? = null,
    val baseUrl: String? = null,
    val headers: Map<String, String> = emptyMap()
)

/**
 * Direct media files use LinkTube's native Media3 player. Third-party video
 * links use their provider's embedded player in this same Watch-page surface.
 */
@UnstableApi
@Composable
internal fun LinkTubeVideoPlayer(
    url: String,
    modifier: Modifier = Modifier
) {
    if (isDirectMediaUrl(url)) {
        LinkTubeDirectMediaPlayer(url = url, modifier = modifier)
    } else {
        LinkTubeEmbeddedWebPlayer(url = url, modifier = modifier)
    }
}

@UnstableApi
@Composable
private fun LinkTubeDirectMediaPlayer(
    url: String,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val exoPlayer = remember(url) {
        ExoPlayer.Builder(context).build().apply {
            setMediaItem(MediaItem.fromUri(url.trim()))
            // The rewarded-ad flow opens the watch page first; playback starts only
            // when the viewer presses Play in LinkTube's native player controls.
            playWhenReady = false
            prepare()
        }
    }
    DisposableEffect(exoPlayer) {
        onDispose { exoPlayer.release() }
    }
    AndroidView(
        modifier = modifier.background(Color.Black),
        factory = { viewContext ->
            (LayoutInflater.from(viewContext)
                .inflate(R.layout.linktube_video_player, null, false) as PlayerView).apply {
                setBackgroundColor(android.graphics.Color.BLACK)
                useController = true
                resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
                keepScreenOn = true
                this.player = exoPlayer
            }
        },
        update = { view ->
            if (view.player !== exoPlayer) view.player = exoPlayer
        }
    )
}

private fun isDirectMediaUrl(rawUrl: String): Boolean {
    val path = runCatching { Uri.parse(rawUrl.trim()).path.orEmpty() }.getOrDefault("")
    return path.substringAfterLast('.', "").lowercase(Locale.ROOT) in
        setOf("mp4", "m4v", "webm", "mov", "3gp")
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun LinkTubeEmbeddedWebPlayer(
    url: String,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val target = remember(url, context.packageName) {
        createLinkTubeVideoTarget(url)
    }
    val latestTarget = rememberUpdatedState(target)
    val webViewState = remember { mutableStateOf<WebView?>(null) }
    val loadErrorState = remember { mutableStateOf<String?>(null) }
    val youtubePlayerReadyState = remember(target.key) { mutableStateOf(false) }
    val youtubePlayerState = remember(target.key) { mutableStateOf<Int?>(null) }

    // Detect the exact failure the user sees: the API becomes ready, then the
    // embedded player never reports any video state and the view stays black.
    LaunchedEffect(target.key, youtubePlayerReadyState.value, youtubePlayerState.value) {
        if (target.platformName == "YouTube") {
            if (!youtubePlayerReadyState.value) {
                delay(18_000)
                if (!youtubePlayerReadyState.value && loadErrorState.value == null) {
                    loadErrorState.value =
                        "YouTube player did not initialize. The iframe API did not become ready."
                }
            } else if (youtubePlayerState.value == null || youtubePlayerState.value == -1) {
                delay(10_000)
                if (youtubePlayerReadyState.value &&
                    (youtubePlayerState.value == null || youtubePlayerState.value == -1) &&
                    loadErrorState.value == null
                ) {
                    loadErrorState.value =
                        "YouTube player is initialized, but playback is still UNSTARTED (state -1). The embedded video surface has not started. Dismiss this message and press Play to test it."
                }
            }
        }
    }
    val isFullscreen = remember { mutableStateOf(false) }
    val fullscreenView = remember { mutableStateOf<View?>(null) }
    val fullscreenCallback = remember { mutableStateOf<WebChromeClient.CustomViewCallback?>(null) }

    val hideFullscreen: () -> Unit = {
        fullscreenView.value?.let { view ->
            (view.parent as? ViewGroup)?.removeView(view)
        }
        fullscreenView.value = null
        webViewState.value?.visibility = View.VISIBLE
        val callback = fullscreenCallback.value
        fullscreenCallback.value = null
        callback?.onCustomViewHidden()
        isFullscreen.value = false
    }

    BackHandler(enabled = isFullscreen.value) {
        hideFullscreen()
    }

    DisposableEffect(Unit) {
        onDispose {
            fullscreenView.value?.let { view ->
                (view.parent as? ViewGroup)?.removeView(view)
            }
            fullscreenCallback.value?.onCustomViewHidden()
            fullscreenView.value = null
            fullscreenCallback.value = null
            webViewState.value?.let { webView ->
                runCatching { webView.stopLoading() }
                runCatching { webView.loadUrl("about:blank") }
                runCatching { webView.destroy() }
            }
            webViewState.value = null
        }
    }

    Box(modifier = modifier.background(Color.Black)) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { viewContext ->
                WebView(viewContext).apply {
                    tag = target.key
                    // Keep WebView on its default compositor layer. Forcing a separate
                    // hardware layer can leave embedded video surfaces black while audio plays.
                    setBackgroundColor(android.graphics.Color.BLACK)
                    isVerticalScrollBarEnabled = false
                    isHorizontalScrollBarEnabled = false
                    overScrollMode = View.OVER_SCROLL_NEVER
                    isFocusable = true
                    isFocusableInTouchMode = true

                    settings.javaScriptEnabled = true
                    settings.javaScriptCanOpenWindowsAutomatically = true
                    settings.loadsImagesAutomatically = true
                    settings.useWideViewPort = true
                    settings.loadWithOverviewMode = true
                    settings.domStorageEnabled = true
                    settings.databaseEnabled = true
                    settings.mediaPlaybackRequiresUserGesture = false
                    settings.mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                    settings.setSupportMultipleWindows(false)
                    settings.allowFileAccess = false
                    settings.allowContentAccess = true
                    settings.cacheMode = WebSettings.LOAD_DEFAULT

                    CookieManager.getInstance().setAcceptCookie(true)
                    CookieManager.getInstance().setAcceptThirdPartyCookies(this, true)

                    webChromeClient = object : WebChromeClient() {
                        override fun onConsoleMessage(consoleMessage: ConsoleMessage): Boolean {
                            val message = consoleMessage.message()
                            Log.d("LinkTubePlayer", message)

                            if (message.contains("LINKTUBE_YT_READY")) {
                                youtubePlayerReadyState.value = true
                                loadErrorState.value = null
                            }

                            val stateCode = Regex("LINKTUBE_YT_STATE:(-?\\d+)")
                                .find(message)
                                ?.groupValues
                                ?.getOrNull(1)
                            if (stateCode != null) {
                                youtubePlayerState.value = stateCode.toIntOrNull()
                                // Once YouTube reports any valid state, the video
                                // surface has answered; do not show the black-screen timeout.
                                loadErrorState.value = null
                            }

                            val scriptError = Regex("LINKTUBE_YT_SCRIPT_ERROR:(.*)")
                                .find(message)
                                ?.groupValues
                                ?.getOrNull(1)
                            if (!scriptError.isNullOrBlank()) {
                                loadErrorState.value = "YouTube player script failed: $scriptError"
                            }

                            val errorCode = Regex("LINKTUBE_YT_ERROR:(\\d+)")
                                .find(message)
                                ?.groupValues
                                ?.getOrNull(1)
                            if (errorCode != null) {
                                youtubePlayerReadyState.value = false
                                loadErrorState.value = when (errorCode) {
                                    "101", "150" ->
                                        "YouTube does not allow this video to be embedded (error $errorCode)."
                                    "153" ->
                                        "YouTube rejected the app identity or referrer (error 153)."
                                    "100" ->
                                        "This YouTube video is unavailable or private (error 100)."
                                    "2" ->
                                        "YouTube rejected the video ID or player settings (error 2)."
                                    "5" ->
                                        "YouTube could not play this video in the embedded HTML5 player (error 5)."
                                    else -> "YouTube player error $errorCode."
                                }
                            }
                            return true
                        }

                        override fun onShowCustomView(
                            view: View?,
                            callback: CustomViewCallback?
                        ) {
                            if (view == null || callback == null) return
                            if (fullscreenView.value != null) {
                                callback.onCustomViewHidden()
                                return
                            }
                            val decor = context.findActivity()?.window?.decorView as? ViewGroup
                            if (decor == null) {
                                callback.onCustomViewHidden()
                                return
                            }
                            (view.parent as? ViewGroup)?.removeView(view)
                            fullscreenView.value = view
                            fullscreenCallback.value = callback
                            this@apply.visibility = View.INVISIBLE
                            decor.addView(
                                view,
                                ViewGroup.LayoutParams(
                                    ViewGroup.LayoutParams.MATCH_PARENT,
                                    ViewGroup.LayoutParams.MATCH_PARENT
                                )
                            )
                            isFullscreen.value = true
                        }

                        override fun onHideCustomView() {
                            hideFullscreen()
                        }
                    }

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
                                val detail = error?.description?.toString()?.takeIf { it.isNotBlank() }
                                loadErrorState.value = latestTarget.value.platformName +
                                    " could not load this page" +
                                    (detail?.let { ": $it" } ?: ". Check your connection.")
                            }
                        }

                        override fun onReceivedHttpError(
                            view: WebView?,
                            request: android.webkit.WebResourceRequest?,
                            errorResponse: android.webkit.WebResourceResponse?
                        ) {
                            if (request?.isForMainFrame == true &&
                                (errorResponse?.statusCode ?: 0) >= 400
                            ) {
                                val status = errorResponse?.statusCode
                                loadErrorState.value = latestTarget.value.platformName +
                                    " returned HTTP $status while loading the player page."
                            }
                        }
                    }

                    // Start navigation after AndroidView attaches this WebView to
                    // the real view hierarchy. Starting before attachment can leave
                    // hardware video surfaces black while audio continues.
                    webViewState.value = this
                    post {
                        if (isAttachedToWindow) {
                            loadLinkTubeTarget(this, target)
                        } else {
                            addOnAttachStateChangeListener(object : View.OnAttachStateChangeListener {
                                override fun onViewAttachedToWindow(view: View) {
                                    view.removeOnAttachStateChangeListener(this)
                                    loadLinkTubeTarget(this@apply, target)
                                }

                                override fun onViewDetachedFromWindow(view: View) = Unit
                            })
                        }
                    }
                }
            },
            update = { view ->
                if (view.tag != target.key) {
                    view.tag = target.key
                    loadErrorState.value = null
                    view.post { loadLinkTubeTarget(view, target) }
                }
            }
        )

        val error = loadErrorState.value
        if (target.platformName == "YouTube" && !youtubePlayerReadyState.value && error == null) {
            Column(
                modifier = Modifier.align(Alignment.Center).padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                CircularProgressIndicator(color = Color.White)
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    "Connecting to YouTube...",
                    color = Color.White,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
        if (error != null) {
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = error,
                    color = Color.White,
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(modifier = Modifier.height(10.dp))
                if (error.contains("UNSTARTED (state -1)")) {
                    Button(onClick = { loadErrorState.value = null }) {
                        Text("Dismiss and press Play")
                    }
                }
                Button(onClick = {
                    loadErrorState.value = null
                    youtubePlayerReadyState.value = false
                    youtubePlayerState.value = null
                    webViewState.value?.let { loadLinkTubeTarget(it, target) }
                }) {
                    Text("Retry video")
                }
                if (target.pageUrl != null || target.html != null) {
                    Button(onClick = {
                        loadErrorState.value = null
                        webViewState.value?.loadUrl(target.sourceUrl)
                    }) {
                        Text("Try original platform page in LinkTube")
                    }
                }
                Button(onClick = {
                    runCatching {
                        context.startActivity(
                            Intent(Intent.ACTION_VIEW, Uri.parse(target.sourceUrl))
                        )
                    }
                }) {
                    Text("Open in " + target.platformName)
                }
            }
        }
    }
}

/**
 * Gives each provider's official embed a predictable, full-size video surface.
 * The provider still owns playback, privacy checks, and embed permissions.
 */
private fun platformPlayerHtml(playerUrl: String, title: String): String {
    return """
        <!doctype html>
        <html>
        <head>
          <meta name="viewport" content="width=device-width, initial-scale=1, maximum-scale=1">
          <meta name="referrer" content="strict-origin-when-cross-origin">
          <style>
            html, body {
              width: 100%; height: 100%; margin: 0; padding: 0;
              overflow: hidden; background: #000;
            }
            iframe {
              position: absolute; inset: 0; width: 100%; height: 100%;
              border: 0; background: #000;
            }
          </style>
        </head>
        <body>
          <iframe
            src="$playerUrl"
            title="$title"
            loading="eager"
            allow="accelerometer; autoplay; clipboard-write; encrypted-media; fullscreen; gyroscope; picture-in-picture; web-share"
            referrerpolicy="strict-origin-when-cross-origin"
            allowfullscreen>
          </iframe>
        </body>
        </html>
    """.trimIndent()
}

private fun loadLinkTubeTarget(webView: WebView, target: LinkTubeVideoTarget) {
    if (target.html != null) {
        webView.loadDataWithBaseURL(
            target.baseUrl,
            target.html,
            "text/html",
            "UTF-8",
            null
        )
    } else {
        val destination = target.pageUrl ?: target.sourceUrl
        if (target.headers.isEmpty()) {
            webView.loadUrl(destination)
        } else {
            webView.loadUrl(destination, target.headers)
        }
    }
}

private fun createLinkTubeVideoTarget(
    rawUrl: String
): LinkTubeVideoTarget {
    val sourceUrl = rawUrl.trim()
    val uri = runCatching { Uri.parse(sourceUrl) }.getOrNull()
    val host = uri?.host?.lowercase(Locale.ROOT).orEmpty()
    val path = uri?.path.orEmpty()
    val segments = uri?.pathSegments.orEmpty()

    if (uri == null || (uri.scheme != "https" && uri.scheme != "http") || host.isBlank()) {
        return LinkTubeVideoTarget(
            key = "invalid:" + sourceUrl,
            platformName = "Video",
            sourceUrl = sourceUrl
        )
    }

    val youtubeId = youtubeVideoId(sourceUrl)
    if (youtubeId != null) {
        val appOrigin = "https://${BuildConfig.APPLICATION_ID.lowercase(Locale.ROOT)}"
        // loadDataWithBaseURL sends this app-ID URL as Referer for subresources.
        // Use the documented IFrame API pattern: it creates the iframe inside
        // this div, instead of attaching the API to a separately-created iframe.
        val html = """
            <!doctype html>
            <html>
            <head>
              <meta name="viewport" content="width=device-width, initial-scale=1, maximum-scale=1">
              <meta name="referrer" content="strict-origin-when-cross-origin">
              <style>
                html, body {
                  position: relative; width: 100%; height: 100%; margin: 0;
                  padding: 0; overflow: hidden; background: #000;
                }
                #player {
                  position: absolute; inset: 0; width: 100%; height: 100%;
                  border: 0; background: #000;
                }
                #player iframe {
                  position: absolute; inset: 0; width: 100%; height: 100%;
                  border: 0; background: #000;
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
                    videoId: '$youtubeId',
                    playerVars: {
                      autoplay: 0,
                      controls: 1,
                      playsinline: 1,
                      enablejsapi: 1,
                      rel: 0,
                      origin: '$appOrigin'
                    },
                    events: {
                      onReady: function() {
                        console.info('LINKTUBE_YT_READY');
                      },
                      onStateChange: function(event) {
                        console.info('LINKTUBE_YT_STATE:' + event.data);
                      },
                      onError: function(event) {
                        console.error('LINKTUBE_YT_ERROR:' + event.data);
                      }
                    }
                  });
                }

                window.addEventListener('error', function(event) {
                  console.error('LINKTUBE_YT_SCRIPT_ERROR:' +
                    (event.message || 'unknown JavaScript error'));
                });
              </script>
              <script src="https://www.youtube.com/iframe_api"></script>
            </body>
            </html>
        """.trimIndent()

        return LinkTubeVideoTarget(
            key = "youtube:" + youtubeId,
            platformName = "YouTube",
            sourceUrl = sourceUrl,
            html = html,
            baseUrl = "$appOrigin/"
        )
    }

    if (host == "vimeo.com" || host.endsWith(".vimeo.com")) {
        val id = segments.lastOrNull()?.takeIf { it.matches(Regex("\\d+")) }
        if (id != null) {
            val playerUrl = Uri.Builder()
                .scheme("https")
                .authority("player.vimeo.com")
                .appendPath("video")
                .appendPath(id)
                .appendQueryParameter("title", "0")
                .appendQueryParameter("byline", "0")
                .appendQueryParameter("portrait", "0")
                .build()
                .toString()
            return LinkTubeVideoTarget(
                "vimeo:" + id,
                "Vimeo",
                sourceUrl,
                html = platformPlayerHtml(playerUrl, "Vimeo video player"),
                baseUrl = "https://player.vimeo.com/"
            )
        }
    }

    if (host == "tiktok.com" || host.endsWith(".tiktok.com")) {
        val id = Regex("/video/(\\d+)")
            .find(path)?.groupValues?.getOrNull(1)
            ?: segments.getOrNull(2)?.takeIf { it.matches(Regex("\\d+")) }
        if (id != null) {
            val playerUrl = "https://www.tiktok.com/player/v1/" + id +
                "?controls=1&fullscreen_button=1&autoplay=0"
            val html = """
                <!doctype html>
                <html>
                <head>
                  <meta name="viewport" content="width=device-width, initial-scale=1, maximum-scale=1">
                  <style>
                    html, body, iframe {
                      width: 100%; height: 100%; margin: 0; padding: 0;
                      border: 0; overflow: hidden; background: #000;
                    }
                  </style>
                </head>
                <body>
                  <iframe
                    src="$playerUrl"
                    title="TikTok video player"
                    allow="accelerometer; autoplay; encrypted-media; fullscreen; gyroscope; picture-in-picture; web-share"
                    allowfullscreen>
                  </iframe>
                </body>
                </html>
            """.trimIndent()
            return LinkTubeVideoTarget(
                "tiktok:" + id,
                "TikTok",
                sourceUrl,
                html = html,
                baseUrl = "https://www.tiktok.com/"
            )
        }
    }

    if (host == "instagram.com" || host.endsWith(".instagram.com")) {
        val type = segments.firstOrNull()?.takeIf { it == "p" || it == "reel" || it == "tv" }
        val shortcode = segments.getOrNull(1)?.takeIf { it.isNotBlank() }
        if (type != null && shortcode != null) {
            val embedUrl = "https://www.instagram.com/" + type + "/" + shortcode + "/embed/"
            return LinkTubeVideoTarget(
                "instagram:" + type + ":" + shortcode,
                "Instagram",
                sourceUrl,
                html = platformPlayerHtml(embedUrl, "Instagram video player"),
                baseUrl = "https://www.instagram.com/"
            )
        }
    }

    if (host == "facebook.com" || host.endsWith(".facebook.com")) {
        val isVideoUrl = path.contains("/videos/") ||
            path.contains("/reel/") ||
            uri.getQueryParameter("v") != null ||
            path.contains("/watch")
        if (isVideoUrl) {
            val embedUrl = Uri.Builder()
                .scheme("https")
                .authority("www.facebook.com")
                .appendPath("plugins")
                .appendPath("video.php")
                .appendQueryParameter("href", sourceUrl)
                .appendQueryParameter("show_text", "0")
                .build()
                .toString()
            return LinkTubeVideoTarget(
                "facebook:" + uri.encodedPath + ":" + uri.getQueryParameter("v").orEmpty(),
                "Facebook",
                sourceUrl,
                html = platformPlayerHtml(embedUrl, "Facebook video player"),
                baseUrl = "https://www.facebook.com/"
            )
        }
    }

    if (host == "x.com" || host.endsWith(".x.com") ||
        host == "twitter.com" || host.endsWith(".twitter.com")
    ) {
        val statusId = Regex("/status/(\\d+)")
            .find(path)?.groupValues?.getOrNull(1)
        if (statusId != null) {
            val embedUrl = "https://platform.twitter.com/embed/Tweet.html?id=" +
                statusId + "&theme=dark"
            return LinkTubeVideoTarget(
                "x:" + statusId,
                "X",
                sourceUrl,
                html = platformPlayerHtml(embedUrl, "X post video player"),
                baseUrl = "https://platform.twitter.com/"
            )
        }
    }

    // Reddit, Twitch, Moj, Josh, and providers without a stable public player
    // stay on their own web page inside the same LinkTube player surface.
    val platform = when {
        host.contains("reddit") -> "Reddit"
        host.contains("twitch") -> "Twitch"
        host.contains("moj") -> "Moj"
        host.contains("josh") -> "Josh"
        else -> host.removePrefix("www.").ifBlank { "Video" }
    }
    return LinkTubeVideoTarget(
        key = "web:" + sourceUrl,
        platformName = platform.replaceFirstChar { it.uppercase() },
        sourceUrl = sourceUrl
    )
}

private fun Context.findActivity(): android.app.Activity? {
    var current: Context = this
    while (current is ContextWrapper) {
        if (current is android.app.Activity) return current
        current = current.baseContext
    }
    return current as? android.app.Activity
}

internal fun youtubeVideoId(rawUrl: String?): String? {
    val value = rawUrl?.trim()?.takeIf { it.isNotEmpty() } ?: return null
    val uri = runCatching { URI(value) }.getOrNull() ?: return null
    val scheme = uri.scheme?.lowercase(Locale.ROOT)
    if (scheme != "https" && scheme != "http") return null

    val host = uri.host?.lowercase(Locale.ROOT) ?: return null
    val path = uri.path.orEmpty()
    val isShortDomain = host == "youtu.be"
    val isYouTubeDomain = host == "youtube.com" ||
        host.endsWith(".youtube.com") ||
        host == "youtube-nocookie.com" ||
        host.endsWith(".youtube-nocookie.com")

    // Only parse YouTube-specific paths after validating the hostname. This
    // prevents unrelated sites with /shorts/, /embed/, or /live/ paths from
    // being incorrectly treated as YouTube videos.
    val id = when {
        isShortDomain -> path.trim('/').substringBefore('/')
        isYouTubeDomain -> when {
            path.startsWith("/shorts/") -> path.removePrefix("/shorts/").substringBefore('/')
            path.startsWith("/embed/") -> path.removePrefix("/embed/").substringBefore('/')
            path.startsWith("/live/") -> path.removePrefix("/live/").substringBefore('/')
            path == "/watch" -> uri.rawQuery.orEmpty()
                .split('&')
                .firstNotNullOfOrNull { parameter ->
                    val key = decodeYouTubeQueryPart(parameter.substringBefore('='))
                    if (key == "v") decodeYouTubeQueryPart(parameter.substringAfter('=', "")) else null
                }
            else -> null
        }
        else -> null
    }?.trim()?.takeIf { it.matches(Regex("[A-Za-z0-9_-]{11}")) }

    return id
}

private fun decodeYouTubeQueryPart(value: String): String =
    runCatching { URLDecoder.decode(value, "UTF-8") }.getOrDefault(value)

internal fun youtubeThumbnailUrl(rawUrl: String?): String? =
    youtubeVideoId(rawUrl)?.let { "https://i.ytimg.com/vi/$it/hqdefault.jpg" }
