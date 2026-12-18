package com.zgene.linktube

import android.annotation.SuppressLint
import android.content.Context
import android.content.ContextWrapper
import android.graphics.Color as AndroidColor
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.zgene.linktube.ui.theme.LinktubeTheme
import java.util.Locale

/**
 * Isolated YouTube playback test. Existing feed and browser files are left untouched.
 * loadDataWithBaseURL supplies the app ID as the HTTP Referer required by YouTube.
 */
private const val YOUTUBE_TEST_VIDEO_ID = "M7lc1UVf-VE"
private const val YOUTUBE_TEST_VIDEO_URL = "https://www.youtube.com/watch?v=$YOUTUBE_TEST_VIDEO_ID"
private const val YOUTUBE_APP_REFERER = "https://com.zgene.linktube/"
private const val YOUTUBE_APP_ORIGIN = "https://com.zgene.linktube"
private const val YOUTUBE_STATUS_PREFIX = "LINKTUBE_STATUS:"

class YouTubePlaybackTestActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { LinktubeTheme { YouTubePlaybackTestScreen { finish() } } }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun YouTubePlaybackTestScreen(onClose: () -> Unit) {
    val context = LocalContext.current
    val hostActivity = remember(context) { context.findComponentActivity() }
    var address by remember { mutableStateOf(YOUTUBE_TEST_VIDEO_URL) }
    var status by remember { mutableStateOf("Loading the sample video…") }
    var webView by remember { mutableStateOf<WebView?>(null) }

    val chrome = remember(hostActivity) {
        hostActivity?.let { activity -> YouTubeFullscreenChromeClient(activity) { status = it } }
    }

    fun loadVideo(url: String) {
        val id = extractYouTubeVideoId(url)
        if (id == null) {
            status = "Invalid YouTube link. Use youtube.com/watch, youtube.com/shorts or youtu.be."
            return
        }
        val player = webView
        if (player == null) {
            status = "Player is starting. Tap Load video again."
            return
        }
        status = "Connecting to YouTube…"
        player.stopLoading()
        player.loadDataWithBaseURL(
            YOUTUBE_APP_REFERER,
            buildYouTubePlayerHtml(id),
            "text/html",
            "UTF-8",
            YOUTUBE_APP_REFERER
        )
    }

    BackHandler {
        if (chrome?.isFullscreen == true) chrome.exitFullscreen() else onClose()
    }

    DisposableEffect(webView, chrome) {
        onDispose {
            chrome?.exitFullscreen()
            webView?.run {
                runCatching { stopLoading() }
                runCatching { loadUrl("about:blank") }
                runCatching { removeAllViews() }
                runCatching { destroy() }
            }
        }
    }

    Surface(Modifier.fillMaxSize(), color = Color(0xFFF5F7FB)) {
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(11.dp)
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onClose) {
                    Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
                }
                Column(Modifier.weight(1f)) {
                    Text("YouTube playback test", fontSize = 19.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF111827))
                    Text("Separate test screen · one sample video", fontSize = 11.sp, color = Color(0xFF687386))
                }
            }

            Card(
                Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(Modifier.padding(12.dp)) {
                    Text("Sample: YouTube Developers Live", fontWeight = FontWeight.Bold, color = Color(0xFF111827))
                    Text("Official YouTube embedded-player demonstration video.", fontSize = 11.sp, color = Color(0xFF687386))
                    TextButton(onClick = {
                        address = YOUTUBE_TEST_VIDEO_URL
                        loadVideo(YOUTUBE_TEST_VIDEO_URL)
                    }) { Text("Reload sample video") }
                }
            }

            OutlinedTextField(
                value = address,
                onValueChange = { address = it },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                label = { Text("YouTube video URL") },
                placeholder = { Text("https://youtu.be/...") }
            )

            Button(
                onClick = { loadVideo(address) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(11.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFED102B))
            ) {
                Icon(Icons.Filled.PlayArrow, contentDescription = null)
                Spacer(Modifier.width(4.dp))
                Text("Load video")
            }

            Box(
                Modifier.fillMaxWidth().aspectRatio(16f / 9f)
                    .clip(RoundedCornerShape(14.dp)).background(Color.Black),
                contentAlignment = Alignment.Center
            ) {
                AndroidView(
                    modifier = Modifier.fillMaxSize(),
                    factory = { viewContext ->
                        WebView(viewContext).apply {
                            setBackgroundColor(AndroidColor.BLACK)
                            settings.javaScriptEnabled = true
                            settings.domStorageEnabled = true
                            settings.loadsImagesAutomatically = true
                            settings.mediaPlaybackRequiresUserGesture = false
                            settings.javaScriptCanOpenWindowsAutomatically = false
                            settings.allowFileAccess = false
                            settings.allowContentAccess = false
                            settings.mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) settings.safeBrowsingEnabled = true

                            CookieManager.getInstance().setAcceptCookie(true)
                            CookieManager.getInstance().setAcceptThirdPartyCookies(this, true)
                            webChromeClient = chrome ?: WebChromeClient()
                            webViewClient = object : WebViewClient() {
                                override fun onReceivedError(view: WebView?, request: WebResourceRequest?, error: WebResourceError?) {
                                    if (request?.isForMainFrame == true) status = "Could not load player page. Check your internet connection."
                                }

                                override fun onReceivedHttpError(view: WebView?, request: WebResourceRequest?, errorResponse: android.webkit.WebResourceResponse?) {
                                    if (request?.isForMainFrame == true) status = "Player page returned HTTP ${errorResponse?.statusCode ?: "error"}."
                                }

                                override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                                    val scheme = request?.url?.scheme?.lowercase(Locale.US)
                                    return scheme != "https" && scheme != "http"
                                }

                                override fun onRenderProcessGone(view: WebView?, detail: android.webkit.RenderProcessGoneDetail?): Boolean {
                                    status = "Android WebView stopped. Close and reopen this test screen."
                                    return true
                                }
                            }

                            webView = this
                            loadDataWithBaseURL(
                                YOUTUBE_APP_REFERER,
                                buildYouTubePlayerHtml(YOUTUBE_TEST_VIDEO_ID),
                                "text/html",
                                "UTF-8",
                                YOUTUBE_APP_REFERER
                            )
                        }
                    },
                    update = { }
                )
            }

            Card(
                Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(Modifier.padding(12.dp)) {
                    Text("Player status", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF111827))
                    Text(status, Modifier.padding(top = 4.dp), fontSize = 12.sp, color = Color(0xFF465266))
                }
            }

            Text(
                "Tap Play inside the video. Fullscreen is supported. Paste another YouTube URL above to test it too.",
                fontSize = 11.sp,
                color = Color(0xFF687386)
            )
            Spacer(Modifier.height(8.dp))
        }
    }
}

private class YouTubeFullscreenChromeClient(
    private val activity: ComponentActivity,
    private val onStatus: (String) -> Unit
) : WebChromeClient() {
    private var fullscreenView: View? = null
    private var fullscreenCallback: WebChromeClient.CustomViewCallback? = null

    val isFullscreen: Boolean get() = fullscreenView != null

    override fun onReceivedTitle(view: WebView?, title: String?) {
        if (title?.startsWith(YOUTUBE_STATUS_PREFIX) == true) onStatus(title.removePrefix(YOUTUBE_STATUS_PREFIX))
    }

    override fun onShowCustomView(view: View, callback: WebChromeClient.CustomViewCallback) {
        if (fullscreenView != null) {
            callback.onCustomViewHidden()
            return
        }
        val root = activity.findViewById<FrameLayout>(android.R.id.content)
        fullscreenView = view
        fullscreenCallback = callback
        view.setBackgroundColor(AndroidColor.BLACK)
        root.addView(view, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT))
        val controller = WindowInsetsControllerCompat(activity.window, activity.window.decorView)
        controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller.hide(WindowInsetsCompat.Type.systemBars())
    }

    override fun onHideCustomView() = exitFullscreen()

    fun exitFullscreen() {
        val view = fullscreenView ?: return
        val root = activity.findViewById<FrameLayout>(android.R.id.content)
        runCatching { root.removeView(view) }
        fullscreenView = null
        fullscreenCallback?.onCustomViewHidden()
        fullscreenCallback = null
        runCatching {
            WindowInsetsControllerCompat(activity.window, activity.window.decorView).show(WindowInsetsCompat.Type.systemBars())
        }
    }
}

private fun extractYouTubeVideoId(input: String): String? {
    val raw = input.trim()
    if (raw.isEmpty() || raw.any(Char::isWhitespace)) return null
    val candidate = if (raw.contains("://")) raw else "https://$raw"
    val uri = runCatching { Uri.parse(candidate) }.getOrNull() ?: return null
    if (uri.scheme?.lowercase(Locale.US) !in setOf("http", "https")) return null

    val host = uri.host?.lowercase(Locale.US)?.removePrefix("www.") ?: return null
    val path = uri.pathSegments
    val id = when (host) {
        "youtu.be" -> path.firstOrNull()
        "youtube.com", "m.youtube.com", "music.youtube.com" -> when (path.firstOrNull()?.lowercase(Locale.US)) {
            "watch" -> uri.getQueryParameter("v")
            "shorts", "embed", "live" -> path.getOrNull(1)
            else -> null
        }
        "youtube-nocookie.com" -> if (path.firstOrNull() == "embed") path.getOrNull(1) else null
        else -> null
    }
    return id?.takeIf { it.matches(Regex("^[A-Za-z0-9_-]{11}$")) }
}

private fun buildYouTubePlayerHtml(videoId: String): String = """
<!doctype html>
<html>
<head>
  <meta charset="utf-8">
  <meta name="viewport" content="width=device-width, initial-scale=1, maximum-scale=1">
  <meta name="referrer" content="strict-origin-when-cross-origin">
  <title>LinkTube YouTube player</title>
  <style>
    html, body, #player { width:100%; height:100%; margin:0; padding:0; overflow:hidden; background:#000; }
  </style>
</head>
<body>
  <div id="player"></div>
  <script>
    var player;
    function reportStatus(message) {
      document.title = 'LINKTUBE_STATUS:' + message;
    }
    var apiScript = document.createElement('script');
    apiScript.src = 'https://www.youtube.com/iframe_api';
    apiScript.onerror = function() { reportStatus('Could not download YouTube player API. Check network access.'); };
    var firstScript = document.getElementsByTagName('script')[0];
    firstScript.parentNode.insertBefore(apiScript, firstScript);

    function onYouTubeIframeAPIReady() {
      try {
        player = new YT.Player('player', {
          width: '100%',
          height: '100%',
          videoId: '$videoId',
          playerVars: {
            playsinline: 1,
            controls: 1,
            fs: 1,
            rel: 0,
            enablejsapi: 1,
            origin: '$YOUTUBE_APP_ORIGIN'
          },
          events: {
            onReady: function() { reportStatus('Player ready. Tap Play in the video.'); },
            onStateChange: function(event) {
              var labels = {
                '-1':'Player ready. Tap Play in the video.',
                '0':'Video ended.',
                '1':'Playing.',
                '2':'Paused.',
                '3':'Buffering…',
                '5':'Video cued. Tap Play.'
              };
              reportStatus(labels[event.data] || 'Player state changed.');
            },
            onError: function(event) {
              var messages = {
                '2':'Invalid YouTube video ID or URL.',
                '5':'YouTube HTML5 player error. Update Android System WebView.',
                '100':'Video unavailable, private, or deleted.',
                '101':'The video owner does not allow embedded playback.',
                '150':'The video owner does not allow embedded playback.',
                '153':'YouTube did not receive the required app Referer identity.'
              };
              reportStatus(messages[event.data] || ('YouTube playback error ' + event.data + '.'));
            },
            onAutoplayBlocked: function() { reportStatus('Autoplay blocked. Tap Play in the YouTube player.'); }
          }
        });
      } catch (error) {
        reportStatus('Could not initialize the YouTube player.');
      }
    }
  </script>
</body>
</html>
""".trimIndent()

private tailrec fun Context.findComponentActivity(): ComponentActivity? = when (this) {
    is ComponentActivity -> this
    is ContextWrapper -> baseContext.findComponentActivity()
    else -> null
}
