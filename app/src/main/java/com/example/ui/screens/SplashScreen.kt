package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.SanatanApiClient
import com.example.ui.components.SacredSunburstBackground
import com.example.ui.theme.CinzelFontFamily
import com.example.ui.theme.SanatanAmberBright
import com.example.ui.theme.SanatanBrown
import com.example.ui.theme.SanatanDeepOrange
import com.example.ui.theme.SanatanGoldBorder
import com.example.ui.theme.SanatanIvory
import com.example.ui.theme.SanatanPillBg
import com.example.ui.theme.SanatanSaffronText
import com.example.ui.theme.SanatanTerracotta
import com.example.ui.theme.SanatanVermilion
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    isCheckingSession: Boolean,
    onFinished: () -> Unit
) {
    val scale = remember { Animatable(0.75f) }
    val alpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        scale.animateTo(1f, animationSpec = tween(700, easing = FastOutSlowInEasing))
    }
    LaunchedEffect(Unit) {
        alpha.animateTo(1f, animationSpec = tween(700))
        delay(1400)
        onFinished()
    }

    SacredSunburstBackground(rayOriginYFraction = 0.42f) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .padding(24.dp)
                .alpha(alpha.value),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .scale(scale.value)
                    .size(136.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.verticalGradient(listOf(SanatanAmberBright, SanatanVermilion, SanatanDeepOrange))
                    )
                    .padding(4.dp)
            ) {
                AsyncImage(
                    model = SanatanApiClient.LOGO_SANATANAM_CIRCLE,
                    contentDescription = "Shri Sanatanam Logo",
                    placeholder = painterResource(id = R.drawable.shri_sanatanam_icon_1796843192976),
                    error = painterResource(id = R.drawable.shri_sanatanam_icon_1796843192976),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                        .background(SanatanIvory)
                )
            }

            Spacer(modifier = Modifier.height(22.dp))

            Text(
                text = "SHRI SANATANAM",
                fontFamily = CinzelFontFamily,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = SanatanTerracotta,
                letterSpacing = 1.5.sp,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "SANATAN SEVA SAMITI",
                fontSize = 14.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 2.sp,
                color = SanatanDeepOrange,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(14.dp))

            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(SanatanPillBg)
                    .border(1.dp, SanatanGoldBorder, CircleShape)
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "धर्म • संस्कृति • संस्कार • समाजसेवा",
                    color = SanatanSaffronText,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(34.dp))
            CircularProgressIndicator(
                modifier = Modifier.size(28.dp),
                color = SanatanVermilion,
                strokeWidth = 3.dp
            )
            if (isCheckingSession) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "सनातन का शाश्वत मार्ग",
                    color = SanatanBrown,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}
