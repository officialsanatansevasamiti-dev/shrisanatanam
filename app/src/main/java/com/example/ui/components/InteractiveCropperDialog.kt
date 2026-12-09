package com.example.ui.components

import android.graphics.Bitmap
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.CroppedImageResult
import com.example.ui.theme.SanatanAmberBright
import com.example.ui.theme.SanatanBrown
import com.example.ui.theme.SanatanBrownLight
import com.example.ui.theme.SanatanCream
import com.example.ui.theme.SanatanGoldBorder
import com.example.ui.theme.SanatanIvory
import com.example.ui.theme.SanatanPillBg
import com.example.ui.theme.SanatanVermilion
import com.example.utils.ImageUtils
import kotlin.math.max
import kotlin.math.roundToInt

@Composable
fun InteractiveCropperDialog(
    sourceBitmap: Bitmap,
    title: String,
    ratioLabel: String,
    aspectRatio: Float,
    targetWidth: Int,
    onDismiss: () -> Unit,
    onConfirm: (CroppedImageResult) -> Unit
) {
    var scale by remember { mutableFloatStateOf(1f) }
    var offsetX by remember { mutableFloatStateOf(0f) }
    var offsetY by remember { mutableFloatStateOf(0f) }
    var rotation by remember { mutableIntStateOf(0) }
    var frameWidthPx by remember { mutableFloatStateOf(300f) }

    val imageBitmap = remember(sourceBitmap) { sourceBitmap.asImageBitmap() }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(SanatanIvory)
                .border(2.dp, SanatanGoldBorder, RoundedCornerShape(28.dp))
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SanatanPillBg)
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        color = SanatanBrown,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                    Text(
                        text = "खींचकर सेट करें • ज़ूम • WebP 18-20 KB",
                        color = SanatanBrownLight,
                        fontSize = 11.sp
                    )
                }
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                        .border(1.dp, SanatanGoldBorder, CircleShape)
                        .clickable(onClick = onDismiss),
                    contentAlignment = Alignment.Center
                ) {
                    Text("✕", color = SanatanBrown, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            }

            // Canvas area
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp)
                    .background(Color(0xFF1E0E05))
                    .pointerInput(Unit) {
                        detectDragGestures { change, dragAmount ->
                            change.consume()
                            offsetX += dragAmount.x
                            offsetY += dragAmount.y
                        }
                    }
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    var fw = w * 0.84f
                    var fh = fw / aspectRatio
                    if (fh > h * 0.8f) {
                        fh = h * 0.8f
                        fw = fh * aspectRatio
                    }
                    frameWidthPx = fw

                    val iw = imageBitmap.width.toFloat()
                    val ih = imageBitmap.height.toFloat()
                    val baseScale = max(fw / iw, fh / ih)
                    val drawW = iw * baseScale
                    val drawH = ih * baseScale

                    withTransform({
                        translate(w / 2f + offsetX, h / 2f + offsetY)
                        rotate(rotation.toFloat(), pivot = Offset.Zero)
                        scale(scale, scale, pivot = Offset.Zero)
                    }) {
                        drawImage(
                            image = imageBitmap,
                            dstOffset = IntOffset((-drawW / 2f).roundToInt(), (-drawH / 2f).roundToInt()),
                            dstSize = IntSize(drawW.roundToInt(), drawH.roundToInt())
                        )
                    }

                    drawRect(
                        color = Color(0xFFFFC832).copy(alpha = 0.9f),
                        topLeft = Offset((w - fw) / 2f, (h - fh) / 2f),
                        size = Size(fw, fh),
                        style = Stroke(width = 6f)
                    )
                }

                // Badges
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.65f))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text("$ratioLabel • WebP", color = Color(0xFFFDE68A), fontSize = 11.sp, fontWeight = FontWeight.Medium)
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF064E3B).copy(alpha = 0.85f))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text("18-20 KB", color = Color(0xFF6EE7B7), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }

            // Controls
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFFFFDF8))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("ज़ूम", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = SanatanBrown)
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(SanatanCream)
                            .border(1.dp, SanatanGoldBorder, CircleShape)
                            .clickable { scale = (scale - 0.15f).coerceIn(0.5f, 3.5f) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text("−", fontWeight = FontWeight.Bold, color = SanatanBrown)
                    }
                    Slider(
                        value = scale,
                        onValueChange = { scale = it },
                        valueRange = 0.5f..3.5f,
                        modifier = Modifier.weight(1f),
                        colors = SliderDefaults.colors(
                            thumbColor = SanatanVermilion,
                            activeTrackColor = SanatanAmberBright
                        )
                    )
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(SanatanCream)
                            .border(1.dp, SanatanGoldBorder, CircleShape)
                            .clickable { scale = (scale + 0.15f).coerceIn(0.5f, 3.5f) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text("+", fontWeight = FontWeight.Bold, color = SanatanBrown)
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(SanatanCream)
                            .border(1.dp, SanatanGoldBorder, RoundedCornerShape(12.dp))
                            .clickable { rotation = (rotation + 90) % 360 }
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Text("90° घुमाएं", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = SanatanBrown)
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White)
                            .border(1.dp, SanatanGoldBorder, RoundedCornerShape(12.dp))
                            .clickable {
                                scale = 1f
                                offsetX = 0f
                                offsetY = 0f
                                rotation = 0
                            }
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Text("रीसेट", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = SanatanBrown)
                    }
                    Spacer(modifier = Modifier.width(2.dp))
                    GlossySaffronButton(
                        text = "✓ सेव करें (WebP)",
                        onClick = {
                            val normX = if (frameWidthPx > 0f) offsetX / frameWidthPx else 0f
                            val normY = if (frameWidthPx > 0f) offsetY / frameWidthPx else 0f
                            val result = ImageUtils.cropAndCompressToWebp(
                                source = sourceBitmap,
                                targetWidth = targetWidth,
                                aspectRatio = aspectRatio,
                                scale = scale,
                                offsetXNorm = normX,
                                offsetYNorm = normY,
                                rotationDeg = rotation
                            )
                            onConfirm(result)
                        },
                        modifier = Modifier.weight(1f),
                        height = 42.dp,
                        testTag = "crop_confirm_button"
                    )
                }
            }
        }
    }
}
