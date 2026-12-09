package com.example.ui.screens.granthalay

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.GranthalayMyBooksData
import com.example.data.GranthalayPurchasedBookItem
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

@Composable
fun GranthalayMyBooksScreen(
    apiClient: SanatanApiClient,
    onBack: () -> Unit,
    onOpenGranthalayHome: () -> Unit,
    onOpenSearch: () -> Unit,
    onOpenPortalHome: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenAllBooks: () -> Unit,
    onOpenReader: (String) -> Unit,
    onOpenBookDetail: (String) -> Unit
) {
    val repo = remember(apiClient) { GranthalaySubPagesRepository(apiClient) }

    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var data by remember { mutableStateOf(GranthalayMyBooksData()) }
    var query by remember { mutableStateOf("") }
    var recentOnly by remember { mutableStateOf(false) }
    var reloadNonce by remember { mutableIntStateOf(0) }

    LaunchedEffect(reloadNonce) {
        isLoading = true
        errorMessage = null
        val res = repo.fetchMyPurchasedBooks()
        if (res.ok && res.data != null) {
            data = res.data
        } else {
            errorMessage = res.message.ifBlank { "Unable to load purchased books" }
        }
        isLoading = false
    }

    val thirtyDaysAgoSec = remember { (System.currentTimeMillis() / 1000L) - (30L * 24 * 60 * 60) }
    val filtered = remember(data.books, query, recentOnly, thirtyDaysAgoSec) {
        val q = query.trim().lowercase()
        data.books.filter { b ->
            val matchQ = q.isEmpty() ||
                b.title.lowercase().contains(q) ||
                b.code.lowercase().contains(q) ||
                b.searchHay.lowercase().contains(q)
            val matchR = !recentOnly || b.purchasedTs >= thirtyDaysAgoSec
            matchQ && matchR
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
                                .testTag("gl_mybooks_back_btn"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = ImperialGoldText)
                        }
                        Text(
                            text = "खरीदी गई पुस्तकें",
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }

                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(Color.Black.copy(alpha = 0.28f))
                            .border(1.dp, RoyalGold, RoundedCornerShape(999.dp))
                            .clickable(onClick = onOpenHistory)
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Filled.History, contentDescription = null, tint = ImperialGoldText, modifier = Modifier.size(14.dp))
                        Text("इतिहास", color = ImperialGoldText, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                    }
                }

                // Search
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
                            Text("खरीदी पुस्तक खोजें...", fontSize = 12.5.sp, color = SanatanBrownLight)
                        }
                        BasicTextField(
                            value = query,
                            onValueChange = { query = it },
                            singleLine = true,
                            cursorBrush = SolidColor(Bhagwa),
                            textStyle = TextStyle(color = GranthalayMaroonDark, fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold),
                            modifier = Modifier.fillMaxWidth()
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

                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SortTogglePillChip("सभी पुस्तकें", !recentOnly) { recentOnly = false }
                    SortTogglePillChip("हाल ही में खरीदी (30 दिन)", recentOnly) { recentOnly = true }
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
                onAllBooks = onOpenAllBooks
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
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            MyBooksSummaryBox("कुल खरीदी गई पुस्तकें", "${data.books.size}", Modifier.weight(1f))
                            MyBooksSummaryBox("कुल स्वीकृत भुगतान", "₹${data.totalSpent.toInt()}", Modifier.weight(1f))
                        }
                    }

                    if (!data.isLoggedIn) {
                        item {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(SanatanCard)
                                    .border(1.5.dp, SanatanGoldBorder, RoundedCornerShape(16.dp))
                                    .padding(22.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "अपनी खरीदी गई पुस्तकें देखने के लिए कृपया लॉगिन करें।",
                                    fontWeight = FontWeight.Bold,
                                    color = GranthalayMaroonDark,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    } else if (filtered.isEmpty()) {
                        item {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(SanatanCard)
                                    .border(1.5.dp, SanatanGoldBorder, RoundedCornerShape(16.dp))
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(Icons.Filled.ShoppingBag, contentDescription = null, tint = GranthalaySaffron, modifier = Modifier.size(44.dp))
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "अभी तक कोई पुस्तक नहीं खरीदी गई है।",
                                    fontWeight = FontWeight.ExtraBold,
                                    color = GranthalayMaroonDark
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Button(onClick = onOpenAllBooks, colors = ButtonDefaults.buttonColors(containerColor = GranthalayMaroonMid)) {
                                    Text("📚 पुस्तकें खोजें", color = Color.White, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    } else {
                        items(filtered, key = { it.slug + it.id }) { item ->
                            PurchasedBookRowCard(
                                item = item,
                                onReadNow = { onOpenReader(item.slug) },
                                onDetail = { onOpenBookDetail(item.slug) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SortTogglePillChip(label: String, active: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(if (active) RoyalGold else Color.Black.copy(alpha = 0.25f))
            .border(1.dp, if (active) Color.White else RoyalGold.copy(alpha = 0.6f), RoundedCornerShape(999.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 5.dp)
    ) {
        Text(
            text = label,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.Bold,
            color = if (active) GranthalayMaroonDark else Color.White
        )
    }
}

@Composable
private fun MyBooksSummaryBox(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(SanatanCard)
            .border(1.5.dp, SanatanGoldBorder, RoundedCornerShape(14.dp))
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(value, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = GranthalayMaroonMid)
        Spacer(modifier = Modifier.height(3.dp))
        Text(label, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = SanatanBrownLight, textAlign = TextAlign.Center)
    }
}

@Composable
private fun PurchasedBookRowCard(
    item: GranthalayPurchasedBookItem,
    onReadNow: () -> Unit,
    onDetail: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White)
            .border(1.5.dp, SanatanGoldBorder, RoundedCornerShape(16.dp))
            .padding(12.dp)
            .testTag("gl_purchased_card_${item.slug}")
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = item.imageUrl,
                contentDescription = item.title,
                placeholder = painterResource(id = R.drawable.ic_launcher_logo),
                error = painterResource(id = R.drawable.ic_launcher_logo),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(58.dp, 78.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(SanatanCream)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.title,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.5.sp,
                    color = GranthalayMaroonDark,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (item.code.isNotBlank()) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(SanatanPillBg)
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(item.code, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = GranthalayMaroonMid)
                        }
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(CreditGreenBg)
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = if (item.paidAmount > 0.0) "✓ ₹${item.paidAmount.toInt()} भुगतान स्वीकृत" else "✓ स्वीकृत",
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = CreditGreen
                        )
                    }
                }
                if (item.purchasedAt.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("खरीद तिथि: ${item.purchasedAt}", fontSize = 11.sp, color = SanatanBrownLight)
                }
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = onReadNow,
                colors = ButtonDefaults.buttonColors(containerColor = CreditGreen),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.weight(1.3f).height(44.dp)
            ) {
                Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("पढ़ना शुरू करें", color = Color.White, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
            }
            OutlinedButton(
                onClick = onDetail,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, SanatanGoldBorder),
                modifier = Modifier.weight(0.7f).height(44.dp)
            ) {
                Text("विवरण", color = GranthalayMaroonDark, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
