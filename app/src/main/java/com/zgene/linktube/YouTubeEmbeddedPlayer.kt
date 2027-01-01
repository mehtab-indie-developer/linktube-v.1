package com.zgene.linktube

import android.annotation.SuppressLint
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.util.Log
import android.net.Uri
import android.view.MotionEvent
import android.view.ViewConfiguration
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
import kotlin.math.abs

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


@SuppressLint("ClickableViewAccessibility")
private fun observeShortsTouchGestures(view: View, onVerticalSwipe: (Int) -> Unit) {
    var downX = 0f
    var downY = 0f
    var swiped = false
    var doubleTapCandidate = false
    var previousTapTime = 0L
    var previousTapX = 0f
    var previousTapY = 0f
    val configuration = ViewConfiguration.get(view.context)
    val touchSlop = (configuration.scaledTouchSlop * 1.5f).coerceAtLeast(24f)
    val swipeThreshold = (touchSlop * 2f).coerceAtLeast(48f)
    val doubleTapSlop = configuration.scaledDoubleTapSlop.toFloat()
    val doubleTapTimeout = ViewConfiguration.getDoubleTapTimeout().toLong()

    view.setOnTouchListener { target, event ->
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                downX = event.x
                downY = event.y
                swiped = false
                val elapsed = event.eventTime - previousTapTime
                val dx = event.x - previousTapX
                val dy = event.y - previousTapY
                doubleTapCandidate = previousTapTime > 0L &&
                    elapsed in 1L..doubleTapTimeout &&
                    dx * dx + dy * dy <= doubleTapSlop * doubleTapSlop
                if (doubleTapCandidate) previousTapTime = 0L
            }
            MotionEvent.ACTION_MOVE -> {
                val deltaX = event.x - downX
                val deltaY = event.y - downY
                if (!swiped &&
                    abs(deltaY) > swipeThreshold &&
                    abs(deltaY) > abs(deltaX) * 1.2f
                ) {
                    swiped = true
                    doubleTapCandidate = false
                    previousTapTime = 0L
                    onVerticalSwipe(if (deltaY < 0f) 1 else -1)
                }
            }
            MotionEvent.ACTION_UP -> {
                if (doubleTapCandidate && !swiped) {
                    showShortsDoubleTapHeart(target)
                    previousTapTime = 0L
                } else if (!swiped) {
                    previousTapTime = event.eventTime
                    previousTapX = event.x
                    previousTapY = event.y
                }
                swiped = false
                doubleTapCandidate = false
            }
            MotionEvent.ACTION_CANCEL -> {
                swiped = false
                doubleTapCandidate = false
            }
        }

        // Observe swipe/double-tap gestures without consuming touches.
        // YouTube still receives taps, including the tap needed to enable audio.
        false
    }
}
private fun showShortsDoubleTapHeart(playerView: View) {
    val decor = playerView.parent as? ViewGroup ?: return
    val density = playerView.resources.displayMetrics.density
    val heartSize = (112f * density).toInt()
    val playerLocation = IntArray(2)
    val decorLocation = IntArray(2)
    playerView.getLocationOnScreen(playerLocation)
    decor.getLocationOnScreen(decorLocation)

    val heart = android.widget.TextView(playerView.context).apply {
        text = "♥"
        setTextColor(android.graphics.Color.rgb(255, 49, 88))
        textSize = 76f
        typeface = android.graphics.Typeface.DEFAULT_BOLD
        gravity = android.view.Gravity.CENTER
        setShadowLayer(18f * density, 0f, 4f * density, android.graphics.Color.BLACK)
        alpha = 0f
        scaleX = 0.45f
        scaleY = 0.45f
        elevation = 24f * density
        importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
    }
    val params = android.widget.FrameLayout.LayoutParams(heartSize, heartSize).apply {
        leftMargin = playerLocation[0] - decorLocation[0] + (playerView.width - heartSize) / 2
        topMargin = playerLocation[1] - decorLocation[1] + (playerView.height - heartSize) / 2
    }
    decor.addView(heart, params)
    heart.bringToFront()
    heart.animate()
        .alpha(1f)
        .scaleX(1f)
        .scaleY(1f)
        .setDuration(110L)
        .withEndAction {
            heart.animate()
                .alpha(0f)
                .scaleX(1.45f)
                .scaleY(1.45f)
                .setDuration(430L)
                .withEndAction {
                    (heart.parent as? ViewGroup)?.removeView(heart)
                }
                .start()
        }
        .start()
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
/** The in-app video surface accepts YouTube videos and Shorts only. */
@Composable
internal fun LinkTubeVideoPlayer(
    url: String,
    modifier: Modifier = Modifier,
    autoPlay: Boolean = false,
    onAspectRatioDetected: (Float) -> Unit = {},
    onVerticalSwipe: ((Int) -> Unit)? = null,
    shortsOverlayViewsLabel: String? = null,
    shortsOverlayLiked: Boolean = false,
    shortsOverlayLikeCount: String = "0",
    onShortsOverlayLike: (() -> Unit)? = null,
    onShortsOverlayShare: (() -> Unit)? = null,
) {
    LinkTubeEmbeddedWebPlayer(
        url = url,
        modifier = modifier,
        autoPlay = autoPlay,
        onAspectRatioDetected = onAspectRatioDetected,
        onVerticalSwipe = onVerticalSwipe,
        shortsOverlayViewsLabel = shortsOverlayViewsLabel,
        shortsOverlayLiked = shortsOverlayLiked,
        shortsOverlayLikeCount = shortsOverlayLikeCount,
        onShortsOverlayLike = onShortsOverlayLike,
        onShortsOverlayShare = onShortsOverlayShare,
    )
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun LinkTubeEmbeddedWebPlayer(
    url: String,
    modifier: Modifier = Modifier,
    autoPlay: Boolean = false,
    onAspectRatioDetected: (Float) -> Unit = {},
    onVerticalSwipe: ((Int) -> Unit)? = null,
    shortsOverlayViewsLabel: String? = null,
    shortsOverlayLiked: Boolean = false,
    shortsOverlayLikeCount: String = "0",
    onShortsOverlayLike: (() -> Unit)? = null,
    onShortsOverlayShare: (() -> Unit)? = null,
) {
    val context = LocalContext.current
    val latestAspectRatioCallback = rememberUpdatedState(onAspectRatioDetected)
    val latestVerticalSwipeCallback = rememberUpdatedState(onVerticalSwipe)
    val latestShortsOverlayLike = rememberUpdatedState(onShortsOverlayLike)
    val latestShortsOverlayShare = rememberUpdatedState(onShortsOverlayShare)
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

    val webView = remember(target.key, webViewGeneration.value, activity, onVerticalSwipe != null) {
        WebView(activity ?: context).apply {
            tag = target.key
            setBackgroundColor(android.graphics.Color.BLACK)
            isVerticalScrollBarEnabled = false
            isHorizontalScrollBarEnabled = false
            overScrollMode = View.OVER_SCROLL_NEVER
            isFocusable = true
            isFocusableInTouchMode = true
            if (onVerticalSwipe != null) {
                observeShortsTouchGestures(this) { direction ->
                    latestVerticalSwipeCallback.value?.invoke(direction)
                }
            }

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

    // Only the compact Shorts counters/actions are layered above the WebView.
    // The full-screen touch-capturing surface is intentionally removed so all
    // remaining taps pass through to YouTube's own player controls.
    val gestureOverlay = remember(
        webView,
        decorView,
        onVerticalSwipe != null,
        shortsOverlayViewsLabel,
        shortsOverlayLiked,
        shortsOverlayLikeCount,
        onShortsOverlayLike != null,
        onShortsOverlayShare != null
    ) {
        if (onVerticalSwipe == null || decorView == null) {
            null
        } else {
            android.widget.FrameLayout(context).apply {
                setBackgroundColor(android.graphics.Color.TRANSPARENT)
                isFocusable = false
                val density = resources.displayMetrics.density
                fun dp(value: Int): Int = (value * density).toInt()

                val pillBackground = {
                    android.graphics.drawable.GradientDrawable().apply {
                        cornerRadius = dp(9).toFloat()
                        setColor(android.graphics.Color.argb(190, 0, 0, 0))
                        setStroke(dp(1).coerceAtLeast(1), android.graphics.Color.argb(55, 255, 255, 255))
                    }
                }

                if (!shortsOverlayViewsLabel.isNullOrBlank()) {
                    val viewsPill = android.widget.LinearLayout(context).apply {
                        orientation = android.widget.LinearLayout.HORIZONTAL
                        gravity = android.view.Gravity.CENTER_VERTICAL
                        setPadding(dp(12), dp(9), dp(12), dp(9))
                        background = pillBackground()

                        addView(android.widget.TextView(context).apply {
                            text = "👁"
                            setTextColor(android.graphics.Color.WHITE)
                            textSize = 20f
                            gravity = android.view.Gravity.CENTER
                        })
                        addView(android.widget.TextView(context).apply {
                            text = shortsOverlayViewsLabel
                            setTextColor(android.graphics.Color.WHITE)
                            textSize = 14f
                            typeface = android.graphics.Typeface.DEFAULT_BOLD
                            gravity = android.view.Gravity.CENTER
                            setPadding(dp(6), 0, 0, 0)
                            maxLines = 1
                        })
                    }
                    addView(
                        viewsPill,
                        android.widget.FrameLayout.LayoutParams(
                            ViewGroup.LayoutParams.WRAP_CONTENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT,
                            android.view.Gravity.BOTTOM or android.view.Gravity.START
                        ).apply {
                            leftMargin = dp(16)
                            bottomMargin = dp(16)
                        }
                    )
                }

                if (onShortsOverlayLike != null && onShortsOverlayShare != null) {
                    val actions = android.widget.LinearLayout(context).apply {
                        orientation = android.widget.LinearLayout.VERTICAL
                        gravity = android.view.Gravity.CENTER_HORIZONTAL
                    }

                    val likeButton = android.widget.LinearLayout(context).apply {
                        orientation = android.widget.LinearLayout.VERTICAL
                        gravity = android.view.Gravity.CENTER
                        setPadding(dp(4), dp(5), dp(4), dp(5))
                        isClickable = true
                        isFocusable = true
                        background = pillBackground()
                        setOnClickListener { latestShortsOverlayLike.value?.invoke() }

                        addView(android.widget.TextView(context).apply {
                            text = "👍"
                            setTextColor(android.graphics.Color.WHITE)
                            textSize = 26f
                            gravity = android.view.Gravity.CENTER
                        })
                        addView(android.widget.TextView(context).apply {
                            text = shortsOverlayLikeCount
                            setTextColor(android.graphics.Color.WHITE)
                            textSize = 13f
                            typeface = android.graphics.Typeface.DEFAULT_BOLD
                            gravity = android.view.Gravity.CENTER
                            maxLines = 1
                        })
                        addView(android.widget.TextView(context).apply {
                            text = if (shortsOverlayLiked) "Liked" else "Like"
                            setTextColor(android.graphics.Color.WHITE)
                            textSize = 11f
                            typeface = android.graphics.Typeface.DEFAULT_BOLD
                            gravity = android.view.Gravity.CENTER
                        })
                    }
                    actions.addView(
                        likeButton,
                        android.widget.LinearLayout.LayoutParams(dp(76), dp(82)).apply {
                            bottomMargin = dp(8)
                        }
                    )

                    val shareButton = android.widget.LinearLayout(context).apply {
                        orientation = android.widget.LinearLayout.VERTICAL
                        gravity = android.view.Gravity.CENTER
                        setPadding(dp(4), dp(5), dp(4), dp(5))
                        isClickable = true
                        isFocusable = true
                        background = pillBackground()
                        setOnClickListener { latestShortsOverlayShare.value?.invoke() }

                        addView(android.widget.TextView(context).apply {
                            text = "↗"
                            setTextColor(android.graphics.Color.WHITE)
                            textSize = 26f
                            gravity = android.view.Gravity.CENTER
                        })
                        addView(android.widget.TextView(context).apply {
                            text = "Share"
                            setTextColor(android.graphics.Color.WHITE)
                            textSize = 11f
                            typeface = android.graphics.Typeface.DEFAULT_BOLD
                            gravity = android.view.Gravity.CENTER
                        })
                    }
                    actions.addView(
                        shareButton,
                        android.widget.LinearLayout.LayoutParams(dp(76), dp(76))
                    )

                    addView(
                        actions,
                        android.widget.FrameLayout.LayoutParams(
                            ViewGroup.LayoutParams.WRAP_CONTENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT,
                            android.view.Gravity.BOTTOM or android.view.Gravity.END
                        ).apply {
                            rightMargin = dp(16)
                            bottomMargin = dp(16)
                        }
                    )
                }
            }
        }
    }

    LaunchedEffect(gestureOverlay, isFullscreen.value, loadErrorState.value) {
        gestureOverlay?.visibility = when {
            isFullscreen.value || loadErrorState.value != null -> View.GONE
            playerBounds.value == null -> View.INVISIBLE
            else -> View.VISIBLE
        }
    }

    DisposableEffect(webView, decorView, target.key, gestureOverlay) {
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

            gestureOverlay?.let { overlay ->
                (overlay.parent as? ViewGroup)?.removeView(overlay)
                decorView.addView(
                    overlay,
                    android.widget.FrameLayout.LayoutParams(1, 1)
                )
                overlay.visibility = View.INVISIBLE
                overlay.bringToFront()
            }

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

                    gestureOverlay?.takeIf { it.parent === decorView }?.let { overlay ->
                        val overlayParams = overlay.layoutParams
                        if (overlayParams != null &&
                            (overlayParams.width != bounds.width() || overlayParams.height != bounds.height())
                        ) {
                            overlayParams.width = bounds.width()
                            overlayParams.height = bounds.height()
                            overlay.layoutParams = overlayParams
                        }
                        overlay.translationX = bounds.left.toFloat()
                        overlay.translationY = bounds.top.toFloat()
                        if (!isFullscreen.value) {
                            overlay.visibility = View.VISIBLE
                            overlay.bringToFront()
                        }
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
            (gestureOverlay?.parent as? ViewGroup)?.removeView(gestureOverlay)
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
                    gestureOverlay?.takeIf { it.parent === decor }?.let { overlay ->
                        val overlayParams = overlay.layoutParams
                        if (overlayParams != null &&
                            (overlayParams.width != width || overlayParams.height != height)
                        ) {
                            overlayParams.width = width
                            overlayParams.height = height
                            overlay.layoutParams = overlayParams
                        }
                        overlay.translationX = left.toFloat()
                        overlay.translationY = top.toFloat()
                        if (!isFullscreen.value) {
                            overlay.visibility = View.VISIBLE
                            overlay.bringToFront()
                        }
                    }
                }
            }
    ) {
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
                Button(onClick = {
                    loadErrorState.value = null
                    youtubePlayerReadyState.value = false
                    youtubePlayerState.value = null
                    webView.visibility = View.VISIBLE
                    webViewState.value?.let { loadLinkTubeTarget(it, target) }
                }) {
                    Text("Retry video")
                }
                if (target.platformName == "YouTube") {
                    Button(onClick = {
                        runCatching {
                            context.startActivity(
                                Intent(Intent.ACTION_VIEW, Uri.parse(target.sourceUrl))
                            )
                        }
                    }) {
                        Text("Open in YouTube")
                    }
                }
            }
        }
    }
}
private fun loadLinkTubeTarget(webView: WebView, target: LinkTubeVideoTarget) {
    // Only the official YouTube IFrame player or a LinkTube-owned rejection message is loaded.
    val html = target.html ?: unsupportedPlatformPlayerHtml(
        "Only YouTube video and YouTube Shorts links are supported."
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
                  new YT.Player('player', {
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
                          event.target.setVolume(100);
                          event.target.unMute();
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

    return LinkTubeVideoTarget(
        key = "unsupported:" + sourceUrl,
        platformName = "Unsupported link",
        sourceUrl = sourceUrl,
        html = unsupportedPlatformPlayerHtml(
            "LinkTube supports YouTube videos and YouTube Shorts only. Paste a YouTube link to play."
        ),
        baseUrl = "https://linktube.invalid/"
    )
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
