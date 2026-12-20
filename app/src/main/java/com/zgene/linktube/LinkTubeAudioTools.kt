package com.zgene.linktube

import android.content.ContentValues
import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.MediaCodec
import android.media.MediaCodecInfo
import android.media.MediaExtractor
import android.media.MediaFormat
import android.media.MediaMuxer
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.BufferedInputStream
import java.io.BufferedOutputStream
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.InputStream
import java.io.OutputStream
import java.io.RandomAccessFile
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.Locale
import java.util.UUID
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min

private val AudioToolBackground get() = LinkTubeAppTheme.background
private val AudioToolPanel get() = LinkTubeAppTheme.surface
private val AudioToolBlue = Color(0xFF075CE5)
private val AudioToolText get() = LinkTubeAppTheme.text
private val AudioToolMuted get() = LinkTubeAppTheme.mutedText
private const val PCM_DECODE_LIMIT_BYTES = 300L * 1024L * 1024L
private const val MIX_OUTPUT_SAMPLE_RATE = 44_100
private const val MIX_MAX_DURATION_SECONDS = 600
private const val CODEC_TIMEOUT_US = 10_000L

private data class PcmAudioFile(
    val file: File,
    val sampleRate: Int,
    val channels: Int,
    val frames: Long
)

private data class RemixTrack(
    val uri: Uri,
    val name: String,
    val durationSeconds: Float = 0f,
    val offsetSeconds: Float = 0f,
    val trimStartSeconds: Float = 0f,
    val trimEndSeconds: Float = 0f,
    val volume: Float = 1f
)

@Composable
internal fun LinkTubeConverterScreen() {
    val context = LocalContext.current
    val activity = remember(context) { context.linkTubeActivity() }
    val scope = rememberCoroutineScope()
    var selected by remember { mutableStateOf<Uri?>(null) }
    var selectedName by remember { mutableStateOf("No video selected") }
    var status by remember { mutableStateOf("Select a video. LinkTube will extract and encode its audio as an M4A file.") }
    var busy by remember { mutableStateOf(false) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        selected = uri
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            selectedName = queryDisplayName(context, uri)
            status = "Video selected. Ready to extract audio."
        } else {
            selectedName = "No video selected"
            status = "No video selected."
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Surface(color = AudioToolPanel, shape = RoundedCornerShape(18.dp)) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(9.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(color = LinkTubeAppTheme.selectedSurface, shape = RoundedCornerShape(50), modifier = Modifier.padding(4.dp)) {
                    Text("♫", color = Color(0xFF2674E8), fontSize = 30.sp, modifier = Modifier.padding(horizontal = 18.dp, vertical = 9.dp))
                }
                Text("VIDEO TO AUDIO", color = AudioToolText, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.1.sp)
                Text("Extract and convert the video's audio track.", color = AudioToolMuted, fontSize = 11.sp)
            }
        }
        Text("SELECT VIDEO", color = AudioToolText, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        Surface(
            color = AudioToolPanel,
            shape = RoundedCornerShape(12.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, LinkTubeAppTheme.outline)
        ) {
            Column(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                Text(selectedName, color = AudioToolText, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Button(
                    onClick = { picker.launch(arrayOf("video/*")) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF075CE5))
                ) { Text("SELECT VIDEO", fontWeight = FontWeight.Bold) }
            }
        }
        Text("OUTPUT FORMAT", color = AudioToolText, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        Surface(
            color = LinkTubeAppTheme.selectedSurface,
            shape = RoundedCornerShape(12.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF2674E8))
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(13.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("M4A Audio · AAC", color = AudioToolText, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Text("Encoded audio · up to 192 kbps", color = AudioToolMuted, fontSize = 10.sp)
                }
                Text("SELECTED", color = Color(0xFF2674E8), fontSize = 9.sp, fontWeight = FontWeight.ExtraBold)
            }
        }
        Button(
            enabled = selected != null && !busy,
            onClick = {
                val source = selected ?: return@Button
                val host = activity
                if (host == null) {
                    status = "Unable to show the rewarded ad."
                    return@Button
                }
                status = "Preparing conversion…"
                val started = LinkTubeAds.showRewarded(
                    host,
                    onRewardEarned = { _, _ ->
                        busy = true
                        status = "Decoding the video audio and encoding AAC…"
                        scope.launch {
                            val result = withContext(Dispatchers.IO) {
                                convertVideoAudioToM4a(context, source)
                            }
                            busy = false
                            status = result.fold(
                                { "Conversion completed. Saved: $it" },
                                { "Conversion failed: ${it.message ?: "unsupported media"}" }
                            )
                        }
                    },
                    onDismissedWithoutReward = {
                        status = "Reward not completed. Conversion was not started."
                    }
                )
                if (!started) status = "Rewarded ad is loading. Tap WATCH TO CONVERT again when it is ready."
            },
            modifier = Modifier.fillMaxWidth().height(50.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = AudioToolBlue)
        ) {
            Text(if (busy) "CONVERTING…" else "▶  WATCH TO CONVERT", fontWeight = FontWeight.ExtraBold)
        }
        Surface(color = AudioToolPanel, shape = RoundedCornerShape(12.dp)) {
            Text(
                status,
                modifier = Modifier.fillMaxWidth().padding(12.dp),
                color = AudioToolMuted,
                fontSize = 11.sp
            )
        }
        Text(
            "The converter uses Android's media decoders and an AAC encoder. Encrypted tracks and videos without an audio track cannot be converted.",
            color = AudioToolMuted,
            fontSize = 10.sp
        )
    }
}

private fun convertVideoAudioToM4a(context: Context, source: Uri): Result<String> = runCatching {
    val rawPcm = File(context.cacheDir, "linktube_convert_${UUID.randomUUID()}.pcm")
    val output = File(context.cacheDir, "linktube_convert_${UUID.randomUUID()}.m4a")
    try {
        val decoded = decodeAudioToPcmFile(context, source, rawPcm)
        require(decoded.channels in 1..2) {
            "This video uses multichannel audio. Select a mono or stereo video."
        }
        encodePcmFileToM4a(decoded, output)
        val name = "LinkTube_Audio_${System.currentTimeMillis()}.m4a"
        saveAudioToolFile(context, output, name, "audio/mp4")
        name
    } finally {
        rawPcm.delete()
        output.delete()
    }
}

/**
 * Decodes the first audio track exposed by MediaExtractor to interleaved PCM16.
 * The temporary PCM file keeps long videos from being held entirely in RAM.
 */
private fun decodeAudioToPcmFile(context: Context, source: Uri, outputFile: File): PcmAudioFile {
    val extractor = MediaExtractor()
    var decoder: MediaCodec? = null
    var outputStream: BufferedOutputStream? = null
    var outputSampleRate = 0
    var outputChannels = 0
    var pcmEncoding = AudioFormat.ENCODING_PCM_16BIT
    var totalBytes = 0L
    try {
        extractor.setDataSource(context, source, null)
        var audioTrack = -1
        var inputMime: String? = null
        for (index in 0 until extractor.trackCount) {
            val format = extractor.getTrackFormat(index)
            val mime = format.getString(MediaFormat.KEY_MIME).orEmpty()
            if (mime.startsWith("audio/")) {
                audioTrack = index
                inputMime = mime
                break
            }
        }
        require(audioTrack >= 0 && !inputMime.isNullOrBlank()) { "No audio track was found in the selected file." }
        extractor.selectTrack(audioTrack)
        val inputFormat = extractor.getTrackFormat(audioTrack)
        val fallbackRate = inputFormat.safeInt(MediaFormat.KEY_SAMPLE_RATE, 44_100)
        val fallbackChannels = inputFormat.safeInt(MediaFormat.KEY_CHANNEL_COUNT, 2)
        decoder = MediaCodec.createDecoderByType(inputMime!!)
        decoder.configure(inputFormat, null, null, 0)
        decoder.start()
        outputSampleRate = fallbackRate
        outputChannels = fallbackChannels
        outputStream = BufferedOutputStream(FileOutputStream(outputFile))
        val info = MediaCodec.BufferInfo()
        var inputEnded = false
        var outputEnded = false
        var iterations = 0

        while (!outputEnded && iterations < 200_000) {
            iterations++

            if (!inputEnded) {
                val inputIndex = decoder.dequeueInputBuffer(CODEC_TIMEOUT_US)
                if (inputIndex >= 0) {
                    val inputBuffer = decoder.getInputBuffer(inputIndex)
                        ?: error("Decoder input buffer was unavailable.")
                    inputBuffer.clear()
                    val sampleSize = extractor.readSampleData(inputBuffer, 0)
                    if (sampleSize < 0) {
                        decoder.queueInputBuffer(
                            inputIndex, 0, 0, 0L, MediaCodec.BUFFER_FLAG_END_OF_STREAM
                        )
                        inputEnded = true
                    } else {
                        val sampleFlags = extractor.sampleFlags
                        require((sampleFlags and MediaExtractor.SAMPLE_FLAG_ENCRYPTED) == 0) {
                            "Encrypted audio cannot be converted."
                        }
                        val timeUs = extractor.sampleTime.coerceAtLeast(0L)
                        decoder.queueInputBuffer(inputIndex, 0, sampleSize, timeUs, 0)
                        extractor.advance()
                    }
                }
            }

            val outputIndex = decoder.dequeueOutputBuffer(info, CODEC_TIMEOUT_US)
            when {
                outputIndex == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> {
                    val actual = decoder.outputFormat
                    outputSampleRate = actual.safeInt(MediaFormat.KEY_SAMPLE_RATE, outputSampleRate)
                    outputChannels = actual.safeInt(MediaFormat.KEY_CHANNEL_COUNT, outputChannels)
                    pcmEncoding = actual.safeInt(MediaFormat.KEY_PCM_ENCODING, AudioFormat.ENCODING_PCM_16BIT)
                    require(outputSampleRate in 8_000..192_000) { "The audio sample rate is not supported." }
                    require(outputChannels in 1..8) { "The audio channel layout is not supported." }
                }
                outputIndex >= 0 -> {
                    if (info.size > 0) {
                        val buffer = decoder.getOutputBuffer(outputIndex)
                            ?: error("Decoder output buffer was unavailable.")
                        val duplicate = buffer.duplicate()
                        duplicate.position(info.offset)
                        duplicate.limit(info.offset + info.size)
                        val encodedPcm = ByteArray(info.size)
                        duplicate.get(encodedPcm)
                        val pcm16 = convertDecodedPcmTo16Bit(encodedPcm, pcmEncoding)
                        totalBytes += pcm16.size
                        require(totalBytes <= PCM_DECODE_LIMIT_BYTES) {
                            "This audio track is too large to process on this device (limit 300 MB of decoded PCM)."
                        }
                        outputStream.write(pcm16)
                    }
                    val end = (info.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0
                    decoder.releaseOutputBuffer(outputIndex, false)
                    if (end) outputEnded = true
                }
            }
        }
        require(outputEnded) { "Audio decoding did not finish. Try another supported video file." }
        outputStream.flush()
        require(totalBytes > 0L) { "The selected video contains no decodable audio samples." }
        require(totalBytes % (outputChannels * 2L) == 0L) { "The decoded audio data is incomplete." }
        return PcmAudioFile(
            file = outputFile,
            sampleRate = outputSampleRate,
            channels = outputChannels,
            frames = totalBytes / (outputChannels * 2L)
        )
    } finally {
        runCatching { outputStream?.close() }
        runCatching { decoder?.stop() }
        runCatching { decoder?.release() }
        extractor.release()
    }
}

private fun convertDecodedPcmTo16Bit(data: ByteArray, encoding: Int): ByteArray {
    return when (encoding) {
        AudioFormat.ENCODING_PCM_16BIT -> data.copyOf(data.size - data.size % 2)
        AudioFormat.ENCODING_PCM_8BIT -> {
            val result = ByteArray(data.size * 2)
            val out = ByteBuffer.wrap(result).order(ByteOrder.LITTLE_ENDIAN)
            data.forEach { value ->
                val unsigned = value.toInt() and 0xFF
                out.putShort(((unsigned - 128) shl 8).toShort())
            }
            result
        }
        AudioFormat.ENCODING_PCM_FLOAT -> {
            val count = data.size / 4
            val input = ByteBuffer.wrap(data).order(ByteOrder.LITTLE_ENDIAN)
            val result = ByteArray(count * 2)
            val out = ByteBuffer.wrap(result).order(ByteOrder.LITTLE_ENDIAN)
            repeat(count) {
                val sample = input.float.takeIf { it.isFinite() } ?: 0f
                out.putShort((sample.coerceIn(-1f, 1f) * 32767f).toInt().toShort())
            }
            result
        }
        else -> error("Android decoded this track to an unsupported PCM sample format ($encoding).")
    }
}

private fun encodePcmFileToM4a(source: PcmAudioFile, destination: File) {
    require(source.channels in 1..2) { "AAC export currently supports mono or stereo audio." }
    val format = MediaFormat.createAudioFormat(
        MediaFormat.MIMETYPE_AUDIO_AAC,
        source.sampleRate,
        source.channels
    ).apply {
        setInteger(MediaFormat.KEY_AAC_PROFILE, MediaCodecInfo.CodecProfileLevel.AACObjectLC)
        setInteger(MediaFormat.KEY_BIT_RATE, if (source.channels == 1) 128_000 else 192_000)
        setInteger(MediaFormat.KEY_MAX_INPUT_SIZE, 64 * 1024)
        setInteger(MediaFormat.KEY_PCM_ENCODING, AudioFormat.ENCODING_PCM_16BIT)
    }
    val encoder = MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_AUDIO_AAC)
    val muxer = MediaMuxer(destination.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
    var muxerStarted = false
    var outputTrack = -1
    try {
        encoder.configure(format, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
        encoder.start()
        RandomAccessFile(source.file, "r").use { pcm ->
            val frameBytes = source.channels * 2
            val inputChunk = ByteArray(64 * 1024)
            var remaining = pcm.length()
            var consumedFrames = 0L
            var inputEnded = false
            var outputEnded = false
            val info = MediaCodec.BufferInfo()
            var iterations = 0

            while (!outputEnded && iterations < 200_000) {
                iterations++

                if (!inputEnded) {
                    val inputIndex = encoder.dequeueInputBuffer(CODEC_TIMEOUT_US)
                    if (inputIndex >= 0) {
                        val inputBuffer = encoder.getInputBuffer(inputIndex)
                            ?: error("AAC encoder input buffer was unavailable.")
                        inputBuffer.clear()
                        if (remaining > 0L) {
                            var byteCount = min(min(remaining, inputBuffer.remaining().toLong()), inputChunk.size.toLong()).toInt()
                            byteCount -= byteCount % frameBytes
                            require(byteCount > 0) { "AAC encoder input buffer is too small." }
                            pcm.readFully(inputChunk, 0, byteCount)
                            inputBuffer.put(inputChunk, 0, byteCount)
                            val ptsUs = consumedFrames * 1_000_000L / source.sampleRate
                            consumedFrames += byteCount / frameBytes
                            remaining -= byteCount
                            encoder.queueInputBuffer(inputIndex, 0, byteCount, ptsUs, 0)
                        } else {
                            val ptsUs = consumedFrames * 1_000_000L / source.sampleRate
                            encoder.queueInputBuffer(
                                inputIndex, 0, 0, ptsUs, MediaCodec.BUFFER_FLAG_END_OF_STREAM
                            )
                            inputEnded = true
                        }
                    }
                }

                val outputIndex = encoder.dequeueOutputBuffer(info, CODEC_TIMEOUT_US)
                when {
                    outputIndex == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> {
                        require(!muxerStarted) { "AAC output format changed more than once." }
                        outputTrack = muxer.addTrack(encoder.outputFormat)
                        muxer.start()
                        muxerStarted = true
                    }
                    outputIndex >= 0 -> {
                        val buffer = encoder.getOutputBuffer(outputIndex)
                        if ((info.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG) != 0) {
                            info.size = 0
                        }
                        if (info.size > 0) {
                            require(muxerStarted && outputTrack >= 0) { "AAC encoder did not provide an output format." }
                            val encoded = buffer ?: error("AAC encoder output buffer was unavailable.")
                            encoded.position(info.offset)
                            encoded.limit(info.offset + info.size)
                            muxer.writeSampleData(outputTrack, encoded, info)
                        }
                        val end = (info.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0
                        encoder.releaseOutputBuffer(outputIndex, false)
                        if (end) outputEnded = true
                    }
                }
            }
            require(outputEnded && muxerStarted) { "AAC encoding did not complete." }
        }
        muxer.stop()
    } finally {
        runCatching { encoder.stop() }
        encoder.release()
        if (muxerStarted) runCatching { muxer.release() } else runCatching { muxer.release() }
    }
}

/**
 * Remix accepts common Android-decodable audio inputs (AAC/M4A, MP3, WAV, Ogg/Opus,
 * FLAC and other codecs supported by the device). Each is decoded to temporary PCM,
 * then mixed in short blocks to avoid allocating a full-length multi-track mix in RAM.
 */
@Composable
internal fun LinkTubeRemixScreen() {
    val context = LocalContext.current
    val activity = remember(context) { context.linkTubeActivity() }
    val scope = rememberCoroutineScope()
    val tracks = remember { mutableStateListOf<RemixTrack>() }
    var status by remember { mutableStateOf("Add audio files. Arrange their start times, trim sections and volume, then preview the combined mix.") }
    var busy by remember { mutableStateOf(false) }
    var previewing by remember { mutableStateOf(false) }
    var previewJob by remember { mutableStateOf<Job?>(null) }
    var activeAudioTrack by remember { mutableStateOf<AudioTrack?>(null) }

    fun stopPreview() {
        previewJob?.cancel()
        previewJob = null
        activeAudioTrack?.let { player ->
            runCatching { player.pause() }
            runCatching { player.flush() }
            runCatching { player.stop() }
            runCatching { player.release() }
        }
        activeAudioTrack = null
        previewing = false
    }

    DisposableEffect(Unit) {
        onDispose { stopPreview() }
    }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { uris ->
        uris.forEach { uri ->
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            val track = RemixTrack(uri = uri, name = queryDisplayName(context, uri))
            tracks.add(track)
            scope.launch {
                val duration = withContext(Dispatchers.IO) { probeAudioDurationSeconds(context, uri) }
                val index = tracks.indexOfFirst { it.uri == uri }
                if (index >= 0 && duration != null) {
                    tracks[index] = tracks[index].copy(durationSeconds = duration)
                }
            }
        }
        if (uris.isNotEmpty()) status = "${tracks.size} audio track(s) added. Android will decode supported audio formats for mixing."
    }

    Column(
        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Surface(color = AudioToolPanel, shape = RoundedCornerShape(18.dp)) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(15.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text("♫", color = Color(0xFF2674E8), fontSize = 30.sp)
                Text("CREATE YOUR MIX", color = AudioToolText, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
                Text("Layer multiple audio sources on one timeline.", color = AudioToolMuted, fontSize = 11.sp)
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("AUDIO SOURCES", color = AudioToolText, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Text("${tracks.size} tracks", color = AudioToolMuted, fontSize = 10.sp)
        }
        Button(
            onClick = { picker.launch(arrayOf("audio/*")) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF075CE5))
        ) { Text("+  ADD AUDIO TRACKS", fontWeight = FontWeight.Bold) }

        if (tracks.isEmpty()) {
            Surface(color = AudioToolPanel, shape = RoundedCornerShape(12.dp)) {
                Text("No tracks added yet.", modifier = Modifier.padding(14.dp), color = AudioToolMuted, fontSize = 12.sp)
            }
        }

        tracks.forEachIndexed { index, track ->
            val duration = track.durationSeconds.coerceIn(1f, MIX_MAX_DURATION_SECONDS.toFloat())
            Surface(
                color = AudioToolPanel,
                shape = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, LinkTubeAppTheme.outline)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(11.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text("Track ${index + 1}", color = Color(0xFF2674E8), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            Text(track.name, color = AudioToolText, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                            Text(
                                if (track.durationSeconds > 0f) "Duration · ${formatSeconds(track.durationSeconds)}" else "Reading duration…",
                                color = AudioToolMuted,
                                fontSize = 10.sp
                            )
                        }
                        Button(
                            onClick = { stopPreview(); tracks.removeAt(index) },
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFE9EC), contentColor = Color(0xFFB42336)),
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 5.dp)
                        ) { Text("REMOVE", fontSize = 9.sp) }
                    }
                    RemixSlider(
                        label = "Timeline start",
                        value = track.offsetSeconds,
                        valueRange = 0f..MIX_MAX_DURATION_SECONDS.toFloat(),
                        onValueChange = { tracks[index] = track.copy(offsetSeconds = it) }
                    )
                    RemixSlider(
                        label = "Trim start",
                        value = track.trimStartSeconds,
                        valueRange = 0f..duration,
                        onValueChange = {
                            tracks[index] = track.copy(
                                trimStartSeconds = it.coerceAtMost(
                                    track.trimEndSeconds.takeIf { end -> end > 0f } ?: duration
                                )
                            )
                        }
                    )
                    RemixSlider(
                        label = if (track.trimEndSeconds <= 0f) "Trim end · full track" else "Trim end",
                        value = track.trimEndSeconds,
                        valueRange = 0f..duration,
                        onValueChange = {
                            tracks[index] = track.copy(
                                trimEndSeconds = if (it < 0.5f) 0f else it.coerceAtLeast(track.trimStartSeconds)
                            )
                        }
                    )
                    RemixSlider(
                        label = "Volume · ${(track.volume * 100).toInt()}%",
                        value = track.volume,
                        valueRange = 0f..1f,
                        onValueChange = { tracks[index] = track.copy(volume = it) }
                    )
                }
            }
        }

        Button(
            enabled = tracks.isNotEmpty() && !busy,
            onClick = {
                if (previewing) {
                    stopPreview()
                    status = "Preview stopped."
                } else {
                    val snapshot = tracks.map { it.copy() }
                    busy = true
                    status = "Preparing the mix preview…"
                    scope.launch {
                        val mixedFile = withContext(Dispatchers.IO) {
                            runCatching { renderRemixToWav(context, snapshot) }
                        }
                        busy = false
                        mixedFile.fold(
                            onSuccess = { file ->
                                status = "Preview playing. Your original files are unchanged."
                                previewing = true
                                previewJob = scope.launch(Dispatchers.IO) {
                                    try {
                                        playWavPreview(context, file) { player -> activeAudioTrack = player }
                                    } catch (error: Throwable) {
                                        withContext(Dispatchers.Main) {
                                            status = "Preview failed: ${error.message ?: "audio playback error"}"
                                        }
                                    } finally {
                                        withContext(Dispatchers.Main) {
                                            activeAudioTrack = null
                                            previewing = false
                                            previewJob = null
                                        }
                                        file.delete()
                                    }
                                }
                            },
                            onFailure = { status = "Could not create preview: ${it.message ?: "unsupported audio"}" }
                        )
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF075CE5))
        ) {
            Text(if (previewing) "■  STOP PREVIEW" else if (busy) "PREPARING…" else "▶  PREVIEW MIX", fontWeight = FontWeight.Bold)
        }

        Button(
            enabled = tracks.isNotEmpty() && !busy,
            onClick = {
                stopPreview()
                val host = activity
                if (host == null) {
                    status = "Unable to show the rewarded ad."
                    return@Button
                }
                val snapshot = tracks.map { it.copy() }
                val started = LinkTubeAds.showRewarded(
                    host,
                    onRewardEarned = { _, _ ->
                        busy = true
                        status = "Decoding tracks and exporting the WAV mix…"
                        scope.launch {
                            val result = withContext(Dispatchers.IO) {
                                exportRemixToDownloads(context, snapshot)
                            }
                            busy = false
                            status = result.fold(
                                { "Mix exported successfully: $it" },
                                { "Export failed: ${it.message ?: "unsupported audio"}" }
                            )
                        }
                    },
                    onDismissedWithoutReward = {
                        status = "Reward not completed. Remix export was not started."
                    }
                )
                if (!started) status = "Rewarded ad is loading. Tap WATCH TO REMIX again when it is ready."
            },
            modifier = Modifier.fillMaxWidth().height(50.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = AudioToolBlue)
        ) {
            Text(if (busy) "MIXING…" else "▶  WATCH TO REMIX", fontWeight = FontWeight.ExtraBold)
        }

        Surface(color = AudioToolPanel, shape = RoundedCornerShape(12.dp)) {
            Text(status, modifier = Modifier.fillMaxWidth().padding(12.dp), color = AudioToolMuted, fontSize = 11.sp)
        }
        Text(
            "Inputs: audio formats supported by this Android device. Mix output: stereo WAV, 44.1 kHz, 16-bit PCM. Each track can have its own start time, trim and volume.",
            color = AudioToolMuted,
            fontSize = 10.sp
        )
        Text("Export location: Downloads/LinkTube", color = AudioToolMuted, fontSize = 10.sp)
    }
}

@Composable
private fun RemixSlider(
    label: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
        Text(label, color = AudioToolMuted, fontSize = 10.sp)
        Slider(
            value = value.coerceIn(valueRange.start, valueRange.endInclusive),
            onValueChange = onValueChange,
            valueRange = valueRange
        )
    }
}

private fun renderRemixToWav(context: Context, tracks: List<RemixTrack>): File {
    require(tracks.isNotEmpty()) { "Add at least one audio track." }
    val pcmFiles = mutableListOf<Pair<RemixTrack, PcmAudioFile>>()
    val destination = File(context.cacheDir, "linktube_remix_${UUID.randomUUID()}.wav")
    try {
        tracks.forEach { track ->
            val raw = File(context.cacheDir, "linktube_track_${UUID.randomUUID()}.pcm")
            try {
                val decoded = decodeAudioToPcmFile(context, track.uri, raw)
                require(decoded.frames > 0L) { "${track.name} contains no audio." }
                pcmFiles.add(track to decoded)
            } catch (error: Throwable) {
                raw.delete()
                throw error
            }
        }

        data class MixRange(
            val track: RemixTrack,
            val pcm: PcmAudioFile,
            val trimStart: Long,
            val trimEnd: Long,
            val offset: Long,
            val outputFrames: Long
        )

        val ranges = pcmFiles.map { (track, pcm) ->
            val endSeconds = if (track.trimEndSeconds > 0f) {
                min(track.trimEndSeconds.toDouble(), pcm.frames.toDouble() / pcm.sampleRate)
            } else {
                pcm.frames.toDouble() / pcm.sampleRate
            }
            val startSeconds = track.trimStartSeconds.toDouble().coerceIn(0.0, endSeconds)
            val trimStart = (startSeconds * pcm.sampleRate).toLong().coerceIn(0L, pcm.frames)
            val trimEnd = (endSeconds * pcm.sampleRate).toLong().coerceIn(trimStart, pcm.frames)
            require(trimEnd > trimStart) { "${track.name}: trim range is empty." }
            val outputFrames = ceil((trimEnd - trimStart).toDouble() * MIX_OUTPUT_SAMPLE_RATE / pcm.sampleRate).toLong()
            val offset = (track.offsetSeconds.coerceAtLeast(0f) * MIX_OUTPUT_SAMPLE_RATE).toLong()
            MixRange(track, pcm, trimStart, trimEnd, offset, outputFrames)
        }
        val totalFrames = ranges.maxOf { it.offset + it.outputFrames }
        require(totalFrames > 0L) { "The mix is empty." }
        require(totalFrames <= MIX_OUTPUT_SAMPLE_RATE.toLong() * MIX_MAX_DURATION_SECONDS) {
            "The combined mix exceeds the 10-minute export limit."
        }
        val dataBytes = totalFrames * 2L * 2L
        require(dataBytes <= Int.MAX_VALUE.toLong()) { "The WAV output is too large." }

        val randomFiles = ranges.map { RandomAccessFile(it.pcm.file, "r") }
        try {
            BufferedOutputStream(FileOutputStream(destination)).use { output ->
                writeWavHeader(output, MIX_OUTPUT_SAMPLE_RATE, 2, dataBytes.toInt())
                val blockFrames = 2048
                var blockStart = 0L
                while (blockStart < totalFrames) {
                    val count = min(blockFrames.toLong(), totalFrames - blockStart).toInt()
                    val mix = FloatArray(count * 2)

                    ranges.forEachIndexed { rangeIndex, range ->
                        val blockEnd = blockStart + count
                        val destinationStart = max(blockStart, range.offset)
                        val destinationEnd = min(blockEnd, range.offset + range.outputFrames)
                        if (destinationEnd > destinationStart && range.track.volume > 0f) {
                            val firstOutputFrame = destinationStart - range.offset
                            val lastOutputFrame = destinationEnd - range.offset - 1L
                            val ratio = range.pcm.sampleRate.toDouble() / MIX_OUTPUT_SAMPLE_RATE
                            val firstSource = (range.trimStart + firstOutputFrame * ratio).toLong()
                                .coerceIn(range.trimStart, range.trimEnd - 1L)
                            val lastSource = ceil(range.trimStart + lastOutputFrame * ratio).toLong()
                                .coerceIn(firstSource, range.trimEnd - 1L)
                            val readStart = firstSource
                            val readFrames = (lastSource - readStart + 1L).toInt()
                            val byteCount = readFrames * range.pcm.channels * 2
                            val sourceBytes = ByteArray(byteCount)
                            val file = randomFiles[rangeIndex]
                            file.seek(readStart * range.pcm.channels * 2L)
                            file.readFully(sourceBytes)
                            val sourceSamples = ByteBuffer.wrap(sourceBytes).order(ByteOrder.LITTLE_ENDIAN)

                            fun sampleAt(frame: Long, channel: Int): Float {
                                val local = (frame - readStart).toInt()
                                val sourceChannel = if (range.pcm.channels == 1) 0 else channel.coerceAtMost(range.pcm.channels - 1)
                                return sourceSamples.getShort((local * range.pcm.channels + sourceChannel) * 2).toInt() / 32768f
                            }

                            var outputFrame = destinationStart
                            while (outputFrame < destinationEnd) {
                                val relativeOutput = outputFrame - range.offset
                                val sourcePosition = range.trimStart + relativeOutput * ratio
                                val low = floor(sourcePosition).toLong().coerceIn(range.trimStart, range.trimEnd - 1L)
                                val high = min(low + 1L, range.trimEnd - 1L)
                                val fraction = (sourcePosition - low).toFloat().coerceIn(0f, 1f)
                                val left = sampleAt(low, 0) * (1f - fraction) + sampleAt(high, 0) * fraction
                                val right = sampleAt(low, 1) * (1f - fraction) + sampleAt(high, 1) * fraction
                                val outputIndex = ((outputFrame - blockStart) * 2L).toInt()
                                mix[outputIndex] += left * range.track.volume
                                mix[outputIndex + 1] += right * range.track.volume
                                outputFrame++
                            }
                        }
                    }

                    val outputBytes = ByteBuffer.allocate(count * 4).order(ByteOrder.LITTLE_ENDIAN)
                    for (sample in mix) {
                        outputBytes.putShort((sample.coerceIn(-1f, 1f) * 32767f).toInt().toShort())
                    }
                    output.write(outputBytes.array())
                    blockStart += count
                }
                output.flush()
            }
        } finally {
            randomFiles.forEach { runCatching { it.close() } }
        }
        return destination
    } catch (error: Throwable) {
        destination.delete()
        throw error
    } finally {
        pcmFiles.forEach { (_, pcm) -> pcm.file.delete() }
    }
}

private fun exportRemixToDownloads(context: Context, tracks: List<RemixTrack>): Result<String> = runCatching {
    val mixed = renderRemixToWav(context, tracks)
    val name = "LinkTube_Remix_${System.currentTimeMillis()}.wav"
    try {
        saveAudioToolFile(context, mixed, name, "audio/wav")
    } finally {
        mixed.delete()
    }
    name
}

private suspend fun playWavPreview(
    context: Context,
    file: File,
    onTrackReady: (AudioTrack) -> Unit
) {
    val info = readWavHeader(file)
    val channelMask = if (info.channels == 1) AudioFormat.CHANNEL_OUT_MONO else AudioFormat.CHANNEL_OUT_STEREO
    val minBuffer = AudioTrack.getMinBufferSize(
        info.sampleRate,
        channelMask,
        AudioFormat.ENCODING_PCM_16BIT
    ).coerceAtLeast(16 * 1024)
    val player = AudioTrack.Builder()
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                .build()
        )
        .setAudioFormat(
            AudioFormat.Builder()
                .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                .setSampleRate(info.sampleRate)
                .setChannelMask(channelMask)
                .build()
        )
        .setBufferSizeInBytes(minBuffer * 2)
        .setTransferMode(AudioTrack.MODE_STREAM)
        .build()
    onTrackReady(player)
    try {
        player.play()
        BufferedInputStream(FileInputStream(file)).use { input ->
            input.skipFully(info.dataOffset.toLong())
            val block = ByteArray(16 * 1024)
            while (currentCoroutineContext().isActive) {
                val read = input.read(block)
                if (read < 0) break
                val aligned = read - read % (info.channels * 2)
                var offset = 0
                while (offset < aligned && currentCoroutineContext().isActive) {
                    val written = player.write(block, offset, aligned - offset, AudioTrack.WRITE_BLOCKING)
                    if (written < 0) error("Audio preview stopped unexpectedly (code $written).")
                    offset += written
                }
            }
        }
        while (
            currentCoroutineContext().isActive &&
            player.playbackHeadPosition.toLong() < info.frames
        ) {
            delay(80)
        }
    } finally {
        runCatching { player.pause() }
        runCatching { player.flush() }
        runCatching { player.stop() }
        runCatching { player.release() }
    }
}

private data class WavHeaderInfo(
    val sampleRate: Int,
    val channels: Int,
    val frames: Long,
    val dataOffset: Int
)

private fun readWavHeader(file: File): WavHeaderInfo {
    RandomAccessFile(file, "r").use { input ->
        require(input.length() >= 44L) { "The mix file is not a valid WAV." }
        val header = ByteArray(44)
        input.readFully(header)
        val buffer = ByteBuffer.wrap(header).order(ByteOrder.LITTLE_ENDIAN)
        require(String(header, 0, 4) == "RIFF" && String(header, 8, 4) == "WAVE") { "The mix file is not a WAV." }
        val channels = buffer.getShort(22).toInt() and 0xFFFF
        val sampleRate = buffer.getInt(24)
        val bits = buffer.getShort(34).toInt() and 0xFFFF
        val dataSize = buffer.getInt(40).toLong() and 0xFFFFFFFFL
        require(channels in 1..2 && bits == 16 && sampleRate > 0) { "Unsupported WAV preview format." }
        return WavHeaderInfo(sampleRate, channels, dataSize / (channels * 2L), 44)
    }
}

private fun writeWavHeader(out: OutputStream, sampleRate: Int, channels: Int, dataSize: Int) {
    fun writeInt(value: Int) {
        out.write(byteArrayOf(
            value.toByte(),
            (value shr 8).toByte(),
            (value shr 16).toByte(),
            (value shr 24).toByte()
        ))
    }
    fun writeShort(value: Int) {
        out.write(byteArrayOf(value.toByte(), (value shr 8).toByte()))
    }
    out.write("RIFF".toByteArray())
    writeInt(36 + dataSize)
    out.write("WAVE".toByteArray())
    out.write("fmt ".toByteArray())
    writeInt(16)
    writeShort(1)
    writeShort(channels)
    writeInt(sampleRate)
    writeInt(sampleRate * channels * 2)
    writeShort(channels * 2)
    writeShort(16)
    out.write("data".toByteArray())
    writeInt(dataSize)
}

private data class DecodedAudioDuration(val seconds: Float)

private fun probeAudioDurationSeconds(context: Context, uri: Uri): Float? = runCatching {
    val extractor = MediaExtractor()
    try {
        extractor.setDataSource(context, uri, null)
        for (index in 0 until extractor.trackCount) {
            val format = extractor.getTrackFormat(index)
            if (format.getString(MediaFormat.KEY_MIME).orEmpty().startsWith("audio/")) {
                val durationUs = format.safeLong(MediaFormat.KEY_DURATION, 0L)
                if (durationUs > 0L) return@runCatching (durationUs / 1_000_000f).coerceAtMost(3600f)
            }
        }
        null
    } finally {
        extractor.release()
    }
}.getOrNull()

private fun queryDisplayName(context: Context, uri: Uri): String {
    val name = runCatching {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (index >= 0) cursor.getString(index) else null
            } else null
        }
    }.getOrNull()
    return name?.takeIf { it.isNotBlank() } ?: uri.lastPathSegment?.substringAfterLast('/') ?: "Audio file"
}

private fun formatSeconds(value: Float): String {
    val seconds = value.toInt().coerceAtLeast(0)
    return String.format(Locale.US, "%02d:%02d", seconds / 60, seconds % 60)
}

private fun MediaFormat.safeInt(key: String, fallback: Int): Int =
    runCatching { getInteger(key) }.getOrDefault(fallback)

private fun MediaFormat.safeLong(key: String, fallback: Long): Long =
    runCatching { getLong(key) }.getOrDefault(fallback)

private fun InputStream.skipFully(count: Long) {
    var remaining = count
    while (remaining > 0L) {
        val skipped = skip(remaining)
        if (skipped <= 0L) {
            if (read() < 0) break
            remaining--
        } else {
            remaining -= skipped
        }
    }
}

private fun saveAudioToolFile(context: Context, source: File, displayName: String, mime: String) {
    if (Build.VERSION.SDK_INT >= 29) {
        val values = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, displayName)
            put(MediaStore.MediaColumns.MIME_TYPE, mime)
            put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/LinkTube")
        }
        val uri = context.contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
            ?: error("Could not create the output file in Downloads/LinkTube.")
        try {
            context.contentResolver.openOutputStream(uri)?.use { output ->
                FileInputStream(source).use { input -> input.copyTo(output) }
            } ?: error("Could not write the output file.")
        } catch (error: Throwable) {
            context.contentResolver.delete(uri, null, null)
            throw error
        }
    } else {
        val folder = File(context.getExternalFilesDir(Environment.DIRECTORY_MUSIC), "LinkTube")
        if (!folder.exists() && !folder.mkdirs()) error("Could not create LinkTube's output folder.")
        File(folder, displayName).outputStream().use { output ->
            FileInputStream(source).use { input -> input.copyTo(output) }
        }
    }
}
