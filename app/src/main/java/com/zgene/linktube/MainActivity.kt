package com.zgene.linktube

import android.content.Context
import android.app.DownloadManager
import android.os.Environment
import android.widget.Toast
import android.widget.ImageView
import android.graphics.drawable.GradientDrawable
import android.view.ViewOutlineProvider
import android.content.Intent
import android.net.Uri
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import java.net.URI
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.ValueCallback
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.webkit.RenderProcessGoneDetail
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.enableEdgeToEdge
import androidx.core.view.WindowCompat
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.status.SessionStatus
import io.github.jan.supabase.auth.user.UserInfo
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonPrimitive
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.Canvas
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.rememberDrawerState
import kotlinx.coroutines.launch
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.Icon
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Subscriptions
import androidx.compose.material.icons.filled.ThumbDown
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import kotlinx.coroutines.flow.collect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.layout.ContentScale
import androidx.compose.foundation.Image
import androidx.compose.material3.ExperimentalMaterial3Api
import com.zgene.linktube.ui.theme.LinktubeTheme
import kotlinx.coroutines.delay
import kotlin.math.abs
import coil.ImageLoader
import coil.decode.SvgDecoder
import coil.request.ImageRequest
import coil.compose.AsyncImage
import org.json.JSONArray
import org.json.JSONObject
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Language

@Composable
private fun LinkTubePassNavigationItem(selected: Boolean, onClick: () -> Unit) {
    val transition = rememberInfiniteTransition(label = "linktubePassSheen")
    val shinePosition by transition.animateFloat(
        initialValue = -0.42f,
        targetValue = 1.42f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "linktubePassShinePosition"
    )
    val shape = RoundedCornerShape(15.dp)
    val borderBrush = Brush.linearGradient(
        listOf(Color(0xFFE5C47D), Color(0xFF9D8BEA), Color(0xFFD5A95D))
    )
    val backgroundBrush = Brush.linearGradient(
        if (selected) {
            listOf(Color(0xFF28243A), Color(0xFF473B52), Color(0xFF342B42))
        } else {
            listOf(Color(0xFF171C2A), Color(0xFF30283E), Color(0xFF292638))
        }
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clip(shape)
            .background(backgroundBrush)
            .border(1.dp, borderBrush, shape)
            .clickable(onClick = onClick)
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val bandWidth = size.width * 0.30f
            val centerX = size.width * shinePosition
            val reflection = Path().apply {
                moveTo(centerX - bandWidth, 0f)
                lineTo(centerX, 0f)
                lineTo(centerX + bandWidth * 0.42f, size.height)
                lineTo(centerX - bandWidth * 0.58f, size.height)
                close()
            }
            drawPath(
                path = reflection,
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color.White.copy(alpha = if (selected) 0.28f else 0.22f),
                        Color(0xFFFFE7B0).copy(alpha = 0.16f),
                        Color.Transparent
                    ),
                    start = Offset(centerX - bandWidth, 0f),
                    end = Offset(centerX + bandWidth, size.height)
                )
            )
            drawLine(
                color = Color.White.copy(alpha = 0.10f),
                start = Offset(16.dp.toPx(), 1.dp.toPx()),
                end = Offset(size.width - 16.dp.toPx(), 1.dp.toPx()),
                strokeWidth = 1.dp.toPx()
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 60.dp)
                .padding(horizontal = 13.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(11.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.12f))
                    .border(1.dp, Color(0xFFFFD98A).copy(alpha = 0.55f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Star,
                    contentDescription = "LinkTube Pass",
                    tint = Color(0xFFFFD98A),
                    modifier = Modifier.size(20.dp)
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    "LinkTube Pass",
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    "BLACK  ·  GOLDEN  ·  PURPLE",
                    color = Color(0xFFE4D3AE),
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.35.sp
                )
            }
            Surface(
                color = Color(0xFFFFD98A).copy(alpha = 0.15f),
                shape = RoundedCornerShape(7.dp),
                border = androidx.compose.foundation.BorderStroke(
                    1.dp,
                    Color(0xFFFFD98A).copy(alpha = 0.38f)
                )
            ) {
                Text(
                    "EXPLORE",
                    color = Color(0xFFFFE6B4),
                    fontSize = 8.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.45.sp,
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 5.dp)
                )
            }
        }
    }
}

private val LinkRed = Color(0xFFED102B)
private val LinkBlue = Color(0xFF075CE5)
private val PageBackground get() = LinkTubeAppTheme.background
private val Ink get() = LinkTubeAppTheme.text
private val Muted get() = LinkTubeAppTheme.mutedText

internal data class LinkTubePlatform(
    val name: String,
    val color: Color,
    val url: String,
    val iconUrl: String
)

private val platforms = listOf(
    LinkTubePlatform(
        "YouTube",
        Color(0xFFFF0033),
        "https://www.youtube.com",
        "https://cdn.simpleicons.org/youtube/FF0033"
    )
)

// One application-wide Coil loader. The original brand artwork URLs and SVG decoder remain unchanged.
private object PlatformIconImageLoader {
    @Volatile
    private var shared: ImageLoader? = null

    fun get(context: Context): ImageLoader {
        return shared ?: synchronized(this) {
            shared ?: ImageLoader.Builder(context.applicationContext)
                .components { add(SvgDecoder.Factory()) }
                .build()
                .also { shared = it }
        }
    }
}

internal data class DemoVideo(
    val id: Int,
    val creator: String,
    val title: String,
    val views: String,
    val age: String,
    val category: String,
    val source: String,
    val duration: String,
    val live: Boolean,
    val first: Color,
    val second: Color,
    val thumbnail: Int,
    val avatar: Int,
    // Counts are ordered from 1-star votes through 5-star votes.
    val ratingVotes: List<Int>,
    val connectedPlatforms: List<String>,
    val contentUrl: String? = null,
    val downloadUrl: String? = null,
    val aspectRatio: Float = videoAspectRatioHint(contentUrl),
    val contentCodeOverride: String? = null,
    val contentId: String? = null,
    val viewCount: Long = 0L,
    val likeCount: Long = 0L,
    val isLiked: Boolean = false,
    val description: String = "",
    val creatorId: String? = null,
    val googleAvatarUrl: String? = null,
    // Set from the creator's active Pro Creator Pass entitlement when available.
    val hasProCreatorPass: Boolean = false
) {
    val contentCode: String get() = contentCodeOverride ?: ("LT-VID-" + id.toString().padStart(8, '0'))
    val isShortForm: Boolean get() = isNonLandscapeAspectRatio(aspectRatio)
    val topRating: Int?
        get() {
            val highestVoteCount = ratingVotes.maxOrNull() ?: 0
            return if (highestVoteCount <= 0) null
            else ratingVotes.indexOfLast { it == highestVoteCount } + 1
        }
}

private data class DemoPlaylist(
    val id: Long,
    val name: String,
    val videoIds: List<Int>,
    val cloudId: String? = null
)

private fun cleanLinkTubeContentTitle(rawTitle: String): String {
    return rawTitle.trim()
        .replace(Regex("""^\s*\[EMBED TEST\]\s*""", RegexOption.IGNORE_CASE), "")
        .replace(Regex("""^YouTube(?: Shorts)?\s*[—-]\s*""", RegexOption.IGNORE_CASE), "")
        .trim()
        .ifBlank { "YouTube video" }
}

private fun cleanLinkTubeMetadata(rawValue: String): String? {
    val value = rawValue.trim()
    if (value.isBlank()) return null
    if (value.contains("public external test link", ignoreCase = true)) return null
    if (value.equals("platform test", ignoreCase = true)) return null
    if (value.contains("iframe embed", ignoreCase = true)) return null
    if (value.contains("youtube shorts embed", ignoreCase = true)) return null
    return value
}


private fun creatorVideosFor(video: DemoVideo, allVideos: List<DemoVideo>): List<DemoVideo> =
    allVideos.filter {
        it.id != video.id &&
            it.creator == video.creator &&
            !it.isShortForm &&
            !it.contentUrl.isNullOrBlank()
    }

internal data class DemoShort(
    val id: Int,
    val creator: String,
    val title: String,
    val views: String,
    val age: String,
    val thumbnail: Int,
    val avatar: Int,
    val connectedPlatforms: List<String>,
    val ratingVotes: List<Int>,
    val contentUrl: String? = null,
    val downloadUrl: String? = null,
    val aspectRatio: Float = videoAspectRatioHint(contentUrl),
    val contentCodeOverride: String? = null,
    val contentId: String? = null,
    val viewCount: Long = 0L,
    val likeCount: Long = 0L,
    val isLiked: Boolean = false,
    val googleAvatarUrl: String? = null
) {
    val contentCode: String get() = contentCodeOverride ?: ("LT-SHT-" + id.toString().padStart(8, '0'))
    val isShortForm: Boolean get() = isNonLandscapeAspectRatio(aspectRatio)
    val topRating: Int?
        get() {
            val highestVoteCount = ratingVotes.maxOrNull() ?: 0
            return if (highestVoteCount <= 0) null
            else ratingVotes.indexOfLast { it == highestVoteCount } + 1
        }
}

private fun DemoVideo.toSavedContent() = LinkTubeSavedContent(
    contentCode = contentCode,
    contentType = if (isShortForm) "shot" else "video",
    title = title,
    creatorName = creator,
    sourcePlatform = source,
    duration = duration,
    contentUrl = contentUrl,
    downloadUrl = downloadUrl,
    contentId = contentId
)

private fun DemoShort.toSavedContent() = LinkTubeSavedContent(
    contentCode = contentCode,
    contentType = "shot",
    title = title,
    creatorName = creator,
    sourcePlatform = connectedPlatforms.firstOrNull() ?: "LinkTube",
    duration = "",
    contentUrl = contentUrl,
    downloadUrl = downloadUrl,
    contentId = contentId
)

internal fun DemoVideo.toDemoShort() = DemoShort(
    id = 300_000 + id,
    creator = creator,
    title = title,
    views = views,
    age = age,
    thumbnail = thumbnail,
    avatar = avatar,
    connectedPlatforms = connectedPlatforms,
    ratingVotes = ratingVotes,
    contentUrl = contentUrl,
    downloadUrl = downloadUrl,
    aspectRatio = aspectRatio,
    contentCodeOverride = contentCode,
    contentId = contentId,
    viewCount = viewCount,
    likeCount = likeCount,
    isLiked = isLiked,
    googleAvatarUrl = googleAvatarUrl
)

private fun DemoShort.toDemoVideo() = DemoVideo(
    id = 400_000 + id,
    creator = creator,
    title = title,
    views = views,
    age = age,
    category = "Other",
    source = connectedPlatforms.firstOrNull() ?: "LinkTube",
    duration = "Test",
    live = false,
    first = Color(0xFF202124),
    second = Color(0xFF4D6E91),
    thumbnail = thumbnail,
    avatar = avatar,
    ratingVotes = ratingVotes,
    connectedPlatforms = connectedPlatforms,
    contentUrl = contentUrl,
    downloadUrl = downloadUrl,
    aspectRatio = aspectRatio,
    contentCodeOverride = contentCode,
    contentId = contentId,
    viewCount = viewCount,
    likeCount = likeCount,
    isLiked = isLiked,
    googleAvatarUrl = googleAvatarUrl
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        LinkTubeAds.initialize(applicationContext)
        LinkTubeAppTheme.load(applicationContext)
        enableEdgeToEdge()
        setContent {
            val darkTheme = LinkTubeAppTheme.isDark
            SideEffect {
                val systemBars = WindowCompat.getInsetsController(window, window.decorView)
                systemBars.isAppearanceLightStatusBars = !darkTheme
                systemBars.isAppearanceLightNavigationBars = !darkTheme
            }
            LinktubeTheme(darkTheme = darkTheme, dynamicColor = false) {
                LinkTubeRoot()
            }
        }
    }

    override fun onPause() {
        super.onPause()
        // Persist any platform cookies changed just before LinkTube entered the background.
        CookieManager.getInstance().flush()
    }
}

@Suppress("MissingPermission")
@Composable
private fun rememberInternetAvailable(): Boolean {
    val context = LocalContext.current
    val connectivity = remember {
        context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    }
    fun currentState(): Boolean {
        val network = connectivity.activeNetwork ?: return false
        val capabilities = connectivity.getNetworkCapabilities(network) ?: return false
        return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
            capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
    }

    var online by remember { mutableStateOf(currentState()) }
    DisposableEffect(connectivity) {
        val mainHandler = Handler(Looper.getMainLooper())
        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                mainHandler.post { online = currentState() }
            }

            override fun onCapabilitiesChanged(
                network: Network,
                networkCapabilities: NetworkCapabilities
            ) {
                val validated = networkCapabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
                    networkCapabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
                mainHandler.post { online = validated }
            }

            override fun onLost(network: Network) {
                mainHandler.post { online = currentState() }
            }
        }
        connectivity.registerDefaultNetworkCallback(callback)
        onDispose {
            runCatching { connectivity.unregisterNetworkCallback(callback) }
        }
    }
    return online
}
@Composable
private fun LinkTubeRoot() {
    val online = rememberInternetAvailable()
    val context = LocalContext.current
    val linkTubeActivity = remember(context) { context.linkTubeActivity() }
    val platformIconLoader = remember(context) { PlatformIconImageLoader.get(context) }

    LaunchedEffect(online) {
        if (online) {
            platforms.asSequence()
                .map { it.iconUrl }
                .filter { it.isNotBlank() }
                .distinct()
                .forEach { iconUrl ->
                    platformIconLoader.enqueue(
                        ImageRequest.Builder(context)
                            .data(iconUrl)
                            .build()
                    )
                }
        }
    }

    val availablePlatforms = platforms

    val playlistPrefs = remember {
        context.getSharedPreferences("linktube_playlists", Context.MODE_PRIVATE)
    }
    val historyPrefs = remember {
        context.getSharedPreferences("linktube_watch_history", Context.MODE_PRIVATE)
    }
    val playlists = remember {
        mutableStateListOf<DemoPlaylist>().apply {
            val stored = runCatching {
                JSONArray(playlistPrefs.getString("items", "[]") ?: "[]")
            }.getOrElse { JSONArray() }
            for (index in 0 until stored.length()) {
                val item = stored.optJSONObject(index) ?: continue
                val name = item.optString("name").trim()
                if (name.isBlank()) continue
                val idsJson = item.optJSONArray("videoIds") ?: JSONArray()
                val ids = (0 until idsJson.length()).mapNotNull { position ->
                    idsJson.optInt(position, Int.MIN_VALUE).takeIf { it != Int.MIN_VALUE }
                }.distinct()
                add(DemoPlaylist(item.optLong("id", index.toLong() + 1L), name, ids))
            }
        }
    }

    var activeTab by remember { mutableStateOf("Home") }

    // Rewarded and interstitial ads are preloaded during app initialization.
    // Do not show an artificial five-second video-preparation countdown.
    val runAdTransition: (String, String, () -> Unit) -> Unit = { destinationTab, transitionKind, continueToDestination ->
        val activity = linkTubeActivity
        val continueOnce: () -> Unit = {
            continueToDestination()
            activeTab = destinationTab
        }

        when (transitionKind) {
            "REWARDED" -> {
                if (activity == null) {
                    Toast.makeText(context, "Unable to open the rewarded ad. Please try again.", Toast.LENGTH_SHORT).show()
                } else {
                    // If no rewarded ad is ready, the ad loader starts/retries it.
                    // Keep the current page open; never open the video before its ad.
                    LinkTubeAds.showRewardedAndWaitForDismissal(
                        activity = activity,
                        onCompleted = continueOnce,
                        onDismissedWithoutReward = {
                            Toast.makeText(context, "Complete the rewarded ad to unlock this video.", Toast.LENGTH_SHORT).show()
                        }
                    )
                }
            }
            "PROFILE" -> {
                if (activity != null) {
                    LinkTubeAds.showInterstitialForProfile(activity, continueOnce)
                } else {
                    continueOnce()
                }
            }
            else -> {
                if (activity != null) {
                    LinkTubeAds.showInterstitialBetweenVideos(activity, continueOnce)
                } else {
                    continueOnce()
                }
            }
        }
    }
    val runVideoTransition: (String, () -> Unit) -> Unit = { destinationTab, continueToVideo ->
        runAdTransition(destinationTab, "INTERSTITIAL", continueToVideo)
    }
    var selectedHomeCategories by remember { mutableStateOf(setOf("All")) }
    var searchQuery by remember { mutableStateOf("") }
    var videoItems by remember { mutableStateOf<List<DemoVideo>>(emptyList()) }
    var publicCreatorFeed by remember { mutableStateOf<List<DemoVideo>>(emptyList()) }
    val homeVideoItems = remember(videoItems, publicCreatorFeed) {
        (publicCreatorFeed + videoItems).distinctBy { it.contentCode }
    }
    val aspectRatioOverrides = remember { mutableStateMapOf<String, Float>() }
    val shortFeedItems = remember(videoItems, publicCreatorFeed, aspectRatioOverrides.toMap()) {
        (publicCreatorFeed + videoItems)
            .distinctBy { it.contentCode }
            .filter { it.isShortForm }
            .map { it.toDemoShort() }
    }
    var selectedWatchVideo by remember { mutableStateOf<DemoVideo?>(null) }
    var autoPlaySelectedWatchVideo by remember { mutableStateOf(false) }
    var videoSelectionAdActive by remember { mutableStateOf(false) }
    var playlistQueueIds by remember { mutableStateOf<List<Int>>(emptyList()) }
    var playlistQueueIndex by remember { mutableStateOf(-1) }
    var selectedShortIndex by remember { mutableStateOf(0) }
    var watchHistoryCodes by remember(historyPrefs) {
        mutableStateOf(
            runCatching {
                val saved = JSONArray(historyPrefs.getString("content_codes", "[]") ?: "[]")
                (0 until saved.length()).mapNotNull { index ->
                    saved.optString(index).takeIf { it.isNotBlank() }
                }
            }.getOrDefault(emptyList())
        )
    }
    val recordWatchHistory: (String) -> Unit = { contentCode ->
        if (contentCode.isNotBlank()) {
            val updated = (listOf(contentCode) + watchHistoryCodes).distinct().take(100)
            watchHistoryCodes = updated
            val saved = JSONArray().apply { updated.forEach { put(it) } }
            historyPrefs.edit().putString("content_codes", saved.toString()).apply()
        }
    }
    val historyVideos = remember(watchHistoryCodes, homeVideoItems) {
        watchHistoryCodes.mapNotNull { code ->
            homeVideoItems.firstOrNull { it.contentCode == code }
        }
    }
    var pendingShortContentCode by remember { mutableStateOf<String?>(null) }
    var pendingVideoContentCode by remember { mutableStateOf<String?>(null) }
    var watchReturnTab by remember { mutableStateOf("Home") }
    var shortsReturnTab by remember { mutableStateOf("Home") }

    LaunchedEffect(activeTab, selectedWatchVideo?.contentCode, selectedShortIndex, shortFeedItems) {
        val currentlyViewedCode = when (activeTab) {
            "Watch" -> selectedWatchVideo?.contentCode
            "Shorts" -> shortFeedItems.getOrNull(selectedShortIndex)?.contentCode
            else -> null
        }
        currentlyViewedCode?.let(recordWatchHistory)
    }

    LaunchedEffect(shortFeedItems, pendingShortContentCode) {
        val code = pendingShortContentCode ?: return@LaunchedEffect
        val index = shortFeedItems.indexOfFirst { it.contentCode == code }
        if (index >= 0) {
            selectedShortIndex = index
            selectedWatchVideo = null
            activeTab = "Shorts"
            pendingShortContentCode = null
        }
    }

    LaunchedEffect(videoItems, pendingVideoContentCode) {
        val code = pendingVideoContentCode ?: return@LaunchedEffect
        val video = videoItems.firstOrNull { it.contentCode == code }
        if (video != null) {
            selectedWatchVideo = video
            watchReturnTab = "Home"
            activeTab = "Watch"
            pendingVideoContentCode = null
        }
    }
    val subscribedCreators = remember { mutableStateListOf<String>() }
    var subscriptionCreators by remember { mutableStateOf<List<LinkTubeSubscriptionCreator>>(emptyList()) }
    var subscriptionFeed by remember { mutableStateOf<List<DemoVideo>>(emptyList()) }
    var subscriptionsLoading by remember { mutableStateOf(false) }
    var subscriptionsError by remember { mutableStateOf<String?>(null) }
    var subscriptionActionCreatorId by remember { mutableStateOf<String?>(null) }
    var selectedPublicCreatorId by remember { mutableStateOf<String?>(null) }
    var publicCreatorNavigationPending by remember { mutableStateOf(false) }
    var publicCreatorBundle by remember { mutableStateOf(LinkTubeProfileBundle()) }
    var publicCreatorLoading by remember { mutableStateOf(false) }
    var publicCreatorError by remember { mutableStateOf<String?>(null) }
    var publicCreatorReturnTab by remember { mutableStateOf("Subscriptions") }
    var showIntro by remember { mutableStateOf(true) }
        var browserPlatform by remember { mutableStateOf<LinkTubePlatform?>(null) }
    var browserStartUrl by remember { mutableStateOf("https://www.google.com") }
    var browserReturnTab by remember { mutableStateOf("Home") }
    val likedShortContentCodes = remember(shortFeedItems) {
        shortFeedItems.filter { it.isLiked }.map { it.contentCode }.toSet()
    }
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    var libraryExpanded by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    val savePlaylists: () -> Unit = {
        val saved = JSONArray()
        playlists.forEach { playlist ->
            val ids = JSONArray()
            playlist.videoIds.forEach { ids.put(it) }
            saved.put(
                JSONObject()
                    .put("id", playlist.id)
                    .put("name", playlist.name)
                    .put("videoIds", ids)
            )
        }
        playlistPrefs.edit().putString("items", saved.toString()).apply()
    }
    val createPlaylist: (String) -> Unit = { rawName ->
        val name = rawName.trim()
        if (name.isNotEmpty()) {
            playlists.add(DemoPlaylist(System.currentTimeMillis().coerceAtLeast(1L), name, emptyList()))
            savePlaylists()
        }
    }
    val addVideosToPlaylist: (Long, List<Int>) -> Unit = { playlistId, videoIds ->
        val index = playlists.indexOfFirst { it.id == playlistId }
        if (index >= 0) {
            playlists[index] = playlists[index].copy(
                videoIds = (playlists[index].videoIds + videoIds).distinct()
            )
            savePlaylists()
        }
    }
    val deletePlaylist: (Long) -> Unit = { playlistId ->
        val index = playlists.indexOfFirst { it.id == playlistId }
        if (index >= 0) {
            playlists.removeAt(index)
            savePlaylists()
        }
    }
    val movePlaylistVideo: (Long, Int, Int) -> Unit = { playlistId, fromIndex, toIndex ->
        val index = playlists.indexOfFirst { it.id == playlistId }
        if (index >= 0) {
            val reordered = playlists[index].videoIds.toMutableList()
            if (fromIndex in reordered.indices && toIndex in reordered.indices) {
                val movingId = reordered.removeAt(fromIndex)
                reordered.add(toIndex, movingId)
                playlists[index] = playlists[index].copy(videoIds = reordered)
                savePlaylists()
            }
        }
    }
    val movePlaylistQueue: (Int) -> Unit = { step ->
        val nextIndex = playlistQueueIndex + step
        if (nextIndex in playlistQueueIds.indices) {
            playlistQueueIndex = nextIndex
            val nextId = playlistQueueIds[nextIndex]
            videoItems.firstOrNull { it.id == nextId }?.let { nextVideo ->
                val shortIndex = shortFeedItems.indexOfFirst { it.contentCode == nextVideo.contentCode }
                if (shortIndex >= 0) {
                    selectedShortIndex = shortIndex
                    selectedWatchVideo = null
                    activeTab = "Shorts"
                } else {
                    selectedWatchVideo = nextVideo
                }
            }
        }
    }

    val authPreferences = remember {
        context.getSharedPreferences("linktube_auth_flow", Context.MODE_PRIVATE)
    }
    val accountSessionPreferences = remember {
        context.getSharedPreferences("linktube_account_session", Context.MODE_PRIVATE)
    }
    var accountSignedIn by remember { mutableStateOf(false) }
    var accountAuthReady by remember { mutableStateOf(false) }
    var signedInUser by remember { mutableStateOf<UserInfo?>(null) }
    var savedWatchLater by remember { mutableStateOf<List<LinkTubeSavedContent>>(emptyList()) }
    var cloudPlaylists by remember { mutableStateOf<List<LinkTubePlaylist>>(emptyList()) }
    var videoSaveLoading by remember { mutableStateOf(false) }
    var videoSaveError by remember { mutableStateOf<String?>(null) }
    var creatorBundle by remember { mutableStateOf(LinkTubeProfileBundle()) }
    val signedInProfileAvatarUrl = signedInUser
        ?.metadataString("avatar_url", "picture")
        ?.takeIf { it.startsWith("https://") || it.startsWith("http://") }
        ?: creatorBundle.profile?.avatarUrl
            ?.takeIf { it.startsWith("https://") || it.startsWith("http://") }
    var profileDataLoading by remember { mutableStateOf(false) }
    var profileDataError by remember { mutableStateOf<String?>(null) }
    // Keep a profile tap pending while Supabase restores the saved session at startup/resume.
    var profileOpenRequested by remember { mutableStateOf(false) }
    var showAccountDialog by remember { mutableStateOf(false) }
    var accountAuthBusy by remember { mutableStateOf(false) }
    var accountAuthError by remember { mutableStateOf<String?>(null) }
    val openProfile: () -> Unit = {
        if (!accountAuthReady) {
            // Don't show the guest popup until the saved Supabase session has been checked.
            profileOpenRequested = true
        } else if (accountSignedIn) {
            showAccountDialog = false
            if (profileDataLoading) {
                profileOpenRequested = true
            } else {
                // Open the account owner's profile directly. A full-screen interstitial here
                // interrupted navigation on some devices immediately after Google sign-in.
                activeTab = "Profile"
            }
        } else {
            accountAuthError = null
            showAccountDialog = true
        }
    }
    var contentLikeBusyId by remember { mutableStateOf<String?>(null) }

    val updateContentEngagement: (String, LinkTubeContentMetric) -> Unit = { contentId, metric ->
        val updateVideo: (DemoVideo) -> DemoVideo = { item ->
            if (item.contentId == contentId) {
                item.copy(
                    views = metric.viewCount.toString(),
                    viewCount = metric.viewCount,
                    likeCount = metric.likeCount,
                    isLiked = metric.isLiked
                )
            } else item
        }
        videoItems = videoItems.map(updateVideo)
        publicCreatorFeed = publicCreatorFeed.map(updateVideo)
        subscriptionFeed = subscriptionFeed.map(updateVideo)
        selectedWatchVideo = selectedWatchVideo?.let(updateVideo)
        creatorBundle = creatorBundle.copy(
            publishedVideos = creatorBundle.publishedVideos.map(updateVideo),
            publishedShorts = creatorBundle.publishedShorts.map(updateVideo)
        )
        publicCreatorBundle = publicCreatorBundle.copy(
            publishedVideos = publicCreatorBundle.publishedVideos.map(updateVideo),
            publishedShorts = publicCreatorBundle.publishedShorts.map(updateVideo)
        )
    }

    val toggleContentLike: (DemoVideo) -> Unit = { content ->
        val contentId = content.contentId
        when {
            signedInUser == null -> {
                Toast.makeText(context, "Sign in to sync likes.", Toast.LENGTH_SHORT).show()
                openProfile()
            }
            contentId.isNullOrBlank() -> {
                Toast.makeText(context, "Likes are available on uploaded LinkTube content.", Toast.LENGTH_SHORT).show()
            }
            contentLikeBusyId == contentId -> Unit
            else -> scope.launch {
                contentLikeBusyId = contentId
                try {
                    val metric = LinkTubeContentEngagementStore.setLiked(
                        LinkTubeAuth.client,
                        contentId,
                        !content.isLiked
                    )
                    updateContentEngagement(contentId, metric)
                } catch (error: Exception) {
                    Toast.makeText(
                        context,
                        error.message?.take(180) ?: "Could not save your like.",
                        Toast.LENGTH_LONG
                    ).show()
                } finally {
                    if (contentLikeBusyId == contentId) contentLikeBusyId = null
                }
            }
        }
    }

    // One view per signed-in player/content pair; repeat selections are idempotent.
    val recordContentViewOnce: (String?) -> Unit = { contentId ->
        if (!contentId.isNullOrBlank() && signedInUser != null) {
            scope.launch {
                runCatching {
                    LinkTubeContentEngagementStore.recordViewOnce(LinkTubeAuth.client, contentId)
                }.onSuccess { metric ->
                    updateContentEngagement(contentId, metric)
                }.onFailure { error ->
                    android.util.Log.e("LinkTubeEngagement", "Could not record selected content view.", error)
                }
            }
        }
    }

    suspend fun reloadSubscriptions(userId: String) {
        val snapshot = LinkTubeSubscriptionStore.load(LinkTubeAuth.client, userId)
        subscribedCreators.clear()
        subscribedCreators.addAll(snapshot.creatorIds)
        subscriptionCreators = snapshot.creators
        subscriptionFeed = snapshot.videos
        subscriptionsError = null
    }

    val toggleCreatorSubscription: (String) -> Unit = { creatorId ->
        val subscriberId = signedInUser?.id
        when {
            subscriberId == null -> {
                Toast.makeText(context, "Sign in to subscribe to creators.", Toast.LENGTH_SHORT).show()
                openProfile()
            }
            creatorId == subscriberId -> {
                Toast.makeText(context, "You cannot subscribe to your own channel.", Toast.LENGTH_SHORT).show()
            }
            subscriptionActionCreatorId != null -> Unit
            else -> scope.launch {
                subscriptionActionCreatorId = creatorId
                try {
                    if (subscribedCreators.contains(creatorId)) {
                        LinkTubeSubscriptionStore.unsubscribe(LinkTubeAuth.client, subscriberId, creatorId)
                        subscribedCreators.remove(creatorId)
                        Toast.makeText(context, "Unsubscribed", Toast.LENGTH_SHORT).show()
                    } else {
                        LinkTubeSubscriptionStore.subscribe(LinkTubeAuth.client, subscriberId, creatorId)
                        if (!subscribedCreators.contains(creatorId)) subscribedCreators.add(creatorId)
                        Toast.makeText(context, "Subscribed", Toast.LENGTH_SHORT).show()
                    }
                    if (activeTab == "Subscriptions") reloadSubscriptions(subscriberId)
                } catch (error: Exception) {
                    subscriptionsError = error.message?.take(220) ?: "Could not update your subscription."
                    runCatching {
                        subscribedCreators.clear()
                        subscribedCreators.addAll(
                            LinkTubeSubscriptionStore.loadCreatorIds(LinkTubeAuth.client, subscriberId)
                        )
                    }
                    Toast.makeText(
                        context,
                        subscriptionsError ?: "Could not update your subscription.",
                        Toast.LENGTH_LONG
                    ).show()
                } finally {
                    subscriptionActionCreatorId = null
                }
            }
        }
    }

    val refreshSubscriptions: () -> Unit = {
        val userId = signedInUser?.id
        if (userId != null && !subscriptionsLoading) {
            scope.launch {
                subscriptionsLoading = true
                subscriptionsError = null
                try {
                    reloadSubscriptions(userId)
                } catch (error: Exception) {
                    subscriptionsError = error.message?.take(220) ?: "Could not load subscriptions."
                } finally {
                    subscriptionsLoading = false
                }
            }
        }
    }

    val openPublicCreatorProfile: (String) -> Unit = { creatorId ->
        if (creatorId.isBlank() || publicCreatorNavigationPending) {
            Unit
        } else {
            publicCreatorNavigationPending = true
            val profileReturnTab = activeTab
            val continueToProfile: () -> Unit = {
                publicCreatorNavigationPending = false
                publicCreatorReturnTab = profileReturnTab
                selectedPublicCreatorId = creatorId
                publicCreatorBundle = LinkTubeProfileBundle()
                publicCreatorError = null
                publicCreatorLoading = true
                scope.launch {
                    try {
                        val loaded = LinkTubeProfileStore.load(LinkTubeAuth.client, creatorId)
                        publicCreatorBundle = loaded
                        if (loaded.profile == null) {
                            publicCreatorError = "This creator profile is not publicly available."
                        }
                    } catch (error: Exception) {
                        publicCreatorError = error.message?.take(240) ?: "Could not load this creator profile."
                    } finally {
                        publicCreatorLoading = false
                    }
                }
            }
            runAdTransition("Creator Profile", "PROFILE", continueToProfile)
        }
    }

    suspend fun reloadVideoCollections(userId: String) {
        savedWatchLater = LinkTubeVideoSaveStore.loadWatchLater(LinkTubeAuth.client, userId)
        cloudPlaylists = LinkTubeVideoSaveStore.loadPlaylists(LinkTubeAuth.client, userId)
        playlists.clear()
        playlists.addAll(
            cloudPlaylists.map { cloud ->
                DemoPlaylist(
                    id = cloud.id.hashCode().toLong(),
                    name = cloud.name,
                    videoIds = cloud.items.mapNotNull { item ->
                        videoItems.firstOrNull { it.contentCode == item.contentCode }?.id
                    },
                    cloudId = cloud.id
                )
            }
        )
    }

    val toggleWatchLater: (LinkTubeSavedContent) -> Unit = { content ->
        val userId = signedInUser?.id
        if (userId == null) {
            Toast.makeText(context, "Sign in to sync Watch Later.", Toast.LENGTH_SHORT).show()
            openProfile()
        } else {
            scope.launch {
                videoSaveError = null
                try {
                    val alreadySaved = savedWatchLater.any { it.contentCode == content.contentCode }
                    if (alreadySaved) {
                        LinkTubeVideoSaveStore.removeWatchLater(LinkTubeAuth.client, userId, content.contentCode)
                        Toast.makeText(context, "Removed from Watch Later", Toast.LENGTH_SHORT).show()
                    } else {
                        LinkTubeVideoSaveStore.saveWatchLater(LinkTubeAuth.client, userId, content)
                        Toast.makeText(context, "Saved to Watch Later", Toast.LENGTH_SHORT).show()
                    }
                    reloadVideoCollections(userId)
                } catch (error: Exception) {
                    videoSaveError = error.message?.take(220) ?: "Could not update Watch Later."
                    Toast.makeText(context, videoSaveError, Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    val saveContentToPlaylists: (LinkTubeSavedContent, List<String>, String) -> Unit = { content, selectedIds, rawNewName ->
        val userId = signedInUser?.id
        if (userId == null) {
            Toast.makeText(context, "Sign in to save playlists.", Toast.LENGTH_SHORT).show()
            openProfile()
        } else {
            scope.launch {
                videoSaveError = null
                try {
                    val ids = selectedIds.toMutableList()
                    val newName = rawNewName.trim()
                    if (newName.isNotBlank()) {
                        val created = LinkTubeVideoSaveStore.createPlaylist(LinkTubeAuth.client, userId, newName)
                        ids.add(created.id)
                    }
                    val distinctIds = ids.distinct()
                    val alreadyContainingIds = cloudPlaylists
                        .filter { playlist -> playlist.items.any { it.contentCode == content.contentCode } }
                        .map { it.id }
                        .toSet()
                    val idsToAdd = distinctIds.filterNot { it in alreadyContainingIds }
                    if (distinctIds.isEmpty()) {
                        Toast.makeText(context, "Choose a playlist or create one.", Toast.LENGTH_SHORT).show()
                    } else if (idsToAdd.isEmpty()) {
                        Toast.makeText(context, "Already in the selected playlist(s).", Toast.LENGTH_SHORT).show()
                    } else {
                        idsToAdd.forEach { playlistId ->
                            val order = cloudPlaylists.firstOrNull { it.id == playlistId }?.items?.size ?: 0
                            LinkTubeVideoSaveStore.addToPlaylist(LinkTubeAuth.client, userId, playlistId, content, order)
                        }
                        reloadVideoCollections(userId)
                        Toast.makeText(context, "Saved to playlist", Toast.LENGTH_SHORT).show()
                    }
                } catch (error: Exception) {
                    videoSaveError = error.message?.take(220) ?: "Could not save to playlist."
                    Toast.makeText(context, videoSaveError, Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    val createCloudPlaylist: (String) -> Unit = { rawName ->
        val userId = signedInUser?.id
        if (userId == null) {
            openProfile()
        } else {
            scope.launch {
                try {
                    LinkTubeVideoSaveStore.createPlaylist(LinkTubeAuth.client, userId, rawName)
                    reloadVideoCollections(userId)
                    Toast.makeText(context, "Playlist created", Toast.LENGTH_SHORT).show()
                } catch (error: Exception) {
                    Toast.makeText(context, error.message?.take(220) ?: "Could not create playlist.", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    val deleteCloudPlaylist: (String) -> Unit = { playlistId ->
        val userId = signedInUser?.id
        if (userId != null) {
            scope.launch {
                try {
                    LinkTubeVideoSaveStore.deletePlaylist(LinkTubeAuth.client, userId, playlistId)
                    reloadVideoCollections(userId)
                } catch (error: Exception) {
                    Toast.makeText(context, error.message?.take(220) ?: "Could not delete playlist.", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    val removeCloudPlaylistItem: (String, String) -> Unit = { playlistId, contentCode ->
        val userId = signedInUser?.id
        if (userId != null) {
            scope.launch {
                try {
                    LinkTubeVideoSaveStore.removeFromPlaylist(LinkTubeAuth.client, userId, playlistId, contentCode)
                    reloadVideoCollections(userId)
                } catch (error: Exception) {
                    Toast.makeText(context, error.message?.take(220) ?: "Could not remove item.", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    val removeWatchLaterItem: (String) -> Unit = { contentCode ->
        val userId = signedInUser?.id
        if (userId != null) {
            scope.launch {
                try {
                    LinkTubeVideoSaveStore.removeWatchLater(LinkTubeAuth.client, userId, contentCode)
                    reloadVideoCollections(userId)
                    Toast.makeText(context, "Removed from Watch Later", Toast.LENGTH_SHORT).show()
                } catch (error: Exception) {
                    Toast.makeText(context, error.message?.take(220) ?: "Could not remove saved video.", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    val openSavedContent: (LinkTubeSavedContent) -> Unit = { saved ->
        val shortIndex = shortFeedItems.indexOfFirst { it.contentCode == saved.contentCode }
        val video = videoItems.firstOrNull { it.contentCode == saved.contentCode }
        when {
            shortIndex >= 0 -> {
                selectedShortIndex = shortIndex
                activeTab = "Shorts"
            }
            video != null -> {
                selectedWatchVideo = video
                watchReturnTab = activeTab
                activeTab = "Watch"
            }
            !saved.contentUrl.isNullOrBlank() -> {
                runCatching {
                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(saved.contentUrl)))
                }.onFailure {
                    Toast.makeText(context, "Could not open this saved item.", Toast.LENGTH_SHORT).show()
                }
            }
            else -> Toast.makeText(context, "This item does not have a playable source yet.", Toast.LENGTH_SHORT).show()
        }
    }

    val startGoogleAuth: (String) -> Unit = { mode ->
        if (!LinkTubeAuth.isConfigured) {
            accountAuthError = "Supabase is not configured for this build."
        } else if (!accountAuthReady) {
            accountAuthError = "Checking your account. Please try again in a moment."
        } else {
            accountAuthBusy = true
            accountAuthError = null
            authPreferences.edit().putString("pending_auth_mode", mode).apply()
            scope.launch {
                try {
                    // Both account choices use Android Credential Manager. Supabase then
                    // identifies whether the selected Google account is new or existing.
                    LinkTubeAuth.signInWithGoogle(context, BuildConfig.GOOGLE_WEB_CLIENT_ID)
                } catch (error: Exception) {
                    authPreferences.edit().remove("pending_auth_mode").apply()
                    // Dismissing the Android account picker is not a sign-in failure.
                    if (error::class.simpleName?.contains("Cancellation", ignoreCase = true) != true) {
                        accountAuthError = error.message?.takeIf { it.isNotBlank() }
                            ?: "Google authentication could not be completed. Please try again."
                    }
                } finally {
                    accountAuthBusy = false
                }
            }
        }
    }
    val openPlatform: (LinkTubePlatform) -> Unit = { platform ->
        browserReturnTab = activeTab
        browserPlatform = platform
        browserStartUrl = platform.url
    }

    // The five-second transition gives the rewarded ad time to load before opening a selected item.
    val selectHomeVideo: (DemoVideo) -> Unit = { video ->
        val shortIndex = shortFeedItems.indexOfFirst { it.contentCode == video.contentCode }
        val destinationTab = if (shortIndex >= 0) "Shorts" else "Watch"
        runAdTransition(destinationTab, "REWARDED") {
            playlistQueueIds = emptyList()
            playlistQueueIndex = -1
            if (shortIndex >= 0) {
                selectedShortIndex = shortIndex
                selectedWatchVideo = null
            } else {
                autoPlaySelectedWatchVideo = false
                watchReturnTab = "Home"
                selectedWatchVideo = video
                recordContentViewOnce(video.contentId)
            }
        }
    }

    val selectWatchLaterVideo: (DemoVideo) -> Unit = { video ->
        val shortIndex = shortFeedItems.indexOfFirst { it.contentCode == video.contentCode }
        val destinationTab = if (shortIndex >= 0) "Shorts" else "Watch"
        runAdTransition(destinationTab, "REWARDED") {
            playlistQueueIds = emptyList()
            playlistQueueIndex = -1
            if (shortIndex >= 0) {
                shortsReturnTab = "Watch Later"
                selectedShortIndex = shortIndex
                selectedWatchVideo = null
            } else {
                autoPlaySelectedWatchVideo = false
                watchReturnTab = "Watch Later"
                selectedWatchVideo = video
                recordContentViewOnce(video.contentId)
            }
        }
    }

    val selectPlaylistVideo: (DemoVideo) -> Unit = { video ->
        runAdTransition("Watch", "REWARDED") {
            playlistQueueIds = emptyList()
            playlistQueueIndex = -1
            autoPlaySelectedWatchVideo = false
            watchReturnTab = "Playlists"
            selectedWatchVideo = video
            recordContentViewOnce(video.contentId)
        }
    }

    val selectPlaylistShort: (DemoShort) -> Unit = { short ->
        runAdTransition("Shorts", "REWARDED") {
            playlistQueueIds = emptyList()
            playlistQueueIndex = -1
            shortsReturnTab = "Playlists"
            val existingIndex = shortFeedItems.indexOfFirst { it.contentCode == short.contentCode }
            if (existingIndex >= 0) {
                selectedShortIndex = existingIndex
            } else {
                val shortVideo = short.toDemoVideo()
                if (videoItems.none { it.contentCode == short.contentCode }) {
                    videoItems = videoItems + shortVideo
                }
                pendingShortContentCode = short.contentCode
            }
        }
    }

    LaunchedEffect(LinkTubeAuth.isConfigured) {
        if (!LinkTubeAuth.isConfigured) {
            accountAuthReady = true
            return@LaunchedEffect
        }
        LinkTubeAuth.client.auth.sessionStatus.collect { status ->
            when (status) {
                SessionStatus.Initializing -> accountAuthReady = false
                is SessionStatus.Authenticated -> {
                    accountAuthReady = true
                    accountSignedIn = true
                    val user = status.session.user
                    signedInUser = user
                    accountSessionPreferences.edit()
                        .putBoolean("is_logged_in", true)
                        .putString("user_id", user?.id)
                        .putString("email", user?.email)
                        .apply()

                    if (user != null && creatorBundle.profile?.id != user.id) {
                        profileDataLoading = true
                        profileDataError = null
                        scope.launch {
                            try {
                                val loaded = LinkTubeProfileStore.load(
                            LinkTubeAuth.client,
                            user.id,
                            user.metadataString("avatar_url", "picture")
                        )
                                creatorBundle = loaded
                                val pendingMode = authPreferences.getString("pending_auth_mode", "") ?: ""
                                val shouldOpenProfile = profileOpenRequested || pendingMode.isNotBlank()
                                profileOpenRequested = false
                                if (shouldOpenProfile) {
                                    // Always land on the normal profile view after sign-in.
                                    // The user can enter editing explicitly from the profile page.
                                    activeTab = "Profile"
                                    showAccountDialog = false
                                }
                                accountAuthError = null
                                authPreferences.edit().remove("pending_auth_mode").apply()
                            } catch (error: Exception) {
                                profileDataError = error.message?.take(260) ?: "Could not load your LinkTube profile."
                                accountAuthError = profileDataError
                                if (profileOpenRequested || authPreferences.getString("pending_auth_mode", null) != null) {
                                    // Keep the user on the normal profile view even when remote
                                    // profile data is temporarily unavailable; Google details fill the header.
                                    activeTab = "Profile"
                                    showAccountDialog = false
                                }
                                profileOpenRequested = false
                            } finally {
                                profileDataLoading = false
                            }
                        }
                    } else if (profileOpenRequested && !profileDataLoading) {
                        profileOpenRequested = false
                        activeTab = "Profile"
                        showAccountDialog = false
                    }
                }
                is SessionStatus.NotAuthenticated -> {
                    accountAuthReady = true
                    accountSignedIn = false
                    signedInUser = null
                    creatorBundle = LinkTubeProfileBundle()
                    profileDataLoading = false
                    profileDataError = null
                    if (profileOpenRequested) {
                        profileOpenRequested = false
                        accountAuthError = null
                        showAccountDialog = true
                    }
                    accountSessionPreferences.edit()
                        .putBoolean("is_logged_in", false)
                        .remove("user_id")
                        .remove("email")
                        .apply()
                }
                is SessionStatus.RefreshFailure -> accountAuthReady = true
            }
        }
    }

    LaunchedEffect(signedInUser?.id) {
        val userId = signedInUser?.id
        if (userId == null) {
            savedWatchLater = emptyList()
            cloudPlaylists = emptyList()
            playlists.clear()
            videoSaveLoading = false
        } else {
            videoSaveLoading = true
            try {
                reloadVideoCollections(userId)
                videoSaveError = null
            } catch (error: Exception) {
                videoSaveError = error.message?.take(220) ?: "Could not load saved videos."
            } finally {
                videoSaveLoading = false
            }
        }
    }

    LaunchedEffect(signedInUser?.id) {
        val userId = signedInUser?.id
        if (userId == null) {
            subscribedCreators.clear()
            subscriptionCreators = emptyList()
            subscriptionFeed = emptyList()
            subscriptionsError = null
        } else {
            runCatching {
                subscribedCreators.clear()
                subscribedCreators.addAll(
                    LinkTubeSubscriptionStore.loadCreatorIds(LinkTubeAuth.client, userId)
                )
            }.onFailure {
                subscriptionsError = it.message?.take(220) ?: "Could not load subscription status."
            }
        }
    }

    LaunchedEffect(activeTab, signedInUser?.id) {
        val userId = signedInUser?.id
        if (activeTab == "Subscriptions" && userId != null) {
            subscriptionsLoading = true
            subscriptionsError = null
            try {
                reloadSubscriptions(userId)
            } catch (error: Exception) {
                subscriptionsError = error.message?.take(220) ?: "Could not load subscriptions."
            } finally {
                subscriptionsLoading = false
            }
        }
    }

    LaunchedEffect(
        online,
        activeTab,
        LinkTubeAuth.isConfigured,
        signedInUser?.id,
        signedInProfileAvatarUrl
    ) {
        if (online && LinkTubeAuth.isConfigured && activeTab == "Home") {
            runCatching {
                publicCreatorFeed = LinkTubeProfileStore.loadPublicContent(
                    LinkTubeAuth.client,
                    currentCreatorId = signedInUser?.id,
                    currentCreatorAvatarUrl = signedInProfileAvatarUrl
                )
            }
        }
    }

    LaunchedEffect(activeTab, signedInUser?.id, profileDataLoading) {
        val userId = signedInUser?.id
        if (activeTab == "Profile" && userId != null && !profileDataLoading) {
            try {
                // Refresh engagement counters when the creator returns to their profile.
                val refreshed = LinkTubeProfileStore.load(
                    LinkTubeAuth.client,
                    userId,
                    signedInProfileAvatarUrl
                )
                if (refreshed.profile?.id == userId) {
                    creatorBundle = refreshed
                    profileDataError = null
                }
            } catch (error: Exception) {
                profileDataError = error.message?.take(220)
                    ?: "Could not refresh creator profile statistics."
            }
        }
    }

    LaunchedEffect(Unit) {
        // Keep the intro visible until the vector logo formation has completed.
        delay(3000)
        showIntro = false
    }

    BackHandler(enabled = browserPlatform != null || activeTab == "Open Web" || activeTab == "Profile" || activeTab == "Creator Profile" || activeTab == "Features" || activeTab == "Create" || activeTab == "Search" || activeTab == "Watch" || activeTab == "Shorts" || activeTab == "Profile Setup" || activeTab == "Profile Edit" || activeTab == "Shop Editor" || activeTab == "Playlists" || activeTab == "Watch Later" || activeTab == "History" || activeTab == "Your Videos" || activeTab == "Monetization" || activeTab == "Analytics" || activeTab == "LinkTube Pass" || activeTab == "Settings" || activeTab == "Memes" || activeTab == "Downloads") {
        when {
            browserPlatform != null -> {
                browserPlatform = null
                activeTab = browserReturnTab
            }
            activeTab == "Features" -> activeTab = "Profile"
            activeTab == "Creator Profile" -> activeTab = publicCreatorReturnTab
            activeTab == "Profile Setup" -> activeTab = "Home"
            activeTab == "Profile Edit" -> activeTab = "Profile"
            activeTab == "Shop Editor" -> activeTab = "Profile"
            activeTab == "Profile" -> activeTab = "Home"
            activeTab == "Open Web" -> activeTab = "Home"
            activeTab == "Memes" -> activeTab = "Home"
            activeTab == "Create" -> activeTab = "Home"
            activeTab == "Search" -> activeTab = "Home"
            activeTab == "Watch" -> {
                selectedWatchVideo = null
                playlistQueueIds = emptyList()
                playlistQueueIndex = -1
                activeTab = watchReturnTab
            }
            activeTab == "Shorts" -> activeTab = shortsReturnTab
            activeTab == "History" -> activeTab = "Home"
            activeTab == "Your Videos" -> activeTab = "Home"
            activeTab == "Playlists" -> activeTab = "Home"
            activeTab == "Monetization" -> activeTab = "Home"
            activeTab == "Analytics" -> activeTab = "Home"
            activeTab == "LinkTube Pass" -> activeTab = "Home"
            activeTab == "Settings" -> activeTab = "Home"
            activeTab == "Downloads" -> activeTab = "Home"
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Do not place WebView/video surfaces inside AnimatedVisibility's graphics layer.
        // Inline hardware video can otherwise render audio with a black picture in Compose;
        // fullscreen playback works because WebView moves its video surface to the Activity window.
        if (!showIntro) {
            ModalNavigationDrawer(
            drawerState = drawerState,
            scrimColor = Color(0xA61B2C67),
            gesturesEnabled = browserPlatform == null && activeTab != "Open Web" && activeTab != "Create",
            drawerContent = {
                ModalDrawerSheet(
                    modifier = Modifier.width(LocalConfiguration.current.screenWidthDp.dp * (2f / 3f)),
                    drawerContainerColor = LinkTubeAppTheme.surface
                ) {
                    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 12.dp, vertical = 18.dp)) {
                        LinkTubeOfficialLogo(
                            modifier = Modifier.width(154.dp).height(48.dp).padding(start = 8.dp, top = 8.dp, bottom = 8.dp)
                        )
                        Text("YOUR SPACE TO WATCH & EXPLORE", color = Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp, modifier = Modifier.padding(start = 8.dp, bottom = 14.dp))
                        val primaryDestinations = listOf(
                            "Home", "Shorts", "Memes", "Subscriptions", "Library", "Downloads",
                            "Create", "LinkTube Games", "Profile", "Analytics", "Monetization", "LinkTube Pass", "Settings"
                        )
                        val libraryDestinations = listOf("History", "Your Videos", "Watch Later", "Playlists")
                        primaryDestinations.forEach { destination ->
                            val destinationIcon = when (destination) {
                                "Home" -> Icons.Filled.Home
                                "Shorts" -> Icons.Filled.PlayArrow
                                "Memes" -> Icons.Filled.EmojiEvents
                                "Subscriptions" -> Icons.Filled.Subscriptions
                                "Library" -> Icons.Filled.VideoLibrary
                                "Downloads" -> Icons.Filled.Download
                                "Create" -> Icons.Filled.Add
                                "LinkTube Games" -> Icons.Filled.SportsEsports
                                "Profile" -> Icons.Filled.AccountCircle
                                "Analytics" -> Icons.Filled.BarChart
                                "Monetization" -> Icons.Filled.AccountBalanceWallet
                                "LinkTube Pass" -> Icons.Filled.Star
                                else -> Icons.Filled.Settings
                            }
                            val libraryIsActive = destination == "Library" && activeTab in libraryDestinations
                            if (destination == "LinkTube Pass") {
                                LinkTubePassNavigationItem(
                                    selected = activeTab == destination,
                                    onClick = {
                                        activeTab = destination
                                        scope.launch { drawerState.close() }
                                    }
                                )
                            } else {
                                NavigationDrawerItem(
                                    label = {
                                        if (destination == "Library") {
                                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                                Text(destination, fontWeight = if (libraryIsActive) FontWeight.Bold else FontWeight.Medium)
                                                Spacer(Modifier.weight(1f))
                                                Text(if (libraryExpanded) "⌃" else "⌄", color = Muted, fontSize = 17.sp)
                                            }
                                        } else {
                                            Text(destination, fontWeight = if (activeTab == destination) FontWeight.Bold else FontWeight.Medium)
                                        }
                                    },
                                    selected = activeTab == destination || libraryIsActive,
                                    onClick = {
                                        if (destination == "Library") {
                                            libraryExpanded = !libraryExpanded
                                        } else {
                                            if (destination == "Profile") openProfile() else activeTab = destination
                                            scope.launch { drawerState.close() }
                                        }
                                    },
                                    modifier = Modifier.padding(vertical = 2.dp),
                                    icon = {
                                        Icon(
                                            imageVector = destinationIcon,
                                            contentDescription = destination,
                                            tint = if (activeTab == destination || libraryIsActive) LinkRed else LinkBlue,
                                            modifier = Modifier.size(21.dp)
                                        )
                                    }
                                )
                            }
                            if (destination == "Library" && libraryExpanded) {
                                libraryDestinations.forEach { libraryDestination ->
                                    val libraryIcon = when (libraryDestination) {
                                        "History" -> Icons.Filled.History
                                        "Your Videos" -> Icons.Filled.VideoLibrary
                                        "Watch Later" -> Icons.Filled.AccessTime
                                        else -> Icons.Filled.VideoLibrary
                                    }
                                    NavigationDrawerItem(
                                        label = {
                                            Text(
                                                libraryDestination,
                                                fontWeight = if (activeTab == libraryDestination) FontWeight.Bold else FontWeight.Normal,
                                                fontSize = 13.sp
                                            )
                                        },
                                        selected = activeTab == libraryDestination,
                                        onClick = {
                                            activeTab = libraryDestination
                                            scope.launch { drawerState.close() }
                                        },
                                        modifier = Modifier.padding(start = 22.dp, top = 1.dp, bottom = 1.dp),
                                        icon = {
                                            Icon(
                                                imageVector = libraryIcon,
                                                contentDescription = libraryDestination,
                                                tint = if (activeTab == libraryDestination) LinkRed else Muted,
                                                modifier = Modifier.size(19.dp)
                                            )
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        ) {
        Scaffold(
            containerColor = PageBackground,
            bottomBar = {
                if (browserPlatform == null && activeTab != "Open Web" && activeTab != "Features" && activeTab != "Create" && activeTab != "Search" && activeTab != "Watch" && activeTab != "Shorts" && activeTab != "Memes" && activeTab != "Profile Setup" && activeTab != "Profile Edit" && activeTab != "Shop Editor" && activeTab != "Monetization" && activeTab != "Analytics" && activeTab != "LinkTube Pass" && activeTab != "LinkTube Games" ) {
                    LinkTubeNavigation(
                        selected = if (activeTab == "Creator Profile") publicCreatorReturnTab else activeTab,
                        onSelected = {
                            if (it == "Profile") openProfile()
                            else { activeTab = it;  }
                        }
                    )
                }
            }
        ) { padding ->
            if (browserPlatform != null) {
                Box(modifier = Modifier.fillMaxSize().padding(padding)) {
                    LinkTubeBrowser(
                        platform = browserPlatform,
                        startUrl = browserStartUrl,
                        online = online,
                        onBack = {
                            browserPlatform = null
                            activeTab = browserReturnTab
                        }
                    )
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                ) {
                if (activeTab == "Profile Setup" || activeTab == "Profile Edit") {
                    val user = signedInUser
                    if (user == null) {
                        UniverseAuthRequired(onBack = { activeTab = "Home" })
                    } else {
                        LinkTubeProfileEditorScreen(
                            client = LinkTubeAuth.client,
                            userId = user.id,
                            email = user.email.orEmpty(),
                            googleName = user.metadataString("full_name", "name").orEmpty(),
                            googleAvatarUrl = user.metadataString("avatar_url", "picture"),
                            initialProfile = creatorBundle.profile,
                            initialLinks = creatorBundle.links,
                            isFirstSetup = activeTab == "Profile Setup",
                            onBack = { activeTab = if (activeTab == "Profile Edit") "Profile" else "Home" },
                            onSaved = {
                                scope.launch {
                                    try {
                                        creatorBundle = LinkTubeProfileStore.load(
                                            LinkTubeAuth.client,
                                            user.id,
                                            user.metadataString("avatar_url", "picture")
                                        )
                                        profileDataError = null
                                        activeTab = "Profile"
                                    } catch (error: Exception) {
                                        profileDataError = error.message?.take(260) ?: "Profile saved, but could not reload it."
                                    }
                                }
                            }
                        )
                    }
                } else if (activeTab == "Shop Editor") {
                    val user = signedInUser
                    if (user == null) {
                        UniverseAuthRequired(onBack = { activeTab = "Home" })
                    } else {
                        LinkTubeShopEditorScreen(
                            client = LinkTubeAuth.client,
                            userId = user.id,
                            existingProductCount = creatorBundle.products.size,
                            onBack = { activeTab = "Profile" },
                            onSaved = {
                                scope.launch {
                                    try {
                                        creatorBundle = LinkTubeProfileStore.load(
                                            LinkTubeAuth.client,
                                            user.id,
                                            user.metadataString("avatar_url", "picture")
                                        )
                                        activeTab = "Profile"
                                    } catch (error: Exception) {
                                        profileDataError = error.message?.take(260) ?: "Product saved, but could not reload your shop."
                                        activeTab = "Profile"
                                    }
                                }
                            }
                        )
                    }
                } else if (activeTab == "Watch") {
                    val watchVideo = selectedWatchVideo
                    if (watchVideo != null) {
                        LinkTubeWatchPage(
                            video = watchVideo,
                            autoPlaySelectedVideo = autoPlaySelectedWatchVideo,
                            creatorVideos = creatorVideosFor(
                                watchVideo,
                                (videoItems + publicCreatorFeed + subscriptionFeed).distinctBy { it.contentCode }
                            ),
                            otherVideos = (videoItems + publicCreatorFeed + subscriptionFeed).filter {
                                it.id != watchVideo.id &&
                                    it.creator != watchVideo.creator &&
                                    !it.isShortForm &&
                                    !it.contentUrl.isNullOrBlank()
                            },
                            availablePlatforms = availablePlatforms,
                            onBack = {
                                selectedWatchVideo = null
                                autoPlaySelectedWatchVideo = false
                                playlistQueueIds = emptyList()
                                playlistQueueIndex = -1
                                activeTab = watchReturnTab
                            },
                            onShare = {
                                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, "${watchVideo.title} — LinkTube")
                                }
                                context.startActivity(Intent.createChooser(shareIntent, "Share video"))
                            },
                            onVideoClick = { nextVideo ->
                                when {
                                    nextVideo.id == watchVideo.id -> Unit
                                    nextVideo.contentUrl.isNullOrBlank() -> {
                                        Toast.makeText(context, "This item has no playable video source.", Toast.LENGTH_SHORT).show()
                                    }
                                    videoSelectionAdActive -> {
                                        Toast.makeText(context, "A video unlock is already in progress.", Toast.LENGTH_SHORT).show()
                                    }
                                    linkTubeActivity == null -> {
                                        Toast.makeText(context, "Unable to open the rewarded ad.", Toast.LENGTH_SHORT).show()
                                    }
                                    else -> {
                                        videoSelectionAdActive = true
                                        val adStarted = LinkTubeAds.showRewardedAndWaitForDismissal(
                                            activity = linkTubeActivity,
                                            onCompleted = {
                                                // Keep this Watch page open and autoplay the newly selected video.
                                                videoSelectionAdActive = false
                                                playlistQueueIds = emptyList()
                                                playlistQueueIndex = -1
                                                autoPlaySelectedWatchVideo = true
                                                selectedWatchVideo = nextVideo
                                                recordContentViewOnce(nextVideo.contentId)
                                            },
                                            onDismissedWithoutReward = {
                                                videoSelectionAdActive = false
                                                Toast.makeText(
                                                    context,
                                                    "Complete the rewarded ad to unlock this video.",
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                            }
                                        )
                                        if (!adStarted) videoSelectionAdActive = false
                                    }
                                }
                            },
                            onPlatformClick = openPlatform,
                            onAspectRatioDetected = { ratio ->
                                if (ratio.isFinite() && ratio > 0f &&
                                    kotlin.math.abs(ratio - watchVideo.aspectRatio) > 0.02f
                                ) {
                                    aspectRatioOverrides[watchVideo.contentCode] = ratio
                                    val updatedVideo = watchVideo.copy(aspectRatio = ratio)
                                    videoItems = videoItems.map { item ->
                                        if (item.contentCode == watchVideo.contentCode) updatedVideo else item
                                    }
                                    selectedWatchVideo = updatedVideo
                                    if (isNonLandscapeAspectRatio(ratio)) {
                                        pendingShortContentCode = watchVideo.contentCode
                                    }
                                }
                            },
                            onToggleLike = { toggleContentLike(watchVideo) },
                            watchLaterSaved = savedWatchLater.any { it.contentCode == watchVideo.contentCode },
                            playlists = cloudPlaylists,
                            onToggleWatchLater = { toggleWatchLater(watchVideo.toSavedContent()) },
                            onSaveToPlaylists = { ids, newName ->
                                saveContentToPlaylists(watchVideo.toSavedContent(), ids, newName)
                            },
                            onDownload = { startDirectVideoDownload(context, watchVideo.toSavedContent()) },
                            downloadAvailable = !watchVideo.downloadUrl.isNullOrBlank(),
                            playlistPosition = (playlistQueueIndex + 1).takeIf { playlistQueueIds.isNotEmpty() },
                            playlistSize = playlistQueueIds.size,
                            canGoToPrevious = playlistQueueIndex > 0 && playlistQueueIds.isNotEmpty(),
                            canGoToNext = playlistQueueIndex >= 0 && playlistQueueIndex < playlistQueueIds.lastIndex,
                            onPreviousVideo = { movePlaylistQueue(-1) },
                            onNextVideo = {
                                val nextQueuedVideo = videoItems.firstOrNull {
                                    it.id == playlistQueueIds.getOrNull(playlistQueueIndex + 1)
                                }
                                val continueToNextVideo = { movePlaylistQueue(1) }
                                if (watchVideo.contentUrl.isNullOrBlank() && nextQueuedVideo?.contentUrl.isNullOrBlank()) {
                                    runVideoTransition("Watch", continueToNextVideo)
                                } else {
                                    continueToNextVideo()
                                }
                            },
                            // Keep the Subscribe control visible on every creator-owned video.
                            // The shared toggle handler safely blocks self-subscription.
                            showSubscribeButton = !watchVideo.creatorId.isNullOrBlank(),
                            isSubscribed = watchVideo.creatorId?.let { subscribedCreators.contains(it) } == true,
                            subscriptionBusy = watchVideo.creatorId == subscriptionActionCreatorId,
                            onToggleSubscription = {
                                watchVideo.creatorId?.let(toggleCreatorSubscription)
                            }
                        )
                    }

                } else if (activeTab == "Playlists") {
                    if (signedInUser == null) {
                        UniverseAuthRequired(onBack = { activeTab = "Home" })
                    } else {
                        LinkTubeCloudPlaylistsScreen(
                            playlists = cloudPlaylists,
                            videos = homeVideoItems,
                            shorts = shortFeedItems,
                            onBack = { activeTab = "Home" },
                            onCreatePlaylist = createCloudPlaylist,
                            onDeletePlaylist = deleteCloudPlaylist,
                            onRemoveItem = removeCloudPlaylistItem,
                            onCreatorClick = openPublicCreatorProfile,
                            onSelectVideo = selectPlaylistVideo,
                            onSelectShort = selectPlaylistShort,
                            onShareVideo = { sharedVideo ->
                                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(
                                Intent.EXTRA_TEXT,
                                "${cleanLinkTubeContentTitle(sharedVideo.title)} — ${sharedVideo.contentUrl ?: "LinkTube"}"
                                )
                                }
                                context.startActivity(Intent.createChooser(shareIntent, "Share video"))
                            }
                        )
                    }
                } else if (activeTab == "Monetization") {
                    if (signedInUser == null) {
                        UniverseAuthRequired(onBack = { activeTab = "Home" })
                    } else {
                        LinkTubeCreatorEarningsDashboard(
                            client = LinkTubeAuth.client,
                            onBack = { activeTab = "Home" }
                        )
                    }
                } else if (activeTab == "Analytics") {
                    if (signedInUser == null) {
                        UniverseAuthRequired(onBack = { activeTab = "Home" })
                    } else {
                        LinkTubeVideoAnalyticsDashboard(
                            client = LinkTubeAuth.client,
                            onBack = { activeTab = "Home" }
                        )
                    }
                } else if (activeTab == "LinkTube Pass") {
                    LinkTubePassScreen(onBack = { activeTab = "Home" })
                } else if (activeTab == "Search") {
                    LinkTubeSearchScreen(
                        query = searchQuery,
                        onQueryChange = { searchQuery = it },
                        videos = homeVideoItems,
                        onBack = { activeTab = "Home" },
                        onVideoClick = { video ->
                            playlistQueueIds = emptyList()
                            playlistQueueIndex = -1
                            val shortIndex = shortFeedItems.indexOfFirst { it.contentCode == video.contentCode }
                            if (shortIndex >= 0) {
                                selectedShortIndex = shortIndex
                                shortsReturnTab = "Search"
                                activeTab = "Shorts"
                            } else {
                                watchReturnTab = "Search"
                                selectedWatchVideo = video
                                activeTab = "Watch"
                            }
                        },
                        onCreatorClick = openPublicCreatorProfile,
                        onShareVideo = { searchVideo ->
                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, "${cleanLinkTubeContentTitle(searchVideo.title)} — ${searchVideo.contentUrl ?: "LinkTube"}")
                            }
                            context.startActivity(Intent.createChooser(shareIntent, "Share video"))
                        },
                        onToggleWatchLater = { searchVideo ->
                            toggleWatchLater(searchVideo.toSavedContent())
                        },
                        savedWatchLaterContentCodes = savedWatchLater.map { it.contentCode }.toSet()
                    )
                } else if (activeTab == "Creator Profile") {
                    val creatorId = selectedPublicCreatorId
                    val publicProfile = publicCreatorBundle.profile
                    when {
                        publicCreatorLoading -> Box(
                            modifier = Modifier.fillMaxSize().background(PageBackground),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = LinkBlue)
                        }
                        creatorId == null || publicProfile == null -> Column(
                            modifier = Modifier.fillMaxSize().background(PageBackground).padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                publicCreatorError ?: "Creator profile unavailable.",
                                color = Ink,
                                fontSize = 13.sp,
                                textAlign = TextAlign.Center
                            )
                            Spacer(Modifier.height(12.dp))
                            Button(
                                onClick = { activeTab = publicCreatorReturnTab },
                                colors = ButtonDefaults.buttonColors(containerColor = LinkBlue)
                            ) { Text("Back", color = Color.White) }
                        }
                        else -> LinkTubeCreatorUniverseScreen(
                            client = LinkTubeAuth.client,
                            profile = publicProfile,
                            links = publicCreatorBundle.links,
                            modules = publicCreatorBundle.modules,
                            products = publicCreatorBundle.products,
                            publishedVideos = publicCreatorBundle.publishedVideos,
                            publishedShorts = publicCreatorBundle.publishedShorts,
                            publishedMemes = publicCreatorBundle.publishedMemes,
                            availablePlatforms = availablePlatforms,
                            onPlatformClick = openPlatform,
                            onOpenVideo = { video ->
                                playlistQueueIds = emptyList()
                                playlistQueueIndex = -1
                                if (video.isShortForm) {
                                    if (videoItems.none { it.contentCode == video.contentCode }) {
                                        videoItems = videoItems + video
                                    }
                                    shortsReturnTab = "Creator Profile"
                                    pendingShortContentCode = video.contentCode
                                } else {
                                    autoPlaySelectedWatchVideo = false
                                    watchReturnTab = "Creator Profile"
                                    selectedWatchVideo = video
                                    activeTab = "Watch"
                                }
                            },
                            onBack = { activeTab = publicCreatorReturnTab },
                            onEditProfile = {},
                            onAddProduct = {},
                            onOpenProduct = { url ->
                                runCatching {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                                }.onFailure {
                                    publicCreatorError = it.message?.take(220) ?: "Could not open this link."
                                }
                            },
                            onShareProfile = {
                                val shareTarget = publicProfile.websiteUrl
                                    ?: publicCreatorBundle.links.firstOrNull { it.isVisible && it.platform == "YouTube" }?.url
                                val shareText = buildString {
                                    append("Find ${publicProfile.channelName} on LinkTube")
                                    if (!shareTarget.isNullOrBlank()) append("\n").append(shareTarget)
                                }
                                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, shareText)
                                }
                                context.startActivity(Intent.createChooser(shareIntent, "Share profile"))
                            },
                            onCreatorClick = openPublicCreatorProfile,
                            onShareVideo = { creatorVideo ->
                                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(
                                        Intent.EXTRA_TEXT,
                                        "${cleanLinkTubeContentTitle(creatorVideo.title)} — ${creatorVideo.contentUrl ?: "LinkTube"}"
                                    )
                                }
                                context.startActivity(Intent.createChooser(shareIntent, "Share video"))
                            },
                            onToggleWatchLater = { creatorVideo ->
                                toggleWatchLater(creatorVideo.toSavedContent())
                            },
                            savedWatchLaterContentCodes = savedWatchLater.map { it.contentCode }.toSet(),
                            isOwnProfile = false,
                            isSubscribed = subscribedCreators.contains(creatorId),
                            subscriptionBusy = subscriptionActionCreatorId == creatorId,
                            onToggleSubscription = { toggleCreatorSubscription(creatorId) }
                        )
                    }
                } else if (activeTab == "Profile" || activeTab == "Your Videos") {
                    val accountUser = signedInUser
                    val profile = creatorBundle.profile ?: accountUser?.let { user ->
                        val displayName = user.metadataString("full_name", "name")
                            ?: user.email?.substringBefore("@")?.takeIf { it.isNotBlank() }
                            ?: "LinkTube Creator"
                        LinkTubeProfile(
                            id = user.id,
                            channelName = displayName,
                            profession = "",
                            bio = "",
                            avatarUrl = user.metadataString("avatar_url", "picture"),
                            country = "",
                            websiteUrl = null,
                            profileComplete = false
                        )
                    }
                    if (profile == null) {
                        UniverseAuthRequired(onBack = { activeTab = "Home" })
                    } else {
                        LinkTubeCreatorUniverseScreen(
                            client = LinkTubeAuth.client,
                            profile = profile.copy(
                                avatarUrl = signedInProfileAvatarUrl ?: profile.avatarUrl
                            ),
                            links = creatorBundle.links,
                            modules = creatorBundle.modules,
                            products = creatorBundle.products,
                            publishedVideos = creatorBundle.publishedVideos.map { video ->
                                video.copy(googleAvatarUrl = signedInProfileAvatarUrl ?: video.googleAvatarUrl)
                            },
                            publishedShorts = creatorBundle.publishedShorts.map { short ->
                                short.copy(googleAvatarUrl = signedInProfileAvatarUrl ?: short.googleAvatarUrl)
                            },
                            publishedMemes = creatorBundle.publishedMemes,
                            availablePlatforms = availablePlatforms,
                            onPlatformClick = openPlatform,
                            onOpenVideo = { video ->
                                playlistQueueIds = emptyList()
                                playlistQueueIndex = -1
                                autoPlaySelectedWatchVideo = false
                                watchReturnTab = "Profile"
                                selectedWatchVideo = video
                                activeTab = "Watch"
                            },
                            onBack = { activeTab = "Home" },
                            onEditProfile = { activeTab = "Profile Edit" },
                            onAddProduct = { activeTab = "Shop Editor" },
                            onOpenProduct = { url ->
                                runCatching {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                                }.onFailure {
                                    profileDataError = it.message ?: "Could not open this link."
                                }
                            },
                            onShareProfile = {
                                val shareTarget = profile.websiteUrl
                                    ?: creatorBundle.links.firstOrNull { it.isVisible && it.platform == "YouTube" }?.url
                                val shareText = buildString {
                                    append("Find ${profile.channelName} on LinkTube")
                                    if (!shareTarget.isNullOrBlank()) append("\n").append(shareTarget)
                                }
                                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, shareText)
                                }
                                context.startActivity(Intent.createChooser(shareIntent, "Share profile"))
                            },
                            isOwnProfile = true,
                            isSubscribed = subscribedCreators.contains(profile.id),
                            subscriptionBusy = subscriptionActionCreatorId == profile.id,
                            onToggleSubscription = { toggleCreatorSubscription(profile.id) }
                        )
                    }
                } else if (activeTab == "Features") {
                    LinkTubeFeaturesReferenceScreen(
                        onBack = { activeTab = "Profile" },
                        onJoin = { activeTab = "Home" }
                    )
                } else if (activeTab == "Create") {
                    LinkTubeCreateScreen(
                        online = online,
                        client = LinkTubeAuth.client,
                        creatorId = signedInUser?.id,
                        creatorChannelName = creatorBundle.profile?.channelName
                            ?: signedInUser?.metadataString("full_name", "name").orEmpty(),
                        creatorAvatarUrl = signedInProfileAvatarUrl.orEmpty(),
                        onBack = { activeTab = "Home" },
                        onPublished = {
                            val publishedByUserId = signedInUser?.id
                            if (publishedByUserId == null) {
                                activeTab = "Profile"
                            } else {
                                scope.launch {
                                    profileDataLoading = true
                                    try {
                                        creatorBundle = LinkTubeProfileStore.load(
                                            LinkTubeAuth.client,
                                            publishedByUserId,
                                            signedInProfileAvatarUrl
                                        )
                                        profileDataError = null
                                    } catch (error: Exception) {
                                        profileDataError = error.message?.take(260)
                                            ?: "Published successfully, but the profile could not refresh."
                                    } finally {
                                        profileDataLoading = false
                                        activeTab = "Profile"
                                        Toast.makeText(
                                            context,
                                            "Published successfully",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                }
                            }
                        }
                    )
                } else {
                    Column(
                        modifier = Modifier.fillMaxSize()
                    ) {
                        if (activeTab != "LinkTube Games" ) {
                            LinkTubeHeader(
                                onSearch = { activeTab = "Search";  },
                                onNotifications = { activeTab = "Notifications" },
                                onProfile = openProfile,
                                profileAvatarUrl = signedInProfileAvatarUrl,
                                onMenu = {
                                    if (activeTab == "Shorts" || activeTab == "Memes") {
                                        activeTab = "Home"
                                    } else {
                                        scope.launch { if (drawerState.isClosed) drawerState.open() else drawerState.close() }
                                    }
                                },
                                isShorts = activeTab == "Shorts" || activeTab == "Memes"
                            )
                        }
    
                        if (!online ) {
                            OfflineNotice()
                        }

                        when (activeTab) {
                            "Memes" -> LinkTubeMemesScreen(
                                viewerId = signedInUser?.id,
                                viewerAvatarUrl = signedInProfileAvatarUrl,
                                subscribedCreatorIds = subscribedCreators.toSet(),
                                subscriptionBusyCreatorId = subscriptionActionCreatorId,
                                onToggleSubscribe = toggleCreatorSubscription
                            )
                            "LinkTube Games" -> LinkTubeGamesScreen(
                                onBackToHome = { activeTab = "Home" },
                                onOpenPass = { activeTab = "LinkTube Pass" }
                            )
                            "Home" -> {
                                val homeFilterCategories = remember(homeVideoItems) {
                                    (
                                        listOf("All", "Trending") +
                                            LINKTUBE_VIDEO_CATEGORIES +
                                            homeVideoItems.map { it.category }
                                    ).map { it.trim() }.filter { it.isNotBlank() }.distinct()
                                }
                                LinkTubeHomeTopNavigation(
                                    categories = homeFilterCategories,
                                    selectedCategories = selectedHomeCategories,
                                    onCategoriesConfirmed = { selectedHomeCategories = it },
                                    onShorts = {
                                        selectedShortIndex = 0
                                        activeTab = "Shorts"
                                    },
                                    onMemes = { activeTab = "Memes" }
                                )
                                val visible = homeVideoItems.filter { video ->
                                    !video.isShortForm && (
                                        selectedHomeCategories.isEmpty() ||
                                            "All" in selectedHomeCategories ||
                                            video.category in selectedHomeCategories ||
                                            ("Trending" in selectedHomeCategories && video.views.contains("K"))
                                    )
                                }
                                LazyColumn(
                                    modifier = Modifier.fillMaxSize(),
                                    contentPadding = PaddingValues(
                                        start = 12.dp,
                                        end = 12.dp,
                                        top = 12.dp,
                                        bottom = 92.dp
                                    ),
                                    verticalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    if (visible.isNotEmpty()) {
                                        item {
                                            LinkTubeHomeVideoCard(
                                                video = visible.first(),
                                                onCreatorClick = openPublicCreatorProfile,
                                                onSelectClick = selectHomeVideo,
                                                onShareClick = { sharedVideo ->
                                                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                                        type = "text/plain"
                                                        putExtra(
                                                            Intent.EXTRA_TEXT,
                                                            "${cleanLinkTubeContentTitle(sharedVideo.title)} — ${sharedVideo.contentUrl ?: "LinkTube"}"
                                                        )
                                                    }
                                                    context.startActivity(Intent.createChooser(shareIntent, "Share video"))
                                                },
                                                onSaveClick = { savedVideo ->
                                                    toggleWatchLater(savedVideo.toSavedContent())
                                                }
                                            )
                                        }
                                    }
                                    item {
                                        ShortsStrip(
                                            shorts = shortFeedItems,
                                            onSeeAll = {
                                                selectedShortIndex = 0
                                                activeTab = "Shorts"
                                            },
                                            onShortClick = { short ->
                                                selectedShortIndex = shortFeedItems.indexOf(short).coerceAtLeast(0)
                                                activeTab = "Shorts"
                                            }
                                        )
                                    }
                                    itemsIndexed(visible.drop(1), key = { _, video -> video.id }) { index, video ->
                                        LinkTubeHomeVideoCard(
                                            video = video,
                                            onCreatorClick = openPublicCreatorProfile,
                                            onSelectClick = selectHomeVideo,
                                            onShareClick = { sharedVideo ->
                                                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                                    type = "text/plain"
                                                    putExtra(
                                                        Intent.EXTRA_TEXT,
                                                        "${cleanLinkTubeContentTitle(sharedVideo.title)} — ${sharedVideo.contentUrl ?: "LinkTube"}"
                                                    )
                                                }
                                                context.startActivity(Intent.createChooser(shareIntent, "Share video"))
                                            },
                                            onSaveClick = { savedVideo ->
                                                toggleWatchLater(savedVideo.toSavedContent())
                                            }
                                        )
                                        if ((index + 1) % 3 == 0) {
                                            LinkTubeNativeAdCard()
                                        }
                                    }
                                    if (visible.isEmpty()) {
                                        item {
                                            Text(
                                                "No matching videos.",
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(32.dp),
                                                color = Muted,
                                                textAlign = TextAlign.Center
                                            )
                                        }
                                    }
                                }
                            }
                            "Shorts" -> ShortsPage(
                                shorts = shortFeedItems,
                                initialPage = selectedShortIndex,
                                availablePlatforms = availablePlatforms,
                                onPageChanged = { page ->
                                    val nextShort = shortFeedItems.getOrNull(page)
                                    if (page != selectedShortIndex) {
                                        val previousShort = shortFeedItems.getOrNull(selectedShortIndex)
                                        val continueToNextShort = {
                                            selectedShortIndex = page
                                            recordContentViewOnce(nextShort?.contentId)
                                        }
                                        if (previousShort?.contentUrl.isNullOrBlank() && nextShort?.contentUrl.isNullOrBlank()) {
                                            runVideoTransition("Shorts", continueToNextShort)
                                        } else {
                                            continueToNextShort()
                                        }
                                    } else {
                                        // Initial settled page is counted once Shorts is active.
                                        recordContentViewOnce(nextShort?.contentId)
                                    }
                                },
                                onPlatformClick = openPlatform,
                                onAspectRatioDetected = { short, ratio ->
                                    if (ratio.isFinite() && ratio > 0f &&
                                        kotlin.math.abs(ratio - short.aspectRatio) > 0.02f
                                    ) {
                                        aspectRatioOverrides[short.contentCode] = ratio
                                        if (!isNonLandscapeAspectRatio(ratio)) {
                                            val existing = videoItems.firstOrNull { it.contentCode == short.contentCode }
                                            val promotedVideo = existing?.copy(aspectRatio = ratio)
                                                ?: short.toDemoVideo().copy(aspectRatio = ratio)
                                            videoItems = if (existing == null) {
                                                videoItems + promotedVideo
                                            } else {
                                                videoItems.map { item ->
                                                    if (item.contentCode == short.contentCode) promotedVideo else item
                                                }
                                            }
                                            pendingVideoContentCode = short.contentCode
                                        }
                                    }
                                },
                                savedContentCodes = savedWatchLater.map { it.contentCode }.toSet(),
                                likedContentCodes = likedShortContentCodes.toSet(),
                                onToggleLike = { short ->
                                    toggleContentLike(short.toDemoVideo())
                                },
                                onShare = { short ->
                                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(
                                            Intent.EXTRA_TEXT,
                                            "${cleanLinkTubeContentTitle(short.title)} — ${short.contentUrl ?: "LinkTube"}"
                                        )
                                    }
                                    context.startActivity(Intent.createChooser(shareIntent, "Share Short"))
                                },
                                playlists = cloudPlaylists,
                                onToggleWatchLater = { toggleWatchLater(it.toSavedContent()) },
                                onSaveToPlaylists = { content, ids, name -> saveContentToPlaylists(content, ids, name) },
                                onDownload = { startDirectVideoDownload(context, it.toSavedContent()) }
                            )
                            "History" -> LinkTubeHistoryScreen(
                                items = historyVideos,
                                onBack = { activeTab = "Home" },
                                onClearHistory = {
                                    watchHistoryCodes = emptyList()
                                    historyPrefs.edit().putString("content_codes", "[]").apply()
                                },
                                onCreatorClick = openPublicCreatorProfile,
                                onOpenVideo = { historyVideo ->
                                    if (historyVideo.isShortForm) {
                                        val shortIndex = shortFeedItems.indexOfFirst {
                                            it.contentCode == historyVideo.contentCode
                                        }
                                        if (shortIndex >= 0) {
                                            shortsReturnTab = "History"
                                            selectedShortIndex = shortIndex
                                            activeTab = "Shorts"
                                        }
                                    } else {
                                        playlistQueueIds = emptyList()
                                        playlistQueueIndex = -1
                                        autoPlaySelectedWatchVideo = false
                                        watchReturnTab = "History"
                                        selectedWatchVideo = historyVideo
                                        activeTab = "Watch"
                                    }
                                },
                                onShareVideo = { historyVideo ->
                                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_TEXT, "${cleanLinkTubeContentTitle(historyVideo.title)} — ${historyVideo.contentUrl ?: "LinkTube"}")
                                    }
                                    context.startActivity(Intent.createChooser(shareIntent, "Share video"))
                                },
                                onToggleWatchLater = { historyVideo ->
                                    toggleWatchLater(historyVideo.toSavedContent())
                                },
                                savedWatchLaterContentCodes = savedWatchLater.map { it.contentCode }.toSet()
                            )
                            "Watch Later" -> {
                                if (signedInUser == null) {
                                    UniverseAuthRequired(onBack = { activeTab = "Home" })
                                } else {
                                    LinkTubeWatchLaterScreen(
                                        savedItems = savedWatchLater,
                                        videos = homeVideoItems,
                                        shorts = shortFeedItems,
                                        loading = videoSaveLoading,
                                        onBack = { activeTab = "Home" },
                                        onCreatorClick = openPublicCreatorProfile,
                                        onSelectVideo = selectWatchLaterVideo,
                                        onShareVideo = { sharedVideo ->
                                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                                type = "text/plain"
                                                putExtra(
                                                    Intent.EXTRA_TEXT,
                                                    "${cleanLinkTubeContentTitle(sharedVideo.title)} — ${sharedVideo.contentUrl ?: "LinkTube"}"
                                                )
                                            }
                                            context.startActivity(Intent.createChooser(shareIntent, "Share video"))
                                        },
                                        onRemove = removeWatchLaterItem
                                    )
                                }
                            }
                            "Downloads" -> LinkTubeDownloaderScreen(onBack = { activeTab = "Home" })
                            "Create" -> SectionPage("Create", "Share a video link or upload your own content.")
                            "Subscriptions" -> {
                                if (signedInUser == null) {
                                    UniverseAuthRequired(onBack = { openProfile() })
                                } else {
                                    LinkTubeSubscriptionsScreen(
                                        creators = subscriptionCreators,
                                        videos = subscriptionFeed,
                                        loading = subscriptionsLoading,
                                        error = subscriptionsError,
                                        onBack = { activeTab = "Home" },
                                        onRefresh = refreshSubscriptions,
                                        onOpenCreator = openPublicCreatorProfile,
                                        onOpenVideo = { video ->
                                            playlistQueueIds = emptyList()
                                            playlistQueueIndex = -1
                                            if (video.isShortForm) {
                                                if (videoItems.none { it.contentCode == video.contentCode }) {
                                                    videoItems = videoItems + video
                                                }
                                                shortsReturnTab = "Subscriptions"
                                                pendingShortContentCode = video.contentCode
                                            } else {
                                                autoPlaySelectedWatchVideo = false
                                                watchReturnTab = "Subscriptions"
                                                selectedWatchVideo = video
                                                activeTab = "Watch"
                                            }
                                        },
                                        onShareVideo = { subscriptionVideo ->
                                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                                type = "text/plain"
                                                putExtra(
                                                    Intent.EXTRA_TEXT,
                                                    "${cleanLinkTubeContentTitle(subscriptionVideo.title)} — ${subscriptionVideo.contentUrl ?: "LinkTube"}"
                                                )
                                            }
                                            context.startActivity(Intent.createChooser(shareIntent, "Share video"))
                                        },
                                        onToggleWatchLater = { subscriptionVideo ->
                                            toggleWatchLater(subscriptionVideo.toSavedContent())
                                        },
                                        savedWatchLaterContentCodes = savedWatchLater.map { it.contentCode }.toSet()
                                    )
                                }
                            }
                            "Open" -> LinkTubeOpenToolsScreen()
                            "Settings" -> LinkTubeSettingsScreen(
                                onBack = { activeTab = "Home" },
                                onOpenDownloads = { activeTab = "Downloads" },
                                onOpenPass = { activeTab = "LinkTube Pass" },
                                onOpenMonetization = { activeTab = "Monetization" }
                            )
                            "Profile" -> SectionPage("Your profile", "Your creator profile, videos and account settings.")
                            "Notifications" -> SectionPage("Notifications", "Your LinkTube notifications will appear here.")
                            else -> SectionPage(activeTab, "This LinkTube section will be built in the next UI stages.")
                        }
                    }
                }

                if (activeTab == "Open Web") {
                    LinkTubeBrowser(
                        platform = null,
                        startUrl = browserStartUrl,
                        online = online,
                        onBack = { activeTab = "Home" }
                    )
                }

                // The YouTube launcher is shown only on Home and performs one short bounce every five seconds.
                if (browserPlatform == null && activeTab == "Home") {
                    val youtubeBounceY = remember { Animatable(0f) }
                    LaunchedEffect(Unit) {
                        while (true) {
                            delay(4300)
                            youtubeBounceY.animateTo(
                                targetValue = -16f,
                                animationSpec = tween(durationMillis = 140, easing = FastOutSlowInEasing)
                            )
                            youtubeBounceY.animateTo(
                                targetValue = 0f,
                                animationSpec = tween(durationMillis = 150, easing = FastOutSlowInEasing)
                            )
                            youtubeBounceY.animateTo(
                                targetValue = -7f,
                                animationSpec = tween(durationMillis = 130, easing = FastOutSlowInEasing)
                            )
                            youtubeBounceY.animateTo(
                                targetValue = 0f,
                                animationSpec = tween(durationMillis = 140, easing = FastOutSlowInEasing)
                            )
                            delay(140)
                        }
                    }
                    Box(modifier = Modifier.fillMaxSize()) {
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(end = 14.dp, bottom = 14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Surface(
                                modifier = Modifier
                                    .size(58.dp)
                                    .graphicsLayer { translationY = youtubeBounceY.value.dp.toPx() }
                                    .clickable {
                                        openPlatform(platforms.first())
                                    },
                                shape = CircleShape,
                                color = LinkTubeAppTheme.surface,
                                shadowElevation = 12.dp
                            ) {
                                Box(
                                    modifier = Modifier.fillMaxSize().padding(7.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    AsyncImage(
                                        model = platforms.first().iconUrl,
                                        imageLoader = platformIconLoader,
                                        contentDescription = "Open YouTube in desktop mode",
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Fit
                                    )
                                }
                            }
                        }
                    }
                }
                }
            }
        }
        }

        }

        AnimatedVisibility(
            visible = showIntro,
            modifier = Modifier.fillMaxSize(),
            enter = fadeIn(tween(180)),
            exit = fadeOut(tween(240))
        ) {
            LinkTubeIntro()
        }

        if (showAccountDialog) {
            LinkTubeAccountDialog(
                authReady = accountAuthReady,
                busy = accountAuthBusy,
                errorMessage = accountAuthError,
                onDismiss = {
                    showAccountDialog = false
                    authPreferences.edit().remove("pending_auth_mode").apply()
                },
                onLogin = { startGoogleAuth("login") },
                onCreateAccount = { startGoogleAuth("signup") }
            )
        }
    }
}

@Composable
internal fun LinkTubeOfficialLogo(
    modifier: Modifier = Modifier,
    cornerRadiusDp: Float = 10f,
    wordColor: Color? = null
) {
    BoxWithConstraints(modifier = modifier) {
        val iconSize = maxHeight * 0.82f
        val wordSize = (maxHeight.value * 0.45f).coerceIn(15f, 50f).sp
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(maxHeight * 0.10f)
        ) {
            AndroidView(
                factory = { context ->
                    ImageView(context).apply {
                        scaleType = ImageView.ScaleType.FIT_CENTER
                        contentDescription = "LinkTube logo mark"

                        // Keep the original, known-good LinkTube symbol and clip its visible
                        // boundary with rounded corners. This does not alter the artwork file.
                        val radiusPx = cornerRadiusDp * resources.displayMetrics.density
                        background = GradientDrawable().apply {
                            shape = GradientDrawable.RECTANGLE
                            setColor(android.graphics.Color.TRANSPARENT)
                            cornerRadius = radiusPx
                        }
                        outlineProvider = ViewOutlineProvider.BACKGROUND
                        clipToOutline = true

                        val logoDrawable = context.getDrawable(R.drawable.linktube_mark)
                        if (logoDrawable != null) {
                            setImageDrawable(logoDrawable)
                            (logoDrawable as? android.graphics.drawable.Animatable)?.start()
                        }
                    }
                },
                modifier = Modifier.size(iconSize).clip(RoundedCornerShape(cornerRadiusDp.dp))
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(0.dp)
            ) {
                Text(
                    "Link",
                    color = wordColor ?: LinkRed,
                    fontSize = wordSize,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1
                )
                Text(
                    "Tube",
                    color = wordColor ?: LinkBlue,
                    fontSize = wordSize,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun LinkTubeIntro() {
    var taglineVisible by remember { mutableStateOf(false) }
    val logoScale = remember { Animatable(0.88f) }
    LaunchedEffect(Unit) {
        logoScale.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 680, easing = FastOutSlowInEasing)
        )
        delay(120)
        taglineVisible = true
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.linearGradient(listOf(LinkRed, Color(0xFF8B35C8), LinkBlue))),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            LinkTubeOfficialLogo(
                modifier = Modifier
                    .width(276.dp)
                    .height(104.dp)
                    .graphicsLayer {
                        scaleX = logoScale.value
                        scaleY = logoScale.value
                    },
                cornerRadiusDp = 17f,
                wordColor = Color.White
            )
            Spacer(modifier = Modifier.height(14.dp))
            AnimatedVisibility(
                visible = taglineVisible,
                enter = fadeIn(tween(420)) + slideInVertically(initialOffsetY = { it / 3 })
            ) {
                Text(
                    "MORE THAN JUST A VIDEO PLATFORM",
                    color = Color.White,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.8.sp
                )
            }
        }
    }
}


@Composable
private fun LinkTubeHeader(
    onSearch: () -> Unit,
    onNotifications: () -> Unit,
    onProfile: () -> Unit,
    profileAvatarUrl: String?,
    onMenu: () -> Unit,
    isShorts: Boolean = false
) {
    Surface(color = LinkTubeAppTheme.surfaceElevated, shadowElevation = 2.dp) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 9.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onMenu, modifier = Modifier.size(38.dp)) {
                Icon(
                    imageVector = if (isShorts) Icons.Filled.ArrowBack else Icons.Filled.MoreVert,
                    contentDescription = if (isShorts) "Back to Home" else "Open left navigation",
                    tint = Ink,
                    modifier = Modifier.size(27.dp)
                )
            }
            LinkTubeOfficialLogo(modifier = Modifier.width(126.dp).height(44.dp))
            Spacer(modifier = Modifier.weight(1f))
            HeaderAction(Icons.Filled.Search, "Search", onSearch)
            Box {
                HeaderAction(Icons.Filled.Notifications, "Notifications", onNotifications)
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 3.dp, end = 4.dp)
                        .size(9.dp)
                        .clip(CircleShape)
                        .background(LinkRed)
                )
            }
            IconButton(onClick = onProfile, modifier = Modifier.size(42.dp)) {
                if (!profileAvatarUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = profileAvatarUrl,
                        contentDescription = "Profile photo",
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .border(1.dp, Color(0xFFE6EAF1), CircleShape),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Icon(
                        imageVector = Icons.Filled.AccountCircle,
                        contentDescription = "Profile",
                        tint = LinkBlue,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun HeaderAction(icon: ImageVector, description: String, onClick: () -> Unit) {
    IconButton(onClick = onClick) {
        Icon(imageVector = icon, contentDescription = description, tint = Ink)
    }
}

@Composable
private fun LinkTubeHomeTopNavigation(
    categories: List<String>,
    selectedCategories: Set<String>,
    onCategoriesConfirmed: (Set<String>) -> Unit,
    onShorts: () -> Unit,
    onMemes: () -> Unit
) {
    var filterDialogOpen by remember { mutableStateOf(false) }
    var draftCategories by remember { mutableStateOf(selectedCategories) }

    Surface(color = LinkTubeAppTheme.surface, shadowElevation = 0.dp) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            HomeTopNavigationChip(
                label = "Videos",
                selected = true,
                modifier = Modifier.weight(1f),
                onClick = { /* Videos is the current Home feed. */ }
            )
            HomeTopNavigationChip(
                label = "Shorts",
                selected = false,
                modifier = Modifier.weight(1f),
                onClick = onShorts
            )
            Box(
                modifier = Modifier
                    .weight(1.25f)
                    .height(36.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color(0xFFFFF0F2))
                    .border(1.dp, Color(0xFFF1C7CD), RoundedCornerShape(20.dp))
                    .clickable(onClick = onMemes)
                    .padding(horizontal = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text("😊", fontSize = 14.sp)
                    Text("Memes", color = Color(0xFFB91F30), fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                }
            }
            Box(
                modifier = Modifier
                    .width(57.dp)
                    .height(36.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(LinkTubeAppTheme.surfaceMuted)
                    .border(1.dp, LinkTubeAppTheme.outline, RoundedCornerShape(18.dp))
                    .clickable {
                        draftCategories = selectedCategories
                        filterDialogOpen = true
                    },
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Icon(
                        Icons.Filled.FilterList,
                        contentDescription = "Filter categories",
                        tint = Ink,
                        modifier = Modifier.size(15.dp)
                    )
                    Text("Filter", color = Ink, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    if (filterDialogOpen) {
        AlertDialog(
            onDismissRequest = { filterDialogOpen = false },
            title = {
                Text("Choose video categories", color = LinkTubeAppTheme.text, fontWeight = FontWeight.ExtraBold)
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 360.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Text(
                        "Select one or more categories, then confirm.",
                        color = LinkTubeAppTheme.mutedText,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    categories.forEach { category ->
                        val checked = category in draftCategories
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    draftCategories = when (category) {
                                        "All" -> setOf("All")
                                        else -> {
                                            val withoutAll = draftCategories - "All"
                                            if (category in withoutAll) withoutAll - category else withoutAll + category
                                        }
                                    }
                                }
                                .padding(horizontal = 4.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = checked,
                                onCheckedChange = {
                                    draftCategories = when (category) {
                                        "All" -> setOf("All")
                                        else -> {
                                            val withoutAll = draftCategories - "All"
                                            if (category in withoutAll) withoutAll - category else withoutAll + category
                                        }
                                    }
                                }
                            )
                            Text(
                                category,
                                color = LinkTubeAppTheme.text,
                                fontSize = 14.sp,
                                fontWeight = if (checked) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onCategoriesConfirmed(draftCategories)
                        filterDialogOpen = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = LinkRed)
                ) {
                    Text("Confirm")
                }
            },
            dismissButton = {
                TextButton(onClick = { filterDialogOpen = false }) {
                    Text("Cancel", color = LinkTubeAppTheme.text)
                }
            },
            containerColor = LinkTubeAppTheme.surfaceElevated
        )
    }
}

@Composable
private fun HomeTopNavigationChip(
    label: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .height(36.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(
                if (selected) Brush.horizontalGradient(listOf(LinkRed, LinkBlue))
                else Brush.horizontalGradient(listOf(LinkTubeAppTheme.surfaceMuted, LinkTubeAppTheme.surfaceMuted))
            )
            .border(
                width = 1.dp,
                color = if (selected) Color.Transparent else LinkTubeAppTheme.outline,
                shape = RoundedCornerShape(20.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = if (selected) Color.White else LinkTubeAppTheme.text,
            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Bold,
            fontSize = 12.sp,
            maxLines = 1
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun LinkTubeMemesScreen(
    viewerId: String?,
    viewerAvatarUrl: String?,
    subscribedCreatorIds: Set<String>,
    subscriptionBusyCreatorId: String?,
    onToggleSubscribe: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var memes by remember { mutableStateOf<List<LinkTubeMemeFeedItem>>(emptyList()) }
    var memesLoading by remember { mutableStateOf(true) }
    var memesError by remember { mutableStateOf<String?>(null) }
    val likedMemes = remember { mutableStateMapOf<String, Boolean>() }
    val likeCounts = remember { mutableStateMapOf<String, Long>() }
    val viewCounts = remember { mutableStateMapOf<String, Long>() }
    val likesSaving = remember { mutableStateMapOf<String, Boolean>() }
    var secondsRemaining by remember { mutableIntStateOf(10) }
    var viewCounted by remember { mutableStateOf(false) }
    var checkingViewStatus by remember { mutableStateOf(false) }
    var viewTrackingError by remember { mutableStateOf<String?>(null) }
    val downloadCounts = remember { mutableStateMapOf<String, Long>() }
    var selectedMemeTag by remember { mutableStateOf<String?>(null) }
    val availableMemeTags = remember(memes) {
        memes.flatMap { it.tags }
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .distinctBy { it.lowercase() }
    }
    val filteredMemes = remember(memes, selectedMemeTag) {
        val tag = selectedMemeTag
        if (tag.isNullOrBlank()) memes
        else memes.filter { meme -> meme.tags.any { it.equals(tag, ignoreCase = true) } }
    }
    val pagerState = rememberPagerState(
        initialPage = 0,
        pageCount = { filteredMemes.size }
    )

    LaunchedEffect(selectedMemeTag) {
        if (pagerState.currentPage != 0) pagerState.scrollToPage(0)
    }

    LaunchedEffect(viewerId, viewerAvatarUrl) {
        memesLoading = true
        memesError = null
        try {
            val loaded = LinkTubeMemeEngagementStore.loadPublicFeed(
                LinkTubeAuth.client,
                currentCreatorId = viewerId,
                currentCreatorAvatarUrl = viewerAvatarUrl
            )
            memes = loaded
            selectedMemeTag = null
            likedMemes.clear()
            likeCounts.clear()
            viewCounts.clear()
            downloadCounts.clear()
            val loadedDownloadCounts = runCatching {
                LinkTubeMemeEngagementStore.loadDownloadCounts(
                    LinkTubeAuth.client,
                    loaded.map { it.id }
                )
            }.getOrDefault(emptyMap())
            loaded.forEach { meme ->
                likedMemes[meme.id] = meme.isLiked
                likeCounts[meme.id] = meme.likeCount
                viewCounts[meme.id] = meme.viewCount
                downloadCounts[meme.id] = loadedDownloadCounts[meme.id] ?: 0L
            }
        } catch (error: Exception) {
            memesError = error.message?.take(180) ?: "Could not load public memes."
        } finally {
            memesLoading = false
        }
    }

    val activeMeme = filteredMemes.getOrNull(
        pagerState.settledPage.coerceIn(0, (filteredMemes.size - 1).coerceAtLeast(0))
    )

    LaunchedEffect(activeMeme?.id, viewerId) {
        secondsRemaining = 10
        viewCounted = false
        checkingViewStatus = false
        viewTrackingError = null

        val memeId = activeMeme?.id ?: return@LaunchedEffect
        if (viewerId.isNullOrBlank()) {
            viewTrackingError = "Sign in to save your one-time meme view."
            return@LaunchedEffect
        }

        try {
            checkingViewStatus = true
            val alreadyViewed = LinkTubeMemeViewStore.startOrRestart(
                LinkTubeAuth.client,
                memeId
            )
            checkingViewStatus = false

            if (alreadyViewed) {
                viewCounted = true
                secondsRemaining = 0
                return@LaunchedEffect
            }

            for (remaining in 10 downTo 1) {
                secondsRemaining = remaining
                delay(1000)
            }

            val stillViewingMeme = filteredMemes.getOrNull(pagerState.settledPage)?.id == memeId
            if (stillViewingMeme) {
                val saved = LinkTubeMemeViewStore.complete(
                    LinkTubeAuth.client,
                    memeId
                )
                if (saved) {
                    secondsRemaining = 0
                    viewCounted = true
                    val refreshed = LinkTubeMemeEngagementStore.loadMetrics(
                        LinkTubeAuth.client,
                        listOf(memeId)
                    )[memeId]
                    if (refreshed != null) {
                        viewCounts[memeId] = refreshed.viewCount
                    }
                } else {
                    viewTrackingError = "The server did not verify a full 10-second view."
                }
            }
        } catch (cancelled: kotlinx.coroutines.CancellationException) {
            throw cancelled
        } catch (error: Exception) {
            viewTrackingError = error.message?.take(180)
                ?: "Could not save this meme view. Please try again."
        } finally {
            checkingViewStatus = false
        }
    }

    val progress = if (viewCounted) 1f
        else ((10 - secondsRemaining).coerceIn(0, 10)) / 10f

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PageBackground)
            .padding(horizontal = 12.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 3.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("Memes", color = LinkTubeAppTheme.text, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
                Text(
                    "Swipe up or down to explore creator memes",
                    color = LinkTubeAppTheme.mutedText,
                    fontSize = 11.sp
                )
            }
        }

        if (!memesLoading && memes.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                HomeTopNavigationChip(
                    label = "All",
                    selected = selectedMemeTag == null,
                    onClick = { selectedMemeTag = null }
                )
                availableMemeTags.forEach { tag ->
                    HomeTopNavigationChip(
                        label = tag,
                        selected = selectedMemeTag.equals(tag, ignoreCase = true),
                        onClick = { selectedMemeTag = tag }
                    )
                }
            }
        }

        when {
            memesLoading -> {
                Box(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = LinkBlue)
                }
            }

            filteredMemes.isEmpty() -> {
                Surface(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    color = LinkTubeAppTheme.surfaceElevated,
                    shape = RoundedCornerShape(18.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, LinkTubeAppTheme.outline)
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize().padding(22.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                when {
                                    memesError != null -> "Memes could not load"
                                    memes.isEmpty() -> "No memes published yet"
                                    else -> "No memes found for this tag"
                                },
                                color = LinkTubeAppTheme.text,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.ExtraBold,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                memesError ?: if (memes.isEmpty()) {
                                    "Public memes uploaded by creators will appear here."
                                } else {
                                    "Choose another tag or select All to see more memes."
                                },
                                color = LinkTubeAppTheme.mutedText,
                                fontSize = 11.sp,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }

            else -> {
                VerticalPager(
                    state = pagerState,
                    modifier = Modifier.weight(1f),
                    beyondViewportPageCount = 1,
                    userScrollEnabled = true,
                    pageSpacing = 4.dp,
                    key = { page -> filteredMemes[page].id }
                ) { page ->
                    val meme = filteredMemes[page]
                    val liked = likedMemes[meme.id] ?: meme.isLiked
                    val currentLikes = likeCounts[meme.id] ?: meme.likeCount
                    val currentViews = viewCounts[meme.id] ?: meme.viewCount

                    Column(
                        modifier = Modifier.fillMaxSize().padding(bottom = 2.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            modifier = Modifier.fillMaxWidth().weight(1f),
                            color = Color(0xFF14243A),
                            shape = RoundedCornerShape(22.dp)
                        ) {
                            Box(
                                modifier = Modifier.fillMaxSize()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(Color(0xFF0B1220))
                            ) {
                                AsyncImage(
                                    model = meme.imageUrl,
                                    contentDescription = meme.title,
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Fit
                                )
                                Row(
                                    modifier = Modifier.align(Alignment.TopStart)
                                        .padding(horizontal = 12.dp, vertical = 11.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        modifier = Modifier.size(36.dp),
                                        shape = CircleShape,
                                        color = Color.Black.copy(alpha = 0.38f),
                                        border = androidx.compose.foundation.BorderStroke(
                                            1.dp,
                                            Color.White.copy(alpha = 0.72f)
                                        )
                                    ) {
                                        if (!meme.creatorAvatarUrl.isNullOrBlank()) {
                                            AsyncImage(
                                                model = meme.creatorAvatarUrl,
                                                contentDescription = meme.creatorName + " profile photo",
                                                modifier = Modifier.fillMaxSize().clip(CircleShape),
                                                contentScale = ContentScale.Crop
                                            )
                                        } else {
                                            Box(contentAlignment = Alignment.Center) {
                                                Text(
                                                    meme.creatorName.firstOrNull()?.uppercaseChar()?.toString() ?: "M",
                                                    color = Color.White,
                                                    fontSize = 16.sp,
                                                    fontWeight = FontWeight.ExtraBold
                                                )
                                            }
                                        }
                                    }
                                    Spacer(Modifier.width(9.dp))
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(1.dp)
                                    ) {
                                        Text(
                                            meme.creatorName,
                                            color = Color.White,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            maxLines = 1
                                        )
                                        Text(
                                            "Original meme · " + meme.createdAt.take(10),
                                            color = Color.White.copy(alpha = 0.82f),
                                            fontSize = 9.sp
                                        )
                                    }
                                    if (meme.creatorId.isNotBlank() && meme.creatorId != viewerId) {
                                        Spacer(Modifier.width(8.dp))
                                        LinkTubeSubscribePill(
                                            isSubscribed = meme.creatorId in subscribedCreatorIds,
                                            busy = subscriptionBusyCreatorId == meme.creatorId,
                                            onClick = { onToggleSubscribe(meme.creatorId) },
                                            compact = true
                                        )
                                    }
                                }
                                Column(
                                    modifier = Modifier.align(Alignment.BottomStart)
                                        .fillMaxWidth()
                                        .background(Color.Black.copy(alpha = 0.66f))
                                        .padding(horizontal = 13.dp, vertical = 10.dp),
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Text(
                                        meme.title,
                                        color = Color.White,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        maxLines = 2
                                    )
                                    if (meme.tags.isNotEmpty()) {
                                        Text(
                                            meme.tags.joinToString(" · "),
                                            color = Color(0xFFD6DEEA),
                                            fontSize = 10.sp,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }

                        Surface(
                            modifier = Modifier.fillMaxWidth().height(58.dp),
                            color = LinkTubeAppTheme.surfaceElevated,
                            shape = RoundedCornerShape(16.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, LinkTubeAppTheme.outline)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxSize().padding(horizontal = 5.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f).fillMaxHeight()
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable(
                                            enabled = !viewerId.isNullOrBlank() && likesSaving[meme.id] != true
                                        ) {
                                            val requestedLiked = !liked
                                            likesSaving[meme.id] = true
                                            scope.launch {
                                                try {
                                                    val savedLike = LinkTubeMemeEngagementStore.setLiked(
                                                        LinkTubeAuth.client,
                                                        meme.id,
                                                        requestedLiked
                                                    )
                                                    likedMemes[meme.id] = savedLike.isLiked
                                                    likeCounts[meme.id] = savedLike.likeCount
                                                } catch (error: Exception) {
                                                    Toast.makeText(
                                                        context,
                                                        error.message?.take(160) ?: "Could not save this like.",
                                                        Toast.LENGTH_SHORT
                                                    ).show()
                                                } finally {
                                                    likesSaving[meme.id] = false
                                                }
                                            }
                                        }
                                        .padding(horizontal = 2.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        Icons.Filled.ThumbUp,
                                        contentDescription = if (liked) "Unlike meme" else "Like meme",
                                        tint = if (liked) LinkBlue else LinkTubeAppTheme.mutedText,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        formatLinkTubeMemeCount(currentLikes),
                                        color = LinkTubeAppTheme.text,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1
                                    )
                                }

                                Box(
                                    modifier = Modifier.width(1.dp).height(34.dp)
                                        .background(LinkTubeAppTheme.outline)
                                )

                                Row(
                                    modifier = Modifier.weight(1f).fillMaxHeight(),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        Icons.Filled.Visibility,
                                        contentDescription = "Meme views",
                                        tint = LinkBlue,
                                        modifier = Modifier.size(17.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        formatLinkTubeMemeCount(currentViews),
                                        color = LinkTubeAppTheme.text,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1
                                    )
                                }

                                Box(
                                    modifier = Modifier.width(1.dp).height(34.dp)
                                        .background(LinkTubeAppTheme.outline)
                                )

                                LinkTubeMemeDownloadPngAction(
                                    title = meme.title,
                                    imageUrl = meme.imageUrl,
                                    contentId = meme.id,
                                    modifier = Modifier.weight(1f).fillMaxHeight(),
                                    downloadCount = downloadCounts[meme.id] ?: 0L,
                                    onDownloadCompleted = {
                                        downloadCounts[meme.id] =
                                            (downloadCounts[meme.id] ?: 0L) + 1L
                                    }
                                )

                                Box(
                                    modifier = Modifier.width(1.dp).height(34.dp)
                                        .background(LinkTubeAppTheme.outline)
                                )

                                Row(
                                    modifier = Modifier.weight(1f).fillMaxHeight()
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable {
                                            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                                type = "text/plain"
                                                putExtra(
                                                    Intent.EXTRA_TEXT,
                                                    "Check out \"" + meme.title + "\" by " +
                                                        meme.creatorName + " on LinkTube: " + meme.imageUrl
                                                )
                                            }
                                            runCatching {
                                                context.startActivity(Intent.createChooser(sendIntent, "Share meme"))
                                            }.onFailure {
                                                Toast.makeText(
                                                    context,
                                                    "Unable to open sharing options.",
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                            }
                                        }
                                        .padding(horizontal = 2.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        Icons.Filled.Share,
                                        contentDescription = "Share meme",
                                        tint = LinkBlue,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        "Share",
                                        color = LinkTubeAppTheme.text,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        if (activeMeme != null) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 3.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "VIEW COUNT",
                        color = LinkTubeAppTheme.mutedText,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.5.sp
                    )
                    Spacer(Modifier.weight(1f))
                    Text(
                        when {
                            viewCounted -> "VIEWED"
                            viewerId.isNullOrBlank() -> "SIGN IN"
                            checkingViewStatus -> "CHECKING"
                            viewTrackingError != null -> "RETRY"
                            else -> "00:" + secondsRemaining.toString().padStart(2, '0')
                        },
                        color = if (viewCounted) Color(0xFF11865A) else LinkRed,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
                Box(
                    modifier = Modifier.fillMaxWidth().height(6.dp)
                        .clip(CircleShape).background(LinkTubeAppTheme.outline)
                ) {
                    Box(
                        modifier = Modifier.fillMaxWidth(progress).fillMaxHeight()
                            .clip(CircleShape)
                            .background(if (viewCounted) Color(0xFF15996A) else LinkRed)
                    )
                }
                Text(
                    when {
                        viewCounted -> "Viewed · 10-second timer completed for this meme"
                        viewerId.isNullOrBlank() -> "Sign in to save your one-time meme view"
                        checkingViewStatus -> "Checking your saved meme view..."
                        viewTrackingError != null -> "View not saved · Swipe away and return to retry"
                        else -> "Stay on this meme for 10 seconds to count one view · Swiping is manual"
                    },
                    color = LinkTubeAppTheme.mutedText,
                    fontSize = 8.sp,
                    maxLines = 1
                )
            }
        }

        LinkTubeBannerAd(modifier = Modifier.fillMaxWidth())
    }
}
@Composable
private fun ShortsStrip(shorts: List<DemoShort>, onSeeAll: () -> Unit, onShortClick: (DemoShort) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = LinkRed, modifier = Modifier.size(21.dp))
            Spacer(modifier = Modifier.width(7.dp))
            Text("Shorts", color = Ink, fontSize = 19.sp, fontWeight = FontWeight.Black)
            Spacer(modifier = Modifier.weight(1f))
            Text(
                "See all  →",
                color = LinkBlue,
                fontSize = 12.sp,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.clickable(onClick = onSeeAll).padding(6.dp)
            )
        }
        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            items(shorts, key = { it.contentCode }) { short ->
                ShortsCard(short = short, modifier = Modifier.width(132.dp).clickable { onShortClick(short) })
            }
        }
    }
}

@Composable
internal fun ShortsCard(
    short: DemoShort,
    modifier: Modifier = Modifier,
    onRemoveClick: (() -> Unit)? = null,
    removeIcon: ImageVector = Icons.Filled.Delete,
    removeContentDescription: String = "Remove from playlist"
) {
    val displayTitle = cleanLinkTubeContentTitle(short.title)
    val displayAge = cleanLinkTubeMetadata(short.age)
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(short.aspectRatio)
                .clip(RoundedCornerShape(13.dp))
                .background(Color.Black)
        ) {
            if (youtubeVideoId(short.contentUrl) == null) {
                Image(
                    painter = painterResource(short.thumbnail),
                    contentDescription = displayTitle,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else {
                AsyncImage(
                    model = youtubeThumbnailUrl(short.contentUrl),
                    contentDescription = displayTitle,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }
            Box(
                modifier = Modifier.fillMaxSize().background(
                    Brush.verticalGradient(
                        listOf(Color.Black.copy(alpha = 0.04f), Color.Transparent, Color.Black.copy(alpha = 0.68f))
                    )
                )
            )
            Icon(
                Icons.Filled.PlayArrow,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.align(Alignment.Center).size(31.dp)
            )

            // Always use the creator's saved profile photo; never show a bundled sample avatar.
            if (!short.googleAvatarUrl.isNullOrBlank()) {
                AsyncImage(
                    model = short.googleAvatarUrl,
                    contentDescription = "${short.creator} avatar",
                    modifier = Modifier.align(Alignment.TopStart).padding(7.dp).size(25.dp)
                        .clip(CircleShape).border(1.5.dp, Color.White, CircleShape),
                    contentScale = ContentScale.Crop
                )
            }

            if (onRemoveClick != null) {
                Box(
                    modifier = Modifier.align(Alignment.TopEnd).padding(5.dp)
                        .size(28.dp).clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.78f))
                        .clickable(onClick = onRemoveClick),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        removeIcon,
                        contentDescription = removeContentDescription,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            // Views and Likes both overlay the thumbnail; there is no extra rating row.
            Row(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .padding(horizontal = 7.dp, vertical = 7.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(5.dp),
                    color = Color.Black.copy(alpha = 0.76f)
                ) {
                    Text(
                        shortsViewsLabel(short.views),
                        color = Color.White,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)
                    )
                }
                Surface(
                    shape = RoundedCornerShape(5.dp),
                    color = Color.Black.copy(alpha = 0.76f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            Icons.Filled.ThumbUp,
                            contentDescription = "Likes",
                            tint = Color.White,
                            modifier = Modifier.size(11.dp)
                        )
                        Text(
                            "Likes",
                            color = Color.White,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
        Text(
            displayTitle,
            color = Ink,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            listOfNotNull(short.creator, displayAge).joinToString(" • "),
            color = Muted,
            fontSize = 9.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun RatingStars(rating: Int?, fontSize: Int = 13) {
    if (rating == null) {
        Text("Not rated", color = Muted, fontSize = 10.sp)
    } else {
        Text(
            text = "★".repeat(rating),
            color = Color(0xFFFFB000),
            fontSize = fontSize.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )
    }
}

@Composable
internal fun LinkTubeHomeVideoCard(
    video: DemoVideo,
    onCreatorClick: (String) -> Unit,
    onSelectClick: (DemoVideo) -> Unit,
    onShareClick: (DemoVideo) -> Unit,
    onSaveClick: (DemoVideo) -> Unit,
    savedInWatchLater: Boolean = false,
    saveActionLabel: String = if (savedInWatchLater) "Remove from Watch Later" else "Save",
    saveActionIcon: ImageVector = if (savedInWatchLater) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder
) {
    val displayTitle = cleanLinkTubeContentTitle(video.title)
    var menuExpanded by remember(video.id) { mutableStateOf(false) }

    val proRingMotion = rememberInfiniteTransition(label = "home-pro-avatar-ring")
    val proRingRotation by proRingMotion.animateFloat(
        initialValue = 0f,
        targetValue = if (video.hasProCreatorPass) 360f else 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(2600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "home-pro-avatar-rotation"
    )

    val shine = rememberInfiniteTransition(label = "home-select-button-shine")
    val shineX by shine.animateFloat(
        initialValue = -0.3f,
        targetValue = 1.3f,
        animationSpec = infiniteRepeatable(
            animation = tween(1900, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "home-select-button-shine-position"
    )

    val viewsLabel = if (video.contentId != null) {
        "${formatLinkTubeContentCount(video.viewCount)} views  •  ${formatLinkTubeContentCount(video.likeCount)} likes"
    } else {
        cleanLinkTubeMetadata(video.views)?.let { "$it  •  Likes" } ?: "Views  •  Likes"
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = LinkTubeAppTheme.surfaceElevated),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (LinkTubeAppTheme.isDark) 0.dp else 3.dp
        ),
        border = androidx.compose.foundation.BorderStroke(1.dp, LinkTubeAppTheme.outline)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // The thumbnail occupies the complete upper section of the card.
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
                    .background(Color.Black)
            ) {
                if (video.contentUrl.isNullOrBlank()) {
                    Image(
                        painter = painterResource(video.thumbnail),
                        contentDescription = "$displayTitle thumbnail",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    LinkTubeVideoThumbnail(
                        rawUrl = video.contentUrl,
                        platformName = "YouTube",
                        contentDescription = "$displayTitle thumbnail",
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(76.dp)
                        .align(Alignment.TopStart)
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Black.copy(alpha = 0.68f), Color.Transparent)
                            )
                        )
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(70.dp)
                        .align(Alignment.BottomStart)
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, Color.Black.copy(alpha = 0.48f))
                            )
                        )
                )

                Text(
                    text = displayTitle,
                    color = Color.White,
                    fontSize = 14.sp,
                    lineHeight = 18.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .fillMaxWidth(0.78f)
                        .padding(start = 12.dp, top = 11.dp, end = 4.dp)
                )

                Surface(
                    modifier = Modifier.align(Alignment.TopEnd).padding(9.dp),
                    shape = RoundedCornerShape(7.dp),
                    color = Color(0xD91A2B48)
                ) {
                    Text(
                        video.duration.ifBlank { "VIDEO" },
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                    )
                }

                Surface(
                    modifier = Modifier.align(Alignment.BottomEnd).padding(9.dp),
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xE61A2B48)
                ) {
                    if (video.contentId != null) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                Icons.Filled.Visibility,
                                contentDescription = "Views",
                                tint = Color.White,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                formatLinkTubeContentCount(video.viewCount),
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                            Icon(
                                Icons.Filled.ThumbUp,
                                contentDescription = "Likes",
                                tint = Color.White,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                formatLinkTubeContentCount(video.likeCount),
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    } else {
                        Text(
                            viewsLabel,
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            // Avatar, Select Video action and the Share / Save overflow menu.
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 9.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.size(46.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (video.hasProCreatorPass) {
                        Canvas(Modifier.fillMaxSize()) {
                            val strokeWidth = 2.6.dp.toPx()
                            val inset = strokeWidth / 2f
                            val ringSize = androidx.compose.ui.geometry.Size(
                                size.width - strokeWidth,
                                size.height - strokeWidth
                            )
                            drawArc(
                                color = Color(0xFFFFC857),
                                startAngle = proRingRotation,
                                sweepAngle = 238f,
                                useCenter = false,
                                topLeft = Offset(inset, inset),
                                size = ringSize,
                                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                            )
                            drawArc(
                                color = Color(0xFFAB78FF),
                                startAngle = proRingRotation + 250f,
                                sweepAngle = 72f,
                                useCenter = false,
                                topLeft = Offset(inset, inset),
                                size = ringSize,
                                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(LinkTubeAppTheme.selectedSurface)
                            .border(1.dp, LinkTubeAppTheme.outline, CircleShape)
                            .clickable(enabled = !video.creatorId.isNullOrBlank()) {
                                video.creatorId?.let(onCreatorClick)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        if (!video.googleAvatarUrl.isNullOrBlank()) {
                            AsyncImage(
                                model = video.googleAvatarUrl,
                                contentDescription = "${video.creator} profile photo",
                                modifier = Modifier.fillMaxSize().clip(CircleShape),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Text(
                                video.creator.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "L",
                                color = LinkBlue,
                                fontSize = 21.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }

                Spacer(Modifier.width(8.dp))

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFF0879F9), Color(0xFF0755D7), Color(0xFF0648B9))
                            )
                        )
                        .border(1.5.dp, Color(0xFF36C8FF), RoundedCornerShape(12.dp))
                        .clickable { onSelectClick(video) },
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(Modifier.fillMaxSize()) {
                        val shineWidth = size.width * 0.25f
                        val x = (size.width + shineWidth) * shineX - shineWidth
                        drawRect(
                            Brush.linearGradient(
                                listOf(
                                    Color.Transparent,
                                    LinkRed.copy(alpha = 0.48f),
                                    Color.Transparent
                                ),
                                start = Offset(x, 0f),
                                end = Offset(x + shineWidth, size.height)
                            ),
                            size = size
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Box(
                            Modifier.size(27.dp).background(Color.White, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Filled.PlayArrow,
                                contentDescription = null,
                                tint = Color(0xFF0755D7),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "SELECT VIDEO",
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(Modifier.width(7.dp))

                Box {
                    Surface(
                        modifier = Modifier.size(44.dp).clickable { menuExpanded = true },
                        shape = RoundedCornerShape(12.dp),
                        color = LinkTubeAppTheme.selectedSurface,
                        border = androidx.compose.foundation.BorderStroke(1.dp, LinkTubeAppTheme.outline)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Filled.MoreVert,
                                contentDescription = "Video options",
                                tint = LinkTubeAppTheme.text,
                                modifier = Modifier.size(23.dp)
                            )
                        }
                    }

                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false },
                        modifier = Modifier.background(LinkTubeAppTheme.surfaceElevated)
                    ) {
                        DropdownMenuItem(
                            text = {
                                Text("Share", color = LinkTubeAppTheme.text, fontSize = 14.sp)
                            },
                            leadingIcon = {
                                Icon(Icons.Filled.Share, contentDescription = null, tint = LinkTubeAppTheme.text)
                            },
                            onClick = {
                                menuExpanded = false
                                onShareClick(video)
                            }
                        )
                        DropdownMenuItem(
                            text = {
                                Text(saveActionLabel, color = LinkTubeAppTheme.text, fontSize = 14.sp)
                            },
                            leadingIcon = {
                                Icon(saveActionIcon, contentDescription = null, tint = LinkTubeAppTheme.text)
                            },
                            onClick = {
                                menuExpanded = false
                                onSaveClick(video)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun LinkTubeVideoCard(
    video: DemoVideo,
    availablePlatforms: List<LinkTubePlatform>,
    onPlatformClick: (LinkTubePlatform) -> Unit,
    onVideoClick: (DemoVideo) -> Unit,
    onSelectClick: ((DemoVideo) -> Unit)? = null,
    cardClickable: Boolean = true
) {
    val displayTitle = cleanLinkTubeContentTitle(video.title)
    val displayViews = cleanLinkTubeMetadata(video.views)
    val displayAge = cleanLinkTubeMetadata(video.age)
    Card(
        modifier = if (cardClickable) Modifier.fillMaxWidth().clickable { onVideoClick(video) } else Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = LinkTubeAppTheme.surfaceElevated),
        elevation = CardDefaults.cardElevation(defaultElevation = if (LinkTubeAppTheme.isDark) 0.dp else 2.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, LinkTubeAppTheme.outline)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(video.aspectRatio)
                    .clip(RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp))
                    .background(Color.Black)
            ) {
                if (youtubeVideoId(video.contentUrl) == null) {
                    Image(
                        painter = painterResource(video.thumbnail),
                        contentDescription = "${displayTitle} thumbnail",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    AsyncImage(
                        model = youtubeThumbnailUrl(video.contentUrl),
                        contentDescription = "${displayTitle} thumbnail",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }
                Box(
                    modifier = Modifier.fillMaxSize().background(
                        Brush.verticalGradient(
                            listOf(Color.Black.copy(alpha = 0.06f), Color.Transparent, Color.Black.copy(alpha = 0.36f))
                        )
                    )
                )
                Surface(
                    modifier = Modifier.align(Alignment.Center).size(48.dp),
                    shape = CircleShape,
                    color = Color.Black.copy(alpha = 0.38f)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = Color.White, modifier = Modifier.size(32.dp))
                    }
                }
                Column(
                    modifier = Modifier.align(Alignment.TopStart).padding(9.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Surface(shape = RoundedCornerShape(5.dp), color = Color.Black.copy(alpha = 0.62f)) {
                        Text(
                            video.category.uppercase(),
                            color = Color.White,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.5.sp,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
                        )
                    }
                    if (video.live) {
                        Surface(shape = RoundedCornerShape(5.dp), color = LinkRed) {
                            Text(
                                "● LIVE",
                                color = Color.White,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
                Surface(
                    modifier = Modifier.align(Alignment.BottomEnd).padding(8.dp),
                    shape = RoundedCornerShape(5.dp),
                    color = Color.Black.copy(alpha = 0.82f)
                ) {
                    Text(
                        if (video.contentUrl.isNullOrBlank()) video.duration else video.source.uppercase(),
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth().padding(start = 12.dp, end = 12.dp, top = 11.dp, bottom = 7.dp),
                verticalAlignment = Alignment.Top
            ) {
                if (!video.googleAvatarUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = video.googleAvatarUrl,
                        contentDescription = "${video.creator} avatar",
                        modifier = Modifier.size(43.dp).clip(CircleShape)
                            .border(1.dp, Color(0xFFE6EAF1), CircleShape),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Box(Modifier.size(43.dp).clip(CircleShape).background(LinkTubeAppTheme.surfaceMuted),
                        contentAlignment = Alignment.Center) {
                        Text(video.creator.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "L",
                            color = LinkBlue, fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        displayTitle,
                        color = Ink,
                        fontSize = 14.sp,
                        lineHeight = 19.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            video.creator,
                            color = Muted,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (video.creator == "LinkTube Creators") {
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(Icons.Filled.Verified, contentDescription = "Verified creator", tint = LinkBlue, modifier = Modifier.size(14.dp))
                        }
                    }
                    val metadata = listOfNotNull(displayViews, displayAge).joinToString(" • ")
                    if (metadata.isNotBlank()) Text(metadata, color = Muted, fontSize = 10.sp, maxLines = 1)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth().padding(start = 65.dp, end = 12.dp, bottom = 11.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RatingStars(rating = video.topRating, fontSize = 14)
                Spacer(modifier = Modifier.width(12.dp))
                Row(
                    modifier = Modifier.weight(1f).horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    video.connectedPlatforms.mapNotNull { name ->
                        availablePlatforms.firstOrNull { it.name.equals(name, ignoreCase = true) }
                    }.forEach { platform ->
                        CompactPlatformLink(platform = platform, onClick = { onPlatformClick(platform) })
                    }
                }
            }

            if (onSelectClick != null) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(start = 65.dp, end = 12.dp, bottom = 12.dp),
                    horizontalArrangement = Arrangement.End
                ) {
                    Button(
                        onClick = { onSelectClick(video) },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = LinkBlue),
                        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 9.dp)
                    ) {
                        Text("SELECT", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }
    }
}

@Composable
private fun CompactPlatformLink(platform: LinkTubePlatform, onClick: () -> Unit) {
    val context = LocalContext.current
    val imageLoader = PlatformIconImageLoader.get(context)
    Box(
        modifier = Modifier
            .size(27.dp)
            .clip(CircleShape)
            .background(LinkTubeAppTheme.surfaceMuted)
            .border(1.dp, LinkTubeAppTheme.outline, CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (platform.iconUrl.isNotBlank()) {
            AsyncImage(
                model = platform.iconUrl,
                imageLoader = imageLoader,
                contentDescription = "Open ${platform.name}",
                modifier = Modifier.size(23.dp),
                contentScale = ContentScale.Fit
            )
        } else {
            Icon(Icons.Filled.Language, contentDescription = "Open ${platform.name}", tint = platform.color, modifier = Modifier.size(19.dp))
        }
    }
}
@Composable
private fun LinkTubeAnimatedSelectButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val reflectionTransition = rememberInfiniteTransition()
    val reflectionProgress by reflectionTransition.animateFloat(
        initialValue = -0.35f,
        targetValue = 1.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1750, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        )
    )

    Box(
        modifier = modifier
            .height(34.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(Brush.horizontalGradient(listOf(Color(0xFF124C9E), Color(0xFF287FE0))))
            .border(0.8.dp, Color(0xFF9CCFFF), RoundedCornerShape(8.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val shineWidth = size.width * 0.30f
            val shineLeft = (size.width + shineWidth) * reflectionProgress - shineWidth
            drawRect(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color.White.copy(alpha = 0.48f),
                        Color.White.copy(alpha = 0.16f),
                        Color.Transparent
                    ),
                    start = Offset(shineLeft, 0f),
                    end = Offset(shineLeft + shineWidth, size.height)
                ),
                size = size
            )
        }
        Text("SELECT  →", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
    }
}

/**
 * The single production Watch-page renderer.
 * Header, full-width 16:9 player, details, and recommendations scroll together.
 * The player is intentionally not sticky or fixed in this version.
 */

private fun linkTubeCreatorSocialIconUrl(platform: String): String? {
    val simpleIconSlug = when (platform.trim().lowercase()) {
        "youtube" -> "youtube/FF0033"
        "instagram" -> "instagram/E4405F"
        "facebook" -> "facebook/0866FF"
        "tiktok" -> "tiktok/111111"
        "x", "twitter" -> "x/111111"
        "linkedin" -> "linkedin/0A66C2"
        "twitch" -> "twitch/9146FF"
        "discord" -> "discord/5865F2"
        else -> null
    }
    return simpleIconSlug?.let { "https://cdn.simpleicons.org/$it" }
}

@Composable
private fun LinkTubeWatchPage(
    video: DemoVideo,
    autoPlaySelectedVideo: Boolean = false,
    creatorVideos: List<DemoVideo>,
    otherVideos: List<DemoVideo>,
    availablePlatforms: List<LinkTubePlatform>,
    onBack: () -> Unit,
    onShare: () -> Unit,
    onVideoClick: (DemoVideo) -> Unit,
    onPlatformClick: (LinkTubePlatform) -> Unit,
    onAspectRatioDetected: (Float) -> Unit = {},
    onToggleLike: () -> Unit = {},
    watchLaterSaved: Boolean = false,
    playlists: List<LinkTubePlaylist> = emptyList(),
    onToggleWatchLater: () -> Unit = {},
    onSaveToPlaylists: (List<String>, String) -> Unit = { _, _ -> },
    onDownload: () -> Unit = {},
    downloadAvailable: Boolean = false,
    playlistPosition: Int? = null,
    playlistSize: Int = 0,
    canGoToPrevious: Boolean = false,
    canGoToNext: Boolean = false,
    onPreviousVideo: () -> Unit = {},
    onNextVideo: () -> Unit = {},
    showSubscribeButton: Boolean = false,
    isSubscribed: Boolean = false,
    subscriptionBusy: Boolean = false,
    onToggleSubscription: () -> Unit = {}
) {
    val displayTitle = cleanLinkTubeContentTitle(video.title)
    val displayViews = if (video.contentId != null) {
        "${formatLinkTubeContentCount(video.viewCount)} views"
    } else cleanLinkTubeMetadata(video.views)
    val displayLikes = if (video.contentId != null) {
        "${formatLinkTubeContentCount(video.likeCount)} likes"
    } else null
    val displayAge = cleanLinkTubeMetadata(video.age)
    val context = LocalContext.current
    var showSavePlaylistDialog by remember(video.id) { mutableStateOf(false) }
    var descriptionExpanded by remember(video.id) { mutableStateOf(false) }
    var creatorProvidedLinks by remember(video.creatorId) {
        mutableStateOf<List<LinkTubeSocialLink>>(emptyList())
    }
    val watchScrollState = rememberScrollState()

    LaunchedEffect(video.creatorId) {
        val creatorId = video.creatorId?.takeIf { it.isNotBlank() }
        creatorProvidedLinks = emptyList()
        if (creatorId != null) {
            runCatching {
                LinkTubeProfileStore.load(LinkTubeAuth.client, creatorId).links
                    .filter { it.isVisible && it.url.isNotBlank() }
                    .sortedBy { it.sortOrder }
            }.onSuccess { links ->
                creatorProvidedLinks = links
            }
        }
    }

    LaunchedEffect(video.id) {
        watchScrollState.scrollTo(0)
    }

    Column(modifier = Modifier.fillMaxSize().background(PageBackground)) {
        Surface(color = LinkTubeAppTheme.surfaceElevated, shadowElevation = 2.dp) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.size(40.dp)) {
                    Icon(Icons.Filled.ArrowBack, contentDescription = "Back", tint = Ink)
                }
                LinkTubeOfficialLogo(modifier = Modifier.width(126.dp).height(42.dp))
                Spacer(modifier = Modifier.weight(1f))
                Text("WATCH", color = LinkBlue, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp)
            }
        }

        BoxWithConstraints(
            modifier = Modifier.fillMaxWidth().aspectRatio(16f / 9f).background(Color.Black),
            contentAlignment = Alignment.Center
        ) {
            val containerRatio = if (maxHeight.value > 0f) maxWidth.value / maxHeight.value else video.aspectRatio
            val fittedPlayerModifier = if (video.aspectRatio >= containerRatio) {
                Modifier.fillMaxWidth().aspectRatio(video.aspectRatio)
            } else {
                Modifier.fillMaxHeight().aspectRatio(video.aspectRatio)
            }
            if (!video.contentUrl.isNullOrBlank()) {
                LinkTubeVideoPlayer(
                    url = video.contentUrl.orEmpty(),
                    modifier = fittedPlayerModifier,
                    autoPlay = autoPlaySelectedVideo,
                    onAspectRatioDetected = onAspectRatioDetected,
                )
            } else {
                Box(modifier = fittedPlayerModifier.background(Color.Black)) {
                    Image(
                        painter = painterResource(video.thumbnail),
                        contentDescription = "${video.title} video poster",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                    Box(
                        modifier = Modifier.fillMaxSize().background(
                            Brush.verticalGradient(
                                listOf(Color.Black.copy(alpha = 0.12f), Color.Transparent, Color.Black.copy(alpha = 0.55f))
                            )
                        )
                    )
                    Surface(
                        modifier = Modifier.align(Alignment.Center).size(58.dp),
                        shape = CircleShape,
                        color = Color.Black.copy(alpha = 0.58f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.7f))
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Filled.PlayArrow, contentDescription = "Video player preview", tint = Color.White, modifier = Modifier.size(38.dp))
                        }
                    }
                }
            }
        }

        // Keep the player pinned while the details and recommendations scroll underneath.
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(watchScrollState)
        ) {
            if (playlistPosition != null && playlistSize > 0) {
                Column(
                    modifier = Modifier.fillMaxWidth().background(LinkTubeAppTheme.surfaceElevated).padding(horizontal = 14.dp, vertical = 9.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("PLAYING FROM PLAYLIST", color = LinkBlue, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
                        Spacer(modifier = Modifier.weight(1f))
                        Text("$playlistPosition / $playlistSize", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 7.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = onPreviousVideo,
                            enabled = canGoToPrevious,
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = LinkBlue),
                            contentPadding = PaddingValues(vertical = 8.dp)
                        ) {
                            Icon(Icons.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text("Previous", fontSize = 10.sp)
                        }
                        Button(
                            onClick = onNextVideo,
                            enabled = canGoToNext,
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = LinkBlue),
                            contentPadding = PaddingValues(vertical = 8.dp)
                        ) {
                            Text("Next", fontSize = 10.sp)
                            Spacer(modifier = Modifier.width(5.dp))
                            Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(15.dp))
                        }
                    }
                }
            }

            // Video title and compact view/date details.
            Column(
                modifier = Modifier.fillMaxWidth().background(LinkTubeAppTheme.surfaceElevated).padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(
                    displayTitle,
                    color = Ink,
                    fontSize = 17.sp,
                    lineHeight = 22.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (displayViews != null) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                Icons.Filled.Visibility,
                                contentDescription = "Views",
                                tint = Muted,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(displayViews, color = Muted, fontSize = 11.sp)
                        }
                    }
                    if (displayLikes != null) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                Icons.Filled.ThumbUp,
                                contentDescription = "Likes",
                                tint = Muted,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(displayLikes, color = Muted, fontSize = 11.sp)
                        }
                    }
                    if (displayAge != null) {
                        Text(displayAge, color = Muted, fontSize = 11.sp)
                    }
                }
            }

            // Compact creator row with a prominent Subscribe control.
            Row(
                modifier = Modifier.fillMaxWidth().background(LinkTubeAppTheme.surfaceElevated)
                    .padding(horizontal = 14.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (!video.googleAvatarUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = video.googleAvatarUrl,
                        contentDescription = "${video.creator} avatar",
                        modifier = Modifier.size(36.dp).clip(CircleShape)
                            .border(1.dp, LinkTubeAppTheme.outline, CircleShape),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Box(Modifier.size(36.dp).clip(CircleShape)
                        .background(LinkTubeAppTheme.surfaceMuted), contentAlignment = Alignment.Center) {
                        Text(video.creator.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "L",
                            color = LinkBlue, fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                    Text(
                        video.creator,
                        color = Ink,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text("Creator channel", color = Muted, fontSize = 9.sp)
                }
                if (showSubscribeButton) {
                    Spacer(modifier = Modifier.width(8.dp))
                    LinkTubeSubscribePill(
                        isSubscribed = isSubscribed,
                        busy = subscriptionBusy,
                        onClick = onToggleSubscription,
                        compact = false
                    )
                }
            }

            // Show every visible channel/social link saved on this creator's profile.
            if (creatorProvidedLinks.isNotEmpty()) {
                val socialIconLoader = PlatformIconImageLoader.get(context)
                Row(
                    modifier = Modifier.fillMaxWidth().background(LinkTubeAppTheme.surfaceElevated)
                        .padding(horizontal = 14.dp).horizontalScroll(rememberScrollState())
                        .padding(bottom = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    creatorProvidedLinks.forEach { creatorLink ->
                        val iconUrl = linkTubeCreatorSocialIconUrl(creatorLink.platform)
                        Box(
                            modifier = Modifier
                                .size(29.dp)
                                .clip(CircleShape)
                                .background(LinkTubeAppTheme.surfaceMuted)
                                .border(1.dp, LinkTubeAppTheme.outline, CircleShape)
                                .clickable {
                                    runCatching {
                                        context.startActivity(
                                            Intent(Intent.ACTION_VIEW, Uri.parse(creatorLink.url))
                                        )
                                    }.onFailure {
                                        Toast.makeText(
                                            context,
                                            "Could not open ${creatorLink.platform} link.",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            if (iconUrl != null) {
                                AsyncImage(
                                    model = iconUrl,
                                    imageLoader = socialIconLoader,
                                    contentDescription = "Open ${creatorLink.platform}",
                                    modifier = Modifier.size(19.dp),
                                    contentScale = ContentScale.Fit
                                )
                            } else {
                                Icon(
                                    Icons.Filled.Language,
                                    contentDescription = "Open ${creatorLink.platform}",
                                    tint = LinkTubeAppTheme.text,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Compact engagement row: Like, Download, Watch Later, Playlist, Share.
            Row(
                modifier = Modifier.fillMaxWidth().background(LinkTubeAppTheme.surfaceElevated)
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LinkTubeWatchAction(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Filled.ThumbUp,
                    label = if (video.isLiked) "Liked" else "Like",
                    countLabel = formatLinkTubeContentCount(video.likeCount),
                    selected = video.isLiked,
                    onClick = onToggleLike
                )
                LinkTubeWatchAction(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Filled.Download,
                    label = "Download",
                    enabled = downloadAvailable,
                    onClick = onDownload
                )
                LinkTubeWatchAction(
                    modifier = Modifier.weight(1f),
                    icon = if (watchLaterSaved) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                    label = "Watch later",
                    selected = watchLaterSaved,
                    onClick = onToggleWatchLater
                )
                LinkTubeWatchAction(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Filled.VideoLibrary,
                    label = "Playlist",
                    onClick = { showSavePlaylistDialog = true }
                )
                LinkTubeWatchAction(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Filled.Share,
                    label = "Share",
                    onClick = onShare
                )
            }

            if (video.description.isNotBlank()) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 5.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(LinkTubeAppTheme.surfaceMuted)
                        .border(1.dp, LinkTubeAppTheme.outline, RoundedCornerShape(10.dp))
                        .clickable { descriptionExpanded = !descriptionExpanded }
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Description", color = Ink, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.weight(1f))
                        Text(
                            if (descriptionExpanded) "Show less" else "Read more",
                            color = LinkBlue,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Text(
                        video.description,
                        color = Muted,
                        fontSize = 11.sp,
                        lineHeight = 16.sp,
                        maxLines = if (descriptionExpanded) Int.MAX_VALUE else 3,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (creatorVideos.isNotEmpty()) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    Text("More from this creator", color = Ink, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                    creatorVideos.take(5).forEach { related ->
                        LinkTubeWatchSelectCard(
                            video = related,
                            availablePlatforms = availablePlatforms,
                            onPlatformClick = onPlatformClick,
                            onSelect = onVideoClick
                        )
                    }
                }
            }

            if (otherVideos.isNotEmpty()) {
                if (creatorVideos.isNotEmpty()) {
                    Box(Modifier.fillMaxWidth().height(1.dp).background(LinkTubeAppTheme.outline))
                }
                Column(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    Text("All Library", color = Ink, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                    otherVideos.forEach { item ->
                        LinkTubeWatchSelectCard(
                            video = item,
                            availablePlatforms = availablePlatforms,
                            onPlatformClick = onPlatformClick,
                            onSelect = onVideoClick
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
        }

        LinkTubeBannerAd(modifier = Modifier.fillMaxWidth())
    }

    if (showSavePlaylistDialog) {
        SaveToPlaylistDialog(
            title = displayTitle,
            contentCode = video.contentCode,
            playlists = playlists,
            onDismiss = { showSavePlaylistDialog = false },
            onSave = { selectedIds, newName ->
                onSaveToPlaylists(selectedIds, newName)
                showSavePlaylistDialog = false
            }
        )
    }


}

@Composable
private fun LinkTubeWatchAction(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    label: String,
    enabled: Boolean = true,
    selected: Boolean = false,
    countLabel: String? = null,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(vertical = 5.dp, horizontal = 1.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = when {
                selected -> LinkBlue
                enabled -> Ink
                else -> Muted.copy(alpha = 0.45f)
            },
            modifier = Modifier.size(19.dp)
        )
        Text(
            label,
            color = if (enabled) Muted else Muted.copy(alpha = 0.45f),
            fontSize = 8.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            softWrap = false
        )
        if (!countLabel.isNullOrBlank()) {
            Text(countLabel, color = Muted, fontSize = 7.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, softWrap = false)
        }
    }
}

@Composable
private fun LinkTubeWatchSelectCard(
    video: DemoVideo,
    availablePlatforms: List<LinkTubePlatform>,
    onPlatformClick: (LinkTubePlatform) -> Unit,
    onSelect: (DemoVideo) -> Unit
) {
    val displayTitle = cleanLinkTubeContentTitle(video.title)
    val displayViews = cleanLinkTubeMetadata(video.views)
    val displayAge = cleanLinkTubeMetadata(video.age)
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        // Thumbnail is intentionally non-clickable. SELECT is the only unlock action.
        Box(
            modifier = Modifier.fillMaxWidth()
                .aspectRatio(16f / 9f)
                .clip(RoundedCornerShape(9.dp))
                .background(Color.Black)
        ) {
            if (youtubeVideoId(video.contentUrl) != null) {
                AsyncImage(
                    model = youtubeThumbnailUrl(video.contentUrl),
                    contentDescription = "${displayTitle} thumbnail",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else {
                LinkTubeVideoThumbnail(
                    rawUrl = video.contentUrl,
                    platformName = video.source,
                    contentDescription = "${displayTitle} thumbnail",
                    modifier = Modifier.fillMaxSize()
                )
            }
            Box(
                modifier = Modifier.fillMaxSize().background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, Color.Black.copy(alpha = 0.16f))
                    )
                )
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (!video.googleAvatarUrl.isNullOrBlank()) {
                AsyncImage(
                    model = video.googleAvatarUrl,
                    contentDescription = "${video.creator} avatar",
                    modifier = Modifier.size(30.dp).clip(CircleShape),
                    contentScale = ContentScale.Crop
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text(
                    displayTitle,
                    color = Ink,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    listOfNotNull(video.creator, displayViews, displayAge).joinToString(" • "),
                    color = Muted,
                    fontSize = 9.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            video.connectedPlatforms.firstNotNullOfOrNull { name ->
                availablePlatforms.firstOrNull { it.name.equals(name, ignoreCase = true) }
            }?.let { platform ->
                Spacer(modifier = Modifier.width(6.dp))
                CompactPlatformLink(platform = platform, onClick = { onPlatformClick(platform) })
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 3.dp),
            horizontalArrangement = Arrangement.End
        ) {
            LinkTubeAnimatedSelectButton(
                onClick = { onSelect(video) },
                modifier = Modifier.width(128.dp)
            )
        }
    }
}


private fun demoRatingLabel(votes: List<Int>): String {
    val totalVotes = votes.sum()
    if (totalVotes <= 0) return "No ratings"
    val weightedTotal = votes.mapIndexed { index, count -> (index + 1) * count }.sum()
    return "%.1f / 5".format(weightedTotal.toFloat() / totalVotes.toFloat())
}

@Composable
private fun EarningsSectionButton(
    icon: ImageVector,
    description: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .size(width = 66.dp, height = 52.dp)
            .clip(RoundedCornerShape(13.dp))
            .clickable(onClick = onClick),
        color = if (selected) LinkRed else Color(0xFFEAF0FF),
        shape = RoundedCornerShape(13.dp),
        shadowElevation = if (selected) 2.dp else 0.dp
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = description,
                tint = if (selected) Color.White else LinkBlue,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

@Composable
private fun EarningsContentCard(
    title: String,
    creator: String,
    views: String,
    rating: String,
    estimatedEarnings: String,
    thumbnail: Int,
    isShort: Boolean
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = LinkTubeAppTheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(thumbnail),
                    contentDescription = null,
                    modifier = Modifier
                        .size(width = 104.dp, height = 68.dp)
                        .clip(RoundedCornerShape(9.dp)),
                    contentScale = ContentScale.Crop
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        title,
                        color = Ink,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        creator + if (isShort) " · Short" else " · Video",
                        color = Muted,
                        fontSize = 10.sp,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(top = 5.dp)
                    ) {
                        Icon(Icons.Filled.Star, contentDescription = null, tint = Color(0xFFFFB52E), modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(rating, color = Ink, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("VIEWS", color = Muted, fontSize = 8.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 0.6.sp)
                    Text(views, color = Ink, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("ESTIMATED EARNING", color = Muted, fontSize = 8.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 0.4.sp)
                    Text(estimatedEarnings, color = LinkBlue, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
                }
            }
        }
    }
}

@Composable
private fun LinkTubeCreatorEarningsDashboard(
    videos: List<DemoVideo>,
    shorts: List<DemoShort>,
    onBack: () -> Unit
) {
    var selectedSection by remember { mutableStateOf("analysis") }
    var selectedMedia by remember { mutableStateOf("videos") }
    var showPaymentInfo by remember { mutableStateOf(false) }
    var showWithdrawalInfo by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize().background(PageBackground)) {
        Surface(color = LinkTubeAppTheme.surface, shadowElevation = 2.dp) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 11.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.size(38.dp)) {
                    Icon(Icons.Filled.ArrowBack, contentDescription = "Back", tint = Ink)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("Creator Earnings", color = Ink, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
                    Text("Analytics and payout centre", color = Muted, fontSize = 10.sp)
                }
                Surface(shape = RoundedCornerShape(20.dp), color = Color(0xFFFFF3D8)) {
                    Text(
                        "DEMO",
                        color = Color(0xFF946200),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().background(LinkTubeAppTheme.surface).padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            EarningsSectionButton(Icons.Filled.TrendingUp, "Content analysis", selectedSection == "analysis") { selectedSection = "analysis" }
            EarningsSectionButton(Icons.Filled.AccountBalanceWallet, "Estimated earnings", selectedSection == "estimate") { selectedSection = "estimate" }
            EarningsSectionButton(Icons.Filled.CreditCard, "Payment method", selectedSection == "payment") { selectedSection = "payment" }
            EarningsSectionButton(Icons.Filled.History, "Payment history", selectedSection == "history") { selectedSection = "history" }
        }

        when (selectedSection) {
            "analysis" -> {
                Column(
                    modifier = Modifier.weight(1f).fillMaxWidth()
                        .verticalScroll(rememberScrollState()).padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Content analysis", color = Ink, fontSize = 19.sp, fontWeight = FontWeight.ExtraBold)
                    Text("Views, viewer ratings and estimated earnings by content.", color = Muted, fontSize = 11.sp)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = selectedMedia == "videos",
                            onClick = { selectedMedia = "videos" },
                            label = { Text("Videos") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = LinkBlue,
                                selectedLabelColor = Color.White
                            )
                        )
                        FilterChip(
                            selected = selectedMedia == "shorts",
                            onClick = { selectedMedia = "shorts" },
                            label = { Text("Shorts") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = LinkRed,
                                selectedLabelColor = Color.White
                            )
                        )
                    }

                    if (selectedMedia == "videos") {
                        val demoAmounts = listOf("₹2,450*", "₹1,620*", "₹980*", "₹710*", "₹540*")
                        videos.forEachIndexed { index, video ->
                            EarningsContentCard(
                                title = video.title,
                                creator = video.creator,
                                views = video.views,
                                rating = demoRatingLabel(video.ratingVotes),
                                estimatedEarnings = demoAmounts.getOrElse(index) { "Not available" },
                                thumbnail = video.thumbnail,
                                isShort = false
                            )
                        }
                    } else {
                        val demoAmounts = listOf("₹1,850*", "₹760*", "₹490*")
                        shorts.forEachIndexed { index, short ->
                            EarningsContentCard(
                                title = short.title,
                                creator = short.creator,
                                views = shortsViewsLabel(short.views),
                                rating = demoRatingLabel(short.ratingVotes),
                                estimatedEarnings = demoAmounts.getOrElse(index) { "Not available" },
                                thumbnail = short.thumbnail,
                                isShort = true
                            )
                        }
                    }
                    Text(
                        "* Illustrative sample earnings only. These are not account balances or payable amounts. Real per-content earnings require LinkTube's server-side revenue records.",
                        color = Muted,
                        fontSize = 10.sp,
                        lineHeight = 15.sp
                    )
                }
            }

            "estimate" -> {
                Column(
                    modifier = Modifier.weight(1f).fillMaxWidth()
                        .verticalScroll(rememberScrollState()).padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Estimated earnings", color = Ink, fontSize = 19.sp, fontWeight = FontWeight.ExtraBold)
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(17.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF17345D))
                    ) {
                        Column(modifier = Modifier.padding(17.dp)) {
                            Text("ESTIMATED THIS MONTH", color = Color.White.copy(alpha = 0.76f), fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 0.9.sp)
                            Text("₹18,420.00*", color = Color.White, fontSize = 29.sp, fontWeight = FontWeight.Black, modifier = Modifier.padding(top = 7.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.TrendingUp, contentDescription = null, tint = Color(0xFF8EE2B1), modifier = Modifier.size(15.dp))
                                Text("+8.4% sample change vs previous month", color = Color(0xFF8EE2B1), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                        Card(
                            modifier = Modifier.weight(1f),
                            colors = CardDefaults.cardColors(containerColor = LinkTubeAppTheme.surface)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("VIDEOS", color = Muted, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold)
                                Text("₹11,250*", color = Ink, fontSize = 19.sp, fontWeight = FontWeight.ExtraBold)
                            }
                        }
                        Card(
                            modifier = Modifier.weight(1f),
                            colors = CardDefaults.cardColors(containerColor = LinkTubeAppTheme.surface)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("SHORTS", color = Muted, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold)
                                Text("₹7,170*", color = Ink, fontSize = 19.sp, fontWeight = FontWeight.ExtraBold)
                            }
                        }
                    }
                    Text("Weekly estimate trend", color = Ink, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = LinkTubeAppTheme.surface)
                    ) {
                        val bars = listOf(42, 55, 69, 88)
                        Row(
                            modifier = Modifier.fillMaxWidth().height(145.dp).padding(horizontal = 18.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            bars.forEachIndexed { index, height ->
                                Column(
                                    modifier = Modifier.weight(1f),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Bottom
                                ) {
                                    Box(
                                        modifier = Modifier.width(26.dp).height(height.dp)
                                            .clip(RoundedCornerShape(topStart = 7.dp, topEnd = 7.dp))
                                            .background(Brush.verticalGradient(listOf(LinkBlue, LinkRed)))
                                    )
                                    Text("W" + (index + 1), color = Muted, fontSize = 9.sp, modifier = Modifier.padding(top = 5.dp))
                                }
                            }
                        }
                    }
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF6E5))
                    ) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.Top) {
                            Icon(Icons.Filled.Star, contentDescription = null, tint = Color(0xFFB47A12), modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                "Estimates can increase or decrease as eligible views, ad revenue, invalid-traffic checks and final adjustments are processed. The sample figures above are not guaranteed payments.",
                                color = Color(0xFF75520D),
                                fontSize = 11.sp,
                                lineHeight = 16.sp
                            )
                        }
                    }
                    Text("* Demo values for layout preview only; no live earnings feed is connected.", color = Muted, fontSize = 10.sp)
                }
            }

            "payment" -> {
                Column(
                    modifier = Modifier.weight(1f).fillMaxWidth()
                        .verticalScroll(rememberScrollState()).padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Payment method", color = Ink, fontSize = 19.sp, fontWeight = FontWeight.ExtraBold)
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = LinkTubeAppTheme.surface)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(17.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.Filled.CreditCard, contentDescription = null, tint = LinkBlue, modifier = Modifier.size(42.dp))
                            Text("No payment method connected", color = Ink, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(top = 10.dp))
                            Text(
                                "Link a verified payout method when LinkTube's secure payment provider is enabled. Bank or wallet details are not collected in this demo screen.",
                                color = Muted,
                                fontSize = 11.sp,
                                textAlign = TextAlign.Center,
                                lineHeight = 16.sp,
                                modifier = Modifier.padding(top = 6.dp)
                            )
                            Button(
                                onClick = { showPaymentInfo = true },
                                modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = LinkBlue)
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Set up payment method")
                            }
                        }
                    }
                    Text("Payment details will be encrypted and managed by the payout provider after integration.", color = Muted, fontSize = 10.sp)

                    Text("Withdraw earnings", color = Ink, fontSize = 19.sp, fontWeight = FontWeight.ExtraBold)
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(15.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF17345D))
                    ) {
                        Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Filled.AccountBalanceWallet,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    "Available to withdraw",
                                    color = Color.White.copy(alpha = 0.82f),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Text(
                                "Balance not available yet",
                                color = Color.White,
                                fontSize = 19.sp,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(top = 9.dp)
                            )
                            Text(
                                "Your withdrawable balance will appear here after verified earnings are recorded and a payment method is connected.",
                                color = Color.White.copy(alpha = 0.78f),
                                fontSize = 10.sp,
                                lineHeight = 15.sp,
                                modifier = Modifier.padding(top = 5.dp)
                            )
                            Button(
                                onClick = { showWithdrawalInfo = true },
                                modifier = Modifier.fillMaxWidth().padding(top = 13.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = LinkRed,
                                    contentColor = Color.White
                                )
                            ) {
                                Icon(Icons.Filled.AccountBalanceWallet, contentDescription = null, modifier = Modifier.size(17.dp))
                                Spacer(modifier = Modifier.width(7.dp))
                                Text("Request withdrawal")
                            }
                        }
                    }
                    Text(
                        "Withdrawal requests will be enabled after LinkTube connects its earnings ledger, payout provider and creator verification checks.",
                        color = Muted,
                        fontSize = 10.sp,
                        lineHeight = 15.sp
                    )
                }
            }

            else -> {
                Column(
                    modifier = Modifier.weight(1f).fillMaxWidth()
                        .verticalScroll(rememberScrollState()).padding(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(Icons.Filled.History, contentDescription = null, tint = LinkBlue, modifier = Modifier.size(54.dp))
                    Text("Payment history", color = Ink, fontSize = 19.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(top = 10.dp))
                    Text(
                        "No confirmed payouts yet.",
                        color = Ink,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 7.dp)
                    )
                    Text(
                        "Completed payments and withdrawal updates will appear here once the earnings ledger and payout provider are connected.",
                        color = Muted,
                        fontSize = 11.sp,
                        textAlign = TextAlign.Center,
                        lineHeight = 16.sp,
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 7.dp)
                    )
                }
            }
        }
    }

    if (showWithdrawalInfo) {
        AlertDialog(
            onDismissRequest = { showWithdrawalInfo = false },
            title = { Text("Withdrawals not available yet") },
            text = {
                Text(
                    "LinkTube will enable withdrawal requests after your verified earnings balance and payment method are connected. No withdrawal has been submitted."
                )
            },
            confirmButton = {
                TextButton(onClick = { showWithdrawalInfo = false }) {
                    Text("OK", color = LinkBlue)
                }
            }
        )
    }

    if (showPaymentInfo) {
        AlertDialog(
            onDismissRequest = { showPaymentInfo = false },
            title = { Text("Payment setup") },
            text = {
                Text("Secure payment setup will become available after LinkTube connects its verified payout provider. This screen does not store bank details.")
            },
            confirmButton = {
                TextButton(onClick = { showPaymentInfo = false }) {
                    Text("OK", color = LinkBlue)
                }
            }
        )
    }
}

@Composable
private fun LinkTubeHistoryScreen(
    items: List<DemoVideo>,
    onBack: () -> Unit,
    onClearHistory: () -> Unit,
    onCreatorClick: (String) -> Unit,
    onOpenVideo: (DemoVideo) -> Unit,
    onShareVideo: (DemoVideo) -> Unit,
    onToggleWatchLater: (DemoVideo) -> Unit,
    savedWatchLaterContentCodes: Set<String>
) {
    Column(Modifier.fillMaxSize().background(PageBackground)) {
        Surface(color = LinkTubeAppTheme.surfaceElevated, shadowElevation = 2.dp) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.size(40.dp)) {
                    Icon(Icons.Filled.ArrowBack, contentDescription = "Back", tint = Ink)
                }
                Column(Modifier.weight(1f)) {
                    Text("History", color = Ink, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
                    Text("Videos and Shorts you recently opened", color = Muted, fontSize = 10.sp)
                }
                TextButton(onClick = onClearHistory, enabled = items.isNotEmpty()) {
                    Text("Clear", color = if (items.isNotEmpty()) LinkRed else Muted)
                }
            }
        }
        if (items.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Filled.History, contentDescription = null, tint = LinkBlue, modifier = Modifier.size(44.dp))
                    Spacer(Modifier.height(10.dp))
                    Text("No watch history yet", color = Ink, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Text(
                        "Videos and Shorts you open will appear here.",
                        color = Muted, fontSize = 12.sp, textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 5.dp)
                    )
                }
            }
        } else {
            LazyColumn(
                Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(items, key = { it.contentCode }) { video ->
                    if (video.isShortForm) {
                        val short = video.toDemoShort()
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ShortsCard(
                                short = short,
                                modifier = Modifier.width(132.dp).clickable { onOpenVideo(video) }
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(7.dp)
                            ) {
                                Text("SHORTS · YouTube", color = LinkBlue, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
                                Text(
                                    cleanLinkTubeContentTitle(video.title),
                                    color = Ink,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 3,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(video.creator, color = Muted, fontSize = 11.sp, maxLines = 1)
                                LinkTubeAnimatedSelectButton(
                                    onClick = { onOpenVideo(video) },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    } else {
                        LinkTubeHomeVideoCard(
                            video = video,
                            onCreatorClick = onCreatorClick,
                            onSelectClick = onOpenVideo,
                            onShareClick = onShareVideo,
                            onSaveClick = onToggleWatchLater,
                            savedInWatchLater = video.contentCode in savedWatchLaterContentCodes
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LinkTubeSearchScreen(
    query: String,
    onQueryChange: (String) -> Unit,
    videos: List<DemoVideo>,
    onBack: () -> Unit,
    onVideoClick: (DemoVideo) -> Unit,
    onCreatorClick: (String) -> Unit,
    onShareVideo: (DemoVideo) -> Unit,
    onToggleWatchLater: (DemoVideo) -> Unit,
    savedWatchLaterContentCodes: Set<String>
) {
    val normalizedQuery = query.trim()
    val queryTerms = normalizedQuery.split(Regex("\\s+")).filter { it.isNotBlank() }
    val results = if (queryTerms.isEmpty()) {
        emptyList()
    } else {
        videos.filter { video ->
            val fields = listOf(video.title, video.creator, video.category, video.source) + video.connectedPlatforms
            queryTerms.all { term -> fields.any { it.contains(term, ignoreCase = true) } }
        }
    }
    val keyboardController = LocalSoftwareKeyboardController.current

    Column(modifier = Modifier.fillMaxSize().background(PageBackground)) {
        Surface(color = LinkTubeAppTheme.surface, shadowElevation = 2.dp) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.size(40.dp)) {
                    Icon(Icons.Filled.ArrowBack, contentDescription = "Back", tint = Ink)
                }
                OutlinedTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    placeholder = { Text("Search YouTube videos and creators", fontSize = 13.sp) },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = Muted) },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(onClick = { onQueryChange("") }) {
                                Text("×", color = Muted, fontSize = 22.sp)
                            }
                        }
                    },
                    shape = RoundedCornerShape(13.dp),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { keyboardController?.hide() })
                )
            }
        }

        if (normalizedQuery.isBlank()) {
            Box(modifier = Modifier.fillMaxSize().padding(26.dp), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Filled.Search, contentDescription = null, tint = LinkBlue, modifier = Modifier.size(42.dp))
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Search LinkTube", color = Ink, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                    Spacer(modifier = Modifier.height(5.dp))
                    Text(
                        "Find YouTube videos and creators.",
                        color = Muted,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else if (results.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(26.dp), contentAlignment = Alignment.Center) {
                Text(
                    "No results found for \"$normalizedQuery\"",
                    color = Muted,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(13.dp)
            ) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text("${results.size} result(s)", color = Ink, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Text("Results for \"$normalizedQuery\"", color = Muted, fontSize = 10.sp)
                    }
                }
                items(results, key = { it.id }) { video ->
                    if (video.isShortForm) {
                        val short = video.toDemoShort()
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ShortsCard(
                                short = short,
                                modifier = Modifier.width(132.dp).clickable { onVideoClick(video) }
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(7.dp)
                            ) {
                                Text("SHORTS · YouTube", color = LinkBlue, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
                                Text(
                                    cleanLinkTubeContentTitle(video.title),
                                    color = Ink,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 3,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(video.creator, color = Muted, fontSize = 11.sp, maxLines = 1)
                                LinkTubeAnimatedSelectButton(
                                    onClick = { onVideoClick(video) },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    } else {
                        LinkTubeHomeVideoCard(
                            video = video,
                            onCreatorClick = onCreatorClick,
                            onSelectClick = onVideoClick,
                            onShareClick = onShareVideo,
                            onSaveClick = onToggleWatchLater,
                            savedInWatchLater = video.contentCode in savedWatchLaterContentCodes
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LinkTubeNavigation(selected: String, onSelected: (String) -> Unit) {
    val items = listOf(
        Triple("Home", Icons.Filled.Home, "Home"),
        Triple("Shorts", Icons.Filled.PlayArrow, "Shorts"),
        Triple("Create", Icons.Filled.Add, "Create"),
        Triple("Subscriptions", Icons.Filled.Subscriptions, "Subscriptions"),
        if (selected == "Profile") {
            Triple("Profile", Icons.Filled.AccountCircle, "Profile")
        } else {
            Triple("Features", Icons.Filled.Apps, "Open")
        }
    )
    NavigationBar(containerColor = LinkTubeAppTheme.surface, tonalElevation = 0.dp, windowInsets = WindowInsets.navigationBars) {
        items.forEach { (label, icon, route) ->
            NavigationBarItem(
                selected = selected == route,
                onClick = { onSelected(route) },
                icon = {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = if (route == "Create") LinkRed else if (selected == route) LinkBlue else Muted,
                        modifier = Modifier.size(if (route == "Create") 27.dp else 22.dp)
                    )
                },
                label = { Text(label, fontSize = 9.sp, maxLines = 1) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = LinkBlue,
                    selectedTextColor = LinkBlue,
                    indicatorColor = if (LinkTubeAppTheme.isDark) Color(0xFF214A79) else Color(0xFFEAF0FF),
                    unselectedIconColor = Muted,
                    unselectedTextColor = Muted
                )
            )
        }
    }
}

internal fun isShortPagePlaybackActive(
    page: Int,
    currentPage: Int
): Boolean = page == currentPage

internal fun shortsVerticalSwipeDirection(
    deltaX: Float,
    deltaY: Float,
    touchSlop: Float
): Int? {
    if (!deltaX.isFinite() || !deltaY.isFinite() || !touchSlop.isFinite() || touchSlop < 0f) {
        return null
    }
    val verticalDistance = kotlin.math.abs(deltaY)
    val horizontalDistance = kotlin.math.abs(deltaX)
    if (verticalDistance <= touchSlop || verticalDistance <= horizontalDistance * 1.2f) {
        return null
    }
    return if (deltaY < 0f) 1 else -1
}

internal fun shortsViewsLabel(rawViews: String): String {
    val value = rawViews.trim()
    val withViews = Regex("""(?i)^([0-9]+(?:[.,][0-9]+)?\s*[KMB]?)\s*views?$""")
        .matchEntire(value)
    if (withViews != null) return "${withViews.groupValues[1]} views"

    val numberOnly = Regex("""(?i)^([0-9]+(?:[.,][0-9]+)?\s*[KMB]?)$""")
        .matchEntire(value)
    return numberOnly?.let { "${it.groupValues[1]} views" } ?: "Views —"
}
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ShortsPage(
    shorts: List<DemoShort>,
    initialPage: Int,
    availablePlatforms: List<LinkTubePlatform>,
    onPageChanged: (Int) -> Unit,
    onPlatformClick: (LinkTubePlatform) -> Unit,
    onAspectRatioDetected: (DemoShort, Float) -> Unit = { _, _ -> },
    savedContentCodes: Set<String> = emptySet(),
    likedContentCodes: Set<String> = emptySet(),
    onToggleLike: (DemoShort) -> Unit = {},
    onShare: (DemoShort) -> Unit = {},
    playlists: List<LinkTubePlaylist> = emptyList(),
    onToggleWatchLater: (DemoShort) -> Unit = {},
    onSaveToPlaylists: (LinkTubeSavedContent, List<String>, String) -> Unit = { _, _, _ -> },
    onDownload: (DemoShort) -> Unit = {}
) {
    if (shorts.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize().background(Color.Black), contentAlignment = Alignment.Center) {
            Text("No Shorts available.", color = Color.White, fontWeight = FontWeight.Bold)
        }
        return
    }

    val pagerState = rememberPagerState(
        initialPage = initialPage.coerceIn(0, shorts.lastIndex),
        pageCount = { shorts.size }
    )
    val pagerScope = rememberCoroutineScope()
    val moveToAdjacentShort: (Int) -> Unit = { direction ->
        if (!pagerState.isScrollInProgress) {
            val targetPage = (pagerState.currentPage + direction).coerceIn(0, shorts.lastIndex)
            if (targetPage != pagerState.currentPage) {
                pagerScope.launch { pagerState.animateScrollToPage(targetPage) }
            }
        }
    }
    var playlistShort by remember { mutableStateOf<DemoShort?>(null) }

    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.settledPage to pagerState.isScrollInProgress }
            .collect { (settledPage, scrolling) ->
                if (!scrolling) {
                    onPageChanged(settledPage)
                }
            }
    }

    Column(modifier = Modifier.fillMaxSize().background(Color.Black)) {
        VerticalPager(
            state = pagerState,
            modifier = Modifier.weight(1f),
            beyondViewportPageCount = 1,
            userScrollEnabled = false
        ) { page ->
            val short = shorts[page]
            val isActiveShortPage = isShortPagePlaybackActive(
                page = page,
                currentPage = pagerState.currentPage
            )
            if (short.contentUrl.isNullOrBlank()) {
                Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
                    Image(
                        painter = painterResource(short.thumbnail),
                        contentDescription = short.title,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                    Box(
                        modifier = Modifier.fillMaxSize().background(
                            Brush.verticalGradient(
                                listOf(
                                    Color.Black.copy(alpha = 0.25f),
                                    Color.Transparent,
                                    Color.Black.copy(alpha = 0.72f)
                                )
                            )
                        )
                    )
                    ShortsGestureOverlay(
                        modifier = Modifier.fillMaxSize(),
                        enabled = true,
                        onVerticalSwipe = moveToAdjacentShort
                    )
                    ShortsActionMenu(
                        modifier = Modifier.align(Alignment.TopCenter),
                        saved = short.contentCode in savedContentCodes,
                        onDownload = { onDownload(short) },
                        onSave = { playlistShort = short },
                        onWatchLater = { onToggleWatchLater(short) }
                    )
                    Icon(
                        Icons.Filled.PlayArrow,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.92f),
                        modifier = Modifier.align(Alignment.Center).size(54.dp)
                    )
                    ShortsViewsOnly(
                        modifier = Modifier.align(Alignment.BottomStart).padding(start = 12.dp, bottom = 12.dp),
                        views = shortsViewsLabel(short.views)
                    )
                    ShortsEngagementActions(
                        modifier = Modifier.align(Alignment.BottomEnd).padding(end = 12.dp, bottom = 12.dp),
                        liked = short.contentCode in likedContentCodes,
                        likeCount = short.likeCount,
                        onLike = { onToggleLike(short) },
                        onShare = { onShare(short) }
                    )
                }
            } else {
                YouTubeShortFeedPage(
                    short = short,
                    isActive = isActiveShortPage,
                    saved = short.contentCode in savedContentCodes,
                    liked = short.contentCode in likedContentCodes,
                    onToggleLike = { onToggleLike(short) },
                    onShare = { onShare(short) },
                    onVerticalSwipe = moveToAdjacentShort,
                    onToggleWatchLater = { onToggleWatchLater(short) },
                    onSaveToPlaylist = { playlistShort = short },
                    onDownload = { onDownload(short) },
                    onAspectRatioDetected = { ratio -> onAspectRatioDetected(short, ratio) },
                )
            }
        }

        // Persistent small anchored banner below the Shorts player.
        LinkTubeBannerAd(modifier = Modifier.fillMaxWidth())
    }
    playlistShort?.let { short ->
        SaveToPlaylistDialog(
            title = short.title,
            contentCode = short.contentCode,
            playlists = playlists,
            onDismiss = { playlistShort = null },
            onSave = { ids, newName ->
                onSaveToPlaylists(short.toSavedContent(), ids, newName)
                playlistShort = null
            }
        )
    }
}

@Composable
private fun ShortsActionMenu(
    modifier: Modifier = Modifier,
    saved: Boolean,
    onDownload: () -> Unit,
    onSave: () -> Unit,
    onWatchLater: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }

    Box(
        modifier = modifier.fillMaxWidth()
            .padding(start = 12.dp, end = 12.dp, top = 12.dp)
            .height(46.dp)
    ) {
        Box(modifier = Modifier.align(Alignment.CenterEnd)) {
            Surface(
                modifier = Modifier.size(42.dp).clickable { menuExpanded = true },
                shape = CircleShape,
                color = Color.Black.copy(alpha = 0.58f),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.42f))
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        Icons.Filled.MoreVert,
                        contentDescription = "Shorts menu",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            DropdownMenu(
                expanded = menuExpanded,
                onDismissRequest = { menuExpanded = false },
                modifier = Modifier.background(Color(0xFF202630))
            ) {
                DropdownMenuItem(
                    text = { Text("Download", color = Color.White, fontSize = 14.sp) },
                    leadingIcon = { Icon(Icons.Filled.Download, null, tint = Color.White) },
                    onClick = {
                        menuExpanded = false
                        onDownload()
                    }
                )
                DropdownMenuItem(
                    text = { Text("Save", color = Color.White, fontSize = 14.sp) },
                    leadingIcon = { Icon(Icons.Filled.VideoLibrary, null, tint = Color.White) },
                    onClick = {
                        menuExpanded = false
                        onSave()
                    }
                )
                DropdownMenuItem(
                    text = { Text(if (saved) "Saved · Watch later" else "Watch later", color = Color.White, fontSize = 14.sp) },
                    leadingIcon = {
                        Icon(
                            if (saved) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                            null,
                            tint = Color.White
                        )
                    },
                    onClick = {
                        menuExpanded = false
                        onWatchLater()
                    }
                )
            }
        }
    }
}

@Composable
private fun ShortsViewsOnly(
    modifier: Modifier = Modifier,
    views: String
) {
    Surface(
        modifier = modifier,
        color = Color.Black.copy(alpha = 0.72f),
        shape = RoundedCornerShape(9.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.18f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Icon(
                Icons.Filled.Visibility,
                contentDescription = "Views",
                tint = Color.White,
                modifier = Modifier.size(20.dp)
            )
            Text(
                views,
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun ShortsEngagementActions(
    modifier: Modifier = Modifier,
    liked: Boolean,
    likeCount: Long,
    onLike: () -> Unit,
    onShare: () -> Unit
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Surface(
            modifier = Modifier.width(76.dp).height(82.dp).clickable(onClick = onLike),
            shape = RoundedCornerShape(9.dp),
            color = Color.Black.copy(alpha = 0.72f),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.18f))
        ) {
            Column(
                modifier = Modifier.padding(vertical = 5.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Icon(
                    Icons.Filled.ThumbUp,
                    contentDescription = if (liked) "Liked" else "Like",
                    tint = if (liked) LinkRed else Color.White,
                    modifier = Modifier.size(26.dp)
                )
                Text(
                    formatLinkTubeContentCount(likeCount),
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
                Text(
                    if (liked) "Liked" else "Like",
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        Surface(
            modifier = Modifier.width(76.dp).height(76.dp).clickable(onClick = onShare),
            shape = RoundedCornerShape(9.dp),
            color = Color.Black.copy(alpha = 0.72f),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.18f))
        ) {
            Column(
                modifier = Modifier.padding(vertical = 5.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Icon(
                    Icons.Filled.Share,
                    contentDescription = "Share Short",
                    tint = Color.White,
                    modifier = Modifier.size(26.dp)
                )
                Text(
                    "Share",
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun YouTubeShortFeedPage(
    short: DemoShort,
    isActive: Boolean,
    saved: Boolean,
    liked: Boolean,
    onToggleLike: () -> Unit,
    onShare: () -> Unit,
    onVerticalSwipe: (Int) -> Unit,
    onToggleWatchLater: () -> Unit,
    onSaveToPlaylist: () -> Unit,
    onDownload: () -> Unit,
    onAspectRatioDetected: (Float) -> Unit = {},
) {
    Box(
        modifier = Modifier.fillMaxSize().background(Color(0xFF08090D)),
        contentAlignment = Alignment.Center
    ) {
        BoxWithConstraints(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            val availableRatio = if (maxHeight.value > 0f) maxWidth.value / maxHeight.value else short.aspectRatio
            val playerModifier = if (availableRatio > short.aspectRatio) {
                Modifier.fillMaxHeight().aspectRatio(short.aspectRatio)
            } else {
                Modifier.fillMaxWidth().aspectRatio(short.aspectRatio)
            }

            Box(modifier = playerModifier) {
                if (isActive) {
                    LinkTubeVideoPlayer(
                        url = short.contentUrl.orEmpty(),
                        modifier = Modifier.fillMaxSize(),
                        autoPlay = true,
                        onAspectRatioDetected = onAspectRatioDetected,
                        onVerticalSwipe = onVerticalSwipe,
                        shortsOverlayViewsLabel = shortsViewsLabel(short.views),
                        shortsOverlayLiked = liked,
                        shortsOverlayLikeCount = formatLinkTubeContentCount(short.likeCount),
                        onShortsOverlayLike = onToggleLike,
                        onShortsOverlayShare = onShare,
                    )
                } else {
                    LinkTubeVideoThumbnail(
                        rawUrl = short.contentUrl,
                        platformName = "YouTube",
                        contentDescription = short.title,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            // Player touches are intercepted by the native transparent overlay
            // positioned directly above the YouTube WebView.
            ShortsActionMenu(
                modifier = Modifier.align(Alignment.TopCenter).fillMaxWidth(),
                saved = saved,
                onDownload = onDownload,
                onSave = onSaveToPlaylist,
                onWatchLater = onToggleWatchLater
            )


        }
    }
}

@Composable
private fun ShortsGestureOverlay(
    modifier: Modifier = Modifier,
    enabled: Boolean,
    onVerticalSwipe: (Int) -> Unit
) {
    val latestOnSwipe by rememberUpdatedState(onVerticalSwipe)
    var heartTrigger by remember { mutableIntStateOf(0) }
    var showHeart by remember { mutableStateOf(false) }

    LaunchedEffect(heartTrigger) {
        if (heartTrigger > 0) {
            showHeart = true
            delay(720)
            showHeart = false
        }
    }

    Box(
        modifier = modifier.pointerInput(enabled) {
            if (!enabled) return@pointerInput

            var previousTapTime = 0L
            var previousTapPosition = Offset.Zero
            val touchSlop = viewConfiguration.touchSlop
            val swipeThreshold = touchSlop * 8f
            val doubleTapDistance = touchSlop * 8f
            val doubleTapTimeout = viewConfiguration.doubleTapTimeoutMillis

            awaitEachGesture {
                val down = awaitFirstDown(requireUnconsumed = false)
                down.consume()

                var lastPosition = down.position
                var totalDelta = Offset.Zero
                var verticalSwipe = false
                var touchMoved = false
                var finished = false
                var upTime = down.uptimeMillis

                while (true) {
                    val event = awaitPointerEvent()
                    val change = event.changes.firstOrNull { it.id == down.id } ?: break
                    val delta = change.position - lastPosition
                    totalDelta += delta
                    lastPosition = change.position
                    upTime = change.uptimeMillis

                    if (kotlin.math.abs(totalDelta.x) > touchSlop ||
                        kotlin.math.abs(totalDelta.y) > touchSlop
                    ) {
                        touchMoved = true
                    }
                    if (!verticalSwipe &&
                        shortsVerticalSwipeDirection(
                            deltaX = totalDelta.x,
                            deltaY = totalDelta.y,
                            touchSlop = touchSlop
                        ) != null
                    ) {
                        verticalSwipe = true
                        previousTapTime = 0L
                    }

                    // Consume every event so taps never open YouTube's native controls.
                    change.consume()

                    if (!change.pressed) {
                        finished = true
                        break
                    }
                }

                if (verticalSwipe) {
                    if (kotlin.math.abs(totalDelta.y) >= swipeThreshold) {
                        latestOnSwipe(if (totalDelta.y < 0f) 1 else -1)
                    }
                    previousTapTime = 0L
                } else if (finished && !touchMoved) {
                    val elapsed = upTime - previousTapTime
                    val dx = down.position.x - previousTapPosition.x
                    val dy = down.position.y - previousTapPosition.y
                    val closeEnough = dx * dx + dy * dy <= doubleTapDistance * doubleTapDistance
                    if (previousTapTime > 0L && elapsed in 1L..doubleTapTimeout && closeEnough) {
                        previousTapTime = 0L
                        heartTrigger++
                    } else {
                        previousTapTime = upTime
                        previousTapPosition = down.position
                    }
                }
            }
        },
        contentAlignment = Alignment.Center
    ) {
        AnimatedVisibility(
            visible = showHeart,
            enter = scaleIn(initialScale = 0.45f, animationSpec = tween(150)) + fadeIn(tween(150)),
            exit = scaleOut(targetScale = 1.28f, animationSpec = tween(260)) + fadeOut(tween(260))
        ) {
            Text(
                text = "♥",
                color = Color(0xFFFF3158),
                fontSize = 78.sp,
                fontWeight = FontWeight.Black,
                modifier = Modifier.graphicsLayer { shadowElevation = 18f }
            )
        }
    }
}

@Composable
private fun SaveToPlaylistDialog(
    title: String,
    contentCode: String,
    playlists: List<LinkTubePlaylist>,
    onDismiss: () -> Unit,
    onSave: (List<String>, String) -> Unit
) {
    val selectedIds = remember(title, contentCode) { mutableStateListOf<String>() }
    var newPlaylistName by remember(title) { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = LinkTubeAppTheme.surface,
        title = { Text("Save to playlist", color = Ink, fontWeight = FontWeight.ExtraBold) },
        text = {
            Column(
                modifier = Modifier.height(300.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(title, color = Muted, fontSize = 11.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                if (playlists.isEmpty()) {
                    Text("You don't have a playlist yet. Create one below.", color = Muted, fontSize = 12.sp)
                } else {
                    playlists.forEach { playlist ->
                        val alreadyInPlaylist = playlist.items.any { it.contentCode == contentCode }
                        val checked = alreadyInPlaylist || playlist.id in selectedIds
                        Row(
                            modifier = Modifier.fillMaxWidth().clickable(enabled = !alreadyInPlaylist) {
                                if (!alreadyInPlaylist) {
                                    if (checked) selectedIds.remove(playlist.id) else selectedIds.add(playlist.id)
                                }
                            }.padding(vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = checked,
                                enabled = !alreadyInPlaylist,
                                onCheckedChange = { value ->
                                    if (!alreadyInPlaylist) {
                                        if (value && playlist.id !in selectedIds) selectedIds.add(playlist.id)
                                        if (!value) selectedIds.remove(playlist.id)
                                    }
                                }
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(playlist.name, color = Ink, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Text(
                                    if (alreadyInPlaylist) "Already in playlist" else playlist.items.size.toString() + " items",
                                    color = if (alreadyInPlaylist) Color(0xFF15996A) else Muted,
                                    fontSize = 10.sp,
                                    fontWeight = if (alreadyInPlaylist) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                            if (alreadyInPlaylist) {
                                Text("✓", color = Color(0xFF15996A), fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
                            }
                        }
                    }
                }
                OutlinedTextField(
                    value = newPlaylistName,
                    onValueChange = { newPlaylistName = it.take(80) },
                    label = { Text("Create a new playlist") },
                    placeholder = { Text("Playlist name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(selectedIds.toList(), newPlaylistName.trim()) },
                enabled = selectedIds.isNotEmpty() || newPlaylistName.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = LinkBlue)
            ) {
                Text("Add to playlist", color = Color.White, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = LinkBlue) }
        }
    )
}

private fun LinkTubeSavedContent.toSavedContentDemoVideo(): DemoVideo = DemoVideo(
    id = contentCode.hashCode(),
    creator = creatorName.ifBlank { "YouTube creator" },
    title = title,
    views = "0",
    age = "",
    category = "Other",
    source = sourcePlatform.ifBlank { "YouTube" },
    duration = duration.ifBlank { if (contentType.equals("shot", true) || contentType.equals("short", true)) "SHORT" else "VIDEO" },
    live = false,
    first = Color(0xFF202124),
    second = Color(0xFF4D6E91),
    thumbnail = R.drawable.home_featured,
    avatar = R.drawable.short_creator,
    ratingVotes = listOf(0, 0, 0, 0, 0),
    connectedPlatforms = listOf("YouTube"),
    contentUrl = contentUrl,
    downloadUrl = downloadUrl,
    aspectRatio = if (contentType.equals("shot", true) || contentType.equals("short", true)) 9f / 16f else 16f / 9f,
    contentCodeOverride = contentCode,
    contentId = contentId
)

@Composable
private fun LinkTubeWatchLaterScreen(
    savedItems: List<LinkTubeSavedContent>,
    videos: List<DemoVideo>,
    shorts: List<DemoShort>,
    loading: Boolean,
    onBack: () -> Unit,
    onCreatorClick: (String) -> Unit,
    onSelectVideo: (DemoVideo) -> Unit,
    onShareVideo: (DemoVideo) -> Unit,
    onRemove: (String) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().background(PageBackground)) {
        Surface(color = LinkTubeAppTheme.surface, shadowElevation = 2.dp) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.size(40.dp)) {
                    Icon(Icons.Filled.ArrowBack, contentDescription = "Back", tint = Ink)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("Watch Later", color = Ink, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
                    Text(savedItems.size.toString() + " saved items · synced to your account", color = Muted, fontSize = 10.sp)
                }
                Icon(Icons.Filled.AccessTime, contentDescription = null, tint = LinkBlue, modifier = Modifier.size(22.dp))
            }
        }
        when {
            loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = LinkBlue)
            }
            savedItems.isEmpty() -> Column(
                modifier = Modifier.fillMaxSize().padding(25.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(Icons.Filled.BookmarkBorder, contentDescription = null, tint = LinkBlue, modifier = Modifier.size(54.dp))
                Spacer(Modifier.height(12.dp))
                Text("Your Watch Later is empty", color = Ink, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
                Text("Save a video or Shot using the bookmark button and it will appear here.", color = Muted, fontSize = 12.sp, textAlign = TextAlign.Center)
            }
            else -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(12.dp),
                verticalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                items(savedItems, key = { it.contentCode }) { item ->
                    val resolvedVideo = videos.firstOrNull { it.contentCode == item.contentCode }
                        ?: item.toSavedContentDemoVideo()
                    val isShortItem = item.contentType.equals("shot", true) ||
                        item.contentType.equals("short", true) ||
                        resolvedVideo.isShortForm

                    if (!isShortItem) {
                        // Reuse the exact Home feed card. The thumbnail itself is not clickable;
                        // SELECT VIDEO is the only way to open the in-app Watch player.
                        LinkTubeHomeVideoCard(
                            video = resolvedVideo,
                            onCreatorClick = onCreatorClick,
                            onSelectClick = onSelectVideo,
                            onShareClick = onShareVideo,
                            onSaveClick = { onRemove(item.contentCode) },
                            savedInWatchLater = true
                        )
                    } else {
                        // Same Home Shorts tile and metadata. The tile itself is not clickable here;
                        // only the explicit Select action opens the in-app Shorts player.
                        val shortPreview = shorts.firstOrNull { it.contentCode == item.contentCode }
                            ?: resolvedVideo.toDemoShort()
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ShortsCard(
                                short = shortPreview,
                                modifier = Modifier.width(132.dp),
                                onRemoveClick = { onRemove(item.contentCode) },
                                removeIcon = Icons.Filled.Bookmark,
                                removeContentDescription = "Remove from Watch Later"
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(7.dp)
                            ) {
                                Text("SHORTS · YouTube", color = LinkBlue, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
                                Text(
                                    cleanLinkTubeContentTitle(shortPreview.title),
                                    color = Ink,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 3,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(shortPreview.creator, color = Muted, fontSize = 11.sp, maxLines = 1)
                                LinkTubeAnimatedSelectButton(
                                    onClick = { onSelectVideo(shortPreview.toDemoVideo()) },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LinkTubePlaylistCoverPreview(
    playlist: LinkTubePlaylist,
    videos: List<DemoVideo>,
    shorts: List<DemoShort>
) {
    val coverItems = playlist.items.take(4)
    Box(
        modifier = Modifier.size(width = 105.dp, height = 70.dp)
            .clip(RoundedCornerShape(9.dp))
            .background(Brush.linearGradient(listOf(LinkBlue, LinkRed)))
    ) {
        when {
            coverItems.isEmpty() -> {
                Icon(
                    Icons.Filled.VideoLibrary,
                    contentDescription = "Empty playlist",
                    tint = Color.White,
                    modifier = Modifier.align(Alignment.Center).size(28.dp)
                )
            }
            coverItems.size == 1 -> {
                LinkTubePlaylistCoverCell(coverItems.first(), videos, shorts, Modifier.fillMaxSize())
            }
            else -> {
                Column(Modifier.fillMaxSize()) {
                    coverItems.chunked(2).forEach { rowItems ->
                        Row(Modifier.weight(1f)) {
                            rowItems.forEach { item ->
                                LinkTubePlaylistCoverCell(
                                    item = item,
                                    videos = videos,
                                    shorts = shorts,
                                    modifier = Modifier.weight(1f).fillMaxHeight().padding(1.dp)
                                )
                            }
                            if (rowItems.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
        }
        Surface(
            modifier = Modifier.align(Alignment.BottomEnd).padding(4.dp),
            color = Color.Black.copy(alpha = 0.82f),
            shape = RoundedCornerShape(5.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 5.dp, vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Icon(Icons.Filled.VideoLibrary, contentDescription = null, tint = Color.White, modifier = Modifier.size(11.dp))
                Text(playlist.items.size.toString(), color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun LinkTubePlaylistCoverCell(
    item: LinkTubeSavedContent,
    videos: List<DemoVideo>,
    shorts: List<DemoShort>,
    modifier: Modifier = Modifier
) {
    val video = videos.firstOrNull { it.contentCode == item.contentCode }
    val short = shorts.firstOrNull { it.contentCode == item.contentCode }
    val contentUrl = item.contentUrl ?: short?.contentUrl ?: video?.contentUrl
    val thumbnailUrl = item.thumbnailUrl?.takeIf { it.isNotBlank() }
        ?: contentUrl?.takeIf { youtubeVideoId(it) != null }?.let { youtubeThumbnailUrl(it) }

    Box(modifier.clip(RoundedCornerShape(3.dp)).background(Color(0xFF172033))) {
        when {
            !thumbnailUrl.isNullOrBlank() -> AsyncImage(
                model = thumbnailUrl,
                contentDescription = item.title,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            video != null -> Image(
                painter = painterResource(video.thumbnail),
                contentDescription = item.title,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            short != null -> Image(
                painter = painterResource(short.thumbnail),
                contentDescription = item.title,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            else -> Icon(
                Icons.Filled.PlayArrow,
                contentDescription = item.title,
                tint = Color.White,
                modifier = Modifier.align(Alignment.Center).size(22.dp)
            )
        }
    }
}

@Composable
private fun LinkTubeCloudPlaylistsScreen(
    playlists: List<LinkTubePlaylist>,
    videos: List<DemoVideo>,
    shorts: List<DemoShort>,
    onBack: () -> Unit,
    onCreatePlaylist: (String) -> Unit,
    onDeletePlaylist: (String) -> Unit,
    onRemoveItem: (String, String) -> Unit,
    onCreatorClick: (String) -> Unit,
    onSelectVideo: (DemoVideo) -> Unit,
    onSelectShort: (DemoShort) -> Unit,
    onShareVideo: (DemoVideo) -> Unit
) {
    var selectedPlaylistId by remember { mutableStateOf<String?>(null) }
    var showCreateDialog by remember { mutableStateOf(false) }
    var playlistName by remember { mutableStateOf("") }
    var confirmDeleteId by remember { mutableStateOf<String?>(null) }
    val selectedPlaylist = playlists.firstOrNull { it.id == selectedPlaylistId }

    Column(modifier = Modifier.fillMaxSize().background(PageBackground)) {
        Surface(color = LinkTubeAppTheme.surface, shadowElevation = 2.dp) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { if (selectedPlaylistId != null) selectedPlaylistId = null else onBack() },
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(Icons.Filled.ArrowBack, contentDescription = "Back", tint = Ink)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(selectedPlaylist?.name ?: "My Playlists", color = Ink, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
                    Text(
                        if (selectedPlaylist == null) playlists.size.toString() + " playlists · synced to your account"
                        else selectedPlaylist.items.size.toString() + " saved items",
                        color = Muted,
                        fontSize = 10.sp
                    )
                }
                IconButton(onClick = { playlistName = ""; showCreateDialog = true }) {
                    Icon(Icons.Filled.Add, contentDescription = "Create playlist", tint = LinkRed)
                }
            }
        }

        if (selectedPlaylist == null) {
            if (playlists.isEmpty()) {
                Column(
                    modifier = Modifier.fillMaxSize().padding(26.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(Icons.Filled.VideoLibrary, contentDescription = null, tint = LinkBlue, modifier = Modifier.size(54.dp))
                    Spacer(Modifier.height(12.dp))
                    Text("Create your first playlist", color = Ink, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                    Spacer(Modifier.height(6.dp))
                    Text("Save videos and Shots into collections that follow your account.", color = Muted, fontSize = 12.sp, textAlign = TextAlign.Center)
                    Spacer(Modifier.height(15.dp))
                    Button(onClick = { playlistName = ""; showCreateDialog = true }, colors = ButtonDefaults.buttonColors(containerColor = LinkRed)) {
                        Icon(Icons.Filled.Add, null)
                        Spacer(Modifier.width(6.dp))
                        Text("Create Playlist")
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(12.dp),
                    verticalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    items(playlists, key = { it.id }) { playlist ->
                        Card(
                            modifier = Modifier.fillMaxWidth().clickable { selectedPlaylistId = playlist.id },
                            shape = RoundedCornerShape(13.dp),
                            colors = CardDefaults.cardColors(containerColor = LinkTubeAppTheme.surface)
                        ) {
                            Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                LinkTubePlaylistCoverPreview(
                                    playlist = playlist,
                                    videos = videos,
                                    shorts = shorts
                                )
                                Spacer(Modifier.width(11.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(playlist.name, color = Ink, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
                                    Text(playlist.items.size.toString() + " saved items", color = Muted, fontSize = 10.sp)
                                    Text("Open playlist", color = LinkBlue, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                                IconButton(onClick = { confirmDeleteId = playlist.id }) {
                                    Icon(Icons.Filled.Delete, contentDescription = "Delete playlist", tint = LinkRed)
                                }
                            }
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(12.dp),
                verticalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                if (selectedPlaylist.items.isEmpty()) {
                    item {
                        Text("This playlist is empty. Use the list button on any video to add it.", color = Muted, fontSize = 12.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(24.dp))
                    }
                } else {
                    items(selectedPlaylist.items, key = { it.contentCode }) { item ->
                        val resolvedVideo = videos.firstOrNull { it.contentCode == item.contentCode }
                            ?: item.toSavedContentDemoVideo()
                        val isShortItem = item.contentType.equals("shot", true) ||
                            item.contentType.equals("short", true) ||
                            resolvedVideo.isShortForm

                        if (isShortItem) {
                            // Reuse Home's exact vertical Shorts preview tile.
                            val shortPreview = shorts.firstOrNull { it.contentCode == item.contentCode }
                                ?: resolvedVideo.toDemoShort()
                            ShortsCard(
                                short = shortPreview,
                                modifier = Modifier.width(132.dp).clickable {
                                    onSelectShort(shortPreview)
                                },
                                onRemoveClick = {
                                    onRemoveItem(selectedPlaylist.id, item.contentCode)
                                }
                            )
                        } else {
                            // Reuse Home's full video card; only SELECT opens the LinkTube player.
                            LinkTubeHomeVideoCard(
                                video = resolvedVideo,
                                onCreatorClick = onCreatorClick,
                                onSelectClick = onSelectVideo,
                                onShareClick = onShareVideo,
                                onSaveClick = {
                                    onRemoveItem(selectedPlaylist.id, item.contentCode)
                                },
                                saveActionLabel = "Remove from playlist",
                                saveActionIcon = Icons.Filled.Delete
                            )
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            containerColor = LinkTubeAppTheme.surface,
            title = { Text("Create playlist", color = Ink, fontWeight = FontWeight.ExtraBold) },
            text = {
                OutlinedTextField(
                    value = playlistName,
                    onValueChange = { playlistName = it.take(80) },
                    singleLine = true,
                    label = { Text("Playlist name") },
                    placeholder = { Text("e.g. Learning") }
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onCreatePlaylist(playlistName)
                        playlistName = ""
                        showCreateDialog = false
                    },
                    enabled = playlistName.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = LinkRed)
                ) { Text("Create", color = Color.White) }
            },
            dismissButton = { TextButton(onClick = { showCreateDialog = false }) { Text("Cancel", color = LinkBlue) } }
        )
    }

    val deleteTarget = playlists.firstOrNull { it.id == confirmDeleteId }
    if (deleteTarget != null) {
        AlertDialog(
            onDismissRequest = { confirmDeleteId = null },
            containerColor = LinkTubeAppTheme.surface,
            title = { Text("Delete playlist?", color = Ink, fontWeight = FontWeight.ExtraBold) },
            text = { Text("Delete '" + deleteTarget.name + "'? The videos and Shots themselves will remain saved.", color = Muted, fontSize = 12.sp) },
            confirmButton = {
                TextButton(onClick = {
                    onDeletePlaylist(deleteTarget.id)
                    if (selectedPlaylistId == deleteTarget.id) selectedPlaylistId = null
                    confirmDeleteId = null
                }) { Text("Delete", color = LinkRed, fontWeight = FontWeight.Bold) }
            },
            dismissButton = { TextButton(onClick = { confirmDeleteId = null }) { Text("Cancel", color = LinkBlue) } }
        )
    }
}

private fun startDirectVideoDownload(context: Context, content: LinkTubeSavedContent) {
    val url = content.downloadUrl?.takeIf { it.isNotBlank() }
    val uri = url?.let { runCatching { Uri.parse(it) }.getOrNull() }
    if (uri == null || uri.host.isNullOrBlank() || uri.scheme !in listOf("https", "http")) {
        Toast.makeText(context, "This source has no permitted direct download.", Toast.LENGTH_SHORT).show()
        return
    }
    try {
        val manager = context.getSystemService(Context.DOWNLOAD_SERVICE) as? DownloadManager
        if (manager == null) {
            Toast.makeText(context, "Download manager is unavailable on this device.", Toast.LENGTH_SHORT).show()
            return
        }
        val safeTitle = content.title.replace(Regex("[^A-Za-z0-9._-]+"), "_").trim('_').take(80).ifBlank { "LinkTube_video" }
        val pathSegment = uri.lastPathSegment.orEmpty()
        val extension = pathSegment.substringAfterLast('.', "").takeIf { it.matches(Regex("[A-Za-z0-9]{2,5}")) } ?: "mp4"
        val request = DownloadManager.Request(uri)
            .setTitle(content.title)
            .setDescription("Downloading from LinkTube")
            .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
            .setAllowedOverMetered(true)
            .setAllowedOverRoaming(false)
            .setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, safeTitle + "." + extension)
        manager.enqueue(request)
        Toast.makeText(context, "Download started", Toast.LENGTH_SHORT).show()
    } catch (error: Exception) {
        Toast.makeText(context, error.message?.take(180) ?: "Could not start download.", Toast.LENGTH_LONG).show()
    }
}

@Composable
private fun SectionPage(title: String, message: String) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(title, color = LinkBlue, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
        Spacer(modifier = Modifier.height(10.dp))
        Text(message, color = Muted, fontSize = 14.sp, textAlign = TextAlign.Center)
    }
}

@Composable
private fun OfflineNotice(onRetry: (() -> Unit)? = null) {
    Row(
        modifier = Modifier.fillMaxWidth().background(Color(0xFFFFF0F0)).padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("●", color = LinkRed, fontSize = 12.sp)
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            "You're offline. Some features may be unavailable.",
            color = Color(0xFF8C2430),
            fontSize = 11.sp,
            modifier = Modifier.weight(1f)
        )
        if (onRetry != null) {
            Text(
                "Retry",
                color = LinkBlue,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.clickable(onClick = onRetry)
            )
        }
    }
}

@Composable
private fun LinkTubeBrowser(
    platform: LinkTubePlatform?,
    startUrl: String,
    online: Boolean,
    onBack: () -> Unit
) {
    var webView by remember(startUrl, platform?.name) { mutableStateOf<WebView?>(null) }
    var pageError by remember(startUrl, platform?.name) { mutableStateOf(false) }
    var loading by remember(startUrl, platform?.name) { mutableStateOf(true) }
    var webProgress by remember(startUrl, platform?.name) { mutableStateOf(0) }
    var loadTimedOut by remember(startUrl, platform?.name) { mutableStateOf(false) }
    var webViewGeneration by remember(startUrl, platform?.name) { mutableStateOf(0) }
    val fullscreenView = remember { mutableStateOf<View?>(null) }
    val fullscreenCallback = remember { mutableStateOf<WebChromeClient.CustomViewCallback?>(null) }
    val isFullscreen = remember { mutableStateOf(false) }
    val wasWindowFullscreen = remember { mutableStateOf(false) }
    val context = LocalContext.current
    val activity = remember(context) { context.linkTubeActivity() }
    val mainHandler = remember { Handler(Looper.getMainLooper()) }
    val pendingFileChooserCallback = remember(startUrl, platform?.name) {
        mutableStateOf<ValueCallback<Array<Uri>>?>(null)
    }
    val uploadFilePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { selectedUri ->
        pendingFileChooserCallback.value?.onReceiveValue(
            selectedUri?.let { arrayOf(it) }
        )
        pendingFileChooserCallback.value = null
    }
    val loadTimeout = remember(startUrl, platform?.name) {
        Runnable {
            if (loading) {
                loading = false
                loadTimedOut = true
            }
        }
    }

    val hideFullscreen: () -> Unit = {
        fullscreenView.value?.let { view ->
            (view.parent as? ViewGroup)?.removeView(view)
        }
        fullscreenView.value = null
        webView?.visibility = View.VISIBLE
        fullscreenCallback.value?.onCustomViewHidden()
        fullscreenCallback.value = null
        if (!wasWindowFullscreen.value) {
            activity?.window?.clearFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN)
        }
        isFullscreen.value = false
    }

    BackHandler(enabled = true) {
        when {
            isFullscreen.value -> hideFullscreen()
            webView?.canGoBack() == true -> webView?.goBack()
            else -> onBack()
        }
    }

    DisposableEffect(startUrl, platform?.name) {
        onDispose {
            mainHandler.removeCallbacks(loadTimeout)
            pendingFileChooserCallback.value?.onReceiveValue(null)
            pendingFileChooserCallback.value = null
            fullscreenView.value?.let { view ->
                (view.parent as? ViewGroup)?.removeView(view)
            }
            fullscreenCallback.value?.onCustomViewHidden()
            fullscreenView.value = null
            fullscreenCallback.value = null
            isFullscreen.value = false
            CookieManager.getInstance().flush()
            webView?.let { view ->
                runCatching { view.stopLoading() }
                runCatching { view.destroy() }
            }
            webView = null
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(LinkTubeAppTheme.surface)) {
        key(webViewGeneration) {
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { viewContext ->
                    WebView(viewContext).apply {
                        setBackgroundColor(android.graphics.Color.WHITE)
                        isVerticalScrollBarEnabled = false
                        isHorizontalScrollBarEnabled = false
                        overScrollMode = View.OVER_SCROLL_NEVER
                        isFocusable = true
                        isFocusableInTouchMode = true
                        settings.javaScriptEnabled = true
                        settings.domStorageEnabled = true
                        settings.databaseEnabled = true
                        settings.loadsImagesAutomatically = true
                        settings.allowFileAccess = false
                        settings.allowContentAccess = platform?.name == "YouTube"
                        settings.javaScriptCanOpenWindowsAutomatically = true
                        settings.mediaPlaybackRequiresUserGesture = false
                        settings.useWideViewPort = true
                        val isYouTubeDesktop = platform?.name == "YouTube"
                        settings.loadWithOverviewMode = isYouTubeDesktop
                        settings.cacheMode = android.webkit.WebSettings.LOAD_DEFAULT
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                            settings.safeBrowsingEnabled = true
                        }

                        val mobileAgent = settings.userAgentString
                            .replace("; wv", "")
                            .replace(" Version/4.0", "")
                        val desktopAgent = mobileAgent
                            .replace(Regex("""\(Linux; Android [^)]+\)"""), "(X11; Linux x86_64)")
                            .replace(" Mobile", "")
                        settings.userAgentString = when (platform?.name) {
                            "YouTube" -> desktopAgent
                            "WhatsApp" -> "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36"
                            else -> mobileAgent
                        }

                        CookieManager.getInstance().setAcceptCookie(true)
                        CookieManager.getInstance().setAcceptThirdPartyCookies(this, true)

                        webChromeClient = object : WebChromeClient() {
                            override fun onShowFileChooser(
                                webView: WebView?,
                                filePathCallback: ValueCallback<Array<Uri>>?,
                                fileChooserParams: WebChromeClient.FileChooserParams?
                            ): Boolean {
                                if (filePathCallback == null) return false

                                // YouTube desktop mode uses an HTML file input for video uploads.
                                // Android WebView does not open the system picker unless this callback is handled.
                                pendingFileChooserCallback.value?.onReceiveValue(null)
                                pendingFileChooserCallback.value = filePathCallback
                                return try {
                                    uploadFilePicker.launch("video/*")
                                    true
                                } catch (error: Exception) {
                                    pendingFileChooserCallback.value?.onReceiveValue(null)
                                    pendingFileChooserCallback.value = null
                                    Toast.makeText(context, "Unable to open the video picker.", Toast.LENGTH_SHORT).show()
                                    true
                                }
                            }

                            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                                webProgress = newProgress.coerceIn(0, 100)
                                if (newProgress >= 100) {
                                    loading = false
                                    loadTimedOut = false
                                    mainHandler.removeCallbacks(loadTimeout)
                                }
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
                                val hostActivity = activity
                                val decor = hostActivity?.window?.decorView as? ViewGroup
                                if (hostActivity == null || decor == null) {
                                    callback.onCustomViewHidden()
                                    return
                                }
                                (view.parent as? ViewGroup)?.removeView(view)
                                wasWindowFullscreen.value =
                                    (hostActivity.window.attributes.flags and WindowManager.LayoutParams.FLAG_FULLSCREEN) != 0
                                hostActivity.window.addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN)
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
                                url: String?,
                                favicon: android.graphics.Bitmap?
                            ) {
                                pageError = false
                                loadTimedOut = false
                                loading = true
                                webProgress = 0
                                mainHandler.removeCallbacks(loadTimeout)
                                mainHandler.postDelayed(loadTimeout, 45_000L)
                            }

                            override fun onPageFinished(view: WebView?, url: String?) {
                                loading = false
                                webProgress = 100
                                loadTimedOut = false
                                mainHandler.removeCallbacks(loadTimeout)
                                CookieManager.getInstance().flush()
                            }

                            override fun shouldOverrideUrlLoading(
                                view: WebView?,
                                request: WebResourceRequest?
                            ): Boolean {
                                val scheme = request?.url?.scheme?.lowercase()
                                return scheme != "https" && scheme != "http"
                            }

                            override fun onReceivedError(
                                view: WebView?,
                                request: WebResourceRequest?,
                                error: android.webkit.WebResourceError?
                            ) {
                                if (request?.isForMainFrame == true) {
                                    loading = false
                                    pageError = true
                                    mainHandler.removeCallbacks(loadTimeout)
                                }
                            }

                            override fun onReceivedHttpError(
                                view: WebView?,
                                request: WebResourceRequest?,
                                errorResponse: android.webkit.WebResourceResponse?
                            ) {
                                if (request?.isForMainFrame == true &&
                                    (errorResponse?.statusCode ?: 200) >= 400
                                ) {
                                    loading = false
                                    pageError = true
                                    mainHandler.removeCallbacks(loadTimeout)
                                }
                            }

                            override fun onRenderProcessGone(
                                view: WebView?,
                                detail: RenderProcessGoneDetail?
                            ): Boolean {
                                mainHandler.removeCallbacks(loadTimeout)
                                view?.let { crashedView ->
                                    runCatching {
                                        (crashedView.parent as? ViewGroup)?.removeView(crashedView)
                                    }
                                    runCatching { crashedView.destroy() }
                                }
                                if (webView === view) {
                                    webView = null
                                    loading = true
                                    pageError = false
                                    loadTimedOut = false
                                    webProgress = 0
                                    webViewGeneration += 1
                                }
                                return true
                            }
                        }

                        webView = this
                        post {
                            if (isAttachedToWindow) {
                                loadUrl(startUrl)
                            } else {
                                addOnAttachStateChangeListener(object : View.OnAttachStateChangeListener {
                                    override fun onViewAttachedToWindow(view: View) {
                                        view.removeOnAttachStateChangeListener(this)
                                        loadUrl(startUrl)
                                    }

                                    override fun onViewDetachedFromWindow(view: View) = Unit
                                })
                            }
                        }
                    }
                },
                update = { view ->
                    if (view.url.isNullOrBlank()) {
                        view.post { if (view.isAttachedToWindow && view.url.isNullOrBlank()) view.loadUrl(startUrl) }
                    }
                }
            )
        }

        // Thin progress line overlays the website and does not reserve any screen space.
        if (loading && online) {
            Box(
                modifier = Modifier.align(Alignment.TopStart).fillMaxWidth()
                    .height(2.dp).background(Color(0xFFE8ECF4))
            ) {
                Box(
                    modifier = Modifier.fillMaxWidth((webProgress.coerceIn(3, 100)) / 100f)
                        .fillMaxSize().background(LinkBlue)
                )
            }
        }

        if (pageError || loadTimedOut || !online) {
            Surface(
                modifier = Modifier.align(Alignment.Center).padding(22.dp),
                shape = RoundedCornerShape(16.dp),
                color = LinkTubeAppTheme.surface,
                shadowElevation = 4.dp
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        when {
                            !online -> "You're offline"
                            loadTimedOut -> "This platform is taking too long"
                            else -> "This page could not load"
                        },
                        color = Ink,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        when {
                            !online -> "Reconnect to the internet and retry."
                            loadTimedOut -> "The website did not finish loading. Check your connection and retry."
                            else -> "The platform could not complete this page. Try again."
                        },
                        color = Muted,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        "Retry",
                        color = LinkBlue,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 10.dp).clickable {
                            pageError = false
                            loadTimedOut = false
                            loading = true
                            webProgress = 0
                            webView?.let { view ->
                                view.stopLoading()
                                view.loadUrl(startUrl)
                            } ?: run { webViewGeneration += 1 }
                            mainHandler.removeCallbacks(loadTimeout)
                            mainHandler.postDelayed(loadTimeout, 45_000L)
                        }
                    )
                }
            }
        }

        // Only a small floating X remains; the website keeps its own layout.
        if (!isFullscreen.value) {
            Surface(
                modifier = Modifier.align(Alignment.TopEnd)
                    .padding(top = 7.dp, end = 8.dp)
                    .size(30.dp)
                    .clickable(onClick = onBack),
                shape = CircleShape,
                color = Color.White.copy(alpha = 0.84f),
                shadowElevation = 2.dp
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Close platform",
                        tint = Color(0xFF202124),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}
internal fun normalizeWebAddress(input: String): String? {
    val raw = input.trim()
    if (raw.isEmpty() || raw.any(Char::isWhitespace)) return null

    val candidate = if (raw.contains("://")) raw else "https://$raw"
    val uri = runCatching { URI(candidate) }.getOrNull() ?: return null
    val scheme = uri.scheme ?: return null

    if (!scheme.equals("https", ignoreCase = true) &&
        !scheme.equals("http", ignoreCase = true)
    ) return null

    if (uri.host.isNullOrBlank() || uri.rawUserInfo != null) return null
    if (uri.port !in -1..65535) return null

    return uri.toASCIIString()
}

private data class LinkTubePassBenefit(
    val value: String,
    val label: String
)

private data class LinkTubePassPriceDisplay(
    val regular: String,
    val introductory: String,
    val period: String,
    val renewal: String,
    val saving: String,
    val discount: String,
    val purchaseLabel: String
)

private data class LinkTubePassPlan(
    val id: String,
    val name: String,
    val role: String,
    val price: String,
    val introductoryPrice: String?,
    val description: String,
    val accent: Color,
    val darkAccent: Color,
    val badgeRes: Int,
    val benefits: List<LinkTubePassBenefit>
)

@Composable
private fun LinkTubePassBadge(
    badgeRes: Int,
    contentDescription: String,
    accent: Color,
    rotation: Float,
    scale: Float,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.size(108.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val radius = size.minDimension * 0.47f
            drawCircle(
                color = accent.copy(alpha = 0.075f),
                radius = radius,
                center = center
            )
            drawArc(
                color = accent.copy(alpha = 0.76f),
                startAngle = rotation,
                sweepAngle = 76f,
                useCenter = false,
                topLeft = Offset(center.x - radius * 0.88f, center.y - radius * 0.88f),
                size = androidx.compose.ui.geometry.Size(radius * 1.76f, radius * 1.76f),
                style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round)
            )
            drawArc(
                color = accent.copy(alpha = 0.28f),
                startAngle = rotation + 174f,
                sweepAngle = 52f,
                useCenter = false,
                topLeft = Offset(center.x - radius * 0.76f, center.y - radius * 0.76f),
                size = androidx.compose.ui.geometry.Size(radius * 1.52f, radius * 1.52f),
                style = Stroke(width = 1.dp.toPx(), cap = StrokeCap.Round)
            )
        }
        Image(
            painter = painterResource(id = badgeRes),
            contentDescription = contentDescription,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .size(88.dp)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }
        )
    }
}

@Composable
private fun LinkTubePassBenefitTile(
    benefit: LinkTubePassBenefit,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = Color.White.copy(alpha = 0.055f),
        shape = RoundedCornerShape(12.dp),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            Color.White.copy(alpha = 0.075f)
        )
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 11.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Text(
                benefit.value,
                color = accent,
                fontSize = 17.sp,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                benefit.label,
                color = Color(0xFFBAC3D0),
                fontSize = 8.sp,
                lineHeight = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.45.sp
            )
        }
    }
}

@Composable
private fun LinkTubePassScreen(
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var billingPeriod by remember { mutableStateOf("monthly") }
    var showFirstPurchaseOffer by remember { mutableStateOf(true) }

    val motion = rememberInfiniteTransition(label = "linktube-pass-storefront")
    val reflectionPosition by motion.animateFloat(
        initialValue = -0.55f,
        targetValue = 1.55f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pass-card-reflection"
    )
    val heroReflectionPosition by motion.animateFloat(
        initialValue = -0.65f,
        targetValue = 1.45f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pass-hero-reflection"
    )
    val offerPulse by motion.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pass-sale-stamp-pulse"
    )

    val plans = remember {
        listOf(
            LinkTubePassPlan(
                id = "creator",
                name = "CREATOR PASS",
                role = "CREATOR MEMBERSHIP",
                price = "₹99",
                introductoryPrice = "₹10",
                description = "Essential tools to publish links, manage your creator activity and track earnings.",
                accent = Color(0xFFE0E6EF),
                darkAccent = Color(0xFF252D39),
                badgeRes = R.drawable.linktube_pass_black,
                benefits = listOf(
                    LinkTubePassBenefit("50 / day", "DOWNLOADS"),
                    LinkTubePassBenefit("15 / day", "VIDEO LINK UPLOADS"),
                    LinkTubePassBenefit("10 / day", "SHOP LINK UPLOADS"),
                    LinkTubePassBenefit("7 days", "ANALYTICS HISTORY"),
                    LinkTubePassBenefit("10", "PREMIUM PROFILE BANNERS")
                )
            ),
            LinkTubePassPlan(
                id = "advanced",
                name = "ADVANCED CREATOR PASS",
                role = "ADVANCED CREATOR MEMBERSHIP",
                price = "₹899",
                introductoryPrice = "₹499",
                description = "More publishing capacity, animated profile options and an ad-free profile-viewing experience.",
                accent = Color(0xFFFFD27A),
                darkAccent = Color(0xFF38280D),
                badgeRes = R.drawable.linktube_pass_golden,
                benefits = listOf(
                    LinkTubePassBenefit("100 / day", "DOWNLOADS"),
                    LinkTubePassBenefit("40 / day", "VIDEO LINK UPLOADS"),
                    LinkTubePassBenefit("20 / day", "SHOP LINK UPLOADS"),
                    LinkTubePassBenefit("30 days", "ANALYTICS HISTORY"),
                    LinkTubePassBenefit("45", "ANIMATED PREMIUM BANNERS"),
                    LinkTubePassBenefit("Included", "ADVANCED CREATOR ANALYTICS")
                )
            ),
            LinkTubePassPlan(
                id = "developer",
                name = "DEVELOPER PASS",
                role = "DEVELOPER MEMBERSHIP",
                price = "₹1,999",
                introductoryPrice = "₹999",
                description = "Developer publishing tools, higher link limits and distribution of your videos to up to 10,000 people per day.",
                accent = Color(0xFFD8B5FF),
                darkAccent = Color(0xFF2D124C),
                badgeRes = R.drawable.linktube_pass_purple,
                benefits = listOf(
                    LinkTubePassBenefit("Unlimited", "DOWNLOADS"),
                    LinkTubePassBenefit("100 / day", "VIDEO LINK UPLOADS"),
                    LinkTubePassBenefit("50 / day", "SHOP LINK UPLOADS"),
                    LinkTubePassBenefit("90 days", "ANALYTICS HISTORY"),
                    LinkTubePassBenefit("500 MB", "APP / GAME FILE LIMIT"),
                    LinkTubePassBenefit("Included", "DEVELOPER CENTER"),
                    LinkTubePassBenefit("Included", "GAME PAGE PUBLISHING")
                )
            )
        )
    }

    fun priceFor(plan: LinkTubePassPlan, yearly: Boolean): LinkTubePassPriceDisplay {
        return when (plan.id) {
            "creator" -> if (yearly) {
                LinkTubePassPriceDisplay(
                    "₹999 / year", "₹99", "/ year",
                    "First-year offer. Then ₹999/year on renewal.",
                    "YOU SAVE ₹900 ON YOUR FIRST YEAR",
                    "90% OFF · FIRST YEAR",
                    "GET CREATOR PASS · ₹99"
                )
            } else {
                LinkTubePassPriceDisplay(
                    "₹99 / month", "₹10", "/ month",
                    "First-purchase offer. Then ₹99/month on renewal.",
                    "YOU SAVE ₹89 ON YOUR FIRST PURCHASE",
                    "90% OFF · FIRST PURCHASE",
                    "GET CREATOR PASS · ₹10"
                )
            }
            "advanced" -> if (yearly) {
                LinkTubePassPriceDisplay(
                    "₹8,999 / year", "₹4,999", "/ year",
                    "First-year offer. Then ₹8,999/year on renewal.",
                    "YOU SAVE ₹4,000 ON YOUR FIRST YEAR",
                    "44% OFF · FIRST YEAR",
                    "GET ADVANCED CREATOR PASS · ₹4,999"
                )
            } else {
                LinkTubePassPriceDisplay(
                    "₹899 / month", "₹499", "/ month",
                    "First-purchase offer. Then ₹899/month on renewal.",
                    "YOU SAVE ₹400 ON YOUR FIRST PURCHASE",
                    "44% OFF · FIRST PURCHASE",
                    "GET ADVANCED CREATOR PASS · ₹499"
                )
            }
            else -> if (yearly) {
                LinkTubePassPriceDisplay(
                    "₹19,999 / year", "₹9,999", "/ year",
                    "First-year offer. Then ₹19,999/year on renewal.",
                    "YOU SAVE ₹10,000 ON YOUR FIRST YEAR",
                    "50% OFF · FIRST YEAR",
                    "GET DEVELOPER PASS · ₹9,999"
                )
            } else {
                LinkTubePassPriceDisplay(
                    "₹1,999 / month", "₹999", "/ month",
                    "First-purchase offer. Then ₹1,999/month on renewal.",
                    "YOU SAVE ₹1,000 ON YOUR FIRST PURCHASE",
                    "50% OFF · FIRST PURCHASE",
                    "GET DEVELOPER PASS · ₹999"
                )
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PageBackground)
    ) {
        Surface(
            color = LinkTubeAppTheme.surface,
            shadowElevation = if (LinkTubeAppTheme.isDark) 0.dp else 2.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.size(40.dp)) {
                    Icon(
                        imageVector = Icons.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = Ink
                    )
                }
                LinkTubeOfficialLogo(
                    modifier = Modifier.width(132.dp).height(46.dp)
                )
                Spacer(modifier = Modifier.weight(1f))
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(13.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(19.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                Color(0xFF07162D),
                                Color(0xFF12305E),
                                Color(0xFF075FEA)
                            )
                        )
                    )
            ) {
                Canvas(modifier = Modifier.matchParentSize()) {
                    val x = size.width * heroReflectionPosition
                    drawRect(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.White.copy(alpha = 0.34f),
                                Color.White.copy(alpha = 0.06f),
                                Color.Transparent
                            ),
                            start = Offset(x, 0f),
                            end = Offset(x + size.width * 0.32f, size.height)
                        )
                    )
                }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Text(
                        "INTRODUCTORY MEMBERSHIP EVENT",
                        color = Color(0xFFC8DCFF),
                        fontSize = 8.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.05.sp
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "UP TO 90% OFF",
                                color = Color.White,
                                fontSize = 31.sp,
                                lineHeight = 36.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = (-1.1).sp
                            )
                            Text(
                                "A special first-purchase price across the LinkTube Pass collection.",
                                color = Color(0xFFDCE8FA),
                                fontSize = 10.sp,
                                lineHeight = 15.sp
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(55.dp)
                                .graphicsLayer {
                                    scaleX = offerPulse
                                    scaleY = offerPulse
                                }
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(
                                        listOf(Color(0xFFFFF0C2), Color(0xFFD99D31))
                                    )
                                )
                                .border(2.dp, Color(0xFFFFE8A2), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("SALE", color = Color(0xFF543500), fontSize = 13.sp, fontWeight = FontWeight.Black)
                                Text("OFFER", color = Color(0xFF543500), fontSize = 6.sp, fontWeight = FontWeight.ExtraBold)
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                        Surface(color = Color.White.copy(alpha = 0.12f), shape = RoundedCornerShape(6.dp)) {
                            Text(
                                "FIRST PURCHASE ONLY",
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                color = Color.White,
                                fontSize = 7.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                        Surface(color = Color.White.copy(alpha = 0.12f), shape = RoundedCornerShape(6.dp)) {
                            Text(
                                "MONTHLY & YEARLY",
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                color = Color.White,
                                fontSize = 7.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    "Choose your membership",
                    color = Ink,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    "Compare the benefits before selecting your Pass.",
                    color = Muted,
                    fontSize = 10.sp
                )
                Text(
                    "Free account: 10 downloads per day across memes, videos and Shorts. Daily limits reset at midnight IST.",
                    color = Muted,
                    fontSize = 9.sp,
                    lineHeight = 13.sp
                )
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = LinkTubeAppTheme.surfaceElevated,
                shape = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, LinkTubeAppTheme.outline)
            ) {
                Row(
                    modifier = Modifier.padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    listOf("monthly" to "MONTHLY BILLING", "yearly" to "YEARLY BILLING").forEach { option ->
                        val active = billingPeriod == option.first
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .height(40.dp)
                                .clickable { billingPeriod = option.first },
                            color = if (active) Color(0xFF112D58) else Color.Transparent,
                            shape = RoundedCornerShape(9.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    if (option.first == "yearly") "YEARLY BILLING · SAVE MORE" else option.second,
                                    color = if (active) Color.White else Muted,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    if (billingPeriod == "yearly") "Yearly membership offers" else "Monthly membership offers",
                    modifier = Modifier.weight(1f),
                    color = Ink,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    "3 PLANS",
                    color = Muted,
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.7.sp
                )
            }

            plans.forEach { item ->
                val cardShape = RoundedCornerShape(19.dp)
                val isPopular = item.id == "advanced"
                val isYearly = billingPeriod == "yearly"
                val pricing = priceFor(item, isYearly)
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = LinkTubeAppTheme.surfaceElevated,
                    shape = cardShape,
                    border = androidx.compose.foundation.BorderStroke(
                        if (isPopular) 1.7.dp else 1.dp,
                        if (isPopular) Color(0xFFD8A947) else LinkTubeAppTheme.outline
                    ),
                    shadowElevation = if (!LinkTubeAppTheme.isDark) 3.dp else 0.dp
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(cardShape)
                    ) {
                        Canvas(modifier = Modifier.matchParentSize()) {
                            val x = size.width * reflectionPosition
                            drawRect(
                                brush = Brush.linearGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        Color.White.copy(alpha = 0.25f),
                                        Color.White.copy(alpha = 0.07f),
                                        Color.Transparent
                                    ),
                                    start = Offset(x, -size.height * 0.04f),
                                    end = Offset(x + size.width * 0.34f, size.height * 1.04f)
                                )
                            )
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(13.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (isPopular) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(7.dp))
                                        .background(
                                            Brush.horizontalGradient(
                                                listOf(
                                                    Color(0xFF32240D),
                                                    Color(0xFF79551C),
                                                    Color(0xFF3A2A10)
                                                )
                                            )
                                        )
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        "ADVANCED MEMBERSHIP",
                                        modifier = Modifier.weight(1f),
                                        color = Color(0xFFFFE4A2),
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        letterSpacing = 0.75.sp
                                    )
                                    Text(
                                        "MOST POPULAR",
                                        color = Color.White,
                                        fontSize = 7.sp,
                                        fontWeight = FontWeight.Black
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                // The source badge artwork is displayed as-is: no crop, recolor, rotation or scaling animation.
                                Image(
                                    painter = painterResource(id = item.badgeRes),
                                    contentDescription = item.name + " badge",
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.size(82.dp)
                                )
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        item.name.split(" ").joinToString(" ") {
                                            it.lowercase().replaceFirstChar { ch -> ch.uppercase() }
                                        },
                                        color = Ink,
                                        fontSize = if (isPopular) 14.sp else 15.sp,
                                        lineHeight = 18.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        maxLines = 2
                                    )
                                    Text(
                                        item.role,
                                        color = Muted,
                                        fontSize = 7.sp,
                                        lineHeight = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 0.55.sp
                                    )
                                    Surface(
                                        color = Color(0xFFE21135),
                                        shape = RoundedCornerShape(5.dp)
                                    ) {
                                        Text(
                                            pricing.discount,
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 5.dp),
                                            color = Color.White,
                                            fontSize = 8.sp,
                                            fontWeight = FontWeight.Black
                                        )
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 91.dp),
                                verticalAlignment = Alignment.Bottom,
                                horizontalArrangement = Arrangement.spacedBy(7.dp)
                            ) {
                                Text(
                                    pricing.regular,
                                    color = Muted,
                                    fontSize = 10.sp,
                                    textDecoration = TextDecoration.LineThrough
                                )
                                Text(
                                    pricing.introductory,
                                    color = Ink,
                                    fontSize = 26.sp,
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = (-0.8).sp
                                )
                                Text(
                                    pricing.period,
                                    modifier = Modifier.padding(bottom = 3.dp),
                                    color = Muted,
                                    fontSize = 9.sp
                                )
                            }
                            Column(
                                modifier = Modifier.padding(start = 91.dp),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Text(pricing.renewal, color = Muted, fontSize = 8.sp, lineHeight = 12.sp)
                                Text(
                                    pricing.saving,
                                    color = Color(0xFF087B54),
                                    fontSize = 7.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 0.2.sp
                                )
                            }

                            Surface(
                                color = Color(0xFFEAF7F0),
                                shape = RoundedCornerShape(9.dp),
                                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFC8EAD8))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFF0BA46B))
                                    )
                                    Text(
                                        "MONETIZATION DASHBOARD",
                                        modifier = Modifier.weight(1f),
                                        color = Color(0xFF116343),
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Black,
                                        letterSpacing = 0.4.sp
                                    )
                                    Text(
                                        "ACTIVE ✓",
                                        color = Color(0xFF0A8758),
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Black
                                    )
                                }
                            }

                            Text(
                                "MEMBERSHIP BENEFITS",
                                color = Muted,
                                fontSize = 8.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.85.sp
                            )

                            item.benefits.chunked(2).forEach { pair ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                                ) {
                                    pair.forEach { benefit ->
                                        Surface(
                                            modifier = Modifier.weight(1f),
                                            color = LinkTubeAppTheme.surface,
                                            shape = RoundedCornerShape(9.dp),
                                            border = androidx.compose.foundation.BorderStroke(1.dp, LinkTubeAppTheme.outline)
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 9.dp),
                                                verticalArrangement = Arrangement.spacedBy(3.dp)
                                            ) {
                                                Text(
                                                    benefit.value,
                                                    color = item.accent.let { if (LinkTubeAppTheme.isDark) it else LinkBlue },
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    benefit.label,
                                                    color = Muted,
                                                    fontSize = 7.sp,
                                                    lineHeight = 10.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }
                                    if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                                }
                            }

                            if (item.id == "developer") {
                                Surface(
                                    color = Color(0xFFF1EAFE),
                                    shape = RoundedCornerShape(9.dp)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(10.dp),
                                        verticalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        Text(
                                            "UP TO 10,000 PEOPLE / DAY",
                                            color = Color(0xFF7434BD),
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Black
                                        )
                                        Text(
                                            "LinkTube shares your video with up to 10,000 people per day. Views and impressions are measured on your video; this is not a guaranteed impression count.",
                                            color = Color(0xFF5E4C77),
                                            fontSize = 8.sp,
                                            lineHeight = 12.sp
                                        )
                                    }
                                }
                            }

                            Surface(
                                color = if (item.id == "creator") Color(0xFFFFF5E9) else Color(0xFFEAF7F0),
                                shape = RoundedCornerShape(9.dp),
                                border = androidx.compose.foundation.BorderStroke(
                                    1.dp,
                                    if (item.id == "creator") Color(0xFFF0DFC6) else Color(0xFFC8EAD8)
                                )
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        if (item.id == "creator") "◉" else "✓",
                                        color = if (item.id == "creator") Color(0xFF9A611E) else Color(0xFF08764C),
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Black
                                    )
                                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            if (item.id == "creator") {
                                                "AD-SUPPORTED SUBSCRIBED-PROFILE VIEWS"
                                            } else {
                                                "AD-FREE SUBSCRIBED-PROFILE VIEWS"
                                            },
                                            color = if (item.id == "creator") Color(0xFF8A581D) else Color(0xFF096341),
                                            fontSize = 8.sp,
                                            fontWeight = FontWeight.Black
                                        )
                                        Text(
                                            if (item.id == "creator") {
                                                "An interstitial ad may appear when you open the profile of a creator you subscribe to."
                                            } else {
                                                "No interstitial ad when you open the profile of a creator you subscribe to."
                                            },
                                            color = Muted,
                                            fontSize = 8.sp,
                                            lineHeight = 11.sp
                                        )
                                    }
                                }
                            }

                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(45.dp)
                                    .clickable {
                                        Toast.makeText(
                                            context,
                                            "Google Play purchase will be connected after subscription products are configured.",
                                            Toast.LENGTH_LONG
                                        ).show()
                                    },
                                color = if (isPopular) Color(0xFFB88328) else LinkBlue,
                                shape = RoundedCornerShape(11.dp),
                                shadowElevation = if (LinkTubeAppTheme.isDark) 0.dp else 3.dp
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        pricing.purchaseLabel,
                                        color = if (isPopular) Color(0xFF201603) else Color.White,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Black,
                                        letterSpacing = 0.25.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Surface(
                color = LinkTubeAppTheme.surface,
                shape = RoundedCornerShape(11.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, LinkTubeAppTheme.outline)
            ) {
                Text(
                    "Introductory pricing applies to eligible first-time subscribers for the displayed period. The regular monthly or yearly price applies on renewal. Final eligibility, billing period and renewal date will be confirmed by Google Play before payment.",
                    modifier = Modifier.padding(12.dp),
                    color = Muted,
                    fontSize = 8.sp,
                    lineHeight = 12.sp
                )
            }

            Text(
                "LINKTUBE  •  MEMBERSHIP COLLECTION",
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                color = Muted,
                fontSize = 8.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.7.sp,
                textAlign = TextAlign.Center
            )
        }
    }

    if (showFirstPurchaseOffer) {
        Dialog(onDismissRequest = { showFirstPurchaseOffer = false }) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = LinkTubeAppTheme.surfaceElevated,
                shape = RoundedCornerShape(22.dp),
                shadowElevation = 14.dp
            ) {
                Box {
                    Canvas(modifier = Modifier.matchParentSize()) {
                        val x = size.width * heroReflectionPosition
                        drawRect(
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    Color.White.copy(alpha = 0.45f),
                                    Color.Transparent
                                ),
                                start = Offset(x, 0f),
                                end = Offset(x + size.width * 0.35f, size.height)
                            )
                        )
                    }
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            Text(
                                "×",
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable { showFirstPurchaseOffer = false }
                                    .padding(horizontal = 7.dp, vertical = 2.dp),
                                color = Muted,
                                fontSize = 20.sp
                            )
                        }
                        Text(
                            "LINKTUBE FIRST-PURCHASE EVENT",
                            color = LinkBlue,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.05.sp
                        )
                        Text(
                            "UP TO 90% OFF",
                            color = Color(0xFFE50920),
                            fontSize = 34.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = (-0.9).sp
                        )
                        Text(
                            "A special offer for your first Pass",
                            color = Ink,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            "Choose Creator, Advanced Creator or Developer membership and compare the benefits included in each plan.",
                            color = Muted,
                            fontSize = 10.sp,
                            lineHeight = 15.sp,
                            textAlign = TextAlign.Center
                        )
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(43.dp)
                                .clickable { showFirstPurchaseOffer = false },
                            color = LinkBlue,
                            shape = RoundedCornerShape(11.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    "EXPLORE MEMBERSHIPS",
                                    color = Color.White,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 0.55.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
