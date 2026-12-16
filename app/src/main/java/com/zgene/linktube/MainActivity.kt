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
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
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

private val LinkRed = Color(0xFFE50920)
private val LinkBlue = Color(0xFF075FEA)
private val PageBackground = Color(0xFFF5F6FA)
private val Ink = Color(0xFF111827)
private val Muted = Color(0xFF747D8D)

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
    var activeTab by remember { mutableStateOf("Home") }
    var selectedCategory by remember { mutableStateOf("All") }
    var searchVisible by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var platformPanelOpen by remember { mutableStateOf(false) }
    var showIntro by remember { mutableStateOf(true) }
    var browserPlatform by remember { mutableStateOf<LinkTubePlatform?>(null) }
    var browserStartUrl by remember { mutableStateOf("https://www.google.com") }
    val likedIds = remember { mutableStateListOf<Int>() }

    LaunchedEffect(Unit) {
        delay(1450)
        showIntro = false
    }

    BackHandler(enabled = browserPlatform != null || activeTab == "Open Web" || platformPanelOpen) {
        when {
            browserPlatform != null -> {
                browserPlatform = null
                activeTab = "Home"
            }
            activeTab == "Open Web" -> activeTab = "Home"
            else -> platformPanelOpen = false
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        AnimatedVisibility(
            visible = !showIntro,
            modifier = Modifier.fillMaxSize(),
            enter = fadeIn(tween(180))
        ) {
        Scaffold(
            containerColor = PageBackground
        ) { padding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                if (browserPlatform == null && activeTab != "Open Web") {
                    LinkTubeNavigation(
                        selected = activeTab,
                        selectedCategory = selectedCategory,
                        onSelected = { route ->
                            when (route) {
                                "Home" -> {
                                    activeTab = "Home"
                                    selectedCategory = "All"
                                }
                                "Trending" -> {
                                    activeTab = "Home"
                                    selectedCategory = "Trending"
                                }
                                "Music", "Gaming", "Education", "Technology" -> {
                                    activeTab = "Home"
                                    selectedCategory = route
                                }
                                else -> activeTab = route
                            }
                            platformPanelOpen = false
                        }
                    )
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                ) {
            if (browserPlatform != null) {
                Box(modifier = Modifier.fillMaxSize()) {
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
                ) {
                Column(
                    modifier = Modifier.fillMaxSize()
                ) {
                    LinkTubeHeader(
                        onSearch = { searchVisible = !searchVisible },
                        onNotifications = { activeTab = "Notifications" },
                        onProfile = { activeTab = "Profile" }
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
                                item { ShortsStrip() }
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
                        "Shorts" -> ShortsPage()
                        "Create" -> SectionPage("Create", "Share a video link or upload your own content.")
                        "Subscriptions" -> SectionPage("Subscriptions", "Videos and updates from creators you follow.")
                        "Library" -> SectionPage("Library", "History, saved videos and your playlists.")
                        "Profile" -> SectionPage("Your profile", "Your creator profile, videos and account settings.")
                        "Notifications" -> SectionPage("Notifications", "Your LinkTube notifications will appear here.")
                        else -> SectionPage(activeTab, "This LinkTube section will be built in the next UI stages.")
                    }
                }

                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 14.dp, bottom = 12.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        AnimatedVisibility(
                            visible = platformPanelOpen,
                            enter = slideInVertically(
                                initialOffsetY = { fullHeight -> fullHeight },
                                animationSpec = tween(260)
                            ) + fadeIn(tween(220)) + scaleIn(initialScale = 0.94f),
                            exit = slideOutVertically(
                                targetOffsetY = { fullHeight -> fullHeight },
                                animationSpec = tween(200)
                            ) + fadeOut(tween(160)) + scaleOut(targetScale = 0.96f)
                        ) {
                            PlatformPanel(
                                onPlatform = { platform ->
                                    browserPlatform = platform
                                    browserStartUrl = platform.url
                                    platformPanelOpen = false
                                },
                                onOpenWeb = {
                                    browserPlatform = null
                                    browserStartUrl = "https://www.google.com"
                                    activeTab = "Open Web"
                                    platformPanelOpen = false
                                }
                            )
                        }

                        Spacer(modifier = Modifier.height(9.dp))

                        Surface(
                            modifier = Modifier
                                .size(58.dp)
                                .clickable { platformPanelOpen = !platformPanelOpen },
                            shape = CircleShape,
                            color = LinkBlue,
                            shadowElevation = 8.dp
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = if (platformPanelOpen) "×" else "◎",
                                    color = Color.White,
                                    fontSize = 29.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        Text(
                            text = "Platforms",
                            color = Ink,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(top = 2.dp)
                        )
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
    }
}

@Composable
private fun LinkTubeIntro() {
    var assemble by remember { mutableStateOf(false) }
    var wordReady by remember { mutableStateOf(false) }
    val progress by animateFloatAsState(
        targetValue = if (assemble) 1f else 0f,
        animationSpec = tween(durationMillis = 980, easing = FastOutSlowInEasing),
        label = "originalLinkTubeMarkAssembly"
    )

    LaunchedEffect(Unit) {
        delay(60)
        assemble = true
        delay(620)
        wordReady = true
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    colors = listOf(Color(0xFF071126), Color(0xFF102A57), Color(0xFF080D1D))
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            val fullMarkWidth = 228.dp
            val fullMarkHeight = 120.dp
            val sliceWidth = fullMarkWidth / 3
            Row(
                modifier = Modifier
                    .width(fullMarkWidth)
                    .height(fullMarkHeight)
            ) {
                (0..2).forEach { index ->
                    val startOffset = when (index) {
                        0 -> -58f
                        1 -> 0f
                        else -> 58f
                    }
                    val verticalOffset = when (index) {
                        0 -> 18f
                        1 -> -22f
                        else -> 18f
                    }
                    Box(
                        modifier = Modifier
                            .width(sliceWidth)
                            .height(fullMarkHeight)
                            .clipToBounds()
                    ) {
                        Image(
                            painter = painterResource(R.drawable.linktube_mark),
                            contentDescription = null,
                            modifier = Modifier
                                .width(fullMarkWidth)
                                .height(fullMarkHeight)
                                .offset(
                                    x = (-sliceWidth * index) + (startOffset * (1f - progress)).dp,
                                    y = (verticalOffset * (1f - progress)).dp
                                )
                                .graphicsLayer {
                                    alpha = 0.18f + 0.82f * progress
                                },
                            contentScale = ContentScale.Fit
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            AnimatedVisibility(
                visible = wordReady,
                enter = fadeIn(tween(340)) + slideInVertically(initialOffsetY = { it / 3 })
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "Link",
                        color = LinkBlue,
                        fontSize = 38.sp,
                        fontWeight = FontWeight.ExtraBold,
                        fontStyle = FontStyle.Italic
                    )
                    Text(
                        "Tube",
                        color = LinkRed,
                        fontSize = 38.sp,
                        fontWeight = FontWeight.ExtraBold,
                        fontStyle = FontStyle.Italic
                    )
                }
            }
        }
    }
}


@Composable
private fun LinkTubeHeader(
    onSearch: () -> Unit,
    onNotifications: () -> Unit,
    onProfile: () -> Unit
) {
    Surface(color = Color.White, shadowElevation = 1.dp) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(R.drawable.linktube_mark),
                contentDescription = "LinkTube original brand symbol",
                modifier = Modifier.size(width = 54.dp, height = 38.dp),
                contentScale = ContentScale.Fit
            )
            Spacer(modifier = Modifier.width(7.dp))
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Link", color = LinkBlue, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                Text("Tube", color = LinkRed, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
            }
            HeaderAction(Icons.Filled.Search, "Search", onSearch)
            Box {
                HeaderAction(Icons.Filled.Notifications, "Notifications", onNotifications)
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 4.dp, end = 5.dp)
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(LinkRed)
                )
            }
            IconButton(onClick = onProfile) {
                Icon(
                    imageVector = Icons.Filled.AccountCircle,
                    contentDescription = "Profile",
                    tint = LinkBlue,
                    modifier = Modifier.size(30.dp)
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
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(categories) { category ->
            val active = selected == category
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(22.dp))
                    .background(
                        if (active) Brush.horizontalGradient(listOf(LinkRed, LinkBlue))
                        else Brush.horizontalGradient(listOf(Color(0xFFF0F1F5), Color(0xFFF0F1F5)))
                    )
                    .clickable { onSelect(category) }
                    .padding(horizontal = 17.dp, vertical = 9.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = category,
                    color = if (active) Color.White else Ink,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp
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
                .height(208.dp)
                .clip(RoundedCornerShape(13.dp))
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
                    contentDescription = "LinkTube creator emblem",
                    modifier = Modifier.size(32.dp),
                    contentScale = ContentScale.Fit
                )
            }
            Spacer(modifier = Modifier.width(9.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        video.title,
                        color = Ink,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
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
                    fontSize = 10.sp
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
                modifier = Modifier.weight(1.25f).height(40.dp).clickable { onLike() },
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
private fun ShortsStrip() {
    val shorts = listOf(
        Triple(R.drawable.short_creator, "Creator moments", "64M views"),
        Triple(R.drawable.short_gaming, "Gaming highlights", "32M views"),
        Triple(R.drawable.short_kitten_art, "Cute discoveries", "28M views")
    )
    Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("▶", color = LinkRed, fontSize = 19.sp, fontWeight = FontWeight.Black)
            Spacer(modifier = Modifier.width(7.dp))
            Text("Shorts", color = Ink, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
            Spacer(modifier = Modifier.weight(1f))
            Text("See all  →", color = LinkBlue, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
        LazyRow(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            items(shorts) { short ->
                Column(
                    modifier = Modifier.width(116.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(166.dp)
                            .clip(RoundedCornerShape(12.dp))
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
                    Text(short.second, color = Ink, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, maxLines = 2)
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
private fun LinkTubeNavigation(
    selected: String,
    selectedCategory: String,
    onSelected: (String) -> Unit
) {
    val compact = LocalConfiguration.current.screenWidthDp < 600
    val mainItems = listOf(
        Triple("Home", Icons.Filled.Home, "Home"),
        Triple("Trending", Icons.Filled.PlayArrow, "Trending"),
        Triple("Shorts", Icons.Filled.PlayArrow, "Shorts"),
        Triple("Subscriptions", Icons.Filled.Subscriptions, "Subscriptions")
    )
    val libraryItems = listOf(
        Triple("History", Icons.Filled.VideoLibrary, "History"),
        Triple("Your Videos", Icons.Filled.VideoLibrary, "Your Videos"),
        Triple("Watch Later", Icons.Filled.BookmarkBorder, "Watch Later"),
        Triple("Liked Videos", Icons.Filled.ThumbUp, "Liked Videos"),
        Triple("Downloads", Icons.Filled.Download, "Downloads")
    )
    val exploreItems = listOf(
        Triple("Music", Icons.Filled.PlayArrow, "Music"),
        Triple("Gaming", Icons.Filled.PlayArrow, "Gaming"),
        Triple("Movies", Icons.Filled.VideoLibrary, "Movies"),
        Triple("Sports", Icons.Filled.Subscriptions, "Sports"),
        Triple("More", Icons.Filled.Add, "More")
    )

    Surface(
        modifier = Modifier
            .width(if (compact) 78.dp else 218.dp)
            .fillMaxHeight(),
        color = Color.White,
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = if (compact) 4.dp else 10.dp, vertical = 10.dp)
        ) {
            mainItems.forEach { (label, icon, route) ->
                val isSelected = when (route) {
                    "Home" -> selected == "Home" && selectedCategory == "All"
                    "Trending" -> selected == "Home" && selectedCategory == "Trending"
                    else -> selected == route
                }
                SideNavigationItem(label, icon, isSelected, compact) { onSelected(route) }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
                    .height(1.dp)
                    .background(Color(0xFFE4E7EF))
            )

            libraryItems.forEach { (label, icon, route) ->
                SideNavigationItem(label, icon, selected == route, compact) { onSelected(route) }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
                    .height(1.dp)
                    .background(Color(0xFFE4E7EF))
            )

            Text(
                "Explore",
                color = Ink,
                fontSize = if (compact) 9.sp else 13.sp,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.padding(start = if (compact) 3.dp else 8.dp, top = 4.dp, bottom = 6.dp)
            )
            exploreItems.forEach { (label, icon, route) ->
                val isSelected = selected == "Home" && selectedCategory == route
                SideNavigationItem(label, icon, isSelected, compact) { onSelected(route) }
            }
        }
    }
}

@Composable
private fun SideNavigationItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    compact: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) Color(0xFFEAF0FF) else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(
                horizontal = if (compact) 2.dp else 10.dp,
                vertical = if (compact) 8.dp else 10.dp
            )
    ) {
        if (compact) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = if (selected) LinkBlue else Muted,
                    modifier = Modifier.size(21.dp)
                )
                Text(
                    text = label,
                    color = if (selected) LinkBlue else Ink,
                    fontSize = 8.sp,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    maxLines = 2,
                    textAlign = TextAlign.Center,
                    overflow = TextOverflow.Ellipsis
                )
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = if (selected) LinkBlue else Muted,
                    modifier = Modifier.size(21.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = label,
                    color = if (selected) LinkBlue else Ink,
                    fontSize = 12.sp,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}


@Composable
private fun ShortsPage() {
    Column(
        modifier = Modifier.fillMaxSize().padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Shorts", color = Ink, fontSize = 25.sp, fontWeight = FontWeight.ExtraBold)
        Text("Short-form videos from creators across supported platforms.", color = Muted, fontSize = 13.sp)
        ShortsStrip()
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
    var address by remember(startUrl) { mutableStateOf(startUrl) }
    var webView by remember { mutableStateOf<WebView?>(null) }
    var loading by remember { mutableStateOf(true) }
    var pageError by remember { mutableStateOf(false) }

    BackHandler(enabled = true) {
        if (webView?.canGoBack() == true) webView?.goBack() else onBack()
    }

    DisposableEffect(Unit) {
        onDispose {
            CookieManager.getInstance().flush()
            webView?.let { view ->
                runCatching { view.stopLoading() }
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
                        settings.javaScriptEnabled = true
                        settings.domStorageEnabled = true
                        settings.loadsImagesAutomatically = true
                        settings.allowFileAccess = false
                        settings.allowContentAccess = false
                        settings.javaScriptCanOpenWindowsAutomatically = false
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                            settings.safeBrowsingEnabled = true
                        }
                        CookieManager.getInstance().setAcceptCookie(true)
                        CookieManager.getInstance().setAcceptThirdPartyCookies(this, true)
                        webChromeClient = WebChromeClient()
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
