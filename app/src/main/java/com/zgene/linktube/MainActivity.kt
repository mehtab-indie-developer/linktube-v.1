package com.zgene.linktube

import android.content.Context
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
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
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
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.rememberDrawerState
import kotlinx.coroutines.launch
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.layout.ContentScale
import androidx.compose.foundation.Image
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.material3.ExperimentalMaterial3Api
import com.zgene.linktube.ui.theme.LinktubeTheme
import kotlinx.coroutines.delay
import coil.ImageLoader
import coil.decode.SvgDecoder
import coil.compose.AsyncImage
import org.json.JSONArray
import org.json.JSONObject
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Language

private val LinkRed = Color(0xFFED102B)
private val LinkBlue = Color(0xFF075CE5)
private val PageBackground = Color(0xFFF7F8FC)
private val Ink = Color(0xFF111827)
private val Muted = Color(0xFF687386)

private data class LinkTubePlatform(
    val name: String,
    val color: Color,
    val url: String,
    val iconUrl: String
)

private val platforms = listOf(
    LinkTubePlatform("YouTube", Color(0xFFFF0033), "https://m.youtube.com", "https://cdn.simpleicons.org/youtube/FF0033"),
    LinkTubePlatform("Instagram", Color(0xFFE4405F), "https://www.instagram.com", "https://cdn.simpleicons.org/instagram/E4405F"),
    LinkTubePlatform("Facebook", Color(0xFF0866FF), "https://m.facebook.com", "https://cdn.simpleicons.org/facebook/0866FF"),
    LinkTubePlatform("TikTok", Color(0xFF111111), "https://www.tiktok.com", "https://cdn.simpleicons.org/tiktok/111111"),
    LinkTubePlatform("X", Color(0xFF111111), "https://x.com", "https://cdn.simpleicons.org/x/111111"),
    LinkTubePlatform("Reddit", Color(0xFFFF4500), "https://www.reddit.com", "https://cdn.simpleicons.org/reddit/FF4500"),
    LinkTubePlatform("Twitch", Color(0xFF9146FF), "https://m.twitch.tv", "https://cdn.simpleicons.org/twitch/9146FF"),
    LinkTubePlatform("Vimeo", Color(0xFF1AB7EA), "https://vimeo.com", "https://cdn.simpleicons.org/vimeo/1AB7EA"),
    LinkTubePlatform("Discord", Color(0xFF5865F2), "https://discord.com/app", "https://cdn.simpleicons.org/discord/5865F2"),
    LinkTubePlatform("WhatsApp", Color(0xFF25D366), "https://web.whatsapp.com", "https://cdn.simpleicons.org/whatsapp/25D366"),
    LinkTubePlatform("Telegram", Color(0xFF26A5E4), "https://web.telegram.org/k/", "https://cdn.simpleicons.org/telegram/26A5E4"),
    LinkTubePlatform("LinkedIn", Color(0xFF0A66C2), "https://www.linkedin.com", "https://cdn.simpleicons.org/linkedin/0A66C2"),
    LinkTubePlatform("Moj", Color(0xFFFFC21C), "https://mojapp.in", "https://play-lh.googleusercontent.com/LAroFz9Kjl8wHNTUqbkoeuec6klY7D3TvbEQpzO0UioaDuoNXIBEZcRSC90hQ-ZVE2xsWY6lXMQPYSQK1kamHJg=w240-h480"),
    LinkTubePlatform("Josh", Color(0xFF111111), "https://myjosh.in/", "https://play-lh.googleusercontent.com/bwv3t-90pl8B0-sgrlle2ntdBT-jaWh5Pwwe_zwNof8k8qT6DHq2AWUI3sQq8zm_Hmt6kE0GC0uQC-kxIa46DA=w240-h480")
)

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
    val second: Color
)

private val demoVideos = listOf(
    DemoVideo(1, "LinkTube Creators", "Welcome to LinkTube — discover more in one place", "24K views", "1 hour ago", "All", "YouTube", "12:45", false, Color(0xFF172C56), Color(0xFF287CEB)),
    DemoVideo(2, "GameVerse", "The biggest gaming moments you should not miss", "18K views", "3 hours ago", "Gaming", "Instagram", "18:20", false, Color(0xFF421B67), Color(0xFFD13A62)),
    DemoVideo(3, "Music Studio", "Live music and performances from around the world", "8.6K watching", "Live now", "Live", "Twitch", "LIVE", true, Color(0xFF6C235A), Color(0xFFEA625D)),
    DemoVideo(4, "Learn With Us", "Five useful things to learn today", "5.2K views", "Yesterday", "Education", "Facebook", "09:16", false, Color(0xFF11625A), Color(0xFF54AA99)),
    DemoVideo(5, "Tech Daily", "The technology stories everyone is talking about", "32K views", "2 days ago", "Technology", "YouTube", "14:08", false, Color(0xFF123C70), Color(0xFF17A7C8))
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
    val online = rememberInternetAvailable()
    val context = LocalContext.current
    val platformPrefs = remember {
        context.getSharedPreferences("linktube_custom_platforms", Context.MODE_PRIVATE)
    }
    val customPlatforms = remember {
        mutableStateListOf<LinkTubePlatform>().apply {
            val saved = runCatching {
                JSONArray(platformPrefs.getString("items", "[]") ?: "[]")
            }.getOrElse { JSONArray() }
            for (index in 0 until saved.length()) {
                val item = saved.optJSONObject(index) ?: continue
                val name = item.optString("name").trim()
                val url = normalizeWebAddress(item.optString("url"))
                val icon = item.optString("iconUrl").takeIf { it.isNotBlank() && it != "null" } ?: ""
                if (name.isNotBlank() && url != null) {
                    add(LinkTubePlatform(name, Color(0xFF64748B), url, icon))
                }
            }
        }
    }
    var activeTab by remember { mutableStateOf("Home") }
    var selectedCategory by remember { mutableStateOf("All") }
    var searchVisible by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var platformPanelOpen by remember { mutableStateOf(false) }
    var showIntro by remember { mutableStateOf(true) }
    var showNativeTestShort by remember { mutableStateOf(false) }
    var browserPlatform by remember { mutableStateOf<LinkTubePlatform?>(null) }
    var browserStartUrl by remember { mutableStateOf("https://www.google.com") }
    val likedIds = remember { mutableStateListOf<Int>() }
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        // Keep the intro visible until the vector logo formation has completed.
        delay(3000)
        showIntro = false
    }

    BackHandler(enabled = showNativeTestShort || platformPanelOpen || browserPlatform != null || activeTab == "Open Web" || activeTab == "Profile" || activeTab == "Features" || activeTab == "Create") {
        when {
            showNativeTestShort -> showNativeTestShort = false
            platformPanelOpen -> platformPanelOpen = false
            browserPlatform != null -> {
                browserPlatform = null
                activeTab = "Home"
            }
            activeTab == "Features" -> activeTab = "Profile"
            activeTab == "Profile" -> activeTab = "Home"
            activeTab == "Open Web" -> activeTab = "Home"
            activeTab == "Create" -> activeTab = "Home"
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
            gesturesEnabled = browserPlatform == null && activeTab != "Open Web" && activeTab != "Create",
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
                        listOf("Home", "Trending", "Shorts", "Subscriptions", "History", "Your Videos", "Watch Later", "Liked Videos", "Downloads", "Music", "Gaming", "Movies", "Sports", "Education", "Technology", "Reviews", "More", "Profile", "Features", "Platforms", "Settings").forEach { destination ->
                            NavigationDrawerItem(
                                label = { Text(destination, fontWeight = if (activeTab == destination) FontWeight.Bold else FontWeight.Medium) },
                                selected = activeTab == destination,
                                onClick = {
                                    if (destination == "Platforms") {
                                        browserStartUrl = "https://www.google.com"
                                        activeTab = "Open Web"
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
                if (browserPlatform == null && activeTab != "Open Web" && activeTab != "Features" && activeTab != "Create") {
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
                            activeTab = "Home"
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
                            browserPlatform = platforms.first()
                            browserStartUrl = platforms.first().url
                        }
                    )
                } else if (activeTab == "Features") {
                    LinkTubeFeaturesReferenceScreen(
                        onBack = { activeTab = "Profile" },
                        onJoin = { activeTab = "Home" }
                    )
                } else if (activeTab == "Create") {
                    LinkTubeCreateScreen(
                        online = online,
                        onBack = { activeTab = "Home" }
                    )
                } else {
                    Column(
                        modifier = Modifier.fillMaxSize()
                    ) {
                        LinkTubeHeader(
                            onSearch = { searchVisible = !searchVisible },
                            onNotifications = { activeTab = "Notifications" },
                            onProfile = { activeTab = "Profile" },
                            onMenu = { scope.launch { if (drawerState.isClosed) drawerState.open() else drawerState.close() } }
                        )
    
                        if (!online) {
                            OfflineNotice()
                        }
    
                        if (searchVisible) {
                            OutlinedTextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 8.dp),
                                singleLine = true,
                                placeholder = { Text("Search videos, creators and platforms") },
                                shape = RoundedCornerShape(14.dp)
                            )
                        }
    
                        when (activeTab) {
                            "Home" -> {
                                LinkTubeCategories(
                                    selected = selectedCategory,
                                    onSelect = { selectedCategory = it }
                                )
                                val visible = demoVideos.filter { video ->
                                    (selectedCategory == "All" ||
                                        video.category == selectedCategory ||
                                        (selectedCategory == "Trending" && video.views.contains("K"))) &&
                                        (searchQuery.isBlank() ||
                                            video.title.contains(searchQuery, true) ||
                                            video.creator.contains(searchQuery, true) ||
                                            video.source.contains(searchQuery, true))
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
                                    item { NativeVideoLinkTestPost() }
                                    if (visible.isNotEmpty()) {
                                        item {
                                            FeaturedVideoCard(
                                                video = visible.first(),
                                                liked = visible.first().id in likedIds,
                                                onLike = {
                                                    val id = visible.first().id
                                                    if (id in likedIds) likedIds.remove(id) else likedIds.add(id)
                                                },
                                                onSource = {
                                                    val platform = platforms.firstOrNull { it.name.equals(visible.first().source, true) }
                                                        ?: platforms.first()
                                                    browserPlatform = platform
                                                    browserStartUrl = platform.url
                                                }
                                            )
                                        }
                                    }
                                    item { ShortsStrip(onTestShortClick = { showNativeTestShort = true }) }
                                    items(visible.drop(1), key = { it.id }) { video ->
                                        LinkTubeVideoCard(
                                            video = video,
                                            liked = video.id in likedIds,
                                            onLike = {
                                                if (video.id in likedIds) likedIds.remove(video.id)
                                                else likedIds.add(video.id)
                                            },
                                            onSource = {
                                                val platform = platforms.firstOrNull {
                                                    it.name.equals(video.source, true)
                                                } ?: platforms.first()
                                                browserPlatform = platform
                                                browserStartUrl = platform.url
                                            }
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
                            "Shorts" -> ShortsPage(onTestShortClick = { showNativeTestShort = true })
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
                if (browserPlatform == null && activeTab != "Open Web" && activeTab != "Features" && activeTab != "Create") {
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
                                    platforms = platforms + customPlatforms,
                                    onPlatform = { platform ->
                                        platformPanelOpen = false
                                        browserPlatform = platform
                                        browserStartUrl = platform.url
                                    },
                                    onAddPlatform = { name, url, iconUrl ->
                                        val normalizedUrl = normalizeWebAddress(url)
                                        if (name.isNotBlank() && normalizedUrl != null) {
                                            customPlatforms.add(
                                                LinkTubePlatform(
                                                    name.trim(),
                                                    Color(0xFF64748B),
                                                    normalizedUrl,
                                                    iconUrl ?: ""
                                                )
                                            )
                                            val saved = JSONArray()
                                            customPlatforms.forEach { item ->
                                                saved.put(
                                                    JSONObject()
                                                        .put("name", item.name)
                                                        .put("url", item.url)
                                                        .put("iconUrl", item.iconUrl)
                                                )
                                            }
                                            platformPrefs.edit().putString("items", saved.toString()).apply()
                                        }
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
    val categories = listOf("All", "Gaming", "Music", "Live", "Action", "Education", "Technology")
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
                    .height(44.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        if (active) Brush.horizontalGradient(listOf(LinkRed, LinkBlue))
                        else Brush.horizontalGradient(listOf(Color(0xFFF0F2F7), Color(0xFFEAEDF4)))
                    )
                    .clickable { onSelect(category) }
                    .padding(horizontal = 19.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = category,
                    color = if (active) Color.White else Ink,
                    fontWeight = if (active) FontWeight.ExtraBold else FontWeight.Bold,
                    fontSize = 14.sp
                )
            }
        }
    }
}

@Composable
private fun FeaturedVideoCard(
    video: DemoVideo,
    liked: Boolean,
    onLike: () -> Unit,
    onSource: () -> Unit
) {
    var disliked by remember { mutableStateOf(false) }
    var saved by remember { mutableStateOf(false) }
    var downloaded by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(190.dp)
                .clip(RoundedCornerShape(18.dp))
                .clickable(onClick = onSource)
        ) {
            Image(
                painter = painterResource(R.drawable.home_featured),
                contentDescription = "Featured LinkTube video",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            if (video.live) {
                Surface(
                    modifier = Modifier.align(Alignment.TopStart).padding(10.dp),
                    shape = RoundedCornerShape(5.dp),
                    color = LinkRed
                ) {
                    Text(
                        "▶ LIVE",
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                    )
                }
            }
            Surface(
                modifier = Modifier.align(Alignment.BottomEnd).padding(9.dp),
                shape = RoundedCornerShape(5.dp),
                color = Color.Black.copy(alpha = 0.82f)
            ) {
                Text(
                    video.duration,
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(LinkRed, LinkBlue))),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(R.drawable.linktube_logo),
                    contentDescription = "LinkTube creator logo",
                    modifier = Modifier.size(31.dp),
                    contentScale = ContentScale.Fit
                )
            }
            Spacer(modifier = Modifier.width(9.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        video.title,
                        color = Ink,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (video.creator == "LinkTube Creators") {
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(Icons.Filled.Verified, contentDescription = "Verified", tint = LinkBlue, modifier = Modifier.size(16.dp))
                    }
                }
                Text(
                    "${video.creator}  •  ${video.views}  •  ${video.age}",
                    color = Muted,
                    fontSize = 11.sp
                )
            }
            Icon(Icons.Filled.MoreVert, contentDescription = "More options", tint = Ink, modifier = Modifier.size(22.dp))
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Surface(
                modifier = Modifier.weight(1.25f).height(44.dp).clickable { onLike() },
                shape = RoundedCornerShape(22.dp),
                color = LinkRed
            ) {
                Box(
                    modifier = Modifier.background(Brush.horizontalGradient(listOf(LinkRed, LinkBlue))),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.ThumbUp, contentDescription = "Like", tint = Color.White, modifier = Modifier.size(17.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (liked) "245K+" else "245K", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
            ActionPill(Icons.Filled.ThumbDown, "Dislike", disliked) { disliked = !disliked }
            ActionPill(Icons.Filled.Share, "Share") { }
            ActionPill(Icons.Filled.Download, "Download", downloaded) { downloaded = !downloaded }
            ActionPill(Icons.Filled.BookmarkBorder, "Save", saved) { saved = !saved }
        }
    }
}

@Composable
private fun ActionPill(icon: ImageVector, label: String, selected: Boolean = false, onClick: () -> Unit) {
    Surface(
        modifier = Modifier.size(42.dp).clickable(onClick = onClick),
        shape = CircleShape,
        color = if (selected) Color(0xFFE4EDFF) else Color(0xFFF0F1F5)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (selected) LinkBlue else Ink,
                modifier = Modifier.size(19.dp)
            )
        }
    }
}

@Composable
private fun ShortsStrip(onTestShortClick: () -> Unit = {}) {
    val shorts = listOf(
        Triple(R.drawable.short_creator, "Creator moments", "64M views"),
        Triple(R.drawable.short_gaming, "Gaming highlights", "32M views"),
        Triple(R.drawable.short_kitten, "Cute discoveries", "28M views")
    )
    Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("▶", color = LinkRed, fontSize = 19.sp, fontWeight = FontWeight.Black)
            Spacer(modifier = Modifier.width(7.dp))
            Text("Shorts", color = Ink, fontSize = 20.sp, fontWeight = FontWeight.Black)
            Spacer(modifier = Modifier.weight(1f))
            Text("See all  →", color = LinkBlue, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
        }
        LazyRow(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            item {
                Column(
                    modifier = Modifier.width(108.dp).clickable(onClick = onTestShortClick),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(182.dp)
                            .clip(RoundedCornerShape(15.dp))
                    ) {
                        Image(
                            painter = painterResource(R.drawable.short_creator),
                            contentDescription = "LinkTube test reel thumbnail",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                        Box(
                            modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.20f))
                        )
                        Surface(
                            modifier = Modifier.align(Alignment.TopStart).padding(7.dp),
                            shape = RoundedCornerShape(5.dp),
                            color = LinkRed
                        ) {
                            Text(
                                "TEST",
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
                                color = Color.White,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                        Surface(
                            modifier = Modifier.align(Alignment.Center),
                            shape = CircleShape,
                            color = Color.White.copy(alpha = 0.94f)
                        ) {
                            Icon(
                                Icons.Filled.PlayArrow,
                                contentDescription = "Play LinkTube test reel",
                                tint = LinkRed,
                                modifier = Modifier.padding(8.dp).size(25.dp)
                            )
                        }
                        Text(
                            "00:10",
                            modifier = Modifier.align(Alignment.BottomEnd).padding(7.dp),
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        "LinkTube test reel",
                        color = Ink,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2
                    )
                }
            }
            items(shorts) { short ->
                Column(
                    modifier = Modifier.width(108.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(182.dp)
                            .clip(RoundedCornerShape(15.dp))
                    ) {
                        Image(
                            painter = painterResource(short.first),
                            contentDescription = short.second,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                        Icon(
                            Icons.Filled.PlayArrow,
                            contentDescription = "Play short",
                            tint = Color.White,
                            modifier = Modifier.align(Alignment.Center).size(32.dp)
                        )
                        Text(
                            short.third,
                            modifier = Modifier.align(Alignment.BottomStart).padding(7.dp),
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(short.second, color = Ink, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 2)
                }
            }
        }
    }
}


@Composable
private fun LinkTubeVideoCard(
    video: DemoVideo,
    liked: Boolean,
    onLike: () -> Unit,
    onSource: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(15.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(205.dp)
                    .background(Brush.linearGradient(listOf(video.first, video.second)))
            ) {
                Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("LINKTUBE", color = Color.White.copy(alpha = 0.78f), fontSize = 11.sp, letterSpacing = 3.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(video.title.take(34).uppercase(), color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center)
                    Spacer(modifier = Modifier.height(13.dp))
                    Surface(shape = CircleShape, color = Color.White.copy(alpha = 0.94f)) {
                        Box(modifier = Modifier.size(48.dp), contentAlignment = Alignment.Center) {
                            Text("▶", color = LinkRed, fontSize = 20.sp)
                        }
                    }
                }
                if (video.live) {
                    Surface(
                        modifier = Modifier.align(Alignment.TopStart).padding(10.dp),
                        shape = RoundedCornerShape(5.dp),
                        color = LinkRed
                    ) {
                        Text("● LIVE", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp))
                    }
                }
                Surface(
                    modifier = Modifier.align(Alignment.BottomEnd).padding(9.dp),
                    shape = RoundedCornerShape(5.dp),
                    color = Color.Black.copy(alpha = 0.78f)
                ) {
                    Text(video.duration, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp))
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(shape = CircleShape, color = Color(0xFFEAF0FF)) {
                    Box(modifier = Modifier.size(39.dp), contentAlignment = Alignment.Center) {
                        Text(video.creator.take(1), color = LinkBlue, fontWeight = FontWeight.ExtraBold)
                    }
                }
                Spacer(modifier = Modifier.width(9.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(video.title, color = Ink, fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    Text("${video.creator}  •  ${video.views}  •  ${video.age}", color = Muted, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text("Source: ${video.source}", color = LinkBlue, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                }
                Text("⋮", color = Muted, fontSize = 22.sp)
            }

            Row(
                modifier = Modifier.fillMaxWidth().padding(start = 12.dp, end = 12.dp, bottom = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Text(if (liked) "♥  Like" else "♡  Like", color = if (liked) LinkRed else Muted, fontSize = 12.sp, modifier = Modifier.clickable(onClick = onLike))
                Text("▢  Comment", color = Muted, fontSize = 12.sp)
                Text("↗  Share", color = Muted, fontSize = 12.sp)
                Spacer(modifier = Modifier.weight(1f))
                Text("Open source", color = LinkBlue, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.clickable(onClick = onSource))
            }
        }
    }
}

@Composable
private fun PlatformPanel(
    platforms: List<LinkTubePlatform>,
    onPlatform: (LinkTubePlatform) -> Unit,
    onAddPlatform: (String, String, String?) -> Unit,
    onOpenWeb: () -> Unit
) {
    var showAddDialog by remember { mutableStateOf(false) }
    var newPlatformName by remember { mutableStateOf("") }
    var newPlatformUrl by remember { mutableStateOf("") }
    var newPlatformIcon by remember { mutableStateOf("") }
    var validationMessage by remember { mutableStateOf("") }
    val context = LocalContext.current
    val brandImageLoader = remember(context) {
        ImageLoader.Builder(context)
            .components { add(SvgDecoder.Factory()) }
            .build()
    }

    Surface(
        modifier = Modifier.width(266.dp),
        shape = RoundedCornerShape(22.dp),
        color = Color.White,
        shadowElevation = 14.dp
    ) {
        Column(
            modifier = Modifier
                .padding(12.dp)
                .verticalScroll(rememberScrollState())
        ) {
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
                        PlatformShortcut(
                            platform = platform,
                            imageLoader = brandImageLoader,
                            onClick = { onPlatform(platform) }
                        )
                    }
                    repeat(4 - rowItems.size) { Spacer(modifier = Modifier.width(55.dp)) }
                }
                Spacer(modifier = Modifier.height(10.dp))
            }
            Button(
                onClick = { showAddDialog = true; validationMessage = "" },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEAF0FF)),
                contentPadding = PaddingValues(vertical = 8.dp)
            ) {
                Icon(Icons.Filled.Add, contentDescription = null, tint = LinkBlue, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Add platform", color = LinkBlue, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(7.dp))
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

    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Add social platform") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = newPlatformName,
                        onValueChange = { newPlatformName = it; validationMessage = "" },
                        label = { Text("Platform name") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = newPlatformUrl,
                        onValueChange = { newPlatformUrl = it; validationMessage = "" },
                        label = { Text("Website URL") },
                        placeholder = { Text("https://example.com") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = newPlatformIcon,
                        onValueChange = { newPlatformIcon = it },
                        label = { Text("Logo image URL (optional)") },
                        singleLine = true
                    )
                    if (validationMessage.isNotBlank()) {
                        Text(validationMessage, color = LinkRed, fontSize = 12.sp)
                    }
                    Text(
                        "Your platforms are saved on this device. Add a direct PNG, JPG or SVG logo URL to show its brand icon.",
                        color = Muted,
                        fontSize = 11.sp
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val normalizedUrl = normalizeWebAddress(newPlatformUrl)
                    val normalizedIcon = if (newPlatformIcon.isBlank()) null else normalizeWebAddress(newPlatformIcon)
                    when {
                        newPlatformName.isBlank() -> validationMessage = "Enter a platform name."
                        normalizedUrl == null -> validationMessage = "Enter a valid http or https website URL."
                        newPlatformIcon.isNotBlank() && normalizedIcon == null -> validationMessage = "Logo URL must be a valid http or https link."
                        else -> {
                            onAddPlatform(newPlatformName.trim(), normalizedUrl, normalizedIcon)
                            newPlatformName = ""
                            newPlatformUrl = ""
                            newPlatformIcon = ""
                            showAddDialog = false
                        }
                    }
                }) { Text("Add") }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun PlatformShortcut(
    platform: LinkTubePlatform,
    imageLoader: ImageLoader,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier.width(55.dp).clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            modifier = Modifier.size(38.dp),
            shape = RoundedCornerShape(10.dp),
            color = Color(0xFFF3F4F6)
        ) {
            Box(contentAlignment = Alignment.Center) {
                if (platform.iconUrl.isNotBlank()) {
                    AsyncImage(
                        model = platform.iconUrl,
                        imageLoader = imageLoader,
                        contentDescription = platform.name,
                        modifier = Modifier.size(34.dp),
                        contentScale = ContentScale.Fit
                    )
                } else {
                    Icon(
                        imageVector = Icons.Filled.Language,
                        contentDescription = "Custom platform without logo",
                        tint = Color(0xFF64748B),
                        modifier = Modifier.size(22.dp)
                    )
                }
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
private fun ShortsPage(onTestShortClick: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Shorts", color = Ink, fontSize = 25.sp, fontWeight = FontWeight.ExtraBold)
        Text("Short-form videos from creators across supported platforms.", color = Muted, fontSize = 13.sp)
        ShortsStrip(onTestShortClick = onTestShortClick)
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
    var webView by remember { mutableStateOf<WebView?>(null) }
    var pageError by remember { mutableStateOf(false) }
    var loading by remember(startUrl) { mutableStateOf(true) }
    var webProgress by remember(startUrl) { mutableStateOf(0) }
    var loadTimedOut by remember(startUrl) { mutableStateOf(false) }
    val mainHandler = remember { Handler(Looper.getMainLooper()) }
    val loadTimeout = remember(startUrl) {
        Runnable {
            if (loading) {
                loading = false
                loadTimedOut = true
            }
        }
    }

    BackHandler(enabled = true) {
        if (webView?.canGoBack() == true) webView?.goBack() else onBack()
    }

    DisposableEffect(startUrl) {
        onDispose {
            mainHandler.removeCallbacks(loadTimeout)
            CookieManager.getInstance().flush()
            webView?.let { view ->
                runCatching { view.stopLoading() }
                runCatching { view.destroy() }
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(Color.White)) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { viewContext ->
                WebView(viewContext).apply {
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true
                    settings.databaseEnabled = true
                    settings.loadsImagesAutomatically = true
                    settings.allowFileAccess = false
                    settings.allowContentAccess = false
                    settings.javaScriptCanOpenWindowsAutomatically = true
                    settings.mediaPlaybackRequiresUserGesture = false
                    settings.useWideViewPort = true
                    settings.loadWithOverviewMode = false
                    settings.cacheMode = android.webkit.WebSettings.LOAD_DEFAULT
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        settings.safeBrowsingEnabled = true
                    }

                    // Remove the Android embedded-WebView marker for services that reject it.
                    // WhatsApp Web requires a desktop UA to display its linked-device QR flow.
                    val mobileAgent = settings.userAgentString
                        .replace("; wv", "")
                        .replace(" Version/4.0", "")
                    settings.userAgentString = if (platform?.name == "WhatsApp") {
                        "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36"
                    } else {
                        mobileAgent
                    }

                    CookieManager.getInstance().setAcceptCookie(true)
                    CookieManager.getInstance().setAcceptThirdPartyCookies(this, true)
                    webChromeClient = object : WebChromeClient() {
                        override fun onProgressChanged(view: WebView?, newProgress: Int) {
                            webProgress = newProgress.coerceIn(0, 100)
                            if (newProgress >= 100) {
                                loading = false
                                loadTimedOut = false
                                mainHandler.removeCallbacks(loadTimeout)
                            }
                        }
                    }
                    webViewClient = object : WebViewClient() {
                        override fun onPageStarted(view: WebView?, url: String?, favicon: android.graphics.Bitmap?) {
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
                    }
                    webView = this
                    loadUrl(startUrl)
                }
            }
        )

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

        // Only a small floating X remains; the actual website keeps its own header and layout.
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

        if (!online || pageError || loadTimedOut) {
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
                            webView?.reload()
                            mainHandler.removeCallbacks(loadTimeout)
                            mainHandler.postDelayed(loadTimeout, 45_000L)
                        }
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

@Preview(showBackground = true)
@Composable
private fun LinkTubeHomePreview() {
    LinktubeTheme {
        LinkTubeRoot()
    }
}
