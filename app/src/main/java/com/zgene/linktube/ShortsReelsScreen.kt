package com.zgene.linktube

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat

private data class LinkTubeReel(
    val id: Int,
    val imageRes: Int,
    val creator: String,
    val handle: String,
    val caption: String,
    val audio: String,
    val likes: String,
    val comments: String
)

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun LinkTubeReelsViewer(
    initialIndex: Int,
    onClose: () -> Unit
) {
    val reels = remember {
        listOf(
            LinkTubeReel(
                id = 1,
                imageRes = R.drawable.short_creator,
                creator = "LinkTube Creators",
                handle = "@linktubecreators",
                caption = "Creator moments worth watching. Discover more on LinkTube! #Creators #Shorts",
                audio = "Original audio · LinkTube Creators",
                likes = "64M",
                comments = "18K"
            ),
            LinkTubeReel(
                id = 2,
                imageRes = R.drawable.short_gaming,
                creator = "GameZone",
                handle = "@gamezone",
                caption = "Gaming highlights from the community. #Gaming #LinkTube",
                audio = "Gaming mix · GameZone",
                likes = "32M",
                comments = "9.2K"
            ),
            LinkTubeReel(
                id = 3,
                imageRes = R.drawable.short_kitten,
                creator = "Cute Discoveries",
                handle = "@cutediscoveries",
                caption = "A little moment to make your day better. #Cute #Pets",
                audio = "Sunny day · Cute Discoveries",
                likes = "28M",
                comments = "6.4K"
            )
        )
    }
    val pagerState = rememberPagerState(
        initialPage = initialIndex.coerceIn(0, reels.lastIndex),
        pageCount = { reels.size }
    )
    val likedReels = remember { mutableStateListOf<Int>() }
    val followedReels = remember { mutableStateListOf<Int>() }
    val context = LocalContext.current

    // Hide Android system bars while the Reels viewer is open.
    val view = LocalView.current
    val activityWindow = view.context.findActivity()?.window
    DisposableEffect(activityWindow, view) {
        val controller = activityWindow?.let { WindowInsetsControllerCompat(it, view) }
        controller?.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller?.hide(WindowInsetsCompat.Type.systemBars())
        onDispose {
            controller?.show(WindowInsetsCompat.Type.systemBars())
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        VerticalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize(),
            key = { page -> reels[page].id },
            beyondViewportPageCount = 1
        ) { page ->
            val reel = reels[page]
            LinkTubeReelPage(
                reel = reel,
                liked = reel.id in likedReels,
                followed = reel.id in followedReels,
                onLike = {
                    if (reel.id in likedReels) likedReels.remove(reel.id)
                    else likedReels.add(reel.id)
                },
                onFollow = {
                    if (reel.id in followedReels) followedReels.remove(reel.id)
                    else followedReels.add(reel.id)
                },
                onShare = {
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(
                            Intent.EXTRA_TEXT,
                            "${reel.caption}\nWatch more on LinkTube."
                        )
                    }
                    runCatching {
                        context.startActivity(
                            Intent.createChooser(shareIntent, "Share Short")
                        )
                    }
                }
            )
        }

        Row(
            modifier = Modifier
                .align(Alignment.TopStart)
                .fillMaxWidth()
                .padding(start = 8.dp, end = 14.dp, top = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onClose) {
                Icon(
                    Icons.Filled.Close,
                    contentDescription = "Close Reels",
                    tint = Color.White,
                    modifier = Modifier.size(27.dp)
                )
            }
            Text(
                "Shorts",
                color = Color.White,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 19.sp
            )
            Spacer(Modifier.weight(1f))
            Text(
                "${pagerState.currentPage + 1} / ${reels.size}",
                color = Color.White.copy(alpha = 0.9f),
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun LinkTubeReelPage(
    reel: LinkTubeReel,
    liked: Boolean,
    followed: Boolean,
    onLike: () -> Unit,
    onFollow: () -> Unit,
    onShare: () -> Unit
) {
    var commentsOpen by remember(reel.id) { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        Image(
            painter = painterResource(reel.imageRes),
            contentDescription = reel.caption,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colorStops = arrayOf(
                            0f to Color.Black.copy(alpha = 0.30f),
                            0.26f to Color.Transparent,
                            0.56f to Color.Transparent,
                            1f to Color.Black.copy(alpha = 0.82f)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 13.dp, bottom = 88.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(21.dp)
        ) {
            ReelAction(
                icon = if (liked) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                label = if (liked) "Liked" else reel.likes,
                tint = if (liked) Color(0xFFFF365F) else Color.White,
                onClick = onLike
            )
            ReelAction(
                icon = Icons.Filled.ChatBubbleOutline,
                label = reel.comments,
                onClick = { commentsOpen = true }
            )
            ReelAction(
                icon = Icons.Filled.Share,
                label = "Share",
                onClick = onShare
            )
            Surface(
                modifier = Modifier.size(43.dp),
                shape = CircleShape,
                color = Color.White.copy(alpha = 0.18f)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        Icons.Filled.MusicNote,
                        contentDescription = "Audio",
                        tint = Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth(0.78f)
                .padding(start = 17.dp, end = 8.dp, bottom = 30.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    modifier = Modifier.size(38.dp),
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.18f)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            reel.creator.take(1).uppercase(),
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp
                        )
                    }
                }
                Spacer(Modifier.width(9.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        reel.creator,
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        reel.handle,
                        color = Color.White.copy(alpha = 0.75f),
                        fontSize = 10.sp
                    )
                }
                TextButton(onClick = onFollow) {
                    Text(
                        if (followed) "Following" else "Follow",
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Text(
                reel.caption,
                color = Color.White,
                fontSize = 13.sp,
                lineHeight = 19.sp,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Filled.MusicNote,
                    contentDescription = "Audio track",
                    tint = Color.White,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(Modifier.width(5.dp))
                Text(
                    reel.audio,
                    color = Color.White.copy(alpha = 0.92f),
                    fontSize = 10.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }

    if (commentsOpen) {
        AlertDialog(
            onDismissRequest = { commentsOpen = false },
            title = { Text("Comments") },
            text = {
                Text("Comments for this Short will appear here when the video feed is connected.")
            },
            confirmButton = {
                TextButton(onClick = { commentsOpen = false }) {
                    Text("Close")
                }
            },
            properties = DialogProperties(usePlatformDefaultWidth = true)
        )
    }
}

@Composable
private fun ReelAction(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    tint: Color = Color.White,
    onClick: () -> Unit
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        IconButton(onClick = onClick, modifier = Modifier.size(43.dp)) {
            Icon(
                icon,
                contentDescription = label,
                tint = tint,
                modifier = Modifier.size(29.dp)
            )
        }
        Text(
            label,
            color = Color.White,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
