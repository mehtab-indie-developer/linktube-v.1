package com.zgene.linktube

import android.content.Context
import android.app.DownloadManager
import android.os.Environment
import android.widget.Toast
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
import androidx.activity.enableEdgeToEdge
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
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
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
import coil.request.ImageRequest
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
    // Counts are ordered from 1-star votes through 5-star votes.
    val ratingVotes: List<Int>,
    val connectedPlatforms: List<String>,
    val contentUrl: String? = null,
    val downloadUrl: String? = null,
    val aspectRatio: Float = videoAspectRatioHint(contentUrl),
    val contentCodeOverride: String? = null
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

private val demoVideos = listOf(
    DemoVideo(
        103,
        "Blender",
        "[EMBED TEST] YouTube — Big Buck Bunny",
        "Public external test link • official iframe embed",
        "Platform test",
        "Platform Tests",
        "YouTube",
        "09:56",
        false,
        Color(0xFF1B4B42),
        Color(0xFF4B9E77),
        R.drawable.home_featured,
        R.drawable.home_featured,
        listOf(0, 0, 0, 0, 0),
        listOf("YouTube"),
        contentUrl = "https://youtu.be/YE7VzlLtp-4"
    ),
    DemoVideo(
        201, "Instagram Test", "[EMBED TEST] Instagram — public video post",
        "Public external test link • Instagram embed", "Platform test", "Platform Tests",
        "Instagram", "Test", false,
        Color(0xFF5B244B), Color(0xFFE4405F),
        R.drawable.home_featured, R.drawable.short_creator,
        listOf(0, 0, 0, 0, 0), listOf("Instagram"),
        contentUrl = "https://www.instagram.com/reel/CqA3AkDvGVD/"
    ),
    DemoVideo(
        202, "Facebook Developers", "[EMBED TEST] Facebook — public video",
        "Meta's public embed example • external link", "Platform test", "Platform Tests",
        "Facebook", "Test", false,
        Color(0xFF163D77), Color(0xFF0866FF),
        R.drawable.home_featured, R.drawable.short_creator,
        listOf(0, 0, 0, 0, 0), listOf("Facebook"),
        contentUrl = "https://www.facebook.com/FacebookDevelopers/videos/10152454700553553/"
    ),
    DemoVideo(
        203, "Scout, Suki & Stella", "[EMBED TEST] TikTok — public video",
        "TikTok developer's official embed example • external link", "Platform test", "Platform Tests",
        "TikTok", "00:10", false,
        Color(0xFF111111), Color(0xFF34343A),
        R.drawable.home_featured, R.drawable.short_creator,
        listOf(0, 0, 0, 0, 0), listOf("TikTok"),
        contentUrl = "https://www.tiktok.com/@scout2015/video/6718335390845095173"
    ),
    DemoVideo(
        204, "NASA", "[EMBED TEST] X — public video post",
        "Public external test link • X post embed", "Platform test", "Platform Tests",
        "X", "01:40", false,
        Color(0xFF152538), Color(0xFF4D6E91),
        R.drawable.home_featured, R.drawable.short_creator,
        listOf(0, 0, 0, 0, 0), listOf("X"),
        contentUrl = "https://x.com/NASA/status/2123798314843787300"
    ),
    DemoVideo(
        205, "Vimeo Test", "[EMBED TEST] Vimeo — public video",
        "Vimeo Help Center's player example • external link", "Platform test", "Platform Tests",
        "Vimeo", "Test", false,
        Color(0xFF104D6A), Color(0xFF1AB7EA),
        R.drawable.home_featured, R.drawable.short_creator,
        listOf(0, 0, 0, 0, 0), listOf("Vimeo"),
        contentUrl = "https://vimeo.com/76979871"
    ),
    DemoVideo(
        206, "Reddit Community", "[EMBED TEST] Reddit — public video post",
        "Reddit official embedded post/player • creator pastes the post link", "Platform test", "Platform Tests",
        "Reddit", "Test", false,
        Color(0xFF6A2F13), Color(0xFFFF4500),
        R.drawable.home_featured, R.drawable.short_creator,
        listOf(0, 0, 0, 0, 0), listOf("Reddit"),
        contentUrl = "https://www.reddit.com/r/nextfuckinglevel/comments/mnouq4/learning_to_sing/"
    ),
    DemoVideo(
        207, "Twitch Test", "[WEB FALLBACK TEST] Twitch — public VOD",
        "In-app Twitch page fallback • no dedicated app embed yet", "Platform test", "Platform Tests",
        "Twitch", "Test", false,
        Color(0xFF3D2867), Color(0xFF9146FF),
        R.drawable.home_featured, R.drawable.short_creator,
        listOf(0, 0, 0, 0, 0), listOf("Twitch"),
        contentUrl = "https://www.twitch.tv/videos/1952244075"
    ),
    DemoVideo(
        208, "Moj Test", "[WEB FALLBACK TEST] Moj — public video link",
        "External Moj link • current LinkTube player uses page fallback", "Platform test", "Platform Tests",
        "Moj", "Test", false,
        Color(0xFF6A5113), Color(0xFFFFC21C),
        R.drawable.home_featured, R.drawable.short_creator,
        listOf(0, 0, 0, 0, 0), listOf("Moj"),
        contentUrl = "https://mojapp.in/video/2584755910"
    ),
    DemoVideo(
        209, "Josh Test", "[WEB FALLBACK TEST] Josh — public share link",
        "External Josh share link • current LinkTube player uses page fallback", "Platform test", "Platform Tests",
        "Josh", "Test", false,
        Color(0xFF202124), Color(0xFF4A4D52),
        R.drawable.home_featured, R.drawable.short_creator,
        listOf(0, 0, 0, 0, 0), listOf("Josh"),
        contentUrl = "https://share.myjosh.in/video/78a5b33c-b4e7-446a-8c37-49a7c42c9bed"
    )
)

private data class DemoPlaylist(
    val id: Long,
    val name: String,
    val videoIds: List<Int>,
    val cloudId: String? = null
)

private fun creatorVideosFor(video: DemoVideo): List<DemoVideo> {
    if (!video.contentUrl.isNullOrBlank()) {
        return demoVideos.filter {
            it.creator == video.creator && it.id != video.id &&
                !it.contentUrl.isNullOrBlank() && !it.isShortForm
        }
    }
    val titles = when (video.category) {
        "Gaming" -> listOf(
            "Open World Games With Incredible Graphics",
            "My Complete Gaming Room Tour",
            "10 Games You Should Play This Year",
            "Five Ways to Improve Your Gaming Setup",
            "What Is Coming Next in Gaming?"
        )
        "Music" -> listOf(
            "My Favourite Music Performances",
            "Behind the Scenes in the Studio",
            "Five Songs You Need to Hear",
            "How I Prepare a Live Session",
            "A New Acoustic Performance"
        )
        "Technology" -> listOf(
            "The Best Tech Setup for Everyday Work",
            "Five Useful Gadgets Worth Knowing",
            "My Complete Desk Setup Tour",
            "Technology Trends to Watch",
            "A Simple Guide to New Technology"
        )
        "Animals" -> listOf(
            "The Funniest Pet Moments This Week",
            "A Day With My Favourite Pets",
            "Cute Animals You Need to See",
            "How We Care for Our Pets",
            "More Adorable Pet Discoveries"
        )
        else -> listOf(
            "More From ${video.creator}",
            "Behind the Scenes With ${video.creator}",
            "Five Things You Should Know",
            "A New Video From ${video.creator}",
            "Creator Highlights You May Have Missed"
        )
    }
    val thumbnails = listOf(
        R.drawable.home_featured,
        R.drawable.short_gaming,
        R.drawable.short_creator,
        R.drawable.short_kitten,
        R.drawable.thumbnail_tech
    )
    val viewCounts = listOf("92K views", "76K views", "54K views", "41K views", "38K views")
    val ages = listOf("1 day ago", "3 days ago", "5 days ago", "1 week ago", "2 weeks ago")
    val durations = listOf("8:24", "10:15", "14:02", "6:31", "9:42")
    val votes = listOf(
        listOf(1, 2, 3, 12, 36),
        listOf(1, 4, 10, 28, 19),
        listOf(0, 2, 5, 12, 31),
        listOf(3, 8, 22, 18, 6),
        listOf(1, 5, 13, 25, 17)
    )
    return titles.mapIndexed { index, title ->
        video.copy(
            id = 100000 + video.id * 10 + index,
            title = title,
            views = viewCounts[index],
            age = ages[index],
            duration = durations[index],
            live = false,
            thumbnail = thumbnails[index],
            ratingVotes = votes[index]
        )
    }
}

private data class DemoShort(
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
    val contentCodeOverride: String? = null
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

private val demoShorts = listOf(
    DemoShort(
        102, "BBC Earth", "[EMBED TEST] YouTube Shorts — BBC Earth",
        "Public external test link • YouTube Shorts embed", "Platform test",
        R.drawable.short_creator, R.drawable.short_creator,
        listOf("YouTube"), listOf(0, 0, 0, 0, 0),
        contentUrl = "https://www.youtube.com/shorts/grz0q-EiuyA"
    ),
    DemoShort(
        103, "BBC Earth", "[EMBED TEST] YouTube Shorts — BBC Earth 2",
        "Public external test link • YouTube Shorts embed", "Platform test",
        R.drawable.short_creator, R.drawable.short_creator,
        listOf("YouTube"), listOf(0, 0, 0, 0, 0),
        contentUrl = "https://www.youtube.com/shorts/Lk_oI04WKpg"
    ),
    DemoShort(
        101, "LinkTube Test", "[NATIVE TEST] Direct MP4 — Media3",
        "Direct MP4 test • not a platform upload", "Playback test",
        R.drawable.short_creator, R.drawable.short_creator,
        listOf("LinkTube"), listOf(0, 0, 0, 0, 0),
        contentUrl = "https://test-videos.co.uk/vids/bigbuckbunny/mp4/h264/720/Big_Buck_Bunny_720_10s_1MB.mp4"
    ),
    DemoShort(
        201, "Instagram Test", "[EMBED TEST] Instagram Reels",
        "Public external Reel • Instagram embed", "Platform test",
        R.drawable.short_creator, R.drawable.short_creator,
        listOf("Instagram"), listOf(0, 0, 0, 0, 0),
        contentUrl = "https://www.instagram.com/reel/DLHx_WNoXoY/"
    ),
    DemoShort(
        202, "Facebook Test", "[EMBED TEST] Facebook Reels",
        "Public Meta embed example • external link", "Platform test",
        R.drawable.short_creator, R.drawable.short_creator,
        listOf("Facebook"), listOf(0, 0, 0, 0, 0),
        contentUrl = "https://www.facebook.com/reel/2202394560311119/"
    ),
    DemoShort(
        203, "Scout, Suki & Stella", "[EMBED TEST] TikTok short video",
        "Official TikTok player example • external link", "Platform test",
        R.drawable.short_creator, R.drawable.short_creator,
        listOf("TikTok"), listOf(0, 0, 0, 0, 0),
        contentUrl = "https://www.tiktok.com/@scout2015/video/6718335390845095173"
    ),
    DemoShort(
        204, "Moj Test", "[WEB FALLBACK TEST] Moj short video",
        "Public Moj link • current app uses platform-page fallback", "Platform test",
        R.drawable.short_creator, R.drawable.short_creator,
        listOf("Moj"), listOf(0, 0, 0, 0, 0),
        contentUrl = "https://mojapp.in/@moj/video/3629256923"
    ),
    DemoShort(
        205, "Josh Test", "[WEB FALLBACK TEST] Josh short video",
        "Public share-link test • current app uses platform-page fallback", "Platform test",
        R.drawable.short_creator, R.drawable.short_creator,
        listOf("Josh"), listOf(0, 0, 0, 0, 0),
        contentUrl = "https://share.myjosh.in/video/78a5b33c-b4e7-446a-8c37-49a7c42c9bed"
    ),
    DemoShort(
        206, "NASA", "[EMBED TEST] X — short video post",
        "Public vertical X video • external embed test", "Platform test",
        R.drawable.short_creator, R.drawable.short_creator,
        listOf("X"), listOf(0, 0, 0, 0, 0),
        contentUrl = "https://x.com/NASA/status/2112560723603632217",
        aspectRatio = DEFAULT_SHORT_ASPECT_RATIO
    ),
    DemoShort(
        207, "Vimeo Test", "[EMBED TEST] Vimeo — one-minute short film",
        "Public Vimeo short-film test • external embed", "Platform test",
        R.drawable.short_creator, R.drawable.short_creator,
        listOf("Vimeo"), listOf(0, 0, 0, 0, 0),
        contentUrl = "https://vimeo.com/74510359"
    ),
    DemoShort(
        208, "Reddit Community", "[EMBED TEST] Reddit — short video post",
        "Reddit official embedded post/player • creator pastes the post link", "Platform test",
        R.drawable.short_creator, R.drawable.short_creator,
        listOf("Reddit"), listOf(0, 0, 0, 0, 0),
        contentUrl = "https://www.reddit.com/r/Damnthatsinteresting/comments/n9l5ry/truce_between_insects_each_with_a_line_of_its_own/"
    ),
    DemoShort(
        209, "Twitch Test", "[WEB FALLBACK TEST] Twitch — clip",
        "Short public Twitch clip • in-app page fallback", "Platform test",
        R.drawable.short_creator, R.drawable.short_creator,
        listOf("Twitch"), listOf(0, 0, 0, 0, 0),
        contentUrl = "https://www.twitch.tv/ninja/clip/AcceptableAlluringLorisMcaT-qkHNSM8cqCiyuc1v"
    )
)

private fun DemoVideo.toSavedContent() = LinkTubeSavedContent(
    contentCode = contentCode,
    contentType = "video",
    title = title,
    creatorName = creator,
    sourcePlatform = source,
    duration = duration,
    contentUrl = contentUrl,
    downloadUrl = downloadUrl
)

private fun DemoShort.toSavedContent() = LinkTubeSavedContent(
    contentCode = contentCode,
    contentType = "shot",
    title = title,
    creatorName = creator,
    sourcePlatform = connectedPlatforms.firstOrNull() ?: "LinkTube",
    duration = "",
    contentUrl = contentUrl,
    downloadUrl = downloadUrl
)

private fun DemoVideo.toDemoShort() = DemoShort(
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
    contentCodeOverride = contentCode
)

private fun DemoShort.toDemoVideo() = DemoVideo(
    id = 400_000 + id,
    creator = creator,
    title = title,
    views = views,
    age = age,
    category = "Platform Tests",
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
    contentCodeOverride = contentCode
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        LinkTubeAds.initialize(applicationContext)
        enableEdgeToEdge()
        setContent {
            LinktubeTheme {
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

@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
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

    val playlistPrefs = remember {
        context.getSharedPreferences("linktube_playlists", Context.MODE_PRIVATE)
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
    var pendingVideoTransitionTab by remember { mutableStateOf<String?>(null) }
    var pendingVideoTransitionAction by remember { mutableStateOf<(() -> Unit)?>(null) }
    val runVideoTransition: (String, () -> Unit) -> Unit = { destinationTab, continueToVideo ->
        pendingVideoTransitionTab = destinationTab
        pendingVideoTransitionAction = continueToVideo
        activeTab = "Ad Transition"
    }

    LaunchedEffect(activeTab) {
        if (activeTab == "Ad Transition") {
            delay(180)
            val destinationTab = pendingVideoTransitionTab ?: "Home"
            val continueToVideo = pendingVideoTransitionAction
            val continueOnce = {
                continueToVideo?.invoke()
                activeTab = destinationTab
                pendingVideoTransitionAction = null
                pendingVideoTransitionTab = null
            }
            val activity = linkTubeActivity
            if (activity != null) {
                LinkTubeAds.showInterstitialBetweenVideos(activity, continueOnce)
            } else {
                continueOnce()
            }
        }
    }
    var selectedCategory by remember { mutableStateOf("All") }
    var searchQuery by remember { mutableStateOf("") }
    var videoItems by remember {
        mutableStateOf(demoVideos + demoShorts.filterNot { it.isShortForm }.map { it.toDemoVideo() })
    }
    val aspectRatioOverrides = remember { mutableStateMapOf<String, Float>() }
    val shortFeedItems = remember(videoItems, aspectRatioOverrides.toMap()) {
        val savedShortSamples = demoShorts.map { short ->
            aspectRatioOverrides[short.contentCode]?.let { short.copy(aspectRatio = it) } ?: short
        }.filter { it.isShortForm }
        val portraitVideos = videoItems.filter { it.isShortForm }.map { it.toDemoShort() }
        (savedShortSamples + portraitVideos).distinctBy { it.contentCode }
    }
    var selectedWatchVideo by remember { mutableStateOf<DemoVideo?>(null) }
    var autoPlaySelectedWatchVideo by remember { mutableStateOf(false) }
    var videoSelectionAdActive by remember { mutableStateOf(false) }
    var playlistQueueIds by remember { mutableStateOf<List<Int>>(emptyList()) }
    var playlistQueueIndex by remember { mutableStateOf(-1) }
    var selectedShortIndex by remember { mutableStateOf(0) }
    var pendingShortContentCode by remember { mutableStateOf<String?>(null) }
    var pendingVideoContentCode by remember { mutableStateOf<String?>(null) }
    var watchReturnTab by remember { mutableStateOf("Home") }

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
            autoPlaySelectedWatchVideo = false
            selectedWatchVideo = video
            watchReturnTab = "Home"
            activeTab = "Watch"
            pendingVideoContentCode = null
        }
    }
    val subscribedCreators = remember { mutableStateListOf<String>() }
    var platformPanelOpen by remember { mutableStateOf(false) }
    var showIntro by remember { mutableStateOf(true) }
    var showNativeTestShort by remember { mutableStateOf(false) }
    var browserPlatform by remember { mutableStateOf<LinkTubePlatform?>(null) }
    var browserStartUrl by remember { mutableStateOf("https://www.google.com") }
    var browserReturnTab by remember { mutableStateOf("Home") }
    val likedIds = remember { mutableStateListOf<Int>() }
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val availablePlatforms = platforms + customPlatforms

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
    var creatorStudioContent by remember { mutableStateOf<List<LinkTubeCreatorContent>>(emptyList()) }
    var creatorStudioLoading by remember { mutableStateOf(false) }
    var creatorStudioError by remember { mutableStateOf<String?>(null) }
    var profileDataLoading by remember { mutableStateOf(false) }
    var profileDataError by remember { mutableStateOf<String?>(null) }
    // Keep navigation requests pending while Supabase restores the signed-in session.
    var profileOpenRequested by remember { mutableStateOf(false) }
    var pendingCreatorStudioOpen by remember { mutableStateOf(false) }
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
                val destination = {
                    activeTab = if (creatorBundle.profile?.profileComplete == true) "Profile" else "Profile Setup"
                    platformPanelOpen = false
                }
                val hostActivity = context.linkTubeActivity()
                if (hostActivity != null) {
                    LinkTubeAds.showInterstitialForProfile(hostActivity, destination)
                } else {
                    destination()
                }
            }
        } else {
            accountAuthError = null
            showAccountDialog = true
        }
    }
    val openCreatorStudio: () -> Unit = {
        pendingCreatorStudioOpen = true
        if (!accountAuthReady) {
            profileOpenRequested = true
        } else if (!accountSignedIn) {
            accountAuthError = null
            showAccountDialog = true
        } else if (profileDataLoading) {
            profileOpenRequested = true
        } else if (creatorBundle.profile?.profileComplete == true) {
            pendingCreatorStudioOpen = false
            activeTab = "Creator Studio"
            platformPanelOpen = false
        } else {
            activeTab = "Profile Setup"
            platformPanelOpen = false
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
                    if (distinctIds.isEmpty()) {
                        Toast.makeText(context, "Choose a playlist or create one.", Toast.LENGTH_SHORT).show()
                    } else {
                        distinctIds.forEach { playlistId ->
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
                autoPlaySelectedWatchVideo = false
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

    // Opening a Home video is gated by a full rewarded ad; no navigation occurs without reward.
    val selectHomeVideo: (DemoVideo) -> Unit = { video ->
        val host = linkTubeActivity
        if (host == null) {
            Toast.makeText(context, "Unable to open the rewarded ad.", Toast.LENGTH_SHORT).show()
        } else {
            LinkTubeAds.showRewarded(
                activity = host,
                onRewardEarned = { _, _ ->
                    playlistQueueIds = emptyList()
                    playlistQueueIndex = -1
                    val shortIndex = shortFeedItems.indexOfFirst { it.contentCode == video.contentCode }
                    if (shortIndex >= 0) {
                        selectedShortIndex = shortIndex
                        selectedWatchVideo = null
                        activeTab = "Shorts"
                    } else {
                        autoPlaySelectedWatchVideo = false
                        watchReturnTab = "Home"
                        selectedWatchVideo = video
                        activeTab = "Watch"
                    }
                },
                onDismissedWithoutReward = {
                    Toast.makeText(
                        context,
                        "Complete the rewarded ad to unlock this video.",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            )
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
                                val loaded = LinkTubeProfileStore.load(LinkTubeAuth.client, user.id)
                                creatorBundle = loaded
                                val pendingMode = authPreferences.getString("pending_auth_mode", "") ?: ""
                                val shouldOpenProfile = profileOpenRequested || pendingMode.isNotBlank()
                                profileOpenRequested = false
                                if (loaded.profile?.profileComplete != true) {
                                    activeTab = "Profile Setup"
                                    showAccountDialog = false
                                } else if (pendingCreatorStudioOpen) {
                                    pendingCreatorStudioOpen = false
                                    activeTab = "Creator Studio"
                                    showAccountDialog = false
                                    platformPanelOpen = false
                                } else if (shouldOpenProfile) {
                                    activeTab = "Profile"
                                    showAccountDialog = false
                                    platformPanelOpen = false
                                }
                                accountAuthError = null
                                authPreferences.edit().remove("pending_auth_mode").apply()
                            } catch (error: Exception) {
                                profileDataError = error.message?.take(260) ?: "Could not load your LinkTube profile."
                                accountAuthError = profileDataError
                                if (profileOpenRequested || authPreferences.getString("pending_auth_mode", null) != null) {
                                    activeTab = "Profile Setup"
                                }
                                profileOpenRequested = false
                            } finally {
                                profileDataLoading = false
                            }
                        }
                    } else if ((profileOpenRequested || pendingCreatorStudioOpen) && !profileDataLoading) {
                        profileOpenRequested = false
                        if (pendingCreatorStudioOpen && creatorBundle.profile?.profileComplete == true) {
                            pendingCreatorStudioOpen = false
                            activeTab = "Creator Studio"
                        } else {
                            activeTab = if (creatorBundle.profile?.profileComplete == true) "Profile" else "Profile Setup"
                        }
                        showAccountDialog = false
                    }
                }
                is SessionStatus.NotAuthenticated -> {
                    accountAuthReady = true
                    accountSignedIn = false
                    signedInUser = null
                    creatorBundle = LinkTubeProfileBundle()
                    creatorStudioContent = emptyList()
                    creatorStudioError = null
                    creatorStudioLoading = false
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
            creatorStudioContent = emptyList()
            creatorStudioError = null
            videoSaveLoading = false
            creatorStudioLoading = false
        } else {
            videoSaveLoading = true
            creatorStudioLoading = true
            try {
                reloadVideoCollections(userId)
                creatorStudioContent = LinkTubeCreatorContentStore.load(LinkTubeAuth.client, userId)
                creatorStudioError = null
                videoSaveError = null
            } catch (error: Exception) {
                videoSaveError = error.message?.take(220) ?: "Could not load saved videos."
                creatorStudioError = error.message?.take(220) ?: "Could not load your saved Creator Studio content."
            } finally {
                videoSaveLoading = false
                creatorStudioLoading = false
            }
        }
    }

    LaunchedEffect(Unit) {
        // Keep the intro visible until the vector logo formation has completed.
        delay(3000)
        showIntro = false
    }

    BackHandler(enabled = showNativeTestShort || platformPanelOpen || browserPlatform != null || activeTab == "Open Web" || activeTab == "Profile" || activeTab == "Creator Studio" || activeTab == "Features" || activeTab == "Create" || activeTab == "Search" || activeTab == "Watch" || activeTab == "Shorts" || activeTab == "Profile Setup" || activeTab == "Profile Edit" || activeTab == "Shop Editor" || activeTab == "Playlists" || activeTab == "Watch Later" || activeTab == "Monetization" || activeTab == "LinkTube Pass") {
        when {
            showNativeTestShort -> showNativeTestShort = false
            platformPanelOpen -> platformPanelOpen = false
            browserPlatform != null -> {
                browserPlatform = null
                activeTab = browserReturnTab
            }
            activeTab == "Features" -> activeTab = "Profile"
            activeTab == "Creator Studio" -> activeTab = "Home"
            activeTab == "Profile Setup" -> { pendingCreatorStudioOpen = false; activeTab = "Home" }
            activeTab == "Profile Edit" -> activeTab = "Profile"
            activeTab == "Shop Editor" -> activeTab = "Profile"
            activeTab == "Profile" -> activeTab = "Home"
            activeTab == "Open Web" -> activeTab = "Home"
            activeTab == "Create" -> activeTab = "Home"
            activeTab == "Search" -> activeTab = "Home"
            activeTab == "Watch" -> {
                selectedWatchVideo = null
                autoPlaySelectedWatchVideo = false
                playlistQueueIds = emptyList()
                playlistQueueIndex = -1
                activeTab = watchReturnTab
            }
            activeTab == "Shorts" -> activeTab = "Home"
            activeTab == "Playlists" -> activeTab = "Home"
            activeTab == "Monetization" -> activeTab = "Home"
            activeTab == "LinkTube Pass" -> activeTab = "Home"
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
                        listOf("Home", "Trending", "Shorts", "Subscriptions", "History", "Your Videos", "Watch Later", "Playlists", "Downloads", "Music", "Gaming", "Movies", "Sports", "Education", "Technology", "Reviews", "More", "Profile", "Creator Studio", "Monetization", "LinkTube Pass", "Features", "Platforms", "Settings").forEach { destination ->
                            NavigationDrawerItem(
                                label = { Text(destination, fontWeight = if (activeTab == destination) FontWeight.Bold else FontWeight.Medium) },
                                selected = activeTab == destination,
                                onClick = {
                                    if (destination == "Platforms") {
                                        browserStartUrl = "https://www.google.com"
                                        activeTab = "Open Web"
                                    } else if (destination == "Profile") {
                                        openProfile()
                                    } else if (destination == "Creator Studio") {
                                        openCreatorStudio()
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
                                        "Playlists" -> Icons.Filled.VideoLibrary
                                        "Downloads" -> Icons.Filled.Download
                                        "Music" -> Icons.Filled.MusicNote
                                        "Gaming" -> Icons.Filled.SportsEsports
                                        "Movies" -> Icons.Filled.Movie
                                        "Sports" -> Icons.Filled.EmojiEvents
                                        "Education" -> Icons.Filled.School
                                        "Technology" -> Icons.Filled.Computer
                                        "Reviews" -> Icons.Filled.Star
                                        "Profile" -> Icons.Filled.AccountCircle
                                        "Creator Studio" -> Icons.Filled.TrendingUp
                                        "Monetization" -> Icons.Filled.AccountBalanceWallet
                                        "LinkTube Pass" -> Icons.Filled.Star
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
                if (browserPlatform == null && activeTab != "Open Web" && activeTab != "Features" && activeTab != "Create" && activeTab != "Search" && activeTab != "Watch" && activeTab != "Shorts" && activeTab != "Profile Setup" && activeTab != "Profile Edit" && activeTab != "Shop Editor" && activeTab != "Creator Studio" && activeTab != "Monetization" && activeTab != "LinkTube Pass") {
                    LinkTubeNavigation(
                        selected = activeTab,
                        onSelected = {
                            if (it == "Profile") openProfile()
                            else { activeTab = it; platformPanelOpen = false }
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
                            onBack = {
                                if (activeTab == "Profile Setup") pendingCreatorStudioOpen = false
                                activeTab = if (activeTab == "Profile Edit") "Profile" else "Home"
                            },
                            onSaved = {
                                scope.launch {
                                    try {
                                        creatorBundle = LinkTubeProfileStore.load(LinkTubeAuth.client, user.id)
                                        profileDataError = null
                                        if (pendingCreatorStudioOpen) {
                                            pendingCreatorStudioOpen = false
                                            activeTab = "Creator Studio"
                                        } else {
                                            activeTab = "Profile"
                                        }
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
                            onBack = { activeTab = "Profile" },
                            onSaved = {
                                scope.launch {
                                    try {
                                        creatorBundle = LinkTubeProfileStore.load(LinkTubeAuth.client, user.id)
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
                        LinkTubeVideoWatchScreen(
                            video = watchVideo,
                            autoPlaySelectedVideo = autoPlaySelectedWatchVideo,
                            creatorVideos = creatorVideosFor(watchVideo).filter { !it.contentUrl.isNullOrBlank() },
                            otherVideos = videoItems.filter {
                                it.id != watchVideo.id &&
                                    it.creator != watchVideo.creator &&
                                    !it.isShortForm &&
                                    !it.contentUrl.isNullOrBlank()
                            },
                            availablePlatforms = availablePlatforms,
                            subscribed = watchVideo.creator in subscribedCreators,
                            onBack = {
                                selectedWatchVideo = null
                                autoPlaySelectedWatchVideo = false
                                playlistQueueIds = emptyList()
                                playlistQueueIndex = -1
                                activeTab = watchReturnTab
                            },
                            onSubscribe = {
                                if (watchVideo.creator in subscribedCreators) {
                                    subscribedCreators.remove(watchVideo.creator)
                                } else {
                                    subscribedCreators.add(watchVideo.creator)
                                }
                            },
                            onRate = { stars ->
                                val updatedVideo = watchVideo.copy(
                                    ratingVotes = watchVideo.ratingVotes.mapIndexed { index, count ->
                                        if (index == stars - 1) count + 1 else count
                                    }
                                )
                                videoItems = videoItems.map { if (it.id == updatedVideo.id) updatedVideo else it }
                                selectedWatchVideo = updatedVideo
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
                            }
                        )
                    }

                } else if (activeTab == "Playlists") {
                    if (signedInUser == null) {
                        UniverseAuthRequired(onBack = { activeTab = "Home" })
                    } else {
                        LinkTubeCloudPlaylistsScreen(
                            playlists = cloudPlaylists,
                            onBack = { activeTab = "Home" },
                            onCreatePlaylist = createCloudPlaylist,
                            onDeletePlaylist = deleteCloudPlaylist,
                            onRemoveItem = removeCloudPlaylistItem,
                            onOpenContent = openSavedContent
                        )
                    }
                } else if (activeTab == "Ad Transition") {
                    Box(
                        modifier = Modifier.fillMaxSize().background(PageBackground),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(color = LinkBlue)
                            Spacer(modifier = Modifier.height(12.dp))
                            Text("Opening next video…", color = Ink, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                } else if (activeTab == "Creator Studio") {
                    val user = signedInUser
                    if (user == null) {
                        UniverseAuthRequired(onBack = { activeTab = "Home" })
                    } else {
                        LinkTubeCreatorStudioScreen(
                            profile = creatorBundle.profile,
                            content = creatorStudioContent,
                            loading = creatorStudioLoading,
                            errorMessage = creatorStudioError,
                            onBack = { activeTab = "Home" },
                            onRefresh = {
                                scope.launch {
                                    creatorStudioLoading = true
                                    try {
                                        creatorStudioContent = LinkTubeCreatorContentStore.load(LinkTubeAuth.client, user.id)
                                        creatorStudioError = null
                                    } catch (error: Exception) {
                                        creatorStudioError = error.message?.take(220) ?: "Could not refresh Creator Studio."
                                    } finally {
                                        creatorStudioLoading = false
                                    }
                                }
                            },
                            onCreate = { activeTab = "Create" },
                            onOpenContent = { item ->
                                val playableUrl = item.mediaUrl ?: item.sourceUrl
                                if (playableUrl.isNullOrBlank()) {
                                    Toast.makeText(context, "This upload does not have a playable link.", Toast.LENGTH_SHORT).show()
                                } else {
                                    val creatorName = creatorBundle.profile?.channelName ?: "Creator"
                                    val studioVideo = DemoVideo(
                                        id = item.id.hashCode(),
                                        creator = creatorName,
                                        title = item.title,
                                        views = "Saved in Creator Studio",
                                        age = "Creator upload",
                                        category = if (item.isShort) "Shorts" else "Creator",
                                        source = item.playerPlatform,
                                        duration = "--:--",
                                        live = false,
                                        first = Color(0xFF32205D),
                                        second = Color(0xFF164B77),
                                        thumbnail = R.drawable.home_featured,
                                        avatar = R.drawable.short_creator,
                                        ratingVotes = listOf(0, 0, 0, 0, 0),
                                        connectedPlatforms = listOf(item.playerPlatform),
                                        contentUrl = playableUrl,
                                        aspectRatio = if (item.isShort) (9f / 16f) else (16f / 9f),
                                        contentCodeOverride = item.contentCode
                                    )
                                    playlistQueueIds = emptyList()
                                    playlistQueueIndex = -1
                                    watchReturnTab = "Creator Studio"
                                    selectedWatchVideo = studioVideo
                                    activeTab = "Watch"
                                }
                            }
                        )
                    }
                } else if (activeTab == "Monetization") {
                    if (signedInUser == null) {
                        UniverseAuthRequired(onBack = { activeTab = "Home" })
                    } else {
                        LinkTubeCreatorEarningsDashboard(
                            videos = videoItems.filterNot { it.isShortForm },
                            shorts = shortFeedItems,
                            onBack = { activeTab = "Home" }
                        )
                    }
                } else if (activeTab == "LinkTube Pass") {
                    LinkTubePassScreen(onBack = { activeTab = "Home" })
                } else if (activeTab == "Search") {
                    LinkTubeSearchScreen(
                        query = searchQuery,
                        onQueryChange = { searchQuery = it },
                        videos = videoItems,
                        availablePlatforms = availablePlatforms,
                        onBack = { activeTab = "Home" },
                        onPlatformClick = openPlatform,
                        onVideoClick = { video ->
                            playlistQueueIds = emptyList()
                            playlistQueueIndex = -1
                            val shortIndex = shortFeedItems.indexOfFirst { it.contentCode == video.contentCode }
                            if (shortIndex >= 0) {
                                selectedShortIndex = shortIndex
                                activeTab = "Shorts"
                            } else {
                                autoPlaySelectedWatchVideo = false
                                watchReturnTab = "Search"
                                selectedWatchVideo = video
                                activeTab = "Watch"
                            }
                        }
                    )
                } else if (activeTab == "Profile") {
                    val profile = creatorBundle.profile
                    if (profile == null) {
                        UniverseAuthRequired(onBack = { activeTab = "Home" })
                    } else {
                        LinkTubeCreatorUniverseScreen(
                            profile = profile,
                            links = creatorBundle.links,
                            modules = creatorBundle.modules,
                            products = creatorBundle.products,
                            onBack = { activeTab = "Home" },
                            onEditProfile = { activeTab = "Profile Edit" },
                            onAddProduct = { activeTab = "Shop Editor" },
                            onOpenProduct = { url ->
                                runCatching {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                                }.onFailure {
                                    profileDataError = it.message ?: "Could not open this link."
                                }
                            }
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
                        client = if (LinkTubeAuth.isConfigured) LinkTubeAuth.client else null,
                        userId = signedInUser?.id,
                        creatorProfile = creatorBundle.profile,
                        profileLinks = creatorBundle.links,
                        onBack = { activeTab = "Home" },
                        onPublished = {
                            val creatorId = signedInUser?.id
                            if (creatorId != null) {
                                scope.launch {
                                    creatorStudioLoading = true
                                    try {
                                        creatorStudioContent = LinkTubeCreatorContentStore.load(LinkTubeAuth.client, creatorId)
                                        creatorStudioError = null
                                        activeTab = "Creator Studio"
                                    } catch (error: Exception) {
                                        creatorStudioError = error.message?.take(220)
                                            ?: "Published, but Creator Studio could not refresh."
                                        activeTab = "Creator Studio"
                                    } finally {
                                        creatorStudioLoading = false
                                    }
                                }
                            }
                        }
                    )
                } else {
                    Column(
                        modifier = Modifier.fillMaxSize()
                    ) {
                        LinkTubeHeader(
                            onSearch = { activeTab = "Search"; platformPanelOpen = false },
                            onNotifications = { activeTab = "Notifications" },
                            onProfile = openProfile,
                            profileAvatarUrl = creatorBundle.profile?.avatarUrl
                                ?: signedInUser?.metadataString("avatar_url", "picture"),
                            onMenu = {
                                if (activeTab == "Shorts") {
                                    activeTab = "Home"
                                } else {
                                    scope.launch { if (drawerState.isClosed) drawerState.open() else drawerState.close() }
                                }
                            },
                            isShorts = activeTab == "Shorts"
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
                                val visible = videoItems.filter { video ->
                                    !video.isShortForm && (
                                        selectedCategory == "All" ||
                                            video.category == selectedCategory ||
                                            (selectedCategory == "Trending" && video.views.contains("K"))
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
                                            LinkTubeCompactHomeVideoCard(
                                                video = visible.first(),
                                                availablePlatforms = availablePlatforms,
                                                onPlatformClick = openPlatform,
                                                onSelectClick = selectHomeVideo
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
                                        LinkTubeCompactHomeVideoCard(
                                            video = video,
                                            availablePlatforms = availablePlatforms,
                                            onPlatformClick = openPlatform,
                                            onSelectClick = selectHomeVideo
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
                                    if (page != selectedShortIndex) {
                                        val previousShort = shortFeedItems.getOrNull(selectedShortIndex)
                                        val nextShort = shortFeedItems.getOrNull(page)
                                        val continueToNextShort = { selectedShortIndex = page }
                                        if (previousShort?.contentUrl.isNullOrBlank() && nextShort?.contentUrl.isNullOrBlank()) {
                                            runVideoTransition("Shorts", continueToNextShort)
                                        } else {
                                            continueToNextShort()
                                        }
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
                                playlists = cloudPlaylists,
                                onToggleWatchLater = { toggleWatchLater(it.toSavedContent()) },
                                onSaveToPlaylists = { content, ids, name -> saveContentToPlaylists(content, ids, name) },
                                onDownload = { startDirectVideoDownload(context, it.toSavedContent()) }
                            )
                            "Watch Later" -> {
                                if (signedInUser == null) {
                                    UniverseAuthRequired(onBack = { activeTab = "Home" })
                                } else {
                                    LinkTubeWatchLaterScreen(
                                        savedItems = savedWatchLater,
                                        videos = videoItems.filterNot { it.isShortForm },
                                        shorts = shortFeedItems,
                                        loading = videoSaveLoading,
                                        onBack = { activeTab = "Home" },
                                        onOpenContent = openSavedContent,
                                        onRemove = removeWatchLaterItem
                                    )
                                }
                            }
                            "Create" -> SectionPage("Create", "Share a video link or upload your own content.")
                            "Subscriptions" -> SectionPage("Subscriptions", "Videos and updates from creators you follow.")
                            "Library" -> SectionPage("Library", "History, saved videos and your playlists.")
                            "Open" -> LinkTubeOpenToolsScreen()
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
                if (browserPlatform == null && activeTab != "Open Web" && activeTab != "Features" && activeTab != "Create" && activeTab != "Search" && activeTab != "Watch" && activeTab != "Shorts" && activeTab != "Profile Setup") {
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
                                        openPlatform(platform)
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

        if (showAccountDialog) {
            LinkTubeAccountDialog(
                authReady = accountAuthReady,
                busy = accountAuthBusy,
                errorMessage = accountAuthError,
                onDismiss = {
                    showAccountDialog = false
                    pendingCreatorStudioOpen = false
                    authPreferences.edit().remove("pending_auth_mode").apply()
                },
                onLogin = { startGoogleAuth("login") },
                onCreateAccount = { startGoogleAuth("signup") }
            )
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
    profileAvatarUrl: String?,
    onMenu: () -> Unit,
    isShorts: Boolean = false
) {
    Surface(color = Color.White, shadowElevation = 2.dp) {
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
private fun LinkTubeCategories(selected: String, onSelect: (String) -> Unit) {
    val categories = listOf("All", "Platform Tests", "Gaming", "Music", "Live", "Action", "Education", "Animals", "Technology")
    LazyRow(
        modifier = Modifier.fillMaxWidth().background(Color.White),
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
private fun ShortsCard(short: DemoShort, modifier: Modifier = Modifier) {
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
                    contentDescription = short.title,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else {
                AsyncImage(
                    model = youtubeThumbnailUrl(short.contentUrl),
                    contentDescription = short.title,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }
            Box(
                modifier = Modifier.fillMaxSize().background(
                    Brush.verticalGradient(
                        listOf(Color.Black.copy(alpha = 0.04f), Color.Transparent, Color.Black.copy(alpha = 0.60f))
                    )
                )
            )
            Icon(
                Icons.Filled.PlayArrow,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.align(Alignment.Center).size(31.dp)
            )
            Surface(
                modifier = Modifier.align(Alignment.BottomStart).padding(7.dp),
                shape = RoundedCornerShape(5.dp),
                color = Color.Black.copy(alpha = 0.72f)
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
        Text(
            short.title,
            color = Ink,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            "${short.creator} • ${short.age}",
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
private fun LinkTubeCompactHomeVideoCard(
    video: DemoVideo,
    availablePlatforms: List<LinkTubePlatform>,
    onPlatformClick: (LinkTubePlatform) -> Unit,
    onSelectClick: (DemoVideo) -> Unit
) {
    val selectReflectionTransition = rememberInfiniteTransition()
    val selectReflectionProgress by selectReflectionTransition.animateFloat(
        initialValue = -0.35f,
        targetValue = 1.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1750, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        )
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column {
            // Preserve the existing full-width 16:9 thumbnail and its visual indicators.
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(video.aspectRatio)
                    .clip(RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp))
                    .background(Color.Black)
            ) {
                if (video.contentUrl.isNullOrBlank()) {
                    Image(
                        painter = painterResource(video.thumbnail),
                        contentDescription = "${video.title} thumbnail",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    LinkTubeVideoThumbnail(
                        rawUrl = video.contentUrl,
                        platformName = video.source,
                        contentDescription = "${video.title} thumbnail",
                        modifier = Modifier.fillMaxSize()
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
                    modifier = Modifier.align(Alignment.Center).size(44.dp),
                    shape = CircleShape,
                    color = Color.Black.copy(alpha = 0.38f)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Filled.PlayArrow,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(29.dp)
                        )
                    }
                }
                Column(
                    modifier = Modifier.align(Alignment.TopStart).padding(7.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Surface(shape = RoundedCornerShape(5.dp), color = Color.Black.copy(alpha = 0.62f)) {
                        Text(
                            video.category.uppercase(),
                            color = Color.White,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.4.sp,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                        )
                    }
                    if (video.live) {
                        Surface(shape = RoundedCornerShape(5.dp), color = LinkRed) {
                            Text(
                                "● LIVE",
                                color = Color.White,
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
                Surface(
                    modifier = Modifier.align(Alignment.BottomEnd).padding(6.dp),
                    shape = RoundedCornerShape(4.dp),
                    color = Color.Black.copy(alpha = 0.82f)
                ) {
                    Text(
                        if (video.contentUrl.isNullOrBlank()) video.duration else video.source.uppercase(),
                        color = Color.White,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                    )
                }
            }

            // Compact three-row information area. Only SELECT and platform marks respond to taps.
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(1.dp)
            ) {
                Text(
                    text = video.title,
                    color = Ink,
                    fontSize = 12.sp,
                    lineHeight = 14.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Row(
                    modifier = Modifier.fillMaxWidth().height(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(video.avatar),
                        contentDescription = "${video.creator} avatar",
                        modifier = Modifier
                            .size(18.dp)
                            .clip(CircleShape)
                            .border(1.dp, Color(0xFFE6EAF1), CircleShape),
                        contentScale = ContentScale.Crop
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = video.creator,
                        modifier = Modifier.weight(1f),
                        color = Muted,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (video.creator == "LinkTube Creators") {
                        Icon(
                            Icons.Filled.Verified,
                            contentDescription = "Verified creator",
                            tint = LinkBlue,
                            modifier = Modifier.size(11.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                    }
                    video.topRating?.let { ratingValue ->
                        Text(
                            text = "★".repeat(ratingValue),
                            color = Color(0xFFFFB000),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    } ?: Text(
                        "☆☆☆☆☆",
                        color = Muted,
                        fontSize = 8.sp,
                        maxLines = 1
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = video.views,
                        modifier = Modifier.weight(0.8f),
                        color = Muted,
                        fontSize = 8.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.End
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth().height(21.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f).horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        video.connectedPlatforms
                            .mapNotNull { name ->
                                availablePlatforms.firstOrNull { it.name.equals(name, ignoreCase = true) }
                            }
                            .forEach { platform ->
                                LinkTubeHomePlatformIcon(
                                    platform = platform,
                                    onClick = { onPlatformClick(platform) }
                                )
                            }
                    }
                    Spacer(modifier = Modifier.width(5.dp))
                    Box(
                        modifier = Modifier
                            .width(148.dp)
                            .height(21.dp)
                            .graphicsLayer {
                                scaleY = 1.10f
                                translationY = -2.dp.toPx()
                            }
                            .clip(RoundedCornerShape(7.dp))
                            .background(
                                Brush.horizontalGradient(
                                    listOf(Color(0xFF124C9E), Color(0xFF287FE0))
                                )
                            )
                            .border(
                                0.8.dp,
                                Color(0xFF9CCFFF),
                                RoundedCornerShape(7.dp)
                            )
                            .clickable { onSelectClick(video) },
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val shineWidth = size.width * 0.30f
                            val shineLeft = (size.width + shineWidth) * selectReflectionProgress - shineWidth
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
                        Text(
                            "SELECT  →",
                            color = Color.White,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LinkTubeHomePlatformIcon(
    platform: LinkTubePlatform,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    val imageLoader = PlatformIconImageLoader.get(context)
    Box(
        modifier = Modifier
            .size(19.dp)
            .clip(CircleShape)
            .background(Color(0xFFF1F4F8))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (platform.iconUrl.isNotBlank()) {
            AsyncImage(
                model = platform.iconUrl,
                imageLoader = imageLoader,
                contentDescription = "Open ${platform.name}",
                modifier = Modifier.size(15.dp),
                contentScale = ContentScale.Fit
            )
        } else {
            Icon(
                Icons.Filled.Language,
                contentDescription = "Open ${platform.name}",
                tint = platform.color,
                modifier = Modifier.size(13.dp)
            )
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

@Composable
private fun LinkTubeVideoCard(
    video: DemoVideo,
    availablePlatforms: List<LinkTubePlatform>,
    onPlatformClick: (LinkTubePlatform) -> Unit,
    onVideoClick: (DemoVideo) -> Unit,
    onSelectClick: ((DemoVideo) -> Unit)? = null,
    cardClickable: Boolean = true
) {
    Card(
        modifier = if (cardClickable) Modifier.fillMaxWidth().clickable { onVideoClick(video) } else Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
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
                        contentDescription = "${video.title} thumbnail",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    AsyncImage(
                        model = youtubeThumbnailUrl(video.contentUrl),
                        contentDescription = "${video.title} thumbnail",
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
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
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
                            Icon(Icons.Filled.Verified, contentDescription = "Verified creator", tint = LinkBlue, modifier = Modifier.size(14.dp))
                        }
                    }
                    Text("${video.views}  •  ${video.age}", color = Muted, fontSize = 10.sp, maxLines = 1)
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
                    LinkTubeAnimatedSelectButton(
                        onClick = { onSelectClick(video) },
                        modifier = Modifier.width(148.dp)
                    )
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
            .background(Color(0xFFF1F4F8))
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

@androidx.media3.common.util.UnstableApi
@Composable
private fun LinkTubeVideoWatchScreen(
    video: DemoVideo,
    autoPlaySelectedVideo: Boolean = false,
    creatorVideos: List<DemoVideo>,
    otherVideos: List<DemoVideo>,
    availablePlatforms: List<LinkTubePlatform>,
    subscribed: Boolean,
    onBack: () -> Unit,
    onSubscribe: () -> Unit,
    onRate: (Int) -> Unit,
    onShare: () -> Unit,
    onVideoClick: (DemoVideo) -> Unit,
    onPlatformClick: (LinkTubePlatform) -> Unit,
    onAspectRatioDetected: (Float) -> Unit = {},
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
    onNextVideo: () -> Unit = {}
) {
    var showRatingDialog by remember(video.id) { mutableStateOf(false) }
    var showSavePlaylistDialog by remember(video.id) { mutableStateOf(false) }
    var selectedRating by remember(video.id) { mutableStateOf(0) }
    val watchScrollState = rememberScrollState()

    LaunchedEffect(video.id) {
        watchScrollState.scrollTo(0)
    }

    Column(modifier = Modifier.fillMaxSize().background(PageBackground)) {
        Surface(color = Color.White, shadowElevation = 2.dp) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.size(40.dp)) {
                    Icon(Icons.Filled.ArrowBack, contentDescription = "Back", tint = Ink)
                }
                Image(
                    painter = painterResource(R.drawable.linktube_wordmark),
                    contentDescription = "LinkTube",
                    modifier = Modifier.width(132.dp).height(34.dp),
                    contentScale = ContentScale.Fit
                )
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
                        onAspectRatioDetected = onAspectRatioDetected
                    )
                } else {
                    // Poster fallback for LinkTube-owned demo entries without a playable media URL.
                    Box(modifier = fittedPlayerModifier.background(Color.Black)) {
                Image(
                    painter = painterResource(video.thumbnail),
                    contentDescription = "${video.title} video poster",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier.fillMaxSize().background(
                        Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.12f), Color.Transparent, Color.Black.copy(alpha = 0.55f)))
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
                Row(
                    modifier = Modifier.align(Alignment.BottomStart).fillMaxWidth().padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("▶  00:00", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.width(9.dp))
                    Box(modifier = Modifier.weight(1f).height(3.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.55f))) {
                        Box(modifier = Modifier.fillMaxWidth(0f).fillMaxSize().background(LinkRed))
                    }
                    Spacer(modifier = Modifier.width(9.dp))
                    Text(video.duration, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
                }
            }
        }

        Column(modifier = Modifier.weight(1f).fillMaxWidth().verticalScroll(watchScrollState)) {



            if (playlistPosition != null && playlistSize > 0) {
                Column(
                    modifier = Modifier.fillMaxWidth().background(Color.White).padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("PLAYING FROM PLAYLIST", color = LinkBlue, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
                        Spacer(modifier = Modifier.weight(1f))
                        Text("$playlistPosition / $playlistSize", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = onPreviousVideo,
                            enabled = canGoToPrevious,
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = LinkBlue),
                            contentPadding = PaddingValues(vertical = 9.dp)
                        ) {
                            Icon(Icons.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text("Previous", fontSize = 11.sp)
                        }
                        Button(
                            onClick = onNextVideo,
                            enabled = canGoToNext,
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = LinkRed),
                            contentPadding = PaddingValues(vertical = 9.dp)
                        ) {
                            Text("Next", fontSize = 11.sp)
                            Spacer(modifier = Modifier.width(5.dp))
                            Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                        }
                    }
                    if (!canGoToNext) {
                        Text("Last video in this playlist", color = Muted, fontSize = 9.sp, modifier = Modifier.padding(top = 5.dp))
                    }
                }
            }
            Column(modifier = Modifier.fillMaxWidth().background(Color.White).padding(14.dp)) {
                Text(video.title, color = Ink, fontSize = 17.sp, lineHeight = 23.sp, fontWeight = FontWeight.ExtraBold)
                Spacer(modifier = Modifier.height(5.dp))
                Text("${video.views}  •  Uploaded ${video.age}", color = Muted, fontSize = 11.sp)
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 10.dp)) {
                    RatingStars(rating = video.topRating, fontSize = 17)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        video.topRating?.let { "Most viewers chose $it out of 5 stars" } ?: "Not rated yet",
                        color = Muted,
                        fontSize = 10.sp
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = { selectedRating = 0; showRatingDialog = true },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = LinkRed),
                        contentPadding = PaddingValues(vertical = 10.dp)
                    ) {
                        Icon(Icons.Filled.Star, contentDescription = null, tint = Color.White, modifier = Modifier.size(17.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Rate", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = onShare,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = LinkBlue),
                        contentPadding = PaddingValues(vertical = 10.dp)
                    ) {
                        Icon(Icons.Filled.Share, contentDescription = null, tint = Color.White, modifier = Modifier.size(17.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Share", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(11.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Spacer(modifier = Modifier.weight(1f))
                    IconOnlyActionButton(
                        icon = if (watchLaterSaved) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                        description = if (watchLaterSaved) "Remove from Watch Later" else "Save to Watch Later",
                        selected = watchLaterSaved,
                        onClick = onToggleWatchLater
                    )
                    IconOnlyActionButton(
                        icon = Icons.Filled.VideoLibrary,
                        description = "Save to playlist",
                        onClick = { showSavePlaylistDialog = true }
                    )
                    IconOnlyActionButton(
                        icon = Icons.Filled.Download,
                        description = if (downloadAvailable) "Download video" else "Download unavailable for this source",
                        available = downloadAvailable,
                        onClick = onDownload
                    )
                }
            }

            val creatorPlatformLinks = video.connectedPlatforms.mapNotNull { name ->
                availablePlatforms.firstOrNull { it.name.equals(name, ignoreCase = true) }
            }
            Column(modifier = Modifier.fillMaxWidth().background(Color.White).padding(horizontal = 14.dp, vertical = 12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(video.avatar),
                        contentDescription = "${video.creator} avatar",
                        modifier = Modifier.size(42.dp).clip(CircleShape)
                            .border(2.dp, LinkBlue.copy(alpha = 0.35f), CircleShape),
                        contentScale = ContentScale.Crop
                    )
                    Spacer(modifier = Modifier.width(9.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(video.creator, color = Ink, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            if (video.creator == "LinkTube Creators") {
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(Icons.Filled.Verified, contentDescription = "Verified creator", tint = LinkBlue, modifier = Modifier.size(15.dp))
                            }
                        }
                        Text("Creator on LinkTube", color = Muted, fontSize = 10.sp)
                    }
                    Button(
                        onClick = onSubscribe,
                        shape = RoundedCornerShape(22.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = if (subscribed) LinkBlue else LinkRed),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text(if (subscribed) "Subscribed" else "Subscribe", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
                    }
                    if (creatorPlatformLinks.isNotEmpty()) {
                        Spacer(modifier = Modifier.width(7.dp))
                        Row(
                            modifier = Modifier.width(96.dp).horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            creatorPlatformLinks.forEach { platform ->
                                CompactPlatformLink(platform = platform, onClick = { onPlatformClick(platform) })
                            }
                        }
                    }
                }
            }

            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 13.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("More from ${video.creator}", color = Ink, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("${creatorVideos.take(5).size} videos", color = LinkBlue, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(9.dp))
                creatorVideos.take(5).forEach { related ->
                    LinkTubeVideoCard(
                        video = related,
                        availablePlatforms = availablePlatforms,
                        onPlatformClick = onPlatformClick,
                        onVideoClick = onVideoClick,
                        onSelectClick = onVideoClick,
                        cardClickable = false
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                }
            }

            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp)) {
                Text("All Library", color = Ink, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                Spacer(modifier = Modifier.height(9.dp))
                otherVideos.forEach { other ->
                    LinkTubeVideoCard(
                        video = other,
                        availablePlatforms = availablePlatforms,
                        onPlatformClick = onPlatformClick,
                        onVideoClick = onVideoClick,
                        onSelectClick = onVideoClick,
                        cardClickable = false
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

        }
        LinkTubeBannerAd(modifier = Modifier.fillMaxWidth())
    }

    if (showSavePlaylistDialog) {
        SaveToPlaylistDialog(
            title = video.title,
            playlists = playlists,
            onDismiss = { showSavePlaylistDialog = false },
            onSave = { selectedIds, newName ->
                onSaveToPlaylists(selectedIds, newName)
                showSavePlaylistDialog = false
            }
        )
    }

    if (showRatingDialog) {
        AlertDialog(
            onDismissRequest = { showRatingDialog = false },
            containerColor = Color.White,
            title = { Text("Rate this video", color = Ink, fontWeight = FontWeight.ExtraBold) },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("How many stars would you give this video?", color = Muted, fontSize = 12.sp, textAlign = TextAlign.Center)
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(3.dp), verticalAlignment = Alignment.CenterVertically) {
                        (1..5).forEach { stars ->
                            Text(
                                if (selectedRating >= stars) "★" else "☆",
                                color = if (selectedRating >= stars) LinkRed else Color(0xFF9AA4B2),
                                fontSize = 31.sp,
                                modifier = Modifier.clickable { selectedRating = stars }.padding(2.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(5.dp))
                    Text(
                        if (selectedRating == 0) "Select 1 to 5 stars" else "$selectedRating out of 5 selected",
                        color = if (selectedRating == 0) Muted else LinkBlue,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onRate(selectedRating)
                        showRatingDialog = false
                    },
                    enabled = selectedRating in 1..5,
                    colors = ButtonDefaults.buttonColors(containerColor = LinkRed)
                ) {
                    Text("Submit rating", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showRatingDialog = false }) {
                    Text("Cancel", color = LinkBlue)
                }
            }
        )
    }
}



@Composable
private fun LinkTubeYouTubeAdPlacementTestPreview(
    progress: Float,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.padding(horizontal = 12.dp, vertical = 10.dp),
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        shadowElevation = 2.dp,
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE5EAF2))
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(11.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "SPONSORED",
                    color = LinkBlue,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.9.sp
                )
                Spacer(modifier = Modifier.weight(1f))
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = Color(0xFFEAF1FF)
                ) {
                    Text(
                        "TEST PREVIEW",
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        color = LinkBlue,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.4.sp
                    )
                }
            }

            Text(
                "LinkTube video ad placement",
                color = Ink,
                fontSize = 13.sp,
                fontWeight = FontWeight.ExtraBold
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(Color(0xFF101B38), Color(0xFF174A91), Color(0xFF542B68))
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Surface(
                        modifier = Modifier.size(48.dp),
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.17f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.48f))
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Filled.PlayArrow,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(31.dp)
                            )
                        }
                    }
                    Text(
                        "VIDEO AD PREVIEW",
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.sp
                    )
                    Text(
                        "Separate LinkTube ad area",
                        color = Color.White.copy(alpha = 0.78f),
                        fontSize = 9.sp
                    )
                }

                Row(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("00:00", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(3.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.35f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(progress.coerceIn(0f, 1f))
                                .height(3.dp)
                                .background(Color(0xFF7DB2FF))
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        "00:${(15f * (1f - progress.coerceIn(0f, 1f))).toInt().toString().padStart(2, '0')}",
                        color = Color.White,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(9.dp))
                    Text("MUTED", color = Color.White, fontSize = 8.sp, fontWeight = FontWeight.ExtraBold)
                }
            }

            Text(
                "Layout test only. No ad is being requested, played or counted.",
                color = Muted,
                fontSize = 9.sp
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
        colors = CardDefaults.cardColors(containerColor = Color.White),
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
        Surface(color = Color.White, shadowElevation = 2.dp) {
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
            modifier = Modifier.fillMaxWidth().background(Color.White).padding(horizontal = 12.dp, vertical = 10.dp),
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
                                views = short.views,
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
                            colors = CardDefaults.cardColors(containerColor = Color.White)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("VIDEOS", color = Muted, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold)
                                Text("₹11,250*", color = Ink, fontSize = 19.sp, fontWeight = FontWeight.ExtraBold)
                            }
                        }
                        Card(
                            modifier = Modifier.weight(1f),
                            colors = CardDefaults.cardColors(containerColor = Color.White)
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
                        colors = CardDefaults.cardColors(containerColor = Color.White)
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
                        colors = CardDefaults.cardColors(containerColor = Color.White)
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
private fun LinkTubePlaylistsScreen(
    playlists: List<DemoPlaylist>,
    videos: List<DemoVideo>,
    onBack: () -> Unit,
    onCreatePlaylist: (String) -> Unit,
    onAddVideos: (Long, List<Int>) -> Unit,
    onDeletePlaylist: (Long) -> Unit,
    onMoveVideo: (Long, Int, Int) -> Unit,
    onPlayAll: (List<Int>) -> Unit,
    onVideoClick: (DemoVideo) -> Unit
) {
    var selectedPlaylistId by remember { mutableStateOf<Long?>(null) }
    var showCreateDialog by remember { mutableStateOf(false) }
    var showAddVideosDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var pendingDeletePlaylistId by remember { mutableStateOf<Long?>(null) }
    var playlistName by remember { mutableStateOf("") }
    val selectedPlaylist = playlists.firstOrNull { it.id == selectedPlaylistId }
    val selectedVideos = selectedPlaylist?.videoIds?.mapNotNull { id ->
        videos.firstOrNull { it.id == id }
    } ?: emptyList()

    Column(modifier = Modifier.fillMaxSize().background(PageBackground)) {
        Surface(color = Color.White, shadowElevation = 2.dp) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = {
                        if (selectedPlaylistId != null) selectedPlaylistId = null else onBack()
                    },
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(Icons.Filled.ArrowBack, contentDescription = "Back", tint = Ink)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        selectedPlaylist?.name ?: "My Playlists",
                        color = Ink,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        if (selectedPlaylist == null) "Your saved video collections"
                        else "${selectedVideos.size} videos",
                        color = Muted,
                        fontSize = 10.sp
                    )
                }
                if (selectedPlaylist == null) {
                    IconButton(onClick = { playlistName = ""; showCreateDialog = true }) {
                        Icon(Icons.Filled.Add, contentDescription = "Create playlist", tint = LinkRed)
                    }
                } else {
                    IconButton(
                        onClick = {
                            pendingDeletePlaylistId = selectedPlaylist.id
                            showDeleteDialog = true
                        }
                    ) {
                        Icon(Icons.Filled.Delete, contentDescription = "Delete playlist", tint = LinkRed)
                    }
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
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Create your first playlist", color = Ink, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("Collect videos and play them in your chosen order.", color = Muted, fontSize = 12.sp, textAlign = TextAlign.Center)
                    Spacer(modifier = Modifier.height(15.dp))
                    Button(
                        onClick = { playlistName = ""; showCreateDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = LinkRed)
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Create Playlist")
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        Button(
                            onClick = { playlistName = ""; showCreateDialog = true },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = LinkRed),
                            contentPadding = PaddingValues(vertical = 11.dp)
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Create Playlist")
                        }
                    }
                    items(playlists, key = { it.id }) { playlist ->
                        val firstVideo = playlist.videoIds.firstNotNullOfOrNull { id ->
                            videos.firstOrNull { it.id == id }
                        }
                        Card(
                            modifier = Modifier.fillMaxWidth().clickable { selectedPlaylistId = playlist.id },
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier.size(width = 112.dp, height = 72.dp)
                                        .clip(RoundedCornerShape(9.dp))
                                        .background(Brush.linearGradient(listOf(LinkBlue, LinkRed))),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (firstVideo != null) {
                                        Image(
                                            painter = painterResource(firstVideo.thumbnail),
                                            contentDescription = null,
                                            modifier = Modifier.fillMaxSize(),
                                            contentScale = ContentScale.Crop
                                        )
                                    } else {
                                        Icon(Icons.Filled.VideoLibrary, contentDescription = null, tint = Color.White, modifier = Modifier.size(30.dp))
                                    }
                                    Surface(
                                        modifier = Modifier.align(Alignment.BottomEnd).padding(4.dp),
                                        shape = RoundedCornerShape(4.dp),
                                        color = Color.Black.copy(alpha = 0.72f)
                                    ) {
                                        Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = Color.White, modifier = Modifier.padding(3.dp).size(15.dp))
                                    }
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(playlist.name, color = Ink, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text("${playlist.videoIds.size} videos", color = Muted, fontSize = 11.sp)
                                    Text("Open playlist", color = LinkBlue, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 4.dp))
                                }
                                IconButton(
                                    onClick = {
                                        pendingDeletePlaylistId = playlist.id
                                        showDeleteDialog = true
                                    }
                                ) {
                                    Icon(Icons.Filled.Delete, contentDescription = "Delete ${playlist.name}", tint = LinkRed)
                                }
                                Icon(Icons.Filled.ArrowBack, contentDescription = null, tint = Muted, modifier = Modifier.graphicsLayer(rotationZ = 180f).size(18.dp))
                            }
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                item {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF243B62))
                    ) {
                        Column(modifier = Modifier.fillMaxWidth().padding(15.dp)) {
                            Text(selectedPlaylist.name, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                            Text("${selectedVideos.size} videos · Saved on this device", color = Color.White.copy(alpha = 0.82f), fontSize = 11.sp, modifier = Modifier.padding(top = 4.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(top = 14.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = { onPlayAll(selectedVideos.map { it.id }) },
                                    enabled = selectedVideos.isNotEmpty(),
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.buttonColors(containerColor = LinkRed),
                                    contentPadding = PaddingValues(vertical = 9.dp)
                                ) {
                                    Icon(Icons.Filled.PlayArrow, contentDescription = null)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Play All", fontSize = 11.sp)
                                }
                                Button(
                                    onClick = { showAddVideosDialog = true },
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.buttonColors(containerColor = LinkBlue),
                                    contentPadding = PaddingValues(vertical = 9.dp)
                                ) {
                                    Icon(Icons.Filled.Add, contentDescription = null)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Add Videos", fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }
                if (selectedVideos.isEmpty()) {
                    item {
                        Text(
                            "This playlist is empty. Tap Add Videos to start building it.",
                            color = Muted,
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth().padding(22.dp)
                        )
                    }
                } else {
                    items(selectedVideos.mapIndexed { index, video -> index to video }, key = { it.second.id }) { item ->
                        val index = item.first
                        val video = item.second
                        Card(
                            modifier = Modifier.fillMaxWidth().clickable { onVideoClick(video) },
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White)
                        ) {
                            Row(modifier = Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                Image(
                                    painter = painterResource(video.thumbnail),
                                    contentDescription = null,
                                    modifier = Modifier.size(width = 116.dp, height = 68.dp).clip(RoundedCornerShape(8.dp)),
                                    contentScale = ContentScale.Crop
                                )
                                Spacer(modifier = Modifier.width(9.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(video.title, color = Ink, fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                    Text("${video.creator} · ${video.duration}", color = Muted, fontSize = 9.sp, modifier = Modifier.padding(top = 4.dp))
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        "↑",
                                        color = if (index > 0) LinkBlue else Muted,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        modifier = Modifier.clickable(enabled = index > 0) {
                                            selectedPlaylist?.let { onMoveVideo(it.id, index, index - 1) }
                                        }.padding(horizontal = 5.dp, vertical = 1.dp)
                                    )
                                    Text(
                                        "↓",
                                        color = if (index < selectedVideos.lastIndex) LinkBlue else Muted,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        modifier = Modifier.clickable(enabled = index < selectedVideos.lastIndex) {
                                            selectedPlaylist?.let { onMoveVideo(it.id, index, index + 1) }
                                        }.padding(horizontal = 5.dp, vertical = 1.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            containerColor = Color.White,
            title = { Text("Create playlist", color = Ink, fontWeight = FontWeight.ExtraBold) },
            text = {
                OutlinedTextField(
                    value = playlistName,
                    onValueChange = { playlistName = it },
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
                ) {
                    Text("Create", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreateDialog = false }) {
                    Text("Cancel", color = LinkBlue)
                }
            }
        )
    }

    val pendingDeletePlaylist = playlists.firstOrNull { it.id == pendingDeletePlaylistId }
    if (showDeleteDialog && pendingDeletePlaylist != null) {
        AlertDialog(
            onDismissRequest = {
                showDeleteDialog = false
                pendingDeletePlaylistId = null
            },
            containerColor = Color.White,
            title = { Text("Delete playlist?", color = Ink, fontWeight = FontWeight.ExtraBold) },
            text = {
                Text(
                    "Delete \"${pendingDeletePlaylist.name}\"? The playlist will be removed, but the videos themselves will not be deleted.",
                    color = Muted,
                    fontSize = 12.sp
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeletePlaylist(pendingDeletePlaylist.id)
                        if (selectedPlaylistId == pendingDeletePlaylist.id) {
                            selectedPlaylistId = null
                        }
                        showDeleteDialog = false
                        pendingDeletePlaylistId = null
                    }
                ) {
                    Text("Delete Playlist", color = LinkRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        pendingDeletePlaylistId = null
                    }
                ) {
                    Text("Cancel", color = LinkBlue)
                }
            }
        )
    }

    if (showAddVideosDialog && selectedPlaylist != null) {
        val selectedIds = remember(selectedPlaylist.id) { mutableStateListOf<Int>() }
        AlertDialog(
            onDismissRequest = { showAddVideosDialog = false },
            containerColor = Color.White,
            title = { Text("Add videos", color = Ink, fontWeight = FontWeight.ExtraBold) },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    videos.forEach { video ->
                        val alreadyAdded = video.id in selectedPlaylist.videoIds
                        val isSelected = video.id in selectedIds
                        Row(
                            modifier = Modifier.fillMaxWidth()
                                .clickable(enabled = !alreadyAdded) {
                                    if (isSelected) selectedIds.remove(video.id) else selectedIds.add(video.id)
                                }
                                .padding(vertical = 9.dp, horizontal = 3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                if (alreadyAdded) "✓" else if (isSelected) "✓" else "+",
                                color = if (alreadyAdded || isSelected) LinkRed else LinkBlue,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.width(28.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(video.title, color = Ink, fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                Text(if (alreadyAdded) "Already in playlist" else video.creator, color = Muted, fontSize = 9.sp)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onAddVideos(selectedPlaylist.id, selectedIds.toList())
                        selectedIds.clear()
                        showAddVideosDialog = false
                    },
                    enabled = selectedIds.isNotEmpty(),
                    colors = ButtonDefaults.buttonColors(containerColor = LinkRed)
                ) {
                    Text("Add selected", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedIds.clear(); showAddVideosDialog = false }) {
                    Text("Cancel", color = LinkBlue)
                }
            }
        )
    }
}


@Composable
private fun LinkTubeSearchScreen(
    query: String,
    onQueryChange: (String) -> Unit,
    videos: List<DemoVideo>,
    availablePlatforms: List<LinkTubePlatform>,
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
            val fields = listOf(video.title, video.creator, video.category, video.source) + video.connectedPlatforms
            queryTerms.all { term -> fields.any { it.contains(term, ignoreCase = true) } }
        }
    }
    val keyboardController = LocalSoftwareKeyboardController.current

    Column(modifier = Modifier.fillMaxSize().background(PageBackground)) {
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
                        "Find videos, creators and connected platforms.",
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
                    LinkTubeVideoCard(
                        video = video,
                        availablePlatforms = availablePlatforms,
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
    val brandImageLoader = PlatformIconImageLoader.get(context)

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
            Triple("Open", Icons.Filled.Apps, "Open")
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


internal fun isShortPagePlaybackActive(
    page: Int,
    settledPage: Int,
    isScrollInProgress: Boolean
): Boolean {
    if (isScrollInProgress) return false
    return page == settledPage
}

@androidx.media3.common.util.UnstableApi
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
    val selectedRatings = remember { mutableStateMapOf<Int, Int>() }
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
            beyondViewportPageCount = 0
        ) { page ->
            val short = shorts[page]
            val isActiveShortPage = isShortPagePlaybackActive(
                page = page,
                settledPage = pagerState.settledPage,
                isScrollInProgress = pagerState.isScrollInProgress
            )
            val pageSelectedRating = selectedRatings[short.id] ?: 0
            var sliderRating by remember(short.id) {
                mutableStateOf((pageSelectedRating.takeIf { it in 1..5 } ?: 1).toFloat())
            }
            var ratingTouched by remember(short.id) { mutableStateOf(pageSelectedRating in 1..5) }
            val animatedRating by animateFloatAsState(
                targetValue = if (ratingTouched) sliderRating else pageSelectedRating.toFloat(),
                animationSpec = tween(160),
                label = "short-rating-stars"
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
                            colorStops = arrayOf(
                                0.0f to Color.Black.copy(alpha = 0.12f),
                                0.38f to Color.Transparent,
                                0.62f to Color.Black.copy(alpha = 0.18f),
                                1.0f to Color.Black.copy(alpha = 0.91f)
                            )
                        )
                    )
                )
                Surface(
                    modifier = Modifier.align(Alignment.TopEnd).padding(12.dp),
                    shape = RoundedCornerShape(15.dp),
                    color = Color.Black.copy(alpha = 0.48f)
                ) {
                    Text("${page + 1} / ${shorts.size}", color = Color.White, fontSize = 10.sp,
                        fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp))
                }
                Column(
                    modifier = Modifier.align(Alignment.CenterEnd).padding(end = 12.dp, top = 54.dp),
                    verticalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    IconOnlyActionButton(
                        icon = if (short.contentCode in savedContentCodes) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                        description = if (short.contentCode in savedContentCodes) "Remove Shot from Watch Later" else "Save Shot to Watch Later",
                        selected = short.contentCode in savedContentCodes,
                        dark = true,
                        onClick = { onToggleWatchLater(short) }
                    )
                    IconOnlyActionButton(
                        icon = Icons.Filled.VideoLibrary,
                        description = "Save Shot to playlist",
                        dark = true,
                        onClick = { playlistShort = short }
                    )
                    IconOnlyActionButton(
                        icon = Icons.Filled.Download,
                        description = if (short.downloadUrl.isNullOrBlank()) "Download unavailable for this Shot" else "Download Shot",
                        available = !short.downloadUrl.isNullOrBlank(),
                        dark = true,
                        onClick = { onDownload(short) }
                    )
                }
                Icon(
                    Icons.Filled.PlayArrow,
                    contentDescription = "Short video preview",
                    tint = Color.White.copy(alpha = 0.94f),
                    modifier = Modifier.align(Alignment.Center).size(54.dp)
                )
                Column(
                    modifier = Modifier.align(Alignment.BottomStart).fillMaxWidth(0.60f)
                        .padding(start = 14.dp, end = 4.dp, bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(short.avatar),
                            contentDescription = "${short.creator} profile",
                            modifier = Modifier.size(43.dp).clip(CircleShape).border(2.dp, Color.White, CircleShape),
                            contentScale = ContentScale.Crop
                        )
                        Spacer(modifier = Modifier.width(9.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(short.creator, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1)
                            Text("${short.views}  •  ${short.age}", color = Color.White.copy(alpha = 0.85f), fontSize = 10.sp)
                        }
                    }
                    Text(
                        short.title,
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                        lineHeight = 19.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    val creatorPlatforms = short.connectedPlatforms.mapNotNull { name ->
                        availablePlatforms.firstOrNull { it.name.equals(name, ignoreCase = true) }
                    }
                    if (creatorPlatforms.isNotEmpty()) {
                        Row(
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            creatorPlatforms.forEach { platform ->
                                CompactPlatformLink(platform = platform, onClick = { onPlatformClick(platform) })
                            }
                        }
                    }
                }
            }

            Box(modifier = Modifier.fillMaxSize()) {
                Surface(
                    modifier = Modifier.align(Alignment.BottomEnd)
                        .padding(end = 12.dp, bottom = 13.dp)
                        .width(154.dp),
                shape = RoundedCornerShape(18.dp),
                color = Color.Black.copy(alpha = 0.62f),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.22f))
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        if (pageSelectedRating in 1..5) "YOUR RATING" else "SLIDE TO RATE",
                        color = Color.White.copy(alpha = 0.88f),
                        fontSize = 8.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.8.sp
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        (1..5).forEach { star ->
                            val starColor by animateColorAsState(
                                targetValue = if (animatedRating >= star) Color(0xFFFFC83D) else Color.White.copy(alpha = 0.38f),
                                animationSpec = tween(120),
                                label = "reel-star-color-$star"
                            )
                            Text(
                                "★",
                                color = starColor,
                                fontSize = 19.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                    }
                    Slider(
                        value = sliderRating,
                        onValueChange = {
                            sliderRating = it
                            ratingTouched = true
                        },
                        onValueChangeFinished = {
                            val finalRating = sliderRating.toInt().coerceIn(1, 5)
                            selectedRatings[short.id] = finalRating
                            sliderRating = finalRating.toFloat()
                            ratingTouched = true
                        },
                        valueRange = 1f..5f,
                        steps = 0,
                        modifier = Modifier.fillMaxWidth().height(27.dp),
                        colors = SliderDefaults.colors(
                            thumbColor = Color.White,
                            activeTrackColor = Color(0xFFFFC83D),
                            inactiveTrackColor = Color.White.copy(alpha = 0.35f),
                            activeTickColor = Color(0xFFFFC83D),
                            inactiveTickColor = Color.White.copy(alpha = 0.4f)
                        )
                    )
                    Text(
                        if (ratingTouched) "${sliderRating.toInt().coerceIn(1, 5)} / 5 stars" else "Move the slider",
                        color = Color.White.copy(alpha = 0.9f),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
            }
            } else {
                YouTubeShortFeedPage(
                    short = short,
                    isActive = isActiveShortPage,
                    pageNumber = page + 1,
                    totalPages = shorts.size,
                    sliderRating = sliderRating,
                    ratingTouched = ratingTouched,
                    animatedRating = animatedRating,
                    availablePlatforms = availablePlatforms,
                    saved = short.contentCode in savedContentCodes,
                    downloadAvailable = !short.downloadUrl.isNullOrBlank(),
                    onRatingChange = {
                        sliderRating = it
                        ratingTouched = true
                    },
                    onRatingFinished = {
                        val finalRating = sliderRating.toInt().coerceIn(1, 5)
                        selectedRatings[short.id] = finalRating
                        sliderRating = finalRating.toFloat()
                        ratingTouched = true
                    },
                    onToggleWatchLater = { onToggleWatchLater(short) },
                    onSaveToPlaylist = { playlistShort = short },
                    onDownload = { onDownload(short) },
                    onPlatformClick = onPlatformClick,
                    onAspectRatioDetected = { ratio -> onAspectRatioDetected(short, ratio) }
                )
            }
        }

        // Persistent small anchored banner below the Shorts player.
        LinkTubeBannerAd(modifier = Modifier.fillMaxWidth())
    }
    playlistShort?.let { short ->
        SaveToPlaylistDialog(
            title = short.title,
            playlists = playlists,
            onDismiss = { playlistShort = null },
            onSave = { ids, newName ->
                onSaveToPlaylists(short.toSavedContent(), ids, newName)
                playlistShort = null
            }
        )
    }
}


@androidx.media3.common.util.UnstableApi
@Composable
private fun YouTubeShortFeedPage(
    short: DemoShort,
    isActive: Boolean,
    pageNumber: Int,
    totalPages: Int,
    sliderRating: Float,
    ratingTouched: Boolean,
    animatedRating: Float,
    availablePlatforms: List<LinkTubePlatform>,
    saved: Boolean,
    downloadAvailable: Boolean,
    onRatingChange: (Float) -> Unit,
    onRatingFinished: () -> Unit,
    onToggleWatchLater: () -> Unit,
    onSaveToPlaylist: () -> Unit,
    onDownload: () -> Unit,
    onPlatformClick: (LinkTubePlatform) -> Unit,
    onAspectRatioDetected: (Float) -> Unit = {}
) {
    Column(
        modifier = Modifier.fillMaxSize().background(Color(0xFF08090D)),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        BoxWithConstraints(
            modifier = Modifier.fillMaxWidth().weight(1f),
            contentAlignment = Alignment.Center
        ) {
            val availableRatio = if (maxHeight.value > 0f) maxWidth.value / maxHeight.value else short.aspectRatio
            val playerModifier = if (availableRatio > short.aspectRatio) {
                Modifier.fillMaxHeight().aspectRatio(short.aspectRatio)
            } else {
                Modifier.fillMaxWidth().aspectRatio(short.aspectRatio)
            }
            if (isActive) {
                LinkTubeVideoPlayer(
                    url = short.contentUrl.orEmpty(),
                    modifier = playerModifier,
                    autoPlay = true,
                    onAspectRatioDetected = onAspectRatioDetected
                )
            } else {
                LinkTubeVideoThumbnail(
                    rawUrl = short.contentUrl,
                    platformName = short.connectedPlatforms.firstOrNull() ?: "Video",
                    contentDescription = short.title,
                    modifier = playerModifier
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "SHORT $pageNumber / $totalPages",
                color = Color.White.copy(alpha = 0.76f),
                fontSize = 9.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.8.sp
            )
            Spacer(modifier = Modifier.weight(1f))
            Text(
                short.creator,
                color = Color.White,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
        }
        Text(
            short.title,
            color = Color.White,
            fontSize = 13.sp,
            fontWeight = FontWeight.ExtraBold,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp)
        )
        Text(
            "Embedded source player · original platform controls",
            color = Color.White.copy(alpha = 0.66f),
            fontSize = 9.sp,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp)
        )
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconOnlyActionButton(
                icon = if (saved) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                description = if (saved) "Remove from Watch Later" else "Save to Watch Later",
                selected = saved,
                onClick = onToggleWatchLater
            )
            IconOnlyActionButton(
                icon = Icons.Filled.VideoLibrary,
                description = "Save Short to playlist",
                onClick = onSaveToPlaylist
            )
            IconOnlyActionButton(
                icon = Icons.Filled.Download,
                description = if (downloadAvailable) "Download Short" else "Download unavailable for this source",
                available = downloadAvailable,
                onClick = onDownload
            )
            Spacer(modifier = Modifier.weight(1f))
            Text("Swipe for next Short", color = Color.White.copy(alpha = 0.65f), fontSize = 9.sp)
        }
        val creatorPlatforms = short.connectedPlatforms.mapNotNull { name ->
            availablePlatforms.firstOrNull { it.name.equals(name, ignoreCase = true) }
        }
        if (creatorPlatforms.isNotEmpty()) {
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                creatorPlatforms.forEach { platform ->
                    CompactPlatformLink(platform = platform, onClick = { onPlatformClick(platform) })
                }
            }
        }
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 3.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Text(
                if (ratingTouched) "YOUR RATING" else "SLIDE TO RATE",
                color = Color.White.copy(alpha = 0.85f),
                fontSize = 8.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.8.sp
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                (1..5).forEach { star ->
                    val starColor by animateColorAsState(
                        targetValue = if (animatedRating >= star) Color(0xFFFFC83D) else Color.White.copy(alpha = 0.38f),
                        animationSpec = tween(120),
                        label = "youtube-short-rating-star-$star"
                    )
                    Text("★", color = starColor, fontSize = 18.sp, fontWeight = FontWeight.Black)
                }
            }
            Slider(
                value = sliderRating,
                onValueChange = onRatingChange,
                onValueChangeFinished = onRatingFinished,
                valueRange = 1f..5f,
                steps = 0,
                modifier = Modifier.fillMaxWidth().height(25.dp),
                colors = SliderDefaults.colors(
                    thumbColor = Color.White,
                    activeTrackColor = Color(0xFFFFC83D),
                    inactiveTrackColor = Color.White.copy(alpha = 0.35f),
                    activeTickColor = Color(0xFFFFC83D),
                    inactiveTickColor = Color.White.copy(alpha = 0.4f)
                )
            )
            Text(
                if (ratingTouched) sliderRating.toInt().coerceIn(1, 5).toString() + " / 5 stars" else "Move the slider",
                color = Color.White.copy(alpha = 0.9f),
                fontSize = 9.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun IconOnlyActionButton(
    icon: ImageVector,
    description: String,
    selected: Boolean = false,
    available: Boolean = true,
    dark: Boolean = false,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier.size(38.dp).clickable(onClick = onClick),
        shape = CircleShape,
        color = when {
            selected -> LinkBlue
            dark -> Color.Black.copy(alpha = if (available) 0.58f else 0.34f)
            else -> Color(0xFFEAF0FF)
        },
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            if (dark) Color.White.copy(alpha = 0.22f) else LinkBlue.copy(alpha = 0.10f)
        )
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = description,
                tint = when {
                    selected -> Color.White
                    dark && !available -> Color.White.copy(alpha = 0.45f)
                    dark -> Color.White
                    !available -> Muted
                    else -> LinkBlue
                },
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun SaveToPlaylistDialog(
    title: String,
    playlists: List<LinkTubePlaylist>,
    onDismiss: () -> Unit,
    onSave: (List<String>, String) -> Unit
) {
    val selectedIds = remember(title) { mutableStateListOf<String>() }
    var newPlaylistName by remember(title) { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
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
                        val checked = playlist.id in selectedIds
                        Row(
                            modifier = Modifier.fillMaxWidth().clickable {
                                if (checked) selectedIds.remove(playlist.id) else selectedIds.add(playlist.id)
                            }.padding(vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = checked,
                                onCheckedChange = { value ->
                                    if (value && playlist.id !in selectedIds) selectedIds.add(playlist.id)
                                    if (!value) selectedIds.remove(playlist.id)
                                }
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(playlist.name, color = Ink, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Text(playlist.items.size.toString() + " items", color = Muted, fontSize = 10.sp)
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
                Text("Save", color = Color.White, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = LinkBlue) }
        }
    )
}

@Composable
private fun LinkTubeWatchLaterScreen(
    savedItems: List<LinkTubeSavedContent>,
    videos: List<DemoVideo>,
    shorts: List<DemoShort>,
    loading: Boolean,
    onBack: () -> Unit,
    onOpenContent: (LinkTubeSavedContent) -> Unit,
    onRemove: (String) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().background(PageBackground)) {
        Surface(color = Color.White, shadowElevation = 2.dp) {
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
                    val video = videos.firstOrNull { it.contentCode == item.contentCode }
                    val short = shorts.firstOrNull { it.contentCode == item.contentCode }
                    Card(
                        modifier = Modifier.fillMaxWidth().clickable { onOpenContent(item) },
                        shape = RoundedCornerShape(13.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Row(Modifier.padding(9.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier.size(width = 112.dp, height = 72.dp).clip(RoundedCornerShape(9.dp))
                                    .background(Brush.linearGradient(listOf(LinkBlue, LinkRed))),
                                contentAlignment = Alignment.Center
                            ) {
                                when {
                                    video != null -> Image(painterResource(video.thumbnail), null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                                    short != null -> Image(painterResource(short.thumbnail), null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                                    else -> Icon(Icons.Filled.PlayArrow, null, tint = Color.White, modifier = Modifier.size(30.dp))
                                }
                            }
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(item.title, color = Ink, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                Text(item.creatorName, color = Muted, fontSize = 10.sp, maxLines = 1)
                                Text(item.contentType.uppercase() + " · " + item.sourcePlatform, color = LinkBlue, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            }
                            IconButton(onClick = { onRemove(item.contentCode) }) {
                                Icon(Icons.Filled.Bookmark, contentDescription = "Remove from Watch Later", tint = LinkBlue)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LinkTubeCloudPlaylistsScreen(
    playlists: List<LinkTubePlaylist>,
    onBack: () -> Unit,
    onCreatePlaylist: (String) -> Unit,
    onDeletePlaylist: (String) -> Unit,
    onRemoveItem: (String, String) -> Unit,
    onOpenContent: (LinkTubeSavedContent) -> Unit
) {
    var selectedPlaylistId by remember { mutableStateOf<String?>(null) }
    var showCreateDialog by remember { mutableStateOf(false) }
    var playlistName by remember { mutableStateOf("") }
    var confirmDeleteId by remember { mutableStateOf<String?>(null) }
    val selectedPlaylist = playlists.firstOrNull { it.id == selectedPlaylistId }

    Column(modifier = Modifier.fillMaxSize().background(PageBackground)) {
        Surface(color = Color.White, shadowElevation = 2.dp) {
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
                            colors = CardDefaults.cardColors(containerColor = Color.White)
                        ) {
                            Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    Modifier.size(width = 105.dp, height = 70.dp).clip(RoundedCornerShape(9.dp))
                                        .background(Brush.linearGradient(listOf(LinkBlue, LinkRed))),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Filled.VideoLibrary, null, tint = Color.White, modifier = Modifier.size(28.dp))
                                }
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
                        Card(
                            modifier = Modifier.fillMaxWidth().clickable { onOpenContent(item) },
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White)
                        ) {
                            Row(Modifier.padding(9.dp), verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    Modifier.size(width = 108.dp, height = 68.dp).clip(RoundedCornerShape(8.dp))
                                        .background(Brush.linearGradient(listOf(LinkBlue, LinkRed))),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        if (item.contentType == "shot") Icons.Filled.PlayArrow else Icons.Filled.VideoLibrary,
                                        null,
                                        tint = Color.White,
                                        modifier = Modifier.size(27.dp)
                                    )
                                }
                                Spacer(Modifier.width(9.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(item.title, color = Ink, fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 2)
                                    Text(item.creatorName + " · " + item.contentType.uppercase(), color = Muted, fontSize = 9.sp)
                                }
                                IconButton(onClick = { onRemoveItem(selectedPlaylist.id, item.contentCode) }) {
                                    Icon(Icons.Filled.Delete, contentDescription = "Remove from playlist", tint = LinkRed)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            containerColor = Color.White,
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
            containerColor = Color.White,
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

    Box(modifier = Modifier.fillMaxSize().background(Color.White)) {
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
                        settings.allowContentAccess = false
                        settings.javaScriptCanOpenWindowsAutomatically = true
                        settings.mediaPlaybackRequiresUserGesture = false
                        settings.useWideViewPort = true
                        settings.loadWithOverviewMode = false
                        settings.cacheMode = android.webkit.WebSettings.LOAD_DEFAULT
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                            settings.safeBrowsingEnabled = true
                        }

                        // Keep the normal mobile browser identity except where WhatsApp Web
                        // requires a desktop layout to show its linked-device QR flow.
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

@Preview(showBackground = true)
@Composable
private fun LinkTubeHomePreview() {
    LinktubeTheme {
        LinkTubeRoot()
    }
}


@Composable
private fun LinkTubePassScreen(
    onBack: () -> Unit
) {
    var selectedPass by remember { mutableStateOf("LinkTube Pass") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PageBackground)
    ) {
        Surface(
            color = Color.White,
            shadowElevation = 2.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 11.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.size(38.dp)) {
                    Icon(
                        imageVector = Icons.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = Ink
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "LinkTube Pass",
                        color = Ink,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        "Memberships for viewers and creator communities",
                        color = Muted,
                        fontSize = 10.sp
                    )
                }
                Icon(
                    imageVector = Icons.Filled.Star,
                    contentDescription = "Pass",
                    tint = LinkRed,
                    modifier = Modifier.size(22.dp)
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    "TWO WAYS TO JOIN",
                    color = LinkBlue,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.2.sp
                )
                Text(
                    "Choose your LinkTube Pass",
                    color = Ink,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    "Explore platform membership or join a creator's exclusive community.",
                    color = Muted,
                    fontSize = 12.sp
                )
            }

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { selectedPass = "LinkTube Pass" },
                shape = RoundedCornerShape(22.dp),
                color = Color.White,
                shadowElevation = if (selectedPass == "LinkTube Pass") 4.dp else 1.dp
            ) {
                Column(
                    modifier = Modifier.padding(17.dp),
                    verticalArrangement = Arrangement.spacedBy(11.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .background(Color(0xFFFFF0EC), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Star,
                                contentDescription = null,
                                tint = LinkRed,
                                modifier = Modifier.size(25.dp)
                            )
                        }
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(start = 12.dp)
                        ) {
                            Text(
                                "LinkTube Pass",
                                color = Ink,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                "VIEWER MEMBERSHIP",
                                color = LinkRed,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.8.sp
                            )
                        }
                        Text(
                            if (selectedPass == "LinkTube Pass") "SELECTED" else "VIEW",
                            color = if (selectedPass == "LinkTube Pass") LinkRed else LinkBlue,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    Text(
                        "A LinkTube membership for viewers who want to join the platform's premium experience.",
                        color = Muted,
                        fontSize = 12.sp
                    )
                    if (selectedPass == "LinkTube Pass") {
                        Surface(
                            color = Color(0xFFFFF6F3),
                            shape = RoundedCornerShape(13.dp)
                        ) {
                            Text(
                                "Membership benefits and pricing will be shown here when the LinkTube Pass plan is finalized.",
                                modifier = Modifier.padding(12.dp),
                                color = Ink,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { selectedPass = "Creator Pass" },
                shape = RoundedCornerShape(22.dp),
                color = Color.White,
                shadowElevation = if (selectedPass == "Creator Pass") 4.dp else 1.dp
            ) {
                Column(
                    modifier = Modifier.padding(17.dp),
                    verticalArrangement = Arrangement.spacedBy(11.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .background(Color(0xFFEEF4FF), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Verified,
                                contentDescription = null,
                                tint = LinkBlue,
                                modifier = Modifier.size(25.dp)
                            )
                        }
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(start = 12.dp)
                        ) {
                            Text(
                                "Creator Pass",
                                color = Ink,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                "CREATOR MEMBERSHIP",
                                color = LinkBlue,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.8.sp
                            )
                        }
                        Text(
                            if (selectedPass == "Creator Pass") "SELECTED" else "VIEW",
                            color = if (selectedPass == "Creator Pass") LinkBlue else Muted,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    Text(
                        "Join an individual creator's Pass to access that creator's exclusive videos.",
                        color = Muted,
                        fontSize = 12.sp
                    )
                    if (selectedPass == "Creator Pass") {
                        Surface(
                            color = Color(0xFFF1F6FF),
                            shape = RoundedCornerShape(13.dp)
                        ) {
                            Text(
                                "Creators can offer special videos to their Pass subscribers. Exclusive video links are hidden from public viewers and are shown only to users with an active Pass for that creator.",
                                modifier = Modifier.padding(12.dp),
                                color = Ink,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = Color(0xFFF2F5FA),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(
                        "PASS PURCHASES NOT ACTIVE YET",
                        color = Ink,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.6.sp
                    )
                    Text(
                        "This is the Pass preview. Secure billing, subscription records and server-side access checks must be connected before anyone can purchase a Pass or unlock private creator videos. No payment is taken here.",
                        color = Muted,
                        fontSize = 11.sp
                    )
                }
            }
        }
    }
}
