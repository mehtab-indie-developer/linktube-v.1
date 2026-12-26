package com.zgene.linktube

import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val GamesLinkBlue = Color(0xFF075CE5)

private data class LinkTubeGameListing(
    val id: String,
    val name: String,
    val developer: String,
    val genre: String,
    val rating: String,
    val downloads: String,
    val size: String,
    val version: String,
    val description: String,
    val whatsNew: String,
    val artworkTitle: String,
    val firstColor: Color,
    val secondColor: Color,
    val tags: List<String>
)

private val linkTubeSampleGames = listOf(
    LinkTubeGameListing(
        "shadow-strike", "Shadow Strike", "NovaForge Studio", "Action · Adventure",
        "4.7", "1M+", "385 MB", "1.2",
        "Enter a world of battles, missions and exploration. Build your warrior, unlock new abilities and face challenging opponents in a cinematic action adventure.",
        "New missions, improved gameplay and performance updates.", "SHADOW STRIKE",
        Color(0xFF101D35), Color(0xFF426F9D),
        listOf("Action", "Adventure", "3D Graphics", "Single Player", "Fantasy")
    ),
    LinkTubeGameListing(
        "turbo-drift", "Turbo Drift", "NightShift Games", "Racing",
        "4.6", "500K+", "248 MB", "2.0",
        "Tune your ride, master demanding tracks and compete in high-speed races across a range of environments.",
        "New cars, fresh tracks and handling improvements.", "TURBO DRIFT",
        Color(0xFF27164C), Color(0xFFCA5938),
        listOf("Racing", "Cars", "Single Player", "3D Graphics")
    ),
    LinkTubeGameListing(
        "battle-zone", "Battle Zone", "Ironpeak Studio", "Action",
        "4.5", "250K+", "420 MB", "1.5",
        "Build your squad, plan every move and take on challenging missions in a tactical action experience.",
        "Balance updates and new challenge missions.", "BATTLE ZONE",
        Color(0xFF371C2A), Color(0xFF9B473C),
        listOf("Action", "Strategy", "Multiplayer", "Tactical")
    ),
    LinkTubeGameListing(
        "puzzle-world", "Puzzle World", "Pixel Orchard", "Puzzle",
        "4.8", "2M+", "96 MB", "3.1",
        "Relax, solve clever challenges and discover a colourful world filled with new puzzles.",
        "More levels and daily puzzle challenges.", "PUZZLE WORLD",
        Color(0xFF155A58), Color(0xFF77B77B),
        listOf("Puzzle", "Casual", "Offline", "Family")
    ),
    LinkTubeGameListing(
        "champion-league", "Champion League", "Playmakers Studio", "Sports",
        "4.4", "800K+", "310 MB", "1.8",
        "Build your dream team, compete in tournaments and take your club to the top.",
        "Updated tournament mode and team kits.", "CHAMPION LEAGUE",
        Color(0xFF123C38), Color(0xFF428A68),
        listOf("Sports", "Football", "Competition", "Multiplayer")
    ),
    LinkTubeGameListing(
        "galaxy-explorer", "Galaxy Explorer", "Nova Orbit", "Adventure",
        "4.6", "120K+", "515 MB", "1.0",
        "Explore distant planets, discover hidden worlds and uncover the secrets of a vast galaxy.",
        "First release.", "GALAXY EXPLORER",
        Color(0xFF251B50), Color(0xFF536BA8),
        listOf("Adventure", "Space", "Exploration", "3D Graphics")
    )
)

@Composable
internal fun LinkTubeGamesScreen(
    onBackToHome: () -> Unit,
    onOpenPass: () -> Unit
) {
    var selectedGame by remember { mutableStateOf<LinkTubeGameListing?>(null) }
    var showDeveloperDashboard by remember { mutableStateOf(false) }

    BackHandler {
        when {
            selectedGame != null -> selectedGame = null
            showDeveloperDashboard -> showDeveloperDashboard = false
            else -> onBackToHome()
        }
    }

    when {
        selectedGame != null -> LinkTubeGameDetailsScreen(
            game = selectedGame!!,
            onBack = { selectedGame = null }
        )
        showDeveloperDashboard -> LinkTubeDeveloperDashboard(
            onBack = { showDeveloperDashboard = false },
            onOpenPass = onOpenPass
        )
        else -> LinkTubeGameStoreScreen(
            games = linkTubeSampleGames,
            onOpenGame = { selectedGame = it },
            onOpenDeveloper = { showDeveloperDashboard = true }
        )
    }
}

@Composable
private fun LinkTubeGameStoreScreen(
    games: List<LinkTubeGameListing>,
    onOpenGame: (LinkTubeGameListing) -> Unit,
    onOpenDeveloper: () -> Unit
) {
    var selectedTab by remember { mutableStateOf("For you") }
    var selectedCategory by remember { mutableStateOf("All") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LinkTubeAppTheme.background)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 18.dp, end = 12.dp, top = 12.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text("Games", color = LinkTubeAppTheme.text, fontSize = 25.sp, fontWeight = FontWeight.ExtraBold)
                Text("Discover your next game", color = LinkTubeAppTheme.mutedText, fontSize = 11.sp)
            }
            OutlinedButton(
                onClick = onOpenDeveloper,
                contentPadding = PaddingValues(horizontal = 13.dp, vertical = 8.dp),
                shape = RoundedCornerShape(22.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, GamesLinkBlue)
            ) {
                Text("Developer", color = GamesLinkBlue, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(LinkTubeAppTheme.surfaceMuted)
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Filled.Search, contentDescription = null, tint = LinkTubeAppTheme.mutedText)
            Spacer(Modifier.width(10.dp))
            Text("Search games", color = LinkTubeAppTheme.mutedText, fontSize = 13.sp)
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, top = 15.dp, bottom = 9.dp),
            horizontalArrangement = Arrangement.spacedBy(23.dp)
        ) {
            listOf("For you", "Premium", "New", "Categories").forEach { tab ->
                Column(
                    modifier = Modifier.clickable { selectedTab = tab },
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        tab,
                        color = if (selectedTab == tab) GamesLinkBlue else LinkTubeAppTheme.mutedText,
                        fontSize = 13.sp,
                        fontWeight = if (selectedTab == tab) FontWeight.Bold else FontWeight.Medium
                    )
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(3.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(if (selectedTab == tab) GamesLinkBlue else Color.Transparent)
                    )
                }
            }
        }

        when (selectedTab) {
            "Categories" -> LinkTubeGameCategories(
                selectedCategory = selectedCategory,
                onSelectCategory = { selectedCategory = it },
                games = games,
                onOpenGame = onOpenGame
            )
            "Premium" -> LinkTubeGameListingSection(
                title = "Premium games",
                subtitle = "Discover standout gaming experiences",
                games = games.filter { it.id == "shadow-strike" || it.id == "galaxy-explorer" },
                onOpenGame = onOpenGame
            )
            "New" -> LinkTubeGameListingSection(
                title = "New & updated",
                subtitle = "Fresh additions to LinkTube Games",
                games = games.reversed(),
                onOpenGame = onOpenGame
            )
            else -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(19.dp)
            ) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Featured game", color = LinkTubeAppTheme.text, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
                        LinkTubeFeaturedGameCard(games.first(), onClick = { onOpenGame(games.first()) })
                    }
                }
                item {
                    LinkTubeHorizontalGameSection(
                        title = "Popular games",
                        subtitle = "Games players are exploring",
                        games = games.take(4),
                        onOpenGame = onOpenGame
                    )
                }
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("New & updated", color = LinkTubeAppTheme.text, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
                        games.takeLast(2).forEach { game ->
                            LinkTubeCompactGameRow(game = game, onClick = { onOpenGame(game) })
                        }
                    }
                }
                item {
                    LinkTubeHorizontalGameSection(
                        title = "Games you might like",
                        subtitle = "Picked for different play styles",
                        games = games.drop(1).take(4),
                        onOpenGame = onOpenGame
                    )
                }
            }
        }
    }
}

@Composable
private fun LinkTubeGameCategories(
    selectedCategory: String,
    onSelectCategory: (String) -> Unit,
    games: List<LinkTubeGameListing>,
    onOpenGame: (LinkTubeGameListing) -> Unit
) {
    val categories = listOf("All", "Action", "Adventure", "Racing", "Sports", "Puzzle")
    val filtered = if (selectedCategory == "All") games else games.filter {
        it.genre.contains(selectedCategory, ignoreCase = true) ||
            it.tags.any { tag -> tag.equals(selectedCategory, ignoreCase = true) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            categories.forEach { category ->
                Surface(
                    modifier = Modifier.clickable { onSelectCategory(category) },
                    shape = RoundedCornerShape(22.dp),
                    color = if (selectedCategory == category) LinkTubeAppTheme.selectedSurface else LinkTubeAppTheme.surface
                ) {
                    Text(
                        category,
                        modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp),
                        color = if (selectedCategory == category) GamesLinkBlue else LinkTubeAppTheme.text,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
        Text(
            if (selectedCategory == "All") "Explore all games" else "$selectedCategory games",
            color = LinkTubeAppTheme.text,
            fontSize = 17.sp,
            fontWeight = FontWeight.ExtraBold
        )
        filtered.forEach { game ->
            LinkTubeCompactGameRow(game = game, onClick = { onOpenGame(game) })
        }
    }
}

@Composable
private fun LinkTubeGameListingSection(
    title: String,
    subtitle: String,
    games: List<LinkTubeGameListing>,
    onOpenGame: (LinkTubeGameListing) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(13.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(title, color = LinkTubeAppTheme.text, fontSize = 19.sp, fontWeight = FontWeight.ExtraBold)
                Text(subtitle, color = LinkTubeAppTheme.mutedText, fontSize = 11.sp)
            }
        }
        items(games, key = { it.id }) { game ->
            LinkTubeCompactGameRow(game = game, onClick = { onOpenGame(game) })
        }
    }
}

@Composable
private fun LinkTubeFeaturedGameCard(game: LinkTubeGameListing, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = LinkTubeAppTheme.surfaceElevated),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, LinkTubeAppTheme.outline)
    ) {
        Column {
            LinkTubeGameArtwork(game = game, modifier = Modifier.fillMaxWidth().height(174.dp), featured = true)
            Column(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(game.name, color = LinkTubeAppTheme.text, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.weight(1f))
                    Text("FEATURED", color = GamesLinkBlue, fontSize = 9.sp, fontWeight = FontWeight.Black)
                }
                Text(game.developer, color = LinkTubeAppTheme.mutedText, fontSize = 11.sp)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Star, contentDescription = null, tint = Color(0xFFFFB21A), modifier = Modifier.size(14.dp))
                    Text(" " + game.rating + "  ·  " + game.genre, color = LinkTubeAppTheme.mutedText, fontSize = 10.sp)
                }
            }
        }
    }
}

@Composable
private fun LinkTubeHorizontalGameSection(
    title: String,
    subtitle: String,
    games: List<LinkTubeGameListing>,
    onOpenGame: (LinkTubeGameListing) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, color = LinkTubeAppTheme.text, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
            Text(subtitle, color = LinkTubeAppTheme.mutedText, fontSize = 10.sp)
        }
        LazyRow(horizontalArrangement = Arrangement.spacedBy(11.dp)) {
            items(games, key = { it.id }) { game ->
                Column(
                    modifier = Modifier.width(142.dp).clickable { onOpenGame(game) },
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    LinkTubeGameArtwork(game = game, modifier = Modifier.fillMaxWidth().aspectRatio(1f))
                    Text(game.name, color = LinkTubeAppTheme.text, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(game.genre, color = LinkTubeAppTheme.mutedText, fontSize = 10.sp, maxLines = 1)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Star, contentDescription = null, tint = Color(0xFFFFB21A), modifier = Modifier.size(12.dp))
                        Text(" " + game.rating, color = LinkTubeAppTheme.mutedText, fontSize = 10.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun LinkTubeCompactGameRow(game: LinkTubeGameListing, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(11.dp)
    ) {
        LinkTubeGameArtwork(game = game, modifier = Modifier.size(68.dp), iconOnly = true)
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(game.name, color = LinkTubeAppTheme.text, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            Text(game.developer, color = LinkTubeAppTheme.mutedText, fontSize = 10.sp)
            Text(game.genre, color = LinkTubeAppTheme.mutedText, fontSize = 10.sp)
        }
        Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Star, contentDescription = null, tint = Color(0xFFFFB21A), modifier = Modifier.size(12.dp))
                Text(game.rating, color = LinkTubeAppTheme.text, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
            }
            Text(game.size, color = LinkTubeAppTheme.mutedText, fontSize = 9.sp)
        }
    }
}

@Composable
private fun LinkTubeGameArtwork(
    game: LinkTubeGameListing,
    modifier: Modifier = Modifier,
    featured: Boolean = false,
    iconOnly: Boolean = false
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(if (iconOnly) 17.dp else 16.dp))
            .background(Brush.linearGradient(listOf(game.firstColor, game.secondColor, game.firstColor.copy(alpha = 0.9f)))),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(12.dp)
                .size(if (featured) 100.dp else 58.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.08f))
        )
        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(10.dp)
                .size(if (featured) 66.dp else 34.dp)
                .clip(CircleShape)
                .background(Color.Black.copy(alpha = 0.10f))
        )
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Icon(
                Icons.Filled.SportsEsports,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.95f),
                modifier = Modifier.size(when {
                    iconOnly -> 32.dp
                    featured -> 68.dp
                    else -> 43.dp
                })
            )
            if (!iconOnly && featured) {
                Text(game.artworkTitle, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Black, letterSpacing = 1.5.sp)
            }
        }
    }
}

@Composable
private fun LinkTubeGameDetailsScreen(
    game: LinkTubeGameListing,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var saved by remember(game.id) { mutableStateOf(false) }
    var showMoreMenu by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize().background(LinkTubeAppTheme.background)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 8.dp, end = 8.dp, top = 5.dp, bottom = 5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Filled.ArrowBack, contentDescription = "Back to games", tint = LinkTubeAppTheme.text)
            }
            Text("Games", modifier = Modifier.weight(1f), color = LinkTubeAppTheme.text, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            IconButton(onClick = {
                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, game.name + " on LinkTube Games")
                }
                context.startActivity(Intent.createChooser(intent, "Share game"))
            }) {
                Icon(Icons.Filled.Share, contentDescription = "Share game", tint = LinkTubeAppTheme.text)
            }
            Box {
                IconButton(onClick = { showMoreMenu = true }) {
                    Icon(Icons.Filled.MoreVert, contentDescription = "More options", tint = LinkTubeAppTheme.text)
                }
                DropdownMenu(expanded = showMoreMenu, onDismissRequest = { showMoreMenu = false }) {
                    DropdownMenuItem(
                        text = { Text(if (saved) "Remove from wishlist" else "Add to wishlist") },
                        leadingIcon = {
                            Icon(if (saved) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder, contentDescription = null)
                        },
                        onClick = {
                            saved = !saved
                            showMoreMenu = false
                            Toast.makeText(context, if (saved) "Added to wishlist" else "Removed from wishlist", Toast.LENGTH_SHORT).show()
                        }
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(15.dp)
        ) {
            item {
                LinkTubeGameArtwork(
                    game = game,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp).height(190.dp),
                    featured = true
                )
            }
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(13.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LinkTubeGameArtwork(game = game, modifier = Modifier.size(82.dp), iconOnly = true)
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(game.name, color = LinkTubeAppTheme.text, fontSize = 21.sp, fontWeight = FontWeight.ExtraBold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        Text(game.developer, color = GamesLinkBlue, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        Text(game.genre, color = LinkTubeAppTheme.mutedText, fontSize = 10.sp)
                    }
                }
            }
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    LinkTubeGameMetric(game.rating, "Rating", star = true)
                    LinkTubeGameMetric(game.downloads, "Downloads")
                    LinkTubeGameMetric(game.size, "Game size")
                }
            }
            item {
                Button(
                    onClick = {
                        Toast.makeText(context, "This sample listing is not published for download yet.", Toast.LENGTH_LONG).show()
                    },
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).height(48.dp),
                    shape = RoundedCornerShape(13.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = GamesLinkBlue)
                ) {
                    Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Install", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            }
            item {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    Text("Screenshots", color = LinkTubeAppTheme.text, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(3) { index ->
                            Box(
                                modifier = Modifier
                                    .width(176.dp)
                                    .height(246.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(Brush.linearGradient(listOf(game.firstColor.copy(alpha = 0.96f), game.secondColor, game.firstColor))),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(9.dp)) {
                                    Icon(Icons.Filled.SportsEsports, contentDescription = null, tint = Color.White, modifier = Modifier.size(54.dp))
                                    Text(
                                        when (index) {
                                            0 -> game.name.uppercase()
                                            1 -> "GAMEPLAY"
                                            else -> "EXPLORE MORE"
                                        },
                                        color = Color.White,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Black,
                                        letterSpacing = 1.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }
            item {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("About this game", color = LinkTubeAppTheme.text, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
                    Text(game.description, color = LinkTubeAppTheme.mutedText, fontSize = 12.sp, lineHeight = 19.sp)
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                        game.tags.forEach { tag ->
                            Surface(color = LinkTubeAppTheme.surfaceMuted, shape = RoundedCornerShape(18.dp)) {
                                Text(tag, modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp), color = LinkTubeAppTheme.text, fontSize = 10.sp, fontWeight = FontWeight.Medium)
                            }
                        }
                    }
                }
            }
            item {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text("What's new", color = LinkTubeAppTheme.text, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
                    Text("Version " + game.version, color = LinkTubeAppTheme.mutedText, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                    Text(game.whatsNew, color = LinkTubeAppTheme.mutedText, fontSize = 12.sp, lineHeight = 18.sp)
                }
            }
            item {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    Text("About the developer", color = LinkTubeAppTheme.text, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(LinkTubeAppTheme.surfaceElevated)
                            .border(1.dp, LinkTubeAppTheme.outline, RoundedCornerShape(14.dp))
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier.size(43.dp).clip(RoundedCornerShape(12.dp)).background(LinkTubeAppTheme.selectedSurface),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.SportsEsports, contentDescription = null, tint = GamesLinkBlue)
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(game.developer, color = LinkTubeAppTheme.text, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text("Game developer on LinkTube", color = LinkTubeAppTheme.mutedText, fontSize = 10.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LinkTubeGameMetric(value: String, label: String, star: Boolean = false) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(value, color = LinkTubeAppTheme.text, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
            if (star) {
                Spacer(Modifier.width(3.dp))
                Icon(Icons.Filled.Star, contentDescription = null, tint = Color(0xFFFFB21A), modifier = Modifier.size(12.dp))
            }
        }
        Text(label, color = LinkTubeAppTheme.mutedText, fontSize = 9.sp)
    }
}

@Composable
private fun LinkTubeDeveloperDashboard(
    onBack: () -> Unit,
    onOpenPass: () -> Unit
) {
    val context = LocalContext.current

    Column(modifier = Modifier.fillMaxSize().background(LinkTubeAppTheme.background)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 8.dp, end = 16.dp, top = 7.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Filled.ArrowBack, contentDescription = "Back to games", tint = LinkTubeAppTheme.text)
            }
            Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text("Developer Dashboard", color = LinkTubeAppTheme.text, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
                Text("LinkTube Games Studio", color = LinkTubeAppTheme.mutedText, fontSize = 10.sp)
            }
        }

        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(15.dp)
        ) {
            Box(
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp))
                    .background(Brush.linearGradient(listOf(Color(0xFF101E36), Color(0xFF244F83), Color(0xFF1769D2))))
                    .padding(19.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("LINKTUBE GAME STUDIO", color = Color(0xFFBFD8FF), fontSize = 9.sp, fontWeight = FontWeight.Black, letterSpacing = 1.4.sp)
                    Text("Bring your game to players.", color = Color.White, fontSize = 23.sp, lineHeight = 28.sp, fontWeight = FontWeight.ExtraBold)
                    Text("Create your game listing and publish it on LinkTube Games.", color = Color(0xFFD8E7F8), fontSize = 11.sp, lineHeight = 16.sp)
                }
            }

            Text("Publish a game", color = LinkTubeAppTheme.text, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = LinkTubeAppTheme.surfaceElevated),
                border = androidx.compose.foundation.BorderStroke(1.dp, LinkTubeAppTheme.outline)
            ) {
                Column(modifier = Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    Box(
                        modifier = Modifier.size(48.dp).clip(RoundedCornerShape(14.dp)).background(LinkTubeAppTheme.selectedSurface),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Filled.Download, contentDescription = null, tint = GamesLinkBlue, modifier = Modifier.size(25.dp))
                    }
                    Text("Upload a new game", color = LinkTubeAppTheme.text, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    Text(
                        "Add your game file, icon, screenshots, description and store details.",
                        color = LinkTubeAppTheme.mutedText,
                        fontSize = 11.sp,
                        lineHeight = 16.sp
                    )
                    Button(
                        onClick = {
                            Toast.makeText(context, "Developer Pass is required to upload games.", Toast.LENGTH_SHORT).show()
                            onOpenPass()
                        },
                        modifier = Modifier.fillMaxWidth().height(46.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = GamesLinkBlue)
                    ) {
                        Text("Unlock with Developer Pass", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    Text(
                        "Game publishing is reserved for Developer Pass accounts. Purchase verification will be connected with Google Play Billing.",
                        color = LinkTubeAppTheme.mutedText,
                        fontSize = 9.sp,
                        lineHeight = 14.sp
                    )
                }
            }

            Text("My games", color = LinkTubeAppTheme.text, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = LinkTubeAppTheme.surfaceElevated),
                border = androidx.compose.foundation.BorderStroke(1.dp, LinkTubeAppTheme.outline)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp, horizontal = 18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Filled.SportsEsports, contentDescription = null, tint = LinkTubeAppTheme.mutedText, modifier = Modifier.size(38.dp))
                    Text("No games published yet", color = LinkTubeAppTheme.text, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Text("Your published games and drafts will appear here.", color = LinkTubeAppTheme.mutedText, fontSize = 10.sp, textAlign = TextAlign.Center)
                }
            }
            Spacer(Modifier.height(10.dp))
        }
    }
}
