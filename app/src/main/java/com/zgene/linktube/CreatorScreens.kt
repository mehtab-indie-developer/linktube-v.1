package com.zgene.linktube

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val CreatorBlue = Color(0xFF075FEA)
private val CreatorRed = Color(0xFFE50920)
private val CreatorInk = Color(0xFF151B2B)
private val CreatorMuted = Color(0xFF778196)
private val CreatorBackground = Color(0xFFF5F7FB)

@Composable
internal fun LinkTubeCreatorProfileScreen(
    onBack: () -> Unit,
    onFeatures: () -> Unit,
    onOpenVideo: () -> Unit
) {
    var subscribed by remember { mutableStateOf(false) }
    var joined by remember { mutableStateOf(false) }
    var selectedTab by remember { mutableStateOf("Videos") }
    var sortOrder by remember { mutableStateOf("Latest") }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(CreatorBackground),
        contentPadding = PaddingValues(bottom = 20.dp)
    ) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(166.dp)
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color(0xFFE50920), Color(0xFF8C164D), Color(0xFF075FEA))
                        )
                    )
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, Color(0x5507112A))
                            )
                        )
                )
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack) { Icon(Icons.Filled.ArrowBack, contentDescription = "Back", tint = Color.White) }
                    Spacer(Modifier.weight(1f))
                    IconButton(onClick = onFeatures) { Icon(Icons.Filled.Explore, contentDescription = "Features", tint = Color.White) }
                    IconButton(onClick = onFeatures) { Icon(Icons.Filled.MoreVert, contentDescription = "More", tint = Color.White) }
                }
                Column(
                    modifier = Modifier.align(Alignment.Center).padding(top = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Image(
                        painter = painterResource(R.drawable.linktube_wordmark),
                        contentDescription = "LinkTube",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.width(194.dp).height(54.dp)
                    )
                    Text("MORE THAN JUST A VIDEO PLATFORM", color = Color.White.copy(alpha = 0.9f), fontSize = 8.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                }
            }
        }
        item {
            Column(modifier = Modifier.fillMaxWidth().background(Color.White).padding(horizontal = 16.dp)) {
                Row(
                    modifier = Modifier.offset(y = (-35).dp),
                    verticalAlignment = Alignment.Bottom
                ) {
                    CreatorAvatar(initials = "LT", size = 84, border = 4)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.padding(bottom = 6.dp)) {
                        Text("LinkTube", color = CreatorInk, fontSize = 19.sp, fontWeight = FontWeight.ExtraBold)
                        Text("@LinkTube", color = CreatorMuted, fontSize = 12.sp)
                    }
                }
                Row(
                    modifier = Modifier.offset(y = (-21).dp).fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    CreatorMetric("128", "Videos")
                    CreatorMetric("5.8M", "Subscribers")
                    CreatorMetric("245M", "Views")
                }
                Row(
                    modifier = Modifier.offset(y = (-9).dp).fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    Button(
                        onClick = { subscribed = !subscribed },
                        modifier = Modifier.weight(1f).height(44.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = if (subscribed) Color(0xFFE9EFFB) else CreatorBlue, contentColor = if (subscribed) CreatorBlue else Color.White)
                    ) {
                        Text(if (subscribed) "Subscribed" else "Subscribe", fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = { joined = !joined },
                        modifier = Modifier.weight(1f).height(44.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFF0F1), contentColor = CreatorRed)
                    ) {
                        Text(if (joined) "Joined ✓" else "Join", fontWeight = FontWeight.Bold)
                    }
                }
                Text(
                    "Welcome to LinkTube – The Ultimate Video Platform! 🚀",
                    color = CreatorInk,
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                    modifier = Modifier.padding(bottom = 6.dp)
                )
                Text("https://linktube.com", color = CreatorBlue, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, modifier = Modifier.padding(bottom = 14.dp))
                TextButton(onClick = onFeatures, modifier = Modifier.align(Alignment.Start)) {
                    Text("Explore LinkTube features  →", color = CreatorBlue, fontWeight = FontWeight.Bold)
                }
            }
        }
        item {
            Column(modifier = Modifier.background(Color.White).padding(top = 7.dp, bottom = 9.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 9.dp),
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    listOf("Videos", "Shorts", "Playlists", "Community").forEach { tab ->
                        FilterChip(selected = selectedTab == tab, onClick = { selectedTab = tab }, label = { Text(tab, fontSize = 12.sp) })
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 7.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("Latest", "Popular", "Oldest").forEach { sort ->
                        FilterChip(selected = sortOrder == sort, onClick = { sortOrder = sort }, label = { Text(sort, fontSize = 11.sp) })
                    }
                }
            }
        }
        items(
            if (selectedTab == "Shorts") {
                listOf(
                    Triple("Creator moments in 30 seconds", "64K views", R.drawable.short_creator),
                    Triple("Gaming highlights", "52K views", R.drawable.short_gaming)
                )
            } else {
                listOf(
                    Triple("Welcome to LinkTube – Your Ultimate Video Platform! 🚀", "2.5M views  •  1 day ago", R.drawable.home_featured),
                    Triple("Next Level Gaming on LinkTube!", "3.2M views  •  2 days ago", R.drawable.short_gaming)
                )
            }
        ) { video ->
            Card(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 13.dp, vertical = 6.dp).clickable(onClick = onOpenVideo),
                shape = RoundedCornerShape(15.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Row(modifier = Modifier.padding(9.dp), verticalAlignment = Alignment.CenterVertically) {
                    Image(painterResource(video.third), contentDescription = video.first, contentScale = ContentScale.Crop, modifier = Modifier.width(136.dp).height(84.dp).clip(RoundedCornerShape(10.dp)))
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(video.first, color = CreatorInk, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        Spacer(Modifier.height(5.dp))
                        Text(video.second, color = CreatorMuted, fontSize = 10.sp)
                        Text("LinkTube Creators", color = CreatorBlue, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

@Composable
internal fun LinkTubeFeaturesReferenceScreen(
    onBack: () -> Unit,
    onJoin: () -> Unit
) {
    var search by remember { mutableStateOf("") }
    val features = listOf(
        Triple("Watch Videos", "Explore videos from creators and platforms.", Icons.Filled.PlayArrow),
        Triple("Upload Videos", "Share your own videos and creative work.", Icons.Filled.CloudUpload),
        Triple("Creator Program", "Grow your audience and build a community.", Icons.Filled.Group),
        Triple("Follow Creators", "Keep up with channels you enjoy.", Icons.Filled.FavoriteBorder),
        Triple("Premium Membership", "Discover premium tools and experiences.", Icons.Filled.Star),
        Triple("Safe & Secure", "Your experience and privacy matter.", Icons.Filled.Shield)
    )
    val visibleFeatures = features.filter { it.first.contains(search, true) || it.second.contains(search, true) }

    Column(
        modifier = Modifier.fillMaxSize().background(CreatorBackground)
    ) {
        Surface(color = Color.White, shadowElevation = 1.dp) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) { Icon(Icons.Filled.ArrowBack, contentDescription = "Back", tint = CreatorInk) }
                Text("Features", color = CreatorInk, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                Spacer(Modifier.width(48.dp))
            }
        }
        OutlinedTextField(
            value = search,
            onValueChange = { search = it },
            modifier = Modifier.fillMaxWidth().padding(horizontal = 15.dp, vertical = 12.dp),
            singleLine = true,
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = "Search features") },
            placeholder = { Text("Search features") },
            shape = RoundedCornerShape(14.dp)
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 15.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(156.dp)
                    .clip(RoundedCornerShape(19.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color(0xFFE50920), Color(0xFF8B174E), Color(0xFF075FEA))
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Image(
                        painter = painterResource(R.drawable.linktube_wordmark),
                        contentDescription = "LinkTube",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.width(194.dp).height(54.dp)
                    )
                    Text("More Than Just a Video Platform", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }
            Text("Explore what you can do", color = CreatorInk, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                visibleFeatures.chunked(2).forEach { rowItems ->
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        rowItems.forEach { feature ->
                            Card(
                                modifier = Modifier.weight(1f).height(137.dp),
                                shape = RoundedCornerShape(15.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxSize().padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Surface(shape = RoundedCornerShape(11.dp), color = Color(0xFFEAF0FF)) {
                                        Box(modifier = Modifier.size(38.dp), contentAlignment = Alignment.Center) {
                                            Icon(feature.third, contentDescription = feature.first, tint = CreatorBlue, modifier = Modifier.size(22.dp))
                                        }
                                    }
                                    Text(feature.first, color = CreatorInk, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 2)
                                    Text(feature.second, color = CreatorMuted, fontSize = 9.sp, lineHeight = 13.sp, maxLines = 3, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                        if (rowItems.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }
            Surface(
                modifier = Modifier.fillMaxWidth().padding(bottom = 18.dp),
                color = Color.White,
                shape = RoundedCornerShape(17.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Join LinkTube Today!", color = CreatorInk, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                    Text("Discover, create and connect with a growing community.", color = CreatorMuted, fontSize = 11.sp, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 5.dp, bottom = 12.dp))
                    Button(
                        onClick = onJoin,
                        modifier = Modifier.fillMaxWidth().height(44.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = CreatorRed)
                    ) {
                        Text("Get started", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}


@Composable
private fun CreatorBrandLogo(size: Int = 34) {
    Image(
        painter = painterResource(R.drawable.linktube_logo),
        contentDescription = "LinkTube logo",
        contentScale = ContentScale.Fit,
        modifier = Modifier.size(size.dp)
    )
}

@Composable
private fun CreatorAvatar(initials: String, size: Int, border: Int = 0) {
    Box(
        modifier = Modifier
            .size(size.dp)
            .clip(CircleShape)
            .background(Brush.linearGradient(listOf(CreatorRed, CreatorBlue)))
            .padding((border + 3).dp),
        contentAlignment = Alignment.Center
    ) {
        if (initials == "LT") {
            Image(
                painter = painterResource(R.drawable.linktube_logo),
                contentDescription = "LinkTube creator avatar",
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Text(
                initials,
                color = Color.White,
                fontWeight = FontWeight.ExtraBold,
                fontSize = (size * 0.29f).sp
            )
        }
    }
}

@Composable
private fun CreatorMetric(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, color = CreatorInk, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
        Text(label, color = CreatorMuted, fontSize = 10.sp)
    }
}
