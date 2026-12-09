package com.example.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Villa
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.HeaderUserSummary
import com.example.data.SanatanApiClient
import com.example.ui.theme.CinzelFontFamily
import com.example.ui.theme.ImperialGoldLine
import com.example.ui.theme.ImperialGoldSoft
import com.example.ui.theme.ImperialGoldText
import com.example.ui.theme.ImperialHeaderMid
import com.example.ui.theme.ImperialHeaderTop
import com.example.ui.theme.ImperialNavDeep
import com.example.ui.theme.ImperialNavRed
import com.example.ui.theme.PortalCream
import com.example.ui.theme.SanatanAmberBright
import com.example.ui.theme.SanatanBrown
import com.example.ui.theme.SanatanCard
import com.example.ui.theme.SanatanDeepOrange
import com.example.ui.theme.SanatanGoldBorder
import com.example.ui.theme.SanatanTerracotta
import com.example.ui.theme.SanatanVermilion

private data class ServiceMenuItem(
    val title: String,
    val subtitle: String,
    val url: String,
    val icon: ImageVector
)

@Composable
fun PortalScaffoldChrome(
    headerUser: HeaderUserSummary,
    lang: String,
    isHomeActive: Boolean,
    onHomeClick: () -> Unit,
    onOpenDashboard: () -> Unit,
    onOpenBooks: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val context = LocalContext.current
    var showServicesMenu by remember { mutableStateOf(false) }

    fun openExternal(url: String) {
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        } catch (_: Exception) {
        }
    }

    val services = remember(lang) {
        listOf(
            ServiceMenuItem(
                title = "Mart",
                subtitle = if (lang == "hi") "स्वदेशी एवं पूजा सामग्री" else "Sacred Store",
                url = "${SanatanApiClient.BASE_URL}/mart/",
                icon = Icons.Filled.ShoppingBag
            ),
            ServiceMenuItem(
                title = "Books",
                subtitle = if (lang == "hi") "ग्रंथालय एवं साहित्य" else "Grantha Library",
                url = "${SanatanApiClient.BASE_URL}/books/",
                icon = Icons.AutoMirrored.Filled.MenuBook
            ),
            ServiceMenuItem(
                title = "Astrology",
                subtitle = if (lang == "hi") "ज्योतिष एवं पंचांग" else "Vedic Jyotish",
                url = "${SanatanApiClient.BASE_URL}/astrology/",
                icon = Icons.Filled.AutoAwesome
            ),
            ServiceMenuItem(
                title = "Vastu",
                subtitle = if (lang == "hi") "वास्तु मार्गदर्शन" else "Vastu Shastra",
                url = "${SanatanApiClient.BASE_URL}/vastu/",
                icon = Icons.Filled.Villa
            )
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PortalCream)
    ) {
        // 1. Imperial Dharma Top Header (h.php)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(ImperialHeaderTop, ImperialHeaderMid, Color(0xFFA83B08))
                    )
                )
                .statusBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f, fill = false)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(SanatanCard)
                            .border(1.5.dp, ImperialGoldLine, CircleShape)
                            .padding(2.dp)
                    ) {
                        AsyncImage(
                            model = SanatanApiClient.LOGO_SANATANAM_CIRCLE,
                            contentDescription = "Shri Sanatanam",
                            placeholder = painterResource(id = R.drawable.shri_sanatanam_icon_1796843192976),
                            error = painterResource(id = R.drawable.shri_sanatanam_icon_1796843192976),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                        )
                    }

                    Column {
                        Text(
                            text = "SHRI SANATANAM",
                            fontFamily = CinzelFontFamily,
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = ImperialGoldText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "सनातन का शाश्वत मार्ग",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = ImperialGoldSoft,
                            maxLines = 1
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.25f))
                            .border(1.dp, ImperialGoldLine.copy(alpha = 0.7f), CircleShape)
                            .clickable { openExternal("${SanatanApiClient.BASE_URL}/portal/notifications.php") }
                            .testTag("header_notifications_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Notifications,
                            contentDescription = "Notifications",
                            tint = ImperialGoldText,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Row(
                        modifier = Modifier
                            .widthIn(max = 152.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.30f))
                            .border(1.2.dp, ImperialGoldLine, CircleShape)
                            .clickable(onClick = onOpenDashboard)
                            .padding(start = 4.dp, end = 10.dp, top = 4.dp, bottom = 4.dp)
                            .testTag("header_profile_pill"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        AsyncImage(
                            model = headerUser.photoUrl,
                            contentDescription = "User Profile",
                            placeholder = painterResource(id = R.drawable.shri_sanatanam_icon_1796843192976),
                            error = painterResource(id = R.drawable.shri_sanatanam_icon_1796843192976),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .border(1.dp, ImperialGoldText, CircleShape)
                        )
                        Column {
                            Text(
                                text = headerUser.displayName,
                                color = Color.White,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = headerUser.caption,
                                color = ImperialGoldSoft,
                                fontSize = 9.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.5.dp)
                    .background(ImperialGoldLine)
            )
        }

        // 2. Center Body + Services Menu Overlay
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .background(PortalCream)
        ) {
            content()

            if (showServicesMenu) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clickable { showServicesMenu = false }
                )
            }

            androidx.compose.animation.AnimatedVisibility(
                visible = showServicesMenu,
                enter = fadeIn() + slideInVertically { it / 2 },
                exit = fadeOut() + slideOutVertically { it / 2 },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(SanatanCard)
                        .border(1.5.dp, ImperialGoldLine, RoundedCornerShape(22.dp))
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "SHRI SANATANAM SERVICES",
                            fontFamily = CinzelFontFamily,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = SanatanTerracotta
                        )
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(PortalCream)
                                .clickable { showServicesMenu = false },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "Close Menu",
                                tint = SanatanBrown,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    for (row in services.chunked(2)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            row.forEach { svc ->
                                Row(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(PortalCream)
                                        .border(1.dp, SanatanGoldBorder, RoundedCornerShape(14.dp))
                                        .clickable {
                                            showServicesMenu = false
                                            if (svc.title == "Books" && onOpenBooks != null) {
                                                onOpenBooks()
                                            } else {
                                                openExternal(svc.url)
                                            }
                                        }
                                        .padding(12.dp)
                                        .testTag("service_item_${svc.title.lowercase()}"),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(CircleShape)
                                            .background(SanatanDeepOrange.copy(alpha = 0.14f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = svc.icon,
                                            contentDescription = svc.title,
                                            tint = SanatanDeepOrange,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    Column {
                                        Text(
                                            text = svc.title,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.5.sp,
                                            color = SanatanTerracotta
                                        )
                                        Text(
                                            text = svc.subtitle,
                                            fontSize = 10.5.sp,
                                            color = SanatanBrown,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 3. Imperial Bottom Navigation Bar (f.php)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(listOf(ImperialNavRed, ImperialNavDeep))
                )
                .navigationBarsPadding()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.5.dp)
                    .background(ImperialGoldSoft)
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(66.dp)
                    .padding(horizontal = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                ImperialNavTab(
                    icon = Icons.Filled.Home,
                    label = "Home",
                    active = isHomeActive && !showServicesMenu,
                    onClick = {
                        showServicesMenu = false
                        onHomeClick()
                    },
                    testTag = "nav_home"
                )
                ImperialNavTab(
                    icon = Icons.Filled.Groups,
                    label = "Sangam",
                    active = false,
                    onClick = {
                        showServicesMenu = false
                        openExternal("${SanatanApiClient.BASE_URL}/sangam/")
                    },
                    testTag = "nav_sangam"
                )

                // Elevated Center Samiti Medallion
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .offset(y = (-12).dp)
                        .clickable {
                            showServicesMenu = false
                            openExternal("${SanatanApiClient.BASE_URL}/sanatansevasamiti/")
                        }
                        .padding(horizontal = 6.dp)
                        .testTag("nav_samiti")
                ) {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(listOf(SanatanAmberBright, SanatanVermilion))
                            )
                            .border(2.dp, ImperialGoldLine, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AccountBalance,
                            contentDescription = "समिति",
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "समिति",
                        color = ImperialGoldText,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                ImperialNavTab(
                    icon = Icons.Filled.Forum,
                    label = "Samvad",
                    active = false,
                    onClick = {
                        showServicesMenu = false
                        openExternal("${SanatanApiClient.BASE_URL}/samvad/")
                    },
                    testTag = "nav_samvad"
                )
                ImperialNavTab(
                    icon = Icons.Filled.GridView,
                    label = "Menu",
                    active = showServicesMenu,
                    onClick = { showServicesMenu = !showServicesMenu },
                    testTag = "nav_menu"
                )
            }
        }
    }
}

@Composable
private fun ImperialNavTab(
    icon: ImageVector,
    label: String,
    active: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp)
            .testTag(testTag)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (active) ImperialGoldText else ImperialGoldSoft.copy(alpha = 0.78f),
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            color = if (active) ImperialGoldText else ImperialGoldSoft.copy(alpha = 0.78f),
            fontSize = 10.5.sp,
            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
        )
    }
}
