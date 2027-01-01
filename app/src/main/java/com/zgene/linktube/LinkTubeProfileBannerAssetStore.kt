package com.zgene.linktube

import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedInputStream
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.util.zip.ZipInputStream

/**
 * Installs the real LinkTube profile banner collection from the app-bundled ZIP.
 * No generated fallback banner collection is used.
 */
internal object LinkTubeProfileBannerAssetStore {
    private const val BANNER_COUNT = 50
    private const val WIDTH = 1200
    private const val HEIGHT = 340
    private const val DIRECTORY = "profile_banners"
    private const val BUNDLED_PACK = "profile_banners/LinkTube_Profile_Banners_50_Pack.zip"
    private const val INSTALLED_MARKER = ".linktube_banner_pack_v1"

    fun bannerFile(context: Context, index: Int): File {
        val safeIndex = index.coerceIn(0, BANNER_COUNT - 1)
        return File(
            bannerDirectory(context),
            "banner_${(safeIndex + 1).toString().padStart(2, '0')}.jpg"
        )
    }

    /**
     * Called by the profile screen on first entry. If a previous version installed
     * placeholder art, the missing marker forces replacement with the bundled pack.
     */
    suspend fun ensureGenerated(context: Context) {
        withContext(Dispatchers.IO) {
            val directory = bannerDirectory(context)
            val marker = File(directory, INSTALLED_MARKER)
            val complete = marker.isFile && (0 until BANNER_COUNT).all { index ->
                val file = bannerFile(context, index)
                file.isFile && file.length() > 8_000L
            }
            if (complete) return@withContext

            val input = context.assets.open(BUNDLED_PACK)
            input.use { importZipInternal(context, it) }
        }
    }

    suspend fun importZip(context: Context, uri: Uri): Int {
        val input = context.contentResolver.openInputStream(uri)
            ?: error("Could not open the selected LinkTube banner ZIP.")
        return input.use { importZip(context, it) }
    }

    suspend fun importZip(context: Context, input: InputStream): Int =
        withContext(Dispatchers.IO) {
            importZipInternal(context, input)
        }

    private fun importZipInternal(context: Context, input: InputStream): Int {
        val extracted = linkedMapOf<Int, ByteArray>()
        val filePattern = Regex("banner_(\\d{2})_.*\\.jpg", RegexOption.IGNORE_CASE)

        ZipInputStream(BufferedInputStream(input)).use { zip ->
            while (true) {
                val entry = zip.nextEntry ?: break
                if (!entry.isDirectory) {
                    val filename = entry.name.substringAfterLast('/')
                    val match = filePattern.matchEntire(filename)
                    if (match != null) {
                        val number = match.groupValues[1].toIntOrNull()
                            ?: error("A banner filename has an invalid number.")
                        require(number in 1..BANNER_COUNT) {
                            "The banner pack contains an unsupported banner number."
                        }
                        require(number !in extracted) {
                            "The banner pack contains duplicate banner $number."
                        }

                        val bytes = zip.readBytes()
                        require(bytes.isNotEmpty() && bytes.size <= 2_500_000) {
                            "Banner $number is empty or too large."
                        }
                        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
                        require(bounds.outWidth == WIDTH && bounds.outHeight == HEIGHT) {
                            "Banner $number must be exactly 1200 × 340 pixels."
                        }
                        extracted[number] = bytes
                    }
                }
                zip.closeEntry()
            }
        }

        require(extracted.size == BANNER_COUNT && (1..BANNER_COUNT).all { it in extracted }) {
            "The bundled LinkTube pack must contain all 50 banners."
        }

        val directory = bannerDirectory(context)
        if (!directory.exists() && !directory.mkdirs()) {
            error("Could not prepare LinkTube banner storage.")
        }
        val staging = File(directory, "import_staging")
        if (staging.exists()) staging.deleteRecursively()
        require(staging.mkdirs()) { "Could not prepare banner installation." }

        try {
            extracted.forEach { (number, bytes) ->
                val staged = File(staging, "banner_${number.toString().padStart(2, '0')}.jpg")
                FileOutputStream(staged).use { it.write(bytes) }
            }

            for (number in 1..BANNER_COUNT) {
                val suffix = number.toString().padStart(2, '0')
                val staged = File(staging, "banner_$suffix.jpg")
                val target = File(directory, "banner_$suffix.jpg")
                val replacement = File(directory, "banner_$suffix.jpg.importing")

                staged.copyTo(replacement, overwrite = true)
                if (target.exists() && !target.delete()) {
                    error("Could not replace profile banner $number.")
                }
                if (!replacement.renameTo(target)) {
                    error("Could not install profile banner $number.")
                }
            }

            File(directory, INSTALLED_MARKER).writeText("LinkTube Profile Banner Pack v1\n50 banners · 1200 × 340\n")
        } finally {
            staging.deleteRecursively()
        }

        return BANNER_COUNT
    }

    private fun bannerDirectory(context: Context): File =
        File(context.applicationContext.filesDir, DIRECTORY)
}
