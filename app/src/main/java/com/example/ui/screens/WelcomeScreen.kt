package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.SanatanApiClient
import com.example.ui.components.GlossySaffronButton
import com.example.ui.components.SacredSunburstBackground
import com.example.ui.theme.CinzelFontFamily
import com.example.ui.theme.SanatanAmberBright
import com.example.ui.theme.SanatanBrown
import com.example.ui.theme.SanatanBrownLight
import com.example.ui.theme.SanatanCard
import com.example.ui.theme.SanatanDeepOrange
import com.example.ui.theme.SanatanGoldBorder
import com.example.ui.theme.SanatanIvory
import com.example.ui.theme.SanatanPillBg
import com.example.ui.theme.SanatanSaffronText
import com.example.ui.theme.SanatanTerracotta
import com.example.ui.theme.SanatanVermilion
import kotlinx.coroutines.launch

private data class WelcomeStepInfo(
    val stepNumber: Int,
    val titleHi: String,
    val titleEn: String,
    val subtitleHi: String,
    val subtitleEn: String,
    val badgeHi: String,
    val badgeEn: String,
    val icon: ImageVector
)

private val welcomeSteps = listOf(
    WelcomeStepInfo(
        stepNumber = 1,
        titleHi = "श्री सनातनम् में आपका स्वागत है",
        titleEn = "Welcome to Shri Sanatanam",
        subtitleHi = "सनातन संस्कृति, शाश्वत ज्ञान, संस्कार और आध्यात्मिक संवाद का पावन डिजिटल संगम।",
        subtitleEn = "The sacred digital confluence of Sanatan culture, timeless wisdom, values, and spiritual dialogue.",
        badgeHi = "चरण 1 / 4 • शाश्वत पथ",
        badgeEn = "Step 1 / 4 • Eternal Path",
        icon = Icons.Filled.AutoAwesome
    ),
    WelcomeStepInfo(
        stepNumber = 2,
        titleHi = "सनातन सेवा समिति",
        titleEn = "Sanatan Seva Samiti",
        subtitleHi = "निःस्वार्थ समाज सेवा, जनकल्याणकारी अभियान और संगठित स्वयंसेवा के माध्यम से समाज के उत्थान में सहभागी बनें।",
        subtitleEn = "Join selfless community service, social welfare drives, and organized volunteer impact across society.",
        badgeHi = "चरण 2 / 4 • सेवा एवं कल्याण",
        badgeEn = "Step 2 / 4 • Seva & Welfare",
        icon = Icons.Filled.VolunteerActivism
    ),
    WelcomeStepInfo(
        stepNumber = 3,
        titleHi = "संगम और संवाद नेटवर्क",
        titleEn = "Sangam & Samvad Network",
        subtitleHi = "समान विचारधारा वाले सदस्यों से जुड़ें, अपना डिजिटल परिचय पत्र प्राप्त करें और ग्रंथालय, ज्योतिष व वास्तु का लाभ लें।",
        subtitleEn = "Connect with fellow members, access your official ID card, library, astrology, and Vastu services.",
        badgeHi = "चरण 3 / 4 • समुदाय एवं ज्ञान",
        badgeEn = "Step 3 / 4 • Community & Wisdom",
        icon = Icons.Filled.Groups
    ),
    WelcomeStepInfo(
        stepNumber = 4,
        titleHi = "एक खाता • संपूर्ण पोर्टल",
        titleEn = "One Account • Complete Portal",
        subtitleHi = "सदस्य प्रवेश पोर्टल के माध्यम से लॉगिन करें या नया पंजीकरण कर श्री सनातनम् एवं समिति से तुरंत जुड़ें।",
        subtitleEn = "Sign in through the unified member portal or register a new account to begin your journey.",
        badgeHi = "चरण 4 / 4 • प्रवेश द्वार",
        badgeEn = "Step 4 / 4 • Portal Gateway",
        icon = Icons.Filled.AccountBalance
    )
)

@Composable
fun WelcomeScreen(
    lang: String,
    onToggleLang: () -> Unit,
    onFinishToLogin: () -> Unit
) {
    val pagerState = rememberPagerState(pageCount = { welcomeSteps.size })
    val scope = rememberCoroutineScope()
    val isHi = lang == "hi"

    SacredSunburstBackground(rayOriginYFraction = 0.24f) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top bar: Skip + Language switcher
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(SanatanCard)
                        .border(1.dp, SanatanGoldBorder, CircleShape)
                        .clickable(onClick = onToggleLang)
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                        .testTag("welcome_lang_toggle")
                ) {
                    Text(
                        text = if (isHi) "हिंदी" else "English",
                        color = SanatanBrown,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(SanatanPillBg)
                        .border(1.dp, SanatanGoldBorder, CircleShape)
                        .clickable(onClick = onFinishToLogin)
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                        .testTag("welcome_skip_button")
                ) {
                    Text(
                        text = if (isHi) "छोड़ें (Skip)" else "Skip",
                        color = SanatanSaffronText,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Dual Crest Logos
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(SanatanCard.copy(alpha = 0.95f))
                        .border(1.5.dp, SanatanGoldBorder, CircleShape)
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(58.dp)
                            .clip(CircleShape)
                            .background(Brush.verticalGradient(listOf(SanatanAmberBright, SanatanDeepOrange)))
                            .padding(2.dp)
                    ) {
                        AsyncImage(
                            model = SanatanApiClient.LOGO_SAMITI,
                            contentDescription = "Sanatan Seva Samiti",
                            placeholder = painterResource(id = R.drawable.shri_sanatanam_icon_1796843192976),
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                                .background(SanatanCard)
                                .padding(4.dp)
                        )
                    }
                    Text("✦", color = SanatanVermilion, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Box(
                        modifier = Modifier
                            .size(58.dp)
                            .clip(CircleShape)
                            .background(Brush.verticalGradient(listOf(SanatanAmberBright, SanatanDeepOrange)))
                            .padding(2.dp)
                    ) {
                        AsyncImage(
                            model = SanatanApiClient.LOGO_SANATANAM,
                            contentDescription = "Shri Sanatanam",
                            placeholder = painterResource(id = R.drawable.shri_sanatanam_icon_1796843192976),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                                .background(SanatanCard)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "SHRI SANATANAM",
                    fontFamily = CinzelFontFamily,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = SanatanTerracotta
                )
            }

            // Pager for 4 Steps
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(vertical = 12.dp)
            ) { page ->
                val step = welcomeSteps[page]
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(26.dp))
                            .background(SanatanCard)
                            .border(1.5.dp, SanatanGoldBorder, RoundedCornerShape(26.dp))
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(SanatanPillBg)
                                .border(1.dp, SanatanGoldBorder, CircleShape)
                                .padding(horizontal = 14.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = if (isHi) step.badgeHi else step.badgeEn,
                                color = SanatanSaffronText,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        Box(
                            modifier = Modifier
                                .size(76.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(listOf(SanatanAmberBright, SanatanVermilion))
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = step.icon,
                                contentDescription = null,
                                tint = SanatanIvory,
                                modifier = Modifier.size(38.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        Text(
                            text = if (isHi) step.titleHi else step.titleEn,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = SanatanTerracotta,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = if (isHi) step.subtitleHi else step.subtitleEn,
                            fontSize = 14.sp,
                            color = SanatanBrownLight,
                            lineHeight = 22.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            // Indicators & Next/Start Button
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(welcomeSteps.size) { idx ->
                        val selected = pagerState.currentPage == idx
                        Box(
                            modifier = Modifier
                                .height(8.dp)
                                .width(if (selected) 28.dp else 8.dp)
                                .clip(CircleShape)
                                .background(
                                    if (selected) SanatanVermilion else SanatanGoldBorder
                                )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                val isLast = pagerState.currentPage == welcomeSteps.lastIndex
                GlossySaffronButton(
                    text = if (isLast) {
                        if (isHi) "प्रवेश पोर्टल पर जाएं ➔" else "Continue to Login ➔"
                    } else {
                        if (isHi) "अगला चरण →" else "Next Step →"
                    },
                    onClick = {
                        if (isLast) {
                            onFinishToLogin()
                        } else {
                            scope.launch {
                                pagerState.animateScrollToPage(pagerState.currentPage + 1)
                            }
                        }
                    },
                    testTag = "welcome_next_button"
                )
            }
        }
    }
}
