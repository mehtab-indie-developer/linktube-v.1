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
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.hoverable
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.layout.ContentScale
import androidx.compose.foundation.Image
import androidx.compose.foundation.Canvas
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
            containerColor = PageBackground,
            bottomBar = {
                if (browserPlatform == null && activeTab != "Open Web") {
                    LinkTubeNavigation(
                        selected = activeTab,
                        onSelected = {
                            activeTab = it
                            platformPanelOpen = false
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
    var startFormation by remember { mutableStateOf(false) }
    var wordReady by remember { mutableStateOf(false) }
    val formationProgress by animateFloatAsState(
        targetValue = if (startFormation) 1f else 0f,
        animationSpec = tween(durationMillis = 1080, easing = FastOutSlowInEasing),
        label = "linkTubeBrandFormation"
    )

    LaunchedEffect(Unit) {
        delay(60)
        startFormation = true
        delay(650)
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
            LinkTubeBrandMark(
                progress = formationProgress,
                modifier = Modifier.size(184.dp)
            )
            Spacer(modifier = Modifier.height(18.dp))
            AnimatedVisibility(
                visible = wordReady,
                enter = fadeIn(tween(340)) + slideInVertically(initialOffsetY = { it / 3 })
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Link", color = LinkBlue, fontSize = 36.sp, fontWeight = FontWeight.ExtraBold)
                        Text("Tube", color = LinkRed, fontSize = 36.sp, fontWeight = FontWeight.ExtraBold)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "DISCOVER  •  WATCH  •  CONNECT",
                        color = Color(0xFFCFD9EE),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 2.sp
                    )
                }
            }
        }
    }
}

/**
 * The LinkTube symbol is drawn from native Compose vector paths.
 * No raster logo is cropped, scaled, or displayed by this component.
 */
@Composable
private fun LinkTubeBrandMark(
    progress: Float = 1f,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val sx = size.width / 100f
        val sy = size.height / 100f
        val unit = minOf(sx, sy)
        val strokeWidth = 9.5f * unit

        val redLink = Path().apply {
            moveTo(12f * sx, 61f * sy)
            cubicTo(4f * sx, 51f * sy, 8f * sx, 35f * sy, 22f * sx, 28f * sy)
            cubicTo(34f * sx, 22f * sy, 45f * sx, 28f * sy, 55f * sx, 39f * sy)
            lineTo(68f * sx, 51f * sy)
            cubicTo(73f * sx, 56f * sy, 80f * sx, 55f * sy, 87f * sx, 47f * sy)
        }

        val blueWhiteLink = Path().apply {
            moveTo(88f * sx, 39f * sy)
            cubicTo(96f * sx, 50f * sy, 91f * sx, 65f * sy, 77f * sx, 72f * sy)
            cubicTo(64f * sx, 79f * sy, 53f * sx, 71f * sy, 43f * sx, 60f * sy)
            lineTo(31f * sx, 48f * sy)
            cubicTo(26f * sx, 43f * sy, 20f * sx, 45f * sy, 13f * sx, 53f * sy)
        }

        val redProgress = (progress / 0.70f).coerceIn(0f, 1f)
        val blueProgress = ((progress - 0.12f) / 0.72f).coerceIn(0f, 1f)

        drawPathReveal(redLink, redProgress, LinkRed, strokeWidth)
        drawPathReveal(blueWhiteLink, blueProgress, LinkBlue, strokeWidth * 1.12f)
        drawPathReveal(blueWhiteLink, blueProgress, Color.White, strokeWidth * 0.68f)

        val playReveal = ((progress - 0.48f) / 0.38f).coerceIn(0f, 1f)
        if (playReveal > 0f) {
            val playOutline = Path().apply {
                moveTo(35f * sx, 24f * sy)
                cubicTo(35f * sx, 20f * sy, 39f * sx, 18f * sy, 43f * sx, 21f * sy)
                lineTo(72f * sx, 44f * sy)
                cubicTo(77f * sx, 48f * sy, 77f * sx, 52f * sy, 72f * sx, 56f * sy)
                lineTo(43f * sx, 79f * sy)
                cubicTo(39f * sx, 82f * sy, 35f * sx, 80f * sy, 35f * sx, 76f * sy)
                close()
            }
            drawPath(playOutline, Color.White.copy(alpha = playReveal))

            val playCore = Path().apply {
                moveTo(47f * sx, 37f * sy)
                lineTo(64f * sx, 50f * sy)
                lineTo(47f * sx, 63f * sy)
                close()
            }
            drawPath(playCore, LinkRed.copy(alpha = playReveal))
        }
    }
}

private fun DrawScope.drawPathReveal(
    path: Path,
    progress: Float,
    color: Color,
    strokeWidth: Float
) {
    if (progress <= 0f) return
    val measure = PathMeasure()
    measure.setPath(path, false)
    val segment = Path()
    val endDistance = measure.length * progress.coerceIn(0f, 1f)
    if (measure.getSegment(0f, endDistance, segment, true)) {
        drawPath(
            path = segment,
            color = color,
            style = Stroke(
                width = strokeWidth,
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
        )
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
            LinkTubeBrandMark(
                progress = 1f,
                modifier = Modifier.size(36.dp)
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
            val interaction = remember { MutableInteractionSource() }
            val hovered by interaction.collectIsHoveredAsState()
            val scale by animateFloatAsState(
                targetValue = if (hovered || active) 1.04f else 1f,
                animationSpec = tween(150),
                label = "categoryHoverScale"
            )
            Box(
                modifier = Modifier
                    .hoverable(interaction)
                    .graphicsLayer { scaleX = scale; scaleY = scale }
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
                .hoverable(remember { MutableInteractionSource() })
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
                LinkTubeBrandMark(
                    progress = 1f,
                    modifier = Modifier.size(31.dp)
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
                    val shortInteraction = remember { MutableInteractionSource() }
                    val shortHovered by shortInteraction.collectIsHoveredAsState()
                    val shortScale by animateFloatAsState(
                        targetValue = if (shortHovered) 1.035f else 1f,
                        animationSpec = tween(150),
                        label = "shortHoverScale"
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(166.dp)
                            .hoverable(shortInteraction)
                            .graphicsLayer { scaleX = shortScale; scaleY = shortScale }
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
    val cardInteraction = remember { MutableInteractionSource() }
    val cardHovered by cardInteraction.collectIsHoveredAsState()
    val cardScale by animateFloatAsState(
        targetValue = if (cardHovered) 1.012f else 1f,
        animationSpec = tween(170),
        label = "videoCardHoverScale"
    )
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .hoverable(cardInteraction)
            .graphicsLayer { scaleX = cardScale; scaleY = cardScale },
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
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    val scale by animateFloatAsState(
        targetValue = if (hovered) 1.09f else 1f,
        animationSpec = tween(160, easing = FastOutSlowInEasing),
        label = "platformHoverScale"
    )
    Column(
        modifier = Modifier
            .width(55.dp)
            .hoverable(interaction)
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        val brandIconRes = when (platform.name) {
            "YouTube" -> R.drawable.ic_brand_youtube
            "Instagram" -> R.drawable.ic_brand_instagram
            "Facebook" -> R.drawable.ic_brand_facebook
            "TikTok" -> R.drawable.ic_brand_tiktok
            "X" -> R.drawable.ic_brand_x
            "Reddit" -> R.drawable.ic_brand_reddit
            "Twitch" -> R.drawable.ic_brand_twitch
            "Vimeo" -> R.drawable.ic_brand_vimeo
            "Discord" -> R.drawable.ic_brand_discord
            "WhatsApp" -> R.drawable.ic_brand_whatsapp
            "Telegram" -> R.drawable.ic_brand_telegram
            else -> null
        }
        Surface(
            modifier = Modifier.size(40.dp),
            shape = RoundedCornerShape(12.dp),
            color = Color(0xFFF4F6FA),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE8EBF2))
        ) {
            Box(contentAlignment = Alignment.Center) {
                if (brandIconRes != null) {
                    Image(
                        painter = painterResource(brandIconRes),
                        contentDescription = "${platform.name} official brand mark",
                        modifier = Modifier.size(27.dp)
                    )
                } else {
                    // Keep unavailable marks as text wordmarks rather than inventing logo glyphs.
                    Text(
                        when (platform.name) {
                            "LinkedIn" -> "in"
                            "Moj" -> "moj"
                            "Josh" -> "JOSH"
                            else -> platform.name.take(3)
                        },
                        color = platform.color,
                        fontSize = if (platform.name == "Josh") 10.sp else 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(5.dp))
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
        Triple("Library", Icons.Filled.VideoLibrary, "Library")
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
private fun BrowserTool(symbol: String, label: String, onClick: () -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    Surface(
        modifier = Modifier
            .hoverable(interaction)
            .graphicsLayer {
                scaleX = if (hovered) 1.06f else 1f
                scaleY = if (hovered) 1.06f else 1f
            }
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(11.dp),
        color = if (hovered) Color(0xFFEAF0FF) else Color.White,
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE5E8F0))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(symbol, color = LinkBlue, fontSize = 17.sp, fontWeight = FontWeight.Bold)
            Text(label, color = Ink, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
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

    Column(modifier = Modifier.fillMaxSize().background(Color(0xFFF7F8FC))) {
        Surface(color = Color.White, shadowElevation = 2.dp) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack) { Text("‹", color = Ink, fontSize = 30.sp) }
                    LinkTubeBrandMark(progress = 1f, modifier = Modifier.size(31.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("LinkTube Browser", color = Ink, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                        Text(platform?.name?.let { "Browsing $it" } ?: "Browse any website", color = Muted, fontSize = 10.sp)
                    }
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = Color(0xFFEAF0FF)
                    ) {
                        Text(
                            "IN-APP WEB VIEW",
                            color = LinkBlue,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(7.dp))
                    Text("●", color = if (online) Color(0xFF16A34A) else LinkRed, fontSize = 12.sp)
                }

                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFFF1F3F8),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE1E5EF))
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(start = 10.dp)) {
                            Text("🔒", fontSize = 13.sp)
                            OutlinedTextField(
                                value = address,
                                onValueChange = { address = it },
                                modifier = Modifier.weight(1f),
                                singleLine = true,
                                placeholder = { Text("Search or enter website URL") },
                                shape = RoundedCornerShape(14.dp),
                                colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                                    unfocusedBorderColor = Color.Transparent,
                                    focusedBorderColor = Color.Transparent,
                                    unfocusedContainerColor = Color.Transparent,
                                    focusedContainerColor = Color.Transparent
                                )
                            )
                        }
                    }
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
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 7.dp),
            horizontalArrangement = Arrangement.spacedBy(9.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BrowserTool("‹", "Back") { webView?.goBack() }
            BrowserTool("›", "Forward") { webView?.goForward() }
            BrowserTool("↻", "Reload") { webView?.reload() }
            BrowserTool("⌂", "Home") { webView?.loadUrl(startUrl) }
            Spacer(modifier = Modifier.weight(1f))
            Text("Private to this app", color = Muted, fontSize = 9.sp)
        }

        if (!online) {
            OfflineNotice(onRetry = { webView?.reload() })
        }

        Surface(color = Color.White) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 13.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("●", color = Color(0xFF16A34A), fontSize = 8.sp)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Website content is displayed inside LinkTube", color = Muted, fontSize = 9.sp)
                Spacer(modifier = Modifier.weight(1f))
                Text(platform?.name ?: "Web", color = LinkBlue, fontSize = 9.sp, fontWeight = FontWeight.Bold)
            }
        }

        Box(modifier = Modifier.weight(1f).fillMaxWidth().background(Color.White)) {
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
