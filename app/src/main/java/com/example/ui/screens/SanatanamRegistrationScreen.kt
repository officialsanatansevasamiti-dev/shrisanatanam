package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.example.R
import com.example.data.CroppedImageResult
import com.example.data.ReferralInfo
import com.example.data.RegistrationReceiptData
import com.example.data.SanatanApiClient
import com.example.ui.components.GlossySaffronButton
import com.example.ui.components.InteractiveCropperDialog
import com.example.ui.components.SacredSunburstBackground
import com.example.ui.components.SanatanToastOverlay
import com.example.ui.components.SanatanTopHeaderBar
import com.example.ui.theme.CinzelFontFamily
import com.example.ui.theme.CreditGreen
import com.example.ui.theme.DebitRed
import com.example.ui.theme.EmeraldBadge
import com.example.ui.theme.SanatanAmberBright
import com.example.ui.theme.SanatanBrown
import com.example.ui.theme.SanatanBrownDark
import com.example.ui.theme.SanatanBrownLight
import com.example.ui.theme.SanatanCard
import com.example.ui.theme.SanatanCream
import com.example.ui.theme.SanatanDeepOrange
import com.example.ui.theme.SanatanGoldBorder
import com.example.ui.theme.SanatanIvory
import com.example.ui.theme.SanatanVermilion
import com.example.utils.ImageUtils
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val BIO_TEMPLATES = listOf(
    "सत्य, प्रेम, करुणा और आध्यात्मिक जागृति की पावन यात्रा पर..." to "On the sacred path of Truth, Love, Compassion and Spiritual Awakening...",
    "सनातन धर्म की सेवा में समर्पित..." to "Dedicated to the service of Sanatan Dharma...",
    "आध्यात्मिक प्रगति और समाज सेवा मेरा लक्ष्य है।" to "Spiritual progress and social service is my goal.",
    "ॐ नमः शिवाय • हर हर महादेव" to "Om Namah Shivaya • Har Har Mahadev",
    "वैदिक ज्ञान और सनातन संस्कृति का प्रचार-प्रसार" to "Propagation of Vedic knowledge and Sanatan culture",
    "सेवा परमो धर्मः" to "Service is the highest dharma"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SanatanamRegistrationScreen(
    apiClient: SanatanApiClient,
    initialLang: String,
    initialRef: String = "SNMP-000001",
    onBack: () -> Unit,
    onRegisteredSuccess: (RegistrationReceiptData) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var step by remember { mutableIntStateOf(1) }
    var lang by remember { mutableStateOf(initialLang) }
    val isHi = lang == "hi"

    var referral by remember { mutableStateOf(initialRef.ifBlank { "SNMP-000001" }) }
    var referrer by remember { mutableStateOf<ReferralInfo?>(null) }

    var fullName by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var usernameOk by remember { mutableStateOf(false) }
    var usernameChecking by remember { mutableStateOf(false) }
    var usernameCheckJob by remember { mutableStateOf<Job?>(null) }

    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }

    var gender by remember { mutableStateOf("") }
    var dob by remember { mutableStateOf("") }
    var showDatePicker by remember { mutableStateOf(false) }

    var email by remember { mutableStateOf("") }
    var emailVerified by remember { mutableStateOf(false) }
    var otpSent by remember { mutableStateOf(false) }
    var otpInput by remember { mutableStateOf("") }
    var mobile by remember { mutableStateOf("") }

    var profileImg by remember { mutableStateOf<CroppedImageResult?>(null) }
    var coverImg by remember { mutableStateOf<CroppedImageResult?>(null) }
    var bio by remember { mutableStateOf("") }

    var isSubmitting by remember { mutableStateOf(false) }
    var toastMsg by remember { mutableStateOf<String?>(null) }

    // Cropper state
    var cropTarget by remember { mutableStateOf("") } // "profile" | "cover"
    var cropSourceBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var pendingCamUri by remember { mutableStateOf<Uri?>(null) }

    fun showToast(m: String) {
        scope.launch {
            toastMsg = m
            delay(2800)
            if (toastMsg == m) toastMsg = null
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val bmp = ImageUtils.loadBitmapFromUri(context, uri)
            if (bmp != null) cropSourceBitmap = bmp
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { ok ->
        val uri = pendingCamUri
        if (ok && uri != null) {
            val bmp = ImageUtils.loadBitmapFromUri(context, uri)
            if (bmp != null) cropSourceBitmap = bmp
        }
    }

    val camPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            val uri = ImageUtils.createCameraImageUri(context)
            pendingCamUri = uri
            cameraLauncher.launch(uri)
        } else {
            showToast(if (isHi) "कैमरा अनुमति आवश्यक है" else "Camera permission required")
        }
    }

    fun launchCamera(target: String) {
        cropTarget = target
        val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
            PackageManager.PERMISSION_GRANTED
        if (granted) {
            val uri = ImageUtils.createCameraImageUri(context)
            pendingCamUri = uri
            cameraLauncher.launch(uri)
        } else {
            camPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    fun launchGallery(target: String) {
        cropTarget = target
        photoPickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
    }

    fun onUsernameChanged(raw: String) {
        val clean = raw.lowercase(Locale.ROOT).replace(Regex("[^a-z0-9_]"), "")
        username = clean
        usernameCheckJob?.cancel()
        if (clean.length < 3) {
            usernameChecking = false
            usernameOk = false
            return
        }
        usernameChecking = true
        usernameOk = false
        usernameCheckJob = scope.launch {
            delay(250)
            val res = apiClient.checkUsername(clean, isSamiti = false)
            if (username == clean) {
                usernameChecking = false
                usernameOk = res.ok
            }
        }
    }

    BackHandler {
        if (step > 1) step-- else onBack()
    }

    SacredSunburstBackground(rayOriginYFraction = 0.18f) {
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
                    showBack = true,
                    onBack = { if (step > 1) step-- else onBack() },
                    currentStep = step,
                    totalSteps = 6,
                    lang = lang,
                    onToggleLang = { lang = if (lang == "hi") "en" else "hi" }
                )

                // Logo & Title
                Box(
                    modifier = Modifier
                        .size(92.dp)
                        .clip(CircleShape)
                        .background(Brush.verticalGradient(listOf(SanatanAmberBright, SanatanDeepOrange)))
                        .padding(3.dp)
                ) {
                    AsyncImage(
                        model = SanatanApiClient.LOGO_SANATANAM,
                        contentDescription = "Logo",
                        placeholder = painterResource(id = R.drawable.shri_sanatanam_icon_1796843192976),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                            .background(SanatanIvory)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "SHRI SANATANAM",
                    fontFamily = CinzelFontFamily,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = SanatanDeepOrange
                )
                Text(
                    text = if (isHi) "श्री सनातनम् यूज़र पंजीकरण" else "SHRI SANATANAM USER REGISTRATION",
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    color = SanatanBrownLight
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Step Content Card
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    when (step) {
                        // STEP 1: LANGUAGE
                        1 -> {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text(
                                    text = "अपनी भाषा चुनें\nChoose your language",
                                    fontWeight = FontWeight.Bold,
                                    color = SanatanBrown,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                LanguageChoiceCard("अ", "हिंदी", "सनातन का मार्ग") {
                                    lang = "hi"; step = 2
                                }
                                LanguageChoiceCard("A", "English", "Eternal Path") {
                                    lang = "en"; step = 2
                                }
                            }
                        }

                        // STEP 2: REFERRAL
                        2 -> {
                            SurfaceCard {
                                Text("STEP 2/6", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SanatanBrownLight, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                                Text(
                                    text = if (isHi) "रेफ़रल कोड" else "Referral Code",
                                    fontSize = 18.sp, fontWeight = FontWeight.Bold, color = SanatanBrown,
                                    textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()
                                )
                                OutlinedTextField(
                                    value = referral,
                                    onValueChange = { referral = it.uppercase(Locale.ROOT) },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = sanatanInputColors()
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(SanatanCream)
                                        .border(1.dp, SanatanGoldBorder, RoundedCornerShape(12.dp))
                                        .clickable {
                                            scope.launch {
                                                val r = apiClient.lookupReferral(referral, isSamiti = false)
                                                if (r.ok && r.data != null) {
                                                    referrer = r.data
                                                    showToast("Verified")
                                                } else {
                                                    showToast(r.message.ifBlank { "Not found" })
                                                }
                                            }
                                        }
                                        .padding(vertical = 11.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("Check / Verify", fontWeight = FontWeight.Bold, color = SanatanBrown, fontSize = 13.5.sp)
                                }
                                referrer?.let { ref ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(Color(0xFFFFF9E6))
                                            .border(1.dp, Color(0xFFE2B866), RoundedCornerShape(12.dp))
                                            .padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        AsyncImage(
                                            model = ref.photoUrl,
                                            contentDescription = "Referrer",
                                            modifier = Modifier.size(44.dp).clip(CircleShape).border(2.dp, Color(0xFFFF8C00), CircleShape)
                                        )
                                        Column {
                                            Text("Verified", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = CreditGreen)
                                            Text(ref.name, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = SanatanBrownDark)
                                            Text(ref.username, fontSize = 12.sp, color = SanatanDeepOrange)
                                        }
                                    }
                                }
                                Text(
                                    text = "Skip (Default SNMP-000001)",
                                    fontSize = 12.sp,
                                    color = SanatanBrownLight,
                                    textDecoration = TextDecoration.Underline,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            referral = "SNMP-000001"
                                            step = 3
                                        }
                                        .padding(vertical = 4.dp)
                                )
                            }
                        }

                        // STEP 3: PERSONAL DETAILS + USERNAME + PASSWORD
                        3 -> {
                            SurfaceCard {
                                Text("STEP 3/6", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SanatanBrownLight, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                                Text(
                                    text = if (isHi) "व्यक्तिगत विवरण एवं खाता" else "Personal Details & Account",
                                    fontSize = 18.sp, fontWeight = FontWeight.Bold, color = SanatanBrown,
                                    textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()
                                )

                                FieldLabel("Full Name *")
                                OutlinedTextField(
                                    value = fullName,
                                    onValueChange = { fullName = it },
                                    placeholder = { Text(if (isHi) "अपना पूरा नाम लिखें" else "Enter your full name") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth().testTag("sanatanam_fullname_input"),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = sanatanInputColors()
                                )

                                // MANDATORY USERNAME FIELD WITH LIVE AVAILABILITY CHECK
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    FieldLabel("Username *")
                                    Box(
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(Color(0xFFFEF3C7))
                                            .border(1.dp, Color(0xFFFCD34D), CircleShape)
                                            .padding(horizontal = 8.dp, vertical = 2.dp)
                                    ) {
                                        Text("✦ LIVE CHECK", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = SanatanBrownLight)
                                    }
                                }
                                VipUsernameField(
                                    username = username,
                                    checking = usernameChecking,
                                    available = usernameOk,
                                    onValueChange = ::onUsernameChanged
                                )

                                // PASSWORD FIELD (USER CHOSEN OR AUTO-GENERATE)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    FieldLabel("Password *")
                                    Text(
                                        text = if (isHi) "ऑटो बनाएं" else "Auto Generate",
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = SanatanVermilion,
                                        modifier = Modifier.clickable {
                                            password = "Sanatan@${(1000..9999).random()}"
                                        }
                                    )
                                }
                                OutlinedTextField(
                                    value = password,
                                    onValueChange = { password = it },
                                    placeholder = { Text(if (isHi) "कम से कम 6 अक्षर का पासवर्ड" else "Min 6 characters password") },
                                    singleLine = true,
                                    visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                                    trailingIcon = {
                                        Text(
                                            text = if (showPassword) "Hide" else "Show",
                                            color = SanatanBrownLight,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.clickable { showPassword = !showPassword }.padding(horizontal = 12.dp)
                                        )
                                    },
                                    modifier = Modifier.fillMaxWidth().testTag("sanatanam_password_input"),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = sanatanInputColors()
                                )

                                FieldLabel("Gender *")
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf("male", "female", "other").forEach { g ->
                                        val sel = gender == g
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(
                                                    if (sel) Brush.verticalGradient(listOf(Color(0xFFFFAA00), Color(0xFFEA580C)))
                                                    else Brush.verticalGradient(listOf(Color(0xFFFFFDF7), Color(0xFFFFFDF7)))
                                                )
                                                .border(1.dp, if (sel) SanatanVermilion else SanatanGoldBorder, RoundedCornerShape(12.dp))
                                                .clickable { gender = g }
                                                .padding(vertical = 11.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(g, fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = if (sel) Color.White else SanatanBrown)
                                        }
                                    }
                                }

                                FieldLabel("Date of Birth *")
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(Color.White)
                                        .border(1.dp, SanatanGoldBorder, RoundedCornerShape(12.dp))
                                        .clickable { showDatePicker = true }
                                        .padding(horizontal = 14.dp, vertical = 14.dp)
                                        .testTag("sanatanam_dob_picker")
                                ) {
                                    Text(
                                        text = dob.ifBlank { if (isHi) "जन्म तिथि चुनें (YYYY-MM-DD)" else "Select Date of Birth" },
                                        color = if (dob.isBlank()) SanatanBrownLight else SanatanBrownDark,
                                        fontSize = 14.sp
                                    )
                                }
                            }
                        }

                        // STEP 4: EMAIL + OTP
                        4 -> {
                            SurfaceCard {
                                Text("STEP 4/6", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SanatanBrownLight, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                                Text(
                                    text = if (isHi) "ईमेल सत्यापन व मोबाइल" else "Email Verification & Mobile",
                                    fontSize = 18.sp, fontWeight = FontWeight.Bold, color = SanatanBrown,
                                    textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()
                                )

                                FieldLabel("Email *")
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedTextField(
                                        value = email,
                                        onValueChange = { if (!emailVerified) email = it },
                                        enabled = !emailVerified,
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                                        modifier = Modifier.weight(1f).testTag("sanatanam_email_input"),
                                        shape = RoundedCornerShape(12.dp),
                                        colors = sanatanInputColors()
                                    )
                                    if (!emailVerified) {
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(Brush.horizontalGradient(listOf(SanatanDeepOrange, SanatanAmberBright)))
                                                .clickable {
                                                    if (email.isBlank()) { showToast("Email required"); return@clickable }
                                                    scope.launch {
                                                        val res = apiClient.sendEmailOtp(email, fullName, isSamiti = false)
                                                        if (res.ok) {
                                                            otpSent = true
                                                            showToast("OTP sent to email")
                                                        } else {
                                                            showToast(res.message.ifBlank { "Failed to send OTP" })
                                                        }
                                                    }
                                                }
                                                .padding(horizontal = 14.dp, vertical = 14.dp)
                                        ) {
                                            Text("Send OTP", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        }
                                    } else {
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(CreditGreen)
                                                .padding(horizontal = 12.dp, vertical = 14.dp)
                                        ) {
                                            Text("✓ Verified", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }

                                if (otpSent && !emailVerified) {
                                    OutlinedTextField(
                                        value = otpInput,
                                        onValueChange = { otpInput = it.filter { c -> c.isDigit() }.take(6) },
                                        placeholder = { Text("6-digit OTP") },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        modifier = Modifier.fillMaxWidth().testTag("sanatanam_otp_input"),
                                        shape = RoundedCornerShape(12.dp),
                                        colors = sanatanInputColors()
                                    )
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(CreditGreen)
                                            .clickable {
                                                scope.launch {
                                                    val res = apiClient.verifyEmailOtp(otpInput, isSamiti = false)
                                                    if (res.ok) {
                                                        emailVerified = true
                                                        showToast("Email Verified")
                                                    } else {
                                                        showToast(res.message.ifBlank { "Wrong OTP" })
                                                    }
                                                }
                                            }
                                            .padding(vertical = 12.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text("Verify OTP", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    }
                                }

                                FieldLabel(if (isHi) "मोबाइल नंबर (वैकल्पिक)" else "Mobile Number (Optional)")
                                OutlinedTextField(
                                    value = mobile,
                                    onValueChange = { mobile = it.filter { c -> c.isDigit() }.take(12) },
                                    placeholder = { Text("10 digit mobile") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = sanatanInputColors()
                                )
                            }
                        }

                        // STEP 5: PROFILE PHOTO 1:1 WebP <20KB
                        5 -> {
                            SurfaceCard {
                                Text("STEP 5/6", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SanatanBrownLight, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                                Text(
                                    text = if (isHi) "प्रोफ़ाइल फ़ोटो (1:1)" else "Profile Photo (1:1)",
                                    fontSize = 18.sp, fontWeight = FontWeight.Bold, color = SanatanBrown,
                                    textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()
                                )
                                Text("WebP < 20 KB", fontSize = 12.sp, color = SanatanBrownLight, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())

                                Box(
                                    modifier = Modifier
                                        .size(160.dp)
                                        .align(Alignment.CenterHorizontally)
                                        .clip(RoundedCornerShape(18.dp))
                                        .background(Color(0xFFFFFDF7))
                                        .border(2.dp, SanatanGoldBorder, RoundedCornerShape(18.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    val previewBmp = remember(profileImg) {
                                        profileImg?.let { ImageUtils.decodeDataUrlBitmap(it.dataUrl) }
                                    }
                                    if (previewBmp != null) {
                                        Image(
                                            bitmap = previewBmp.asImageBitmap(),
                                            contentDescription = "Profile Preview",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.BottomEnd)
                                                .padding(6.dp)
                                                .clip(CircleShape)
                                                .background(Color(0xFF064E3B))
                                                .padding(horizontal = 8.dp, vertical = 3.dp)
                                        ) {
                                            Text("${profileImg?.sizeKb ?: 0} KB", color = Color(0xFFA7F3D0), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                        }
                                    } else {
                                        Text("No Photo", fontSize = 12.sp, color = SanatanBrownLight)
                                    }
                                }

                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(Brush.horizontalGradient(listOf(Color(0xFFFF9900), Color(0xFFEA580C))))
                                            .clickable { launchCamera("profile") }
                                            .padding(vertical = 12.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text("📸 कैमरा", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    }
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(SanatanCream)
                                            .border(1.dp, SanatanGoldBorder, RoundedCornerShape(12.dp))
                                            .clickable { launchGallery("profile") }
                                            .padding(vertical = 12.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text("📁 फ़ाइल्स / गैलरी", color = SanatanBrown, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    }
                                }
                            }
                        }

                        // STEP 6: COVER 16:9 + BIO + REGISTER SUBMIT
                        6 -> {
                            SurfaceCard {
                                Text("STEP 6/6", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SanatanBrownLight, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                                Text(
                                    text = if (isHi) "कवर व बायो" else "Cover & Bio",
                                    fontSize = 18.sp, fontWeight = FontWeight.Bold, color = SanatanBrown,
                                    textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()
                                )

                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .aspectRatio(16f / 9f)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(Color(0xFFFFFDF7))
                                        .border(2.dp, SanatanGoldBorder, RoundedCornerShape(14.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    val coverBmp = remember(coverImg) {
                                        coverImg?.let { ImageUtils.decodeDataUrlBitmap(it.dataUrl) }
                                    }
                                    if (coverBmp != null) {
                                        Image(
                                            bitmap = coverBmp.asImageBitmap(),
                                            contentDescription = "Cover Preview",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .padding(8.dp)
                                                .clip(CircleShape)
                                                .background(Color(0xFF064E3B))
                                                .padding(horizontal = 8.dp, vertical = 3.dp)
                                        ) {
                                            Text("16:9 • ${coverImg?.sizeKb ?: 0} KB", color = Color(0xFFA7F3D0), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                        }
                                    } else {
                                        Text("16:9 Cover", fontSize = 12.sp, color = SanatanBrownLight)
                                    }

                                    Row(
                                        modifier = Modifier.align(Alignment.BottomEnd).padding(8.dp),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .clip(CircleShape)
                                                .background(Color.White.copy(alpha = 0.92f))
                                                .border(1.dp, SanatanGoldBorder, CircleShape)
                                                .clickable { launchCamera("cover") }
                                                .padding(horizontal = 10.dp, vertical = 6.dp)
                                        ) {
                                            Text("📸 कैमरा", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SanatanBrown)
                                        }
                                        Box(
                                            modifier = Modifier
                                                .clip(CircleShape)
                                                .background(Color.White.copy(alpha = 0.92f))
                                                .border(1.dp, SanatanGoldBorder, CircleShape)
                                                .clickable { launchGallery("cover") }
                                                .padding(horizontal = 10.dp, vertical = 6.dp)
                                        ) {
                                            Text("📁 Upload Cover", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SanatanBrown)
                                        }
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    FieldLabel("Bio *")
                                    Text("${bio.length}/160", fontSize = 11.sp, color = SanatanBrownLight)
                                }
                                OutlinedTextField(
                                    value = bio,
                                    onValueChange = { bio = it.take(160) },
                                    placeholder = { Text(if (isHi) "अपना बायो लिखें या नीचे टेम्पलेट चुनें..." else "Write your bio or tap a template...") },
                                    maxLines = 3,
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = sanatanInputColors()
                                )

                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    BIO_TEMPLATES.forEach { (hiText, enText) ->
                                        val txt = (if (isHi) hiText else enText).take(160)
                                        val selected = bio == txt
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(
                                                    if (selected) Brush.horizontalGradient(listOf(Color(0xFFFF9900), SanatanVermilion))
                                                    else Brush.horizontalGradient(listOf(Color(0xFFFDF5DC), Color(0xFFFDF5DC)))
                                                )
                                                .border(1.dp, if (selected) SanatanDeepOrange else SanatanGoldBorder, RoundedCornerShape(10.dp))
                                                .clickable {
                                                    bio = txt
                                                    showToast("बायो टेम्पलेट जुड़ गया")
                                                }
                                                .padding(horizontal = 10.dp, vertical = 7.dp)
                                        ) {
                                            Text(txt, fontSize = 11.5.sp, color = if (selected) Color.White else SanatanBrown)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (step > 1) {
                        Spacer(modifier = Modifier.height(16.dp))
                        GlossySaffronButton(
                            text = when {
                                isSubmitting -> "Registering..."
                                step == 6 -> "🚩 Register Now"
                                isHi -> "आगे बढ़ें →"
                                else -> "Continue →"
                            },
                            enabled = !isSubmitting,
                            onClick = {
                                when (step) {
                                    2 -> step = 3
                                    3 -> {
                                        if (fullName.trim().length < 2) { showToast("नाम आवश्यक"); return@GlossySaffronButton }
                                        if (username.length < 3 || !usernameOk) { showToast("Valid username चुनें"); return@GlossySaffronButton }
                                        if (password.length < 6) { showToast("कम से कम 6 अक्षर का पासवर्ड लिखें"); return@GlossySaffronButton }
                                        if (gender.isBlank()) { showToast("लिंग चुनें"); return@GlossySaffronButton }
                                        if (dob.isBlank()) { showToast("जन्म तिथि आवश्यक"); return@GlossySaffronButton }
                                        step = 4
                                    }
                                    4 -> {
                                        if (!emailVerified) { showToast("ईमेल वेरिफाई करें"); return@GlossySaffronButton }
                                        step = 5
                                    }
                                    5 -> {
                                        if (profileImg == null) { showToast("प्रोफ़ाइल फ़ोटो आवश्यक"); return@GlossySaffronButton }
                                        step = 6
                                    }
                                    6 -> {
                                        if (coverImg == null) { showToast("कवर फ़ोटो आवश्यक"); return@GlossySaffronButton }
                                        if (bio.isBlank()) { showToast("बायो आवश्यक"); return@GlossySaffronButton }
                                        isSubmitting = true
                                        val payload = JSONObject().apply {
                                            put("lang", lang)
                                            put("referral", referral)
                                            put("fullName", fullName.trim())
                                            put("username", username.trim())
                                            put("password", password)
                                            put("gender", gender)
                                            put("dob", dob)
                                            put("email", email.trim())
                                            put("mobile", mobile.trim())
                                            put("whatsapp", mobile.trim())
                                            put("bio", bio.trim())
                                            put("profileDataUrl", profileImg?.dataUrl ?: "")
                                            put("coverDataUrl", coverImg?.dataUrl ?: "")
                                        }
                                        scope.launch {
                                            val res = apiClient.registerSanatanam(payload)
                                            isSubmitting = false
                                            if (res.ok && res.data != null) {
                                                onRegisteredSuccess(res.data)
                                            } else {
                                                showToast(res.message.ifBlank { "Registration failed" })
                                            }
                                        }
                                    }
                                }
                            },
                            testTag = "sanatanam_next_button"
                        )
                    }
                }
            }

            SanatanToastOverlay(message = toastMsg, modifier = Modifier.align(Alignment.BottomCenter))
        }
    }

    // Interactive Cropper Modal
    cropSourceBitmap?.let { bmp ->
        InteractiveCropperDialog(
            sourceBitmap = bmp,
            title = if (cropTarget == "cover") "कवर फ़ोटो क्रॉप करें" else "प्रोफ़ाइल फ़ोटो क्रॉप करें",
            ratioLabel = if (cropTarget == "cover") "16:9" else "1:1",
            aspectRatio = if (cropTarget == "cover") 16f / 9f else 1f,
            targetWidth = if (cropTarget == "cover") 640 else 400,
            onDismiss = { cropSourceBitmap = null },
            onConfirm = { cropped ->
                if (cropTarget == "cover") coverImg = cropped else profileImg = cropped
                cropSourceBitmap = null
                showToast("Saved ${cropped.sizeKb} KB")
            }
        )
    }

    // Date Picker Dialog
    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            selectableDates = object : SelectableDates {
                override fun isSelectableYear(year: Int): Boolean = year in 1925..2015
            }
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            dob = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(millis))
                        }
                        showDatePicker = false
                    }
                ) { Text("OK", color = SanatanDeepOrange, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel", color = SanatanBrown) }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

@Composable
internal fun SurfaceCard(content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(26.dp))
            .background(SanatanCard)
            .border(1.5.dp, SanatanGoldBorder, RoundedCornerShape(26.dp))
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        content = content
    )
}

@Composable
internal fun LanguageChoiceCard(
    badge: String,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(SanatanCard)
            .border(1.5.dp, SanatanGoldBorder, RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(Brush.verticalGradient(listOf(Color(0xFFFFAA00), Color(0xFFEA580C)))),
                contentAlignment = Alignment.Center
            ) {
                Text(badge, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            }
            Column {
                Text(title, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = SanatanBrown)
                Text(subtitle, fontSize = 12.sp, color = SanatanBrownLight)
            }
        }
        Text("→", color = SanatanVermilion, fontSize = 18.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
internal fun FieldLabel(text: String) {
    Text(text, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = SanatanBrown)
}

@Composable
internal fun sanatanInputColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = SanatanVermilion,
    unfocusedBorderColor = SanatanGoldBorder,
    focusedContainerColor = Color.White,
    unfocusedContainerColor = Color.White
)

@Composable
internal fun VipUsernameField(
    username: String,
    checking: Boolean,
    available: Boolean,
    onValueChange: (String) -> Unit
) {
    val borderColor = when {
        checking -> SanatanAmberBright
        username.length >= 3 && available -> EmeraldBadge
        username.length >= 3 && !available -> DebitRed
        else -> SanatanGoldBorder
    }
    val bgBrush = when {
        username.length >= 3 && available -> Brush.linearGradient(listOf(Color(0xFFF3FFF9), Color(0xFFE6FBF0)))
        username.length >= 3 && !available -> Brush.linearGradient(listOf(Color(0xFFFFF6F6), Color(0xFFFDE8E8)))
        else -> Brush.linearGradient(listOf(Color(0xFFFFFDF7), Color(0xFFFDF3D4)))
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(bgBrush)
            .border(1.5.dp, borderColor, RoundedCornerShape(16.dp))
            .padding(10.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("@", fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = SanatanVermilion, modifier = Modifier.padding(horizontal = 4.dp))
            OutlinedTextField(
                value = username,
                onValueChange = onValueChange,
                placeholder = { Text("username_likhen", fontSize = 13.sp) },
                singleLine = true,
                modifier = Modifier.weight(1f).testTag("vip_username_input"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color.Transparent,
                    unfocusedBorderColor = Color.Transparent,
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent
                )
            )
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(
                        when {
                            checking -> Color(0xFFFEF3C7)
                            username.length < 3 -> Color.Transparent
                            available -> CreditGreen
                            else -> DebitRed
                        }
                    )
                    .padding(horizontal = 10.dp, vertical = 5.dp)
            ) {
                Text(
                    text = when {
                        checking -> "Checking..."
                        username.length < 3 -> "VIP Check"
                        available -> "✦ Available"
                        else -> "✕ Taken"
                    },
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = when {
                        checking -> SanatanBrownLight
                        username.length < 3 -> SanatanBrownLight
                        else -> Color.White
                    }
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .border(0.dp, Color.Transparent)
                .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "shrisanatanam.com/${username.ifBlank { "yourname" }}",
                fontSize = 11.sp,
                color = SanatanBrown
            )
            Text(
                text = when {
                    checking -> "जाँच जारी..."
                    username.isNotEmpty() && username.length < 3 -> "कम से कम 3 अक्षर"
                    username.length >= 3 && available -> "👑 उपलब्ध है!"
                    username.length >= 3 -> "पहले से लिया गया"
                    else -> ""
                },
                fontSize = 10.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = SanatanBrownLight
            )
        }
    }
}
