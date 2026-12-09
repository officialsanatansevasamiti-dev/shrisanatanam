package com.example.utils

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel

object QrCodeUtils {
    fun generateStyledReferralQr(
        content: String,
        sizePx: Int = 520,
        centerLogo: Bitmap? = null
    ): Bitmap {
        val hints = mapOf(
            EncodeHintType.ERROR_CORRECTION to ErrorCorrectionLevel.H,
            EncodeHintType.MARGIN to 1
        )
        val matrix = QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, 0, 0, hints)
        val mW = matrix.width
        val mH = matrix.height

        val bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        canvas.drawColor(Color.parseColor("#FFF59D"))

        val cellW = sizePx.toFloat() / mW
        val cellH = sizePx.toFloat() / mH

        val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, sizePx.toFloat(), sizePx.toFloat(),
                Color.parseColor("#B71C1C"),
                Color.parseColor("#D84315"),
                Shader.TileMode.CLAMP
            )
        }

        val centerZoneStartX = (mW * 0.34f).toInt()
        val centerZoneEndX = (mW * 0.66f).toInt()
        val centerZoneStartY = (mH * 0.34f).toInt()
        val centerZoneEndY = (mH * 0.66f).toInt()

        for (y in 0 until mH) {
            for (x in 0 until mW) {
                if (x in centerZoneStartX..centerZoneEndX && y in centerZoneStartY..centerZoneEndY) {
                    continue
                }
                if (matrix.get(x, y)) {
                    val left = x * cellW + cellW * 0.08f
                    val top = y * cellH + cellH * 0.08f
                    val right = (x + 1) * cellW - cellW * 0.08f
                    val bottom = (y + 1) * cellH - cellH * 0.08f
                    canvas.drawRoundRect(RectF(left, top, right, bottom), cellW * 0.3f, cellH * 0.3f, dotPaint)
                }
            }
        }

        val cx = sizePx / 2f
        val cy = sizePx / 2f
        val radius = sizePx * 0.16f

        val bgCirclePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#FFF59D") }
        canvas.drawCircle(cx, cy, radius + 8f, bgCirclePaint)

        if (centerLogo != null) {
            canvas.save()
            val clipPath = Path().apply { addCircle(cx, cy, radius, Path.Direction.CW) }
            canvas.clipPath(clipPath)
            canvas.drawBitmap(
                centerLogo,
                null,
                RectF(cx - radius, cy - radius, cx + radius, cy + radius),
                Paint(Paint.FILTER_BITMAP_FLAG)
            )
            canvas.restore()
        }

        val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#D84315")
            style = Paint.Style.STROKE
            strokeWidth = 6f
        }
        canvas.drawCircle(cx, cy, radius, ringPaint)

        return bmp
    }
}
