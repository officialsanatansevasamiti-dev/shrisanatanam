package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.SanatanAmberBright
import com.example.ui.theme.SanatanBrown
import com.example.ui.theme.SanatanBrownDark
import com.example.ui.theme.SanatanCard
import com.example.ui.theme.SanatanCream
import com.example.ui.theme.SanatanCreamDeep
import com.example.ui.theme.SanatanDeepOrange
import com.example.ui.theme.SanatanGoldBorder
import com.example.ui.theme.SanatanIvory
import com.example.ui.theme.SanatanSaffronText
import com.example.ui.theme.SanatanVermilion
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun SacredSunburstBackground(
    modifier: Modifier = Modifier,
    rayOriginYFraction: Float = 0.21f,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(SanatanIvory, SanatanCream, SanatanCreamDeep)
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width * 0.5f
            val cy = size.height * rayOriginYFraction
            val radius = maxOf(size.width, size.height) * 1.4f
            val rayCount = 24
            val stepAngle = (2.0 * PI) / rayCount

            for (i in 0 until rayCount) {
                if (i % 2 == 0) {
                    val startA = i * stepAngle
                    val endA = startA + stepAngle * 0.45
                    val path = Path().apply {
                        moveTo(cx, cy)
                        lineTo(cx + (radius * cos(startA)).toFloat(), cy + (radius * sin(startA)).toFloat())
                        lineTo(cx + (radius * cos(endA)).toFloat(), cy + (radius * sin(endA)).toFloat())
                        close()
                    }
                    drawPath(path, color = Color(0xFFF59E0B).copy(alpha = 0.08f))
                }
            }
        }
        content()
    }
}

@Composable
fun GlossySaffronButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    testTag: String = "saffron_button",
    height: Dp = 52.dp
) {
    val gradient = Brush.horizontalGradient(
        colors = listOf(SanatanDeepOrange, SanatanAmberBright, SanatanVermilion, SanatanDeepOrange)
    )
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(999.dp))
            .background(
                brush = gradient,
                alpha = if (enabled) 1f else 0.55f
            )
            .clickable(enabled = enabled, onClick = onClick)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = SanatanIvory,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun SanatanTopHeaderBar(
    showBack: Boolean,
    onBack: () -> Unit,
    currentStep: Int,
    totalSteps: Int,
    lang: String,
    onToggleLang: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        if (showBack) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(SanatanCard)
                    .border(1.dp, SanatanGoldBorder, CircleShape)
                    .clickable(onClick = onBack)
                    .testTag("top_back_button"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = SanatanSaffronText,
                    modifier = Modifier.size(20.dp)
                )
            }
        } else {
            Spacer(modifier = Modifier.size(42.dp))
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            for (i in 1..totalSteps) {
                val active = i == currentStep
                val done = i < currentStep
                Box(
                    modifier = Modifier
                        .height(if (active) 9.dp else 8.dp)
                        .width(if (active) 24.dp else 8.dp)
                        .clip(CircleShape)
                        .background(
                            when {
                                active -> Brush.horizontalGradient(listOf(Color(0xFFFF8C00), SanatanVermilion))
                                done -> Brush.horizontalGradient(listOf(Color(0xFFE67E22), Color(0xFFE67E22)))
                                else -> Brush.horizontalGradient(listOf(Color(0xFFE3C58E), Color(0xFFE3C58E)))
                            }
                        )
                )
            }
        }

        Box(
            modifier = Modifier
                .clip(CircleShape)
                .background(SanatanCard)
                .border(1.dp, SanatanGoldBorder, CircleShape)
                .clickable(onClick = onToggleLang)
                .padding(horizontal = 14.dp, vertical = 8.dp)
                .testTag("lang_toggle_pill")
        ) {
            Text(
                text = if (lang == "hi") "हिंदी" else "English",
                color = SanatanBrown,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun SanatanToastOverlay(
    message: String?,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = !message.isNullOrBlank(),
        enter = fadeIn() + slideInVertically { it / 2 },
        exit = fadeOut() + slideOutVertically { it / 2 },
        modifier = modifier
    ) {
        Row(
            modifier = Modifier
                .padding(bottom = 24.dp, start = 20.dp, end = 20.dp)
                .clip(CircleShape)
                .background(SanatanBrownDark)
                .border(1.dp, SanatanAmberBright, CircleShape)
                .padding(horizontal = 18.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(text = "✨", fontSize = 14.sp)
            Text(
                text = message.orEmpty(),
                color = SanatanIvory,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}
