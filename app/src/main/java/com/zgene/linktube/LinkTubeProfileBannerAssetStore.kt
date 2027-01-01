package com.zgene.linktube

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.io.BufferedInputStream
import java.util.zip.ZipInputStream

/**
 * Creates and caches the 50 built-in creator banner artworks in app-private storage.
 * No media/storage permission is needed; the files remain available offline.
 */
internal object LinkTubeProfileBannerAssetStore {
    private const val BANNER_COUNT = 50
    private const val WIDTH = 1200
    private const val HEIGHT = 340
    private const val DIRECTORY = "profile_banners"

    private val palettes = arrayOf(
        intArrayOf(0xFF09152E.toInt(), 0xFF075FEA.toInt(), 0xFFEF1735.toInt(), 0xFFE8F2FF.toInt()),
        intArrayOf(0xFF090D18.toInt(), 0xFF1E365B.toInt(), 0xFF15B8E8.toInt(), 0xFF7C3AED.toInt()),
        intArrayOf(0xFF10111F.toInt(), 0xFF4C1D95.toInt(), 0xFFEC4899.toInt(), 0xFF38BDF8.toInt()),
        intArrayOf(0xFF092C3A.toInt(), 0xFF147D83.toInt(), 0xFF8ED8C8.toInt(), 0xFFD8F3EE.toInt()),
        intArrayOf(0xFF101820.toInt(), 0xFF34495E.toInt(), 0xFFD6B88A.toInt(), 0xFFFAE7C8.toInt()),
        intArrayOf(0xFF091727.toInt(), 0xFF174B74.toInt(), 0xFF47A6E8.toInt(), 0xFFB4DDF8.toInt()),
        intArrayOf(0xFF1E101B.toInt(), 0xFF75243F.toInt(), 0xFFF06A48.toInt(), 0xFFFFD39A.toInt()),
        intArrayOf(0xFF101B16.toInt(), 0xFF276749.toInt(), 0xFF7BBF72.toInt(), 0xFFD9E9B6.toInt()),
        intArrayOf(0xFF151523.toInt(), 0xFF384078.toInt(), 0xFF8E7CFF.toInt(), 0xFFE1D8FF.toInt()),
        intArrayOf(0xFF18191E.toInt(), 0xFF474B55.toInt(), 0xFFB7C0CC.toInt(), 0xFFF2F5F8.toInt())
    )

    fun bannerFile(context: Context, index: Int): File {
        val safeIndex = index.coerceIn(0, BANNER_COUNT - 1)
        return File(bannerDirectory(context), "banner_${(safeIndex + 1).toString().padStart(2, '0')}.jpg")
    }

    /**
     * Installs the official 50-banner ZIP into app-private storage.
     * Every image is validated before any live banner file is replaced.
     */
    suspend fun importZip(context: Context, uri: Uri): Int {
        return withContext(Dispatchers.IO) {
            val extracted = linkedMapOf<Int, ByteArray>()
            val filePattern = Regex("banner_(\\d{2})_.*\\.jpg", RegexOption.IGNORE_CASE)
            val input = context.contentResolver.openInputStream(uri)
                ?: error("Could not open the selected banner ZIP.")

            ZipInputStream(BufferedInputStream(input)).use { zip ->
                while (true) {
                    val entry = zip.nextEntry ?: break
                    if (!entry.isDirectory) {
                        val filename = entry.name.substringAfterLast('/')
                        val match = filePattern.matchEntire(filename)
                        if (match != null) {
                            val number = match.groupValues[1].toIntOrNull()
                                ?: error("A banner file has an invalid number.")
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
                "This ZIP must contain all 50 LinkTube banners (5 free and 45 Pro)."
            }

            val directory = bannerDirectory(context)
            if (!directory.exists() && !directory.mkdirs()) {
                error("Could not prepare LinkTube banner storage.")
            }
            val staging = File(directory, "import_staging")
            if (staging.exists()) staging.deleteRecursively()
            require(staging.mkdirs()) { "Could not prepare banner import staging." }

            try {
                extracted.forEach { (number, bytes) ->
                    FileOutputStream(File(staging, "banner_${number.toString().padStart(2, '0')}.jpg")).use {
                        it.write(bytes)
                    }
                }
                for (number in 1..BANNER_COUNT) {
                    val staged = File(staging, "banner_${number.toString().padStart(2, '0')}.jpg")
                    val target = bannerFile(context, number - 1)
                    val replacement = File(directory, "banner_${number.toString().padStart(2, '0')}.jpg.importing")
                    staged.copyTo(replacement, overwrite = true)
                    if (target.exists() && !target.delete()) {
                        error("Could not replace banner $number.")
                    }
                    if (!replacement.renameTo(target)) {
                        error("Could not install banner $number.")
                    }
                }
            } finally {
                staging.deleteRecursively()
            }
            BANNER_COUNT
        }
    }

    suspend fun ensureGenerated(context: Context) {
        withContext(Dispatchers.IO) {
            val directory = bannerDirectory(context)
            if (!directory.exists() && !directory.mkdirs()) {
                error("Could not create LinkTube banner storage.")
            }
            for (index in 0 until BANNER_COUNT) {
                val target = bannerFile(context, index)
                if (target.exists() && target.length() > 8_000L) continue
                val bitmap = renderBanner(index)
                try {
                    FileOutputStream(target).use { output ->
                        check(bitmap.compress(Bitmap.CompressFormat.JPEG, 90, output)) {
                            "Could not save LinkTube banner ${index + 1}."
                        }
                    }
                } finally {
                    bitmap.recycle()
                }
            }
        }
    }

    private fun bannerDirectory(context: Context): File =
        File(context.applicationContext.filesDir, DIRECTORY)

    private fun renderBanner(index: Int): Bitmap {
        val colors = palettes[(index / 5).coerceIn(0, palettes.lastIndex)]
        val scene = index % 5
        val bitmap = Bitmap.createBitmap(WIDTH, HEIGHT, Bitmap.Config.RGB_565)
        val canvas = Canvas(bitmap)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)

        paint.shader = LinearGradient(0f, 0f, WIDTH.toFloat(), HEIGHT.toFloat(),
            intArrayOf(colors[0], colors[1], colors[3]), null, Shader.TileMode.CLAMP)
        canvas.drawRect(0f, 0f, WIDTH.toFloat(), HEIGHT.toFloat(), paint)
        paint.shader = null

        paint.shader = RadialGradient(WIDTH * 0.76f, HEIGHT * 0.22f, HEIGHT * 1.1f,
            intArrayOf(colors[2], colors[2] and 0x00FFFFFF, Color.TRANSPARENT),
            floatArrayOf(0f, 0.28f, 1f), Shader.TileMode.CLAMP)
        canvas.drawRect(0f, 0f, WIDTH.toFloat(), HEIGHT.toFloat(), paint)
        paint.shader = null

        when (scene) {
            0 -> drawSilkRibbons(canvas, paint, colors)
            1 -> drawMountainScene(canvas, paint, colors)
            2 -> drawCoastalScene(canvas, paint, colors)
            3 -> drawNeonCity(canvas, paint, colors, index)
            else -> drawGeometricScene(canvas, paint, colors, index)
        }
        drawVignette(canvas, paint)
        return bitmap
    }

    private fun drawSilkRibbons(canvas: Canvas, paint: Paint, c: IntArray) {
        for (layer in 0..6) {
            val y = HEIGHT * (0.16f + layer * 0.13f)
            val path = Path().apply {
                moveTo(-80f, y + HEIGHT * 0.18f)
                cubicTo(WIDTH * 0.18f, y - HEIGHT * 0.38f, WIDTH * 0.34f, y + HEIGHT * 0.40f, WIDTH * 0.56f, y)
                cubicTo(WIDTH * 0.78f, y - HEIGHT * 0.34f, WIDTH * 0.91f, y + HEIGHT * 0.24f, WIDTH + 90f, y - HEIGHT * 0.12f)
            }
            paint.style = Paint.Style.STROKE
            paint.strokeCap = Paint.Cap.ROUND
            paint.strokeWidth = HEIGHT * (0.035f + (layer % 3) * 0.012f)
            paint.alpha = 100 + (layer % 3) * 36
            paint.shader = LinearGradient(0f, y, WIDTH.toFloat(), y + HEIGHT * 0.2f,
                intArrayOf(c[2], c[1], c[3]), null, Shader.TileMode.CLAMP)
            canvas.drawPath(path, paint)
        }
        paint.shader = null
        paint.alpha = 255
        paint.style = Paint.Style.FILL
        for (i in 0..12) {
            val x = WIDTH * i / 12f
            paint.color = Color.WHITE
            paint.alpha = if (i % 3 == 0) 32 else 12
            canvas.drawLine(x, 0f, x + WIDTH * 0.08f, HEIGHT.toFloat(), paint)
        }
        paint.alpha = 255
    }

    private fun drawMountainScene(canvas: Canvas, paint: Paint, c: IntArray) {
        paint.shader = RadialGradient(WIDTH * 0.74f, HEIGHT * 0.28f, HEIGHT * 0.28f,
            intArrayOf(c[3], c[3] and 0x66FFFFFF, Color.TRANSPARENT),
            null, Shader.TileMode.CLAMP)
        canvas.drawCircle(WIDTH * 0.74f, HEIGHT * 0.28f, HEIGHT * 0.28f, paint)
        paint.shader = null
        paint.color = c[3]
        canvas.drawCircle(WIDTH * 0.74f, HEIGHT * 0.28f, HEIGHT * 0.07f, paint)

        val far = Path().apply {
            moveTo(0f, HEIGHT * 0.78f)
            lineTo(WIDTH * 0.13f, HEIGHT * 0.34f)
            lineTo(WIDTH * 0.27f, HEIGHT * 0.70f)
            lineTo(WIDTH * 0.44f, HEIGHT * 0.20f)
            lineTo(WIDTH * 0.61f, HEIGHT * 0.69f)
            lineTo(WIDTH * 0.82f, HEIGHT * 0.30f)
            lineTo(WIDTH.toFloat(), HEIGHT * 0.66f)
            lineTo(WIDTH.toFloat(), HEIGHT.toFloat())
            lineTo(0f, HEIGHT.toFloat())
            close()
        }
        paint.color = c[1]
        canvas.drawPath(far, paint)
        val near = Path().apply {
            moveTo(0f, HEIGHT * 0.79f)
            lineTo(WIDTH * 0.20f, HEIGHT * 0.56f)
            lineTo(WIDTH * 0.35f, HEIGHT * 0.78f)
            lineTo(WIDTH * 0.56f, HEIGHT * 0.48f)
            lineTo(WIDTH * 0.76f, HEIGHT * 0.76f)
            lineTo(WIDTH * 0.91f, HEIGHT * 0.55f)
            lineTo(WIDTH.toFloat(), HEIGHT * 0.70f)
            lineTo(WIDTH.toFloat(), HEIGHT.toFloat())
            lineTo(0f, HEIGHT.toFloat())
            close()
        }
        paint.shader = LinearGradient(0f, HEIGHT * 0.52f, 0f, HEIGHT.toFloat(),
            intArrayOf(c[2], c[0]), null, Shader.TileMode.CLAMP)
        canvas.drawPath(near, paint)
        paint.shader = null
        paint.color = c[3]
        paint.alpha = 50
        for (i in 0..8) canvas.drawLine(WIDTH * 0.08f, HEIGHT * (0.82f + i * 0.018f),
            WIDTH * 0.93f, HEIGHT * (0.82f + i * 0.018f), paint)
        paint.alpha = 255
    }

    private fun drawCoastalScene(canvas: Canvas, paint: Paint, c: IntArray) {
        val horizon = HEIGHT * 0.56f
        paint.color = c[3]
        canvas.drawCircle(WIDTH * 0.78f, HEIGHT * 0.30f, HEIGHT * 0.075f, paint)
        paint.shader = LinearGradient(0f, horizon, 0f, HEIGHT.toFloat(),
            intArrayOf(c[1], c[0]), null, Shader.TileMode.CLAMP)
        canvas.drawRect(0f, horizon, WIDTH.toFloat(), HEIGHT.toFloat(), paint)
        paint.shader = null
        for (i in 0..5) {
            val wave = Path().apply {
                val y = horizon + HEIGHT * (0.06f + i * 0.075f)
                moveTo(0f, y)
                cubicTo(WIDTH * 0.22f, y - HEIGHT * 0.10f, WIDTH * 0.45f, y + HEIGHT * 0.11f, WIDTH * 0.65f, y)
                cubicTo(WIDTH * 0.82f, y - HEIGHT * 0.08f, WIDTH * 0.92f, y + HEIGHT * 0.07f, WIDTH.toFloat(), y - HEIGHT * 0.01f)
                lineTo(WIDTH.toFloat(), HEIGHT.toFloat())
                lineTo(0f, HEIGHT.toFloat())
                close()
            }
            paint.color = c[2]
            paint.alpha = 30 + i * 10
            canvas.drawPath(wave, paint)
        }
        paint.alpha = 255
        paint.color = Color.WHITE
        paint.alpha = 80
        for (i in 0..10) {
            val inset = i * WIDTH * 0.018f
            canvas.drawLine(inset, horizon + HEIGHT * (0.15f + i * 0.012f),
                WIDTH - inset, horizon + HEIGHT * (0.15f + i * 0.012f), paint)
        }
        paint.alpha = 255
    }

    private fun drawNeonCity(canvas: Canvas, paint: Paint, c: IntArray, index: Int) {
        paint.color = c[0]
        canvas.drawRect(0f, HEIGHT * 0.66f, WIDTH.toFloat(), HEIGHT.toFloat(), paint)
        for (i in 0 until 24) {
            val x = i * WIDTH / 24f
            val width = WIDTH / 34f + (i % 3) * WIDTH / 180f
            val height = HEIGHT * (0.20f + ((i * 13 + index) % 7) * 0.055f)
            val top = HEIGHT * 0.72f - height
            paint.color = if (i % 2 == 0) c[1] else c[0]
            paint.alpha = 210
            canvas.drawRoundRect(RectF(x, top, x + width, HEIGHT.toFloat()), 4f, 4f, paint)
            paint.color = c[2]
            paint.alpha = 145
            for (row in 0..3) for (col in 0..1) {
                val wx = x + width * (0.22f + col * 0.45f)
                val wy = top + HEIGHT * (0.035f + row * 0.052f)
                canvas.drawRect(wx, wy, wx + width * 0.12f, wy + HEIGHT * 0.018f, paint)
            }
        }
        paint.alpha = 255
        paint.shader = LinearGradient(0f, 0f, WIDTH.toFloat(), 0f,
            intArrayOf(c[2] and 0x00FFFFFF, c[2], c[3], c[2] and 0x00FFFFFF),
            null, Shader.TileMode.CLAMP)
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 3.5f
        canvas.drawLine(0f, HEIGHT * 0.76f, WIDTH.toFloat(), HEIGHT * 0.76f, paint)
        paint.shader = null
        paint.style = Paint.Style.FILL
        paint.alpha = 255
    }

    private fun drawGeometricScene(canvas: Canvas, paint: Paint, c: IntArray, index: Int) {
        val stripeCount = 9 + index % 5
        for (i in 0 until stripeCount) {
            val path = Path().apply {
                val x = WIDTH * i / stripeCount.toFloat()
                moveTo(x, 0f)
                lineTo(x + WIDTH * 0.22f, 0f)
                lineTo(x - WIDTH * 0.06f, HEIGHT.toFloat())
                lineTo(x - WIDTH * 0.28f, HEIGHT.toFloat())
                close()
            }
            paint.color = if (i % 2 == 0) c[2] else c[3]
            paint.alpha = if (i % 3 == 0) 50 else 22
            canvas.drawPath(path, paint)
        }
        paint.alpha = 255
        paint.shader = LinearGradient(0f, 0f, WIDTH.toFloat(), HEIGHT.toFloat(),
            intArrayOf(c[2], c[1], c[3]), null, Shader.TileMode.CLAMP)
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 5f
        for (i in 0..4) {
            val y = HEIGHT * (0.16f + i * 0.16f)
            canvas.drawLine(WIDTH * 0.08f, y, WIDTH * 0.92f, y - HEIGHT * 0.10f, paint)
        }
        paint.shader = null
        paint.style = Paint.Style.FILL
        paint.color = c[3]
        paint.alpha = 42
        canvas.drawCircle(WIDTH * 0.80f, HEIGHT * 0.30f, HEIGHT * 0.28f, paint)
        paint.alpha = 255
    }

    private fun drawVignette(canvas: Canvas, paint: Paint) {
        paint.shader = RadialGradient(WIDTH * 0.5f, HEIGHT * 0.45f, WIDTH * 0.78f,
            intArrayOf(Color.TRANSPARENT, 0x55000000), null, Shader.TileMode.CLAMP)
        canvas.drawRect(0f, 0f, WIDTH.toFloat(), HEIGHT.toFloat(), paint)
        paint.shader = null
        paint.alpha = 255
    }
}
