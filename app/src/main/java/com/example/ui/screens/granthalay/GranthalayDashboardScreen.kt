package com.example.ui.screens.granthalay

import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.LibraryBooks
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import com.example.data.GranthalayBookCard
import com.example.data.GranthalayDashboardData
import com.example.data.GranthalayDeity
import com.example.data.GranthalayRepository
import com.example.data.SanatanApiClient
import com.example.ui.theme.Bhagwa
import com.example.ui.theme.ImperialGoldText
import com.example.ui.theme.PortalCream
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.SanatanBrown
import com.example.ui.theme.SanatanBrownLight
import com.example.ui.theme.SanatanCard
import com.example.ui.theme.SanatanDeepOrange
import com.example.ui.theme.SanatanGoldBorder
import com.example.ui.theme.SanatanTerracotta
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val SectionBorder = Color(0xFFF3D5B5)
private val SectionHeadUnderline = Color(0xFFFFEDD5)
private val SeeAllBg = Color(0xFFFFF7ED)
private val SeeAllBorder = Color(0xFFFDBA74)
private val SeeAllText = Color(0xFF9A3412)
private val CrimsonAction = Color(0xFFB91C1C)

@Composable
fun GranthalayDashboardScreen(
    apiClient: SanatanApiClient,
    onBackToPortal: () -> Unit,
    onOpenBook: (String) -> Unit,
    onOpenSearch: () -> Unit,
    onOpenScanner: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenAllBooks: () -> Unit,
    onOpenMyBooks: () -> Unit,
    onOpenCategory: (String) -> Unit
) {
    val context = LocalContext.current
    val repo = remember(apiClient) { GranthalayRepository(apiClient) }

    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var data by remember { mutableStateOf(GranthalayDashboardData()) }
    var reloadNonce by remember { mutableIntStateOf(0) }
    var drawerOpen by remember { mutableStateOf(false) }

    fun openExternal(url: String) {
        if (url.isBlank()) return
        val catCode = repo.extractCategoryCode(url)
        if (catCode != null) {
            onOpenCategory(catCode)
            return
        }
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        } catch (_: Exception) {
        }
    }

    fun shareGranthalay() {
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(
                Intent.EXTRA_TEXT,
                "📚 श्री सनातनम् ग्रंथालय — सनातन धर्म की पावन ई-पुस्तकें, श्रुति और दृश्यम संग्रह!\n${SanatanApiClient.GRANTHALAY_URL}"
            )
        }
        try {
            context.startActivity(Intent.createChooser(shareIntent, "ग्रंथालय शेयर करें"))
        } catch (_: Exception) {
        }
    }

    LaunchedEffect(reloadNonce) {
        isLoading = true
        errorMessage = null
        val res = repo.fetchDashboard()
        if (res.ok && res.data != null) {
            data = res.data
        } else {
            errorMessage = res.message.ifBlank { "Unable to load Granthalay" }
        }
        isLoading = false
    }

    Box(modifier = Modifier.fillMaxSize()) {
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
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.25f))
                                .border(1.dp, RoyalGold, CircleShape)
                                .clickable(onClick = onBackToPortal)
                                .testTag("gl_top_back_btn"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back to Portal",
                                tint = ImperialGoldText,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .height(42.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(Color.White)
                                .border(1.5.dp, RoyalGold, RoundedCornerShape(999.dp))
                                .clickable(onClick = onOpenSearch)
                                .padding(horizontal = 12.dp)
                                .testTag("gl_search_bar_trigger"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Search,
                                contentDescription = "Search",
                                tint = GranthalayMaroonMid,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "पुस्तक, लेखक या कोड खोजें...",
                                fontSize = 12.5.sp,
                                color = SanatanBrownLight,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Icon(
                                imageVector = Icons.Filled.QrCodeScanner,
                                contentDescription = "QR Scan",
                                tint = GranthalaySaffron,
                                modifier = Modifier
                                    .size(20.dp)
                                    .clickable(onClick = onOpenScanner)
                                    .testTag("gl_top_qr_btn")
                            )
                        }

                        // Official 44x44 square-rounded maroon-gold 3-line toggle button from index.php
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    Brush.linearGradient(
                                        listOf(Color(0xFF7C191D), Color(0xFF4A0E17))
                                    )
                                )
                                .border(1.5.dp, Color(0xFFD4AF37), RoundedCornerShape(12.dp))
                                .clickable { drawerOpen = true }
                                .testTag("gl_drawer_menu_btn"),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(
                                    modifier = Modifier
                                        .width(20.dp)
                                        .height(2.5.dp)
                                        .clip(RoundedCornerShape(99.dp))
                                        .background(
                                            Brush.horizontalGradient(
                                                listOf(Color(0xFFF5D061), Color(0xFFFEF08A), Color(0xFFD4AF37))
                                            )
                                        )
                                )
                                Box(
                                    modifier = Modifier
                                        .width(20.dp)
                                        .height(2.5.dp)
                                        .clip(RoundedCornerShape(99.dp))
                                        .background(
                                            Brush.horizontalGradient(
                                                listOf(Color(0xFFF5D061), Color(0xFFFEF08A), Color(0xFFD4AF37))
                                            )
                                        )
                                )
                                Box(
                                    modifier = Modifier
                                        .width(20.dp)
                                        .height(2.5.dp)
                                        .clip(RoundedCornerShape(99.dp))
                                        .background(
                                            Brush.horizontalGradient(
                                                listOf(Color(0xFFF5D061), Color(0xFFFEF08A), Color(0xFFD4AF37))
                                            )
                                        )
                                )
                            }
                        }
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.5.dp)
                            .background(RoyalGold)
                    )
                }
            },
            bottomBar = {
                GranthalayBottomNavBar(
                    activeTab = "home",
                    onGranthalayHome = { reloadNonce++ },
                    onSearch = onOpenSearch,
                    onPortalHome = onBackToPortal,
                    onHistory = onOpenHistory,
                    onAllBooks = onOpenAllBooks
                )
            }
        ) { innerPadding ->
            if (isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = Bhagwa)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "ग्रंथालय लोड हो रहा है...",
                            color = SanatanBrown,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.5.sp
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentPadding = PaddingValues(top = 12.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    if (errorMessage != null) {
                        item {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(Color.White)
                                    .border(1.5.dp, SectionBorder, RoundedCornerShape(16.dp))
                                    .padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = errorMessage.orEmpty(),
                                    color = GranthalayMaroonMid,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.5.sp
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Button(
                                    onClick = { reloadNonce++ },
                                    colors = ButtonDefaults.buttonColors(containerColor = Bhagwa),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text("पुनः प्रयास करें", color = Color.White, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    // 1. Slideshow Box (index.php .slideshow-box)
                    if (data.slides.isNotEmpty()) {
                        item {
                            GranthalaySlideshowCarousel(
                                slides = data.slides,
                                onSlideClick = { url ->
                                    if (url.isNotBlank()) {
                                        val slug = repo.extractBookSlug(url)
                                        if (slug != null) onOpenBook(slug) else openExternal(url)
                                    }
                                }
                            )
                        }
                    }

                    // 2. Three Format Action Buttons (.format-buttons-grid)
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FormatCtaCard(
                                emoji = "📖",
                                label = "E-Books",
                                bgBrush = Brush.linearGradient(listOf(Color(0xFF8C1B22), Color(0xFF6B1015))),
                                modifier = Modifier.weight(1f),
                                onClick = onOpenAllBooks
                            )
                            FormatCtaCard(
                                emoji = "🎧",
                                label = "Audio Books",
                                bgBrush = Brush.linearGradient(listOf(Color(0xFF0F766E), Color(0xFF134E4A))),
                                modifier = Modifier.weight(1f),
                                onClick = { openExternal("${SanatanApiClient.BASE_URL}/shruti/abooks/") }
                            )
                            FormatCtaCard(
                                emoji = "🎬",
                                label = "Video Books",
                                bgBrush = Brush.linearGradient(listOf(Color(0xFFC2410C), Color(0xFF9A3412))),
                                modifier = Modifier.weight(1f),
                                onClick = { openExternal("${SanatanApiClient.BASE_URL}/drishyam/vbooks/") }
                            )
                        }
                    }

                    // 3. Featured Books (.section-block)
                    item {
                        SectionBlockContainer(
                            title = "⭐ Featured Books",
                            actionText = "सभी देखें →",
                            onActionClick = onOpenAllBooks
                        ) {
                            if (data.featuredBooks.isEmpty()) {
                                Text(
                                    text = "अभी कोई विशेष पुस्तक उपलब्ध नहीं है।",
                                    fontSize = 12.5.sp,
                                    color = SanatanBrownLight,
                                    modifier = Modifier.padding(vertical = 8.dp)
                                )
                            } else {
                                LazyRow(
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    items(data.featuredBooks, key = { it.slug }) { book ->
                                        GranthalayHorizontalBookCard(book = book, onClick = { onOpenBook(book.slug) })
                                    }
                                }
                            }
                        }
                    }

                    // 4. Male Deities (.section-block)
                    if (data.maleDeities.isNotEmpty()) {
                        item {
                            SectionBlockContainer(
                                title = "🔱 Male Deities",
                                actionText = "",
                                onActionClick = {}
                            ) {
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    items(data.maleDeities, key = { it.profileUrl }) { deity ->
                                        DeityScrollCircleCard(deity = deity, onClick = { openExternal(deity.profileUrl) })
                                    }
                                }
                            }
                        }
                    }

                    // 5. Female Deities (.section-block)
                    if (data.femaleDeities.isNotEmpty()) {
                        item {
                            SectionBlockContainer(
                                title = "🪷 Female Deities",
                                actionText = "",
                                onActionClick = {}
                            ) {
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    items(data.femaleDeities, key = { it.profileUrl }) { deity ->
                                        DeityScrollCircleCard(deity = deity, onClick = { openExternal(deity.profileUrl) })
                                    }
                                }
                            }
                        }
                    }

                    // 6. Following Books (.section-block — always displayed per index.php)
                    item {
                        SectionBlockContainer(
                            title = "📌 जिन लेखकों को आप फ़ॉलो करते हैं उनकी पुस्तकें",
                            actionText = "",
                            onActionClick = {}
                        ) {
                            if (data.followingBooks.isEmpty()) {
                                Text(
                                    text = "अभी सुझाव के लिए कोई पुस्तक उपलब्ध नहीं है।",
                                    fontSize = 12.5.sp,
                                    color = SanatanBrownLight,
                                    modifier = Modifier.padding(vertical = 8.dp)
                                )
                            } else {
                                CompactBookGrid(
                                    books = data.followingBooks.take(4),
                                    onBookClick = { onOpenBook(it.slug) }
                                )
                            }
                        }
                    }

                    // 7. Your Books (.section-block — always displayed per index.php, wired to MyBooks screen)
                    item {
                        SectionBlockContainer(
                            title = "🛒 Your Books (खरीदी गई पुस्तकें)",
                            actionText = "सभी देखें →",
                            onActionClick = onOpenMyBooks
                        ) {
                            if (data.purchasedBooks.isEmpty()) {
                                Text(
                                    text = "आपने अभी तक कोई पुस्तक नहीं खरीदी है।",
                                    fontSize = 12.5.sp,
                                    color = SanatanBrownLight,
                                    modifier = Modifier.padding(vertical = 8.dp)
                                )
                            } else {
                                CompactBookGrid(
                                    books = data.purchasedBooks.take(4),
                                    onBookClick = { onOpenBook(it.slug) }
                                )
                            }
                        }
                    }

                    // 8. Author Blocks (.section-block wrapping .author-box cards)
                    if (data.authorBlocks.isNotEmpty()) {
                        item {
                            SectionBlockContainer(
                                title = "✍️ लेखक एवं उनकी पुस्तकें",
                                actionText = "",
                                onActionClick = {}
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    data.authorBlocks.forEach { author ->
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(14.dp))
                                                .background(Color(0xFFFFFAF5))
                                                .border(1.dp, SeeAllBorder, RoundedCornerShape(14.dp))
                                                .padding(11.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .clickable { openExternal(author.profileUrl) }
                                                ) {
                                                    AsyncImage(
                                                        model = author.photoUrl,
                                                        contentDescription = author.name,
                                                        placeholder = painterResource(id = R.drawable.ic_launcher_logo),
                                                        error = painterResource(id = R.drawable.ic_launcher_logo),
                                                        contentScale = ContentScale.Crop,
                                                        modifier = Modifier
                                                            .size(44.dp)
                                                            .clip(CircleShape)
                                                            .border(2.dp, Color(0xFFD97706), CircleShape)
                                                    )
                                                    Column {
                                                        Text(
                                                            text = author.name,
                                                            fontWeight = FontWeight.ExtraBold,
                                                            fontSize = 14.sp,
                                                            color = GranthalayMaroonDark,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                        Text(
                                                            text = author.role.ifBlank { "लेखक" },
                                                            fontSize = 11.sp,
                                                            fontWeight = FontWeight.SemiBold,
                                                            color = SeeAllText
                                                        )
                                                    }
                                                }
                                                Box(
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(8.dp))
                                                        .background(CrimsonAction)
                                                        .clickable { openExternal(author.profileUrl) }
                                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                                ) {
                                                    Text(
                                                        text = "View",
                                                        fontSize = 11.5.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = Color.White
                                                    )
                                                }
                                            }
                                            if (author.books.isNotEmpty()) {
                                                Spacer(modifier = Modifier.height(10.dp))
                                                CompactBookGrid(
                                                    books = author.books.take(4),
                                                    onBookClick = { onOpenBook(it.slug) }
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 9. Category Sections (.section-block with native category navigation)
                    if (data.categorySections.isNotEmpty()) {
                        items(data.categorySections, key = { it.title }) { sec ->
                            val targetCode = sec.categoryCode.ifBlank {
                                repo.extractCategoryCode(sec.viewAllUrl).orEmpty()
                            }
                            SectionBlockContainer(
                                title = "📂 ${sec.title}",
                                actionText = if (targetCode.isNotBlank()) "सभी →" else "",
                                onActionClick = {
                                    if (targetCode.isNotBlank()) onOpenCategory(targetCode)
                                }
                            ) {
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    items(sec.books, key = { it.slug }) { book ->
                                        GranthalayHorizontalBookCard(book = book, onClick = { onOpenBook(book.slug) })
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Right-side Slide-out Drawer matching .drawer-overlay from index.php
        AnimatedVisibility(
            visible = drawerOpen,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0x88450A0A))
                    .clickable { drawerOpen = false }
            )
        }
        AnimatedVisibility(
            visible = drawerOpen,
            enter = slideInHorizontally(initialOffsetX = { it }),
            exit = slideOutHorizontally(targetOffsetX = { it }),
            modifier = Modifier.align(Alignment.CenterEnd)
        ) {
            Surface(
                modifier = Modifier
                    .width(300.dp)
                    .fillMaxHeight(),
                color = SanatanCard,
                shadowElevation = 12.dp
            ) {
                GranthalayDrawerContent(
                    onClose = { drawerOpen = false },
                    onPortalHome = {
                        drawerOpen = false
                        onBackToPortal()
                    },
                    onOpenSearch = {
                        drawerOpen = false
                        onOpenSearch()
                    },
                    onOpenAllBooks = {
                        drawerOpen = false
                        onOpenAllBooks()
                    },
                    onOpenHistory = {
                        drawerOpen = false
                        onOpenHistory()
                    },
                    onOpenMyBooks = {
                        drawerOpen = false
                        onOpenMyBooks()
                    },
                    onOpenExternal = { url ->
                        drawerOpen = false
                        openExternal(url)
                    },
                    onShare = {
                        drawerOpen = false
                        shareGranthalay()
                    }
                )
            }
        }
    }
}

@Composable
private fun SectionBlockContainer(
    title: String,
    actionText: String,
    onActionClick: () -> Unit,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp),
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.5.dp, SectionBorder, RoundedCornerShape(16.dp))
                .padding(12.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF7C191D),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .weight(1f)
                        .clickable(enabled = actionText.isNotBlank(), onClick = onActionClick)
                )
                if (actionText.isNotBlank()) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(SeeAllBg)
                            .border(1.dp, SeeAllBorder, RoundedCornerShape(999.dp))
                            .clickable(onClick = onActionClick)
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = actionText,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = SeeAllText
                        )
                    }
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.5.dp)
                    .background(SectionHeadUnderline)
            )
            Spacer(modifier = Modifier.height(10.dp))
            content()
        }
    }
}

@Composable
private fun DeityScrollCircleCard(
    deity: GranthalayDeity,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(80.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp)
    ) {
        AsyncImage(
            model = deity.imageUrl,
            contentDescription = deity.name,
            placeholder = painterResource(id = R.drawable.ic_launcher_logo),
            error = painterResource(id = R.drawable.ic_launcher_logo),
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .border(2.dp, SanatanDeepOrange, CircleShape)
        )
        Spacer(modifier = Modifier.height(5.dp))
        Text(
            text = deity.name,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = SanatanBrown,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            lineHeight = 14.sp
        )
    }
}

@Composable
private fun GranthalaySlideshowCarousel(
    slides: List<com.example.data.GranthalaySlide>,
    onSlideClick: (String) -> Unit
) {
    val pagerState = rememberPagerState(pageCount = { slides.size })
    val scope = rememberCoroutineScope()

    LaunchedEffect(slides.size) {
        if (slides.size > 1) {
            while (true) {
                delay(4200)
                val next = (pagerState.currentPage + 1) % slides.size
                pagerState.animateScrollToPage(next)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
                .clip(RoundedCornerShape(16.dp))
                .border(1.5.dp, Color(0xFFD4AF37), RoundedCornerShape(16.dp))
        ) {
            HorizontalPager(state = pagerState, modifier = Modifier.fillMaxSize()) { page ->
                val slide = slides[page]
                AsyncImage(
                    model = slide.imageUrl,
                    contentDescription = slide.title.ifBlank { "Granthalay Banner" },
                    placeholder = painterResource(id = R.drawable.ic_launcher_logo),
                    error = painterResource(id = R.drawable.ic_launcher_logo),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .clickable { onSlideClick(slide.linkUrl) }
                )
            }

            if (slides.size > 1) {
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(start = 8.dp)
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.45f))
                        .clickable {
                            scope.launch {
                                val prev = (pagerState.currentPage - 1 + slides.size) % slides.size
                                pagerState.animateScrollToPage(prev)
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.ChevronLeft, contentDescription = "Previous", tint = Color.White)
                }

                Box(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = 8.dp)
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.45f))
                        .clickable {
                            scope.launch {
                                val next = (pagerState.currentPage + 1) % slides.size
                                pagerState.animateScrollToPage(next)
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.ChevronRight, contentDescription = "Next", tint = Color.White)
                }
            }
        }

        if (slides.size > 1) {
            Spacer(modifier = Modifier.height(7.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                repeat(slides.size) { i ->
                    val active = i == pagerState.currentPage
                    Box(
                        modifier = Modifier
                            .height(7.dp)
                            .width(if (active) 20.dp else 7.dp)
                            .clip(CircleShape)
                            .background(if (active) Color(0xFF7C191D) else Color(0xFFD6B98C))
                    )
                }
            }
        }
    }
}

@Composable
private fun FormatCtaCard(
    emoji: String,
    label: String,
    bgBrush: Brush,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(bgBrush)
            .border(1.dp, Color(0xFFD4AF37).copy(alpha = 0.7f), RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 11.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = emoji, fontSize = 18.sp)
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = label,
            color = Color.White,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )
    }
}

@Composable
private fun CompactBookGrid(
    books: List<GranthalayBookCard>,
    onBookClick: (GranthalayBookCard) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        for (rowBooks in books.chunked(4)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                for (i in 0 until 4) {
                    val book = rowBooks.getOrNull(i)
                    if (book != null) {
                        GranthalayCompactBookTile(
                            book = book,
                            modifier = Modifier.weight(1f),
                            onClick = { onBookClick(book) }
                        )
                    } else {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun GranthalayDrawerContent(
    onClose: () -> Unit,
    onPortalHome: () -> Unit,
    onOpenSearch: () -> Unit,
    onOpenAllBooks: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenMyBooks: () -> Unit,
    onOpenExternal: (String) -> Unit,
    onShare: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.linearGradient(listOf(Color(0xFF7C191D), Color(0xFF5C1214))))
                .statusBarsPadding()
                .padding(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AsyncImage(
                        model = SanatanApiClient.LOGO_GRANTHALAY,
                        contentDescription = "Granthalay",
                        placeholder = painterResource(id = R.drawable.ic_launcher_logo),
                        error = painterResource(id = R.drawable.ic_launcher_logo),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .border(1.5.dp, Color(0xFFD4AF37), CircleShape)
                    )
                    Column {
                        Text("श्री सनातनम् ग्रंथालय", color = Color(0xFFFEF3C7), fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text("सनातन डिजिटल साहित्य", color = ImperialGoldText, fontSize = 11.sp)
                    }
                }
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.16f))
                        .clickable(onClick = onClose),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.Close, contentDescription = "Close", tint = Color(0xFFFEF3C7))
                }
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(2.dp)
                .background(Color(0xFFD4AF37))
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(vertical = 8.dp)
        ) {
            DrawerRow(Icons.Filled.Home, "🏠 होम (Portal)", onPortalHome)
            DrawerRow(Icons.Filled.Search, "🔍 बुक खोजें", onOpenSearch)
            DrawerRow(Icons.AutoMirrored.Filled.LibraryBooks, "📚 सभी पुस्तकें (All Books)", onOpenAllBooks)
            DrawerRow(Icons.Filled.History, "🕘 Reading History", onOpenHistory)
            DrawerRow(Icons.Filled.ShoppingBag, "🛒 Purchased Books", onOpenMyBooks)
            DrawerRow(Icons.Filled.Info, "📖 ग्रंथालय के बारे में") {
                onOpenExternal(SanatanApiClient.GRANTHALAY_ABOUT_URL)
            }
            DrawerRow(Icons.Filled.Share, "📤 ग्रंथालय शेयर करें", onShare)

            HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp), color = SanatanGoldBorder)

            DrawerRow(Icons.AutoMirrored.Filled.MenuBook, "📘 E-Books", onOpenAllBooks)
            DrawerRow(Icons.Filled.Headphones, "🎧 Audio Books") {
                onOpenExternal("${SanatanApiClient.BASE_URL}/shruti/abooks/")
            }
            DrawerRow(Icons.Filled.VideoLibrary, "🎬 Video Books") {
                onOpenExternal("${SanatanApiClient.BASE_URL}/drishyam/vbooks/")
            }
            DrawerRow(Icons.Filled.Groups, "🙏 देवी-देवता / संगम") {
                onOpenExternal("${SanatanApiClient.BASE_URL}/sangam/")
            }
        }
    }
}

@Composable
private fun DrawerRow(icon: ImageVector, label: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = Color(0xFF7C191D), modifier = Modifier.size(20.dp))
        Text(text = label, color = SanatanTerracotta, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
    }
}
