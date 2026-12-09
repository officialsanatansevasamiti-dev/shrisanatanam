package com.example.ui.screens

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.R
import com.example.data.DashboardData
import com.example.data.SanatanApiClient
import com.example.ui.theme.Bhagwa
import com.example.ui.theme.DarkBhagwa
import com.example.ui.theme.DebitRed
import com.example.ui.theme.ImperialGoldLine
import com.example.ui.theme.ImperialGoldText
import com.example.ui.theme.ImperialHeaderMid
import com.example.ui.theme.ImperialHeaderTop
import com.example.ui.theme.LalBan
import com.example.ui.theme.SanatanAmberBright
import com.example.ui.theme.SanatanBrown
import com.example.ui.theme.SanatanBrownLight
import com.example.ui.theme.SanatanCard
import com.example.ui.theme.SanatanCream
import com.example.ui.theme.SanatanDeepOrange
import com.example.ui.theme.SanatanGoldBorder
import com.example.ui.theme.SanatanIvory
import com.example.ui.theme.SanatanSaffronText
import com.example.ui.theme.SanatanTerracotta
import com.example.ui.theme.SinduriBright
import com.example.ui.theme.SinduriMain
import com.example.utils.ImageUtils
import com.example.utils.QrCodeUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun DashboardReferralCardSection(
    dashboard: DashboardData,
    isHi: Boolean,
    onToast: (String) -> Unit,
    onShareInviteText: (String) -> Unit
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val scope = rememberCoroutineScope()

    var qrBitmap by remember(dashboard.referralLink) { mutableStateOf<Bitmap?>(null) }
    var isWorking by remember { mutableStateOf(false) }

    LaunchedEffect(dashboard.referralLink) {
        qrBitmap = withContext(Dispatchers.Default) {
            val logoBmp = withContext(Dispatchers.IO) {
                ImageUtils.downloadBitmap(SanatanApiClient.LOGO_SANATANAM_CIRCLE)
                    ?: BitmapFactory.decodeResource(context.resources, R.drawable.shri_sanatanam_icon_1796843192976)
            }
            QrCodeUtils.generateStyledReferralQr(
                content = dashboard.referralLink,
                sizePx = 520,
                centerLogo = logoBmp
            )
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(SanatanCard)
            .border(1.5.dp, SanatanGoldBorder, RoundedCornerShape(22.dp))
            .padding(16.dp)
    ) {
        Text(
            text = if (isHi) "रेफ़रल कोड, लिंक व कार्ड" else "Referral Code, Link & Card",
            fontSize = 15.sp,
            fontWeight = FontWeight.ExtraBold,
            color = SanatanTerracotta
        )
        Spacer(modifier = Modifier.height(10.dp))

        // Copy Code Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(SanatanCream)
                .border(1.dp, SanatanGoldBorder, RoundedCornerShape(12.dp))
                .clickable {
                    clipboard.setText(AnnotatedString(dashboard.referralCode))
                    onToast(if (isHi) "रेफ़रल कोड कॉपी हो गया!" else "Referral code copied!")
                }
                .padding(horizontal = 12.dp, vertical = 10.dp)
                .testTag("copy_referral_code_button"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = if (isHi) "आपका रेफ़रल कोड" else "Your Referral Code",
                    fontSize = 10.5.sp,
                    color = SanatanBrownLight
                )
                Text(
                    text = dashboard.referralCode,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = SanatanDeepOrange
                )
            }
            Icon(
                imageVector = Icons.Filled.ContentCopy,
                contentDescription = "Copy Code",
                tint = SanatanSaffronText,
                modifier = Modifier.size(18.dp)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Copy Link Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(SanatanCream)
                .border(1.dp, SanatanGoldBorder, RoundedCornerShape(12.dp))
                .clickable {
                    clipboard.setText(AnnotatedString(dashboard.referralLink))
                    onToast(if (isHi) "रेफ़रल लिंक कॉपी हो गया!" else "Referral link copied!")
                }
                .padding(horizontal = 12.dp, vertical = 10.dp)
                .testTag("copy_referral_link_button"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isHi) "रेफ़रल आमंत्रण लिंक" else "Referral Invite Link",
                    fontSize = 10.5.sp,
                    color = SanatanBrownLight
                )
                Text(
                    text = dashboard.referralLink,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = SanatanBrown,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                imageVector = Icons.Filled.ContentCopy,
                contentDescription = "Copy Link",
                tint = SanatanSaffronText,
                modifier = Modifier.size(18.dp)
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Styled Referral Capture Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(SanatanIvory)
                .border(2.dp, SanatanDeepOrange, RoundedCornerShape(18.dp)),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.horizontalGradient(listOf(LalBan, SinduriMain, SinduriBright)))
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AsyncImage(
                    model = dashboard.profilePhotoUrl,
                    contentDescription = dashboard.displayName,
                    placeholder = painterResource(id = R.drawable.shri_sanatanam_icon_1796843192976),
                    error = painterResource(id = R.drawable.shri_sanatanam_icon_1796843192976),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .border(1.5.dp, Color(0xFFFFD54F), CircleShape)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = dashboard.displayName,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    val handle = if (dashboard.username.isNotBlank()) "@${dashboard.username}" else dashboard.referralCode
                    Text(
                        text = "$handle • ${dashboard.referralCode}",
                        color = Color(0xFFFFE0B2),
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "MY REFERRAL QR CARD",
                fontSize = 11.5.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.2.sp,
                color = LalBan
            )
            Spacer(modifier = Modifier.height(10.dp))

            Box(
                modifier = Modifier
                    .size(210.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.White)
                    .border(2.dp, SanatanAmberBright, RoundedCornerShape(16.dp))
                    .padding(10.dp),
                contentAlignment = Alignment.Center
            ) {
                val qr = qrBitmap
                if (qr != null) {
                    Image(
                        bitmap = qr.asImageBitmap(),
                        contentDescription = "Referral QR Code",
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    CircularProgressIndicator(color = Bhagwa, modifier = Modifier.size(30.dp))
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = if (isHi) "रेफ़रल से जुड़ने के लिए यह रंगीन QR स्कैन करें" else "Scan this colorful QR to join via referral",
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Bold,
                color = LalBan,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 12.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Card Action Buttons: Download Card PNG + Share Card PNG
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = {
                    val qr = qrBitmap ?: return@OutlinedButton
                    if (isWorking) return@OutlinedButton
                    isWorking = true
                    scope.launch {
                        val saved = withContext(Dispatchers.IO) {
                            val avatarBmp = ImageUtils.downloadBitmap(dashboard.profilePhotoUrl)
                            val logoBmp = ImageUtils.downloadBitmap(SanatanApiClient.LOGO_SANATANAM)
                                ?: BitmapFactory.decodeResource(context.resources, R.drawable.shri_sanatanam_icon_1796843192976)
                            val card = ImageUtils.renderReferralCardBitmap(dashboard, qr, avatarBmp, logoBmp)
                            ImageUtils.saveBitmapToGallery(context, card, "referral_card_${dashboard.referralCode}")
                        }
                        isWorking = false
                        onToast(
                            if (saved) {
                                if (isHi) "रेफ़रल कार्ड गैलरी में सहेजा गया!" else "Referral card saved!"
                            } else {
                                if (isHi) "कार्ड सहेजने में समस्या हुई" else "Could not save card"
                            }
                        )
                    }
                },
                shape = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(1.2.dp, DarkBhagwa),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("download_referral_card_button")
            ) {
                Icon(Icons.Filled.Download, contentDescription = null, tint = DarkBhagwa, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (isHi) "डाउनलोड कार्ड" else "Download",
                    color = DarkBhagwa,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.5.sp
                )
            }

            Button(
                onClick = {
                    val qr = qrBitmap ?: return@Button
                    if (isWorking) return@Button
                    isWorking = true
                    scope.launch {
                        withContext(Dispatchers.IO) {
                            val avatarBmp = ImageUtils.downloadBitmap(dashboard.profilePhotoUrl)
                            val logoBmp = ImageUtils.downloadBitmap(SanatanApiClient.LOGO_SANATANAM)
                                ?: BitmapFactory.decodeResource(context.resources, R.drawable.shri_sanatanam_icon_1796843192976)
                            val card = ImageUtils.renderReferralCardBitmap(dashboard, qr, avatarBmp, logoBmp)
                            ImageUtils.shareBitmap(
                                context,
                                card,
                                "referral_card_${dashboard.referralCode}",
                                "Shri Sanatanam पर जुड़ें!\nमेरा रेफ़रल कोड: ${dashboard.referralCode}\nलिंक: ${dashboard.referralLink}"
                            )
                        }
                        isWorking = false
                    }
                },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = DarkBhagwa),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("share_referral_card_button")
            ) {
                Icon(Icons.Filled.Share, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (isHi) "कार्ड शेयर" else "Share Card",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.5.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = {
                onShareInviteText(
                    "🙏 श्री सनातनम् एवं सनातन सेवा समिति से जुड़ें!\n" +
                        "रेफ़रल कोड: ${dashboard.referralCode}\n" +
                        "पंजीकरण लिंक: ${dashboard.referralLink}"
                )
            },
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Bhagwa),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("share_referral_invite_button")
        ) {
            Icon(Icons.Filled.Share, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (isHi) "रेफ़रल आमंत्रण शेयर करें" else "Share Referral Invite",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp
            )
        }
    }
}

@Composable
fun DashboardSideDrawerContent(
    dashboard: DashboardData,
    onClose: () -> Unit,
    onGoHome: () -> Unit,
    onOpenWallet: () -> Unit,
    onOpenGranthalay: () -> Unit = {},
    onOpenUrl: (String) -> Unit,
    onShareProfile: (String) -> Unit,
    onLogout: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SanatanCard)
            .navigationBarsPadding()
    ) {
        // Drawer Maroon Header
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(ImperialHeaderTop, ImperialHeaderMid)))
                .statusBarsPadding()
                .padding(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                AsyncImage(
                    model = dashboard.profilePhotoUrl,
                    contentDescription = dashboard.displayName,
                    placeholder = painterResource(id = R.drawable.shri_sanatanam_icon_1796843192976),
                    error = painterResource(id = R.drawable.shri_sanatanam_icon_1796843192976),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .border(2.dp, ImperialGoldLine, CircleShape)
                )
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.14f))
                        .clickable(onClick = onClose),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.Close, contentDescription = "Close Drawer", tint = Color.White)
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = dashboard.displayName,
                color = Color.White,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (dashboard.username.isNotBlank()) {
                Text(
                    text = "@${dashboard.username}",
                    color = ImperialGoldText,
                    fontSize = 12.5.sp
                )
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(vertical = 8.dp)
        ) {
            DrawerActionRow(Icons.Filled.Home, "Home") { onClose(); onGoHome() }
            DrawerActionRow(Icons.Filled.AccountBalanceWallet, "Wallet (INR)") { onClose(); onOpenWallet() }
            DrawerActionRow(Icons.AutoMirrored.Filled.MenuBook, "ग्रंथालय") { onClose(); onOpenGranthalay() }
            DrawerActionRow(Icons.Filled.Groups, "संगम") { onClose(); onOpenUrl("${SanatanApiClient.BASE_URL}/sangam/") }
            DrawerActionRow(Icons.Filled.PlayCircle, "दृश्यम") { onClose(); onOpenUrl("${SanatanApiClient.BASE_URL}/drishyam/") }

            HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp), color = SanatanGoldBorder)

            DrawerActionRow(Icons.Filled.Person, "View Profile") { onClose(); onOpenUrl(dashboard.profileUrl) }
            DrawerActionRow(Icons.Filled.Share, "Share Profile") { onClose(); onShareProfile(dashboard.shareProfileUrl) }
            DrawerActionRow(Icons.Filled.Badge, "Apna ID Card dekhe") { onClose(); onOpenUrl(dashboard.idCardUrl) }
            DrawerActionRow(Icons.Filled.History, "Apni Daan History") {
                onClose()
                onOpenUrl("${SanatanApiClient.BASE_URL}/portal/donation-history.php")
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp), color = SanatanGoldBorder)

            DrawerActionRow(
                icon = Icons.AutoMirrored.Filled.Logout,
                label = "Logout",
                tint = DebitRed,
                onClick = {
                    onClose()
                    onLogout()
                }
            )
        }
    }
}

@Composable
private fun DrawerActionRow(
    icon: ImageVector,
    label: String,
    tint: Color = SanatanTerracotta,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(21.dp))
        Text(text = label, color = tint, fontSize = 14.5.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun FullImageViewerDialog(
    imageUrl: String,
    title: String,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.92f))
                .clickable(onClick = onDismiss)
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .align(Alignment.TopCenter),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.18f))
                        .clickable(onClick = onDismiss),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.Close, contentDescription = "Close", tint = Color.White)
                }
            }

            AsyncImage(
                model = imageUrl,
                contentDescription = title,
                placeholder = painterResource(id = R.drawable.shri_sanatanam_icon_1796843192976),
                error = painterResource(id = R.drawable.shri_sanatanam_icon_1796843192976),
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.Center)
            )
        }
    }
}
