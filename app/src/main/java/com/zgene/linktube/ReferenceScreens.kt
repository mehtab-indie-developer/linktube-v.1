package com.zgene.linktube

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ThumbDown
import androidx.compose.material.icons.filled.ThumbUp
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

private val RefBlue = Color(0xFF075FEA)
private val RefRed = Color(0xFFE50920)
private val RefInk = Color(0xFF151B2B)
private val RefMuted = Color(0xFF778196)
private val RefBackground = Color.White

@Composable
internal fun LinkTubeReferenceHomeScreen(
    onMenu: () -> Unit,
    onProfile: () -> Unit,
    onNotifications: () -> Unit,
    onPlayVideo: () -> Unit,
    onOpenShorts: () -> Unit
) {
    var searchOpen by remember { mutableStateOf(false) }
    var searchText by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }
    var liked by remember { mutableStateOf(false) }
    var disliked by remember { mutableStateOf(false) }
    var saved by remember { mutableStateOf(false) }
    var downloadQueued by remember { mutableStateOf(false) }
    val context = androidx.compose.ui.platform.LocalContext.current
    val categories = listOf(
        "All", "Gaming", "Music", "Live", "Action", "Comedy",
        "Sports", "Education", "Reviews", "Technology", "Recently Uploaded"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        Surface(color = Color.White, shadowElevation = 1.dp) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 5.dp, end = 5.dp, top = 7.dp, bottom = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onMenu,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(Icons.Filled.Menu, contentDescription = "Open navigation", tint = RefInk, modifier = Modifier.size(25.dp))
                    }
                    Image(
                        painter = painterResource(R.drawable.linktube_wordmark),
                        contentDescription = "LinkTube",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.width(148.dp).height(42.dp)
                    )
                    Spacer(Modifier.weight(1f))
                    IconButton(onClick = { searchOpen = !searchOpen }, modifier = Modifier.size(36.dp)) {
                        Icon(Icons.Filled.Search, contentDescription = "Search", tint = RefInk, modifier = Modifier.size(25.dp))
                    }
                    Box {
                        IconButton(onClick = onNotifications, modifier = Modifier.size(36.dp)) {
                            Icon(Icons.Filled.Notifications, contentDescription = "Notifications", tint = RefInk, modifier = Modifier.size(24.dp))
                        }
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(top = 2.dp, end = 3.dp)
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(RefRed)
                        )
                    }
                    IconButton(onClick = onProfile, modifier = Modifier.size(36.dp)) {
                        Icon(Icons.Filled.AccountCircle, contentDescription = "Creator profile", tint = RefBlue, modifier = Modifier.size(29.dp))
                    }
                }
                if (searchOpen) {
                    OutlinedTextField(
                        value = searchText,
                        onValueChange = { searchText = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 5.dp),
                        singleLine = true,
                        placeholder = { Text("Search videos and creators") },
                        shape = RoundedCornerShape(14.dp)
                    )
                }
            }
        }

        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(categories) { category ->
                val active = selectedCategory == category
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(
                            if (active) Brush.horizontalGradient(listOf(RefRed, RefBlue))
                            else Brush.horizontalGradient(listOf(Color(0xFFF0F1F5), Color(0xFFF0F1F5)))
                        )
                        .clickable { selectedCategory = category }
                        .padding(horizontal = 18.dp, vertical = 11.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        category,
                        color = if (active) Color.White else RefInk,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White),
            contentPadding = PaddingValues(start = 13.dp, end = 13.dp, top = 10.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Image(
                    painter = painterResource(R.drawable.home_featured),
                    contentDescription = "Featured LinkTube video",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                        .clip(RoundedCornerShape(17.dp))
                        .clickable(onClick = onPlayVideo)
                )
            }
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RefAvatar(initials = "LT", size = 43)
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                "Welcome to LinkTube – Explore, Enjoy & More!",
                                color = RefInk,
                                fontSize = 14.sp,
                                lineHeight = 19.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            Spacer(Modifier.width(4.dp))
                            Icon(Icons.Filled.Verified, contentDescription = "Verified creator", tint = RefBlue, modifier = Modifier.size(15.dp))
                        }
                        Text(
                            "LinkTube  •  2.5M views  •  1 day ago",
                            color = RefMuted,
                            fontSize = 10.sp,
                            maxLines = 1
                        )
                    }
                    Icon(Icons.Filled.MoreVert, contentDescription = "More options", tint = RefMuted)
                }
            }
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HomeLikeAction(
                        modifier = Modifier.weight(1f),
                        selected = liked,
                        onClick = {
                            liked = !liked
                            if (liked) disliked = false
                        }
                    )
                    HomeIconAction(Icons.Filled.ThumbDown, "Dislike", disliked) {
                        disliked = !disliked
                        if (disliked) liked = false
                    }
                    HomeIconAction(Icons.Filled.Share, "Share") {
                        val send = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(android.content.Intent.EXTRA_TEXT, "Discover videos on LinkTube")
                        }
                        runCatching {
                            context.startActivity(android.content.Intent.createChooser(send, "Share LinkTube"))
                        }
                    }
                    HomeIconAction(Icons.Filled.Download, "Download", downloadQueued) {
                        downloadQueued = !downloadQueued
                    }
                    HomeIconAction(Icons.Filled.BookmarkBorder, "Save", saved) {
                        saved = !saved
                    }
                }
            }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("▶", color = RefRed, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                            Spacer(Modifier.width(8.dp))
                            Text("Shorts", color = RefInk, fontSize = 19.sp, fontWeight = FontWeight.ExtraBold)
                        }
                        Spacer(Modifier.weight(1f))
                        TextButton(onClick = onOpenShorts) {
                            Text("See all  →", color = RefBlue, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(
                            listOf(
                                Triple(R.drawable.short_creator, "Creator moments", "64M views"),
                                Triple(R.drawable.short_gaming, "Gaming highlights", "32M views"),
                                Triple(R.drawable.short_kitten_art, "Cute discoveries", "28M views")
                            )
                        ) { short ->
                            Column(modifier = Modifier.width(105.dp)) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(178.dp)
                                        .clip(RoundedCornerShape(13.dp))
                                        .clickable(onClick = onOpenShorts)
                                ) {
                                    Image(
                                        painter = painterResource(short.first),
                                        contentDescription = short.second,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                    if (short.first == R.drawable.short_kitten_art) {
                                        Icon(
                                            Icons.Filled.PlayArrow,
                                            contentDescription = "Play short",
                                            tint = Color.White,
                                            modifier = Modifier.align(Alignment.Center).size(34.dp)
                                        )
                                        Text(
                                            short.third,
                                            color = Color.White,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.align(Alignment.BottomStart).padding(8.dp)
                                        )
                                    }
                                }
                                Spacer(Modifier.height(5.dp))
                                Text(
                                    short.second,
                                    color = RefInk,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
            item {
                if (selectedCategory == "All" || selectedCategory == "Gaming" || selectedCategory == "Technology") {
                    HomeFeedCard(
                        title = "Next Level Gaming on LinkTube!",
                        creator = "LinkTube",
                        views = "3.2M views  •  2 days ago",
                        image = R.drawable.short_gaming,
                        onClick = onPlayVideo
                    )
                }
            }
            item {
                if (selectedCategory == "All" || selectedCategory == "Music" || selectedCategory == "Live") {
                    HomeFeedCard(
                        title = "Feel the Music with LinkTube",
                        creator = "LinkTube",
                        views = "1.8M views  •  3 days ago",
                        image = R.drawable.short_creator,
                        onClick = onPlayVideo
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeLikeAction(
    modifier: Modifier = Modifier,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier.height(42.dp).clickable(onClick = onClick),
        shape = RoundedCornerShape(24.dp),
        color = RefRed
    ) {
        Box(
            modifier = Modifier.background(Brush.horizontalGradient(listOf(RefRed, RefBlue))),
            contentAlignment = Alignment.Center
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.ThumbUp, contentDescription = "Like video", tint = Color.White, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(7.dp))
                Text(
                    if (selected) "245K+" else "245K",
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun HomeIconAction(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    selected: Boolean = false,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier.size(43.dp).clickable(onClick = onClick),
        shape = CircleShape,
        color = if (selected) Color(0xFFE5EDFF) else Color(0xFFF1F2F6)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                icon,
                contentDescription = label,
                tint = if (selected) RefBlue else RefInk,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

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
        modifier = Modifier.fillMaxSize().background(RefBackground),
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
                    RefBrandLogo(size = 74)
                    Text("LinkTube", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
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
                    RefAvatar(initials = "LT", size = 84, border = 4)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.padding(bottom = 6.dp)) {
                        Text("LinkTube", color = RefInk, fontSize = 19.sp, fontWeight = FontWeight.ExtraBold)
                        Text("@LinkTube", color = RefMuted, fontSize = 12.sp)
                    }
                }
                Row(
                    modifier = Modifier.offset(y = (-21).dp).fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    ProfileMetric("128", "Videos")
                    ProfileMetric("5.8M", "Subscribers")
                    ProfileMetric("245M", "Views")
                }
                Row(
                    modifier = Modifier.offset(y = (-9).dp).fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    Button(
                        onClick = { subscribed = !subscribed },
                        modifier = Modifier.weight(1f).height(44.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = if (subscribed) Color(0xFFE9EFFB) else RefBlue, contentColor = if (subscribed) RefBlue else Color.White)
                    ) {
                        Text(if (subscribed) "Subscribed" else "Subscribe", fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = { joined = !joined },
                        modifier = Modifier.weight(1f).height(44.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFF0F1), contentColor = RefRed)
                    ) {
                        Text(if (joined) "Joined ✓" else "Join", fontWeight = FontWeight.Bold)
                    }
                }
                Text(
                    "Welcome to LinkTube – The Ultimate Video Platform! 🚀",
                    color = RefInk,
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                    modifier = Modifier.padding(bottom = 6.dp)
                )
                Text("https://linktube.com", color = RefBlue, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, modifier = Modifier.padding(bottom = 14.dp))
                TextButton(onClick = onFeatures, modifier = Modifier.align(Alignment.Start)) {
                    Text("Explore LinkTube features  →", color = RefBlue, fontWeight = FontWeight.Bold)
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
                        Text(video.first, color = RefInk, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        Spacer(Modifier.height(5.dp))
                        Text(video.second, color = RefMuted, fontSize = 10.sp)
                        Text("LinkTube Creators", color = RefBlue, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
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
        modifier = Modifier.fillMaxSize().background(RefBackground)
    ) {
        Surface(color = Color.White, shadowElevation = 1.dp) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) { Icon(Icons.Filled.ArrowBack, contentDescription = "Back", tint = RefInk) }
                Text("Features", color = RefInk, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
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
                    RefBrandLogo(size = 54)
                    Spacer(Modifier.height(5.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Link", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.ExtraBold)
                        Text("Tube", color = Color(0xFFFFD9E0), fontSize = 25.sp, fontWeight = FontWeight.ExtraBold)
                    }
                    Text("More Than Just a Video Platform", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }
            Text("Explore what you can do", color = RefInk, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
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
                                            Icon(feature.third, contentDescription = feature.first, tint = RefBlue, modifier = Modifier.size(22.dp))
                                        }
                                    }
                                    Text(feature.first, color = RefInk, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 2)
                                    Text(feature.second, color = RefMuted, fontSize = 9.sp, lineHeight = 13.sp, maxLines = 3, overflow = TextOverflow.Ellipsis)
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
                    Text("Join LinkTube Today!", color = RefInk, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                    Text("Discover, create and connect with a growing community.", color = RefMuted, fontSize = 11.sp, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 5.dp, bottom = 12.dp))
                    Button(
                        onClick = onJoin,
                        modifier = Modifier.fillMaxWidth().height(44.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = RefRed)
                    ) {
                        Text("Get started", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
internal fun LinkTubeSideNavigation(
    selected: String,
    onNavigate: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 2.dp, top = 20.dp, bottom = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(R.drawable.linktube_logo),
                contentDescription = "LinkTube logo",
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(48.dp)
            )
            Spacer(Modifier.width(10.dp))
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Link", color = RefInk, fontSize = 23.sp, fontWeight = FontWeight.ExtraBold)
                    Text("Tube", color = RefRed, fontSize = 23.sp, fontWeight = FontWeight.ExtraBold)
                }
                Text("Watch • Explore • Enjoy", color = RefMuted, fontSize = 10.sp)
            }
        }
        DrawerSectionTitle("LIBRARY")
        DrawerNavigationItem(Icons.Filled.Home, "Home", selected == "Home") { onNavigate("Home") }
        DrawerNavigationItem(Icons.Filled.Star, "Trending", selected == "Trending") { onNavigate("Trending") }
        DrawerNavigationItem(Icons.Filled.PlayArrow, "Shorts", selected == "Shorts") { onNavigate("Shorts") }
        DrawerNavigationItem(Icons.Filled.Subscriptions, "Subscriptions", selected == "Subscriptions") { onNavigate("Subscriptions") }
        DrawerNavigationDivider()
        DrawerNavigationItem(Icons.Filled.History, "History", selected == "History") { onNavigate("History") }
        DrawerNavigationItem(Icons.Filled.VideoLibrary, "Your Videos", selected == "Your Videos") { onNavigate("Your Videos") }
        DrawerNavigationItem(Icons.Filled.AccessTime, "Watch Later", selected == "Watch Later") { onNavigate("Watch Later") }
        DrawerNavigationItem(Icons.Filled.ThumbUp, "Liked Videos", selected == "Liked Videos") { onNavigate("Liked Videos") }
        DrawerNavigationItem(Icons.Filled.Download, "Downloads", selected == "Downloads") { onNavigate("Downloads") }
        DrawerNavigationDivider()
        DrawerSectionTitle("EXPLORE")
        DrawerNavigationItem(Icons.Filled.MusicNote, "Music", selected == "Music") { onNavigate("Music") }
        DrawerNavigationItem(Icons.Filled.SportsEsports, "Gaming", selected == "Gaming") { onNavigate("Gaming") }
        DrawerNavigationItem(Icons.Filled.Movie, "Movies", selected == "Movies") { onNavigate("Movies") }
        DrawerNavigationItem(Icons.Filled.Star, "Sports", selected == "Sports") { onNavigate("Sports") }
        DrawerNavigationItem(Icons.Filled.MoreVert, "More", selected == "More") { onNavigate("More") }
        DrawerNavigationDivider()
        DrawerSectionTitle("LINKTUBE")
        DrawerNavigationItem(Icons.Filled.AccountCircle, "Profile", selected == "Profile") { onNavigate("Profile") }
        DrawerNavigationItem(Icons.Filled.Explore, "Features", selected == "Features") { onNavigate("Features") }
        DrawerNavigationItem(Icons.Filled.MoreVert, "Platforms", selected == "Platforms") { onNavigate("Platforms") }
        Spacer(Modifier.height(18.dp))
        Text(
            "LinkTube  •  Watch. Explore. Enjoy.",
            color = RefMuted,
            fontSize = 10.sp,
            modifier = Modifier.padding(start = 10.dp, bottom = 18.dp)
        )
    }
}

@Composable
private fun DrawerSectionTitle(title: String) {
    Text(
        title,
        color = RefMuted,
        fontSize = 10.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.3.sp,
        modifier = Modifier.padding(start = 11.dp, top = 14.dp, bottom = 5.dp)
    )
}

@Composable
private fun DrawerNavigationItem(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp).clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = if (selected) Color(0xFFEAF0FF) else Color.Transparent
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                icon,
                contentDescription = label,
                tint = if (selected) RefBlue else RefInk,
                modifier = Modifier.size(21.dp)
            )
            Spacer(Modifier.width(17.dp))
            Text(
                label,
                color = if (selected) RefBlue else RefInk,
                fontSize = 13.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            )
        }
    }
}

@Composable
private fun DrawerNavigationDivider() {
    androidx.compose.material3.HorizontalDivider(
        color = Color(0xFFE9EBF0),
        modifier = Modifier.padding(vertical = 8.dp)
    )
}

@Composable
private fun RefBrandLogo(size: Int = 34) {
    Image(
        painter = painterResource(R.drawable.linktube_logo),
        contentDescription = "LinkTube logo",
        contentScale = ContentScale.Fit,
        modifier = Modifier.size(size.dp)
    )
}

@Composable
private fun RefAvatar(initials: String, size: Int, border: Int = 0) {
    Box(
        modifier = Modifier
            .size(size.dp)
            .clip(CircleShape)
            .background(Brush.linearGradient(listOf(RefRed, RefBlue)))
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
            Text(initials, color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = (size * 0.29f).sp)
        }
    }
}

@Composable
private fun HomeFeedCard(
    title: String,
    creator: String,
    views: String,
    image: Int,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(15.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column {
            Image(painterResource(image), contentDescription = title, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxWidth().height(190.dp))
            Row(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                RefAvatar(initials = creator.take(1), size = 38)
                Spacer(Modifier.width(9.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(title, color = RefInk, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 2)
                    Text("$creator  •  $views", color = RefMuted, fontSize = 10.sp)
                }
            }
        }
    }
}

@Composable
private fun ProfileMetric(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, color = RefInk, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
        Text(label, color = RefMuted, fontSize = 10.sp)
    }
}
