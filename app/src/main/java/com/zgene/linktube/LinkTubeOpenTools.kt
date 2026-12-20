package com.zgene.linktube

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.AudioFile
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val OpenBackground get() = LinkTubeAppTheme.background
private val OpenPanel get() = LinkTubeAppTheme.surface
private val OpenBlue = Color(0xFF075CE5)
private val OpenRed = Color(0xFFED102B)
private val OpenInk get() = LinkTubeAppTheme.text
private val OpenMuted get() = LinkTubeAppTheme.mutedText

@Composable
internal fun LinkTubeOpenToolsScreen() {
    var selectedTool by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier.fillMaxSize().background(OpenBackground).padding(16.dp)
    ) {
        if (selectedTool == null) {
            Text("LINKTUBE FEATURES", color = OpenBlue, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.5.sp)
            Text("Create more with LinkTube", color = OpenInk, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Text("Download, convert and remix your media.", color = OpenMuted, fontSize = 12.sp)
            Spacer(Modifier.height(18.dp))
            OpenToolCard(
                title = "Video Downloader",
                description = "Check accessible media sources, select quality and download.",
                icon = Icons.Filled.Download,
                accent = Color(0xFF4CA6FF)
            ) { selectedTool = "Video Downloader" }
            OpenToolCard(
                title = "Video to Audio",
                description = "Extract audio from video and encode an M4A file.",
                icon = Icons.Filled.AudioFile,
                accent = Color(0xFF6EAFFF)
            ) { selectedTool = "Video to Audio" }
            OpenToolCard(
                title = "Music Remix Studio",
                description = "Layer audio tracks, trim sections, adjust volume and export.",
                icon = Icons.Filled.MusicNote,
                accent = Color(0xFFFF9C65)
            ) { selectedTool = "Music Remix Studio" }
            Spacer(Modifier.height(8.dp))
            Text(
                "Files are processed on your device. Downloading is limited to direct media files that are available to you.",
                color = OpenMuted,
                fontSize = 10.sp
            )
        } else {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { selectedTool = null }, modifier = Modifier.size(38.dp)) {
                    Icon(Icons.Filled.ArrowBack, contentDescription = "Back to tools", tint = OpenInk)
                }
                Column(Modifier.padding(start = 6.dp), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                    Text("FEATURES", color = OpenBlue, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.2.sp)
                    Text(selectedTool.orEmpty(), color = OpenInk, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(Modifier.height(9.dp))
            Box(Modifier.weight(1f).fillMaxWidth()) {
                when (selectedTool) {
                    "Video Downloader" -> LinkTubeDownloaderScreen()
                    "Video to Audio" -> LinkTubeConverterScreen()
                    "Music Remix Studio" -> LinkTubeRemixScreen()
                }
            }
        }
    }
}

@Composable
private fun OpenToolCard(
    title: String,
    description: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().padding(bottom = 11.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = OpenPanel),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 15.dp, vertical = 17.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(43.dp).background(
                    accent.copy(alpha = 0.14f),
                    RoundedCornerShape(12.dp)
                ),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(23.dp))
            }
            Column(
                modifier = Modifier.weight(1f).padding(start = 13.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(title, color = OpenInk, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Text(description, color = OpenMuted, fontSize = 10.sp, lineHeight = 14.sp)
            }
            Text("›", color = OpenRed, fontSize = 25.sp, fontWeight = FontWeight.Medium)
        }
    }
}
