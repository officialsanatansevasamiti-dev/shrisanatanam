package com.example.ui.screens.granthalay

import android.content.Intent
import android.net.Uri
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
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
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
import com.example.data.GranthalayRepository
import com.example.data.SanatanApiClient
import com.example.ui.theme.Bhagwa
import com.example.ui.theme.ImperialGoldText
import com.example.ui.theme.PortalCream
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.SanatanBrown
import com.example.ui.theme.SanatanBrownLight
import com.example.ui.theme.SanatanCard
import com.example.ui.theme.SanatanCream
import com.example.ui.theme.SanatanDeepOrange
import com.example.ui.theme.SanatanGoldBorder
import com.example.ui.theme.SanatanTerracotta
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun GranthalayDashboardScreen(
    apiClient: SanatanApiClient,
    onBackToPortal: () -> Unit,
    onOpenBook: (String) -> Unit,
    onOpenSearch: () -> Unit,
    onOpenScanner: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val repo = remember(apiClient) { GranthalayRepository(apiClient) }
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)

    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var data by remember { mutableStateOf(GranthalayDashboardData()) }
    var reloadNonce by remember { mutableStateOf(0) }

    fun openExternal(url: String) {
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

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = SanatanCard,
                modifier = Modifier.width(300.dp)
            ) {
                GranthalayDrawerContent(
                    onClose = { scope.launch { drawerState.close() } },
                    onPortalHome = {
                        scope.launch { drawerState.close() }
                        onBackToPortal()
                    },
                    onOpenSearch = {
                        scope.launch { drawerState.close() }
                        onOpenSearch()
                    },
                    onOpenExternal = { url ->
                        scope.launch { drawerState.close() }
                        openExternal(url)
                    },
                    onShare = {
                        scope.launch { drawerState.close() }
                        shareGranthalay()
                    }
                )
            }
        }
    ) {
        Scaffold(
            containerColor = PortalCream,
            topBar = {
                // Sticky Maroon-Gold Top Search Bar (index.php)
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

                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.25f))
                                .border(1.dp, RoyalGold, CircleShape)
                                .clickable { scope.launch { drawerState.open() } }
                                .testTag("gl_drawer_menu_btn"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Menu,
                                contentDescription = "Menu",
                                tint = ImperialGoldText,
                                modifier = Modifier.size(22.dp)
                            )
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
                    onHistory = { openExternal(SanatanApiClient.GRANTHALAY_HISTORY_URL) },
                    onAllBooks = { openExternal(SanatanApiClient.GRANTHALAY_ALL_BOOKS_URL) }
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
                    contentPadding = PaddingValues(bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    if (errorMessage != null) {
                        item {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(SanatanCard)
                                    .border(1.dp, SanatanGoldBorder, RoundedCornerShape(16.dp))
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

                    // 1. Slideshow Carousel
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

                    // 2. Three Format CTA Cards
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            FormatCtaCard(
                                emoji = "📖",
                                label = "E-Books",
                                bgBrush = Brush.linearGradient(listOf(GranthalayMaroonMid, GranthalaySaffron)),
                                modifier = Modifier.weight(1f),
                                onClick = { openExternal(SanatanApiClient.GRANTHALAY_ALL_BOOKS_URL) }
                            )
                            FormatCtaCard(
                                emoji = "🎧",
                                label = "Audio Books",
                                bgBrush = Brush.linearGradient(listOf(Color(0xFF0F766E), Color(0xFF0D9488))),
                                modifier = Modifier.weight(1f),
                                onClick = { openExternal("${SanatanApiClient.BASE_URL}/shruti/abooks/") }
                            )
                            FormatCtaCard(
                                emoji = "🎬",
                                label = "Video Books",
                                bgBrush = Brush.linearGradient(listOf(Color(0xFF9A3412), Color(0xFFEA580C))),
                                modifier = Modifier.weight(1f),
                                onClick = { openExternal("${SanatanApiClient.BASE_URL}/drishyam/vbooks/") }
                            )
                        }
                    }

                    // 3. Featured Books
                    if (data.featuredBooks.isNotEmpty()) {
                        item {
                            BookHorizontalSection(
                                title = "⭐ Featured Books",
                                actionText = "सभी देखें →",
                                books = data.featuredBooks,
                                onActionClick = { openExternal(SanatanApiClient.GRANTHALAY_ALL_BOOKS_URL) },
                                onBookClick = { onOpenBook(it.slug) }
                            )
                        }
                    }

                    // 4. Male & Female Deities
                    if (data.maleDeities.isNotEmpty()) {
                        item {
                            GranthalayDeityScrollRow(
                                title = "🔱 Male Deities",
                                deities = data.maleDeities,
                                onOpenDeity = { openExternal(it.profileUrl) }
                            )
                        }
                    }
                    if (data.femaleDeities.isNotEmpty()) {
                        item {
                            GranthalayDeityScrollRow(
                                title = "🪷 Female Deities",
                                deities = data.femaleDeities,
                                onOpenDeity = { openExternal(it.profileUrl) }
                            )
                        }
                    }

                    // 5. Following Authors' Books (4-col compact grid)
                    if (data.followingBooks.isNotEmpty()) {
                        item {
                            CompactFourColumnSection(
                                title = "📌 जिन लेखकों को आप फ़ॉलो करते हैं उनकी पुस्तकें",
                                books = data.followingBooks,
                                onBookClick = { onOpenBook(it.slug) }
                            )
                        }
                    }

                    // 6. Purchased Books (Your Books 4-col compact grid)
                    if (data.purchasedBooks.isNotEmpty()) {
                        item {
                            CompactFourColumnSection(
                                title = "🛒 Your Books (खरीदी गई पुस्तकें)",
                                books = data.purchasedBooks,
                                onBookClick = { onOpenBook(it.slug) }
                            )
                        }
                    }

                    // 7. Author Blocks
                    if (data.authorBlocks.isNotEmpty()) {
                        item {
                            Text(
                                text = "✍️ लेखक एवं उनकी पुस्तकें",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = GranthalayMaroonDark,
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }
                        items(data.authorBlocks, key = { it.name + it.username }) { author ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(SanatanCard)
                                    .border(1.dp, SanatanGoldBorder, RoundedCornerShape(16.dp))
                                    .padding(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        modifier = Modifier.weight(1f)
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
                                                .border(1.5.dp, SanatanDeepOrange, CircleShape)
                                        )
                                        Column {
                                            Text(
                                                text = author.name,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 14.sp,
                                                color = SanatanTerracotta,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            if (author.username.isNotBlank()) {
                                                Text(
                                                    text = "@${author.username}",
                                                    fontSize = 11.sp,
                                                    color = SanatanBrownLight
                                                )
                                            }
                                        }
                                    }
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(999.dp))
                                            .background(SanatanCream)
                                            .border(1.dp, SanatanGoldBorder, RoundedCornerShape(999.dp))
                                            .clickable { openExternal(author.profileUrl) }
                                            .padding(horizontal = 12.dp, vertical = 6.dp)
                                    ) {
                                        Text(
                                            text = "View",
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = GranthalayMaroonMid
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

                    // 8. Category Sections
                    if (data.categorySections.isNotEmpty()) {
                        items(data.categorySections, key = { it.title }) { sec ->
                            BookHorizontalSection(
                                title = "📂 ${sec.title}",
                                actionText = if (sec.viewAllUrl.isNotBlank()) "सभी →" else "",
                                books = sec.books,
                                onActionClick = { if (sec.viewAllUrl.isNotBlank()) openExternal(sec.viewAllUrl) },
                                onBookClick = { onOpenBook(it.slug) }
                            )
                        }
                    }
                }
            }
        }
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
            .padding(top = 10.dp, start = 14.dp, end = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(185.dp)
                .clip(RoundedCornerShape(16.dp))
                .border(1.5.dp, RoyalGold, RoundedCornerShape(16.dp))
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
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                repeat(slides.size) { i ->
                    val active = i == pagerState.currentPage
                    Box(
                        modifier = Modifier
                            .height(7.dp)
                            .width(if (active) 20.dp else 7.dp)
                            .clip(CircleShape)
                            .background(if (active) GranthalayMaroonMid else Color(0xFFD6B98C))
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
            .border(1.dp, RoyalGold.copy(alpha = 0.7f), RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = emoji, fontSize = 20.sp)
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            color = Color.White,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )
    }
}

@Composable
private fun BookHorizontalSection(
    title: String,
    actionText: String,
    books: List<GranthalayBookCard>,
    onActionClick: () -> Unit,
    onBookClick: (GranthalayBookCard) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                fontSize = 16.sp,
                fontWeight = FontWeight.ExtraBold,
                color = GranthalayMaroonDark,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            if (actionText.isNotBlank()) {
                Text(
                    text = actionText,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = GranthalaySaffron,
                    modifier = Modifier.clickable(onClick = onActionClick)
                )
            }
        }
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(books, key = { it.slug }) { book ->
                GranthalayHorizontalBookCard(book = book, onClick = { onBookClick(book) })
            }
        }
    }
}

@Composable
private fun CompactFourColumnSection(
    title: String,
    books: List<GranthalayBookCard>,
    onBookClick: (GranthalayBookCard) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(SanatanCard)
            .border(1.dp, SanatanGoldBorder, RoundedCornerShape(16.dp))
            .padding(12.dp)
    ) {
        Text(
            text = title,
            fontSize = 14.5.sp,
            fontWeight = FontWeight.ExtraBold,
            color = GranthalayMaroonDark
        )
        Spacer(modifier = Modifier.height(10.dp))
        CompactBookGrid(books = books, onBookClick = onBookClick)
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
    onOpenExternal: (String) -> Unit,
    onShare: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SanatanCard)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(GranthalayMaroonDark, GranthalayMaroonMid)))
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
                            .border(1.5.dp, RoyalGold, CircleShape)
                    )
                    Column {
                        Text("श्री सनातनम् ग्रंथालय", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text("सनातन डिजिटल साहित्य", color = ImperialGoldText, fontSize = 11.sp)
                    }
                }
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.14f))
                        .clickable(onClick = onClose),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.Close, contentDescription = "Close", tint = Color.White)
                }
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(vertical = 8.dp)
        ) {
            DrawerRow(Icons.Filled.Home, "🏠 होम (Portal)", onPortalHome)
            DrawerRow(Icons.Filled.Search, "🔍 बुक खोजें", onOpenSearch)
            DrawerRow(Icons.AutoMirrored.Filled.LibraryBooks, "📚 सभी पुस्तकें") {
                onOpenExternal(SanatanApiClient.GRANTHALAY_ALL_BOOKS_URL)
            }
            DrawerRow(Icons.Filled.History, "🕘 Reading History") {
                onOpenExternal(SanatanApiClient.GRANTHALAY_HISTORY_URL)
            }
            DrawerRow(Icons.Filled.ShoppingBag, "🛒 Purchased Books") {
                onOpenExternal("${SanatanApiClient.GRANTHALAY_URL}purchased.php")
            }
            DrawerRow(Icons.Filled.Info, "📖 ग्रंथालय के बारे में") {
                onOpenExternal(SanatanApiClient.GRANTHALAY_ABOUT_URL)
            }
            DrawerRow(Icons.Filled.Share, "📤 ग्रंथालय शेयर करें", onShare)

            HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp), color = SanatanGoldBorder)

            DrawerRow(Icons.AutoMirrored.Filled.MenuBook, "📘 E-Books") {
                onOpenExternal(SanatanApiClient.GRANTHALAY_ALL_BOOKS_URL)
            }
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
        Icon(imageVector = icon, contentDescription = null, tint = GranthalayMaroonMid, modifier = Modifier.size(20.dp))
        Text(text = label, color = SanatanTerracotta, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
    }
}
