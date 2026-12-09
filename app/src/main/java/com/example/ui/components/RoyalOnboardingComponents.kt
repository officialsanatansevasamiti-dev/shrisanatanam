package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.theme.BhagwaDeep
import com.example.ui.theme.CardGoldBorder
import com.example.ui.theme.PureIvory
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.SanatanCream
import com.example.ui.theme.SanatanCreamDeep
import com.example.ui.theme.SindoorVermilion
import com.example.ui.theme.SindooriTitleInk
import com.example.ui.theme.SunGold
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun LightRoyalBackground(
    modifier: Modifier = Modifier,
    raysCenterYFraction: Float = 0.24f,
    raysRotationDurationMs: Int = 38_000,
    content: @Composable BoxScope.() -> Unit
) {
    val transition = rememberInfiniteTransition(label = "royal_rays_spin")
    val rotationDeg by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = raysRotationDurationMs, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rays_angle"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(PureIvory, SanatanCream, SanatanCreamDeep)
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width * 0.5f
            val cy = size.height * raysCenterYFraction
            val radius = maxOf(size.width, size.height) * 1.45f
            val rayCount = 24
            val step = (2.0 * PI) / rayCount
            val rotRad = Math.toRadians(rotationDeg.toDouble())

            for (i in 0 until rayCount) {
                if (i % 2 == 0) {
                    val startA = i * step + rotRad
                    val endA = startA + step * 0.44
                    val path = Path().apply {
                        moveTo(cx, cy)
                        lineTo(cx + (radius * cos(startA)).toFloat(), cy + (radius * sin(startA)).toFloat())
                        lineTo(cx + (radius * cos(endA)).toFloat(), cy + (radius * sin(endA)).toFloat())
                        close()
                    }
                    drawPath(path, color = SunGold.copy(alpha = 0.085f))
                }
            }
        }
        content()
    }
}

@Composable
fun VipCircleImageFrame(
    imageUrl: String,
    contentDescription: String,
    size: Dp,
    @DrawableRes fallbackRes: Int = R.drawable.shri_sanatanam_icon_1796843192976,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(size)
            .shadow(elevation = 10.dp, shape = CircleShape, ambientColor = RoyalGold, spotColor = BhagwaDeep)
            .clip(CircleShape)
            .background(
                Brush.sweepGradient(
                    colors = listOf(RoyalGold, SunGold, BhagwaDeep, SindoorVermilion, RoyalGold)
                )
            )
            .padding(3.5.dp)
            .clip(CircleShape)
            .background(PureIvory)
            .padding(2.5.dp)
    ) {
        RemoteCircleImage(
            url = imageUrl,
            contentDescription = contentDescription,
            fallbackRes = fallbackRes,
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
        )
    }
}

@Composable
fun RemoteCircleImage(
    url: String,
    contentDescription: String,
    @DrawableRes fallbackRes: Int = R.drawable.shri_sanatanam_icon_1796843192976,
    modifier: Modifier = Modifier
) {
    if (url.isBlank()) {
        Image(
            painter = painterResource(id = fallbackRes),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
    } else {
        AsyncImage(
            model = url,
            contentDescription = contentDescription,
            placeholder = painterResource(id = fallbackRes),
            error = painterResource(id = fallbackRes),
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
    }
}

@Composable
fun RoyalDiamondDivider(
    width: Dp = 144.dp,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.width(width),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .height(1.2.dp)
                .background(
                    Brush.horizontalGradient(listOf(Color.Transparent, RoyalGold, BhagwaDeep))
                )
        )
        Text(
            text = " ◆ ",
            color = BhagwaDeep,
            fontSize = 11.sp
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .height(1.2.dp)
                .background(
                    Brush.horizontalGradient(listOf(BhagwaDeep, RoyalGold, Color.Transparent))
                )
        )
    }
}

@Composable
fun SindooriRoyalHeading(
    text: String,
    style: TextStyle,
    modifier: Modifier = Modifier
) {
    Text(
        text = text,
        style = style.copy(
            brush = Brush.linearGradient(
                colors = listOf(SindooriTitleInk, BhagwaDeep, SindoorVermilion)
            )
        ),
        textAlign = TextAlign.Center,
        modifier = modifier
    )
}
