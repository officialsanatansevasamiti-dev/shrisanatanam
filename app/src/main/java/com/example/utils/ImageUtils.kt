package com.example.utils

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.util.Base64
import androidx.core.content.FileProvider
import com.example.data.CroppedImageResult
import com.example.data.DashboardData
import com.example.data.RegistrationReceiptData
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import kotlin.math.max
import kotlin.math.roundToInt

object ImageUtils {

    fun loadBitmapFromUri(context: Context, uri: Uri, maxDimension: Int = 1600): Bitmap? {
        return try {
            val optsBounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, optsBounds)
            }
            var sampleSize = 1
            while (optsBounds.outWidth / sampleSize > maxDimension || optsBounds.outHeight / sampleSize > maxDimension) {
                sampleSize *= 2
            }
            val optsDecode = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            context.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, optsDecode)
            }
        } catch (_: Exception) {
            null
        }
    }

    fun decodeDataUrlBitmap(dataUrl: String): Bitmap? {
        return try {
            if (!dataUrl.contains(",")) return null
            val b64 = dataUrl.substringAfter(",")
            val bytes = Base64.decode(b64, Base64.DEFAULT)
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
        } catch (_: Exception) {
            null
        }
    }

    fun downloadBitmap(url: String): Bitmap? {
        if (url.isBlank()) return null
        return try {
            val conn = java.net.URL(url).openConnection() as java.net.HttpURLConnection
            conn.connectTimeout = 10_000
            conn.readTimeout = 10_000
            conn.doInput = true
            conn.connect()
            conn.inputStream.use { BitmapFactory.decodeStream(it) }
        } catch (_: Exception) {
            null
        }
    }

    fun cropAndCompressToWebp(
        source: Bitmap,
        targetWidth: Int,
        aspectRatio: Float,
        scale: Float,
        offsetXNorm: Float,
        offsetYNorm: Float,
        rotationDeg: Int
    ): CroppedImageResult {
        val outWidth = targetWidth
        val outHeight = (targetWidth / aspectRatio).roundToInt().coerceAtLeast(1)
        val outBitmap = Bitmap.createBitmap(outWidth, outHeight, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(outBitmap)
        canvas.drawColor(Color.parseColor("#FFFDF5"))

        val iw = source.width.toFloat()
        val ih = source.height.toFloat()
        val baseScale = max(outWidth / iw, outHeight / ih)

        val matrix = Matrix()
        matrix.postTranslate(-iw / 2f, -ih / 2f)
        matrix.postRotate(rotationDeg.toFloat())
        matrix.postScale(baseScale * scale, baseScale * scale)
        matrix.postTranslate(
            outWidth / 2f + offsetXNorm * outWidth,
            outHeight / 2f + offsetYNorm * outHeight
        )

        val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        canvas.drawBitmap(source, matrix, paint)

        val format = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            Bitmap.CompressFormat.WEBP_LOSSY
        } else {
            @Suppress("DEPRECATION")
            Bitmap.CompressFormat.WEBP
        }

        var quality = 85
        var bytes: ByteArray
        do {
            val bos = ByteArrayOutputStream()
            outBitmap.compress(format, quality, bos)
            bytes = bos.toByteArray()
            quality -= 7
        } while (bytes.size > 20 * 1024 && quality >= 35)

        val base64 = Base64.encodeToString(bytes, Base64.NO_WRAP)
        val dataUrl = "data:image/webp;base64,$base64"
        val sizeKb = max(1, (bytes.size / 1024f).roundToInt())

        return CroppedImageResult(
            dataUrl = dataUrl,
            sizeKb = sizeKb,
            width = outWidth,
            height = outHeight
        )
    }

    fun renderRegistrationReceiptBitmap(
        receipt: RegistrationReceiptData,
        profileBitmap: Bitmap?,
        logoBitmap: Bitmap?
    ): Bitmap {
        val width = 1080
        val hasMobile = receipt.mobileNumber.isNotBlank()
        val rows = buildList {
            add("NAME" to receipt.fullName)
            add("USERNAME" to "@${receipt.username}")
            add("EMAIL" to receipt.email)
            add("PASSWORD" to receipt.password.ifBlank { "—" })
            if (hasMobile) add("MOBILE" to receipt.mobileNumber)
            add("REGISTERED BY" to receipt.registeredBy)
            add("DATE" to receipt.registeredAt)
        }
        val height = 980 + rows.size * 112 + 190
        val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        c.drawColor(Color.parseColor("#EEE7DC"))

        val cardRect = RectF(44f, 44f, width - 44f, height - 44f)
        val cardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#FFFAF0") }
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#C7A04B")
            style = Paint.Style.STROKE
            strokeWidth = 8f
        }

        val clipPath = Path().apply { addRoundRect(cardRect, 48f, 48f, Path.Direction.CW) }
        c.save()
        c.clipPath(clipPath)
        c.drawRect(cardRect, cardPaint)

        // Top Maroon Header
        val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#5C1420") }
        c.drawRect(cardRect.left, cardRect.top, cardRect.right, 440f, headerPaint)
        val goldLinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#D4AF37") }
        c.drawRect(cardRect.left, 434f, cardRect.right, 444f, goldLinePaint)

        // Logo Circle
        val cx = width / 2f
        val logoCirclePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#FFFAF0") }
        c.drawCircle(cx, 155f, 82f, logoCirclePaint)
        if (logoBitmap != null) {
            c.save()
            val lp = Path().apply { addCircle(cx, 155f, 74f, Path.Direction.CW) }
            c.clipPath(lp)
            c.drawBitmap(logoBitmap, null, RectF(cx - 74f, 81f, cx + 74f, 229f), Paint(Paint.FILTER_BITMAP_FLAG))
            c.restore()
        }

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#F6DF9E")
            textAlign = Paint.Align.CENTER
            textSize = 48f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        }
        c.drawText("SHRI SANATANAM", cx, 294f, titlePaint)

        val tagPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#F6DF9E")
            textAlign = Paint.Align.CENTER
            textSize = 22f
            letterSpacing = 0.16f
        }
        c.drawText("A DIVINE COMMUNITY", cx, 336f, tagPaint)

        val headingPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textAlign = Paint.Align.CENTER
            textSize = 28f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        c.drawText("USER REGISTRATION RECEIPT", cx, 398f, headingPaint)

        // Profile photo area
        val ringBg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#F1E5C9") }
        c.drawCircle(cx, 570f, 118f, ringBg)
        val ringGold = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#C5A04B")
            style = Paint.Style.STROKE
            strokeWidth = 9f
        }
        c.drawCircle(cx, 570f, 108f, ringGold)

        val pBmp = profileBitmap ?: logoBitmap
        if (pBmp != null) {
            c.save()
            val pp = Path().apply { addCircle(cx, 570f, 98f, Path.Direction.CW) }
            c.clipPath(pp)
            c.drawBitmap(pBmp, null, RectF(cx - 98f, 472f, cx + 98f, 668f), Paint(Paint.FILTER_BITMAP_FLAG))
            c.restore()
        }

        val nameBigPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#54131F")
            textAlign = Paint.Align.CENTER
            textSize = 46f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        }
        c.drawText(receipt.fullName, cx, 745f, nameBigPaint)

        val memberBadgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#A27B32")
            textAlign = Paint.Align.CENTER
            textSize = 22f
            letterSpacing = 0.14f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        c.drawText("REGISTERED MEMBER", cx, 790f, memberBadgePaint)

        // Rows
        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#92713A")
            textAlign = Paint.Align.LEFT
            textSize = 27f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val valuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#50121E")
            textAlign = Paint.Align.RIGHT
            textSize = 28f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val divPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#E7D8B8")
            strokeWidth = 2.5f
        }

        var y = 890f
        rows.forEach { (k, v) ->
            c.drawText(k, 108f, y, labelPaint)
            val truncated = if (v.length > 30) v.take(28) + "…" else v
            c.drawText(truncated, width - 108f, y, valuePaint)
            c.drawLine(108f, y + 32f, width - 108f, y + 32f, divPaint)
            y += 110f
        }

        // Footer
        val footerTop = height - 210f
        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#4B101B") }
        c.drawRect(cardRect.left, footerTop, cardRect.right, cardRect.bottom, footerPaint)

        val footTitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#F0D58E")
            textAlign = Paint.Align.CENTER
            textSize = 30f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        c.drawText("WELCOME TO SHRI SANATANAM", cx, footerTop + 72f, footTitlePaint)

        val footSubPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#F0D58E")
            textAlign = Paint.Align.CENTER
            textSize = 26f
        }
        c.drawText("धर्मो रक्षति रक्षितः", cx, footerTop + 124f, footSubPaint)

        c.restore()
        c.drawRoundRect(cardRect, 48f, 48f, borderPaint)
        return bmp
    }

    fun renderReferralCardBitmap(
        dashboard: DashboardData,
        qrBitmap: Bitmap,
        avatarBitmap: Bitmap?,
        logoBitmap: Bitmap?
    ): Bitmap {
        val width = 1000
        val height = 1180
        val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        c.drawColor(Color.parseColor("#FFF8E1"))

        val cardRect = RectF(24f, 24f, width - 24f, height - 24f)
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#FFFDF9") }
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#E65100")
            style = Paint.Style.STROKE
            strokeWidth = 6f
        }

        val clip = Path().apply { addRoundRect(cardRect, 40f, 40f, Path.Direction.CW) }
        c.save()
        c.clipPath(clip)
        c.drawRect(cardRect, bgPaint)

        val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#C91C1C") }
        c.drawRect(cardRect.left, cardRect.top, cardRect.right, 230f, headerPaint)
        val goldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#FFD54F") }
        c.drawRect(cardRect.left, 224f, cardRect.right, 232f, goldPaint)

        val pBmp = avatarBitmap ?: logoBitmap
        if (pBmp != null) {
            c.save()
            val pp = Path().apply { addCircle(120f, 128f, 58f, Path.Direction.CW) }
            c.clipPath(pp)
            c.drawBitmap(pBmp, null, RectF(62f, 70f, 178f, 186f), Paint(Paint.FILTER_BITMAP_FLAG))
            c.restore()
        }

        val namePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#FFFDE7")
            textSize = 36f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        c.drawText(dashboard.displayName, 206f, 114f, namePaint)

        val userPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#FFE0B2")
            textSize = 26f
        }
        val handle = if (dashboard.username.isNotBlank()) "@${dashboard.username}" else dashboard.referralCode
        c.drawText("$handle  •  REFERRAL: ${dashboard.referralCode}", 206f, 162f, userPaint)

        val cx = width / 2f
        val badgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#B71C1C")
            textAlign = Paint.Align.CENTER
            textSize = 28f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        c.drawText("MY REFERRAL QR CARD", cx, 310f, badgePaint)

        val qrBox = RectF(cx - 260f, 350f, cx + 260f, 870f)
        val qrStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#FF6F00")
            style = Paint.Style.STROKE
            strokeWidth = 5f
        }
        c.drawRoundRect(qrBox, 28f, 28f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE })
        c.drawRoundRect(qrBox, 28f, 28f, qrStroke)
        c.drawBitmap(qrBitmap, null, RectF(cx - 235f, 375f, cx + 235f, 845f), Paint(Paint.FILTER_BITMAP_FLAG))

        val capPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#B71C1C")
            textAlign = Paint.Align.CENTER
            textSize = 26f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        c.drawText("रेफ़रल से जुड़ने के लिए यह रंगीन QR स्कैन करें", cx, 940f, capPaint)

        val brandPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#D84315")
            textAlign = Paint.Align.CENTER
            textSize = 30f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        c.drawText("श्री सनातनम्  •  संस्कार • संस्कृति • सेवा", cx, 1050f, brandPaint)

        c.restore()
        c.drawRoundRect(cardRect, 40f, 40f, borderPaint)
        return bmp
    }

    fun saveBitmapToGallery(context: Context, bitmap: Bitmap, fileName: String): Boolean {
        return try {
            val resolver = context.contentResolver
            val contentValues = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, "$fileName.png")
                put(MediaStore.MediaColumns.MIME_TYPE, "image/png")
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    put(MediaStore.MediaColumns.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/ShriSanatanam")
                }
            }
            val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)
                ?: return false
            resolver.openOutputStream(uri)?.use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            }
            true
        } catch (_: Exception) {
            false
        }
    }

    fun shareBitmap(context: Context, bitmap: Bitmap, fileName: String, shareText: String) {
        try {
            val file = File(context.cacheDir, "$fileName.png")
            FileOutputStream(file).use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            }
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_TEXT, shareText)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(intent, "Share"))
        } catch (_: Exception) {
        }
    }

    fun createCameraImageUri(context: Context): Uri {
        val file = File(context.cacheDir, "cam_${System.currentTimeMillis()}.jpg")
        return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    }
}
