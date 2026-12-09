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
import androidx.compose.material.icons.filled.Lock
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
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.GranthalayAllBookItem
import com.example.data.GranthalaySubPagesRepository
import com.example.data.SanatanApiClient
import com.example.ui.theme.Bhagwa
import com.example.ui.theme.CreditGreen
import com.example.ui.theme.CreditGreenBg
import com.example.ui.theme.ImperialGoldText
import com.example.ui.theme.PortalCream
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.SanatanBrown
import com.example.ui.theme.SanatanBrownLight
import com.example.ui.theme.SanatanCard
import com.example.ui.theme.SanatanCream
import com.example.ui.theme.SanatanGoldBorder
import com.example.ui.theme.SanatanPillBg
import com.example.ui.theme.SanatanTerracotta

private enum class AccessFilter(val label: String) {
    ALL("सभी पुस्तकें"),
    UNLOCKED("✓ फ़्री / अनलॉक"),
    LOCKED("🔒 फ़ीचर्ड प्रीमियम बुक्स")
}

@Composable
fun GranthalayAllBooksScreen(
    apiClient: SanatanApiClient,
    onBack: () -> Unit,
    onOpenGranthalayHome: () -> Unit,
    onOpenSearch: () -> Unit,
    onOpenPortalHome: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenReader: (String) -> Unit,
    onOpenBookDetail: (String) -> Unit
) {
    val repo = remember(apiClient) { GranthalaySubPagesRepository(apiClient) }

    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var books by remember { mutableStateOf<List<GranthalayAllBookItem>>(emptyList()) }
    var query by remember { mutableStateOf("") }
    var newestFirst by remember { mutableStateOf(true) }
    var accessFilter by remember { mutableStateOf(AccessFilter.ALL) }
    var reloadNonce by remember { mutableIntStateOf(0) }

    LaunchedEffect(reloadNonce) {
        isLoading = true
        errorMessage = null
        val res = repo.fetchAllBooks()
        if (res.ok && res.data != null) {
            books = res.data
        } else {
            errorMessage = res.message.ifBlank { "Unable to load books" }
        }
        isLoading = false
    }

    val filteredBooks = remember(books, query, newestFirst, accessFilter) {
        val q = query.trim().lowercase()
        val matching = books.filter { b ->
            val matchQ = q.isEmpty() ||
                b.title.lowercase().contains(q) ||
                b.code.lowercase().contains(q) ||
                b.authors.lowercase().contains(q) ||
                b.searchHay.lowercase().contains(q)
            val matchAccess = when (accessFilter) {
                AccessFilter.ALL -> true
                AccessFilter.UNLOCKED -> b.isUnlocked || b.isFree || b.isPurchased
                AccessFilter.LOCKED -> !b.isUnlocked && !b.isFree && !b.isPurchased
            }
            matchQ && matchAccess
        }
        if (newestFirst) {
            matching.sortedByDescending { it.createdTs }
        } else {
            matching.sortedBy { it.createdTs }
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
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.25f))
                                .border(1.dp, RoyalGold, CircleShape)
                                .clickable(onClick = onBack)
                                .testTag("gl_allbooks_back_btn"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = ImperialGoldText,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Text(
                            text = "सभी पुस्तकें",
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(Color.Black.copy(alpha = 0.3f))
                            .border(1.dp, RoyalGold, RoundedCornerShape(999.dp))
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = "${filteredBooks.size} पुस्तकें",
                            color = ImperialGoldText,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Search Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp)
                        .height(42.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(Color.White)
                        .border(1.5.dp, RoyalGold, RoundedCornerShape(999.dp))
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Filled.Search, contentDescription = null, tint = GranthalayMaroonMid, modifier = Modifier.size(18.dp))
                    Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                        if (query.isEmpty()) {
                            Text("पुस्तक नाम, लेखक या कोड खोजें...", fontSize = 12.5.sp, color = SanatanBrownLight)
                        }
                        BasicTextField(
                            value = query,
                            onValueChange = { query = it },
                            singleLine = true,
                            cursorBrush = SolidColor(Bhagwa),
                            textStyle = TextStyle(color = GranthalayMaroonDark, fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold),
                            modifier = Modifier.fillMaxWidth().testTag("gl_allbooks_search_input")
                        )
                    }
                    if (query.isNotEmpty()) {
                        Icon(
                            Icons.Filled.Close,
                            contentDescription = "Clear",
                            tint = SanatanBrownLight,
                            modifier = Modifier.size(18.dp).clickable { query = "" }
                        )
                    }
                }

                // Sort Strip (New First / Last First) + Access Filter Chips
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        SortTogglePill("नई पहले (New First)", newestFirst) { newestFirst = true }
                    }
                    item {
                        SortTogglePill("लास्ट वाली पहले (Last First)", !newestFirst) { newestFirst = false }
                    }
                    items(AccessFilter.entries) { af ->
                        val sel = af == accessFilter
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(if (sel) RoyalGold else Color.Black.copy(alpha = 0.28f))
                                .border(1.dp, if (sel) Color.White else RoyalGold.copy(alpha = 0.6f), RoundedCornerShape(999.dp))
                                .clickable { accessFilter = af }
                                .padding(horizontal = 12.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = af.label,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (sel) GranthalayMaroonDark else Color.White
                            )
                        }
                    }
                }
            }
        },
        bottomBar = {
            GranthalayBottomNavBar(
                activeTab = "books",
                onGranthalayHome = onOpenGranthalayHome,
                onSearch = onOpenSearch,
                onPortalHome = onOpenPortalHome,
                onHistory = onOpenHistory,
                onAllBooks = { reloadNonce++ }
            )
        }
    ) { innerPadding ->
        when {
            isLoading -> {
                Box(modifier = Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Bhagwa)
                }
            }
            errorMessage != null -> {
                Column(
                    modifier = Modifier.fillMaxSize().padding(innerPadding).padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(errorMessage.orEmpty(), color = GranthalayMaroonMid, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(onClick = { reloadNonce++ }, colors = ButtonDefaults.buttonColors(containerColor = Bhagwa)) {
                        Text("पुनः प्रयास करें", color = Color.White)
                    }
                }
            }
            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(innerPadding),
                    contentPadding = PaddingValues(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (filteredBooks.isEmpty()) {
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
                                Text("कोई पुस्तक नहीं मिली", fontWeight = FontWeight.Bold, color = GranthalayMaroonDark)
                            }
                        }
                    } else {
                        items(filteredBooks, key = { it.slug + it.id }) { book ->
                            AllBooksLineItem(
                                book = book,
                                onClick = {
                                    if (book.isUnlocked || book.isFree || book.isPurchased) {
                                        onOpenReader(book.slug)
                                    } else {
                                        onOpenBookDetail(book.slug)
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SortTogglePill(label: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(if (selected) Color.White else Color.Black.copy(alpha = 0.25f))
            .border(1.dp, if (selected) RoyalGold else RoyalGold.copy(alpha = 0.5f), RoundedCornerShape(999.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 11.dp, vertical = 5.dp)
    ) {
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = if (selected) GranthalayMaroonDark else Color.White
        )
    }
}

@Composable
private fun AllBooksLineItem(
    book: GranthalayAllBookItem,
    onClick: () -> Unit
) {
    val unlocked = book.isUnlocked || book.isFree || book.isPurchased
    val borderColor = if (unlocked) SanatanGoldBorder else Color(0xFFD4AF37)
    val bgBrush = if (unlocked) {
        Brush.verticalGradient(listOf(Color.White, Color.White))
    } else {
        Brush.linearGradient(listOf(Color(0xFFFFFBEB), Color(0xFFFEF3C7)))
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(bgBrush)
            .border(1.5.dp, borderColor, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(11.dp)
            .testTag("gl_allbook_row_${book.slug}")
    ) {
        if (!unlocked) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(GranthalayMaroonMid)
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "🔒 फ़ीचर्ड प्रीमियम बुक्स",
                    color = ImperialGoldText,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = "₹${book.price.toInt()}",
                    color = Color.White,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp, 76.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(SanatanCream),
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    model = book.imageUrl,
                    contentDescription = book.title,
                    placeholder = painterResource(id = R.drawable.ic_launcher_logo),
                    error = painterResource(id = R.drawable.ic_launcher_logo),
                    contentScale = ContentScale.Crop,
                    modifier = if (unlocked) Modifier.fillMaxSize() else Modifier.fillMaxSize().blur(4.dp)
                )
                if (!unlocked) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.45f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Filled.Lock,
                            contentDescription = "Locked",
                            tint = ImperialGoldText,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = book.title,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.sp,
                    color = GranthalayMaroonDark,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (book.authors.isNotBlank()) {
                    Text(
                        text = book.authors,
                        fontSize = 11.5.sp,
                        color = SanatanBrown,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (book.code.isNotBlank()) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(SanatanPillBg)
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(book.code, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = GranthalayMaroonMid)
                        }
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(if (unlocked) CreditGreenBg else Color(0xFFFDE68A))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = when {
                                book.isPurchased -> "✓ खरीदी गई • पढ़ें →"
                                book.isFree -> "✓ निःशुल्क • पढ़ें →"
                                else -> "अनलॉक करें →"
                            },
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (unlocked) CreditGreen else GranthalayMaroonDark
                        )
                    }
                }
            }
        }
    }
}
