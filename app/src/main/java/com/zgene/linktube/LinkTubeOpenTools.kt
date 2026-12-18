package com.zgene.linktube

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.filled.VideoFile
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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

private val OpenBlue = Color(0xFF075CE5)
private val OpenRed = Color(0xFFED102B)
private val OpenInk = Color(0xFF111827)
private val OpenMuted = Color(0xFF687386)

@Composable
internal fun LinkTubeOpenToolsScreen() {
    var selectedTool by remember { mutableStateOf<String?>(null) }
    Column(modifier = Modifier.fillMaxSize().background(Color(0xFFF7F8FC)).padding(16.dp)) {
        if (selectedTool == null) {
            Text("OPEN", color = OpenBlue, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
            Text("Create more with LinkTube", color = OpenInk, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Text("Your tools for video and audio.", color = OpenMuted, fontSize = 13.sp)
            Spacer(Modifier.height(18.dp))
            OpenToolCard("Video Downloader", "Paste a link, check available downloads and choose quality.", Icons.Filled.Download) { selectedTool = "Video Downloader" }
            OpenToolCard("Video to Audio", "Extract audio from a video and prepare an audio file.", Icons.Filled.AudioFile) { selectedTool = "Video to Audio" }
            OpenToolCard("Music Remix Studio", "Arrange and mix multiple audio tracks simultaneously.", Icons.Filled.MusicNote) { selectedTool = "Music Remix Studio" }
        } else {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { selectedTool = null }) {
                    Icon(Icons.Filled.ArrowBack, contentDescription = "Back", tint = OpenBlue)
                }
                Text(selectedTool!!, color = OpenInk, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(12.dp))
            when (selectedTool) {
                "Video Downloader" -> DownloaderToolInfo()
                "Video to Audio" -> ConverterToolInfo()
                else -> RemixToolInfo()
            }
        }
    }
}

@Composable
private fun OpenToolCard(title: String, description: String, icon: ImageVector, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp), shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = Color.White), elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)) {
        Row(modifier = Modifier.fillMaxWidth().padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = OpenBlue, modifier = Modifier.size(30.dp))
            Column(Modifier.weight(1f).padding(start = 14.dp)) {
                Text(title, color = OpenInk, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Text(description, color = OpenMuted, fontSize = 12.sp)
            }
            Text("›", color = OpenRed, fontSize = 28.sp)
        }
    }
}

@Composable
private fun OutputAdNotice(buttonText: String, detail: String) {
    Column(Modifier.fillMaxWidth()) {
        Button(onClick = {}, enabled = false, modifier = Modifier.fillMaxWidth().height(52.dp), colors = ButtonDefaults.buttonColors(disabledContainerColor = OpenBlue, disabledContentColor = Color.White), shape = RoundedCornerShape(14.dp)) {
            Text(buttonText, fontWeight = FontWeight.Bold)
        }
        Text(detail, color = OpenMuted, fontSize = 11.sp, modifier = Modifier.padding(top = 8.dp))
        Text("Output processing is being built. This button is not active yet.", color = OpenRed, fontSize = 11.sp)
    }
}

@Composable
private fun DownloaderToolInfo() {
    var url by remember { mutableStateOf("") }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Paste a video link and check which downloadable qualities are actually available.", color = OpenMuted, fontSize = 13.sp)
        OutlinedTextField(value = url, onValueChange = { url = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Video URL") }, placeholder = { Text("https://…") }, singleLine = true)
        OutlinedButton(onClick = {}, enabled = false, modifier = Modifier.fillMaxWidth()) { Text("CHECK VIDEO") }
        Text("Available quality options will appear here after the link is checked.", color = OpenMuted, fontSize = 12.sp)
        OutputAdNotice("▶ Watch Ad & Download", "Watch a full rewarded ad to start your download.")
    }
}

@Composable
private fun ConverterToolInfo() {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Choose a video, select an audio format and create an audio file.", color = OpenMuted, fontSize = 13.sp)
        OutlinedButton(onClick = {}, enabled = false, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Filled.VideoFile, contentDescription = null)
            Text("  SELECT VIDEO")
        }
        Text("Output format: MP3 / WAV", color = OpenInk, fontWeight = FontWeight.SemiBold)
        OutputAdNotice("▶ Watch Ad & Convert", "Complete the rewarded ad to convert and download your audio.")
    }
}

@Composable
private fun RemixToolInfo() {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Add audio tracks, trim each track, set its position and volume. Tracks play simultaneously.", color = OpenMuted, fontSize = 13.sp)
        OutlinedButton(onClick = {}, enabled = false, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Filled.MusicNote, contentDescription = null)
            Text("  ADD AUDIO TRACK")
        }
        Text("Your track timeline and mix controls will appear here.", color = OpenMuted, fontSize = 12.sp)
        OutputAdNotice("▶ Watch Ad & Export", "Complete the rewarded ad to export your music mix.")
    }
}
