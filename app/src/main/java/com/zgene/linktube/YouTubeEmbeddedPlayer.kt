package com.zgene.linktube

import android.annotation.SuppressLint
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.util.Log
import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.MotionEvent
import android.view.ViewConfiguration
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
import androidx.media3.exoplayer.DefaultLoadControl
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
import kotlin.math.abs
import kotlinx.coroutines.delay

/**
 * The player surface sits above Compose for inline WebView playback, so it must
 * forward deliberate vertical swipes to the Shorts pager itself. Taps and
 * horizontal gestures are left to the platform player controls.
 *
 * Direction: +1 = swipe up to next Short, -1 = swipe down to previous Short.
 */
private fun createLinkTubeVerticalSwipeListener(
    context: Context,
    onVerticalSwipe: (Int) -> Unit
): View.OnTouchListener {
    val touchSlop = (ViewConfiguration.get(context).scaledTouchSlop * 2).toFloat()
    var downX = 0f
    var downY = 0f
    var swipeDispatched = false

    return View.OnTouchListener { _, event ->
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                downX = event.x
                downY = event.y
                swipeDispatched = false
                false
            }
            MotionEvent.ACTION_MOVE -> {
                if (swipeDispatched) {
                    true
                } else {
                    val deltaX = event.x - downX
                    val deltaY = event.y - downY
                    val isVertical = abs(deltaY) > touchSlop &&
                        abs(deltaY) > abs(deltaX) * 1.25f
                    if (isVertical) {
                        swipeDispatched = true
                        onVerticalSwipe(if (deltaY < 0f) 1 else -1)
                        true
                    } else {
                        false
                    }
                }
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                val handled = swipeDispatched
                swipeDispatched = false
                handled
            }
            else -> swipeDispatched
        }
    }
}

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
    fillCrop: Boolean = false,
    onVerticalSwipe: ((Int) -> Unit)? = null
) {
    if (isDirectMediaUrl(url)) {
        LinkTubeDirectMediaPlayer(
            url = url,
            modifier = modifier,
            autoPlay = autoPlay,
            fillCrop = fillCrop,
            onVerticalSwipe = onVerticalSwipe
        )
    } else {
        LinkTubeEmbeddedWebPlayer(
            url = url,
            modifier = modifier,
            autoPlay = autoPlay,
            onVerticalSwipe = onVerticalSwipe
        )
    }
}

@UnstableApi
@Composable
private fun LinkTubeDirectMediaPlayer(
    url: String,
    modifier: Modifier = Modifier,
    autoPlay: Boolean = false,
    fillCrop: Boolean = false,
    onVerticalSwipe: ((Int) -> Unit)? = null
) {
    val context = LocalContext.current
    val latestOnVerticalSwipe = rememberUpdatedState(onVerticalSwipe)
    val mimeType = mediaMimeType(url)
    val mediaItem = remember(url, mimeType) {
        MediaItem.Builder()
            .setUri(url.trim())
            .apply { mimeType?.let { setMimeType(it) } }
            .build()
    }
    val buffering = remember(url) { mutableStateOf(true) }
    val playbackError = remember(url) { mutableStateOf<String?>(null) }
    // Prepare a useful initial buffer while the adjacent Reel is off-screen.
    // A 15-second minimum buffer gives typical short clips a substantial head start.
    val preloadLoadControl = remember(context) {
        DefaultLoadControl.Builder()
            .setBufferDurationsMs(
                5_000,  // require at least five seconds buffered before first playback
                30_000, // continue buffering ahead without unbounded memory use
                5_000,  // playback starts only after five seconds are buffered
                5_000   // also rebuild five seconds after a rebuffer
            )
            .build()
    }

    val exoPlayer = remember(url, context) {
        ExoPlayer.Builder(context)
            .setLoadControl(preloadLoadControl)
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

    LaunchedEffect(exoPlayer, autoPlay) {
        exoPlayer.playWhenReady = autoPlay
    }

    DisposableEffect(exoPlayer) {
        onDispose { exoPlayer.release() }
    }

    Box(modifier = modifier.background(Color.Black)) {
        AndroidView(
            modifier = Modifier.fillMaxSize().clipToBounds(),
            factory = { viewContext ->
                (LayoutInflater.from(viewContext)
                    .inflate(R.layout.linktube_video_player, null, false) as PlayerView).apply {
                    setBackgroundColor(android.graphics.Color.BLACK)
                    setDefaultArtwork(viewContext.getDrawable(R.drawable.linktube_mark))
                    useArtwork = true
                    useController = true
                    resizeMode = if (fillCrop) AspectRatioFrameLayout.RESIZE_MODE_ZOOM else AspectRatioFrameLayout.RESIZE_MODE_FIT
                    keepScreenOn = true
                    player = exoPlayer
                    setOnTouchListener(
                        if (onVerticalSwipe != null) {
                            createLinkTubeVerticalSwipeListener(viewContext) { direction ->
                                latestOnVerticalSwipe.value?.invoke(direction)
                            }
                        } else {
                            null
                        }
                    )
                }
            },
            update = { view ->
                if (view.player !== exoPlayer) view.player = exoPlayer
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
    onVerticalSwipe: ((Int) -> Unit)? = null
) {
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }
    val decorView = remember(activity) { activity?.window?.decorView as? ViewGroup }
    // Keep the provider target and WebView stable as the Reel changes from
    // preloaded/paused to active/playing. Autoplay is a command, not a new page.
    val target = remember(url, context.packageName) {
        createLinkTubeVideoTarget(url, autoPlay = false)
    }
    val latestTarget = rememberUpdatedState(target)
    val latestAutoPlay = rememberUpdatedState(autoPlay)
    val latestOnVerticalSwipe = rememberUpdatedState(onVerticalSwipe)
    val webViewState = remember { mutableStateOf<WebView?>(null) }
    val webViewGeneration = remember { mutableStateOf(0) }
    val loadErrorState = remember { mutableStateOf<String?>(null) }
    val youtubePlayerReadyState = remember(target.key) { mutableStateOf(false) }
    val vimeoPlayerReadyState = remember(target.key) { mutableStateOf(false) }
    val youtubePlayerState = remember(target.key) { mutableStateOf<Int?>(null) }
    val isFullscreen = remember { mutableStateOf(false) }
    val fullscreenView = remember { mutableStateOf<View?>(null) }
    val fullscreenCallback = remember { mutableStateOf<WebChromeClient.CustomViewCallback?>(null) }
    val playerBounds = remember { mutableStateOf<android.graphics.Rect?>(null) }
    val targetLoadStarted = remember(webViewGeneration.value, target.key) { mutableStateOf(false) }

    LaunchedEffect(autoPlay, target.key, youtubePlayerReadyState.value) {
        if (target.platformName == "YouTube" && youtubePlayerReadyState.value) {
            val command = if (autoPlay) {
                "window.linkTubePlayer && window.linkTubePlayer.playVideo();"
            } else {
                "window.linkTubePlayer && window.linkTubePlayer.pauseVideo();"
            }
            webViewState.value?.evaluateJavascript(command, null)
        }
    }

    LaunchedEffect(target.key, autoPlay, youtubePlayerReadyState.value, youtubePlayerState.value) {
        if (target.platformName == "YouTube") {
            if (!youtubePlayerReadyState.value) {
                delay(18_000)
                if (!youtubePlayerReadyState.value && loadErrorState.value == null) {
                    loadErrorState.value =
                        "YouTube player did not initialize. The iframe API did not become ready."
                    webViewState.value?.visibility = View.INVISIBLE
                }
            } else if (youtubePlayerState.value == null || youtubePlayerState.value == -1) {
                delay(5_000)
                if (autoPlay && youtubePlayerReadyState.value &&
                    (youtubePlayerState.value == null || youtubePlayerState.value == -1) &&
                    loadErrorState.value == null
                ) {
                    webViewState.value?.evaluateJavascript(
                        "window.linkTubePlayer && window.linkTubePlayer.playVideo();",
                        null
                    )
                    delay(3_000)
                }
                if (youtubePlayerReadyState.value &&
                    (youtubePlayerState.value == null || youtubePlayerState.value == -1) &&
                    loadErrorState.value == null
                ) {
                    loadErrorState.value =
                        "YouTube player is initialized, but playback did not start. Press Play to retry."
                }
            }
        }
    }

    // Prepare ordinary HTML5 video elements as soon as a provider page appears.
    // Browsers treat preload as a hint; playback is separately held until 5 seconds
    // are buffered where the provider exposes a same-page HTML5 video element.
    val html5PreloadScript = """
        (function() {
          function attach(video) {
            if (video.__linkTubePreloadAttached) return;
            video.__linkTubePreloadAttached = true;
            video.preload = 'auto';
            video.setAttribute('preload', 'auto');
            video.playsInline = true;
            try { if (video.readyState === 0) video.load(); } catch (e) {}
          }
          function scan() {
            document.querySelectorAll('video').forEach(attach);
          }
          scan();
          if (!window.__linkTubeVideoObserver) {
            window.__linkTubeVideoObserver = new MutationObserver(scan);
            window.__linkTubeVideoObserver.observe(document.documentElement || document.body, {
              childList: true, subtree: true
            });
            window.__linkTubeVideoScanTimer = setInterval(scan, 700);
          }
          return document.querySelectorAll('video').length;
        })();
    """.trimIndent()

    val html5PauseScript = """
        (function() {
          window.__linkTubeVideoActive = false;
          document.querySelectorAll('video').forEach(function(video) {
            if (video.__linkTubeWaitTimer) {
              clearInterval(video.__linkTubeWaitTimer);
              video.__linkTubeWaitTimer = null;
            }
            try { video.pause(); } catch (e) {}
          });
        })();
    """.trimIndent()

    val html5AutoPlayScript = """
        (function() {
          window.__linkTubeVideoActive = true;
          function bufferedAhead(video) {
            var current = video.currentTime || 0;
            for (var i = 0; i < video.buffered.length; i++) {
              var start = video.buffered.start(i);
              var end = video.buffered.end(i);
              if (start <= current + 0.25 && end >= current) {
                return Math.max(0, end - current);
              }
            }
            return 0;
          }
          function startWhenReady(video) {
            if (!video || video.__linkTubeWaitTimer) return;
            video.preload = 'auto';
            video.setAttribute('preload', 'auto');
            video.playsInline = true;
            video.__linkTubeWaitTimer = setInterval(function() {
              if (!window.__linkTubeVideoActive || !video.isConnected) {
                clearInterval(video.__linkTubeWaitTimer);
                video.__linkTubeWaitTimer = null;
                return;
              }
              var durationLeft = Number.isFinite(video.duration)
                ? Math.max(0, video.duration - (video.currentTime || 0))
                : 5;
              var required = Math.min(5, durationLeft || 5);
              if (video.readyState >= 3 && bufferedAhead(video) >= required) {
                clearInterval(video.__linkTubeWaitTimer);
                video.__linkTubeWaitTimer = null;
                var result = video.play();
                if (result && result.catch) result.catch(function() {});
              }
            }, 200);
          }
          function scan() {
            document.querySelectorAll('video').forEach(startWhenReady);
          }
          scan();
          if (!window.__linkTubeVideoObserver) {
            window.__linkTubeVideoObserver = new MutationObserver(scan);
            window.__linkTubeVideoObserver.observe(document.documentElement || document.body, {
              childList: true, subtree: true
            });
            window.__linkTubeVideoScanTimer = setInterval(scan, 700);
          }
          return document.querySelectorAll('video').length;
        })();
    """.trimIndent()

    val vimeoAutoPlayScript = """
        (function() {
          window.__linkTubeVimeoActive = true;
          window.__linkTubeVimeoDeadline = Date.now() + 30000;
          if (window.__linkTubeVimeoTryPlay) window.__linkTubeVimeoTryPlay();
        })();
    """.trimIndent()

    val vimeoPauseScript = """
        (function() {
          window.__linkTubeVimeoActive = false;
          if (window.linkTubeVimeoPlayer) {
            window.linkTubeVimeoPlayer.pause().catch(function() {});
          }
        })();
    """.trimIndent()

    LaunchedEffect(autoPlay, target.key, webViewState.value) {
        val webView = webViewState.value ?: return@LaunchedEffect
        if (target.platformName == "YouTube") {
            // YouTube has a dedicated IFrame API command above.
            return@LaunchedEffect
        }
        webView.evaluateJavascript(html5PreloadScript, null)
        when (target.platformName) {
            "Vimeo" -> webView.evaluateJavascript(
                if (autoPlay) vimeoAutoPlayScript else vimeoPauseScript,
                null
            )
            else -> webView.evaluateJavascript(
                if (autoPlay) html5AutoPlayScript else html5PauseScript,
                null
            )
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

    val webView = remember(target.key, webViewGeneration.value, activity) {
        WebView(activity ?: context).apply {
            tag = target.key
            setBackgroundColor(android.graphics.Color.BLACK)
            isVerticalScrollBarEnabled = false
            isHorizontalScrollBarEnabled = false
            overScrollMode = View.OVER_SCROLL_NEVER
            isFocusable = true
            isFocusableInTouchMode = true
            setOnTouchListener(
                if (onVerticalSwipe != null) {
                    createLinkTubeVerticalSwipeListener(context) { direction ->
                        latestOnVerticalSwipe.value?.invoke(direction)
                    }
                } else {
                    null
                }
            )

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

                    if (message.contains("LINKTUBE_YT_READY")) {
                        youtubePlayerReadyState.value = true
                        loadErrorState.value = null
                        webViewState.value?.visibility = View.VISIBLE
                    }
                    if (message.contains("LINKTUBE_VIMEO_READY")) {
                        vimeoPlayerReadyState.value = true
                        loadErrorState.value = null
                        webViewState.value?.visibility = View.VISIBLE
                    }
                    val vimeoError = Regex("LINKTUBE_VIMEO_ERROR:(.*)")
                        .find(message)
                        ?.groupValues
                        ?.getOrNull(1)
                    if (!vimeoError.isNullOrBlank()) {
                        loadErrorState.value = "Vimeo player could not load: " + vimeoError.take(180)
                        webViewState.value?.visibility = View.INVISIBLE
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
                    if (latestTarget.value.platformName != "YouTube") {
                        view?.evaluateJavascript(html5PreloadScript, null)
                        if (latestAutoPlay.value) {
                            val script = if (latestTarget.value.platformName == "Vimeo") {
                                vimeoAutoPlayScript
                            } else {
                                html5AutoPlayScript
                            }
                            view?.evaluateJavascript(script, null)
                        }
                    }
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
                android.widget.FrameLayout.LayoutParams(1, 1)
            )
            webView.bringToFront()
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
                }
            }
    ) {
        val error = loadErrorState.value
        if ((target.platformName == "YouTube" && !youtubePlayerReadyState.value ||
                target.platformName == "Vimeo" && !vimeoPlayerReadyState.value) && error == null) {
            Column(
                modifier = Modifier.align(Alignment.Center).padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                CircularProgressIndicator(color = Color.White)
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    if (target.platformName == "Vimeo") "Connecting to Vimeo..." else "Connecting to YouTube...",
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
                    vimeoPlayerReadyState.value = false
                    youtubePlayerState.value = null
                    webView.visibility = View.VISIBLE
                    webViewState.value?.let { loadLinkTubeTarget(it, target) }
                }) {
                    Text("Retry video")
                }
                if (target.pageUrl != null || target.html != null) {
                    Button(onClick = {
                        loadErrorState.value = null
                        webView.visibility = View.VISIBLE
                        webView.loadUrl(target.sourceUrl)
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
              display: block; width: 100%; height: 100%;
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

private fun vimeoPlayerHtml(playerUrl: String): String {
    return """
        <!doctype html>
        <html>
        <head>
          <meta name="viewport" content="width=device-width, initial-scale=1, maximum-scale=1">
          <meta name="referrer" content="strict-origin-when-cross-origin">
          <style>
            html, body, iframe {
              width: 100%; height: 100%; margin: 0; padding: 0;
              border: 0; overflow: hidden; background: #000;
            }
          </style>
        </head>
        <body>
          <iframe id="linktube-vimeo-player"
            src="${'$'}{playerUrl}"
            title="Vimeo video player"
            loading="eager"
            allow="autoplay; fullscreen; picture-in-picture; encrypted-media"
            referrerpolicy="strict-origin-when-cross-origin"
            allowfullscreen>
          </iframe>
          <script src="https://player.vimeo.com/api/player.js"></script>
          <script>
            (function() {
              var frame = document.getElementById('linktube-vimeo-player');
              var player = new Vimeo.Player(frame);
              window.linkTubeVimeoPlayer = player;
              window.__linkTubeVimeoActive = window.__linkTubeVimeoActive === true;
              window.__linkTubeVimeoBufferedSeconds = 0;
              window.__linkTubeVimeoPlayRequested = false;
              window.__linkTubeVimeoTryPlay = function() {
                if (!window.__linkTubeVimeoActive ||
                    Date.now() > (window.__linkTubeVimeoDeadline || 0) ||
                    window.__linkTubeVimeoPlayRequested ||
                    window.__linkTubeVimeoBufferedSeconds < 5) return;
                window.__linkTubeVimeoPlayRequested = true;
                player.play().catch(function() {
                  window.__linkTubeVimeoPlayRequested = false;
                });
              };
              player.on('progress', function(data) {
                if (data && typeof data.seconds === 'number') {
                  window.__linkTubeVimeoBufferedSeconds =
                    Math.max(window.__linkTubeVimeoBufferedSeconds, data.seconds);
                  window.__linkTubeVimeoTryPlay();
                }
              });
              player.ready().then(function() {
                console.info('LINKTUBE_VIMEO_READY');
                Promise.all([player.getVideoWidth(), player.getVideoHeight()])
                  .then(function(dimensions) {
                    console.info('LINKTUBE_VIDEO_DIMENSIONS:' +
                      dimensions[0] + 'x' + dimensions[1]);
                  }).catch(function() {});
                window.__linkTubeVimeoTryPlay();
              }).catch(function(error) {
                console.error('LINKTUBE_VIMEO_ERROR:' +
                  (error && error.message ? error.message : 'player unavailable'));
              });
            })();
          </script>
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
        val idIndex = segments.indexOfFirst { it.matches(Regex("\\d+")) }
        val id = segments.getOrNull(idIndex)?.takeIf { it.matches(Regex("\\d+")) }
        if (id != null) {
            // Vimeo unlisted links need their privacy hash preserved. It may be
            // supplied as ?h=... or as the path segment immediately after the ID.
            val privacyHash = uri.getQueryParameter("h")
                ?: segments.getOrNull(idIndex + 1)?.takeIf { it.matches(Regex("[A-Za-z0-9]+")) }
            val playerBuilder = Uri.Builder()
                .scheme("https")
                .authority("player.vimeo.com")
                .appendPath("video")
                .appendPath(id)
                .appendQueryParameter("title", "0")
                .appendQueryParameter("byline", "0")
                .appendQueryParameter("portrait", "0")
                .appendQueryParameter("autoplay", "0")
                .appendQueryParameter("playsinline", "1")
                .appendQueryParameter("preload", "auto")
                .appendQueryParameter("api", "1")
            if (!privacyHash.isNullOrBlank()) {
                playerBuilder.appendQueryParameter("h", privacyHash)
            }
            val playerUrl = playerBuilder.build().toString()
            return LinkTubeVideoTarget(
                "vimeo:" + id + ":" + privacyHash.orEmpty(),
                "Vimeo",
                sourceUrl,
                html = vimeoPlayerHtml(playerUrl),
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
                "?controls=1&fullscreen_button=1&autoplay=" + if (autoPlay) "1" else "0"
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
                statusId + "&theme=dark" + if (autoPlay) "&autoplay=1" else ""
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
}{playerUrl}"
            title="Vimeo video player"
            loading="eager"
            allow="autoplay; fullscreen; picture-in-picture; encrypted-media"
            referrerpolicy="strict-origin-when-cross-origin"
            allowfullscreen>
          </iframe>
          <script src="https://player.vimeo.com/api/player.js"></script>
          <script>
            (function() {
              var frame = document.getElementById('linktube-vimeo-player');
              var player = new Vimeo.Player(frame);
              window.linkTubeVimeoPlayer = player;
              window.__linkTubeVimeoActive = false;
              window.__linkTubeVimeoBufferedSeconds = 0;
              player.on('progress', function(data) {
                if (data && typeof data.seconds === 'number') {
                  window.__linkTubeVimeoBufferedSeconds =
                    Math.max(window.__linkTubeVimeoBufferedSeconds, data.seconds);
                }
              });
              player.ready().then(function() {
                console.info('LINKTUBE_VIMEO_READY');
                Promise.all([player.getVideoWidth(), player.getVideoHeight()])
                  .then(function(dimensions) {
                    console.info('LINKTUBE_VIDEO_DIMENSIONS:' +
                      dimensions[0] + 'x' + dimensions[1]);
                  }).catch(function() {});
              }).catch(function(error) {
                console.error('LINKTUBE_VIMEO_ERROR:' +
                  (error && error.message ? error.message : 'player unavailable'));
              });
            })();
          </script>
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
        val idIndex = segments.indexOfFirst { it.matches(Regex("\\d+")) }
        val id = segments.getOrNull(idIndex)?.takeIf { it.matches(Regex("\\d+")) }
        if (id != null) {
            // Vimeo unlisted links need their privacy hash preserved. It may be
            // supplied as ?h=... or as the path segment immediately after the ID.
            val privacyHash = uri.getQueryParameter("h")
                ?: segments.getOrNull(idIndex + 1)?.takeIf { it.matches(Regex("[A-Za-z0-9]+")) }
            val playerBuilder = Uri.Builder()
                .scheme("https")
                .authority("player.vimeo.com")
                .appendPath("video")
                .appendPath(id)
                .appendQueryParameter("title", "0")
                .appendQueryParameter("byline", "0")
                .appendQueryParameter("portrait", "0")
                .appendQueryParameter("autoplay", "0")
                .appendQueryParameter("playsinline", "1")
                .appendQueryParameter("preload", "auto")
                .appendQueryParameter("api", "1")
            if (!privacyHash.isNullOrBlank()) {
                playerBuilder.appendQueryParameter("h", privacyHash)
            }
            val playerUrl = playerBuilder.build().toString()
            return LinkTubeVideoTarget(
                "vimeo:" + id + ":" + privacyHash.orEmpty(),
                "Vimeo",
                sourceUrl,
                html = vimeoPlayerHtml(playerUrl),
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
                "?controls=1&fullscreen_button=1&autoplay=" + if (autoPlay) "1" else "0"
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
                statusId + "&theme=dark" + if (autoPlay) "&autoplay=1" else ""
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
