package com.example.ui.screens.granthalay

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.R
import com.example.data.BookPurchaseResult
import com.example.data.GranthalayBookDetailData
import com.example.data.GranthalayMediaItem
import com.example.data.GranthalayRepository
import com.example.data.HeaderUserSummary
import com.example.data.SanatanApiClient
import com.example.data.SessionManager
import com.example.ui.theme.Bhagwa
import com.example.ui.theme.CreditGreen
import com.example.ui.theme.CreditGreenBg
import com.example.ui.theme.DebitRed
import com.example.ui.theme.DebitRedBg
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
import kotlinx.coroutines.launch

private enum class PurchaseModalStep {
    NONE, CONFIRM, LOADING, FAILED, SUCCESS
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GranthalayBookDetailScreen(
    slug: String,
    apiClient: SanatanApiClient,
    sessionManager: SessionManager,
    onBack: () -> Unit,
    onOpenGranthalayHome: () -> Unit,
    onOpenSearch: () -> Unit,
    onOpenPortalHome: () -> Unit,
    onOpenDashboard: () -> Unit,
    onOpenWallet: () -> Unit,
    onOpenBook: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val repo = remember(apiClient) { GranthalayRepository(apiClient) }
    val headerUser by sessionManager.headerUserFlow.collectAsStateWithLifecycle(initialValue = HeaderUserSummary())

    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var book by remember { mutableStateOf<GranthalayBookDetailData?>(null) }
    var selectedMediaIdx by remember { mutableIntStateOf(0) }
    var showLightbox by remember { mutableStateOf(false) }
    var activeTab by remember { mutableIntStateOf(0) } // 0=Intro, 1=Authors, 2=Publisher, 3=Khands
    var reloadNonce by remember { mutableIntStateOf(0) }

    var purchaseStep by remember { mutableStateOf(PurchaseModalStep.NONE) }
    var purchaseResult by remember { mutableStateOf<BookPurchaseResult?>(null) }

    fun openExternal(url: String) {
        if (url.isBlank()) return
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        } catch (_: Exception) {
        }
    }

    fun shareBook(detail: GranthalayBookDetailData) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(
                Intent.EXTRA_TEXT,
                "📖 ${detail.shareTitle.ifBlank { detail.title }}\nश्री सनातनम् ग्रंथालय पर पढ़ें:\n${detail.shareUrl}"
            )
        }
        try {
            context.startActivity(Intent.createChooser(intent, "पुस्तक शेयर करें"))
        } catch (_: Exception) {
        }
    }

    LaunchedEffect(slug, reloadNonce) {
        isLoading = true
        errorMessage = null
        selectedMediaIdx = 0
        activeTab = 0
        val res = repo.fetchBookDetail(slug)
        if (res.ok && res.data != null) {
            book = res.data
        } else {
            errorMessage = res.message.ifBlank { "Unable to load book details" }
        }
        isLoading = false
    }

    Scaffold(
        containerColor = PortalCream,
        topBar = {
            GranthalayBookImperialHeader(
                headerUser = headerUser,
                onBack = onBack,
                onOpenDashboard = onOpenDashboard
            )
        },
        bottomBar = {
            GranthalayBottomNavBar(
                activeTab = "books",
                onGranthalayHome = onOpenGranthalayHome,
                onSearch = onOpenSearch,
                onPortalHome = onOpenPortalHome,
                onHistory = { openExternal(SanatanApiClient.GRANTHALAY_HISTORY_URL) },
                onAllBooks = { openExternal(SanatanApiClient.GRANTHALAY_ALL_BOOKS_URL) }
            )
        }
    ) { innerPadding ->
        when {
            isLoading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = Bhagwa)
                }
            }
            book == null -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = errorMessage ?: "पुस्तक उपलब्ध नहीं है",
                        color = GranthalayMaroonMid,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Button(
                        onClick = { reloadNonce++ },
                        colors = ButtonDefaults.buttonColors(containerColor = Bhagwa)
                    ) {
                        Text("पुनः प्रयास करें", color = Color.White)
                    }
                }
            }
            else -> {
                val detail = book!!
                val mediaList = detail.mediaItems.ifEmpty {
                    listOf(
                        GranthalayMediaItem(
                            type = "image",
                            url = SanatanApiClient.LOGO_SANATANAM,
                            thumbUrl = SanatanApiClient.LOGO_SANATANAM,
                            label = "मुख पृष्ठ"
                        )
                    )
                }
                val currentMedia = mediaList.getOrElse(selectedMediaIdx) { mediaList.first() }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentPadding = PaddingValues(bottom = 26.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // 1. Sacred Ribbon + Book Code
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 12.dp, start = 16.dp, end = 16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(SanatanPillBg)
                                    .border(1.dp, RoyalGold, RoundedCornerShape(999.dp))
                                    .padding(horizontal = 12.dp, vertical = 5.dp)
                            ) {
                                Text(
                                    text = detail.ribbonText,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = GranthalayMaroonMid
                                )
                            }
                            if (detail.bookCode.isNotBlank()) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(GranthalayMaroonMid)
                                        .padding(horizontal = 10.dp, vertical = 5.dp)
                                ) {
                                    Text(
                                        text = detail.bookCode,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = ImperialGoldText
                                    )
                                }
                            }
                        }
                    }

                    // 2. Interactive Media Showcase
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(290.dp)
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(SanatanCard)
                                    .border(2.dp, RoyalGold, RoundedCornerShape(18.dp))
                                    .clickable { showLightbox = true }
                                    .testTag("gl_book_media_showcase"),
                                contentAlignment = Alignment.Center
                            ) {
                                AsyncImage(
                                    model = if (currentMedia.type == "video") currentMedia.thumbUrl else currentMedia.url,
                                    contentDescription = detail.title,
                                    placeholder = painterResource(id = R.drawable.ic_launcher_logo),
                                    error = painterResource(id = R.drawable.ic_launcher_logo),
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.fillMaxSize().padding(6.dp)
                                )
                                if (currentMedia.type == "video") {
                                    Box(
                                        modifier = Modifier
                                            .size(56.dp)
                                            .clip(CircleShape)
                                            .background(Color.Black.copy(alpha = 0.65f))
                                            .clickable { openExternal(currentMedia.url) },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            Icons.Filled.PlayCircle,
                                            contentDescription = "Play Video",
                                            tint = Color.White,
                                            modifier = Modifier.size(36.dp)
                                        )
                                    }
                                }
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .padding(10.dp)
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(Color.Black.copy(alpha = 0.6f))
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = currentMedia.label,
                                        color = Color.White,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }

                            if (mediaList.size > 1) {
                                Spacer(modifier = Modifier.height(10.dp))
                                LazyRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    itemsIndexed(mediaList) { index, item ->
                                        val selected = index == selectedMediaIdx
                                        Box(
                                            modifier = Modifier
                                                .size(58.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(SanatanCream)
                                                .border(
                                                    width = if (selected) 2.dp else 1.dp,
                                                    color = if (selected) Bhagwa else SanatanGoldBorder,
                                                    shape = RoundedCornerShape(10.dp)
                                                )
                                                .clickable { selectedMediaIdx = index }
                                        ) {
                                            AsyncImage(
                                                model = item.thumbUrl,
                                                contentDescription = item.label,
                                                placeholder = painterResource(id = R.drawable.ic_launcher_logo),
                                                error = painterResource(id = R.drawable.ic_launcher_logo),
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                            if (item.type == "video") {
                                                Icon(
                                                    Icons.Filled.PlayCircle,
                                                    contentDescription = "Video",
                                                    tint = Color.White,
                                                    modifier = Modifier
                                                        .size(20.dp)
                                                        .align(Alignment.Center)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 3. Title, Tagline, Categories, Stats & Action CTA
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(SanatanCard)
                                .border(1.5.dp, SanatanGoldBorder, RoundedCornerShape(18.dp))
                                .padding(16.dp)
                        ) {
                            Text(
                                text = detail.title,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = GranthalayMaroonDark
                            )
                            if (detail.tagline.isNotBlank()) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = detail.tagline,
                                    fontSize = 13.sp,
                                    color = SanatanBrown
                                )
                            }

                            if (detail.categories.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(10.dp))
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    detail.categories.forEach { cat ->
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(999.dp))
                                                .background(SanatanCream)
                                                .border(1.dp, SanatanGoldBorder, RoundedCornerShape(999.dp))
                                                .padding(horizontal = 10.dp, vertical = 4.dp)
                                        ) {
                                            Text(cat, fontSize = 11.sp, color = SanatanTerracotta, fontWeight = FontWeight.SemiBold)
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(SanatanCream)
                                    .padding(10.dp),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                QuickStatColumn("भाषा", detail.language)
                                QuickStatColumn("कुल पृष्ठ", detail.totalPages)
                                QuickStatColumn("मूल्य", detail.priceLabel)
                            }

                            Spacer(modifier = Modifier.height(14.dp))
                            if (detail.canReadBook) {
                                Button(
                                    onClick = { openExternal(detail.readUrl) },
                                    colors = ButtonDefaults.buttonColors(containerColor = CreditGreen),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp)
                                        .testTag("gl_read_now_btn")
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, tint = Color.White)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "📖 अभी पढ़ें (Read Now)",
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp
                                    )
                                }
                            } else {
                                Button(
                                    onClick = { purchaseStep = PurchaseModalStep.CONFIRM },
                                    colors = ButtonDefaults.buttonColors(containerColor = GranthalayMaroonMid),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp)
                                        .testTag("gl_buy_book_btn")
                                ) {
                                    Icon(Icons.Filled.ShoppingCart, contentDescription = null, tint = ImperialGoldText)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "🛒 पुस्तक खरीदें — ${detail.priceLabel}",
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "आपका मुख्य वॉलेट शेष: ${detail.walletBalanceFormatted}",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = SanatanBrown
                                    )
                                    Text(
                                        text = "+ वॉलेट देखें",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Bhagwa,
                                        modifier = Modifier.clickable(onClick = onOpenWallet)
                                    )
                                }
                            }
                        }
                    }

                    // 4. Share Highlight Card
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(SanatanPillBg)
                                .border(1.dp, RoyalGold, RoundedCornerShape(14.dp))
                                .clickable { shareBook(detail) }
                                .padding(14.dp)
                                .testTag("gl_share_book_card"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "इस पावन ग्रंथ को मित्रों व परिवार संग साझा करें",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = GranthalayMaroonDark
                                )
                                Text(
                                    text = "ज्ञान बाँटने से धर्म की ज्योति प्रज्वलित होती है",
                                    fontSize = 11.sp,
                                    color = SanatanBrownLight
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(GranthalayMaroonMid),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Filled.Share, contentDescription = "Share Book", tint = Color.White, modifier = Modifier.size(19.dp))
                            }
                        }
                    }

                    // 5. Related Deities
                    if (detail.relatedDeities.isNotEmpty()) {
                        item {
                            GranthalayDeityScrollRow(
                                title = "🙏 संबंधित आराध्य देवी-देवता",
                                deities = detail.relatedDeities,
                                onOpenDeity = { openExternal(it.profileUrl) }
                            )
                        }
                    }

                    // 6. Sticky Details Tabs (Intro, Authors, Publisher, Khands)
                    item {
                        val tabs = buildList {
                            add("📜 परिचय")
                            add("✍️ लेखक")
                            add("🏛️ प्रकाशक")
                            if (detail.relatedKhands.isNotEmpty()) add("📚 अन्य खंड")
                        }
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(SanatanCard)
                                .border(1.dp, SanatanGoldBorder, RoundedCornerShape(16.dp))
                                .padding(14.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                tabs.forEachIndexed { idx, label ->
                                    val selected = activeTab == idx
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(if (selected) GranthalayMaroonMid else SanatanCream)
                                            .border(1.dp, if (selected) RoyalGold else SanatanGoldBorder, RoundedCornerShape(10.dp))
                                            .clickable { activeTab = idx }
                                            .padding(vertical = 9.dp, horizontal = 4.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = label,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (selected) Color.White else SanatanTerracotta,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(14.dp))

                            when (activeTab) {
                                0 -> {
                                    if (detail.introParagraphs.isEmpty()) {
                                        Text(
                                            text = "इस ग्रंथ का विस्तृत परिचय शीघ्र उपलब्ध होगा।",
                                            color = SanatanBrownLight,
                                            fontSize = 13.sp
                                        )
                                    } else {
                                        detail.introParagraphs.forEach { para ->
                                            Text(
                                                text = para,
                                                color = SanatanBrown,
                                                fontSize = 13.5.sp,
                                                lineHeight = 21.sp
                                            )
                                            Spacer(modifier = Modifier.height(8.dp))
                                        }
                                    }
                                }
                                1 -> {
                                    if (detail.contributors.isEmpty()) {
                                        Text(
                                            text = "योगदानकर्ता विवरण उपलब्ध नहीं है।",
                                            color = SanatanBrownLight,
                                            fontSize = 13.sp
                                        )
                                    } else {
                                        detail.contributors.forEach { c ->
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(vertical = 6.dp)
                                                    .clip(RoundedCornerShape(12.dp))
                                                    .background(SanatanCream)
                                                    .clickable { openExternal(c.profileUrl) }
                                                    .padding(10.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                                            ) {
                                                AsyncImage(
                                                    model = c.photoUrl,
                                                    contentDescription = c.name,
                                                    placeholder = painterResource(id = R.drawable.ic_launcher_logo),
                                                    error = painterResource(id = R.drawable.ic_launcher_logo),
                                                    contentScale = ContentScale.Crop,
                                                    modifier = Modifier.size(44.dp).clip(CircleShape)
                                                )
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(c.name, fontWeight = FontWeight.Bold, color = SanatanTerracotta, fontSize = 13.5.sp)
                                                    Text("${c.role} • @${c.username}", color = SanatanBrownLight, fontSize = 11.5.sp)
                                                }
                                            }
                                        }
                                    }
                                }
                                2 -> {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(SanatanCream)
                                            .clickable { openExternal(detail.publisherUrl) }
                                            .padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        AsyncImage(
                                            model = detail.publisherPhotoUrl,
                                            contentDescription = detail.publisherName,
                                            placeholder = painterResource(id = R.drawable.ic_launcher_logo),
                                            error = painterResource(id = R.drawable.ic_launcher_logo),
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.size(46.dp).clip(CircleShape)
                                        )
                                        Column {
                                            Text(detail.publisherName, fontWeight = FontWeight.Bold, color = GranthalayMaroonDark, fontSize = 14.sp)
                                            Text("प्रकाशक एवं संस्था प्रोफ़ाइल देखें →", fontSize = 11.5.sp, color = Bhagwa)
                                        }
                                    }
                                    if (detail.metaRows.isNotEmpty()) {
                                        Spacer(modifier = Modifier.height(10.dp))
                                        detail.metaRows.forEach { row ->
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(vertical = 5.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text(row.label, fontSize = 12.5.sp, color = SanatanBrownLight)
                                                Text(row.value, fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = SanatanBrown)
                                            }
                                            HorizontalDivider(color = SanatanGoldBorder.copy(alpha = 0.5f))
                                        }
                                    }
                                }
                                3 -> {
                                    detail.relatedKhands.forEach { kh ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 5.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(SanatanCream)
                                                .clickable { onOpenBook(kh.slug) }
                                                .padding(10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            AsyncImage(
                                                model = kh.coverUrl,
                                                contentDescription = kh.title,
                                                placeholder = painterResource(id = R.drawable.ic_launcher_logo),
                                                error = painterResource(id = R.drawable.ic_launcher_logo),
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.size(44.dp, 58.dp).clip(RoundedCornerShape(6.dp))
                                            )
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(kh.title, fontWeight = FontWeight.Bold, color = SanatanTerracotta, fontSize = 13.5.sp)
                                                if (kh.badge.isNotBlank()) {
                                                    Text(kh.badge, fontSize = 11.sp, color = GranthalaySaffron)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 7. Endless Category Suggestions
                    if (detail.suggestions.isNotEmpty()) {
                        items(detail.suggestions, key = { it.title }) { sec ->
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    text = "📚 ${sec.title}",
                                    fontSize = 15.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = GranthalayMaroonDark,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                                )
                                LazyRow(
                                    contentPadding = PaddingValues(horizontal = 16.dp),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    items(sec.books, key = { it.slug }) { sug ->
                                        GranthalayHorizontalBookCard(
                                            book = sug,
                                            onClick = { onOpenBook(sug.slug) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Full-screen Lightbox Dialog
                if (showLightbox) {
                    FullMediaLightboxDialog(
                        mediaList = mediaList,
                        initialIndex = selectedMediaIdx,
                        onDismiss = { showLightbox = false },
                        onOpenVideo = { openExternal(it) }
                    )
                }

                // 4-step Purchase Modal
                if (purchaseStep != PurchaseModalStep.NONE) {
                    BookPurchaseModalDialog(
                        step = purchaseStep,
                        book = detail,
                        result = purchaseResult,
                        onDismiss = { purchaseStep = PurchaseModalStep.NONE },
                        onConfirmPurchase = {
                            purchaseStep = PurchaseModalStep.LOADING
                            scope.launch {
                                val res = repo.buyBook(detail.slug)
                                purchaseResult = res
                                if (res.ok) {
                                    purchaseStep = PurchaseModalStep.SUCCESS
                                    reloadNonce++
                                } else {
                                    purchaseStep = PurchaseModalStep.FAILED
                                }
                            }
                        },
                        onOpenWallet = {
                            purchaseStep = PurchaseModalStep.NONE
                            onOpenWallet()
                        },
                        onReadNow = { url ->
                            purchaseStep = PurchaseModalStep.NONE
                            openExternal(url.ifBlank { detail.readUrl })
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickStatColumn(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, fontSize = 10.5.sp, color = SanatanBrownLight)
        Spacer(modifier = Modifier.height(2.dp))
        Text(value, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = GranthalayMaroonDark)
    }
}

@Composable
private fun FullMediaLightboxDialog(
    mediaList: List<GranthalayMediaItem>,
    initialIndex: Int,
    onDismiss: () -> Unit,
    onOpenVideo: (String) -> Unit
) {
    var idx by remember(initialIndex) { mutableIntStateOf(initialIndex.coerceIn(0, mediaList.lastIndex)) }
    val item = mediaList[idx]

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.94f))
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
                Text(item.label, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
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
                model = if (item.type == "video") item.thumbUrl else item.url,
                contentDescription = item.label,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.Center)
                    .clickable {
                        if (item.type == "video") onOpenVideo(item.url)
                    }
            )

            if (item.type == "video") {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(Bhagwa)
                        .align(Alignment.Center)
                        .clickable { onOpenVideo(item.url) },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.PlayCircle, contentDescription = "Play Video", tint = Color.White, modifier = Modifier.size(40.dp))
                }
            }

            if (mediaList.size > 1) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = { idx = (idx - 1 + mediaList.size) % mediaList.size },
                        border = BorderStroke(1.dp, Color.White)
                    ) {
                        Icon(Icons.Filled.ChevronLeft, contentDescription = "Previous", tint = Color.White)
                        Text("पिछला", color = Color.White)
                    }
                    Text("${idx + 1} / ${mediaList.size}", color = Color.White, fontWeight = FontWeight.Bold)
                    OutlinedButton(
                        onClick = { idx = (idx + 1) % mediaList.size },
                        border = BorderStroke(1.dp, Color.White)
                    ) {
                        Text("अगला", color = Color.White)
                        Icon(Icons.Filled.ChevronRight, contentDescription = "Next", tint = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
private fun BookPurchaseModalDialog(
    step: PurchaseModalStep,
    book: GranthalayBookDetailData,
    result: BookPurchaseResult?,
    onDismiss: () -> Unit,
    onConfirmPurchase: () -> Unit,
    onOpenWallet: () -> Unit,
    onReadNow: (String) -> Unit
) {
    Dialog(onDismissRequest = { if (step != PurchaseModalStep.LOADING) onDismiss() }) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(SanatanCard)
                .border(2.dp, RoyalGold, RoundedCornerShape(22.dp))
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            when (step) {
                PurchaseModalStep.CONFIRM -> {
                    Text(
                        text = "पुस्तक खरीद की पुष्टि",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = GranthalayMaroonDark
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = book.title,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = SanatanTerracotta,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(SanatanCream)
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("पुस्तक मूल्य:", fontSize = 13.sp, color = SanatanBrown)
                            Text(book.priceLabel, fontSize = 13.5.sp, fontWeight = FontWeight.ExtraBold, color = GranthalayMaroonMid)
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("मुख्य वॉलेट शेष:", fontSize = 13.sp, color = SanatanBrown)
                            Text(book.walletBalanceFormatted, fontSize = 13.5.sp, fontWeight = FontWeight.ExtraBold, color = CreditGreen)
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(
                            onClick = onDismiss,
                            modifier = Modifier.weight(1f).height(48.dp),
                            border = BorderStroke(1.dp, SanatanGoldBorder)
                        ) {
                            Text("रद्द करें", color = SanatanBrown)
                        }
                        Button(
                            onClick = onConfirmPurchase,
                            colors = ButtonDefaults.buttonColors(containerColor = GranthalayMaroonMid),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Text("पुष्टि करें", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                PurchaseModalStep.LOADING -> {
                    CircularProgressIndicator(color = Bhagwa)
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "लेन-देन प्रगति पर है...",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.5.sp,
                        color = GranthalayMaroonDark
                    )
                }
                PurchaseModalStep.FAILED -> {
                    Box(
                        modifier = Modifier.size(54.dp).clip(CircleShape).background(DebitRedBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Filled.ErrorOutline, contentDescription = null, tint = DebitRed, modifier = Modifier.size(32.dp))
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = if (result?.insufficientBalance == true) "वॉलेट में अपर्याप्त शेष" else "खरीद असफल रही",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 16.sp,
                        color = DebitRed
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = result?.message.orEmpty().ifBlank { "कृपया अपना INR वॉलेट जांचें।" },
                        fontSize = 13.sp,
                        color = SanatanBrown,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    if (result?.insufficientBalance == true) {
                        Button(
                            onClick = onOpenWallet,
                            colors = ButtonDefaults.buttonColors(containerColor = Bhagwa),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Icon(Icons.Filled.AccountBalanceWallet, contentDescription = null, tint = Color.White)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("+ पैसे जोड़ें (INR Wallet)", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.fillMaxWidth().height(46.dp)
                    ) {
                        Text("बंद करें", color = SanatanBrown)
                    }
                }
                PurchaseModalStep.SUCCESS -> {
                    Box(
                        modifier = Modifier.size(56.dp).clip(CircleShape).background(CreditGreenBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = CreditGreen, modifier = Modifier.size(34.dp))
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "पुस्तक सफलतापूर्वक अनलॉक हो गई!",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 16.sp,
                        color = CreditGreen,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = result?.message.orEmpty().ifBlank { "अब आप इस ग्रंथ को पढ़ सकते हैं।" },
                        fontSize = 13.sp,
                        color = SanatanBrown,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = { onReadNow(result?.readUrl.orEmpty()) },
                        colors = ButtonDefaults.buttonColors(containerColor = CreditGreen),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text("📖 अभी पढ़ें (Read Now)", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
                PurchaseModalStep.NONE -> Unit
            }
        }
    }
}
