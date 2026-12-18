package com.zgene.linktube

import android.content.ContentValues
import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.MediaExtractor
import android.media.MediaFormat
import android.media.MediaMuxer
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.BufferedInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.OutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.max
import kotlin.math.min

private data class RemixTrack(
    val uri: Uri,
    val name: String,
    var offsetSeconds: Float = 0f,
    var trimStartSeconds: Float = 0f,
    var trimEndSeconds: Float = 0f,
    var volume: Float = 1f
)

@Composable
internal fun LinkTubeConverterScreen() {
    val context = LocalContext.current
    val activity = remember(context) { context.linkTubeActivity() }
    val scope = rememberCoroutineScope()
    var selected by remember { mutableStateOf<Uri?>(null) }
    var status by remember { mutableStateOf("Select a video. LinkTube will extract its existing audio track into an M4A file.") }
    var busy by remember { mutableStateOf(false) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        selected = uri
        if (uri != null) runCatching { context.contentResolver.takePersistableUriPermission(uri, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION) }
        status = if (uri == null) "No video selected." else "Video selected. Ready to extract audio."
    }
    Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Extract the audio track without changing its original audio quality where the source codec permits.", fontSize = 13.sp)
        Button(onClick = { picker.launch(arrayOf("video/*")) }, modifier = Modifier.fillMaxWidth()) { Text("SELECT VIDEO") }
        Text(selected?.lastPathSegment ?: "No video selected", fontSize = 12.sp)
        Button(
            enabled = selected != null && !busy,
            onClick = {
                val host = activity
                if (host == null) { status = "Unable to show the rewarded ad."; return@Button }
                val started = LinkTubeAds.showRewarded(host, onRewardEarned = { _, _ ->
                    busy = true
                    status = "Extracting audio…"
                    scope.launch {
                        val result = withContext(Dispatchers.IO) { extractAudioToM4a(context, selected!!) }
                        busy = false
                        status = result.fold({ "Audio saved: $it" }, { "Conversion failed: ${it.message ?: "unsupported video"}" })
                    }
                }, onDismissedWithoutReward = { status = "Reward not completed. Conversion was not started." })
                if (!started) status = "Rewarded ad is loading. Tap Convert again when ready."
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text(if (busy) "CONVERTING…" else "▶ Watch Ad & Convert") }
        Text("Complete the rewarded ad to convert and save your audio. Output format: M4A (AAC).", fontSize = 11.sp)
        Text(status, fontSize = 12.sp)
    }
}

private fun extractAudioToM4a(context: Context, source: Uri): Result<String> = runCatching {
    val extractor = MediaExtractor()
    val temp = File(context.cacheDir, "linktube_audio_${System.currentTimeMillis()}.m4a")
    try {
        context.contentResolver.openFileDescriptor(source, "r")?.use { extractor.setDataSource(it.fileDescriptor) }
            ?: error("Cannot open selected video")
        var audioTrack = -1
        var audioFormat: MediaFormat? = null
        for (i in 0 until extractor.trackCount) {
            val format = extractor.getTrackFormat(i)
            if (format.getString(MediaFormat.KEY_MIME)?.startsWith("audio/") == true) {
                audioTrack = i
                audioFormat = format
                break
            }
        }
        require(audioTrack >= 0 && audioFormat != null) { "No audio track was found in this video" }
        extractor.selectTrack(audioTrack)
        val muxer = MediaMuxer(temp.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
        try {
            val outputTrack = muxer.addTrack(audioFormat!!)
            muxer.start()
            val buffer = ByteBuffer.allocate(1024 * 1024)
            val info = android.media.MediaCodec.BufferInfo()
            while (true) {
                buffer.clear()
                val size = extractor.readSampleData(buffer, 0)
                if (size < 0) break
                info.offset = 0
                info.size = size
                info.presentationTimeUs = extractor.sampleTime
                val sampleFlags = extractor.sampleFlags
                require((sampleFlags and MediaExtractor.SAMPLE_FLAG_ENCRYPTED) == 0) {
                    "Encrypted audio samples cannot be copied into an M4A file"
                }
                info.flags = if ((sampleFlags and MediaExtractor.SAMPLE_FLAG_SYNC) != 0) {
                    android.media.MediaCodec.BUFFER_FLAG_KEY_FRAME
                } else {
                    0
                }
                if (Build.VERSION.SDK_INT >= 26 &&
                    (sampleFlags and MediaExtractor.SAMPLE_FLAG_PARTIAL_FRAME) != 0
                ) {
                    info.flags = info.flags or android.media.MediaCodec.BUFFER_FLAG_PARTIAL_FRAME
                }
                muxer.writeSampleData(outputTrack, buffer, info)
                if (!extractor.advance()) break
            }
            muxer.stop()
        } finally { muxer.release() }
    } finally { extractor.release() }
    val name = "LinkTube_Audio_${System.currentTimeMillis()}.m4a"
    saveIntoDownloads(context, temp, name, "audio/mp4")
    temp.delete()
    name
}

@Composable
internal fun LinkTubeRemixScreen() {
    val context = LocalContext.current
    val activity = remember(context) { context.linkTubeActivity() }
    val scope = rememberCoroutineScope()
    val tracks = remember { mutableStateListOf<RemixTrack>() }
    var status by remember { mutableStateOf("Add WAV audio tracks. Each track will overlap on the shared timeline.") }
    var busy by remember { mutableStateOf(false) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { uris ->
        uris.forEach { uri ->
            runCatching { context.contentResolver.takePersistableUriPermission(uri, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION) }
            tracks.add(RemixTrack(uri, uri.lastPathSegment?.substringAfterLast('/') ?: "Audio ${tracks.size + 1}"))
        }
        if (uris.isNotEmpty()) status = "${tracks.size} track(s) added. WAV/PCM files are supported for mixing in this version."
    }
    Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Add multiple WAV tracks. Adjust each track's start position, trim points and volume. Tracks are mixed simultaneously.", fontSize = 13.sp)
        Button(onClick = { picker.launch(arrayOf("audio/wav", "audio/x-wav")) }, modifier = Modifier.fillMaxWidth()) { Text("ADD AUDIO TRACKS") }
        if (tracks.isEmpty()) Text("No tracks added yet.", fontSize = 12.sp)
        tracks.forEachIndexed { index, track ->
            Column(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp)) {
                Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text("${index + 1}. ${track.name}", fontSize = 13.sp)
                    Button(onClick = { tracks.removeAt(index) }) { Text("REMOVE") }
                }
                Text("Start position: ${track.offsetSeconds.toInt()} sec", fontSize = 11.sp)
                Slider(value = track.offsetSeconds, onValueChange = { tracks[index] = track.copy(offsetSeconds = it) }, valueRange = 0f..180f)
                Text("Trim start: ${track.trimStartSeconds.toInt()} sec", fontSize = 11.sp)
                Slider(value = track.trimStartSeconds, onValueChange = { tracks[index] = track.copy(trimStartSeconds = it.coerceAtMost(track.trimEndSeconds.takeIf { end -> end > 0f } ?: 180f)) }, valueRange = 0f..180f)
                Text("Trim end: ${if (track.trimEndSeconds <= 0f) "Full track" else "${track.trimEndSeconds.toInt()} sec"}", fontSize = 11.sp)
                Slider(value = track.trimEndSeconds, onValueChange = { tracks[index] = track.copy(trimEndSeconds = it.coerceAtLeast(track.trimStartSeconds)) }, valueRange = 0f..180f)
                Text("Volume: ${(track.volume * 100).toInt()}%", fontSize = 11.sp)
                Slider(value = track.volume, onValueChange = { tracks[index] = track.copy(volume = it) }, valueRange = 0f..1f)
            }
        }
        Button(
            enabled = tracks.isNotEmpty() && !busy,
            onClick = {
                val host = activity
                if (host == null) { status = "Unable to show the rewarded ad."; return@Button }
                val snapshot = tracks.map { it.copy() }
                val started = LinkTubeAds.showRewarded(host, onRewardEarned = { _, _ ->
                    busy = true
                    status = "Mixing tracks…"
                    scope.launch {
                        val result = withContext(Dispatchers.IO) { mixWavTracks(context, snapshot) }
                        busy = false
                        status = result.fold({ "Mix exported: $it" }, { "Export failed: ${it.message ?: "unsupported WAV format"}" })
                    }
                }, onDismissedWithoutReward = { status = "Reward not completed. Export was not started." })
                if (!started) status = "Rewarded ad is loading. Tap Export again when ready."
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text(if (busy) "MIXING…" else "▶ Watch Ad & Export") }
        Text("Complete the rewarded ad to export your simultaneous mix as a WAV file.", fontSize = 11.sp)
        Text(status, fontSize = 12.sp)
    }
}

private data class PcmWav(val sampleRate: Int, val channels: Int, val samples: ShortArray)

private fun mixWavTracks(context: Context, tracks: List<RemixTrack>): Result<String> = runCatching {
    require(tracks.isNotEmpty()) { "Add at least one track" }
    val decoded = tracks.map { track ->
        val input = context.contentResolver.openInputStream(track.uri) ?: error("Cannot open ${track.name}")
        input.use { parsePcmWav(it.readBytes()) }
    }
    val rate = decoded.first().sampleRate
    val channels = decoded.first().channels
    require(decoded.all { it.sampleRate == rate && it.channels == channels }) { "All WAV tracks must use the same sample rate and channel count" }
    require(channels in 1..2) { "Only mono and stereo WAV files are supported" }
    val frames = decoded.indices.maxOf { i ->
        val trimStart = (tracks[i].trimStartSeconds.coerceAtLeast(0f) * rate).toInt()
        val totalFrames = decoded[i].samples.size / channels
        val trimEnd = if (tracks[i].trimEndSeconds > 0f) (tracks[i].trimEndSeconds * rate).toInt().coerceAtMost(totalFrames) else totalFrames
        val available = max(0, trimEnd - trimStart)
        (tracks[i].offsetSeconds.coerceAtLeast(0f) * rate).toInt() + available
    }
    require(frames > 0 && frames.toLong() * channels <= 80_000_000L) { "Mix is empty or too long" }
    val mixed = FloatArray(frames * channels)
    decoded.forEachIndexed { i, wav ->
        val t = tracks[i]
        val totalFrames = wav.samples.size / channels
        val start = (t.trimStartSeconds.coerceAtLeast(0f) * rate).toInt().coerceAtMost(totalFrames)
        val end = if (t.trimEndSeconds > 0f) (t.trimEndSeconds * rate).toInt().coerceAtMost(totalFrames) else totalFrames
        val destStart = (t.offsetSeconds.coerceAtLeast(0f) * rate).toInt()
        val count = min(max(0, end - start), frames - destStart)
        for (frame in 0 until count) for (ch in 0 until channels) {
            val src = wav.samples[(start + frame) * channels + ch].toInt() / 32768f
            mixed[(destStart + frame) * channels + ch] += src * t.volume.coerceIn(0f, 1f)
        }
    }
    val pcm = ShortArray(mixed.size) { i -> (mixed[i].coerceIn(-1f, 1f) * 32767f).toInt().toShort() }
    val temp = File(context.cacheDir, "linktube_mix_${System.currentTimeMillis()}.wav")
    FileOutputStream(temp).use { writeWav(it, pcm, rate, channels) }
    val name = "LinkTube_Remix_${System.currentTimeMillis()}.wav"
    saveIntoDownloads(context, temp, name, "audio/wav")
    temp.delete()
    name
}

private fun parsePcmWav(bytes: ByteArray): PcmWav {
    require(bytes.size >= 44 && String(bytes, 0, 4) == "RIFF" && String(bytes, 8, 4) == "WAVE") { "Not a WAV file" }
    val buffer = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)
    var offset = 12
    var channels = 0
    var rate = 0
    var bits = 0
    var format = 0
    var dataOffset = -1
    var dataSize = 0
    while (offset + 8 <= bytes.size) {
        val id = String(bytes, offset, 4)
        val size = buffer.getInt(offset + 4).coerceAtLeast(0)
        val body = offset + 8
        if (body + size > bytes.size) break
        when (id) {
            "fmt " -> {
                format = buffer.getShort(body).toInt() and 0xffff
                channels = buffer.getShort(body + 2).toInt() and 0xffff
                rate = buffer.getInt(body + 4)
                bits = buffer.getShort(body + 14).toInt() and 0xffff
            }
            "data" -> { dataOffset = body; dataSize = size; break }
        }
        offset = body + size + (size and 1)
    }
    require(format == 1 && bits == 16 && channels in 1..2 && rate > 0 && dataOffset >= 0) { "Use 16-bit PCM WAV (mono or stereo)" }
    val count = dataSize / 2
    val samples = ShortArray(count) { buffer.getShort(dataOffset + it * 2) }
    return PcmWav(rate, channels, samples)
}

private fun writeWav(out: OutputStream, samples: ShortArray, rate: Int, channels: Int) {
    val dataSize = samples.size * 2
    fun writeInt(value: Int) { out.write(byteArrayOf(value.toByte(), (value shr 8).toByte(), (value shr 16).toByte(), (value shr 24).toByte())) }
    fun writeShort(value: Int) { out.write(byteArrayOf(value.toByte(), (value shr 8).toByte())) }
    out.write("RIFF".toByteArray()); writeInt(36 + dataSize); out.write("WAVE".toByteArray())
    out.write("fmt ".toByteArray()); writeInt(16); writeShort(1); writeShort(channels)
    writeInt(rate); writeInt(rate * channels * 2); writeShort(channels * 2); writeShort(16)
    out.write("data".toByteArray()); writeInt(dataSize)
    val buffer = ByteBuffer.allocate(8192).order(ByteOrder.LITTLE_ENDIAN)
    samples.forEach { sample ->
        if (buffer.remaining() < 2) { out.write(buffer.array(), 0, buffer.position()); buffer.clear() }
        buffer.putShort(sample)
    }
    if (buffer.position() > 0) out.write(buffer.array(), 0, buffer.position())
}

private fun saveIntoDownloads(context: Context, source: File, displayName: String, mime: String) {
    if (Build.VERSION.SDK_INT >= 29) {
        val values = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, displayName)
            put(MediaStore.MediaColumns.MIME_TYPE, mime)
            put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/LinkTube")
        }
        val uri = context.contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
            ?: error("Cannot create output file")
        try {
            context.contentResolver.openOutputStream(uri)?.use { output ->
                FileInputStream(source).use { it.copyTo(output) }
            } ?: error("Cannot write output file")
        } catch (error: Throwable) {
            context.contentResolver.delete(uri, null, null)
            throw error
        }
    } else {
        val folder = File(context.getExternalFilesDir(Environment.DIRECTORY_MUSIC), "LinkTube")
        if (!folder.exists() && !folder.mkdirs()) error("Cannot create LinkTube output folder")
        File(folder, displayName).outputStream().use { output ->
            FileInputStream(source).use { it.copyTo(output) }
        }
    }
}
