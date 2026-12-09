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
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedTextField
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
import com.example.data.SangathanItem
import com.example.data.SubscriptionPlan
import com.example.ui.components.GlossySaffronButton
import com.example.ui.components.InteractiveCropperDialog
import com.example.ui.components.LocationSearchDialog
import com.example.ui.components.SacredSunburstBackground
import com.example.ui.components.SanatanToastOverlay
import com.example.ui.components.SanatanTopHeaderBar
import com.example.ui.theme.CinzelFontFamily
import com.example.ui.theme.CreditGreen
import com.example.ui.theme.SanatanAmberBright
import com.example.ui.theme.SanatanBrown
import com.example.ui.theme.SanatanBrownDark
import com.example.ui.theme.SanatanBrownLight
import com.example.ui.theme.SanatanCream
import com.example.ui.theme.SanatanDeepOrange
import com.example.ui.theme.SanatanGoldAccent
import com.example.ui.theme.SanatanGoldBorder
import com.example.ui.theme.SanatanIvory
import com.example.ui.theme.SanatanVermilion
import com.example.utils.ImageUtils
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private val SAMITI_BIOS = listOf(
    "सत्य, प्रेम, करुणा और आध्यात्मिक जागृति की पावन यात्रा पर..." to "On the sacred path of Truth, Love, Compassion and Spiritual Awakening...",
    "सनातन धर्म की सेवा में समर्पित..." to "Dedicated to the service of Sanatan Dharma...",
    "आध्यात्मिक प्रगति और समाज सेवा मेरा लक्ष्य है।" to "Spiritual progress and social service is my goal.",
    "ॐ नमः शिवाय • हर हर महादेव" to "Om Namah Shivaya • Har Har Mahadev",
    "वैदिक ज्ञान और सनातन संस्कृति का प्रचार-प्रसार" to "Propagation of Vedic knowledge and Sanatan culture",
    "सेवा परमो धर्मः" to "Service is the highest dharma"
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SamitiRegistrationScreen(
    apiClient: SanatanApiClient,
    initialLang: String,
    onBack: () -> Unit,
    onRegisteredSuccess: (RegistrationReceiptData) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var step by remember { mutableIntStateOf(1) }
    var lang by remember { mutableStateOf(initialLang) }
    val isHi = lang == "hi"

    var referral by remember { mutableStateOf("SNMP-000001") }
    var referrer by remember { mutableStateOf<ReferralInfo?>(null) }

    var sangathans by remember { mutableStateOf<List<SangathanItem>>(emptyList()) }
    var sangLoading by remember { mutableStateOf(false) }
    var sangathanId by remember { mutableIntStateOf(0) }
    var sangathanCode by remember { mutableStateOf("") }

    var fullName by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var usernameOk by remember { mutableStateOf(false) }
    var usernameChecking by remember { mutableStateOf(false) }
    var usernameJob by remember { mutableStateOf<Job?>(null) }
    var gender by remember { mutableStateOf("") }
    var dob by remember { mutableStateOf("") }
    var showDatePicker by remember { mutableStateOf(false) }

    var email by remember { mutableStateOf("") }
    var emailVerified by remember { mutableStateOf(false) }
    var otpSent by remember { mutableStateOf(false) }
    var otpInput by remember { mutableStateOf("") }
    var countryCode by remember { mutableStateOf("+91") }
    var mobile by remember { mutableStateOf("") }
    var whatsapp by remember { mutableStateOf("") }

    var countryId by remember { mutableIntStateOf(0) }
    var stateId by remember { mutableIntStateOf(0) }
    var districtId by remember { mutableIntStateOf(0) }
    var tehsilId by remember { mutableIntStateOf(0) }
    var countryName by remember { mutableStateOf("") }
    var stateName by remember { mutableStateOf("") }
    var districtName by remember { mutableStateOf("") }
    var tehsilName by remember { mutableStateOf("") }
    var showLocationModal by remember { mutableStateOf(false) }

    var address by remember { mutableStateOf("") }
    var aadhaar by remember { mutableStateOf("") }
    var aadFront by remember { mutableStateOf<CroppedImageResult?>(null) }
    var aadBack by remember { mutableStateOf<CroppedImageResult?>(null) }
    var profileImg by remember { mutableStateOf<CroppedImageResult?>(null) }
    var coverImg by remember { mutableStateOf<CroppedImageResult?>(null) }
    var bio by remember { mutableStateOf("") }

    var plans by remember { mutableStateOf<List<SubscriptionPlan>>(emptyList()) }
    var plansLoading by remember { mutableStateOf(false) }
    var selectedPlan by remember { mutableStateOf<SubscriptionPlan?>(null) }
    var utr by remember { mutableStateOf("") }

    var isSubmitting by remember { mutableStateOf(false) }
    var toastMsg by remember { mutableStateOf<String?>(null) }

    var cropTarget by remember { mutableStateOf("") } // aadFront, aadBack, profile, cover
    var cropBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var pendingCamUri by remember { mutableStateOf<Uri?>(null) }

    fun showToast(m: String) {
        scope.launch {
            toastMsg = m
            delay(2800)
            if (toastMsg == m) toastMsg = null
        }
    }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            ImageUtils.loadBitmapFromUri(context, uri)?.let { cropBitmap = it }
        }
    }

    val camera = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { ok ->
        val uri = pendingCamUri
        if (ok && uri != null) {
            ImageUtils.loadBitmapFromUri(context, uri)?.let { cropBitmap = it }
        }
    }

    val camPerm = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) {
            val u = ImageUtils.createCameraImageUri(context)
            pendingCamUri = u
            camera.launch(u)
        } else {
            showToast(if (isHi) "कैमरा अनुमति आवश्यक है" else "Camera permission required")
        }
    }

    fun launchCam(target: String) {
        cropTarget = target
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            val u = ImageUtils.createCameraImageUri(context)
            pendingCamUri = u
            camera.launch(u)
        } else {
            camPerm.launch(Manifest.permission.CAMERA)
        }
    }

    fun launchFiles(target: String) {
        cropTarget = target
        picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
    }

    LaunchedEffect(step) {
        if (step == 3 && sangathans.isEmpty()) {
            sangLoading = true
            val res = apiClient.getSangathans()
            sangLoading = false
            if (res.ok) sangathans = res.data.orEmpty()
        }
        if (step == 9 && plans.isEmpty()) {
            plansLoading = true
            val res = apiClient.fetchSamitiPlans()
            plansLoading = false
            if (res.ok) plans = res.data.orEmpty()
        }
    }

    fun onUserTyped(raw: String) {
        val clean = raw.lowercase(Locale.ROOT).replace(Regex("[^a-z0-9_]"), "")
        username = clean
        usernameJob?.cancel()
        if (clean.length < 3) {
            usernameChecking = false
            usernameOk = false
            return
        }
        usernameChecking = true
        usernameOk = false
        usernameJob = scope.launch {
            delay(240)
            val res = apiClient.checkUsername(clean, isSamiti = true)
            if (username == clean) {
                usernameChecking = false
                usernameOk = res.ok
            }
        }
    }

    fun calculateAge(dobStr: String): Int {
        return try {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val date = sdf.parse(dobStr) ?: return 99
            val dobCal = Calendar.getInstance().apply { time = date }
            val now = Calendar.getInstance()
            var age = now.get(Calendar.YEAR) - dobCal.get(Calendar.YEAR)
            if (now.get(Calendar.DAY_OF_YEAR) < dobCal.get(Calendar.DAY_OF_YEAR)) age--
            age
        } catch (_: Exception) {
            99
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
                    totalSteps = 9,
                    lang = lang,
                    onToggleLang = { lang = if (lang == "hi") "en" else "hi" }
                )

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
                Text("SHRI SANATANAM", fontFamily = CinzelFontFamily, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color(0xFF8C3409))
                Text(
                    text = if (isHi) "समिति सदस्य पंजीकरण" else "SAMITI MEMBER REGISTRATION",
                    fontSize = 11.5.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp, color = Color(0xFFB45309)
                )

                Spacer(modifier = Modifier.height(14.dp))

                Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                    when (step) {
                        1 -> Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text("अपनी भाषा चुनें\nChoose your language", fontWeight = FontWeight.Bold, color = SanatanBrown, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                            LanguageChoiceCard("अ", "हिंदी", "सनातन का मार्ग") { lang = "hi"; step = 2 }
                            LanguageChoiceCard("A", "English", "Eternal Path") { lang = "en"; step = 2 }
                        }

                        2 -> SurfaceCard {
                            Text("STEP 2/9", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SanatanBrownLight, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                            Text("रेफ़रल कोड", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = SanatanBrown, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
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
                                    .border(1.dp, SanatanGoldAccent, RoundedCornerShape(12.dp))
                                    .clickable {
                                        scope.launch {
                                            val r = apiClient.lookupReferral(referral, isSamiti = true)
                                            if (r.ok && r.data != null) { referrer = r.data; showToast("Verified") }
                                            else showToast("Not found")
                                        }
                                    }
                                    .padding(vertical = 11.dp),
                                contentAlignment = Alignment.Center
                            ) { Text("Check / Verify", fontWeight = FontWeight.Bold, color = SanatanBrown, fontSize = 13.5.sp) }

                            referrer?.let { ref ->
                                Row(
                                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Color(0xFFFFF9E6)).border(1.dp, Color(0xFFE2B866), RoundedCornerShape(12.dp)).padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    AsyncImage(model = ref.photoUrl, contentDescription = "Referrer", modifier = Modifier.size(44.dp).clip(CircleShape).border(2.dp, Color(0xFFFF8C00), CircleShape))
                                    Column {
                                        Text("Verified", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = CreditGreen)
                                        Text(ref.name, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = SanatanBrownDark)
                                        Text(ref.username, fontSize = 12.sp, color = SanatanDeepOrange)
                                    }
                                }
                            }
                            Text(
                                text = "Skip (Default SNMP-000001)",
                                fontSize = 12.sp, color = SanatanBrownLight, textDecoration = TextDecoration.Underline, textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth().clickable { referral = "SNMP-000001"; step = 3 }.padding(vertical = 4.dp)
                            )
                        }

                        3 -> SurfaceCard {
                            Text("STEP 3/9", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SanatanBrownLight, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                            Text("संगठन चुनें", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = SanatanBrown, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                            if (sangLoading) {
                                Box(modifier = Modifier.fillMaxWidth().padding(20.dp), contentAlignment = Alignment.Center) {
                                    CircularProgressIndicator(color = SanatanVermilion)
                                }
                            } else if (sangathans.isEmpty()) {
                                Text("संगठन लोड नहीं हो सके", color = SanatanBrownLight, fontSize = 13.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                            } else {
                                Column(modifier = Modifier.heightIn(max = 300.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    sangathans.forEach { s ->
                                        val sel = sangathanId == s.id
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(14.dp))
                                                .background(if (sel) Color(0xFFFFF6DA) else Color.White)
                                                .border(1.5.dp, if (sel) SanatanVermilion else SanatanGoldBorder, RoundedCornerShape(14.dp))
                                                .clickable { sangathanId = s.id; sangathanCode = s.code }
                                                .padding(12.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            AsyncImage(model = s.photoUrl, contentDescription = s.name, modifier = Modifier.size(44.dp).clip(CircleShape), contentScale = ContentScale.Crop)
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(s.name, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = SanatanBrown)
                                                Text(s.code, fontSize = 11.sp, color = SanatanBrownLight)
                                            }
                                            if (sel) Text("✓", color = SanatanVermilion, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                        }
                                    }
                                }
                            }
                        }

                        4 -> SurfaceCard {
                            Text("STEP 4/9", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SanatanBrownLight, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                            Text("व्यक्तिगत विवरण", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = SanatanBrown, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())

                            FieldLabel("Full Name *")
                            OutlinedTextField(
                                value = fullName, onValueChange = { fullName = it },
                                placeholder = { Text("अपना पूरा नाम लिखें") }, singleLine = true,
                                modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), colors = sanatanInputColors()
                            )

                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                FieldLabel("VIP Username *")
                                Box(modifier = Modifier.clip(CircleShape).background(Color(0xFFFEF3C7)).border(1.dp, Color(0xFFFCD34D), CircleShape).padding(horizontal = 8.dp, vertical = 2.dp)) {
                                    Text("✦ LIVE CHECK", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = SanatanBrownLight)
                                }
                            }
                            VipUsernameField(username = username, checking = usernameChecking, available = usernameOk, onValueChange = ::onUserTyped)

                            FieldLabel("Gender *")
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("male", "female", "other").forEach { g ->
                                    val sel = gender == g
                                    Box(
                                        modifier = Modifier.weight(1f).clip(RoundedCornerShape(12.dp))
                                            .background(if (sel) Brush.verticalGradient(listOf(Color(0xFFFFAA00), Color(0xFFEA580C))) else Brush.verticalGradient(listOf(Color(0xFFFFFDF7), Color(0xFFFFFDF7))))
                                            .border(1.dp, if (sel) SanatanVermilion else SanatanGoldBorder, RoundedCornerShape(12.dp))
                                            .clickable { gender = g }.padding(vertical = 11.dp),
                                        contentAlignment = Alignment.Center
                                    ) { Text(g, fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = if (sel) Color.White else SanatanBrown) }
                                }
                            }

                            FieldLabel("Date of Birth *")
                            Box(
                                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Color.White).border(1.dp, SanatanGoldBorder, RoundedCornerShape(12.dp))
                                    .clickable { showDatePicker = true }.padding(horizontal = 14.dp, vertical = 14.dp)
                            ) {
                                Text(dob.ifBlank { "जन्म तिथि चुनें (YYYY-MM-DD)" }, color = if (dob.isBlank()) SanatanBrownLight else SanatanBrownDark, fontSize = 14.sp)
                            }
                        }

                        5 -> SurfaceCard {
                            Text("STEP 5/9", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SanatanBrownLight, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                            Text("ईमेल व मोबाइल", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = SanatanBrown, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())

                            FieldLabel("Email *")
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = email, onValueChange = { if (!emailVerified) email = it }, enabled = !emailVerified,
                                    singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                                    modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp), colors = sanatanInputColors()
                                )
                                if (!emailVerified) {
                                    Box(
                                        modifier = Modifier.clip(RoundedCornerShape(12.dp)).background(Brush.horizontalGradient(listOf(SanatanDeepOrange, SanatanAmberBright)))
                                            .clickable {
                                                if (email.isBlank()) { showToast("Email required"); return@clickable }
                                                scope.launch {
                                                    val res = apiClient.sendEmailOtp(email, fullName, isSamiti = true)
                                                    if (res.ok) { otpSent = true; showToast("OTP sent to email") }
                                                    else showToast(res.message.ifBlank { "Error" })
                                                }
                                            }.padding(horizontal = 14.dp, vertical = 14.dp)
                                    ) { Text("Send OTP", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold) }
                                } else {
                                    Box(modifier = Modifier.clip(RoundedCornerShape(12.dp)).background(CreditGreen).padding(horizontal = 12.dp, vertical = 14.dp)) {
                                        Text("✓ Verified", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }

                            if (otpSent && !emailVerified) {
                                OutlinedTextField(
                                    value = otpInput, onValueChange = { otpInput = it.filter { c -> c.isDigit() }.take(6) },
                                    placeholder = { Text("6-digit OTP") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), colors = sanatanInputColors()
                                )
                                Box(
                                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(CreditGreen)
                                        .clickable {
                                            scope.launch {
                                                val res = apiClient.verifyEmailOtp(otpInput, isSamiti = true)
                                                if (res.ok) { emailVerified = true; showToast("Email Verified") }
                                                else showToast(res.message.ifBlank { "Wrong OTP" })
                                            }
                                        }.padding(vertical = 12.dp),
                                    contentAlignment = Alignment.Center
                                ) { Text("Verify OTP", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp) }
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Column(modifier = Modifier.weight(1f)) {
                                    FieldLabel("Code")
                                    OutlinedTextField(value = countryCode, onValueChange = { countryCode = it }, singleLine = true, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), colors = sanatanInputColors())
                                }
                                Column(modifier = Modifier.weight(2f)) {
                                    FieldLabel("Mobile *")
                                    OutlinedTextField(value = mobile, onValueChange = { mobile = it.filter { c -> c.isDigit() }.take(12) }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), colors = sanatanInputColors())
                                }
                            }

                            FieldLabel("WhatsApp")
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(value = whatsapp, onValueChange = { whatsapp = it.filter { c -> c.isDigit() }.take(12) }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp), colors = sanatanInputColors())
                                Box(
                                    modifier = Modifier.clip(RoundedCornerShape(12.dp)).background(SanatanCream).border(1.dp, SanatanGoldBorder, RoundedCornerShape(12.dp))
                                        .clickable { whatsapp = mobile }.padding(horizontal = 10.dp, vertical = 14.dp)
                                ) { Text("Same as Mobile", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = SanatanBrown) }
                            }
                        }

                        6 -> SurfaceCard {
                            Text("STEP 6/9", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SanatanBrownLight, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                            Text("पता व आधार", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = SanatanBrown, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())

                            val hasLoc = countryId > 0 && districtId > 0 && tehsilId > 0
                            Column(
                                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
                                    .background(Brush.horizontalGradient(listOf(Color(0xFFFFFDF7), SanatanCream)))
                                    .border(2.dp, if (hasLoc) CreditGreen else SanatanGoldBorder, RoundedCornerShape(16.dp))
                                    .clickable { showLocationModal = true }
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("📍 शहर / ज़िला, राज्य व तहसील *", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = SanatanBrown)
                                        Text(
                                            text = if (hasLoc) "✓ $districtName, $stateName • तहसील: $tehsilName ($countryName)"
                                            else "यहाँ क्लिक कर पॉपअप में शहर, राज्य और तहसील खोजें",
                                            fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = if (hasLoc) CreditGreen else SanatanBrownLight
                                        )
                                    }
                                    Box(
                                        modifier = Modifier.clip(RoundedCornerShape(10.dp)).background(Brush.horizontalGradient(listOf(SanatanDeepOrange, SanatanAmberBright)))
                                            .clickable { showLocationModal = true }.padding(horizontal = 12.dp, vertical = 8.dp)
                                    ) { Text(if (hasLoc) "बदलें" else "खोजें", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold) }
                                }
                                if (districtName.isNotBlank() || stateName.isNotBlank() || countryName.isNotBlank()) {
                                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        if (countryName.isNotBlank()) LocChip("देश: $countryName", SanatanBrown)
                                        if (stateName.isNotBlank()) LocChip("राज्य: $stateName", SanatanBrown)
                                        if (districtName.isNotBlank()) LocChip("शहर/ज़िला: $districtName", SanatanDeepOrange)
                                        if (tehsilName.isNotBlank()) LocChip("तहसील: $tehsilName", CreditGreen)
                                    }
                                }
                            }

                            FieldLabel("Full Address")
                            OutlinedTextField(
                                value = address, onValueChange = { address = it },
                                placeholder = { Text("मकान नंबर, मोहल्ला / ग्राम, पिनकोड...") },
                                maxLines = 2, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), colors = sanatanInputColors()
                            )

                            FieldLabel("Aadhaar Number")
                            OutlinedTextField(
                                value = aadhaar, onValueChange = { aadhaar = it.filter { c -> c.isDigit() }.take(12) },
                                placeholder = { Text("12 अंकों का आधार नंबर") }, singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), colors = sanatanInputColors()
                            )

                            AadhaarUploadBox(
                                title = "आधार आगे (Front)",
                                hint = "लाइव प्रीव्यू (आगे का भाग)",
                                cropped = aadFront,
                                onCamera = { launchCam("aadFront") },
                                onFiles = { launchFiles("aadFront") }
                            )
                            AadhaarUploadBox(
                                title = "आधार पीछे (Back)",
                                hint = "लाइव प्रीव्यू (पीछे का भाग)",
                                cropped = aadBack,
                                onCamera = { launchCam("aadBack") },
                                onFiles = { launchFiles("aadBack") }
                            )
                        }

                        7 -> SurfaceCard {
                            Text("STEP 7/9", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SanatanBrownLight, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                            Text("प्रोफ़ाइल फ़ोटो (1:1)", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = SanatanBrown, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                            Text("WebP 18-20 KB", fontSize = 12.sp, color = SanatanBrownLight, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())

                            Box(
                                modifier = Modifier.size(160.dp).align(Alignment.CenterHorizontally).clip(RoundedCornerShape(18.dp))
                                    .background(Color(0xFFFFFDF7)).border(2.dp, SanatanGoldBorder, RoundedCornerShape(18.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                val bmp = remember(profileImg) { profileImg?.let { ImageUtils.decodeDataUrlBitmap(it.dataUrl) } }
                                if (bmp != null) {
                                    Image(bitmap = bmp.asImageBitmap(), contentDescription = "Profile", contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                                    Box(modifier = Modifier.align(Alignment.BottomEnd).padding(6.dp).clip(CircleShape).background(Color(0xFF064E3B)).padding(horizontal = 8.dp, vertical = 3.dp)) {
                                        Text("${profileImg?.sizeKb ?: 0} KB", color = Color(0xFFA7F3D0), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    }
                                } else { Text("No Photo", fontSize = 12.sp, color = SanatanBrownLight) }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Box(modifier = Modifier.weight(1f).clip(RoundedCornerShape(12.dp)).background(Brush.horizontalGradient(listOf(Color(0xFFFF9900), Color(0xFFEA580C)))).clickable { launchCam("profile") }.padding(vertical = 12.dp), contentAlignment = Alignment.Center) {
                                    Text("📸 कैमरा", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                }
                                Box(modifier = Modifier.weight(1f).clip(RoundedCornerShape(12.dp)).background(SanatanCream).border(1.dp, SanatanGoldBorder, RoundedCornerShape(12.dp)).clickable { launchFiles("profile") }.padding(vertical = 12.dp), contentAlignment = Alignment.Center) {
                                    Text("📁 फ़ाइल्स", color = SanatanBrown, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                }
                            }
                        }

                        8 -> SurfaceCard {
                            Text("STEP 8/9", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SanatanBrownLight, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                            Text("कवर व बायो", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = SanatanBrown, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())

                            Box(
                                modifier = Modifier.fillMaxWidth().aspectRatio(16f / 9f).clip(RoundedCornerShape(14.dp))
                                    .background(Color(0xFFFFFDF7)).border(2.dp, SanatanGoldBorder, RoundedCornerShape(14.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                val bmp = remember(coverImg) { coverImg?.let { ImageUtils.decodeDataUrlBitmap(it.dataUrl) } }
                                if (bmp != null) {
                                    Image(bitmap = bmp.asImageBitmap(), contentDescription = "Cover", contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                                    Box(modifier = Modifier.align(Alignment.TopEnd).padding(8.dp).clip(CircleShape).background(Color(0xFF064E3B)).padding(horizontal = 8.dp, vertical = 3.dp)) {
                                        Text("16:9 • ${coverImg?.sizeKb ?: 0} KB", color = Color(0xFFA7F3D0), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    }
                                } else { Text("16:9 Cover", fontSize = 12.sp, color = SanatanBrownLight) }
                                Row(modifier = Modifier.align(Alignment.BottomEnd).padding(8.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Box(modifier = Modifier.clip(CircleShape).background(Color.White.copy(alpha = 0.9f)).border(1.dp, SanatanGoldBorder, CircleShape).clickable { launchCam("cover") }.padding(horizontal = 10.dp, vertical = 6.dp)) {
                                        Text("📸 कैमरा", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SanatanBrown)
                                    }
                                    Box(modifier = Modifier.clip(CircleShape).background(Color.White.copy(alpha = 0.9f)).border(1.dp, SanatanGoldBorder, CircleShape).clickable { launchFiles("cover") }.padding(horizontal = 10.dp, vertical = 6.dp)) {
                                        Text("Upload Cover", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SanatanBrown)
                                    }
                                }
                            }

                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                FieldLabel("Bio *")
                                Text("${bio.length}/160", fontSize = 11.sp, color = SanatanBrownLight)
                            }
                            OutlinedTextField(
                                value = bio, onValueChange = { bio = it.take(160) },
                                placeholder = { Text("अपना बायो लिखें या नीचे दिए टेम्पलेट पर क्लिक करें...") },
                                maxLines = 2, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), colors = sanatanInputColors()
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                SAMITI_BIOS.forEach { (hiTxt, enTxt) ->
                                    val txt = (if (isHi) hiTxt else enTxt).take(160)
                                    val sel = bio == txt
                                    Box(
                                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp))
                                            .background(if (sel) Brush.horizontalGradient(listOf(Color(0xFFFF9900), SanatanVermilion)) else Brush.horizontalGradient(listOf(Color(0xFFFDF5DC), Color(0xFFFDF5DC))))
                                            .border(1.dp, if (sel) SanatanDeepOrange else SanatanGoldBorder, RoundedCornerShape(10.dp))
                                            .clickable { bio = txt; showToast("बायो टेम्पलेट जुड़ गया") }
                                            .padding(horizontal = 10.dp, vertical = 7.dp)
                                    ) { Text(txt, fontSize = 11.5.sp, color = if (sel) Color.White else SanatanBrown) }
                                }
                            }
                        }

                        9 -> SurfaceCard {
                            val age = calculateAge(dob)
                            val visiblePlans = plans.filter { p ->
                                if (p.ageLimitMax != null) age <= p.ageLimitMax else age >= 18
                            }
                            Text("STEP 9/9", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SanatanBrownLight, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                            Text("सदस्यता व भुगतान", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = SanatanBrown, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                            Text(if (age < 18) "केवल विद्यार्थी योजनाएँ" else "वयस्क योजनाएँ", fontSize = 11.5.sp, color = SanatanBrownLight, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())

                            if (plansLoading) {
                                Box(modifier = Modifier.fillMaxWidth().padding(20.dp), contentAlignment = Alignment.Center) {
                                    CircularProgressIndicator(color = SanatanVermilion)
                                }
                            } else {
                                visiblePlans.forEach { p ->
                                    val sel = selectedPlan?.id == p.id
                                    Row(
                                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
                                            .background(if (sel) Color(0xFFFFF6DA) else Color(0xFFFFFDF7))
                                            .border(2.dp, if (sel) SanatanVermilion else SanatanGoldBorder, RoundedCornerShape(14.dp))
                                            .clickable { selectedPlan = p }
                                            .padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        if (!p.badgeIcon.isNullOrBlank()) {
                                            AsyncImage(model = p.badgeIcon, contentDescription = null, modifier = Modifier.size(40.dp), contentScale = ContentScale.Fit)
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("₹${p.price.toInt()}", fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = SanatanDeepOrange)
                                            Text(p.planTitle, fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = SanatanBrownDark)
                                            Text("${p.membershipType} • ${p.validityType}", fontSize = 10.5.sp, color = SanatanBrownLight)
                                        }
                                        if (sel) Text("✓", color = SanatanVermilion, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                                    }
                                }
                            }

                            selectedPlan?.let { p ->
                                Column(
                                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
                                        .background(Brush.verticalGradient(listOf(Color(0xFFFFFDF7), SanatanCream)))
                                        .border(2.dp, SanatanGoldAccent, RoundedCornerShape(16.dp))
                                        .padding(14.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text("Banking Name: SHRI SANATANAM SEVA SAMITI", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = SanatanBrownDark)
                                    AsyncImage(
                                        model = SanatanApiClient.SAMITI_QR_URL,
                                        contentDescription = "UPI QR",
                                        modifier = Modifier.size(170.dp).clip(RoundedCornerShape(12.dp)).border(1.dp, SanatanGoldBorder, RoundedCornerShape(12.dp)).background(Color.White)
                                    )
                                    Text("Scan & Pay ₹${p.price.toInt()}", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = SanatanBrown)
                                    FieldLabel("UPI Transaction ID / UTR *")
                                    OutlinedTextField(
                                        value = utr, onValueChange = { utr = it.uppercase(Locale.ROOT) },
                                        placeholder = { Text("Payment ke baad UTR dalein") }, singleLine = true,
                                        modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), colors = sanatanInputColors()
                                    )
                                }
                            }
                        }
                    }

                    if (step > 1) {
                        Spacer(modifier = Modifier.height(16.dp))
                        GlossySaffronButton(
                            text = when {
                                isSubmitting -> "Registering..."
                                step == 9 -> "🚩 Register Now"
                                isHi -> "आगे बढ़ें →"
                                else -> "Continue →"
                            },
                            enabled = !isSubmitting,
                            onClick = {
                                when (step) {
                                    2 -> {
                                        if (referrer == null && referral != "SNMP-000001") {
                                            scope.launch {
                                                val r = apiClient.lookupReferral(referral, isSamiti = true)
                                                if (r.ok && r.data != null) { referrer = r.data; step = 3 }
                                                else showToast("रेफ़रल कोड सत्यापित करें या Skip करें")
                                            }
                                        } else step = 3
                                    }
                                    3 -> if (sangathanId <= 0) showToast("संगठन चुनें") else step = 4
                                    4 -> {
                                        if (fullName.trim().length < 2) showToast("नाम आवश्यक")
                                        else if (!usernameOk) showToast("Valid username चुनें")
                                        else if (gender.isBlank()) showToast("लिंग चुनें")
                                        else if (dob.isBlank()) showToast("जन्म तिथि आवश्यक")
                                        else step = 5
                                    }
                                    5 -> if (!emailVerified) showToast("ईमेल वेरिफाई करें") else if (mobile.length < 8) showToast("मोबाइल नंबर आवश्यक") else step = 6
                                    6 -> if (countryId <= 0 || districtId <= 0 || tehsilId <= 0) showToast("पूरा पता चुनें") else step = 7
                                    7 -> if (profileImg == null) showToast("प्रोफ़ाइल फ़ोटो आवश्यक") else step = 8
                                    8 -> if (coverImg == null) showToast("कवर फ़ोटो आवश्यक") else step = 9
                                    9 -> {
                                        val p = selectedPlan
                                        if (p == null) { showToast("सदस्यता चुनें"); return@GlossySaffronButton }
                                        if (utr.trim().isBlank()) { showToast("UTR आवश्यक"); return@GlossySaffronButton }
                                        isSubmitting = true
                                        val payload = JSONObject().apply {
                                            put("lang", lang)
                                            put("referral", referral)
                                            put("sangathanId", sangathanId)
                                            put("sangathanCode", sangathanCode)
                                            put("fullName", fullName.trim())
                                            put("username", username.trim())
                                            put("gender", gender)
                                            put("dob", dob)
                                            put("email", email.trim())
                                            put("countryCode", countryCode)
                                            put("mobile", mobile.trim())
                                            put("whatsapp", whatsapp.ifBlank { mobile }.trim())
                                            put("countryId", countryId)
                                            put("stateId", stateId)
                                            put("districtId", districtId)
                                            put("tehsilId", tehsilId)
                                            put("countryName", countryName)
                                            put("stateName", stateName)
                                            put("districtName", districtName)
                                            put("tehsilName", tehsilName)
                                            put("address", address.trim())
                                            put("aadhaar", aadhaar.trim())
                                            put("bio", bio.trim())
                                            put("planId", p.id)
                                            put("utr", utr.trim())
                                            put("profileDataUrl", profileImg?.dataUrl ?: "")
                                            put("coverDataUrl", coverImg?.dataUrl ?: "")
                                            put("aadFrontDataUrl", aadFront?.dataUrl ?: "")
                                            put("aadBackDataUrl", aadBack?.dataUrl ?: "")
                                        }
                                        scope.launch {
                                            val res = apiClient.registerSamiti(payload)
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
                            testTag = "samiti_next_button"
                        )
                    }
                }
            }

            SanatanToastOverlay(message = toastMsg, modifier = Modifier.align(Alignment.BottomCenter))
        }
    }

    if (showLocationModal) {
        LocationSearchDialog(
            apiClient = apiClient,
            countryName = countryName,
            stateName = stateName,
            districtId = districtId,
            districtName = districtName,
            tehsilId = tehsilId,
            tehsilName = tehsilName,
            onCitySelected = { item ->
                districtId = item.districtId
                stateId = item.stateId
                countryId = item.countryId
                districtName = item.city
                stateName = item.state
                countryName = item.country
                tehsilId = 0
                tehsilName = ""
            },
            onTehsilSelected = { item ->
                tehsilId = item.id
                tehsilName = item.nameEn
            },
            onCountrySelected = { item ->
                countryId = item.id
                countryName = item.nameEn
                if (item.phoneCode.isNotBlank()) countryCode = item.phoneCode
            },
            onDismiss = { showLocationModal = false }
        )
    }

    cropBitmap?.let { bmp ->
        val isAad = cropTarget == "aadFront" || cropTarget == "aadBack"
        val isCover = cropTarget == "cover"
        InteractiveCropperDialog(
            sourceBitmap = bmp,
            title = when (cropTarget) {
                "aadFront" -> "आधार कार्ड (आगे) क्रॉप करें"
                "aadBack" -> "आधार कार्ड (पीछे) क्रॉप करें"
                "cover" -> "कवर फ़ोटो क्रॉप करें"
                else -> "प्रोफ़ाइल फ़ोटो क्रॉप करें"
            },
            ratioLabel = when {
                isCover -> "16:9"
                isAad -> "Aadhaar Card"
                else -> "1:1"
            },
            aspectRatio = when {
                isCover -> 16f / 9f
                isAad -> 85.6f / 54f
                else -> 1f
            },
            targetWidth = if (cropTarget == "profile") 400 else 640,
            onDismiss = { cropBitmap = null },
            onConfirm = { cropped ->
                when (cropTarget) {
                    "profile" -> profileImg = cropped
                    "cover" -> coverImg = cropped
                    "aadFront" -> aadFront = cropped
                    "aadBack" -> aadBack = cropped
                }
                cropBitmap = null
                showToast("Saved ${cropped.sizeKb} KB")
            }
        )
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            selectableDates = object : SelectableDates {
                override fun isSelectableYear(year: Int): Boolean = year in 1925..2015
            }
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        dob = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(millis))
                    }
                    showDatePicker = false
                }) { Text("OK", color = SanatanDeepOrange, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel", color = SanatanBrown) }
            }
        ) { DatePicker(state = datePickerState) }
    }
}

@Composable
private fun LocChip(text: String, fg: Color) {
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(Color.White)
            .border(1.dp, SanatanGoldBorder, CircleShape)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(text, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = fg)
    }
}

@Composable
private fun AadhaarUploadBox(
    title: String,
    hint: String,
    cropped: CroppedImageResult?,
    onCamera: () -> Unit,
    onFiles: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFFFFFDF8))
            .border(1.dp, SanatanGoldBorder, RoundedCornerShape(16.dp))
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(title, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = SanatanBrown)
            Text("Card Ratio", fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = SanatanBrownLight)
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(85.6f / 54f)
                .clip(RoundedCornerShape(14.dp))
                .background(Brush.linearGradient(listOf(Color(0xFFFFFDF7), Color(0xFFFDF1CD))))
                .border(2.dp, if (cropped != null) Color(0xFFD97706) else Color(0xFFE2B866), RoundedCornerShape(14.dp)),
            contentAlignment = Alignment.Center
        ) {
            val bmp = remember(cropped) { cropped?.let { ImageUtils.decodeDataUrlBitmap(it.dataUrl) } }
            if (bmp != null) {
                Image(bitmap = bmp.asImageBitmap(), contentDescription = title, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                Box(modifier = Modifier.align(Alignment.BottomEnd).padding(6.dp).clip(CircleShape).background(Color(0xFF064E3B)).padding(horizontal = 8.dp, vertical = 3.dp)) {
                    Text("${cropped?.sizeKb ?: 0} KB", color = Color(0xFFA7F3D0), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            } else {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("🪪", fontSize = 22.sp)
                    Text(hint, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = SanatanBrownLight)
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(
                modifier = Modifier.weight(1f).clip(RoundedCornerShape(10.dp))
                    .background(Brush.horizontalGradient(listOf(Color(0xFFFF9900), Color(0xFFEA580C))))
                    .clickable(onClick = onCamera).padding(vertical = 9.dp),
                contentAlignment = Alignment.Center
            ) { Text("📸 कैमरा", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold) }
            Box(
                modifier = Modifier.weight(1f).clip(RoundedCornerShape(10.dp))
                    .background(SanatanCream).border(1.dp, SanatanGoldAccent, RoundedCornerShape(10.dp))
                    .clickable(onClick = onFiles).padding(vertical = 9.dp),
                contentAlignment = Alignment.Center
            ) { Text("📁 फ़ाइल्स", color = SanatanBrown, fontSize = 12.sp, fontWeight = FontWeight.Bold) }
        }
    }
}
