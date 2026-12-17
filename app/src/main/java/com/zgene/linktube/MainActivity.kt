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
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.graphics.drawable.toBitmap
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

private val LinkRed = Color(0xFFED102B)
private val LinkBlue = Color(0xFF075CE5)
private val PageBackground = Color(0xFFF7F8FC)
private val Ink = Color(0xFF111827)
private val Muted = Color(0xFF687386)

private data class LinkTubePlatform(
    val name: String,
    val symbol: String,
    val color: Color,
    val url: String,
    val appPackage: String? = null
)

private val platformBrandPaths = mapOf(
    "YouTube" to "M23.498 6.186a3.016 3.016 0 0 0-2.122-2.136C19.505 3.545 12 3.545 12 3.545s-7.505 0-9.377.505A3.017 3.017 0 0 0 .502 6.186C0 8.07 0 12 .502 17.814a3.016 3.016 0 0 0 2.122 2.136c1.871.505 9.376.505 9.376.505s7.505 0 9.377-.505a3.015 3.015 0 0 0 2.122-2.136C24 15.93 24 12 24 12s0-3.93-.502-5.814zM9.545 15.568V8.432L15.818 12l-6.273 3.568z",
    "Instagram" to "M7.0301.084c-1.2768.0602-2.1487.264-2.911.5634-.7888.3075-1.4575.72-2.1228 1.3877-.6652.6677-1.075 1.3368-1.3802 2.127-.2954.7638-.4956 1.6365-.552 2.914-.0564 1.2775-.0689 1.6882-.0626 4.947.0062 3.2586.0206 3.6671.0825 4.9473.061 1.2765.264 2.1482.5635 2.9107.308.7889.72 1.4573 1.388 2.1228.6679.6655 1.3365 1.0743 2.1285 1.38.7632.295 1.6361.4961 2.9134.552 1.2773.056 1.6884.069 4.9462.0627 3.2578-.0062 3.668-.0207 4.9478-.0814 1.28-.0607 2.147-.2652 2.9098-.5633.7889-.3086 1.4578-.72 2.1228-1.3881.665-.6682 1.0745-1.3378 1.3795-2.1284.2957-.7632.4966-1.636.552-2.9124.056-1.2809.0692-1.6898.063-4.948-.0063-3.2583-.021-3.6668-.0817-4.9465-.0607-1.2797-.264-2.1487-.5633-2.9117-.3084-.7889-.72-1.4568-1.3876-2.1228C21.2982 1.33 20.628.9208 19.8378.6165 19.074.321 18.2017.1197 16.9244.0645 15.6471.0093 15.236-.005 11.977.0014 8.718.0076 8.31.0215 7.0301.0839m.1402 21.6932c-1.17-.0509-1.8053-.2453-2.2287-.408-.5606-.216-.96-.4771-1.3819-.895-.422-.4178-.6811-.8186-.9-1.378-.1644-.4234-.3624-1.058-.4171-2.228-.0595-1.2645-.072-1.6442-.079-4.848-.007-3.2037.0053-3.583.0607-4.848.05-1.169.2456-1.805.408-2.2282.216-.5613.4762-.96.895-1.3816.4188-.4217.8184-.6814 1.3783-.9003.423-.1651 1.0575-.3614 2.227-.4171 1.2655-.06 1.6447-.072 4.848-.079 3.2033-.007 3.5835.005 4.8495.0608 1.169.0508 1.8053.2445 2.228.408.5608.216.96.4754 1.3816.895.4217.4194.6816.8176.9005 1.3787.1653.4217.3617 1.056.4169 2.2263.0602 1.2655.0739 1.645.0796 4.848.0058 3.203-.0055 3.5834-.061 4.848-.051 1.17-.245 1.8055-.408 2.2294-.216.5604-.4763.96-.8954 1.3814-.419.4215-.8181.6811-1.3783.9-.4224.1649-1.0577.3617-2.2262.4174-1.2656.0595-1.6448.072-4.8493.079-3.2045.007-3.5825-.006-4.848-.0608M16.953 5.5864A1.44 1.44 0 1 0 18.39 4.144a1.44 1.44 0 0 0-1.437 1.4424M5.8385 12.012c.0067 3.4032 2.7706 6.1557 6.173 6.1493 3.4026-.0065 6.157-2.7701 6.1506-6.1733-.0065-3.4032-2.771-6.1565-6.174-6.1498-3.403.0067-6.156 2.771-6.1496 6.1738M8 12.0077a4 4 0 1 1 4.008 3.9921A3.9996 3.9996 0 0 1 8 12.0077",
    "Facebook" to "M9.101 23.691v-7.98H6.627v-3.667h2.474v-1.58c0-4.085 1.848-5.978 5.858-5.978.401 0 .955.042 1.468.103a8.68 8.68 0 0 1 1.141.195v3.325a8.623 8.623 0 0 0-.653-.036 26.805 26.805 0 0 0-.733-.009c-.707 0-1.259.096-1.675.309a1.686 1.686 0 0 0-.679.622c-.258.42-.374.995-.374 1.752v1.297h3.919l-.386 2.103-.287 1.564h-3.246v8.245C19.396 23.238 24 18.179 24 12.044c0-6.627-5.373-12-12-12s-12 5.373-12 12c0 5.628 3.874 10.35 9.101 11.647Z",
    "TikTok" to "M12.525.02c1.31-.02 2.61-.01 3.91-.02.08 1.53.63 3.09 1.75 4.17 1.12 1.11 2.7 1.62 4.24 1.79v4.03c-1.44-.05-2.89-.35-4.2-.97-.57-.26-1.1-.59-1.62-.93-.01 2.92.01 5.84-.02 8.75-.08 1.4-.54 2.79-1.35 3.94-1.31 1.92-3.58 3.17-5.91 3.21-1.43.08-2.86-.31-4.08-1.03-2.02-1.19-3.44-3.37-3.65-5.71-.02-.5-.03-1-.01-1.49.18-1.9 1.12-3.72 2.58-4.96 1.66-1.44 3.98-2.13 6.15-1.72.02 1.48-.04 2.96-.04 4.44-.99-.32-2.15-.23-3.02.37-.63.41-1.11 1.04-1.36 1.75-.21.51-.15 1.07-.14 1.61.24 1.64 1.82 3.02 3.5 2.87 1.12-.01 2.19-.66 2.77-1.61.19-.33.4-.67.41-1.06.1-1.79.06-3.57.07-5.36.01-4.03-.01-8.05.02-12.07z",
    "X" to "M14.234 10.162 22.977 0h-2.072l-7.591 8.824L7.251 0H.258l9.168 13.343L.258 24H2.33l8.016-9.318L16.749 24h6.993zm-2.837 3.299-.929-1.329L3.076 1.56h3.182l5.965 8.532.929 1.329 7.754 11.09h-3.182z",
    "Reddit" to "M12 0C5.373 0 0 5.373 0 12c0 3.314 1.343 6.314 3.515 8.485l-2.286 2.286C.775 23.225 1.097 24 1.738 24H12c6.627 0 12-5.373 12-12S18.627 0 12 0Zm4.388 3.199c1.104 0 1.999.895 1.999 1.999 0 1.105-.895 2-1.999 2-.946 0-1.739-.657-1.947-1.539v.002c-1.147.162-2.032 1.15-2.032 2.341v.007c1.776.067 3.4.567 4.686 1.363.473-.363 1.064-.58 1.707-.58 1.547 0 2.802 1.254 2.802 2.802 0 1.117-.655 2.081-1.601 2.531-.088 3.256-3.637 5.876-7.997 5.876-4.361 0-7.905-2.617-7.998-5.87-.954-.447-1.614-1.415-1.614-2.538 0-1.548 1.255-2.802 2.803-2.802.645 0 1.239.218 1.712.585 1.275-.79 2.881-1.291 4.64-1.365v-.01c0-1.663 1.263-3.034 2.88-3.207.188-.911.993-1.595 1.959-1.595Zm-8.085 8.376c-.784 0-1.459.78-1.506 1.797-.047 1.016.64 1.429 1.426 1.429.786 0 1.371-.369 1.418-1.385.047-1.017-.553-1.841-1.338-1.841Zm7.406 0c-.786 0-1.385.824-1.338 1.841.047 1.017.634 1.385 1.418 1.385.785 0 1.473-.413 1.426-1.429-.046-1.017-.721-1.797-1.506-1.797Zm-3.703 4.013c-.974 0-1.907.048-2.77.135-.147.015-.241.168-.183.305.483 1.154 1.622 1.964 2.953 1.964 1.33 0 2.47-.81 2.953-1.964.057-.137-.037-.29-.184-.305-.863-.087-1.795-.135-2.769-.135Z",
    "Twitch" to "M11.571 4.714h1.715v5.143H11.57zm4.715 0H18v5.143h-1.714zM6 0L1.714 4.286v15.428h5.143V24l4.286-4.286h3.428L22.286 12V0zm14.571 11.143l-3.428 3.428h-3.429l-3 3v-3H6.857V1.714h13.714Z",
    "Vimeo" to "M23.9765 6.4168c-.105 2.338-1.739 5.5429-4.894 9.6088-3.2679 4.247-6.0258 6.3699-8.2898 6.3699-1.409 0-2.578-1.294-3.553-3.881l-1.9179-7.1138c-.719-2.584-1.488-3.878-2.312-3.878-.179 0-.806.378-1.8809 1.132l-1.129-1.457a315.06 315.06 0 003.501-3.1279c1.579-1.368 2.765-2.085 3.5539-2.159 1.867-.18 3.016 1.1 3.447 3.838.465 2.953.789 4.789.971 5.5069.5389 2.45 1.1309 3.674 1.7759 3.674.502 0 1.256-.796 2.265-2.385 1.004-1.589 1.54-2.797 1.612-3.628.144-1.371-.395-2.061-1.614-2.061-.574 0-1.167.121-1.777.391 1.186-3.8679 3.434-5.7568 6.7619-5.6368 2.4729.06 3.6279 1.664 3.4929 4.7969z",
    "Discord" to "M20.317 4.3698a19.7913 19.7913 0 00-4.8851-1.5152.0741.0741 0 00-.0785.0371c-.211.3753-.4447.8648-.6083 1.2495-1.8447-.2762-3.68-.2762-5.4868 0-.1636-.3933-.4058-.8742-.6177-1.2495a.077.077 0 00-.0785-.037 19.7363 19.7363 0 00-4.8852 1.515.0699.069 0 00-.0321.0277C.5334 9.0458-.319 13.5799.0992 18.0578a.0824.0824 0 00.0312.0561c2.0528 1.5076 4.0413 2.4228 5.9929 3.0294a.0777.0777 0 00.0842-.0276c.4616-.6304.8731-1.2952 1.226-1.9942a.076.076 0 00-.0416-.1057c-.6528-.2476-1.2743-.5495-1.8722-.8923a.077.077 0 01-.0076-.1277c.1258-.0943.2517-.1923.3718-.2914a.0743.0743 0 01.0776-.0105c3.9278 1.7933 8.18 1.7933 12.0614 0a.0739.0739 0 01.0785.0095c.1202.099.246.1981.3728.2924a.077.077 0 01-.0066.1276 12.2986 12.2986 0 01-1.873.8914.076.076 0 00-.0407.1067c.3604.698.7719 1.3628 1.225 1.9932a.076.076 0 00.0842.0286c1.961-.6067 3.9495-1.5219 6.0023-3.0294a.0824.0824 0 00.0313-.0552c.5004-5.177-.8382-9.6739-3.5485-13.6604a.061.061 0 00-.0312-.0286zM8.02 15.3312c-1.1825 0-2.1569-1.0857-2.1569-2.419 0-1.3332.9555-2.4189 2.157-2.4189 1.2108 0 2.1757 1.0952 2.1568 2.419 0 1.3332-.9555 2.4189-2.1569 2.4189zm7.9748 0c-1.1825 0-2.1569-1.0857-2.1569-2.419 0-1.3332.9554-2.4189 2.1569-2.4189 1.2108 0 2.1757 1.0952 2.1568 2.419 0 1.3332-.946 2.4189-2.1568 2.4189Z",
    "WhatsApp" to "M17.472 14.382c-.297-.149-1.758-.867-2.03-.967-.273-.099-.471-.148-.67.15-.197.297-.767.966-.94 1.164-.173.199-.347.223-.644.075-.297-.15-1.255-.463-2.39-1.475-.883-.788-1.48-1.761-1.653-2.059-.173-.297-.018-.458.13-.606.134-.133.298-.347.446-.52.149-.174.198-.298.298-.497.099-.198.05-.371-.025-.52-.075-.149-.669-1.612-.916-2.207-.242-.579-.487-.5-.669-.51-.173-.008-.371-.01-.57-.01-.198 0-.52.074-.792.372-.272.297-1.04 1.016-1.04 2.479 0 1.462 1.065 2.875 1.213 3.074.149.198 2.096 3.2 5.077 4.487.709.306 1.262.489 1.694.625.712.227 1.36.195 1.871.118.571-.085 1.758-.719 2.006-1.413.248-.694.248-1.289.173-1.413-.074-.124-.272-.198-.57-.347m-5.421 7.403h-.004a9.87 9.87 0 01-5.031-1.378l-.361-.214-3.741.982.998-3.648-.235-.374a9.86 9.86 0 01-1.51-5.26c.001-5.45 4.436-9.884 9.888-9.884 2.64 0 5.122 1.03 6.988 2.898a9.825 9.825 0 012.893 6.994c-.003 5.45-4.437 9.884-9.885 9.884m8.413-18.297A11.815 11.815 0 0012.05 0C5.495 0 .16 5.335.157 11.892c0 2.096.547 4.142 1.588 5.945L.057 24l6.305-1.654a11.882 11.882 0 005.683 1.448h.005c6.554 0 11.89-5.335 11.893-11.893a11.821 11.821 0 00-3.48-8.413Z",
    "Telegram" to "M11.944 0A12 12 0 0 0 0 12a12 12 0 0 0 12 12 12 12 0 0 0 12-12A12 12 0 0 0 12 0a12 12 0 0 0-.056 0zm4.962 7.224c.1-.002.321.023.465.14a.506.506 0 0 1 .171.325c.016.093.036.306.02.472-.18 1.898-.962 6.502-1.36 8.627-.168.9-.499 1.201-.82 1.23-.696.065-1.225-.46-1.9-.902-1.056-.693-1.653-1.124-2.678-1.8-1.185-.78-.417-1.21.258-1.91.177-.184 3.247-2.977 3.307-3.23.007-.032.014-.15-.056-.212s-.174-.041-.249-.024c-.106.024-1.793 1.14-5.061 3.345-.48.33-.913.49-1.302.48-.428-.008-1.252-.241-1.865-.44-.752-.245-1.349-.374-1.297-.789.027-.216.325-.437.893-.663 3.498-1.524 5.83-2.529 6.998-3.014 3.332-1.386 4.025-1.627 4.476-1.635z",
    "LinkedIn" to "M20.447 20.452h-3.554v-5.569c0-1.328-.027-3.037-1.852-3.037-1.853 0-2.136 1.445-2.136 2.939v5.667H9.35V9h3.414v1.561h.049c.476-.9 1.637-1.85 3.37-1.85 3.601 0 4.267 2.37 4.267 5.455v6.286ZM5.337 7.433a2.062 2.062 0 1 1 0-4.124 2.062 2.062 0 0 1 0 4.124ZM3.555 20.452h3.56V9h-3.56v11.452ZM22.225 0H1.771C.792 0 0 .774 0 1.729v20.542C0 23.226.792 24 1.771 24h20.451C23.2 24 24 23.226 24 22.271V1.729C24 .774 23.2 0 22.225 0Z"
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
    LinkTubePlatform("Moj", "M", Color(0xFFEE3F72), "https://mojapp.in", "in.mohalla.video"),
    LinkTubePlatform("Josh", "J", Color(0xFFFF6A00), "https://myjosh.in", "com.eterno.shortvideos")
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

    BackHandler(enabled = showNativeTestShort || platformPanelOpen || browserPlatform != null || activeTab == "Open Web" || activeTab == "Profile" || activeTab == "Features") {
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
                if (browserPlatform == null && activeTab != "Open Web" && activeTab != "Features") {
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
                if (browserPlatform == null && activeTab != "Open Web" && activeTab != "Features") {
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
                                        browserPlatform = platform
                                        browserStartUrl = platform.url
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
    val context = LocalContext.current
    val installedAppIcon = remember(platform.appPackage) {
        platform.appPackage?.let { packageName ->
            runCatching { context.packageManager.getApplicationIcon(packageName).toBitmap(96, 96).asImageBitmap() }.getOrNull()
        }
    }
    val brandPath = remember(platform.name) {
        platformBrandPaths[platform.name]?.let { pathData -> runCatching { PathParser().parsePathString(pathData).toPath() }.getOrNull() }
    }
    Column(modifier = Modifier.width(55.dp).clickable(onClick = onClick), horizontalAlignment = Alignment.CenterHorizontally) {
        Surface(modifier = Modifier.size(38.dp), shape = CircleShape, color = platform.color) {
            Box(contentAlignment = Alignment.Center) {
                when {
                    installedAppIcon != null -> Image(bitmap = installedAppIcon, contentDescription = "${platform.name} app icon", modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                    brandPath != null -> Canvas(Modifier.size(23.dp)) { drawPath(path = brandPath, color = Color.White) }
                    else -> Text(platform.symbol, color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.ExtraBold)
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

    Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { viewContext ->
                WebView(viewContext).apply {
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true
                    settings.loadsImagesAutomatically = true
                    settings.useWideViewPort = true
                    settings.loadWithOverviewMode = true
                    settings.allowFileAccess = false
                    settings.allowContentAccess = false
                    settings.javaScriptCanOpenWindowsAutomatically = false
                    settings.mediaPlaybackRequiresUserGesture = false
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) settings.safeBrowsingEnabled = true
                    CookieManager.getInstance().setAcceptCookie(true)
                    CookieManager.getInstance().setAcceptThirdPartyCookies(this, true)
                    webChromeClient = WebChromeClient()
                    webViewClient = object : WebViewClient() {
                        override fun onPageStarted(view: WebView?, url: String?, favicon: android.graphics.Bitmap?) {
                            pageError = false
                        }
                        override fun onPageFinished(view: WebView?, url: String?) {
                            CookieManager.getInstance().flush()
                        }
                        override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                            val scheme = request?.url?.scheme?.lowercase()
                            return scheme != "https" && scheme != "http"
                        }
                        override fun onReceivedError(view: WebView?, request: WebResourceRequest?, error: android.webkit.WebResourceError?) {
                            if (request?.isForMainFrame == true) pageError = true
                        }
                    }
                    webView = this
                    loadUrl(startUrl)
                }
            }
        )

        Surface(
            modifier = Modifier.align(Alignment.TopEnd).padding(8.dp).size(38.dp).clickable(onClick = onBack),
            shape = CircleShape,
            color = Color.White.copy(alpha = 0.94f),
            shadowElevation = 5.dp
        ) {
            Box(contentAlignment = Alignment.Center) {
                Image(
                    painter = painterResource(R.drawable.linktube_mark),
                    contentDescription = "Close ${platform?.name ?: "web"} and return to LinkTube",
                    modifier = Modifier.size(28.dp),
                    contentScale = ContentScale.Fit
                )
            }
        }

        if (!online || pageError) {
            Surface(modifier = Modifier.align(Alignment.Center).padding(22.dp), shape = RoundedCornerShape(16.dp), color = Color.White, shadowElevation = 4.dp) {
                Column(modifier = Modifier.padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(if (!online) "You're offline" else "This page could not load", color = Ink, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(if (!online) "Reconnect to the internet to use this platform." else "Check your connection and try again.", color = Muted, fontSize = 12.sp, textAlign = TextAlign.Center)
                    Text("Retry", color = LinkBlue, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 10.dp).clickable { pageError = false; webView?.reload() })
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
