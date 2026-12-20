package com.zgene.linktube

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage

/**
 * Shows a YouTube thumbnail only. Non-YouTube URLs are never sent to
 * third-party oEmbed or metadata services.
 */
@Composable
internal fun LinkTubeVideoThumbnail(
    rawUrl: String?,
    platformName: String,
    contentDescription: String,
    modifier: Modifier = Modifier
) {
    val sourceUrl = rawUrl?.trim().orEmpty()
    val imageUrl = remember(sourceUrl) { youtubeThumbnailUrl(sourceUrl) }
    // Keep the existing call-site API, but the video surface is YouTube-only.
    val label = platformName.takeIf { it.equals("YouTube", ignoreCase = true) } ?: "YouTube"

    Box(
        modifier = modifier.background(
            Brush.linearGradient(listOf(Color(0xFF5A111B), Color(0xFFAB2532)))
        ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label.uppercase(),
            color = Color.White.copy(alpha = 0.90f),
            fontSize = 12.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 1.sp
        )
        if (!imageUrl.isNullOrBlank()) {
            AsyncImage(
                model = imageUrl,
                contentDescription = contentDescription,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        }
    }
}
