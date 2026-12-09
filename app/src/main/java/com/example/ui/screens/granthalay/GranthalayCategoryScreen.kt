package com.example.ui.screens.granthalay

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.GranthalayBookCard
import com.example.data.GranthalayCategoryPageData
import com.example.data.GranthalaySubPagesRepository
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
import com.example.ui.theme.SanatanGoldBorder
import com.example.ui.theme.SanatanTerracotta

@Composable
fun GranthalayCategoryScreen(
    initialCatCode: String,
    apiClient: SanatanApiClient,
    onBack: () -> Unit,
    onOpenGranthalayHome: () -> Unit,
    onOpenSearch: () -> Unit,
    onOpenPortalHome: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenAllBooks: () -> Unit,
    onOpenBook: (String) -> Unit
) {
    val repo = remember(apiClient) { GranthalaySubPagesRepository(apiClient) }

    var activeCatCode by remember(initialCatCode) { mutableStateOf(initialCatCode) }
    var formatFilter by remember { mutableStateOf("") } // "", "ebook", "audio", "video"
    var sortKey by remember { mutableStateOf("newest") } // "newest", "free", "price_asc"
    var query by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var data by remember { mutableStateOf(GranthalayCategoryPageData(catCode = initialCatCode)) }
    var reloadNonce by remember { mutableIntStateOf(0) }

    LaunchedEffect(activeCatCode, formatFilter, sortKey, reloadNonce) {
        isLoading = true
        errorMessage = null
        val res = repo.fetchCategoryPage(
            catCode = activeCatCode,
            format = formatFilter,
            sort = sortKey,
            query = query
        )
        if (res.ok && res.data != null) {
            data = res.data
        } else {
            errorMessage = res.message.ifBlank { "Unable to load category" }
        }
        isLoading = false
    }

    val visibleBooks = remember(data.books, query) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) data.books
        else data.books.filter {
            it.title.lowercase().contains(q) || it.authorOrSub.lowercase().contains(q)
        }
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
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.25f))
                                .border(1.dp, RoyalGold, CircleShape)
                                .clickable(onClick = onBack)
                                .testTag("gl_cat_back_btn"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = ImperialGoldText)
                        }
                        Text(
                            text = data.titleHi.ifBlank { activeCatCode },
                            color = Color.White,
                            fontSize = 15.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.25f))
                            .border(1.dp, RoyalGold, CircleShape)
                            .clickable(onClick = onOpenSearch),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Filled.Search, contentDescription = "Search", tint = ImperialGoldText, modifier = Modifier.size(19.dp))
                    }
                }
                Box(modifier = Modifier.fillMaxWidth().height(1.5.dp).background(RoyalGold))
            }
        },
        bottomBar = {
            GranthalayBottomNavBar(
                activeTab = "home",
                onGranthalayHome = onOpenGranthalayHome,
                onSearch = onOpenSearch,
                onPortalHome = onOpenPortalHome,
                onHistory = onOpenHistory,
                onAllBooks = onOpenAllBooks
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 1. Hero Banner (.cat-hero)
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(
                            Brush.linearGradient(listOf(GranthalayMaroonDark, GranthalayMaroonMid, GranthalaySaffron))
                        )
                        .border(1.5.dp, RoyalGold, RoundedCornerShape(18.dp))
                        .padding(16.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.White.copy(alpha = 0.14f))
                                .border(1.dp, RoyalGold, RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(data.icon.ifBlank { "📚" }, fontSize = 24.sp)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = data.titleHi.ifBlank { activeCatCode },
                                color = Color.White,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            if (data.titleEn.isNotBlank()) {
                                Text(data.titleEn, color = ImperialGoldText, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(Color.Black.copy(alpha = 0.35f))
                                .border(1.dp, RoyalGold.copy(alpha = 0.7f), RoundedCornerShape(999.dp))
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text("cat=$activeCatCode", color = ImperialGoldText, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    if (data.description.isNotBlank()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(data.description, color = Color.White.copy(alpha = 0.9f), fontSize = 12.sp, lineHeight = 18.sp)
                    }
                }
            }

            // 2. Category Switcher Chips (.cat-chips-scroll)
            if (data.chips.isNotEmpty()) {
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(data.chips, key = { it.code }) { chip ->
                            val selected = chip.code.equals(activeCatCode, ignoreCase = true)
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(if (selected) GranthalayMaroonMid else SanatanCard)
                                    .border(1.dp, if (selected) RoyalGold else SanatanGoldBorder, RoundedCornerShape(999.dp))
                                    .clickable { activeCatCode = chip.code }
                                    .padding(horizontal = 12.dp, vertical = 7.dp)
                            ) {
                                Text(
                                    text = "${chip.icon} ${chip.titleHi}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selected) Color.White else GranthalayMaroonDark
                                )
                            }
                        }
                    }
                }
            }

            // 3. Filter & Sort Toolbar
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(SanatanCard)
                        .border(1.dp, SanatanGoldBorder, RoundedCornerShape(14.dp))
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(40.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(Color.White)
                            .border(1.dp, SanatanGoldBorder, RoundedCornerShape(999.dp))
                            .padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Filled.Search, contentDescription = null, tint = GranthalayMaroonMid, modifier = Modifier.size(16.dp))
                        Box(modifier = Modifier.weight(1f)) {
                            if (query.isEmpty()) {
                                Text("इस श्रेणी में खोजें...", fontSize = 12.sp, color = SanatanBrownLight)
                            }
                            BasicTextField(
                                value = query,
                                onValueChange = { query = it },
                                singleLine = true,
                                cursorBrush = SolidColor(Bhagwa),
                                textStyle = TextStyle(color = GranthalayMaroonDark, fontSize = 13.sp, fontWeight = FontWeight.SemiBold),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        if (query.isNotEmpty()) {
                            Icon(Icons.Filled.Close, contentDescription = "Clear", tint = SanatanBrownLight, modifier = Modifier.size(16.dp).clickable { query = "" })
                        }
                    }

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        val formatOptions = listOf("" to "सभी फॉर्मेट", "ebook" to "📖 ई-बुक", "audio" to "🎧 ऑडियो", "video" to "🎬 वीडियो")
                        items(formatOptions) { (key, label) ->
                            FilterChipPill(label, formatFilter == key) { formatFilter = key }
                        }
                        val sortOptions = listOf("newest" to "नवीनतम", "free" to "निःशुल्क पहले", "price_asc" to "मूल्य: कम-अधिक")
                        items(sortOptions) { (key, label) ->
                            FilterChipPill(label, sortKey == key) { sortKey = key }
                        }
                    }
                }
            }

            // 4. Content Grid or States
            if (isLoading) {
                item {
                    Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = Bhagwa)
                    }
                }
            } else if (errorMessage != null) {
                item {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(errorMessage.orEmpty(), color = GranthalayMaroonMid, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(onClick = { reloadNonce++ }, colors = ButtonDefaults.buttonColors(containerColor = Bhagwa)) {
                            Text("पुनः प्रयास करें", color = Color.White)
                        }
                    }
                }
            } else if (visibleBooks.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(SanatanCard)
                            .border(1.dp, SanatanGoldBorder, RoundedCornerShape(16.dp))
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("इस श्रेणी में अभी कोई पुस्तक उपलब्ध नहीं है", fontWeight = FontWeight.Bold, color = GranthalayMaroonDark)
                    }
                }
            } else {
                items(visibleBooks.chunked(2)) { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        pair.forEach { bk ->
                            CategoryBookGridCard(
                                book = bk,
                                modifier = Modifier.weight(1f),
                                onClick = { onOpenBook(bk.slug) }
                            )
                        }
                        if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun FilterChipPill(label: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(if (selected) Bhagwa else SanatanCream)
            .border(1.dp, if (selected) Bhagwa else SanatanGoldBorder, RoundedCornerShape(999.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 5.dp)
    ) {
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = if (selected) Color.White else SanatanTerracotta
        )
    }
}

@Composable
private fun CategoryBookGridCard(
    book: GranthalayBookCard,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White)
            .border(1.2.dp, SanatanGoldBorder, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(8.dp)
            .testTag("gl_cat_book_${book.slug}")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(172.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(SanatanCream)
        ) {
            AsyncImage(
                model = book.coverUrl,
                contentDescription = book.title,
                placeholder = painterResource(id = R.drawable.ic_launcher_logo),
                error = painterResource(id = R.drawable.ic_launcher_logo),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            if (book.isFeatured) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(6.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(RoyalGold)
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text("⭐ Featured", fontSize = 9.5.sp, fontWeight = FontWeight.ExtraBold, color = GranthalayMaroonDark)
                }
            }
        }
        Spacer(modifier = Modifier.height(7.dp))
        Text(
            text = book.title,
            fontSize = 13.sp,
            fontWeight = FontWeight.ExtraBold,
            color = GranthalayMaroonDark,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            lineHeight = 16.sp
        )
        if (book.authorOrSub.isNotBlank()) {
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = book.authorOrSub,
                fontSize = 10.5.sp,
                color = SanatanBrownLight,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                lineHeight = 13.sp
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(if (book.isFree) CreditGreen else GranthalayMaroonMid)
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Text(book.priceLabel, color = Color.White, fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
            }
            if (book.originalPriceLabel.isNotBlank() && book.originalPriceLabel != book.priceLabel) {
                Text(
                    text = book.originalPriceLabel,
                    fontSize = 10.5.sp,
                    color = SanatanBrownLight,
                    textDecoration = TextDecoration.LineThrough
                )
            }
        }
    }
}
