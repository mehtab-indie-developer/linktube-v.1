package com.zgene.linktube

import android.Manifest
import android.content.ContentValues
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.media.MediaScannerConnection
import android.provider.MediaStore
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Image
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.storage.storage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.net.URL
import java.util.UUID

private const val MAX_MEME_INPUT_BYTES = 2 * 1024 * 1024
private const val MAX_MEME_DOWNLOAD_BYTES = 16 * 1024 * 1024

@Composable
internal fun LinkTubeMemeUploadScreen(
    online: Boolean,
    client: SupabaseClient,
    creatorId: String?,
    onBack: () -> Unit,
    onPublished: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var title by remember { mutableStateOf("") }
    var tagsText by remember { mutableStateOf("") }
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
    var preparedWebp by remember { mutableStateOf<ByteArray?>(null) }
    var originalImageSize by remember { mutableIntStateOf(0) }
    var isPreparingImage by remember { mutableStateOf(false) }
    var isUploading by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                isPreparingImage = true
                message = ""
                try {
                    val originalBytes = withContext(Dispatchers.IO) {
                        readUriUnderLimit(context, uri, MAX_MEME_INPUT_BYTES)
                    }
                    val webpBytes = withContext(Dispatchers.Default) {
                        convertImageToWebp(originalBytes)
                    }
                    selectedImageUri = uri
                    preparedWebp = webpBytes
                    originalImageSize = originalBytes.size
                    message = "Image ready. It will be uploaded as WebP."
                } catch (error: Exception) {
                    selectedImageUri = null
                    preparedWebp = null
                    originalImageSize = 0
                    message = error.message?.take(220)
                        ?: "Could not prepare this image. Choose another image."
                } finally {
                    isPreparingImage = false
                }
            }
        }
    }

    val cleanTags = tagsText.split(",")
        .map { it.trim() }
        .filter { it.isNotBlank() }
        .distinct()
    val tagsValid = cleanTags.isNotEmpty() &&
        cleanTags.size <= 10 &&
        cleanTags.all { it.length <= 32 }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LinkTubeAppTheme.background)
            .imePadding()
    ) {
        Surface(
            color = LinkTubeAppTheme.surface,
            shadowElevation = 2.dp
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().height(58.dp).padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Filled.ArrowBack, contentDescription = "Back", tint = LinkTubeAppTheme.text)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("Upload Meme", color = LinkTubeAppTheme.text, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                    Text("Add an image, title and tags", color = LinkTubeAppTheme.mutedText, fontSize = 10.sp)
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 15.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(13.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = LinkTubeAppTheme.surface)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Meme details", color = LinkTubeAppTheme.text, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
                    OutlinedTextField(
                        value = title,
                        onValueChange = { next ->
                            if (next.length <= 180) {
                                title = next
                                message = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Meme title") },
                        placeholder = { Text("Give your meme a title") },
                        singleLine = true,
                        shape = RoundedCornerShape(13.dp)
                    )
                    OutlinedTextField(
                        value = tagsText,
                        onValueChange = { next ->
                            if (next.length <= 320) {
                                tagsText = next
                                message = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Tags") },
                        placeholder = { Text("Funny, comedy, trending") },
                        supportingText = { Text("Separate tags with commas. Add 1–10 tags.") },
                        singleLine = false,
                        minLines = 2,
                        maxLines = 3,
                        shape = RoundedCornerShape(13.dp)
                    )
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = LinkTubeAppTheme.surface)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Meme image", modifier = Modifier.weight(1f), color = LinkTubeAppTheme.text, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
                        Surface(shape = RoundedCornerShape(20.dp), color = Color(0xFFEAF0FF)) {
                            Text(
                                "Under 2 MB",
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                color = Color(0xFF075CE5),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    if (selectedImageUri != null) {
                        AsyncImage(
                            model = selectedImageUri,
                            contentDescription = "Selected meme image",
                            modifier = Modifier.fillMaxWidth().height(230.dp).clip(RoundedCornerShape(13.dp)),
                            contentScale = ContentScale.Fit
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.CheckCircle, null, tint = Color(0xFF15803D), modifier = Modifier.size(17.dp))
                            Spacer(Modifier.size(6.dp))
                            Text(
                                "${originalImageSize / 1024} KB · Converted to WebP",
                                color = Color(0xFF15803D),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    } else {
                        Box(
                            modifier = Modifier.fillMaxWidth().height(164.dp)
                                .clip(RoundedCornerShape(13.dp))
                                .background(LinkTubeAppTheme.surfaceMuted),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(7.dp)) {
                                Icon(Icons.Filled.Image, null, tint = Color(0xFF075CE5), modifier = Modifier.size(34.dp))
                                Text("No image selected", color = LinkTubeAppTheme.mutedText, fontSize = 12.sp)
                            }
                        }
                    }

                    OutlinedButton(
                        onClick = { imagePicker.launch("image/*") },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !isPreparingImage && !isUploading,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Filled.Image, null, modifier = Modifier.size(17.dp))
                        Spacer(Modifier.size(7.dp))
                        Text(if (isPreparingImage) "Preparing image…" else "Choose image")
                    }
                    Text(
                        "The original image must be strictly smaller than 2 MB. LinkTube converts it to WebP automatically before upload.",
                        color = LinkTubeAppTheme.mutedText,
                        fontSize = 10.sp,
                        lineHeight = 15.sp
                    )
                }
            }

            if (creatorId.isNullOrBlank()) {
                Text("Sign in to your creator account before uploading a meme.", color = Color(0xFFB91C1C), fontSize = 12.sp)
            }
            if (!online) {
                Text("Connect to the internet before publishing your meme.", color = Color(0xFFB91C1C), fontSize = 12.sp)
            }
            if (message.isNotBlank()) {
                Text(message, color = if (message.startsWith("Image ready")) Color(0xFF15803D) else Color(0xFFB91C1C), fontSize = 11.sp)
            }

            Button(
                onClick = {
                    val ownerId = creatorId.orEmpty()
                    val imageBytes = preparedWebp
                    if (ownerId.isNotBlank() && imageBytes != null) {
                        isUploading = true
                        message = ""
                        scope.launch {
                            try {
                                val memeCode = "LTM-" + UUID.randomUUID().toString()
                                    .replace("-", "")
                                    .uppercase()
                                val imagePath = "$ownerId/$memeCode.webp"
                                val bucket = client.storage.from("creator-memes")
                                bucket.upload(imagePath, imageBytes) {
                                    upsert = false
                                }
                                val imageUrl = bucket.publicUrl(imagePath)
                                val payload = buildJsonObject {
                                    put("creator_id", JsonPrimitive(ownerId))
                                    put("meme_code", JsonPrimitive(memeCode))
                                    put("title", JsonPrimitive(title.trim()))
                                    put("tags", JsonArray(cleanTags.map { JsonPrimitive(it) }))
                                    put("image_url", JsonPrimitive(imageUrl))
                                    put("image_path", JsonPrimitive(imagePath))
                                    put("image_format", JsonPrimitive("webp"))
                                    put("visibility", JsonPrimitive("public"))
                                }
                                client.from("creator_memes").insert(payload)
                                onPublished()
                            } catch (error: Exception) {
                                message = error.message?.take(240)
                                    ?: "Meme upload failed. Check your connection and try again."
                            } finally {
                                isUploading = false
                            }
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth().height(51.dp),
                enabled = !isUploading && !isPreparingImage && online &&
                    !creatorId.isNullOrBlank() && title.isNotBlank() &&
                    title.trim().length <= 180 && tagsValid && preparedWebp != null,
                shape = RoundedCornerShape(13.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF075CE5),
                    disabledContainerColor = Color(0xFFCBD5E1)
                )
            ) {
                Icon(Icons.Filled.CloudUpload, null)
                Spacer(Modifier.size(8.dp))
                Text(if (isUploading) "Uploading Meme…" else "Upload Meme", fontWeight = FontWeight.ExtraBold)
            }
        }
    }
}

private fun readUriUnderLimit(context: Context, uri: Uri, limit: Int): ByteArray {
    val stream = context.contentResolver.openInputStream(uri)
        ?: error("Could not open the selected image.")
    return stream.use { input ->
        readStreamUnderLimit(input, limit)
    }
}

private fun readStreamUnderLimit(input: InputStream, limit: Int): ByteArray {
    val output = ByteArrayOutputStream()
    val buffer = ByteArray(8192)
    var total = 0
    while (true) {
        val read = input.read(buffer)
        if (read < 0) break
        total += read
        require(total < limit) { "Choose an image smaller than 2 MB." }
        output.write(buffer, 0, read)
    }
    return output.toByteArray()
}

private fun convertImageToWebp(source: ByteArray): ByteArray {
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeByteArray(source, 0, source.size, bounds)
    require(bounds.outWidth > 0 && bounds.outHeight > 0) {
        "This image format could not be opened. Choose a JPG, PNG or WebP image."
    }

    var sampleSize = 1
    val longestSide = maxOf(bounds.outWidth, bounds.outHeight)
    while (longestSide / sampleSize > 4096) sampleSize *= 2
    val bitmap = BitmapFactory.decodeByteArray(
        source,
        0,
        source.size,
        BitmapFactory.Options().apply { inSampleSize = sampleSize }
    ) ?: error("Could not decode the selected image.")

    return try {
        ByteArrayOutputStream().use { output ->
            val format = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                Bitmap.CompressFormat.WEBP_LOSSY
            } else {
                Bitmap.CompressFormat.WEBP
            }
            check(bitmap.compress(format, 90, output)) { "Could not convert the image to WebP." }
            output.toByteArray()
        }
    } finally {
        bitmap.recycle()
    }
}

@Composable
internal fun LinkTubeMemeDownloadPngButton(meme: LinkTubeMeme) {
    LinkTubeMemePngDownloadControl(
        title = meme.title,
        imageUrl = meme.imageUrl,
        contentId = meme.id,
        compact = false
    )
}

@Composable
internal fun LinkTubeMemeDownloadPngAction(
    title: String,
    imageUrl: String,
    contentId: String? = null,
    modifier: Modifier = Modifier,
    downloadCount: Long = 0L,
    onDownloadCompleted: () -> Unit = {}
) {
    LinkTubeMemePngDownloadControl(
        title = title,
        imageUrl = imageUrl,
        contentId = contentId,
        compact = true,
        modifier = modifier,
        downloadCount = downloadCount,
        onDownloadCompleted = onDownloadCompleted
    )
}

@Composable
private fun LinkTubeMemePngDownloadControl(
    title: String,
    imageUrl: String,
    contentId: String? = null,
    compact: Boolean,
    modifier: Modifier = Modifier,
    downloadCount: Long = 0L,
    onDownloadCompleted: () -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var saving by remember { mutableStateOf(false) }

    val safeName = title.trim()
        .replace(Regex("[^A-Za-z0-9_-]+"), "_")
        .trim('_')
        .take(64)
        .ifBlank { "LinkTube-Meme" } + ".png"

    fun performDownload() {
        if (saving) return
        saving = true
        scope.launch {
            var reservationId: String? = null
            var savedUri: Uri? = null
            var completed = false
            try {
                val reservation = withContext(Dispatchers.IO) {
                    LinkTubeDownloadQuotaStore.reserve(
                        client = LinkTubeAuth.client,
                        downloadType = "meme_png",
                        contentId = contentId,
                        contentTitle = title,
                        mimeType = "image/png"
                    )
                }

                if (!reservation.allowed || reservation.reservationId.isNullOrBlank()) {
                    val allowance = reservation.dailyLimit
                    error(
                        if (allowance == null) {
                            "Your LinkTube download allowance is unavailable. Please try again."
                        } else {
                            "Daily download limit reached (${reservation.usedCount + reservation.reservedCount}/$allowance). " +
                                "Your allowance resets at midnight IST."
                        }
                    )
                }

                reservationId = reservation.reservationId
                val pngBytes = withContext(Dispatchers.IO) {
                    downloadWebpAsPng(imageUrl)
                }
                savedUri = withContext(Dispatchers.IO) {
                    saveLinkTubePngToDownloads(context, pngBytes, safeName)
                }

                val confirmed = withContext(Dispatchers.IO) {
                    LinkTubeDownloadQuotaStore.complete(
                        LinkTubeAuth.client,
                        reservationId!!
                    )
                }
                check(confirmed) { "The file was saved, but LinkTube could not confirm the download. Please retry." }
                completed = true
                onDownloadCompleted()

                val remaining = reservation.remainingCount
                val message = if (reservation.dailyLimit == null) {
                    "Meme saved in Downloads/LinkTube."
                } else {
                    "Meme saved in Downloads/LinkTube · ${remaining ?: 0} downloads left today."
                }
                Toast.makeText(context, message, Toast.LENGTH_LONG).show()
            } catch (error: Exception) {
                if (!completed && savedUri != null) {
                    withContext(Dispatchers.IO) {
                        deleteLinkTubeDownloadedFile(context, savedUri!!)
                    }
                }
                if (!completed && reservationId != null) {
                    withContext(Dispatchers.IO) {
                        runCatching {
                            LinkTubeDownloadQuotaStore.cancel(LinkTubeAuth.client, reservationId!!)
                        }
                    }
                }
                Toast.makeText(
                    context,
                    error.message?.take(180) ?: "Could not save the PNG image.",
                    Toast.LENGTH_LONG
                ).show()
            } finally {
                saving = false
            }
        }
    }

    val storagePermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            performDownload()
        } else {
            Toast.makeText(
                context,
                "Storage permission is needed to save into Downloads/LinkTube.",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    val startDownload = {
        if (
            Build.VERSION.SDK_INT < Build.VERSION_CODES.Q &&
            context.checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED
        ) {
            storagePermissionLauncher.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
        } else {
            performDownload()
        }
    }

    if (compact) {
        Row(
            modifier = modifier
                .clip(RoundedCornerShape(10.dp))
                .clickable(enabled = !saving, onClick = startDownload)
                .padding(horizontal = 2.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Filled.Download,
                contentDescription = "Download meme PNG · $downloadCount completed downloads",
                tint = LinkTubeAppTheme.text,
                modifier = Modifier.size(17.dp)
            )
            Spacer(Modifier.size(4.dp))
            Text(
                if (saving) "…" else formatLinkTubeMemeCount(downloadCount),
                color = LinkTubeAppTheme.text,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )
        }
    } else {
        TextButton(
            onClick = startDownload,
            enabled = !saving
        ) {
            Icon(Icons.Filled.Download, null, modifier = Modifier.size(15.dp))
            Spacer(Modifier.size(5.dp))
            Text(if (saving) "Downloading…" else "Download PNG", fontSize = 10.sp)
        }
    }
}

private fun saveLinkTubePngToDownloads(
    context: Context,
    pngBytes: ByteArray,
    fileName: String
): Uri {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        val collection = MediaStore.Downloads.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
        val values = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
            put(MediaStore.MediaColumns.MIME_TYPE, "image/png")
            put(
                MediaStore.MediaColumns.RELATIVE_PATH,
                Environment.DIRECTORY_DOWNLOADS + "/LinkTube"
            )
            put(MediaStore.MediaColumns.IS_PENDING, 1)
        }
        val destination = context.contentResolver.insert(collection, values)
            ?: error("Android could not create the PNG file in Downloads/LinkTube.")

        try {
            val output = context.contentResolver.openOutputStream(destination, "w")
                ?: error("Android could not open the PNG file.")
            output.use { it.write(pngBytes) }

            val ready = ContentValues().apply {
                put(MediaStore.MediaColumns.IS_PENDING, 0)
            }
            check(context.contentResolver.update(destination, ready, null, null) == 1) {
                "Android could not finish saving the PNG file."
            }
            return destination
        } catch (error: Exception) {
            context.contentResolver.delete(destination, null, null)
            throw error
        }
    }

    check(
        context.checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE) ==
            PackageManager.PERMISSION_GRANTED
    ) { "Storage permission is required to save this meme." }

    val directory = File(
        Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS),
        "LinkTube"
    )
    if (!directory.exists() && !directory.mkdirs()) {
        error("Could not create the Downloads/LinkTube folder.")
    }

    val destination = File(directory, fileName)
    FileOutputStream(destination).use { output ->
        output.write(pngBytes)
        output.flush()
    }
    MediaScannerConnection.scanFile(
        context,
        arrayOf(destination.absolutePath),
        arrayOf("image/png"),
        null
    )
    return Uri.fromFile(destination)
}

private fun deleteLinkTubeDownloadedFile(context: Context, uri: Uri) {
    if (uri.scheme == "file") {
        uri.path?.let { File(it).delete() }
    } else {
        context.contentResolver.delete(uri, null, null)
    }
}

private fun downloadWebpAsPng(imageUrl: String): ByteArray {
    require(imageUrl.startsWith("https://")) { "This meme image URL is not secure." }
    val connection = URL(imageUrl).openConnection().apply {
        connectTimeout = 15000
        readTimeout = 20000
    }
    val webpBytes = connection.getInputStream().use { input ->
        readStreamUnderLimit(input, MAX_MEME_DOWNLOAD_BYTES)
    }
    val bitmap = BitmapFactory.decodeByteArray(webpBytes, 0, webpBytes.size)
        ?: error("Could not decode this meme image.")
    return try {
        ByteArrayOutputStream().use { output ->
            check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, output)) {
                "Could not convert the meme to PNG."
            }
            output.toByteArray()
        }
    } finally {
        bitmap.recycle()
    }
}
