package com.example.ui.screens.granthalay

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.GranthalayRepository
import com.example.data.GranthalaySearchBook
import com.example.data.GranthalaySearchCatalog
import com.example.data.GranthalaySearchProfile
import com.example.data.SanatanApiClient
import com.example.ui.theme.Bhagwa
import com.example.ui.theme.CreditGreen
import com.example.ui.theme.ImperialGoldText
import com.example.ui.theme.PortalCream
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.SanatanBrown
import com.example.ui.theme.SanatanBrownLight
import com.example.ui.theme.SanatanCard
import com.example.ui.theme.SanatanCream
import com.example.ui.theme.SanatanDeepOrange
import com.example.ui.theme.SanatanGoldBorder
import com.example.ui.theme.SanatanPillBg
import com.example.ui.theme.SanatanTerracotta
import java.util.Locale

@Composable
fun GranthalaySearchScreen(
    apiClient: SanatanApiClient,
    initialQuery: String = "",
    onBack: () -> Unit,
    onOpenGranthalayHome: () -> Unit,
    onOpenPortalHome: () -> Unit,
    onOpenBook: (String) -> Unit,
    onOpenScanner: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenAllBooks: () -> Unit,
    onOpenCategory: (String) -> Unit
) {
    val context = LocalContext.current
    val repo = remember(apiClient) { GranthalayRepository(apiClient) }

    var query by rememberSaveable { mutableStateOf(initialQuery) }
    var isLoading by remember { mutableStateOf(true) }
    var catalog by remember { mutableStateOf(GranthalaySearchCatalog()) }

    val voiceLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spoken = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
                ?.trim()
            if (!spoken.isNullOrBlank()) {
                query = spoken
            }
        }
    }

    fun startVoiceSearch() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.forLanguageTag("hi-IN").toLanguageTag())
            putExtra(RecognizerIntent.EXTRA_PROMPT, "पुस्तक या लेखक का नाम बोलें...")
        }
        try {
            voiceLauncher.launch(intent)
        } catch (_: Exception) {
        }
    }

    fun openExternal(url: String) {
        if (url.isBlank()) return
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        } catch (_: Exception) {
        }
    }

    LaunchedEffect(Unit) {
        isLoading = true
        val res = repo.fetchSearchCatalog()
        if (res.ok && res.data != null) {
            catalog = res.data
        }
        isLoading = false
    }

    val quickChips = remember { listOf("श्री", "हनुमान", "देवी", "गीता", "शिव") }

    val filteredBooks = remember(query, catalog.books) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) emptyList()
        else catalog.books.filter {
            it.title.lowercase().contains(q) ||
                it.bookCode.lowercase().contains(q) ||
                it.authorName.lowercase().contains(q)
        }.take(30)
    }

    val filteredProfiles = remember(query, catalog.profiles) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) emptyList()
        else catalog.profiles.filter {
            it.name.lowercase().contains(q) ||
                it.username.lowercase().contains(q) ||
                it.subtitle.lowercase().contains(q)
        }.take(20)
    }

    Scaffold(
        containerColor = PortalCream,
        topBar = {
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
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(Color.Black.copy(alpha = 0.28f))
                            .border(1.dp, RoyalGold, RoundedCornerShape(999.dp))
                            .clickable(onClick = onBack)
                            .padding(horizontal = 10.dp, vertical = 7.dp)
                            .testTag("gl_search_back_btn"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = ImperialGoldText,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "ग्रंथालय",
                            color = ImperialGoldText,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Text(
                        text = "ग्रंथालय खोज",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.weight(1f)
                    )

                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.28f))
                            .border(1.dp, RoyalGold, CircleShape)
                            .clickable(onClick = onOpenScanner)
                            .testTag("gl_search_qr_btn"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Filled.QrCodeScanner,
                            contentDescription = "QR Scanner",
                            tint = ImperialGoldText,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                // Live Search Input Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 12.dp, end = 12.dp, bottom = 12.dp)
                        .height(46.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(Color.White)
                        .border(1.5.dp, RoyalGold, RoundedCornerShape(999.dp))
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Filled.Search, contentDescription = null, tint = GranthalayMaroonMid, modifier = Modifier.size(20.dp))
                    Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                        if (query.isEmpty()) {
                            Text(
                                text = "पुस्तक नाम, लेखक, या कोड दर्ज करें...",
                                fontSize = 13.sp,
                                color = SanatanBrownLight
                            )
                        }
                        BasicTextField(
                            value = query,
                            onValueChange = { query = it },
                            singleLine = true,
                            cursorBrush = SolidColor(Bhagwa),
                            textStyle = TextStyle(
                                color = GranthalayMaroonDark,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("gl_search_input")
                        )
                    }
                    if (query.isNotEmpty()) {
                        Icon(
                            Icons.Filled.Close,
                            contentDescription = "Clear",
                            tint = SanatanBrownLight,
                            modifier = Modifier
                                .size(20.dp)
                                .clickable { query = "" }
                        )
                    }
                    Icon(
                        Icons.Filled.Mic,
                        contentDescription = "Voice Search",
                        tint = Bhagwa,
                        modifier = Modifier
                            .size(22.dp)
                            .clickable { startVoiceSearch() }
                            .testTag("gl_voice_search_btn")
                    )
                }
            }
        },
        bottomBar = {
            GranthalayBottomNavBar(
                activeTab = "search",
                onGranthalayHome = onOpenGranthalayHome,
                onSearch = { },
                onPortalHome = onOpenPortalHome,
                onHistory = onOpenHistory,
                onAllBooks = onOpenAllBooks
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Quick Keyword Chips
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(quickChips) { chip ->
                        val active = query.trim() == chip
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(if (active) GranthalayMaroonMid else SanatanPillBg)
                                .border(1.dp, RoyalGold, RoundedCornerShape(999.dp))
                                .clickable { query = chip }
                                .padding(horizontal = 14.dp, vertical = 7.dp)
                        ) {
                            Text(
                                text = chip,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (active) Color.White else GranthalayMaroonDark
                            )
                        }
                    }
                }
            }

            if (isLoading) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = Bhagwa)
                    }
                }
            } else if (query.isNotBlank()) {
                // Live Suggestions Mode
                item {
                    Text(
                        text = "📚 सुझायी गयी पुस्तकें (${filteredBooks.size})",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = GranthalayMaroonDark,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }

                if (filteredBooks.isEmpty() && filteredProfiles.isEmpty()) {
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "कोई परिणाम नहीं मिला",
                                fontWeight = FontWeight.Bold,
                                color = SanatanTerracotta,
                                fontSize = 15.sp
                            )
                            Text(
                                text = "कोई अन्य शब्द या QR कोड आज़माएँ",
                                color = SanatanBrownLight,
                                fontSize = 12.5.sp
                            )
                        }
                    }
                }

                items(filteredBooks, key = { it.slug }) { book ->
                    SearchBookRow(book = book, onClick = { onOpenBook(book.slug) })
                }

                if (filteredProfiles.isNotEmpty()) {
                    item {
                        Text(
                            text = "🙏 प्रोफ़ाइल एवं लेखक (${filteredProfiles.size})",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = GranthalayMaroonDark,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                        )
                    }
                    items(filteredProfiles.chunked(2)) { pair ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            pair.forEach { prof ->
                                SearchProfileCard(
                                    profile = prof,
                                    modifier = Modifier.weight(1f),
                                    onClick = { openExternal(prof.profileUrl) }
                                )
                            }
                            if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            } else {
                // Idle Browse Directory Grids
                if (catalog.browseCategories.isNotEmpty()) {
                    item {
                        Text(
                            text = "📂 श्रेणियाँ",
                            fontSize = 15.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = GranthalayMaroonDark,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                    items(catalog.browseCategories.chunked(2)) { pair ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            pair.forEach { cat ->
                                Row(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(SanatanCard)
                                        .border(1.dp, SanatanGoldBorder, RoundedCornerShape(14.dp))
                                        .clickable {
                                            val code = repo.extractCategoryCode(cat.url)
                                            if (code != null) onOpenCategory(code) else openExternal(cat.url)
                                        }
                                        .padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    AsyncImage(
                                        model = cat.imageUrl,
                                        contentDescription = cat.title,
                                        placeholder = painterResource(id = R.drawable.ic_launcher_logo),
                                        error = painterResource(id = R.drawable.ic_launcher_logo),
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.size(40.dp).clip(RoundedCornerShape(8.dp))
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = cat.title,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.5.sp,
                                            color = SanatanTerracotta,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        if (cat.countLabel.isNotBlank()) {
                                            Text(cat.countLabel, fontSize = 10.5.sp, color = SanatanBrownLight)
                                        }
                                    }
                                }
                            }
                            if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }

                if (catalog.browseDeities.isNotEmpty()) {
                    item {
                        GranthalayDeityScrollRow(
                            title = "🙏 देवी-देवता",
                            deities = catalog.browseDeities,
                            onOpenDeity = { openExternal(it.profileUrl) }
                        )
                    }
                }

                if (catalog.followedAuthors.isNotEmpty()) {
                    item {
                        GranthalayDeityScrollRow(
                            title = "✍️ जिन लेखकों को आपने फ़ॉलो किया है",
                            deities = catalog.followedAuthors,
                            onOpenDeity = { openExternal(it.profileUrl) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchBookRow(book: GranthalaySearchBook, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(SanatanCard)
            .border(1.dp, SanatanGoldBorder, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        AsyncImage(
            model = book.coverUrl,
            contentDescription = book.title,
            placeholder = painterResource(id = R.drawable.ic_launcher_logo),
            error = painterResource(id = R.drawable.ic_launcher_logo),
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(54.dp, 72.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(SanatanCream)
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = book.title,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = GranthalayMaroonDark,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            if (book.authorName.isNotBlank()) {
                Text(book.authorName, fontSize = 11.5.sp, color = SanatanBrown)
            }
            Spacer(modifier = Modifier.height(4.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                if (book.bookCode.isNotBlank()) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(SanatanPillBg)
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "कोड: ${book.bookCode}",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = GranthalayMaroonMid
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(CreditGreen.copy(alpha = 0.14f))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = book.priceLabel,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = CreditGreen
                    )
                }
            }
        }
    }
}

@Composable
private fun SearchProfileCard(
    profile: GranthalaySearchProfile,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(SanatanCard)
            .border(1.dp, SanatanGoldBorder, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        AsyncImage(
            model = profile.photoUrl,
            contentDescription = profile.name,
            placeholder = painterResource(id = R.drawable.ic_launcher_logo),
            error = painterResource(id = R.drawable.ic_launcher_logo),
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .border(1.dp, SanatanDeepOrange, CircleShape)
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = profile.name,
                fontWeight = FontWeight.Bold,
                fontSize = 12.5.sp,
                color = SanatanTerracotta,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (profile.username.isNotBlank()) {
                Text(
                    text = "@${profile.username}",
                    fontSize = 10.5.sp,
                    color = SanatanBrownLight,
                    maxLines = 1
                )
            }
        }
    }
}
