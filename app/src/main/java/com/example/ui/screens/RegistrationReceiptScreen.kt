package com.example.ui.screens

import android.graphics.BitmapFactory
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.RegistrationReceiptData
import com.example.data.SanatanApiClient
import com.example.ui.components.SanatanToastOverlay
import com.example.ui.theme.CinzelFontFamily
import com.example.ui.theme.ReceiptBg
import com.example.ui.theme.ReceiptCard
import com.example.ui.theme.ReceiptFooterBg
import com.example.ui.theme.ReceiptGoldBorder
import com.example.ui.theme.ReceiptLabelGold
import com.example.ui.theme.ReceiptMaroonDark
import com.example.ui.theme.ReceiptMaroonMid
import com.example.ui.theme.ReceiptNoteBg
import com.example.ui.theme.ReceiptNoteBorder
import com.example.ui.theme.ReceiptNoteText
import com.example.ui.theme.ReceiptPortalGreen
import com.example.ui.theme.ReceiptTextGold
import com.example.ui.theme.ReceiptValueMaroon
import com.example.ui.theme.SanatanAmberBright
import com.example.ui.theme.SanatanDeepOrange
import com.example.utils.ImageUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun RegistrationReceiptScreen(
    apiClient: SanatanApiClient,
    receipt: RegistrationReceiptData,
    lang: String,
    onGoToPortal: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val isHi = lang == "hi"

    var isDownloading by remember { mutableStateOf(false) }
    var isSharing by remember { mutableStateOf(false) }
    var isEnteringPortal by remember { mutableStateOf(false) }
    var toastMessage by remember { mutableStateOf<String?>(null) }

    val decodedProfileBitmap = remember(receipt.profileLocalDataUrl) {
        if (receipt.profileLocalDataUrl.isNotBlank()) {
            ImageUtils.decodeDataUrlBitmap(receipt.profileLocalDataUrl)
        } else null
    }

    fun showToast(msg: String) {
        scope.launch {
            toastMessage = msg
            delay(2800)
            if (toastMessage == msg) toastMessage = null
        }
    }

    suspend fun buildReceiptBitmap() = withContext(Dispatchers.IO) {
        val profileBmp = decodedProfileBitmap
            ?: ImageUtils.downloadBitmap(receipt.profileImageUrl)
        val logoBmp = ImageUtils.downloadBitmap(SanatanApiClient.LOGO_SANATANAM)
            ?: BitmapFactory.decodeResource(context.resources, R.drawable.shri_sanatanam_icon_1796843192976)
        ImageUtils.renderRegistrationReceiptBitmap(receipt, profileBmp, logoBmp)
    }

    BackHandler(enabled = true) {
        // Prevent accidental back into completed registration submission; guide user to Portal
        if (!isEnteringPortal) {
            scope.launch {
                isEnteringPortal = true
                if (receipt.password.isNotBlank()) {
                    apiClient.login(
                        identifier = receipt.username.ifBlank { receipt.email },
                        password = receipt.password,
                        remember = true
                    )
                }
                isEnteringPortal = false
                onGoToPortal()
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ReceiptBg)
            .systemBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Receipt Card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(ReceiptCard)
                    .border(2.dp, ReceiptGoldBorder, RoundedCornerShape(22.dp)),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Top Maroon Header
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(listOf(ReceiptMaroonDark, ReceiptMaroonMid))
                        )
                        .padding(horizontal = 18.dp, vertical = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(ReceiptCard)
                            .border(2.dp, ReceiptTextGold, CircleShape)
                            .padding(3.dp)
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
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "SHRI SANATANAM",
                        fontFamily = CinzelFontFamily,
                        fontSize = 21.sp,
                        fontWeight = FontWeight.Bold,
                        color = ReceiptTextGold,
                        letterSpacing = 1.4.sp
                    )
                    Text(
                        text = "A DIVINE COMMUNITY",
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = ReceiptTextGold.copy(alpha = 0.88f),
                        letterSpacing = 2.sp
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.14f))
                            .border(1.dp, ReceiptTextGold.copy(alpha = 0.7f), CircleShape)
                            .padding(horizontal = 16.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = "USER REGISTRATION RECEIPT",
                            color = Color.White,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.8.sp
                        )
                    }
                }

                // Gold divider strip
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp)
                        .background(ReceiptGoldBorder)
                )

                // Body
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Profile Avatar
                    Box(
                        modifier = Modifier
                            .size(96.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFF1E5C9))
                            .border(3.dp, ReceiptGoldBorder, CircleShape)
                            .padding(4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        if (decodedProfileBitmap != null) {
                            Image(
                                bitmap = decodedProfileBitmap.asImageBitmap(),
                                contentDescription = "Profile Photo",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(CircleShape)
                            )
                        } else {
                            AsyncImage(
                                model = receipt.profileImageUrl.ifBlank { SanatanApiClient.LOGO_SANATANAM },
                                contentDescription = "Profile Photo",
                                placeholder = painterResource(id = R.drawable.shri_sanatanam_icon_1796843192976),
                                error = painterResource(id = R.drawable.shri_sanatanam_icon_1796843192976),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(CircleShape)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = receipt.fullName.ifBlank { "Member" },
                        fontFamily = FontFamily.Serif,
                        fontSize = 21.sp,
                        fontWeight = FontWeight.Bold,
                        color = ReceiptValueMaroon,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "REGISTERED MEMBER",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.6.sp,
                        color = ReceiptLabelGold
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    ReceiptRow(label = "NAME", value = receipt.fullName)
                    ReceiptRow(label = "USERNAME", value = "@${receipt.username}")
                    ReceiptRow(label = "EMAIL", value = receipt.email)
                    ReceiptRow(label = "PASSWORD", value = receipt.password.ifBlank { "—" })
                    if (receipt.mobileNumber.isNotBlank()) {
                        ReceiptRow(label = "MOBILE", value = receipt.mobileNumber)
                    }
                    ReceiptRow(label = "REGISTERED BY", value = receipt.registeredBy.ifBlank { "Self Registration" })
                    ReceiptRow(label = "DATE", value = receipt.registeredAt, showDivider = false)
                }

                // Maroon Footer
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(ReceiptFooterBg)
                        .padding(vertical = 16.dp, horizontal = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "WELCOME TO SHRI SANATANAM",
                        color = ReceiptTextGold,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = "धर्मो रक्षति रक्षितः",
                        color = ReceiptTextGold.copy(alpha = 0.92f),
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Security Note Box
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(ReceiptNoteBg)
                    .border(1.5.dp, ReceiptNoteBorder, RoundedCornerShape(12.dp))
                    .padding(horizontal = 14.dp, vertical = 12.dp)
            ) {
                Text(
                    text = if (isHi) {
                        "⚠ पासवर्ड सुरक्षित रखें। यह रसीद केवल एक बार दिखाई जाती है।"
                    } else {
                        "⚠ Save your password safely. This receipt is displayed only once."
                    },
                    color = ReceiptNoteText,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 1. Download Receipt Image
            OutlinedButton(
                onClick = {
                    if (isDownloading) return@OutlinedButton
                    isDownloading = true
                    scope.launch {
                        val bmp = buildReceiptBitmap()
                        val saved = withContext(Dispatchers.IO) {
                            ImageUtils.saveBitmapToGallery(
                                context,
                                bmp,
                                "shri_sanatanam_receipt_${receipt.username.ifBlank { "member" }}"
                            )
                        }
                        isDownloading = false
                        showToast(
                            if (saved) {
                                if (isHi) "रसीद गैलरी में सहेजी गई!" else "Receipt saved to Gallery!"
                            } else {
                                if (isHi) "सहेजने में त्रुटि हुई" else "Could not save receipt image"
                            }
                        )
                    }
                },
                enabled = !isDownloading,
                shape = RoundedCornerShape(14.dp),
                border = androidx.compose.foundation.BorderStroke(1.5.dp, ReceiptMaroonMid),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = ReceiptCard,
                    contentColor = ReceiptMaroonDark
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("download_receipt_button")
            ) {
                if (isDownloading) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = ReceiptMaroonDark)
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Text(
                    text = "↓ DOWNLOAD RECEIPT IMAGE",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 13.sp,
                    letterSpacing = 0.5.sp
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // 2. Share Receipt Image
            Button(
                onClick = {
                    if (isSharing) return@Button
                    isSharing = true
                    scope.launch {
                        val bmp = buildReceiptBitmap()
                        withContext(Dispatchers.IO) {
                            ImageUtils.shareBitmap(
                                context,
                                bmp,
                                "shri_sanatanam_receipt_${receipt.username.ifBlank { "member" }}",
                                "Shri Sanatanam Registration Receipt - @${receipt.username}"
                            )
                        }
                        isSharing = false
                    }
                },
                enabled = !isSharing,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = SanatanDeepOrange,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("share_receipt_button")
            ) {
                if (isSharing) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Text(
                    text = "↗ SHARE RECEIPT IMAGE",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 13.sp,
                    letterSpacing = 0.5.sp
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // 3. GO TO PORTAL (Auto-login so Dashboard & INR Wallet have live session)
            Button(
                onClick = {
                    if (isEnteringPortal) return@Button
                    isEnteringPortal = true
                    scope.launch {
                        if (receipt.password.isNotBlank()) {
                            val loginRes = apiClient.login(
                                identifier = receipt.username.ifBlank { receipt.email },
                                password = receipt.password,
                                remember = true
                            )
                            if (!loginRes.ok && receipt.email.isNotBlank()) {
                                apiClient.login(
                                    identifier = receipt.email,
                                    password = receipt.password,
                                    remember = true
                                )
                            }
                        }
                        isEnteringPortal = false
                        onGoToPortal()
                    }
                },
                enabled = !isEnteringPortal,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ReceiptPortalGreen,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("go_to_portal_button")
            ) {
                if (isEnteringPortal) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = Color.White)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = if (isHi) "पोर्टल में प्रवेश हो रहा है..." else "ENTERING PORTAL...",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.5.sp
                    )
                } else {
                    Text(
                        text = "🏠 GO TO PORTAL",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp,
                        letterSpacing = 0.8.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(22.dp))
        }

        SanatanToastOverlay(
            message = toastMessage,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}

@Composable
private fun ReceiptRow(
    label: String,
    value: String,
    showDivider: Boolean = true
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.ExtraBold,
                color = ReceiptLabelGold,
                letterSpacing = 0.6.sp
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = value,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.Bold,
                color = ReceiptValueMaroon,
                textAlign = TextAlign.End
            )
        }
        if (showDivider) {
            HorizontalDivider(color = Color(0xFFE7D8B8), thickness = 1.dp)
        }
    }
}
