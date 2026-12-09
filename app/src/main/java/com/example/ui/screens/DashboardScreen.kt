package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.DashboardData
import com.example.data.SanatanApiClient
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.HeaderUserSummary
import com.example.data.SessionManager
import com.example.ui.components.PortalScaffoldChrome
import com.example.ui.components.SanatanToastOverlay
import com.example.ui.theme.Bhagwa
import com.example.ui.theme.DarkBhagwa
import com.example.ui.theme.EmeraldBadge
import com.example.ui.theme.ImperialGoldLine
import com.example.ui.theme.LalBan
import com.example.ui.theme.PortalCream
import com.example.ui.theme.SanatanAmberBright
import com.example.ui.theme.SanatanBrown
import com.example.ui.theme.SanatanBrownDark
import com.example.ui.theme.SanatanBrownLight
import com.example.ui.theme.SanatanCard
import com.example.ui.theme.SanatanCream
import com.example.ui.theme.SanatanDeepOrange
import com.example.ui.theme.SanatanGoldBorder
import com.example.ui.theme.SanatanPillBg
import com.example.ui.theme.SanatanSaffronText
import com.example.ui.theme.SanatanTerracotta
import com.example.ui.theme.SanatanVermilion
import com.example.ui.theme.WalletBorderWarm
import com.example.ui.theme.WalletCreamBg
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DashboardScreen(
    apiClient: SanatanApiClient,
    sessionManager: SessionManager,
    lang: String,
    onBackToHome: () -> Unit,
    onOpenInrWallet: () -> Unit,
    onOpenGranthalay: () -> Unit = {},
    onLoggedOut: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val isHi = lang == "hi"
    val headerUser by sessionManager.headerUserFlow.collectAsStateWithLifecycle(initialValue = HeaderUserSummary())

    var dashboard by remember { mutableStateOf(DashboardData()) }
    var isLoading by remember { mutableStateOf(true) }
    var loadError by remember { mutableStateOf("") }
    var showDrawer by remember { mutableStateOf(false) }
    var viewerImage by remember { mutableStateOf<Pair<String, String>?>(null) }
    var toastMessage by remember { mutableStateOf<String?>(null) }

    fun showToast(msg: String) {
        scope.launch {
            toastMessage = msg
            delay(2800)
            if (toastMessage == msg) toastMessage = null
        }
    }

    fun openExternal(url: String) {
        if (url.isBlank()) return
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        } catch (_: Exception) {
        }
    }

    fun shareText(text: String) {
        try {
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, text)
            }
            context.startActivity(Intent.createChooser(intent, "Share"))
        } catch (_: Exception) {
        }
    }

    fun loadDashboard() {
        isLoading = true
        loadError = ""
        scope.launch {
            val res = apiClient.fetchDashboardData()
            isLoading = false
            if (res.ok && res.data != null) {
                dashboard = res.data
            } else if (res.data?.isLoggedIn == false) {
                onLoggedOut()
            } else {
                loadError = res.message.ifBlank { "Unable to load profile" }
            }
        }
    }

    LaunchedEffect(Unit) {
        loadDashboard()
    }

    BackHandler(enabled = true) {
        when {
            viewerImage != null -> viewerImage = null
            showDrawer -> showDrawer = false
            else -> onBackToHome()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        PortalScaffoldChrome(
            headerUser = headerUser,
            lang = lang,
            isHomeActive = false,
            onHomeClick = onBackToHome,
            onOpenDashboard = { loadDashboard() },
            onOpenBooks = onOpenGranthalay
        ) {
            if (isLoading && dashboard.username.isBlank()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = Bhagwa)
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = if (isHi) "प्रोफ़ाइल लोड हो रही है..." else "Loading dashboard...",
                            color = SanatanTerracotta,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp
                        )
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(bottom = 16.dp)
                ) {
                    // 1. Cover Photo Stage + Floating Controls
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp)
                    ) {
                        AsyncImage(
                            model = dashboard.coverPhotoUrl,
                            contentDescription = "Cover Photo",
                            placeholder = painterResource(id = R.drawable.shri_sanatanam_icon_1796843192976),
                            error = painterResource(id = R.drawable.shri_sanatanam_icon_1796843192976),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .clickable {
                                    viewerImage = dashboard.coverPhotoUrl to (if (isHi) "कवर फोटो" else "Cover Photo")
                                }
                                .testTag("dashboard_cover_photo")
                        )

                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            Color.Black.copy(alpha = 0.42f),
                                            Color.Transparent,
                                            Color.Black.copy(alpha = 0.30f)
                                        )
                                    )
                                )
                        )

                        // Top Floating Icons
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.48f))
                                .border(1.dp, ImperialGoldLine.copy(alpha = 0.7f), CircleShape)
                                .clickable { showDrawer = true }
                                .testTag("dashboard_menu_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.Menu, contentDescription = "Menu", tint = Color.White)
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(Color.Black.copy(alpha = 0.48f))
                                    .border(1.dp, ImperialGoldLine.copy(alpha = 0.7f), CircleShape)
                                    .clickable { openExternal("${SanatanApiClient.BASE_URL}/sangam/") }
                                    .testTag("dashboard_search_button"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Filled.Search, contentDescription = "Search", tint = Color.White)
                            }
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(Color.Black.copy(alpha = 0.48f))
                                    .border(1.dp, ImperialGoldLine.copy(alpha = 0.7f), CircleShape)
                                    .clickable { openExternal("${SanatanApiClient.BASE_URL}/portal/edit.php") }
                                    .testTag("dashboard_top_edit_button"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Filled.Edit, contentDescription = "Edit Profile", tint = Color.White)
                            }
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(Color.Black.copy(alpha = 0.48f))
                                    .border(1.dp, ImperialGoldLine.copy(alpha = 0.7f), CircleShape)
                                    .clickable { loadDashboard() }
                                    .testTag("dashboard_refresh_button"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Filled.Refresh, contentDescription = "Refresh", tint = Color.White)
                            }
                        }
                    }
                }

                // 2. Overlapping Circular Avatar + Frame Overlay + Frame Ribbon
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .offset(y = (-52).dp)
                        .padding(horizontal = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier.size(116.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(106.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.sweepGradient(
                                        listOf(
                                            SanatanAmberBright,
                                            SanatanVermilion,
                                            LalBan,
                                            SanatanAmberBright
                                        )
                                    )
                                )
                                .padding(3.5.dp)
                                .clickable {
                                    viewerImage = dashboard.profilePhotoUrl to dashboard.displayName
                                }
                                .testTag("dashboard_avatar_photo")
                        ) {
                            AsyncImage(
                                model = dashboard.profilePhotoUrl,
                                contentDescription = dashboard.displayName,
                                placeholder = painterResource(id = R.drawable.shri_sanatanam_icon_1796843192976),
                                error = painterResource(id = R.drawable.shri_sanatanam_icon_1796843192976),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(CircleShape)
                                    .background(SanatanCard)
                            )
                        }

                        if (dashboard.profileFrameUrl.isNotBlank()) {
                            AsyncImage(
                                model = dashboard.profileFrameUrl,
                                contentDescription = null,
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }

                    if (dashboard.frameRibbon.isNotBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Brush.horizontalGradient(listOf(DarkBhagwa, LalBan)))
                                .padding(horizontal = 14.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = dashboard.frameRibbon,
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Name + Verified Badge
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = dashboard.displayName,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = SanatanBrownDark,
                            textAlign = TextAlign.Center
                        )
                        if (dashboard.isSamitiUser) {
                            Spacer(modifier = Modifier.width(6.dp))
                            if (dashboard.badgeIconUrl.isNotBlank()) {
                                AsyncImage(
                                    model = dashboard.badgeIconUrl,
                                    contentDescription = "Verified",
                                    modifier = Modifier.size(22.dp)
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Filled.Verified,
                                    contentDescription = "Verified",
                                    tint = EmeraldBadge,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }

                    if (dashboard.username.isNotBlank()) {
                        Text(
                            text = "@${dashboard.username}",
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = SanatanSaffronText
                        )
                    }

                    if (dashboard.membershipLabel.isNotBlank() || dashboard.padTitle.isNotBlank()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (dashboard.membershipLabel.isNotBlank()) {
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(SanatanPillBg)
                                        .border(1.dp, SanatanGoldBorder, CircleShape)
                                        .padding(horizontal = 12.dp, vertical = 5.dp)
                                ) {
                                    Text(
                                        text = "सदस्यता: ${dashboard.membershipLabel}",
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = SanatanTerracotta
                                    )
                                }
                            }
                            if (dashboard.padTitle.isNotBlank()) {
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(Color(0xFFFFEDE0))
                                        .border(1.dp, SanatanDeepOrange, CircleShape)
                                        .padding(horizontal = 12.dp, vertical = 5.dp)
                                ) {
                                    Text(
                                        text = "पद: ${dashboard.padTitle}",
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = DarkBhagwa
                                    )
                                }
                            }
                        }
                    }

                    if (dashboard.bio.isNotBlank()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = dashboard.bio,
                            fontSize = 13.sp,
                            color = SanatanBrown,
                            textAlign = TextAlign.Center,
                            lineHeight = 19.sp,
                            modifier = Modifier.padding(horizontal = 12.dp)
                        )
                    }

                    if (dashboard.locationText.isNotBlank()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(SanatanCard)
                                .border(1.dp, SanatanGoldBorder, CircleShape)
                                .padding(horizontal = 12.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.LocationOn,
                                contentDescription = null,
                                tint = SanatanDeepOrange,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = dashboard.locationText,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = SanatanBrown
                            )
                        }
                    }

                    if (loadError.isNotBlank()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(text = loadError, color = LalBan, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Edit Profile & Leaderboard Buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { openExternal("${SanatanApiClient.BASE_URL}/portal/edit.php") },
                            shape = RoundedCornerShape(12.dp),
                            border = androidx.compose.foundation.BorderStroke(1.2.dp, SanatanGoldBorder),
                            colors = ButtonDefaults.outlinedButtonColors(containerColor = SanatanCard),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("dashboard_edit_profile_button")
                        ) {
                            Icon(Icons.Filled.Edit, contentDescription = null, tint = SanatanTerracotta, modifier = Modifier.size(17.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isHi) "प्रोफ़ाइल बदलें" else "Edit Profile",
                                color = SanatanTerracotta,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }

                        Button(
                            onClick = { openExternal("${SanatanApiClient.BASE_URL}/portal/leaderboard.php") },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = DarkBhagwa),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("dashboard_leaderboard_button")
                        ) {
                            Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = Color.White, modifier = Modifier.size(17.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isHi) "लीडरबोर्ड" else "Leaderboard",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Organisation Card
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(SanatanCard)
                            .border(1.5.dp, SanatanGoldBorder, RoundedCornerShape(18.dp))
                            .clickable { openExternal(dashboard.orgLinkUrl) }
                            .padding(14.dp)
                            .testTag("dashboard_org_card"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AsyncImage(
                            model = dashboard.orgPhotoUrl,
                            contentDescription = dashboard.orgName,
                            placeholder = painterResource(id = R.drawable.shri_sanatanam_icon_1796843192976),
                            error = painterResource(id = R.drawable.shri_sanatanam_icon_1796843192976),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .border(1.dp, SanatanGoldBorder, CircleShape)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = dashboard.orgName,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 15.sp,
                                color = SanatanTerracotta
                            )
                            Text(
                                text = dashboard.orgTagline,
                                fontSize = 12.sp,
                                color = SanatanBrownLight,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = "Open Organisation",
                            tint = SanatanDeepOrange
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Wallets Section
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(22.dp))
                            .background(SanatanCard)
                            .border(1.5.dp, SanatanGoldBorder, RoundedCornerShape(22.dp))
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = if (isHi) "वॉलेट विवरण" else "Wallets Overview",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = SanatanTerracotta
                        )

                        // INR Wallet Tile
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(WalletCreamBg)
                                .border(1.5.dp, WalletBorderWarm, RoundedCornerShape(16.dp))
                                .clickable(onClick = onOpenInrWallet)
                                .padding(14.dp)
                                .testTag("dashboard_inr_wallet_card"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(Brush.linearGradient(listOf(LalBan, DarkBhagwa))),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Filled.AccountBalanceWallet, contentDescription = null, tint = Color.White)
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = if (isHi) "INR वॉलेट" else "INR Wallet",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = SanatanBrownLight
                                    )
                                    Text(
                                        text = dashboard.inrBalanceDisplay,
                                        fontSize = 19.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = LalBan
                                    )
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(DarkBhagwa)
                                    .padding(horizontal = 14.dp, vertical = 7.dp)
                            ) {
                                Text("View →", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        // Pratishtha Points Wallet Tile
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(SanatanCream)
                                .border(1.dp, SanatanGoldBorder, RoundedCornerShape(16.dp))
                                .clickable { openExternal("${SanatanApiClient.BASE_URL}/portal/pp-wallet.php") }
                                .padding(14.dp)
                                .testTag("dashboard_pp_wallet_card"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(Brush.linearGradient(listOf(SanatanAmberBright, Bhagwa))),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Filled.Stars, contentDescription = null, tint = Color.White)
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = if (isHi) "प्रतिष्ठा पॉइंट वॉलेट" else "Pratishtha Points Wallet",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = SanatanBrownLight
                                    )
                                    Text(
                                        text = dashboard.ppBalanceDisplay,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = SanatanTerracotta
                                    )
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(SanatanCard)
                                    .border(1.dp, SanatanGoldBorder, CircleShape)
                                    .padding(horizontal = 14.dp, vertical = 7.dp)
                            ) {
                                Text("View →", color = SanatanTerracotta, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Referral Section (QR + Download Card PNG + Share Card PNG)
                    DashboardReferralCardSection(
                        dashboard = dashboard,
                        isHi = isHi,
                        onToast = ::showToast,
                        onShareInviteText = ::shareText
                    )
                }
            }
        }
        }

        // Side Drawer Backdrop + Panel
        AnimatedVisibility(
            visible = showDrawer,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.52f))
                    .clickable { showDrawer = false }
            )
        }

        AnimatedVisibility(
            visible = showDrawer,
            enter = slideInHorizontally { -it },
            exit = slideOutHorizontally { -it }
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(0.78f)
            ) {
                DashboardSideDrawerContent(
                    dashboard = dashboard,
                    onClose = { showDrawer = false },
                    onGoHome = onBackToHome,
                    onOpenWallet = onOpenInrWallet,
                    onOpenGranthalay = onOpenGranthalay,
                    onOpenUrl = ::openExternal,
                    onShareProfile = { url -> shareText(url) },
                    onLogout = {
                        scope.launch {
                            apiClient.logout()
                            onLoggedOut()
                        }
                    }
                )
            }
        }

        viewerImage?.let { (url, title) ->
            FullImageViewerDialog(
                imageUrl = url,
                title = title,
                onDismiss = { viewerImage = null }
            )
        }

        SanatanToastOverlay(
            message = toastMessage,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}
