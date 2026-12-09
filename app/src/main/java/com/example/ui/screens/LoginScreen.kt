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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.SanatanApiClient
import com.example.ui.components.GlossySaffronButton
import com.example.ui.components.SacredSunburstBackground
import com.example.ui.components.SanatanToastOverlay
import com.example.ui.components.SanatanTopHeaderBar
import com.example.ui.theme.CinzelFontFamily
import com.example.ui.theme.SanatanAmberBright
import com.example.ui.theme.SanatanBrown
import com.example.ui.theme.SanatanCard
import com.example.ui.theme.SanatanDeepOrange
import com.example.ui.theme.SanatanGoldBorder
import com.example.ui.theme.SanatanIvory
import com.example.ui.theme.SanatanPillBg
import com.example.ui.theme.SanatanSaffronText
import com.example.ui.theme.SanatanTerracotta
import com.example.ui.theme.SanatanVermilion
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun LoginScreen(
    apiClient: SanatanApiClient,
    lang: String,
    onToggleLang: () -> Unit,
    onBack: (() -> Unit)?,
    onLoginSuccess: () -> Unit,
    onOpenRegistrationHub: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val isHi = lang == "hi"

    var identifier by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var rememberMe by remember { mutableStateOf(true) }
    var isLoading by remember { mutableStateOf(false) }

    var showForgetUserModal by remember { mutableStateOf(false) }
    var showForgetPassModal by remember { mutableStateOf(false) }
    var recoverContact by remember { mutableStateOf("") }
    var resetIdentifier by remember { mutableStateOf("") }

    var toastMessage by remember { mutableStateOf<String?>(null) }

    fun showToast(msg: String) {
        scope.launch {
            toastMessage = msg
            delay(2800)
            if (toastMessage == msg) toastMessage = null
        }
    }

    SacredSunburstBackground(rayOriginYFraction = 0.21f) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .systemBarsPadding()
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(bottom = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                SanatanTopHeaderBar(
                    showBack = onBack != null,
                    onBack = { onBack?.invoke() },
                    currentStep = 2,
                    totalSteps = 3,
                    lang = lang,
                    onToggleLang = onToggleLang
                )

                // Dual Crest Section
                Column(
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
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
                                .size(66.dp)
                                .clip(CircleShape)
                                .background(Brush.verticalGradient(listOf(SanatanAmberBright, SanatanDeepOrange)))
                                .padding(2.dp)
                        ) {
                            AsyncImage(
                                model = SanatanApiClient.LOGO_SAMITI,
                                contentDescription = "Samiti",
                                placeholder = painterResource(id = R.drawable.shri_sanatanam_icon_1796843192976),
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(CircleShape)
                                    .background(SanatanCard)
                                    .padding(4.dp)
                            )
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(modifier = Modifier.width(1.5.dp).height(12.dp).background(SanatanVermilion))
                            Text("◆", color = SanatanDeepOrange, fontSize = 11.sp)
                            Box(modifier = Modifier.width(1.5.dp).height(12.dp).background(SanatanVermilion))
                        }

                        Box(
                            modifier = Modifier
                                .size(66.dp)
                                .clip(CircleShape)
                                .background(Brush.verticalGradient(listOf(SanatanAmberBright, SanatanDeepOrange)))
                                .padding(2.dp)
                        ) {
                            AsyncImage(
                                model = SanatanApiClient.LOGO_SANATANAM_CIRCLE,
                                contentDescription = "Sanatanam",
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
                    Text(
                        text = "SANATAN SEVA SAMITI",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.6.sp,
                        color = SanatanDeepOrange
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(SanatanPillBg)
                            .border(1.dp, SanatanGoldBorder, CircleShape)
                            .padding(horizontal = 14.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = "धर्म • संस्कृति • संस्कार • समाजसेवा",
                            color = SanatanSaffronText,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Login Card
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp)
                        .clip(RoundedCornerShape(26.dp))
                        .background(SanatanCard)
                        .border(1.5.dp, SanatanGoldBorder, RoundedCornerShape(26.dp))
                        .padding(20.dp)
                ) {
                    Text(
                        text = if (isHi) "सदस्य प्रवेश पोर्टल" else "Member Login Portal",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = SanatanTerracotta,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (isHi) "एक ही खाते से श्री सनातनम् एवं सनातन सेवा समिति में प्रवेश करें"
                        else "One account for Shri Sanatanam & Sanatan Seva Samiti",
                        fontSize = 12.sp,
                        color = SanatanSaffronText,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = if (isHi) "युज़रनेम / ईमेल / SSS ID *" else "Username / Email / SSS ID *",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = SanatanTerracotta
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    OutlinedTextField(
                        value = identifier,
                        onValueChange = { identifier = it },
                        placeholder = { Text("Username / Email / SSS ID", fontSize = 13.sp) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("login_identifier_input"),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = SanatanVermilion,
                            unfocusedBorderColor = SanatanGoldBorder,
                            focusedContainerColor = SanatanIvory,
                            unfocusedContainerColor = SanatanIvory
                        )
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = if (isHi) "पासवर्ड *" else "Password *",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = SanatanTerracotta
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        placeholder = { Text("••••••••", fontSize = 13.sp) },
                        singleLine = true,
                        visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        trailingIcon = {
                            Text(
                                text = if (showPassword) "Hide" else "Show",
                                color = SanatanSaffronText,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .clickable { showPassword = !showPassword }
                                    .padding(horizontal = 12.dp)
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("login_password_input"),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = SanatanVermilion,
                            unfocusedBorderColor = SanatanGoldBorder,
                            focusedContainerColor = SanatanIvory,
                            unfocusedContainerColor = SanatanIvory
                        )
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.clickable { rememberMe = !rememberMe }
                        ) {
                            Checkbox(
                                checked = rememberMe,
                                onCheckedChange = { rememberMe = it },
                                colors = CheckboxDefaults.colors(checkedColor = SanatanDeepOrange)
                            )
                            Text(
                                text = if (isHi) "याद रखें" else "Remember",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = SanatanTerracotta
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = if (isHi) "युज़रनेम भूल गए?" else "Forgot User?",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = SanatanSaffronText,
                                textDecoration = TextDecoration.Underline,
                                modifier = Modifier
                                    .clickable { showForgetUserModal = true }
                                    .padding(vertical = 6.dp)
                            )
                            Text("|", color = SanatanGoldBorder, fontSize = 12.sp)
                            Text(
                                text = if (isHi) "पासवर्ड भूल गए?" else "Forgot Pass?",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = SanatanSaffronText,
                                textDecoration = TextDecoration.Underline,
                                modifier = Modifier
                                    .clickable { showForgetPassModal = true }
                                    .padding(vertical = 6.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    GlossySaffronButton(
                        text = when {
                            isLoading && isHi -> "प्रवेश हो रहा है..."
                            isLoading -> "Signing in..."
                            isHi -> "प्रवेश करें (Login) ➔"
                            else -> "Enter Portal (Login) ➔"
                        },
                        enabled = !isLoading,
                        onClick = {
                            if (identifier.isBlank() || password.isBlank()) {
                                showToast(if (isHi) "सभी फ़ील्ड आवश्यक हैं" else "All fields required")
                                return@GlossySaffronButton
                            }
                            isLoading = true
                            scope.launch {
                                val res = apiClient.login(identifier, password, rememberMe)
                                isLoading = false
                                if (res.ok) {
                                    showToast("Login Successful!")
                                    delay(500)
                                    onLoginSuccess()
                                } else {
                                    showToast(res.message.ifBlank { "Invalid credentials" })
                                }
                            }
                        },
                        testTag = "login_submit_button"
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Footer: New Registration Hub CTA
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        HorizontalDivider(modifier = Modifier.weight(1f), color = SanatanGoldBorder)
                        Text(
                            text = if (isHi) " नया खाता बनाएं " else " Create New Account ",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = SanatanSaffronText
                        )
                        HorizontalDivider(modifier = Modifier.weight(1f), color = SanatanGoldBorder)
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(listOf(SanatanCard, Color(0xFFFDF2CC)))
                            )
                            .border(2.dp, SanatanGoldBorder, CircleShape)
                            .clickable(onClick = onOpenRegistrationHub)
                            .padding(horizontal = 18.dp, vertical = 14.dp)
                            .testTag("open_registration_hub_button"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isHi) "नया पंजीकरण करें" else "New Registration",
                                fontSize = 14.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = SanatanTerracotta
                            )
                            Text(
                                text = if (isHi) "श्री सनातनम् एवं सनातन सेवा समिति से जुड़ें"
                                else "Join Shri Sanatanam & Sanatan Seva Samiti",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Medium,
                                color = SanatanSaffronText
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(listOf(SanatanAmberBright, SanatanVermilion, SanatanDeepOrange))
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("+", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "© 2026 Shri Sanatanam • Sanatan Seva Samiti",
                        fontSize = 10.sp,
                        color = SanatanSaffronText.copy(alpha = 0.85f)
                    )
                }
            }

            SanatanToastOverlay(
                message = toastMessage,
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
    }

    // Forget Username Modal
    if (showForgetUserModal) {
        AlertDialog(
            onDismissRequest = { showForgetUserModal = false },
            containerColor = SanatanCard,
            title = {
                Text(
                    text = if (isHi) "युज़रनेम / SSS ID पुनः प्राप्त करें" else "Recover Username / SSS ID",
                    color = SanatanTerracotta,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = if (isHi) "पंजीकृत ईमेल या मोबाइल दर्ज करें" else "Enter registered email or mobile",
                        fontSize = 12.sp,
                        color = SanatanSaffronText
                    )
                    OutlinedTextField(
                        value = recoverContact,
                        onValueChange = { recoverContact = it },
                        placeholder = { Text("Email or Mobile") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (recoverContact.isBlank()) {
                            showToast("Enter email or mobile")
                            return@TextButton
                        }
                        scope.launch {
                            val res = apiClient.forgetUsername(recoverContact)
                            showForgetUserModal = false
                            showToast(res.message.ifBlank { "Sent if registered" })
                        }
                    }
                ) {
                    Text("Send →", color = SanatanDeepOrange, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showForgetUserModal = false }) {
                    Text("Cancel", color = SanatanBrown)
                }
            }
        )
    }

    // Forget Password Modal
    if (showForgetPassModal) {
        AlertDialog(
            onDismissRequest = { showForgetPassModal = false },
            containerColor = SanatanCard,
            title = {
                Text(
                    text = if (isHi) "पासवर्ड रीसेट करें" else "Reset Password",
                    color = SanatanTerracotta,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = if (isHi) "Username / Email / SSS ID दर्ज करें" else "Enter Username / Email / SSS ID",
                        fontSize = 12.sp,
                        color = SanatanSaffronText
                    )
                    OutlinedTextField(
                        value = resetIdentifier,
                        onValueChange = { resetIdentifier = it },
                        placeholder = { Text("Username / Email / SSS ID") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (resetIdentifier.isBlank()) {
                            showToast("Enter username / email / SSS ID")
                            return@TextButton
                        }
                        scope.launch {
                            val res = apiClient.forgetPassword(resetIdentifier)
                            showForgetPassModal = false
                            showToast(res.message.ifBlank { "Reset instructions sent if account exists" })
                        }
                    }
                ) {
                    Text("Send OTP →", color = SanatanDeepOrange, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showForgetPassModal = false }) {
                    Text("Cancel", color = SanatanBrown)
                }
            }
        )
    }
}
