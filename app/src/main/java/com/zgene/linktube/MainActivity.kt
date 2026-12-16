package com.zgene.linktube

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.tooling.preview.Preview
import com.zgene.linktube.ui.theme.LinktubeTheme

private val LinkRed = Color(0xFFE53945)
private val LinkBlue = Color(0xFF2475E8)
private val PageBackground = Color(0xFFF5F7FB)
private val TextDark = Color(0xFF172033)
private val TextMuted = Color(0xFF778195)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            LinktubeTheme {
                LinkTubeApp()
            }
        }
    }
}

private data class FeedVideo(
    val id: Int,
    val creator: String,
    val title: String,
    val views: String,
    val age: String,
    val duration: String,
    val category: String,
    val previewTitle: String,
    val startColor: Color,
    val endColor: Color
)

private val sampleVideos = listOf(
    FeedVideo(
        id = 1,
        creator = "ZGene Network",
        title = "One place to discover videos from across platforms",
        views = "12.4K views",
        age = "2 hours ago",
        duration = "12:45",
        category = "Technology",
        previewTitle = "DISCOVER MORE",
        startColor = Color(0xFF172D57),
        endColor = Color(0xFF277CE8)
    ),
    FeedVideo(
        id = 2,
        creator = "Gaming World",
        title = "The next level starts here",
        views = "8.2K views",
        age = "5 hours ago",
        duration = "08:32",
        category = "Gaming",
        previewTitle = "GAME ON",
        startColor = Color(0xFF43216C),
        endColor = Color(0xFFCB385F)
    ),
    FeedVideo(
        id = 3,
        creator = "Music Studio",
        title = "Take a moment and enjoy the music",
        views = "25K views",
        age = "1 day ago",
        duration = "04:18",
        category = "Music",
        previewTitle = "FEEL THE MUSIC",
        startColor = Color(0xFF77305C),
        endColor = Color(0xFFE58D56)
    ),
    FeedVideo(
        id = 4,
        creator = "Learn With Us",
        title = "Learn something useful every day",
        views = "5.6K views",
        age = "2 days ago",
        duration = "09:16",
        category = "Education",
        previewTitle = "LEARN MORE",
        startColor = Color(0xFF14645D),
        endColor = Color(0xFF51A9A0)
    )
)

@Composable
private fun LinkTubeApp() {
    var selectedTab by remember { mutableStateOf("Home") }
    var selectedCategory by remember { mutableStateOf("For You") }
    var searchExpanded by remember { mutableStateOf(false) }
    var searchText by remember { mutableStateOf("") }
    val likedVideos = remember { mutableStateListOf<Int>() }

    Scaffold(
        containerColor = PageBackground,
        bottomBar = {
            LinkTubeBottomBar(
                selectedTab = selectedTab,
                onSelect = { selectedTab = it }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .windowInsetsPadding(WindowInsets.statusBars)
                .background(PageBackground)
        ) {
            LinkTubeHeader(
                searchExpanded = searchExpanded,
                onSearchClick = { searchExpanded = !searchExpanded },
                onProfileClick = { selectedTab = "Profile" }
            )

            if (searchExpanded) {
                OutlinedTextField(
                    value = searchText,
                    onValueChange = { searchText = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    placeholder = { Text("Search videos and creators") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp)
                )
            }

            when (selectedTab) {
                "Home" -> {
                    CategorySelector(
                        selectedCategory = selectedCategory,
                        onSelect = { selectedCategory = it }
                    )

                    val visibleVideos = sampleVideos.filter { video ->
                        val categoryMatches =
                            selectedCategory == "For You" ||
                                video.category == selectedCategory
                        val searchMatches =
                            searchText.isBlank() ||
                                video.title.contains(searchText, ignoreCase = true) ||
                                video.creator.contains(searchText, ignoreCase = true)
                        categoryMatches && searchMatches
                    }

                    if (visibleVideos.isEmpty()) {
                        EmptySearchResult()
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(
                                start = 14.dp,
                                end = 14.dp,
                                top = 14.dp,
                                bottom = 20.dp
                            ),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            items(
                                items = visibleVideos,
                                key = { video -> video.id }
                            ) { video ->
                                VideoCard(
                                    video = video,
                                    isLiked = video.id in likedVideos,
                                    onLike = {
                                        if (video.id in likedVideos) {
                                            likedVideos.remove(video.id)
                                        } else {
                                            likedVideos.add(video.id)
                                        }
                                    }
                                )
                            }
                        }
                    }
                }

                else -> {
                    SectionPlaceholder(selectedTab)
                }
            }
        }
    }
}

@Composable
private fun LinkTubeHeader(
    searchExpanded: Boolean,
    onSearchClick: () -> Unit,
    onProfileClick: () -> Unit
) {
    Surface(
        color = Color.White,
        shadowElevation = 2.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(LinkRed, LinkBlue)
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "▶",
                    color = Color.White,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Link",
                        color = LinkBlue,
                        fontSize = 23.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "Tube",
                        color = LinkRed,
                        fontSize = 23.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
                Text(
                    text = "Discover. Watch. Connect.",
                    color = TextMuted,
                    fontSize = 10.sp
                )
            }

            Surface(
                modifier = Modifier
                    .size(40.dp)
                    .clickable(onClick = onSearchClick),
                shape = CircleShape,
                color = PageBackground
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = if (searchExpanded) "×" else "⌕",
                        color = TextDark,
                        fontSize = 24.sp
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Surface(
                modifier = Modifier
                    .size(40.dp)
                    .clickable(onClick = onProfileClick),
                shape = CircleShape,
                color = Color(0xFFFFEEF0)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "●",
                        color = LinkRed,
                        fontSize = 19.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun CategorySelector(
    selectedCategory: String,
    onSelect: (String) -> Unit
) {
    val categories = listOf(
        "For You",
        "Technology",
        "Gaming",
        "Music",
        "Education"
    )

    LazyRow(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 11.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(categories) { category ->
            FilterChip(
                selected = selectedCategory == category,
                onClick = { onSelect(category) },
                label = {
                    Text(
                        text = category,
                        fontWeight = FontWeight.SemiBold
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = LinkBlue,
                    selectedLabelColor = Color.White,
                    containerColor = PageBackground,
                    labelColor = TextDark
                )
            )
        }
    }
}

@Composable
private fun VideoCard(
    video: FeedVideo,
    isLiked: Boolean,
    onLike: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                colors = listOf(LinkBlue, LinkRed)
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = video.creator.first().uppercase(),
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = video.creator,
                            color = TextDark,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "✓",
                            color = LinkBlue,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = video.views + " • " + video.age,
                        color = TextMuted,
                        fontSize = 10.sp
                    )
                }

                Text(
                    text = "⋮",
                    color = TextMuted,
                    fontSize = 22.sp
                )
            }

            VideoThumbnail(video)

            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = video.title,
                    color = TextDark,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(22.dp)
                ) {
                    Text(
                        text = if (isLiked) "♥ Liked" else "♡ Like",
                        color = if (isLiked) LinkRed else TextMuted,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.clickable(onClick = onLike)
                    )
                    Text(
                        text = "▢ Comment",
                        color = TextMuted,
                        fontSize = 13.sp
                    )
                    Text(
                        text = "↗ Share",
                        color = TextMuted,
                        fontSize = 13.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun VideoThumbnail(video: FeedVideo) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(205.dp)
            .background(
                Brush.linearGradient(
                    colors = listOf(video.startColor, video.endColor)
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "LINKTUBE PREVIEW",
                color = Color.White.copy(alpha = 0.78f),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 3.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = video.previewTitle,
                color = Color.White,
                fontSize = 24.sp,
                fontWeight = FontWeight.ExtraBold
            )

            Spacer(modifier = Modifier.height(18.dp))

            Surface(
                shape = CircleShape,
                color = Color.White.copy(alpha = 0.96f)
            ) {
                Box(
                    modifier = Modifier.size(50.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "▶",
                        color = LinkRed,
                        fontSize = 20.sp
                    )
                }
            }
        }

        Text(
            text = video.duration,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(10.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(Color.Black.copy(alpha = 0.75f))
                .padding(horizontal = 7.dp, vertical = 4.dp),
            color = Color.White,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun EmptySearchResult() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "No matching videos found",
            color = TextMuted,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun LinkTubeBottomBar(
    selectedTab: String,
    onSelect: (String) -> Unit
) {
    val tabs = listOf(
        Triple("Home", "⌂", "Home"),
        Triple("Shorts", "▣", "Shorts"),
        Triple("Create", "+", "Create"),
        Triple("Subscriptions", "▤", "Subscriptions"),
        Triple("Profile", "●", "Profile")
    )

    NavigationBar(
        containerColor = Color.White,
        tonalElevation = 4.dp
    ) {
        tabs.forEach { (label, symbol, destination) ->
            NavigationBarItem(
                selected = selectedTab == destination,
                onClick = { onSelect(destination) },
                icon = {
                    Text(
                        text = symbol,
                        fontSize = if (destination == "Create") 25.sp else 21.sp,
                        fontWeight = FontWeight.Bold
                    )
                },
                label = {
                    Text(
                        text = label,
                        fontSize = 9.sp,
                        maxLines = 1
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = LinkBlue,
                    selectedTextColor = LinkBlue,
                    indicatorColor = Color(0xFFE8F1FF),
                    unselectedIconColor = TextMuted,
                    unselectedTextColor = TextMuted
                )
            )
        }
    }
}

@Composable
private fun SectionPlaceholder(section: String) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = section,
            fontSize = 28.sp,
            fontWeight = FontWeight.ExtraBold,
            color = LinkBlue
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "The " + section + " section will be developed in the next LinkTube stages.",
            color = TextMuted,
            fontSize = 14.sp,
            textAlign = TextAlign.Center
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun LinkTubePreview() {
    LinktubeTheme {
        LinkTubeApp()
    }
}
