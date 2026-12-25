package com.zgene.linktube

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Subscriptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
internal fun LinkTubeSubscriptionsScreen(
    creators: List<LinkTubeSubscriptionCreator>,
    videos: List<DemoVideo>,
    loading: Boolean,
    error: String?,
    onBack: () -> Unit,
    onRefresh: () -> Unit,
    onOpenCreator: (String) -> Unit,
    onOpenVideo: (DemoVideo) -> Unit
) {
    val ink = LinkTubeAppTheme.text
    val muted = LinkTubeAppTheme.mutedText
    val blue = Color(0xFF075FEA)

    Column(
        modifier = Modifier.fillMaxSize().background(LinkTubeAppTheme.background)
    ) {
        Surface(
            color = LinkTubeAppTheme.surface,
            shadowElevation = 2.dp
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.size(40.dp)) {
                    Icon(Icons.Filled.ArrowBack, contentDescription = "Back", tint = ink)
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                    Text("Subscriptions", color = ink, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
                    Text(
                        "${creators.size} creators · latest videos and Shorts",
                        color = muted,
                        fontSize = 10.sp
                    )
                }
                IconButton(onClick = onRefresh, enabled = !loading) {
                    Icon(Icons.Filled.Refresh, contentDescription = "Refresh subscriptions", tint = blue)
                }
            }
        }

        when {
            loading && creators.isEmpty() && videos.isEmpty() -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = blue)
                }
            }

            error != null && creators.isEmpty() && videos.isEmpty() -> {
                Column(
                    modifier = Modifier.fillMaxSize().padding(26.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(Icons.Filled.Subscriptions, null, tint = blue, modifier = Modifier.size(48.dp))
                    Spacer(Modifier.height(12.dp))
                    Text("Could not load subscriptions", color = ink, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text(error, color = muted, fontSize = 11.sp)
                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = onRefresh,
                        colors = ButtonDefaults.buttonColors(containerColor = blue)
                    ) {
                        Icon(Icons.Filled.Refresh, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Try again")
                    }
                }
            }

            creators.isEmpty() -> {
                Column(
                    modifier = Modifier.fillMaxSize().padding(28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier.size(72.dp).clip(CircleShape)
                            .background(LinkTubeAppTheme.selectedSurface),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Filled.Subscriptions, null, tint = blue, modifier = Modifier.size(34.dp))
                    }
                    Spacer(Modifier.height(13.dp))
                    Text("No subscriptions yet", color = ink, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
                    Text(
                        "Subscribe to a creator from their profile or from a video. Their public videos and Shorts will appear here.",
                        color = muted,
                        fontSize = 12.sp,
                        lineHeight = 18.sp
                    )
                    if (error != null) {
                        Spacer(Modifier.height(8.dp))
                        Text(error, color = Color(0xFFCE3548), fontSize = 11.sp)
                        Text("Pull-to-refresh is not enabled; use the refresh button above.", color = muted, fontSize = 10.sp)
                    }
                }
            }

            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(
                        start = 12.dp, top = 12.dp, end = 12.dp, bottom = 16.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item(key = "creator_heading") {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Your creators", color = ink, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                            Spacer(Modifier.weight(1f))
                            Text("${creators.size} subscribed", color = muted, fontSize = 10.sp)
                        }
                    }
                    items(creators, key = { it.id }) { creator ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(15.dp),
                            colors = CardDefaults.cardColors(containerColor = LinkTubeAppTheme.surfaceElevated),
                            border = androidx.compose.foundation.BorderStroke(1.dp, LinkTubeAppTheme.outline),
                            elevation = CardDefaults.cardElevation(defaultElevation = if (LinkTubeAppTheme.isDark) 0.dp else 1.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier.size(44.dp).clip(CircleShape)
                                        .background(LinkTubeAppTheme.selectedSurface),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        creator.channelName.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "L",
                                        color = blue,
                                        fontSize = 19.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                                Spacer(Modifier.width(10.dp))
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        creator.channelName,
                                        color = ink,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        creator.profession.ifBlank { "LinkTube Creator" },
                                        color = muted,
                                        fontSize = 10.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Button(
                                    onClick = { onOpenCreator(creator.id) },
                                    contentPadding = androidx.compose.foundation.layout.PaddingValues(
                                        horizontal = 11.dp, vertical = 7.dp
                                    ),
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = blue)
                                ) {
                                    Text("Open profile", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    item(key = "feed_heading") {
                        Row(
                            modifier = Modifier.padding(top = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Latest from your subscriptions", color = ink, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                            Spacer(Modifier.weight(1f))
                            Text("${videos.size} posts", color = muted, fontSize = 10.sp)
                        }
                    }

                    if (videos.isEmpty()) {
                        item(key = "empty_feed") {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                color = LinkTubeAppTheme.surfaceElevated,
                                shape = RoundedCornerShape(14.dp),
                                border = androidx.compose.foundation.BorderStroke(1.dp, LinkTubeAppTheme.outline)
                            ) {
                                Text(
                                    "No public videos or Shorts from these creators yet.",
                                    color = muted,
                                    fontSize = 11.sp,
                                    modifier = Modifier.padding(15.dp)
                                )
                            }
                        }
                    } else {
                        items(videos, key = { it.contentCode }) { video ->
                            Card(
                                modifier = Modifier.fillMaxWidth().clickable { onOpenVideo(video) },
                                shape = RoundedCornerShape(15.dp),
                                colors = CardDefaults.cardColors(containerColor = LinkTubeAppTheme.surfaceElevated),
                                border = androidx.compose.foundation.BorderStroke(1.dp, LinkTubeAppTheme.outline),
                                elevation = CardDefaults.cardElevation(defaultElevation = if (LinkTubeAppTheme.isDark) 0.dp else 2.dp)
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxWidth().padding(9.dp),
                                    verticalArrangement = Arrangement.spacedBy(7.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier.size(30.dp).clip(CircleShape)
                                                .background(LinkTubeAppTheme.selectedSurface),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                video.creator.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "L",
                                                color = blue,
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.ExtraBold
                                            )
                                        }
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            video.creator,
                                            color = ink,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Text(
                                            if (video.isShortForm) "SHORT" else "VIDEO",
                                            color = blue,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    }
                                    Box(
                                        modifier = Modifier.fillMaxWidth()
                                            .aspectRatio(if (video.isShortForm) 16f / 9f else 16f / 9f)
                                            .clip(RoundedCornerShape(9.dp))
                                            .background(Color.Black)
                                    ) {
                                        LinkTubeVideoThumbnail(
                                            rawUrl = video.contentUrl,
                                            platformName = video.source,
                                            contentDescription = "${video.title} thumbnail",
                                            modifier = Modifier.fillMaxSize()
                                        )
                                        Icon(
                                            Icons.Filled.PlayArrow,
                                            contentDescription = "Play",
                                            tint = Color.White,
                                            modifier = Modifier.align(Alignment.Center).size(38.dp)
                                        )
                                    }
                                    Text(
                                        video.title.trim().ifBlank { "YouTube video" },
                                        color = ink,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        listOf(video.source, video.category).filter { it.isNotBlank() }.joinToString(" · "),
                                        color = muted,
                                        fontSize = 10.sp
                                    )
                                }
                            }
                        }
                    }
                    if (error != null) {
                        item(key = "refresh_error") {
                            Text(error, color = Color(0xFFCE3548), fontSize = 10.sp)
                        }
                    }
                }
            }
        }
    }
}
