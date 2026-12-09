package com.example.ui.screens.granthalay

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.core.resolutionselector.ResolutionSelector
import androidx.camera.core.resolutionselector.ResolutionStrategy
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.FlashlightOff
import androidx.compose.material.icons.filled.FlashlightOn
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.data.GranthalayRepository
import com.example.data.SanatanApiClient
import com.example.ui.theme.Bhagwa
import com.example.ui.theme.CinzelFontFamily
import com.example.ui.theme.CreditGreen
import com.example.ui.theme.ImperialGoldText
import com.example.ui.theme.RoyalGold
import com.google.zxing.BinaryBitmap
import com.google.zxing.DecodeHintType
import com.google.zxing.MultiFormatReader
import com.google.zxing.PlanarYUVLuminanceSource
import com.google.zxing.RGBLuminanceSource
import com.google.zxing.common.HybridBinarizer
import java.util.concurrent.Executors

@Composable
fun GranthalayScannerScreen(
    apiClient: SanatanApiClient,
    onBack: () -> Unit,
    onOpenBook: (String) -> Unit,
    onSearchWithCode: (String) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val haptics = LocalHapticFeedback.current
    val repo = remember(apiClient) { GranthalayRepository(apiClient) }

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    var torchEnabled by remember { mutableStateOf(false) }
    var boundCamera by remember { mutableStateOf<Camera?>(null) }
    var statusText by remember { mutableStateOf("READY TO SCAN") }
    var detectedBadge by remember { mutableStateOf(false) }
    var handledScan by remember { mutableStateOf(false) }

    val cameraExecutor = remember { Executors.newSingleThreadExecutor() }
    DisposableEffect(Unit) {
        onDispose { cameraExecutor.shutdown() }
    }

    fun handleQrPayload(payload: String) {
        val text = payload.trim()
        if (text.isBlank() || handledScan) return
        handledScan = true
        detectedBadge = true
        statusText = "QR CODE DETECTED!"
        haptics.performHapticFeedback(HapticFeedbackType.LongPress)

        val slug = repo.extractBookSlug(text)
        when {
            slug != null -> onOpenBook(slug)
            text.startsWith("http://", ignoreCase = true) || text.startsWith("https://", ignoreCase = true) -> {
                try {
                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(text)))
                } catch (_: Exception) {
                }
                handledScan = false
            }
            else -> onSearchWithCode(text)
        }
    }

    val permLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
        if (!granted) {
            statusText = "CAMERA PERMISSION DENIED — USE GALLERY"
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            statusText = "SCANNING GALLERY IMAGE..."
            val decoded = decodeQrFromUri(context, uri)
            if (decoded != null) {
                handleQrPayload(decoded)
            } else {
                statusText = "NO QR CODE FOUND IN IMAGE"
                detectedBadge = false
            }
        }
    }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            permLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    val scanInfinite = rememberInfiniteTransition(label = "scanLaser")
    val laserProgress by scanInfinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "laserY"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF140407))
    ) {
        // Maroon-Gold Header
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        listOf(GranthalayMaroonDark, GranthalayMaroonMid, GranthalaySaffron)
                    )
                )
                .statusBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.28f))
                        .border(1.dp, RoyalGold, CircleShape)
                        .clickable(onClick = onBack)
                        .testTag("gl_scanner_back_btn"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = ImperialGoldText)
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "॥ श्री सनातनम् ॥",
                        color = ImperialGoldText,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "SANATANAM QR SCANNER",
                        fontFamily = CinzelFontFamily,
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
            Box(Modifier.fillMaxWidth().height(1.5.dp).background(RoyalGold))
        }

        // Camera & Viewfinder Body
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            if (hasCameraPermission) {
                AndroidView(
                    factory = { ctx ->
                        val previewView = PreviewView(ctx)
                        val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
                        cameraProviderFuture.addListener({
                            try {
                                val cameraProvider = cameraProviderFuture.get()
                                val preview = Preview.Builder().build().apply {
                                    setSurfaceProvider(previewView.surfaceProvider)
                                }
                                val reader = MultiFormatReader().apply {
                                    setHints(mapOf(DecodeHintType.TRY_HARDER to true))
                                }
                                val analysis = ImageAnalysis.Builder()
                                    .setResolutionSelector(
                                        ResolutionSelector.Builder()
                                            .setResolutionStrategy(ResolutionStrategy.HIGHEST_AVAILABLE_STRATEGY)
                                            .build()
                                    )
                                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                                    .build()
                                    .apply {
                                        setAnalyzer(cameraExecutor) { imageProxy ->
                                            try {
                                                val plane = imageProxy.planes[0]
                                                val buffer = plane.buffer
                                                val bytes = ByteArray(buffer.remaining())
                                                buffer.get(bytes)
                                                val source = PlanarYUVLuminanceSource(
                                                    bytes,
                                                    imageProxy.width,
                                                    imageProxy.height,
                                                    0,
                                                    0,
                                                    imageProxy.width,
                                                    imageProxy.height,
                                                    false
                                                )
                                                val result = reader.decodeWithState(
                                                    BinaryBitmap(HybridBinarizer(source))
                                                )
                                                val txt = result.text
                                                if (!txt.isNullOrBlank()) {
                                                    ContextCompat.getMainExecutor(ctx).execute {
                                                        handleQrPayload(txt)
                                                    }
                                                }
                                            } catch (_: Exception) {
                                            } finally {
                                                imageProxy.close()
                                            }
                                        }
                                    }

                                cameraProvider.unbindAll()
                                val camera = cameraProvider.bindToLifecycle(
                                    lifecycleOwner,
                                    CameraSelector.DEFAULT_BACK_CAMERA,
                                    preview,
                                    analysis
                                )
                                boundCamera = camera
                            } catch (_: Exception) {
                                statusText = "CAMERA UNAVAILABLE"
                            }
                        }, ContextCompat.getMainExecutor(ctx))
                        previewView
                    },
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(24.dp)
                ) {
                    Text(
                        text = "QR स्कैन करने के लिए कैमरा अनुमति आवश्यक है",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = { permLauncher.launch(Manifest.permission.CAMERA) },
                        colors = ButtonDefaults.buttonColors(containerColor = Bhagwa)
                    ) {
                        Text("कैमरा अनुमति दें", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Gold-Corner Viewfinder Frame + Saffron Laser Line
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .size(270.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color.Black.copy(alpha = 0.14f))
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val cLen = 36.dp.toPx()
                        val stroke = 4.dp.toPx()
                        val w = size.width
                        val h = size.height

                        // Top-Left
                        drawLine(RoyalGold, Offset(0f, 0f), Offset(cLen, 0f), stroke, StrokeCap.Round)
                        drawLine(RoyalGold, Offset(0f, 0f), Offset(0f, cLen), stroke, StrokeCap.Round)
                        // Top-Right
                        drawLine(RoyalGold, Offset(w - cLen, 0f), Offset(w, 0f), stroke, StrokeCap.Round)
                        drawLine(RoyalGold, Offset(w, 0f), Offset(w, cLen), stroke, StrokeCap.Round)
                        // Bottom-Left
                        drawLine(RoyalGold, Offset(0f, h - cLen), Offset(0f, h), stroke, StrokeCap.Round)
                        drawLine(RoyalGold, Offset(0f, h), Offset(cLen, h), stroke, StrokeCap.Round)
                        // Bottom-Right
                        drawLine(RoyalGold, Offset(w - cLen, h), Offset(w, h), stroke, StrokeCap.Round)
                        drawLine(RoyalGold, Offset(w, h - cLen), Offset(w, h), stroke, StrokeCap.Round)

                        // Moving Saffron Laser Line
                        val laserY = 14.dp.toPx() + laserProgress * (h - 28.dp.toPx())
                        drawLine(
                            brush = Brush.horizontalGradient(
                                listOf(Color.Transparent, Bhagwa, RoyalGold, Bhagwa, Color.Transparent)
                            ),
                            start = Offset(12.dp.toPx(), laserY),
                            end = Offset(w - 12.dp.toPx(), laserY),
                            strokeWidth = 3.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(Color.Black.copy(alpha = 0.65f))
                        .border(1.dp, RoyalGold.copy(alpha = 0.7f), RoundedCornerShape(999.dp))
                        .padding(horizontal = 16.dp, vertical = 7.dp)
                ) {
                    Text(
                        text = "QR कोड को स्कैनर फ्रेम के अंदर रखें",
                        color = Color.White,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        // Bottom Controls Bar (Gallery + Flashlight + Status + Footer Mantra)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(listOf(GranthalayMaroonMid, GranthalayMaroonDark))
                )
                .navigationBarsPadding()
                .padding(horizontal = 18.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(if (detectedBadge) CreditGreen else Color.Black.copy(alpha = 0.35f))
                    .border(1.dp, RoyalGold, RoundedCornerShape(999.dp))
                    .padding(horizontal = 14.dp, vertical = 5.dp)
            ) {
                Text(
                    text = statusText,
                    color = Color.White,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.Black.copy(alpha = 0.30f))
                        .border(1.dp, RoyalGold, RoundedCornerShape(12.dp))
                        .clickable {
                            galleryLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }
                        .testTag("gl_scanner_gallery_btn"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(Icons.Filled.PhotoLibrary, contentDescription = "Gallery", tint = ImperialGoldText, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Gallery", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
                }

                Row(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (torchEnabled) Bhagwa else Color.Black.copy(alpha = 0.30f))
                        .border(1.dp, RoyalGold, RoundedCornerShape(12.dp))
                        .clickable {
                            val next = !torchEnabled
                            torchEnabled = next
                            boundCamera?.cameraControl?.enableTorch(next)
                        }
                        .testTag("gl_scanner_torch_btn"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        if (torchEnabled) Icons.Filled.FlashlightOn else Icons.Filled.FlashlightOff,
                        contentDescription = "Flashlight",
                        tint = if (torchEnabled) Color.White else ImperialGoldText,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Flashlight", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "सत्यं शिवम् सनातनम्",
                color = ImperialGoldText,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

private fun decodeQrFromUri(context: android.content.Context, uri: Uri): String? {
    return try {
        context.contentResolver.openInputStream(uri)?.use { stream ->
            val bmp = BitmapFactory.decodeStream(stream) ?: return null
            val width = bmp.width
            val height = bmp.height
            val pixels = IntArray(width * height)
            bmp.getPixels(pixels, 0, width, 0, 0, width, height)
            val source = RGBLuminanceSource(width, height, pixels)
            val reader = MultiFormatReader().apply {
                setHints(mapOf(DecodeHintType.TRY_HARDER to true))
            }
            reader.decodeWithState(BinaryBitmap(HybridBinarizer(source))).text
        }
    } catch (_: Exception) {
        null
    }
}
