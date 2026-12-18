package com.zgene.linktube

import android.content.Context
import android.content.ContextWrapper
import android.net.Uri
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import java.net.URI
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.rememberDrawerState
import kotlinx.coroutines.launch
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.Icon
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.History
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
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.border
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.layout.ContentScale
import androidx.compose.foundation.Image
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.material3.ExperimentalMaterial3Api
import com.zgene.linktube.ui.theme.LinktubeTheme
import kotlinx.coroutines.delay

private val LinkRed = Color(0xFFED102B)
private val LinkBlue = Color(0xFF075CE5)
private val PageBackground = Color(0xFFF7F8FC)
private val Ink = Color(0xFF111827)
private val Muted = Color(0xFF687386)

private data class LinkTubePlatform(
    val name: String,
    val symbol: String,
    val color: Color,
    val url: String
)

private val platforms = listOf(
    LinkTubePlatform("YouTube", "▶", Color(0xFFFF0033), "https://www.youtube.com"),
    LinkTubePlatform("Instagram", "◎", Color(0xFFC13584), "https://www.instagram.com"),
    LinkTubePlatform("Facebook", "f", Color(0xFF1877F2), "https://www.facebook.com"),
    LinkTubePlatform("TikTok", "♪", Color(0xFF111111), "https://www.tiktok.com"),
    LinkTubePlatform("X", "X", Color(0xFF111111), "https://x.com"),
    LinkTubePlatform("Reddit", "●", Color(0xFFFF4500), "https://www.reddit.com"),
    LinkTubePlatform("Twitch", "▣", Color(0xFF9146FF), "https://www.twitch.tv"),
    LinkTubePlatform("Vimeo", "v", Color(0xFF1AB7EA), "https://vimeo.com"),
    LinkTubePlatform("Discord", "◉", Color(0xFF5865F2), "https://discord.com"),
    LinkTubePlatform("WhatsApp", "☎", Color(0xFF25D366), "https://web.whatsapp.com"),
    LinkTubePlatform("Telegram", "➤", Color(0xFF229ED9), "https://web.telegram.org"),
    LinkTubePlatform("LinkedIn", "in", Color(0xFF0A66C2), "https://www.linkedin.com"),
    LinkTubePlatform("Moj", "M", Color(0xFF222222), "https://mojapp.in"),
    LinkTubePlatform("Josh", "J", Color(0xFFFF6A00), "https://myjosh.in")
)

private fun buildPlatformVideoSearchUrl(platform: LinkTubePlatform, title: String): String {
    val query = Uri.encode(title)
    return when (platform.name.lowercase()) {
        "youtube" -> "https://www.youtube.com/results?search_query=$query"
        "instagram" -> "https://www.instagram.com/explore/search/keyword/?q=$query"
        "facebook" -> "https://www.facebook.com/search/videos/?q=$query"
        "tiktok" -> "https://www.tiktok.com/search?q=$query"
        "twitch" -> "https://www.twitch.tv/search?term=$query"
        else -> platform.url
    }
}

private data class DemoVideo(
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
    // Votes are stored from 1-star through 5-star. The most-voted rating is shown on cards.
    val ratingVotes: List<Int>,
    // Demo assignments mirror the creator's connected-platform list.
    val connectedPlatforms: List<String>,
    val mediaUrl: String? = null
) {
    val topRating: Int?
        get() {
            val highestVoteCount = ratingVotes.maxOrNull() ?: 0
            return if (highestVoteCount <= 0) null
            else ratingVotes.indexOfLast { it == highestVoteCount } + 1
        }
}

private val demoVideos = listOf(
    DemoVideo(
        99, "Blender Foundation", PlaybackDemo.SAMPLE_VIDEO_TITLE,
        "Direct MP4 sample", "Tap to play", "All", "LinkTube Demo", "09:56", false,
        Color(0xFF172C56), Color(0xFF287CEB), R.drawable.home_featured,
        R.drawable.short_creator, emptyList(), listOf("YouTube"),
        mediaUrl = PlaybackDemo.SAMPLE_VIDEO_URL
    ),
    DemoVideo(1, "LinkTube Creators", "Welcome to LinkTube — discover more in one place", "24K views", "1 hour ago", "All", "YouTube", "12:45", false, Color(0xFF172C56), Color(0xFF287CEB), R.drawable.home_featured, R.drawable.linktube_mark, listOf(1, 2, 5, 18, 86), listOf("YouTube", "Instagram", "TikTok")),
    DemoVideo(2, "GameVerse", "The biggest gaming moments you should not miss", "18K views", "3 hours ago", "Gaming", "Instagram", "18:20", false, Color(0xFF421B67), Color(0xFFD13A62), R.drawable.short_gaming, R.drawable.short_gaming, listOf(6, 12, 68, 24, 8), listOf("YouTube", "Instagram", "Facebook", "TikTok")),
    DemoVideo(3, "Music Studio", "Live music and performances from around the world", "8.6K watching", "Live now", "Live", "Twitch", "LIVE", true, Color(0xFF6C235A), Color(0xFFEA625D), R.drawable.short_creator, R.drawable.short_creator, listOf(1, 3, 14, 42, 18), listOf("YouTube", "Twitch", "Instagram")),
    DemoVideo(4, "Pet World", "Cute pets and funny animal moments", "5.2K views", "Yesterday", "Animals", "Facebook", "09:16", false, Color(0xFF11625A), Color(0xFF54AA99), R.drawable.short_kitten, R.drawable.short_kitten, listOf(0, 5, 18, 61, 16), listOf("YouTube", "Facebook", "Instagram")),
    DemoVideo(5, "Tech Daily", "The technology stories everyone is talking about", "32K views", "2 days ago", "Technology", "YouTube", "14:08", false, Color(0xFF123C70), Color(0xFF17A7C8), R.drawable.thumbnail_tech, R.drawable.home_featured, listOf(1, 6, 20, 36, 30), listOf("YouTube", "X", "LinkedIn"))
)

private data class DemoShort(
    val id: Int,
    val creator: String,
    val title: String,
    val views: String,
    val age: String,
    val thumbnail: Int,
    val ratingVotes: List<Int>,
    val mediaUrl: String? = null
) {
    val topRating: Int?
        get() {
            val highestVoteCount = ratingVotes.maxOrNull() ?: 0
            return if (highestVoteCount <= 0) null
            else ratingVotes.indexOfLast { it == highestVoteCount } + 1
        }
}

private val demoShorts = listOf(
    DemoShort(
        99, "LinkTube Test Media", PlaybackDemo.SAMPLE_REEL_TITLE,
        "10-second MP4", "Tap to play", R.drawable.short_creator, emptyList(),
        mediaUrl = PlaybackDemo.SAMPLE_REEL_URL
    ),
    DemoShort(1, "LinkTube Creators", "Creator moments", "64K views", "1 day ago", R.drawable.short_creator, listOf(0, 2, 7, 21, 54)),
    DemoShort(2, "GameVerse", "Gaming highlights", "32K views", "5 hours ago", R.drawable.short_gaming, listOf(3, 12, 48, 18, 6)),
    DemoShort(3, "Music Studio", "Daily discoveries", "28K views", "2 days ago", R.drawable.short_kitten, listOf(1, 5, 17, 43, 22))
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LinktubeTheme {
                LinkTubeRoot()
            }
        }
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
    val context = LocalContext.current
    val online = rememberInternetAvailable()
    var activeTab by remember { mutableStateOf("Home") }
    var selectedCategory by remember { mutableStateOf("All") }
    var searchQuery by remember { mutableStateOf("") }
    var platformPanelOpen by remember { mutableStateOf(false) }
    var showIntro by remember { mutableStateOf(true) }
    var showNativeTestShort by remember { mutableStateOf(false) }
    var browserPlatform by remember { mutableStateOf<LinkTubePlatform?>(null) }
    var browserStartUrl by remember { mutableStateOf("https://www.google.com") }
    var browserReturnTab by remember { mutableStateOf("Home") }
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val openPlatform: (LinkTubePlatform) -> Unit = { platform ->
        browserReturnTab = activeTab
        browserPlatform = platform
        browserStartUrl = platform.url
    }
    val launchMediaPlayer: (String, String) -> Unit = { title, mediaUrl ->
        if (PlaybackDemo.isHttpMediaUrl(mediaUrl)) {
            context.startActivity(
                android.content.Intent(context, VideoPlayerActivity::class.java).apply {
                    putExtra(PlaybackDemo.EXTRA_MEDIA_URL, mediaUrl)
                    putExtra(PlaybackDemo.EXTRA_TITLE, title)
                }
            )
        }
    }
    val openDemoVideo: (String, String, String?) -> Unit = { source, title, mediaUrl ->
        if (!mediaUrl.isNullOrBlank() && PlaybackDemo.isHttpMediaUrl(mediaUrl)) {
            launchMediaPlayer(title, mediaUrl)
        } else {
            val platform = platforms.firstOrNull { it.name.equals(source, ignoreCase = true) } ?: platforms.first()
            browserReturnTab = activeTab
            browserPlatform = platform
            browserStartUrl = buildPlatformVideoSearchUrl(platform, title)
        }
    }

    LaunchedEffect(Unit) {
        // Keep the intro visible until the vector logo formation has completed.
        delay(3000)
        showIntro = false
    }

    BackHandler(enabled = activeTab == "Search" || showNativeTestShort || platformPanelOpen || browserPlatform != null || activeTab == "Open Web" || activeTab == "Profile" || activeTab == "Features") {
        when {
            showNativeTestShort -> showNativeTestShort = false
            platformPanelOpen -> platformPanelOpen = false
            browserPlatform != null -> {
                browserPlatform = null
                activeTab = browserReturnTab
            }
            activeTab == "Search" -> activeTab = "Home"
            activeTab == "Features" -> activeTab = "Profile"
            activeTab == "Profile" -> activeTab = "Home"
            activeTab == "Open Web" -> activeTab = "Home"
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        AnimatedVisibility(
            visible = !showIntro,
            modifier = Modifier.fillMaxSize(),
            enter = fadeIn(tween(180))
        ) {
        ModalNavigationDrawer(
            drawerState = drawerState,
            scrimColor = Color(0xA61B2C67),
            gesturesEnabled = browserPlatform == null && activeTab != "Open Web",
            drawerContent = {
                ModalDrawerSheet(
                    modifier = Modifier.width(LocalConfiguration.current.screenWidthDp.dp * (2f / 3f)),
                    drawerContainerColor = Color.White
                ) {
                    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 12.dp, vertical = 18.dp)) {
                        Image(
                            painter = painterResource(R.drawable.linktube_wordmark),
                            contentDescription = "LinkTube",
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 12.dp).height(48.dp),
                            contentScale = ContentScale.Fit
                        )
                        Text("YOUR SPACE TO WATCH & EXPLORE", color = Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp, modifier = Modifier.padding(start = 8.dp, bottom = 14.dp))
                        listOf("Home", "Trending", "Shorts", "Subscriptions", "History", "Your Videos", "Watch Later", "Liked Videos", "Downloads", "Music", "Gaming", "Movies", "Sports", "Education", "Technology", "Reviews", "More", "Profile", "Features", "Platforms", "YouTube Player", "Video Playback Test", "Reel Playback Test", "Settings").forEach { destination ->
                            NavigationDrawerItem(
                                label = { Text(destination, fontWeight = if (activeTab == destination) FontWeight.Bold else FontWeight.Medium) },
                                selected = activeTab == destination,
                                onClick = {
                                    if (destination == "Platforms") {
                                        browserStartUrl = "https://www.google.com"
                                        activeTab = "Open Web"
                                    } else if (destination == "YouTube Player") {
                                        context.startActivity(
                                            android.content.Intent(context, YouTubePlayerActivity::class.java)
                                        )
                                    } else if (destination == "Video Playback Test") {
                                        launchMediaPlayer(
                                            PlaybackDemo.SAMPLE_VIDEO_TITLE,
                                            PlaybackDemo.SAMPLE_VIDEO_URL
                                        )
                                    } else if (destination == "Reel Playback Test") {
                                        launchMediaPlayer(
                                            PlaybackDemo.SAMPLE_REEL_TITLE,
                                            PlaybackDemo.SAMPLE_REEL_URL
                                        )
                                    } else {
                                        activeTab = destination
                                    }
                                    platformPanelOpen = false
                                    scope.launch { drawerState.close() }
                                },
                                modifier = Modifier.padding(vertical = 2.dp),
                                icon = {
                                    val destinationIcon = when (destination) {
                                        "Home" -> Icons.Filled.Home
                                        "Trending" -> Icons.Filled.TrendingUp
                                        "Shorts" -> Icons.Filled.PlayArrow
                                        "Subscriptions" -> Icons.Filled.Subscriptions
                                        "History" -> Icons.Filled.History
                                        "Your Videos" -> Icons.Filled.VideoLibrary
                                        "Watch Later" -> Icons.Filled.AccessTime
                                        "Liked Videos" -> Icons.Filled.ThumbUp
                                        "Downloads" -> Icons.Filled.Download
                                        "Music" -> Icons.Filled.MusicNote
                                        "Gaming" -> Icons.Filled.SportsEsports
                                        "Movies" -> Icons.Filled.Movie
                                        "Sports" -> Icons.Filled.EmojiEvents
                                        "Education" -> Icons.Filled.School
                                        "Technology" -> Icons.Filled.Computer
                                        "Reviews" -> Icons.Filled.Star
                                        "Profile" -> Icons.Filled.AccountCircle
                                        "Features" -> Icons.Filled.Explore
                                        "Platforms" -> Icons.Filled.Apps
                                        "YouTube Player" -> Icons.Filled.PlayArrow
                                        "Video Playback Test" -> Icons.Filled.PlayArrow
                                        "Reel Playback Test" -> Icons.Filled.PlayArrow
                                        "Settings" -> Icons.Filled.Settings
                                        else -> Icons.Filled.MoreVert
                                    }
                                    Icon(
                                        imageVector = destinationIcon,
                                        contentDescription = destination,
                                        tint = if (activeTab == destination) LinkRed else LinkBlue,
                                        modifier = Modifier.size(21.dp)
                                    )
                                }
                            )
                        }
                    }
                }
            }
        ) {
        Scaffold(
            containerColor = PageBackground,
            bottomBar = {
                if (browserPlatform == null && activeTab != "Open Web" && activeTab != "Features" && activeTab != "Search") {
                    LinkTubeNavigation(
                        selected = activeTab,
                        onSelected = { activeTab = it; platformPanelOpen = false }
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
                if (activeTab == "Profile") {
                    LinkTubeCreatorProfileScreen(
                        onBack = { activeTab = "Home" },
                        onFeatures = { activeTab = "Features" },
                        onOpenVideo = {
                            browserReturnTab = activeTab
                            browserPlatform = platforms.first()
                            browserStartUrl = platforms.first().url
                        }
                    )
                } else if (activeTab == "Features") {
                    LinkTubeFeaturesReferenceScreen(
                        onBack = { activeTab = "Profile" },
                        onJoin = { activeTab = "Home" }
                    )
                } else if (activeTab == "Search") {
                    LinkTubeSearchScreen(
                        query = searchQuery,
                        onQueryChange = { searchQuery = it },
                        videos = demoVideos,
                        onBack = { activeTab = "Home" },
                        onPlatformClick = openPlatform,
                        onVideoClick = { video -> openDemoVideo(video.source, video.title, video.mediaUrl) }
                    )
                } else {
                    Column(
                        modifier = Modifier.fillMaxSize()
                    ) {
                        LinkTubeHeader(
                            onSearch = { activeTab = "Search"; platformPanelOpen = false },
                            onNotifications = { activeTab = "Notifications" },
                            onProfile = { activeTab = "Profile" },
                            onMenu = { scope.launch { if (drawerState.isClosed) drawerState.open() else drawerState.close() } }
                        )
    
                        if (!online) {
                            OfflineNotice()
                        }

    
                        when (activeTab) {
                            "Home" -> {
                                LinkTubeCategories(
                                    selected = selectedCategory,
                                    onSelect = { selectedCategory = it }
                                )
                                val visible = demoVideos.filter { video ->
                                    selectedCategory == "All" ||
                                        video.category == selectedCategory ||
                                        (selectedCategory == "Trending" && video.views.contains("K"))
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
                                            LinkTubeVideoCard(
                                                video = visible.first(),
                                                onPlatformClick = openPlatform,
                                                onVideoClick = { selected -> openDemoVideo(selected.source, selected.title, selected.mediaUrl) }
                                            )
                                        }
                                    }
                                    item {
                                        ShortsStrip(
                                            onSeeAll = { activeTab = "Shorts" },
                                            onShortClick = { short -> openDemoVideo("YouTube", short.title, short.mediaUrl) }
                                        )
                                    }
                                    items(visible.drop(1), key = { it.id }) { video ->
                                        LinkTubeVideoCard(
                                            video = video,
                                            onPlatformClick = openPlatform,
                                            onVideoClick = { selected -> openDemoVideo(selected.source, selected.title, selected.mediaUrl) }
                                        )
                                    }
                                    if (visible.isEmpty()) {
                                        item {
                                            Text(
                                                "No matching videos. Try another search.",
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
                            "Shorts" -> ShortsPage(onShortClick = { short -> openDemoVideo("YouTube", short.title, short.mediaUrl) })
                            "Create" -> SectionPage("Create", "Share a video link or upload your own content.")
                            "Subscriptions" -> SectionPage("Subscriptions", "Videos and updates from creators you follow.")
                            "Library" -> SectionPage("Library", "History, saved videos and your playlists.")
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

                // Floating platform launcher stays above bottom navigation on the Home experience.
                if (browserPlatform == null && activeTab != "Open Web" && activeTab != "Features" && activeTab != "Search") {
                    Box(modifier = Modifier.fillMaxSize()) {
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(end = 14.dp, bottom = 14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            AnimatedVisibility(
                                visible = platformPanelOpen,
                                enter = slideInVertically(
                                    initialOffsetY = { it },
                                    animationSpec = tween(260)
                                ) + fadeIn(tween(220)) + scaleIn(initialScale = 0.94f),
                                exit = slideOutVertically(
                                    targetOffsetY = { it },
                                    animationSpec = tween(200)
                                ) + fadeOut(tween(160)) + scaleOut(targetScale = 0.96f)
                            ) {
                                PlatformPanel(
                                    onPlatform = { platform ->
                                        platformPanelOpen = false
                                        openPlatform(platform)
                                    },
                                    onOpenWeb = {
                                        platformPanelOpen = false
                                        browserPlatform = null
                                        browserStartUrl = "https://www.google.com"
                                        activeTab = "Open Web"
                                    }
                                )
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Surface(
                                modifier = Modifier
                                    .size(58.dp)
                                    .clickable { platformPanelOpen = !platformPanelOpen },
                                shape = CircleShape,
                                color = Color.Transparent,
                                shadowElevation = 12.dp
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(Brush.linearGradient(listOf(LinkRed, LinkBlue))),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Apps,
                                        contentDescription = "Show all platforms",
                                        tint = Color.White,
                                        modifier = Modifier.size(27.dp)
                                    )
                                }
                            }
                            Text(
                                text = "Platforms",
                                color = Ink,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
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

        if (showNativeTestShort) {
            NativeShortReelScreen(onClose = { showNativeTestShort = false })
        }
    }
}

@Composable
private fun LinkTubeIntro() {
    var taglineVisible by remember { mutableStateOf(false) }
    val redLinkProgress = remember { Animatable(0f) }
    val whiteLinkProgress = remember { Animatable(0f) }
    val playProgress = remember { Animatable(0f) }

    val backgroundTransition = rememberInfiniteTransition(label = "linkTubeBrandBackground")
    val backgroundMotion by backgroundTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "redBlueGradientMotion"
    )

    LaunchedEffect(Unit) {
        delay(120)
        redLinkProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 720, easing = FastOutSlowInEasing)
        )
        whiteLinkProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 720, easing = FastOutSlowInEasing)
        )
        playProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 380, easing = FastOutSlowInEasing)
        )
        taglineVisible = true
    }

    // These paths redraw the existing LinkTube chain/play mark with native Canvas vectors.
    // No bitmap, drawable, GIF, or other image asset is used for the animated mark.
    val redChainPath = remember {
        Path().apply {
            moveTo(224f, 156f)
            cubicTo(239f, 170f, 241f, 190f, 229f, 207f)
            cubicTo(221f, 219f, 203f, 231f, 184f, 243f)
            lineTo(142f, 268f)
            cubicTo(118f, 283f, 94f, 281f, 76f, 265f)
            cubicTo(59f, 250f, 59f, 226f, 76f, 208f)
            cubicTo(82f, 202f, 91f, 196f, 102f, 190f)
            lineTo(161f, 154f)
            cubicTo(183f, 141f, 207f, 142f, 224f, 156f)
            close()
        }
    }
    val whiteChainPath = remember {
        Path().apply {
            moveTo(211f, 119f)
            cubicTo(235f, 102f, 260f, 100f, 282f, 110f)
            cubicTo(305f, 120f, 320f, 139f, 316f, 159f)
            cubicTo(313f, 175f, 297f, 188f, 278f, 201f)
            lineTo(235f, 229f)
            cubicTo(213f, 244f, 191f, 239f, 173f, 221f)
            cubicTo(158f, 207f, 148f, 195f, 148f, 187f)
            cubicTo(150f, 177f, 160f, 169f, 173f, 160f)
            cubicTo(188f, 148f, 199f, 132f, 211f, 119f)
            close()
        }
    }
    val playShellPath = remember {
        Path().apply {
            moveTo(88f, 61f)
            cubicTo(78f, 56f, 70f, 64f, 70f, 76f)
            lineTo(70f, 171f)
            cubicTo(70f, 185f, 82f, 193f, 95f, 186f)
            lineTo(257f, 99f)
            cubicTo(274f, 90f, 275f, 75f, 260f, 67f)
            close()
        }
    }
    val playCorePath = remember {
        Path().apply {
            moveTo(151f, 132f)
            cubicTo(147f, 130f, 144f, 134f, 144f, 140f)
            lineTo(144f, 193f)
            cubicTo(144f, 199f, 149f, 202f, 154f, 199f)
            lineTo(216f, 168f)
            cubicTo(222f, 165f, 222f, 160f, 216f, 157f)
            close()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.linearGradient(listOf(LinkRed, Color(0xFF8B35C8), LinkBlue))),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    translationX = (backgroundMotion - 0.5f) * 150.dp.toPx()
                    translationY = (0.5f - backgroundMotion) * 70.dp.toPx()
                }
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            LinkBlue.copy(alpha = 0.38f),
                            LinkRed.copy(alpha = 0.22f),
                            LinkBlue.copy(alpha = 0.42f)
                        )
                    )
                )
        )

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Canvas(modifier = Modifier.size(176.dp)) {
                val sx = size.width / 384f
                val sy = size.height / 384f
                withTransform({
                    scale(scaleX = sx, scaleY = sy, pivot = Offset.Zero)
                }) {
                    if (redLinkProgress.value > 0f) {
                        val redDash = PathEffect.dashPathEffect(
                            floatArrayOf(620f * redLinkProgress.value.coerceAtLeast(0.002f), 1240f),
                            0f
                        )
                        drawPath(
                            path = redChainPath,
                            brush = Brush.linearGradient(
                                colors = listOf(Color(0xFFFF3048), Color(0xFFED102B)),
                                start = Offset(48f, 170f),
                                end = Offset(270f, 282f)
                            ),
                            style = Stroke(
                                width = 30f,
                                cap = StrokeCap.Round,
                                join = StrokeJoin.Round,
                                pathEffect = redDash
                            )
                        )
                    }

                    if (whiteLinkProgress.value > 0f) {
                        val whiteDash = PathEffect.dashPathEffect(
                            floatArrayOf(620f * whiteLinkProgress.value.coerceAtLeast(0.002f), 1240f),
                            0f
                        )
                        drawPath(
                            path = whiteChainPath,
                            brush = Brush.linearGradient(
                                colors = listOf(Color.White, Color(0xFFEAF5FF), Color(0xFF62B8FF)),
                                start = Offset(170f, 95f),
                                end = Offset(310f, 250f)
                            ),
                            style = Stroke(
                                width = 27f,
                                cap = StrokeCap.Round,
                                join = StrokeJoin.Round,
                                pathEffect = whiteDash
                            )
                        )
                    }

                    if (playProgress.value > 0f) {
                        drawPath(
                            path = playShellPath,
                            color = Color.White,
                            alpha = playProgress.value
                        )
                        drawPath(
                            path = playCorePath,
                            color = LinkRed,
                            alpha = playProgress.value
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(13.dp))
            AnimatedVisibility(
                visible = taglineVisible,
                enter = fadeIn(tween(420)) + slideInVertically(initialOffsetY = { it / 3 })
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Link", color = Color.White, fontSize = 34.sp, fontWeight = FontWeight.Black, fontStyle = FontStyle.Italic)
                    Text("Tube", color = Color.White, fontSize = 34.sp, fontWeight = FontWeight.Black, fontStyle = FontStyle.Italic)
                }
            }
            Spacer(modifier = Modifier.height(13.dp))
            AnimatedVisibility(
                visible = taglineVisible,
                enter = fadeIn(tween(520)) + slideInVertically(initialOffsetY = { it / 3 })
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
    onMenu: () -> Unit
) {
    Surface(color = Color.White, shadowElevation = 2.dp) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 9.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onMenu, modifier = Modifier.size(38.dp)) {
                Icon(Icons.Filled.MoreVert, contentDescription = "Open left navigation", tint = Ink, modifier = Modifier.size(27.dp))
            }
            Image(
                painter = painterResource(R.drawable.linktube_wordmark),
                contentDescription = "LinkTube",
                modifier = Modifier.width(158.dp).height(42.dp),
                contentScale = ContentScale.Fit
            )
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

@Composable
private fun HeaderAction(icon: ImageVector, description: String, onClick: () -> Unit) {
    IconButton(onClick = onClick) {
        Icon(imageVector = icon, contentDescription = description, tint = Ink)
    }
}


@Composable
private fun LinkTubeCategories(selected: String, onSelect: (String) -> Unit) {
    val categories = listOf("All", "Gaming", "Music", "Live", "Action", "Education", "Animals", "Technology")
    LazyRow(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 11.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(categories) { category ->
            val active = selected == category
            Box(
                modifier = Modifier
                    .height(36.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        if (active) Brush.horizontalGradient(listOf(LinkRed, LinkBlue))
                        else Brush.horizontalGradient(listOf(Color(0xFFF0F2F7), Color(0xFFEAEDF4)))
                    )
                    .clickable { onSelect(category) }
                    .padding(horizontal = 15.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = category,
                    color = if (active) Color.White else Ink,
                    fontWeight = if (active) FontWeight.ExtraBold else FontWeight.Bold,
                    fontSize = 12.sp
                )
            }
        }
    }
}

@Composable
private fun ShortsStrip(onSeeAll: () -> Unit, onShortClick: (DemoShort) -> Unit) {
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
            items(demoShorts, key = { it.id }) { short ->
                ShortsCard(short = short, modifier = Modifier.width(118.dp), onClick = { onShortClick(short) })
            }
        }
    }
}

@Composable
private fun ShortsCard(
    short: DemoShort,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(modifier = modifier.clickable(onClick = onClick)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(9f / 16f)
                .clip(RoundedCornerShape(13.dp))
                .background(Color.Black)
        ) {
            Image(
                painter = painterResource(short.thumbnail),
                contentDescription = short.title,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.06f),
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.62f)
                            )
                        )
                    )
            )
            Icon(
                Icons.Filled.PlayArrow,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.align(Alignment.Center).size(30.dp)
            )
            Surface(
                modifier = Modifier.align(Alignment.BottomStart).padding(7.dp),
                shape = RoundedCornerShape(5.dp),
                color = Color.Black.copy(alpha = 0.74f)
            ) {
                Text(
                    short.views,
                    color = Color.White,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            short.title,
            color = Ink,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            short.creator,
            color = Muted,
            fontSize = 10.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            "${short.age} • ${short.views}",
            color = Muted,
            fontSize = 9.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        RatingStars(rating = short.topRating, fontSize = 13)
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
private fun LinkTubeVideoCard(
    video: DemoVideo,
    onPlatformClick: (LinkTubePlatform) -> Unit,
    onVideoClick: (DemoVideo) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column {
            // Real local artwork fills the full 16:9 thumbnail area.
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .clip(RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp))
                    .background(Color.Black)
                    .clickable { onVideoClick(video) }
            ) {
                Image(
                    painter = painterResource(video.thumbnail),
                    contentDescription = "${video.title} thumbnail",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Black.copy(alpha = 0.08f),
                                    Color.Transparent,
                                    Color.Black.copy(alpha = 0.36f)
                                )
                            )
                        )
                )
                Surface(
                    modifier = Modifier.align(Alignment.Center).size(48.dp),
                    shape = CircleShape,
                    color = Color.Black.copy(alpha = 0.38f)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Filled.PlayArrow,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }
                Column(
                    modifier = Modifier.align(Alignment.TopStart).padding(9.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(5.dp),
                        color = Color.Black.copy(alpha = 0.62f)
                    ) {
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
                        Surface(
                            shape = RoundedCornerShape(5.dp),
                            color = LinkRed
                        ) {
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
                        video.duration,
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 12.dp, end = 12.dp, top = 11.dp, bottom = 7.dp),
                verticalAlignment = Alignment.Top
            ) {
                Image(
                    painter = painterResource(video.avatar),
                    contentDescription = "${video.creator} avatar",
                    modifier = Modifier
                        .size(43.dp)
                        .clip(CircleShape)
                        .border(1.dp, Color(0xFFE6EAF1), CircleShape),
                    contentScale = ContentScale.Crop
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        video.title,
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
                            Icon(
                                Icons.Filled.Verified,
                                contentDescription = "Verified creator",
                                tint = LinkBlue,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                    Text(
                        "${video.views}  •  ${video.age}",
                        color = Muted,
                        fontSize = 10.sp,
                        maxLines = 1
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 65.dp, end = 12.dp, bottom = 11.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RatingStars(rating = video.topRating, fontSize = 14)
                Spacer(modifier = Modifier.width(12.dp))
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    video.connectedPlatforms.mapNotNull { name ->
                        platforms.firstOrNull { it.name.equals(name, ignoreCase = true) }
                    }.forEach { platform ->
                        CompactPlatformLink(
                            platform = platform,
                            onClick = { onPlatformClick(platform) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CompactPlatformLink(
    platform: LinkTubePlatform,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(25.dp)
            .clip(CircleShape)
            .background(platform.color)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            platform.symbol,
            color = Color.White,
            fontSize = if (platform.symbol.length > 1) 9.sp else 12.sp,
            fontWeight = FontWeight.ExtraBold
        )
    }
}

@Composable
private fun LinkTubeSearchScreen(
    query: String,
    onQueryChange: (String) -> Unit,
    videos: List<DemoVideo>,
    onBack: () -> Unit,
    onPlatformClick: (LinkTubePlatform) -> Unit,
    onVideoClick: (DemoVideo) -> Unit
) {
    val normalizedQuery = query.trim()
    val queryTerms = normalizedQuery.split(Regex("\\s+")).filter { it.isNotBlank() }
    val results = if (queryTerms.isEmpty()) {
        emptyList()
    } else {
        videos.filter { video ->
            val searchableFields = listOf(
                video.title,
                video.creator,
                video.category,
                video.source
            ) + video.connectedPlatforms
            queryTerms.all { term ->
                searchableFields.any { field -> field.contains(term, ignoreCase = true) }
            }
        }
    }
    val keyboardController = LocalSoftwareKeyboardController.current

    Column(
        modifier = Modifier.fillMaxSize().background(PageBackground)
    ) {
        Surface(color = Color.White, shadowElevation = 2.dp) {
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
                    placeholder = { Text("Search videos, creators, platforms", fontSize = 13.sp) },
                    leadingIcon = {
                        Icon(Icons.Filled.Search, contentDescription = null, tint = Muted)
                    },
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
            Box(
                modifier = Modifier.fillMaxSize().padding(26.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Filled.Search,
                        contentDescription = null,
                        tint = LinkBlue,
                        modifier = Modifier.size(42.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Search LinkTube", color = Ink, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                    Spacer(modifier = Modifier.height(5.dp))
                    Text(
                        "Find videos, creators and connected platforms.",
                        color = Muted,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else if (results.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize().padding(26.dp),
                contentAlignment = Alignment.Center
            ) {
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
                        Text(
                            "${results.size} result(s)",
                            color = Ink,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "Results for \"$normalizedQuery\"",
                            color = Muted,
                            fontSize = 10.sp
                        )
                    }
                }
                items(results, key = { it.id }) { video ->
                    LinkTubeVideoCard(
                        video = video,
                        onPlatformClick = onPlatformClick,
                        onVideoClick = onVideoClick
                    )
                }
            }
        }
    }
}

@Composable
private fun PlatformPanel(
    onPlatform: (LinkTubePlatform) -> Unit,
    onOpenWeb: () -> Unit
) {
    Surface(
        modifier = Modifier.width(266.dp),
        shape = RoundedCornerShape(22.dp),
        color = Color.White,
        shadowElevation = 14.dp
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("◎", color = LinkBlue, fontSize = 22.sp)
                Spacer(modifier = Modifier.width(7.dp))
                Text("Platforms", color = Ink, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
                Spacer(modifier = Modifier.weight(1f))
                Text("Swipe / tap to open", color = Muted, fontSize = 9.sp)
            }
            Spacer(modifier = Modifier.height(10.dp))
            platforms.chunked(4).forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    rowItems.forEach { platform ->
                        PlatformShortcut(platform = platform, onClick = { onPlatform(platform) })
                    }
                    repeat(4 - rowItems.size) { Spacer(modifier = Modifier.width(55.dp)) }
                }
                Spacer(modifier = Modifier.height(10.dp))
            }
            Button(
                onClick = onOpenWeb,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = LinkBlue),
                contentPadding = PaddingValues(vertical = 9.dp)
            ) {
                Text("◎   Open Web", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun PlatformShortcut(platform: LinkTubePlatform, onClick: () -> Unit) {
    Column(
        modifier = Modifier.width(55.dp).clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            modifier = Modifier.size(38.dp),
            shape = CircleShape,
            color = platform.color
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    platform.symbol,
                    color = Color.White,
                    fontSize = if (platform.symbol.length > 1) 13.sp else 19.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(platform.name, color = Ink, fontSize = 9.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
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
            Triple("Library", Icons.Filled.VideoLibrary, "Library")
        }
    )
    NavigationBar(containerColor = Color.White, tonalElevation = 5.dp, windowInsets = WindowInsets.navigationBars) {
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
                    indicatorColor = Color(0xFFEAF0FF),
                    unselectedIconColor = Muted,
                    unselectedTextColor = Muted
                )
            )
        }
    }
}


@Composable
private fun ShortsPage(onShortClick: (DemoShort) -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().background(PageBackground)
    ) {
        Column(modifier = Modifier.fillMaxWidth().background(Color.White).padding(horizontal = 16.dp, vertical = 14.dp)) {
            Text("Shorts", color = Ink, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
            Text("Short videos from LinkTube creators.", color = Muted, fontSize = 12.sp)
        }
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            items(demoShorts.chunked(2)) { rowShorts ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    rowShorts.forEach { short ->
                        ShortsCard(
                            short = short,
                            modifier = Modifier.weight(1f),
                            onClick = { onShortClick(short) }
                        )
                    }
                    if (rowShorts.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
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

private tailrec fun Context.findBrowserActivity(): ComponentActivity? = when (this) {
    is ComponentActivity -> this
    is ContextWrapper -> baseContext.findBrowserActivity()
    else -> null
}

private class LinkTubeBrowserChromeClient(
    private val activity: ComponentActivity,
    private val onFullscreenChanged: (Boolean) -> Unit
) : WebChromeClient() {
    private var fullscreenView: View? = null
    private var fullscreenCallback: WebChromeClient.CustomViewCallback? = null

    val isFullscreen: Boolean get() = fullscreenView != null

    override fun onShowCustomView(view: View, callback: WebChromeClient.CustomViewCallback) {
        if (fullscreenView != null) {
            callback.onCustomViewHidden()
            return
        }
        val root = activity.findViewById<FrameLayout>(android.R.id.content)
        fullscreenView = view
        fullscreenCallback = callback
        view.setBackgroundColor(android.graphics.Color.BLACK)
        root.addView(view, FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        ))
        WindowInsetsControllerCompat(activity.window, activity.window.decorView).apply {
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            hide(WindowInsetsCompat.Type.systemBars())
        }
        onFullscreenChanged(true)
    }

    override fun onHideCustomView() = exitFullscreen()

    fun exitFullscreen() {
        val view = fullscreenView ?: return
        runCatching { activity.findViewById<FrameLayout>(android.R.id.content).removeView(view) }
        fullscreenView = null
        runCatching { fullscreenCallback?.onCustomViewHidden() }
        fullscreenCallback = null
        runCatching {
            WindowInsetsControllerCompat(activity.window, activity.window.decorView)
                .show(WindowInsetsCompat.Type.systemBars())
        }
        onFullscreenChanged(false)
    }
}

@Composable
private fun LinkTubeBrowser(
    platform: LinkTubePlatform?,
    startUrl: String,
    online: Boolean,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val hostActivity = remember(context) { context.findBrowserActivity() }
    var address by remember(startUrl) { mutableStateOf(startUrl) }
    var webView by remember { mutableStateOf<WebView?>(null) }
    var loading by remember { mutableStateOf(true) }
    var pageError by remember { mutableStateOf(false) }
    var isFullscreen by remember { mutableStateOf(false) }
    val chromeClient = remember(hostActivity) {
        hostActivity?.let { activity -> LinkTubeBrowserChromeClient(activity) { isFullscreen = it } }
    }

    BackHandler(enabled = true) {
        when {
            chromeClient?.isFullscreen == true -> chromeClient.exitFullscreen()
            webView?.canGoBack() == true -> webView?.goBack()
            else -> onBack()
        }
    }

    DisposableEffect(webView, chromeClient) {
        onDispose {
            chromeClient?.exitFullscreen()
            CookieManager.getInstance().flush()
            webView?.let { view ->
                runCatching { view.stopLoading() }
                runCatching { view.loadUrl("about:blank") }
                runCatching { view.removeAllViews() }
                runCatching { view.destroy() }
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(Color.White)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) { Text("‹", color = Ink, fontSize = 30.sp) }
            Column(modifier = Modifier.weight(1f)) {
                Text(platform?.name ?: "Open Web", color = Ink, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Text("In-app browser", color = Muted, fontSize = 10.sp)
            }
            Text(
                "●",
                color = if (online) Color(0xFF16A34A) else LinkRed,
                fontSize = 12.sp,
                modifier = Modifier.padding(horizontal = 12.dp)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = address,
                onValueChange = { address = it },
                modifier = Modifier.weight(1f),
                singleLine = true,
                placeholder = { Text("Enter website or video URL") },
                shape = RoundedCornerShape(12.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Button(
                onClick = {
                    val normalized = normalizeWebAddress(address)
                    if (normalized != null) {
                        address = normalized
                        pageError = false
                        webView?.loadUrl(normalized)
                    } else {
                        pageError = true
                    }
                },
                shape = RoundedCornerShape(11.dp),
                contentPadding = PaddingValues(horizontal = 13.dp, vertical = 12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = LinkBlue)
            ) { Text("Go") }
        }

        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 13.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Text("‹ Back", color = LinkBlue, fontSize = 12.sp, modifier = Modifier.clickable { webView?.goBack() })
            Text("Forward ›", color = LinkBlue, fontSize = 12.sp, modifier = Modifier.clickable { webView?.goForward() })
            Text("↻ Reload", color = LinkBlue, fontSize = 12.sp, modifier = Modifier.clickable { webView?.reload() })
            Text("⌂ Home", color = LinkBlue, fontSize = 12.sp, modifier = Modifier.clickable { webView?.loadUrl(startUrl) })
        }

        if (!online) {
            OfflineNotice(onRetry = { webView?.reload() })
        }

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { viewContext ->
                    WebView(viewContext).apply {
                        setLayerType(View.LAYER_TYPE_HARDWARE, null)
                        isFocusable = true
                        isFocusableInTouchMode = true
                        settings.javaScriptEnabled = true
                        settings.domStorageEnabled = true
                        settings.loadsImagesAutomatically = true
                        settings.mediaPlaybackRequiresUserGesture = false
                        settings.allowFileAccess = false
                        settings.allowContentAccess = false
                        settings.javaScriptCanOpenWindowsAutomatically = false
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                            settings.safeBrowsingEnabled = true
                        }
                        CookieManager.getInstance().setAcceptCookie(true)
                        CookieManager.getInstance().setAcceptThirdPartyCookies(this, true)
                        webChromeClient = chromeClient ?: WebChromeClient()
                        webViewClient = object : WebViewClient() {
                            override fun onPageStarted(view: WebView?, url: String?, favicon: android.graphics.Bitmap?) {
                                loading = true
                                pageError = false
                                if (!url.isNullOrBlank()) address = url
                            }

                            override fun onPageFinished(view: WebView?, url: String?) {
                                loading = false
                                if (!url.isNullOrBlank()) address = url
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
                                }
                            }

                            override fun onRenderProcessGone(
                                view: WebView?,
                                detail: android.webkit.RenderProcessGoneDetail?
                            ): Boolean {
                                loading = false
                                pageError = true
                                return true
                            }
                        }
                        webView = this
                        loadUrl(startUrl)
                    }
                }
            )

            if (loading && online) {
                Surface(
                    modifier = Modifier.align(Alignment.TopCenter).padding(10.dp),
                    shape = RoundedCornerShape(20.dp),
                    color = Color(0xFFEAF0FF)
                ) {
                    Text("Loading page…", color = LinkBlue, fontSize = 11.sp, modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp))
                }
            }

            if (pageError || !online) {
                Surface(
                    modifier = Modifier.align(Alignment.Center).padding(22.dp),
                    shape = RoundedCornerShape(16.dp),
                    color = Color.White,
                    shadowElevation = 4.dp
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(if (online) "This page could not load" else "You're offline", color = Ink, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            if (online) "Try another link or refresh the page." else "Reconnect to the internet and tap Reload.",
                            color = Muted,
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center
                        )
                        Text("Reload", color = LinkBlue, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 10.dp).clickable { webView?.reload() })
                    }
                }
            }
        }

        Surface(color = Color(0xFFF4F6FA)) {
            Text(
                "Platform login sessions may persist through website cookies. LinkTube does not save platform passwords. Some services require their official browser or app for sign-in.",
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                color = Muted,
                fontSize = 9.sp,
                textAlign = TextAlign.Center
            )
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

@Preview(showBackground = true)
@Composable
private fun LinkTubeHomePreview() {
    LinktubeTheme {
        LinkTubeRoot()
    }
}
