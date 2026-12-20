package com.zgene.linktube

import android.annotation.SuppressLint
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Shader
import android.graphics.Color as AndroidColor
import android.util.Log
import android.view.MotionEvent
import android.view.ViewConfiguration
import android.widget.FrameLayout
import kotlin.math.abs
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
import android.webkit.RenderProcessGoneDetail
import androidx.activity.compose.BackHandler
import androidx.media3.common.MediaItem
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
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
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import java.net.URI
import java.net.URLDecoder
import java.util.Locale
import kotlinx.coroutines.delay

private val VIDEO_SIZE_OBSERVER_SCRIPT = """
    (function() {
      if (window.__linkTubeVideoSizeObserverInstalled) return;
      window.__linkTubeVideoSizeObserverInstalled = true;
      const wired = new WeakSet();
      const lastSize = new WeakMap();
      function report(video) {
        const width = video.videoWidth || 0;
        const height = video.videoHeight || 0;
        if (width <= 0 || height <= 0) return;
        const current = width + ':' + height;
        if (lastSize.get(video) === current) return;
        lastSize.set(video, current);
        console.log('LINKTUBE_VIDEO_SIZE:' + current);
      }
      function scan() {
        document.querySelectorAll('video').forEach(function(video) {
          if (!wired.has(video)) {
            wired.add(video);
            video.addEventListener('loadedmetadata', function() { report(video); });
            video.addEventListener('resize', function() { report(video); });
          }
          if (video.readyState >= 1) report(video);
        });
      }
      if (document.documentElement) {
        new MutationObserver(scan).observe(document.documentElement, { childList: true, subtree: true });
      }
      scan();
    })();
""".trimIndent()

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
    modifier: Modifier = Modifier,
    autoPlay: Boolean = false,
    enableReelOverlay: Boolean = false,
    onReelSwipe: (Int) -> Unit = {},
    onAspectRatioDetected: (Float) -> Unit = {}
) {
    if (isDirectMediaUrl(url)) {
        LinkTubeDirectMediaPlayer(
            url = url,
            modifier = modifier,
            autoPlay = autoPlay,
            enableReelOverlay = enableReelOverlay,
            onReelSwipe = onReelSwipe,
            onAspectRatioDetected = onAspectRatioDetected
        )
    } else {
        LinkTubeEmbeddedWebPlayer(
            url = url,
            modifier = modifier,
            autoPlay = autoPlay,
            enableReelOverlay = enableReelOverlay,
            onReelSwipe = onReelSwipe,
            onAspectRatioDetected = onAspectRatioDetected
        )
    }
}

@UnstableApi
@Composable
private fun LinkTubeDirectMediaPlayer(
    url: String,
    modifier: Modifier = Modifier,
    autoPlay: Boolean = false,
    enableReelOverlay: Boolean = false,
    onReelSwipe: (Int) -> Unit = {},
    onAspectRatioDetected: (Float) -> Unit = {}
) {
    val context = LocalContext.current
    val latestAspectRatioCallback = rememberUpdatedState(onAspectRatioDetected)
    val latestReelSwipe = rememberUpdatedState(onReelSwipe)
    val mimeType = mediaMimeType(url)
    val mediaItem = remember(url, mimeType) {
        MediaItem.Builder()
            .setUri(url.trim())
            .apply { mimeType?.let { setMimeType(it) } }
            .build()
    }
    val buffering = remember(url) { mutableStateOf(true) }
    val playbackError = remember(url) { mutableStateOf<String?>(null) }

    val exoPlayer = remember(url, context) {
        ExoPlayer.Builder(context)
            .setHandleAudioBecomingNoisy(true)
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(C.USAGE_MEDIA)
                    .setContentType(
                        if (mimeType?.startsWith("audio/") == true) {
                            C.AUDIO_CONTENT_TYPE_MUSIC
                        } else {
                            C.AUDIO_CONTENT_TYPE_MOVIE
                        }
                    )
                    .build(),
                true
            )
            .build()
            .apply {
            setMediaItem(mediaItem)
            playWhenReady = autoPlay
            addListener(object : Player.Listener {
                override fun onPlaybackStateChanged(playbackState: Int) {
                    buffering.value = playbackState == Player.STATE_BUFFERING
                    if (playbackState == Player.STATE_READY) {
                        playbackError.value = null
                    }
                    if (playbackState == Player.STATE_IDLE) {
                        buffering.value = false
                    }
                }

                override fun onVideoSizeChanged(videoSize: androidx.media3.common.VideoSize) {
                    aspectRatioFromVideoDimensions(
                        width = videoSize.width,
                        height = videoSize.height,
                        pixelWidthHeightRatio = videoSize.pixelWidthHeightRatio,
                        rotationDegrees = videoSize.unappliedRotationDegrees
                    )?.let { ratio -> latestAspectRatioCallback.value(ratio) }
                }

                override fun onPlayerError(error: PlaybackException) {
                    buffering.value = false
                    playbackError.value = error.message
                        ?.takeIf { it.isNotBlank() }
                        ?.take(220)
                        ?: "This media link could not be played. Check the link or try again."
                }
            })
            prepare()
        }
    }

    DisposableEffect(exoPlayer) {
        onDispose { exoPlayer.release() }
    }

    LaunchedEffect(exoPlayer, autoPlay) {
        if (autoPlay) {
            exoPlayer.playWhenReady = true
            exoPlayer.play()
        } else {
            exoPlayer.pause()
        }
    }

    Box(modifier = modifier.background(Color.Black)) {
        AndroidView(
            modifier = Modifier.fillMaxSize().clipToBounds(),
            factory = { viewContext ->
                val playerView = (LayoutInflater.from(viewContext)
                    .inflate(R.layout.linktube_video_player, null, false) as PlayerView).apply {
                    setBackgroundColor(AndroidColor.BLACK)
                    setDefaultArtwork(viewContext.getDrawable(R.drawable.linktube_mark))
                    useArtwork = true
                    useController = true
                    resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
                    keepScreenOn = true
                    player = exoPlayer
                }
                if (!enableReelOverlay) {
                    playerView
                } else {
                    FrameLayout(viewContext).apply {
                        addView(
                            playerView,
                            FrameLayout.LayoutParams(
                                FrameLayout.LayoutParams.MATCH_PARENT,
                                FrameLayout.LayoutParams.MATCH_PARENT
                            )
                        )
                        addView(
                            LinkTubeReelTouchOverlay(
                                context = viewContext,
                                target = playerView,
                                onSwipe = { latestReelSwipe.value(it) },
                                onDoubleTap = {
                                    if (exoPlayer.isPlaying) exoPlayer.pause() else exoPlayer.play()
                                }
                            ),
                            FrameLayout.LayoutParams(
                                FrameLayout.LayoutParams.MATCH_PARENT,
                                FrameLayout.LayoutParams.MATCH_PARENT
                            )
                        )
                    }
                }
            },
            update = { host ->
                val playerView = when (host) {
                    is PlayerView -> host
                    is FrameLayout -> host.getChildAt(0) as? PlayerView
                    else -> null
                }
                if (playerView != null && playerView.player !== exoPlayer) playerView.player = exoPlayer
            }
        )

        if (buffering.value && playbackError.value == null) {
            Column(
                modifier = Modifier.align(Alignment.Center).padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                CircularProgressIndicator(color = Color.White)
                Spacer(modifier = Modifier.height(8.dp))
                Text("Preparing video and audio…", color = Color.White)
            }
        }

        playbackError.value?.let { message ->
            Column(
                modifier = Modifier.align(Alignment.Center).padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    "Playback failed",
                    color = Color.White,
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(7.dp))
                Text(
                    message,
                    color = Color.White.copy(alpha = 0.82f),
                    style = MaterialTheme.typography.bodySmall
                )
                Spacer(modifier = Modifier.height(12.dp))
                Button(onClick = {
                    playbackError.value = null
                    buffering.value = true
                    exoPlayer.setMediaItem(mediaItem, true)
                    exoPlayer.prepare()
                }) {
                    Text("Retry playback")
                }
            }
        }
    }
}

/**
 * Return an explicit MIME type for common media URLs so ExoPlayer selects the
 * correct source implementation. HLS and DASH are backed by their Media3 modules.
 */
internal fun mediaMimeType(rawUrl: String): String? {
    val uri = runCatching { URI(rawUrl.trim()) }.getOrNull() ?: return null
    if (uri.scheme?.lowercase(Locale.ROOT) !in setOf("http", "https") || uri.host.isNullOrBlank()) {
        return null
    }

    val queryParameters = uri.rawQuery.orEmpty()
        .split('&')
        .mapNotNull { item ->
            val key = runCatching { URLDecoder.decode(item.substringBefore('='), "UTF-8") }
                .getOrNull()
                ?.lowercase(Locale.ROOT)
                ?: return@mapNotNull null
            val value = runCatching { URLDecoder.decode(item.substringAfter('=', ""), "UTF-8") }
                .getOrNull()
                ?: return@mapNotNull null
            key to value
        }
        .toMap()

    val explicitMime = sequenceOf("mime_type", "type", "content_type")
        .mapNotNull { queryParameters[it] }
        .firstOrNull { it.isNotBlank() }
        ?.substringBefore(';')
        ?.trim()
        ?.lowercase(Locale.ROOT)

    val normalizedMime = when (explicitMime) {
        "application/vnd.apple.mpegurl",
        "application/mpegurl",
        "application/x-mpegurl" -> "application/x-mpegURL"
        "application/dash+xml" -> "application/dash+xml"
        "video/mp4" -> "video/mp4"
        "video/webm" -> "video/webm"
        "video/quicktime" -> "video/quicktime"
        "video/3gpp" -> "video/3gpp"
        "video/x-matroska" -> "video/x-matroska"
        "video/x-msvideo" -> "video/x-msvideo"
        "video/mpeg" -> "video/mpeg"
        "video/mp2t" -> "video/mp2t"
        "audio/mpeg", "audio/mp3" -> "audio/mpeg"
        "audio/x-matroska" -> "audio/x-matroska"
        "audio/mp4", "audio/x-m4a" -> "audio/mp4"
        "audio/aac" -> "audio/aac"
        "audio/ogg", "application/ogg" -> "audio/ogg"
        "audio/wav", "audio/x-wav" -> "audio/wav"
        "audio/flac", "audio/x-flac" -> "audio/flac"
        else -> null
    }
    if (normalizedMime != null) return normalizedMime

    val extension = uri.path
        ?.substringAfterLast('/', "")
        ?.substringAfterLast('.', "")
        ?.lowercase(Locale.ROOT)
        .orEmpty()
    return when (extension) {
        "m3u8" -> "application/x-mpegURL"
        "mpd" -> "application/dash+xml"
        "mp4" -> "video/mp4"
        "m4v" -> "video/x-m4v"
        "webm" -> "video/webm"
        "mov" -> "video/quicktime"
        "3gp" -> "video/3gpp"
        "mkv" -> "video/x-matroska"
        "avi" -> "video/x-msvideo"
        "mpg", "mpeg" -> "video/mpeg"
        "ts" -> "video/mp2t"
        "mp3" -> "audio/mpeg"
        "mka" -> "audio/x-matroska"
        "m4a" -> "audio/mp4"
        "aac" -> "audio/aac"
        "ogg", "oga", "opus" -> "audio/ogg"
        "wav" -> "audio/wav"
        "flac" -> "audio/flac"
        else -> null
    }
}
private fun isDirectMediaUrl(rawUrl: String): Boolean = mediaMimeType(rawUrl) != null

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun LinkTubeEmbeddedWebPlayer(
    url: String,
    modifier: Modifier = Modifier,
    autoPlay: Boolean = false,
    enableReelOverlay: Boolean = false,
    onReelSwipe: (Int) -> Unit = {},
    onAspectRatioDetected: (Float) -> Unit = {}
) {
    val context = LocalContext.current
    val latestAspectRatioCallback = rememberUpdatedState(onAspectRatioDetected)
    val latestReelSwipe = rememberUpdatedState(onReelSwipe)
    val activity = remember(context) { context.findActivity() }
    val decorView = remember(activity) { activity?.window?.decorView as? ViewGroup }
    val target = remember(url, context.packageName, autoPlay) {
        createLinkTubeVideoTarget(url, autoPlay = autoPlay)
    }
    val latestTarget = rememberUpdatedState(target)
    val webViewState = remember { mutableStateOf<WebView?>(null) }
    val webViewGeneration = remember { mutableStateOf(0) }
    val loadErrorState = remember { mutableStateOf<String?>(null) }
    val youtubePlayerReadyState = remember(target.key) { mutableStateOf(false) }
    val youtubePlayerState = remember(target.key) { mutableStateOf<Int?>(null) }
    val isFullscreen = remember { mutableStateOf(false) }
    val fullscreenView = remember { mutableStateOf<View?>(null) }
    val fullscreenCallback = remember { mutableStateOf<WebChromeClient.CustomViewCallback?>(null) }
    val playerBounds = remember { mutableStateOf<android.graphics.Rect?>(null) }
    val targetLoadStarted = remember(webViewGeneration.value, target.key) { mutableStateOf(false) }

    LaunchedEffect(target.key, youtubePlayerReadyState.value, youtubePlayerState.value) {
        if (target.platformName == "YouTube") {
            if (!youtubePlayerReadyState.value) {
                delay(18_000)
                if (!youtubePlayerReadyState.value && loadErrorState.value == null) {
                    loadErrorState.value =
                        "YouTube player did not initialize. The iframe API did not become ready."
                    webViewState.value?.visibility = View.INVISIBLE
                }
            } else if (youtubePlayerState.value == null || youtubePlayerState.value == -1) {
                delay(10_000)
                if (youtubePlayerReadyState.value &&
                    (youtubePlayerState.value == null || youtubePlayerState.value == -1) &&
                    loadErrorState.value == null
                ) {
                    loadErrorState.value =
                        "YouTube player is initialized, but playback is still UNSTARTED (state -1). Press Play to start the video."
                }
            }
        }
    }

    val hideFullscreen: () -> Unit = {
        fullscreenView.value?.let { view ->
            (view.parent as? ViewGroup)?.removeView(view)
        }
        fullscreenView.value = null
        webViewState.value?.visibility =
            if (loadErrorState.value == null) View.VISIBLE else View.INVISIBLE
        val callback = fullscreenCallback.value
        fullscreenCallback.value = null
        callback?.onCustomViewHidden()
        isFullscreen.value = false
    }

    BackHandler(enabled = isFullscreen.value) {
        hideFullscreen()
    }

    val reelOverlayView = remember { mutableStateOf<LinkTubeReelTouchOverlay?>(null) }

    val webView = remember(target.key, webViewGeneration.value, activity) {
        WebView(activity ?: context).apply {
            tag = target.key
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

            // This WebView is attached directly to the Activity decor view below,
            // not nested inside Compose AndroidView/graphics/scroll layers. The
            // browser's inline video surface therefore shares the same window
            // compositor path as its working fullscreen custom view.
            webChromeClient = object : WebChromeClient() {
                override fun onConsoleMessage(consoleMessage: ConsoleMessage): Boolean {
                    val message = consoleMessage.message()
                    Log.d("LinkTubePlayer", message)

                    Regex("LINKTUBE_VIDEO_SIZE:(\\d+):(\\d+)")
                        .find(message)
                        ?.let { match ->
                            val width = match.groupValues[1].toIntOrNull() ?: 0
                            val height = match.groupValues[2].toIntOrNull() ?: 0
                            aspectRatioFromVideoDimensions(width, height)?.let { ratio ->
                                latestAspectRatioCallback.value(ratio)
                            }
                        }

                    if (message.contains("LINKTUBE_YT_READY")) {
                        youtubePlayerReadyState.value = true
                        loadErrorState.value = null
                        webViewState.value?.visibility = View.VISIBLE
                    }

                    val stateCode = Regex("LINKTUBE_YT_STATE:(-?\\d+)")
                        .find(message)
                        ?.groupValues
                        ?.getOrNull(1)
                    if (stateCode != null) {
                        youtubePlayerState.value = stateCode.toIntOrNull()
                        loadErrorState.value = null
                        webViewState.value?.visibility = View.VISIBLE
                    }

                    val scriptError = Regex("LINKTUBE_YT_SCRIPT_ERROR:(.*)")
                        .find(message)
                        ?.groupValues
                        ?.getOrNull(1)
                    if (!scriptError.isNullOrBlank()) {
                        loadErrorState.value = "YouTube player script failed: $scriptError"
                        webViewState.value?.visibility = View.INVISIBLE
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
                        webViewState.value?.visibility = View.INVISIBLE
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
                    val decor = activity?.window?.decorView as? ViewGroup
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
                    // Once attached at its measured inline size, allow Chromium
                    // to create the video surface in the visible Activity window.
                    view?.visibility = View.VISIBLE
                }

                override fun onPageFinished(view: WebView?, pageUrl: String?) {
                    view?.visibility = View.VISIBLE
                    view?.evaluateJavascript(VIDEO_SIZE_OBSERVER_SCRIPT, null)
                }

                override fun onRenderProcessGone(
                    view: WebView?,
                    detail: RenderProcessGoneDetail?
                ): Boolean {
                    view?.let { crashedView ->
                        runCatching { (crashedView.parent as? ViewGroup)?.removeView(crashedView) }
                        runCatching { crashedView.destroy() }
                    }
                    webViewState.value = null
                    loadErrorState.value =
                        "The video page stopped unexpectedly. LinkTube is restarting the player."
                    webViewGeneration.value += 1
                    return true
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
                        view?.visibility = View.INVISIBLE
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
                        view?.visibility = View.INVISIBLE
                    }
                }
            }
        }
    }

    DisposableEffect(webView, decorView, target.key) {
        val layoutListener = object : View.OnLayoutChangeListener {
            override fun onLayoutChange(
                view: View,
                left: Int,
                top: Int,
                right: Int,
                bottom: Int,
                oldLeft: Int,
                oldTop: Int,
                oldRight: Int,
                oldBottom: Int
            ) {
                if (!targetLoadStarted.value && view.width > 1 && view.height > 1) {
                    view.removeOnLayoutChangeListener(this)
                    targetLoadStarted.value = true
                    loadLinkTubeTarget(webView, target)
                }
            }
        }

        if (decorView != null) {
            (webView.parent as? ViewGroup)?.removeView(webView)
            // Add the WebView as a direct Activity-window child. The Compose Box
            // below reserves the exact inline player rectangle as its hit/scroll area.
            decorView.addView(
                webView,
                FrameLayout.LayoutParams(1, 1)
            )
            webView.bringToFront()
            if (enableReelOverlay) {
                val touchOverlay = LinkTubeReelTouchOverlay(
                    context = activity ?: context,
                    target = webView,
                    onSwipe = { latestReelSwipe.value(it) },
                    onDoubleTap = {
                        webView.evaluateJavascript(
                            """
                            (function() {
                              var p = window.linkTubePlayer;
                              if (p && typeof p.getPlayerState === 'function') {
                                if (p.getPlayerState() === 1) p.pauseVideo();
                                else p.playVideo();
                                return;
                              }
                              var v = document.querySelector('video');
                              if (v) { if (v.paused) v.play(); else v.pause(); }
                            })();
                            """.trimIndent(),
                            null
                        )
                    }
                )
                decorView.addView(touchOverlay, FrameLayout.LayoutParams(1, 1))
                touchOverlay.bringToFront()
                reelOverlayView.value = touchOverlay
            }
            webView.visibility = View.INVISIBLE
            webViewState.value = webView
            webView.addOnLayoutChangeListener(layoutListener)
            webView.post {
                playerBounds.value?.let { bounds ->
                    val params = webView.layoutParams
                    if (params != null) {
                        params.width = bounds.width()
                        params.height = bounds.height()
                        webView.layoutParams = params
                    }
                    webView.translationX = bounds.left.toFloat()
                    webView.translationY = bounds.top.toFloat()
                    reelOverlayView.value?.let { overlay ->
                        val overlayParams = overlay.layoutParams
                        if (overlayParams != null) {
                            overlayParams.width = bounds.width()
                            overlayParams.height = bounds.height()
                            overlay.layoutParams = overlayParams
                        }
                        overlay.translationX = bounds.left.toFloat()
                        overlay.translationY = bounds.top.toFloat()
                    }
                }
                if (!targetLoadStarted.value && webView.width > 1 && webView.height > 1) {
                    webView.removeOnLayoutChangeListener(layoutListener)
                    targetLoadStarted.value = true
                    loadLinkTubeTarget(webView, target)
                }
            }
        } else {
            loadErrorState.value = "The video player could not attach to the Android window."
        }

        onDispose {
            webView.removeOnLayoutChangeListener(layoutListener)
            fullscreenView.value?.let { view ->
                (view.parent as? ViewGroup)?.removeView(view)
            }
            fullscreenCallback.value?.onCustomViewHidden()
            fullscreenView.value = null
            fullscreenCallback.value = null
            reelOverlayView.value?.let { overlay ->
                (overlay.parent as? ViewGroup)?.removeView(overlay)
            }
            reelOverlayView.value = null
            (webView.parent as? ViewGroup)?.removeView(webView)
            runCatching { webView.stopLoading() }
            runCatching { webView.loadUrl("about:blank") }
            if (webViewState.value === webView) webViewState.value = null
        }
    }

    Box(
        modifier = modifier
            .background(Color.Black)
            .onGloballyPositioned { coordinates ->
                val decor = decorView
                if (decor != null) {
                    val windowPosition = coordinates.localToWindow(Offset.Zero)
                    val decorPosition = IntArray(2)
                    decor.getLocationInWindow(decorPosition)
                    val left = (windowPosition.x - decorPosition[0]).toInt()
                    val top = (windowPosition.y - decorPosition[1]).toInt()
                    val width = coordinates.size.width.coerceAtLeast(1)
                    val height = coordinates.size.height.coerceAtLeast(1)
                    val bounds = android.graphics.Rect(left, top, left + width, top + height)
                    playerBounds.value = bounds

                    if (webView.parent === decor && !isFullscreen.value) {
                        val params = webView.layoutParams
                        if (params != null && (params.width != width || params.height != height)) {
                            params.width = width
                            params.height = height
                            webView.layoutParams = params
                        }
                        webView.translationX = left.toFloat()
                        webView.translationY = top.toFloat()
                    }
                    reelOverlayView.value?.let { overlay ->
                        val overlayParams = overlay.layoutParams
                        if (overlayParams != null && (overlayParams.width != width || overlayParams.height != height)) {
                            overlayParams.width = width
                            overlayParams.height = height
                            overlay.layoutParams = overlayParams
                        }
                        overlay.translationX = left.toFloat()
                        overlay.translationY = top.toFloat()
                    }
                }
            }
    ) {
        val error = loadErrorState.value
        reelOverlayView.value?.visibility = if (error == null && enableReelOverlay) View.VISIBLE else View.INVISIBLE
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
                Button(onClick = {
                    loadErrorState.value = null
                    youtubePlayerReadyState.value = false
                    youtubePlayerState.value = null
                    webView.visibility = View.VISIBLE
                    webViewState.value?.let { loadLinkTubeTarget(it, target) }
                }) {
                    Text("Retry video")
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
 * Renders a creator-pasted Reddit post using Reddit's official embed widget.
 * Reddit's widget creates the embedded post/media frame and keeps attribution.
 */
internal fun redditPostEmbedHtml(postUrl: String): String {
    val safeUrl = postUrl
        .replace("&", "&amp;")
        .replace("\"", "&quot;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")
    return """
        <!doctype html>
        <html>
        <head>
          <meta name="viewport" content="width=device-width, initial-scale=1, maximum-scale=1">
          <meta name="referrer" content="strict-origin-when-cross-origin">
          <style>
            html, body {
              width: 100%; min-height: 100%; margin: 0; padding: 0;
              background: #000; overflow-x: hidden; color-scheme: dark;
            }
            body { display: flex; justify-content: center; align-items: flex-start; }
            .reddit-embed-bq {
              box-sizing: border-box; width: 100%; max-width: 640px;
              margin: 0 auto !important; background: #000;
            }
            iframe { max-width: 100% !important; }
          </style>
        </head>
        <body>
          <blockquote class="reddit-embed-bq" data-embed-theme="dark"
              data-embed-height="500" style="height:500px">
            <a href="$safeUrl">View Reddit post</a>
          </blockquote>
          <script async src="https://embed.reddit.com/widgets.js" charset="UTF-8"></script>
        </body>
        </html>
    """.trimIndent()
}

internal fun redditEmbedMessageHtml(message: String): String {
    val safeMessage = message.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
    return """
        <!doctype html>
        <html><head>
          <meta name="viewport" content="width=device-width, initial-scale=1">
          <style>
            html, body { width:100%; height:100%; margin:0; background:#000; color:#fff; }
            body { display:flex; align-items:center; justify-content:center; text-align:center;
                   font:16px sans-serif; padding:24px; box-sizing:border-box; }
          </style>
        </head><body>$safeMessage</body></html>
    """.trimIndent()
}

/**
 * Gives each provider's official embed a predictable, full-size video surface.
 * The provider still owns playback, privacy checks, and embed permissions.
 */
private fun platformPlayerHtml(playerUrl: String, title: String): String {
    val safePlayerUrl = playerUrl.replace("&", "&amp;").replace("\"", "&quot;")
    val safeTitle = title.replace("&", "&amp;").replace("\"", "&quot;")
    return """
        <!doctype html>
        <html>
        <head>
          <meta name="viewport" content="width=device-width, initial-scale=1, maximum-scale=1">
          <meta name="referrer" content="strict-origin-when-cross-origin">
          <style>
            * { box-sizing: border-box; }
            html, body {
              width: 100%; height: 100%; margin: 0; padding: 0;
              overflow: hidden; background: #000;
            }
            body { display:flex; align-items:center; justify-content:center; }
            iframe {
              display: block; width: 100%; height: 100%;
              border: 0; margin: 0; padding: 0; background: #000;
            }
          </style>
        </head>
        <body>
          <iframe
            src="$safePlayerUrl"
            title="$safeTitle"
            loading="eager"
            scrolling="no"
            allow="accelerometer; autoplay; clipboard-write; encrypted-media; fullscreen; gyroscope; picture-in-picture; web-share"
            referrerpolicy="strict-origin-when-cross-origin"
            allowfullscreen>
          </iframe>
        </body>
        </html>
    """.trimIndent()
}

/**
 * A native, transparent reel layer placed above the provider WebView/Media3 view.
 * It paints the soft gradient, forwards ordinary taps to the provider controls,
 * turns vertical swipes into pager changes, and uses a double tap for pause/play.
 */
private class LinkTubeReelTouchOverlay(
    context: Context,
    private val target: View,
    private val onSwipe: (Int) -> Unit,
    private val onDoubleTap: () -> Unit
) : View(context) {
    private val touchSlop = ViewConfiguration.get(context).scaledTouchSlop
    private val doubleTapSlop = ViewConfiguration.get(context).scaledDoubleTapSlop
    private val doubleTapTimeout = ViewConfiguration.getDoubleTapTimeout().toLong()
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private var downX = 0f
    private var downY = 0f
    private var verticalSwipe = false
    private var secondTap = false
    private var lastTapTime = 0L
    private var lastTapX = 0f
    private var lastTapY = 0f
    private var lastEventTime = 0L

    init {
        isClickable = true
        isFocusable = false
        importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_NO
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        paint.shader = LinearGradient(
            0f,
            0f,
            0f,
            h.coerceAtLeast(1).toFloat(),
            intArrayOf(
                AndroidColor.argb(82, 0, 0, 0),
                AndroidColor.TRANSPARENT,
                AndroidColor.TRANSPARENT,
                AndroidColor.argb(118, 0, 0, 0)
            ),
            floatArrayOf(0f, 0.28f, 0.68f, 1f),
            Shader.TileMode.CLAMP
        )
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), paint)
    }

    private fun forward(event: MotionEvent) {
        val forwarded = MotionEvent.obtain(event)
        try {
            target.dispatchTouchEvent(forwarded)
        } finally {
            forwarded.recycle()
        }
    }

    private fun cancelTarget(event: MotionEvent) {
        val cancel = MotionEvent.obtain(event).apply {
            action = MotionEvent.ACTION_CANCEL
        }
        target.dispatchTouchEvent(cancel)
        cancel.recycle()
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                downX = event.x
                downY = event.y
                verticalSwipe = false
                val deltaTime = event.eventTime - lastTapTime
                val tapDistance = kotlin.math.hypot(event.x - lastTapX, event.y - lastTapY)
                secondTap = lastTapTime > 0L &&
                    deltaTime in 0..doubleTapTimeout &&
                    tapDistance <= doubleTapSlop
                if (!secondTap) {
                    forward(event)
                } else {
                    // Do not send the second tap into the provider (which may seek).
                    lastTapTime = 0L
                }
                lastEventTime = event.eventTime
                return true
            }

            MotionEvent.ACTION_MOVE -> {
                if (event.pointerCount == 1 && !verticalSwipe) {
                    val deltaX = event.x - downX
                    val deltaY = event.y - downY
                    if (abs(deltaY) > touchSlop && abs(deltaY) > abs(deltaX) * 1.18f) {
                        verticalSwipe = true
                        if (!secondTap) cancelTarget(event)
                    }
                }
                if (!verticalSwipe && !secondTap) forward(event)
                lastEventTime = event.eventTime
                return true
            }

            MotionEvent.ACTION_UP -> {
                if (verticalSwipe) {
                    val deltaY = event.y - downY
                    onSwipe(if (deltaY < 0f) 1 else -1)
                    lastTapTime = 0L
                } else if (secondTap) {
                    onDoubleTap()
                    lastTapTime = 0L
                } else {
                    forward(event)
                    lastTapTime = event.eventTime
                    lastTapX = event.x
                    lastTapY = event.y
                }
                lastEventTime = event.eventTime
                return true
            }

            MotionEvent.ACTION_CANCEL -> {
                if (!verticalSwipe && !secondTap) forward(event)
                lastTapTime = 0L
                return true
            }

            else -> {
                if (!verticalSwipe && !secondTap) forward(event)
                lastEventTime = event.eventTime
                return true
            }
        }
    }

    override fun performClick(): Boolean {
        super.performClick()
        return true
    }
}

private fun loadLinkTubeTarget(webView: WebView, target: LinkTubeVideoTarget) {
    // The player must render an official embed or a LinkTube-owned message.
    // Never disguise the provider's full webpage as a video player.
    val html = target.html ?: unsupportedPlatformPlayerHtml(
        "This platform does not provide a supported in-app video embed for this link."
    )
    webView.loadDataWithBaseURL(
        target.baseUrl ?: "https://linktube.invalid/",
        html,
        "text/html",
        "UTF-8",
        null
    )
}

private fun createLinkTubeVideoTarget(
    rawUrl: String,
    autoPlay: Boolean = false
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

    // Turn a pasted Reddit post URL into Reddit's official embedded post/player.
    // Do not load the normal Reddit browsing page inside LinkTube.
    val isRedditHost = host == "reddit.com" || host.endsWith(".reddit.com")
    if (isRedditHost) {
        val redditSegments = segments.filter { it.isNotBlank() }
        val commentsIndex = redditSegments.indexOf("comments")
        val postId = redditSegments.getOrNull(commentsIndex + 1)
        val isPublicPostUrl = redditSegments.firstOrNull() == "r" &&
            commentsIndex >= 2 &&
            postId?.matches(Regex("[a-z0-9]+", RegexOption.IGNORE_CASE)) == true

        if (!isPublicPostUrl) {
            val html = redditEmbedMessageHtml(
                "Paste a direct public Reddit post link to play its embedded video."
            )
            return LinkTubeVideoTarget(
                key = "reddit-invalid:" + sourceUrl,
                platformName = "Reddit",
                sourceUrl = sourceUrl,
                html = html,
                baseUrl = "https://embed.reddit.com/"
            )
        }

        val canonicalPostUrl = Uri.Builder()
            .scheme("https")
            .authority("www.reddit.com")
            .appendPath("r")
            .appendPath(redditSegments[1])
            .appendPath("comments")
            .appendPath(postId!!)
            .apply {
                redditSegments.getOrNull(commentsIndex + 2)
                    ?.takeIf { it.isNotBlank() }
                    ?.let { appendPath(it) }
            }
            .build()
            .toString()
        return LinkTubeVideoTarget(
            key = "reddit:" + postId.lowercase(Locale.ROOT),
            platformName = "Reddit",
            sourceUrl = canonicalPostUrl,
            html = redditPostEmbedHtml(canonicalPostUrl),
            baseUrl = "https://embed.reddit.com/"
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
                  width: 100%; height: 100%; margin: 0; padding: 0;
                  overflow: hidden; background: #000;
                }
                body { display: block; }
                #player {
                  display: block; width: 100%; height: 100%;
                  border: 0; background: #000;
                }
                #player iframe {
                  display: block; width: 100% !important; height: 100% !important;
                  border: 0; background: #000;
                }
              </style>
            </head>
            <body>
              <div id="player"></div>
              <script>
                function onYouTubeIframeAPIReady() {
                  window.linkTubePlayer = new YT.Player('player', {
                    width: '100%',
                    height: '100%',
                    videoId: '$youtubeId',
                    playerVars: {
                      autoplay: ${if (autoPlay) 1 else 0},
                      controls: 1,
                      playsinline: 1,
                      enablejsapi: 1,
                      rel: 0,
                      origin: '$appOrigin'
                    },
                    events: {
                      onReady: function(event) {
                        console.info('LINKTUBE_YT_READY');
                        if (${if (autoPlay) "true" else "false"}) {
                          event.target.mute();
                          event.target.playVideo();
                        }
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
                .appendQueryParameter("autoplay", if (autoPlay) "1" else "0")
                .appendQueryParameter("muted", if (autoPlay) "1" else "0")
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
                "?controls=1&fullscreen_button=1&autoplay=${if (autoPlay) 1 else 0}"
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

    instagramEmbedUrl(sourceUrl)?.let { embedUrl ->
        return LinkTubeVideoTarget(
            "instagram:" + embedUrl.substringAfter("/reel/")
                .substringAfter("/p/").substringAfter("/tv/").substringBefore("/"),
            "Instagram",
            sourceUrl,
            html = platformPlayerHtml(embedUrl, "Instagram video player"),
            baseUrl = "https://www.instagram.com/"
        )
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
                .appendQueryParameter("autoplay", if (autoPlay) "true" else "false")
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

    // Unsupported providers get an explicit LinkTube-owned player state.
    // A pasted post URL must never silently become a full webpage.
    val platform = when {
        host.contains("twitch") -> "Twitch"
        host.contains("moj") -> "Moj"
        host.contains("josh") -> "Josh"
        else -> host.removePrefix("www.").ifBlank { "Video" }
    }.replaceFirstChar { it.uppercase() }
    return LinkTubeVideoTarget(
        key = "unsupported:" + sourceUrl,
        platformName = platform,
        sourceUrl = sourceUrl,
        html = unsupportedPlatformPlayerHtml(
            "$platform does not currently provide a supported in-app player for this link."
        ),
        baseUrl = "https://linktube.invalid/"
    )
}

/**
 * Convert public Instagram post/Reel URLs, including /share/reel/ redirects,
 * into Instagram's official embed endpoint. This never points the player at
 * the normal Instagram browsing page.
 */
internal fun instagramEmbedUrl(rawUrl: String): String? {
    val input = rawUrl.trim()
    val uri = runCatching { URI(input) }.getOrNull() ?: return null
    val scheme = uri.scheme?.lowercase(Locale.ROOT)
    if (scheme != "https" && scheme != "http") return null

    val host = uri.host?.lowercase(Locale.ROOT) ?: return null
    if (host != "instagram.com" && !host.endsWith(".instagram.com") && host != "instagr.am") {
        return null
    }

    // Instagram short redirect links use l.instagram.com/?u=<encoded target>.
    if (host == "l.instagram.com") {
        val redirect = uri.rawQuery.orEmpty().split('&').firstNotNullOfOrNull { item ->
            val key = URLDecoder.decode(item.substringBefore('='), "UTF-8")
            if (key == "u") URLDecoder.decode(item.substringAfter('=', ""), "UTF-8") else null
        } ?: return null
        return instagramEmbedUrl(redirect)
    }

    val segments = uri.path.orEmpty().split('/').filter { it.isNotBlank() }
    val typeIndex = segments.indexOfFirst { it == "reel" || it == "p" || it == "tv" }
    if (typeIndex < 0) return null

    val type = segments[typeIndex]
    val shortcode = segments.getOrNull(typeIndex + 1)
        ?.takeIf { it.matches(Regex("[A-Za-z0-9_-]{3,}")) }
        ?: return null

    return "https://www.instagram.com/$type/$shortcode/embed/"
}

internal fun unsupportedPlatformPlayerHtml(message: String): String {
    val safeMessage = message
        .replace("&", "&amp;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")
    return """
        <!doctype html>
        <html>
        <head>
          <meta name="viewport" content="width=device-width, initial-scale=1, maximum-scale=1">
          <style>
            html, body {
              width:100%; height:100%; margin:0; padding:0;
              background:#080B12; color:#fff; font:14px sans-serif;
            }
            body {
              display:flex; align-items:center; justify-content:center;
              text-align:center; padding:24px; box-sizing:border-box;
            }
            .message { max-width:420px; opacity:.92; line-height:1.5; }
          </style>
        </head>
        <body><div class="message">$safeMessage</div></body>
        </html>
    """.trimIndent()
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
