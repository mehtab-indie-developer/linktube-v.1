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
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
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
    // Counts are sample UI data until the ratings table is connected to Supabase.
    val ratingCounts: List<Int>, // order: 5, 4, 3, 2, 1 stars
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
                ratingCounts = listOf(1240, 205, 54, 12, 3),
                comments = "18K"
            ),
            LinkTubeReel(
                id = 2,
                imageRes = R.drawable.short_gaming,
                creator = "GameZone",
                handle = "@gamezone",
                caption = "Gaming highlights from the community. #Gaming #LinkTube",
                audio = "Gaming mix · GameZone",
                ratingCounts = listOf(934, 185, 73, 20, 8),
                comments = "9.2K"
            ),
            LinkTubeReel(
                id = 3,
                imageRes = R.drawable.short_kitten,
                creator = "Cute Discoveries",
                handle = "@cutediscoveries",
                caption = "A little moment to make your day better. #Cute #Pets",
                audio = "Sunny day · Cute Discoveries",
                ratingCounts = listOf(712, 156, 39, 12, 4),
                comments = "6.4K"
            )
        )
    }
    val pagerState = rememberPagerState(
        initialPage = initialIndex.coerceIn(0, reels.lastIndex),
        pageCount = { reels.size }
    )
    val followedReels = remember { mutableStateListOf<Int>() }
    val userRatings = remember { mutableStateMapOf<Int, Int>() }
    val ratingCounts = remember {
        mutableStateMapOf(
            1 to reels[0].ratingCounts,
            2 to reels[1].ratingCounts,
            3 to reels[2].ratingCounts
        )
    }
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
                ratingCounts = ratingCounts[reel.id] ?: reel.ratingCounts,
                userRating = userRatings[reel.id] ?: 0,
                followed = reel.id in followedReels,
                onRate = { rating ->
                    val previous = userRatings[reel.id] ?: 0
                    val updated = (ratingCounts[reel.id] ?: reel.ratingCounts).toMutableList()
                    if (previous in 1..5) {
                        val previousIndex = 5 - previous
                        updated[previousIndex] = (updated[previousIndex] - 1).coerceAtLeast(0)
                    }
                    val newIndex = 5 - rating
                    updated[newIndex] = updated[newIndex] + 1
                    ratingCounts[reel.id] = updated
                    userRatings[reel.id] = rating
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
    ratingCounts: List<Int>,
    userRating: Int,
    followed: Boolean,
    onRate: (Int) -> Unit,
    onFollow: () -> Unit,
    onShare: () -> Unit
) {
    var commentsOpen by remember(reel.id) { mutableStateOf(false) }
    var ratingDialogOpen by remember(reel.id) { mutableStateOf(false) }

    val totalRatings = ratingCounts.sum().coerceAtLeast(1)
    val averageRating = ratingCounts.mapIndexed { index, count ->
        (5 - index) * count
    }.sum().toFloat() / totalRatings
    val averageLabel = String.format(java.util.Locale.US, "%.1f", averageRating)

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
                icon = Icons.Filled.Star,
                label = averageLabel,
                tint = Color(0xFFFFC542),
                onClick = { ratingDialogOpen = true }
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

    if (ratingDialogOpen) {
        RatingBreakdownDialog(
            ratingCounts = ratingCounts,
            totalRatings = totalRatings,
            averageRating = averageLabel,
            userRating = userRating,
            onRate = onRate,
            onDismiss = { ratingDialogOpen = false }
        )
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
private fun RatingBreakdownDialog(
    ratingCounts: List<Int>,
    totalRatings: Int,
    averageRating: String,
    userRating: Int,
    onRate: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("Rate this Short", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text(
                    "$averageRating / 5  ·  $totalRatings sample ratings",
                    color = Color(0xFF737B8C),
                    fontSize = 11.sp
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                (5 downTo 1).forEach { star ->
                    val count = ratingCounts[5 - star]
                    val fraction = count.toFloat() / totalRatings.toFloat()
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        Text(
                            "$star ★",
                            modifier = Modifier.width(34.dp),
                            color = Color(0xFF5E6472),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(7.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFE8EAF0))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(fraction.coerceIn(0f, 1f))
                                    .fillMaxHeight()
                                    .clip(CircleShape)
                                    .background(Color(0xFFFFC542))
                            )
                        }
                        Text(
                            count.toString(),
                            modifier = Modifier.width(34.dp),
                            color = Color(0xFF5E6472),
                            fontSize = 11.sp,
                            textAlign = androidx.compose.ui.text.style.TextAlign.End
                        )
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    "Your rating",
                    color = Color(0xFF737B8C),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    (1..5).forEach { star ->
                        IconButton(
                            onClick = { onRate(star) },
                            modifier = Modifier.size(34.dp)
                        ) {
                            Icon(
                                Icons.Filled.Star,
                                contentDescription = "$star star rating",
                                tint = if (star <= userRating) Color(0xFFFFB800) else Color(0xFFCED2DA),
                                modifier = Modifier.size(23.dp)
                            )
                        }
                    }
                }
                Text(
                    if (userRating == 0) "Tap a star to rate" else "You rated $userRating out of 5",
                    color = Color(0xFF737B8C),
                    fontSize = 10.sp,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    "Sample counts for UI preview; live community totals need the ratings backend.",
                    color = Color(0xFF8A909C),
                    fontSize = 9.sp,
                    lineHeight = 12.sp
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Done") }
        }
    )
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
