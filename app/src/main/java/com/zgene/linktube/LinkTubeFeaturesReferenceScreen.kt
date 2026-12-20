package com.zgene.linktube

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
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
private val CreatorInk get() = LinkTubeAppTheme.text
private val CreatorMuted get() = LinkTubeAppTheme.mutedText
private val CreatorBackground get() = LinkTubeAppTheme.background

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
        Surface(color = LinkTubeAppTheme.surfaceElevated, shadowElevation = 1.dp) {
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
                        painter = painterResource(R.drawable.linktube_official_logo),
                        contentDescription = "Official LinkTube logo",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(92.dp)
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
                                colors = CardDefaults.cardColors(containerColor = LinkTubeAppTheme.surfaceElevated),
                                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxSize().padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Surface(shape = RoundedCornerShape(11.dp), color = LinkTubeAppTheme.selectedSurface) {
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

