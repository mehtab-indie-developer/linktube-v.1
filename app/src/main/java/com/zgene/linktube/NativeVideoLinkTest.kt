package com.zgene.linktube

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.URL

private const val NATIVE_TEST_VIDEO_URL =
    "https://test-videos.co.uk/vids/bigbuckbunny/mp4/h264/720/Big_Buck_Bunny_720_10s_1MB.mp4"
private const val NATIVE_TEST_POSTER_URL =
    "https://peach.blender.org/wp-content/uploads/poster_bunny_crop.jpg"

private val TestInk = Color(0xFF111827)
private val TestMuted = Color(0xFF687386)
private val TestRed = Color(0xFFED102B)
private val TestBlue = Color(0xFF075CE5)

/**
 * One isolated feed post that proves a direct video link can play in LinkTube
 * through Android Media3, without opening a browser or WebView.
 */
@androidx.annotation.OptIn(markerClass = [UnstableApi::class])
@Composable
fun NativeVideoLinkTestPost() {
    val context = LocalContext.current
    var playerVisible by remember { mutableStateOf(false) }
    var playbackError by remember { mutableStateOf(false) }
    var posterBitmap by remember { mutableStateOf<ImageBitmap?>(null) }

    // Load the video poster independently. The app's existing featured image is
    // retained as a local fallback if the poster host is unavailable.
    LaunchedEffect(Unit) {
        posterBitmap = withContext(Dispatchers.IO) {
            runCatching {
                URL(NATIVE_TEST_POSTER_URL).openConnection().apply {
                    connectTimeout = 7000
                    readTimeout = 7000
                }.getInputStream().use { stream ->
                    val options = BitmapFactory.Options().apply { inSampleSize = 2 }
                    BitmapFactory.decodeStream(stream, null, options)?.asImageBitmap()
                }
            }.getOrNull()
        }
    }

    // Create the player only after the user taps Play. Closing the video releases it.
    val player = remember(playerVisible) {
        if (!playerVisible) {
            null
        } else {
            ExoPlayer.Builder(context).build().apply {
                setMediaItem(MediaItem.fromUri(NATIVE_TEST_VIDEO_URL))
                prepare()
                playWhenReady = true
            }
        }
    }

    DisposableEffect(player) {
        val listener = object : Player.Listener {
            override fun onPlayerError(error: PlaybackException) {
                playbackError = true
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                if (playbackState == Player.STATE_READY) {
                    playbackError = false
                }
            }
        }
        player?.addListener(listener)
        onDispose {
            player?.removeListener(listener)
            player?.release()
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = CircleShape,
                    color = TestRed
                ) {
                    Text(
                        "LT",
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 7.dp),
                        color = Color.White,
                        fontWeight = FontWeight.Black,
                        fontSize = 12.sp
                    )
                }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 9.dp)
                ) {
                    Text(
                        "LinkTube video link test",
                        color = TestInk,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    Text(
                        "Native Android playback · Test post",
                        color = TestMuted,
                        fontSize = 10.sp
                    )
                }
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = Color(0xFFEAF0FF)
                ) {
                    Text(
                        "TEST 1",
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                        color = TestBlue,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 9.sp
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .clip(RoundedCornerShape(13.dp))
                    .background(Color.Black)
            ) {
                if (player != null) {
                    AndroidView(
                        modifier = Modifier.fillMaxSize(),
                        factory = { viewContext ->
                            PlayerView(viewContext).apply {
                                this.player = player
                                useController = true
                                resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
                                setShowBuffering(PlayerView.SHOW_BUFFERING_WHEN_PLAYING)
                                controllerShowTimeoutMs = 3500
                            }
                        },
                        update = { it.player = player }
                    )
                    IconButton(
                        onClick = { playerVisible = false },
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(5.dp)
                            .background(Color.Black.copy(alpha = 0.62f), CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Close video",
                            tint = Color.White
                        )
                    }
                } else {
                    if (posterBitmap != null) {
                        Image(
                            bitmap = posterBitmap!!,
                            contentDescription = "Big Buck Bunny video thumbnail",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Image(
                            painter = painterResource(R.drawable.home_featured),
                            contentDescription = "Video thumbnail",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.16f))
                    )
                    Surface(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .clip(CircleShape)
                            .clickable {
                                playbackError = false
                                playerVisible = true
                            },
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.96f),
                        shadowElevation = 8.dp
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PlayArrow,
                            contentDescription = "Play sample video",
                            modifier = Modifier.padding(11.dp),
                            tint = TestRed
                        )
                    }
                    Surface(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(8.dp),
                        shape = RoundedCornerShape(5.dp),
                        color = Color.Black.copy(alpha = 0.82f)
                    ) {
                        Text(
                            "00:10",
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Text(
                "Big Buck Bunny — 10-second video",
                color = TestInk,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 15.sp
            )
            Text(
                "Blender Foundation  •  Direct MP4 link  •  720p",
                color = TestMuted,
                fontSize = 11.sp
            )
            Text(
                "This video plays inside the post using Android Media3. No browser page or address bar is opened.",
                color = TestMuted,
                fontSize = 11.sp
            )

            if (playbackError) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "The sample could not load. Check your internet connection.",
                        modifier = Modifier.weight(1f),
                        color = TestRed,
                        fontSize = 10.sp
                    )
                    TextButton(
                        onClick = {
                            player?.let {
                                it.seekTo(0)
                                it.prepare()
                                it.play()
                            }
                        }
                    ) {
                        Text("Retry")
                    }
                }
            }

            Text(
                "Sample media: Big Buck Bunny © Blender Foundation · CC BY 3.0",
                color = TestMuted,
                fontSize = 9.sp
            )
        }
    }
}
