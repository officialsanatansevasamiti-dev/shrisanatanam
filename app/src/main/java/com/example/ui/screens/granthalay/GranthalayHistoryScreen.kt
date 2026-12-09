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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.platform.LocalContext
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
import com.example.data.GranthalayHistoryEntry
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
import java.util.Calendar

private enum class HistoryFilter(val label: String) {
    ALL("सभी"),
    TODAY("आज"),
    WEEK("7 दिन"),
    ACTIVE("जारी"),
    DONE("पूर्ण")
}

@Composable
fun GranthalayHistoryScreen(
    apiClient: SanatanApiClient,
    onBack: () -> Unit,
    onOpenGranthalayHome: () -> Unit,
    onOpenSearch: () -> Unit,
    onOpenPortalHome: () -> Unit,
    onOpenAllBooks: () -> Unit,
    onOpenReader: (String) -> Unit
) {
    val context = LocalContext.current
    val repo = remember(apiClient) { GranthalaySubPagesRepository(apiClient) }

    var isLoading by remember { mutableStateOf(true) }
    var entries by remember { mutableStateOf<List<GranthalayHistoryEntry>>(emptyList()) }
    var query by remember { mutableStateOf("") }
    var activeFilter by remember { mutableStateOf(HistoryFilter.ALL) }
    var showClearDialog by remember { mutableStateOf(false) }
    var reloadNonce by remember { mutableIntStateOf(0) }

    LaunchedEffect(reloadNonce) {
        isLoading = true
        val res = repo.fetchReadingHistory(context)
        if (res.ok && res.data != null) {
            entries = res.data
        }
        isLoading = false
    }

    val startOfTodayMs = remember {
        Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }
    val sevenDaysAgoMs = remember(startOfTodayMs) { startOfTodayMs - (6L * 24 * 60 * 60 * 1000) }

    val totalCount = entries.size
    val todayCount = remember(entries, startOfTodayMs) {
        entries.count { it.timestampMs >= startOfTodayMs }
    }
    val completedCount = remember(entries) {
        entries.count { it.completed || it.progress >= 100 }
    }

    val filtered = remember(entries, query, activeFilter, startOfTodayMs, sevenDaysAgoMs) {
        val q = query.trim().lowercase()
        entries.filter { e ->
            val matchQ = q.isEmpty() ||
                e.title.lowercase().contains(q) ||
                e.code.lowercase().contains(q)
            val matchF = when (activeFilter) {
                HistoryFilter.ALL -> true
                HistoryFilter.TODAY -> e.timestampMs >= startOfTodayMs
                HistoryFilter.WEEK -> e.timestampMs >= sevenDaysAgoMs
                HistoryFilter.ACTIVE -> !e.completed && e.progress < 100
                HistoryFilter.DONE -> e.completed || e.progress >= 100
            }
            matchQ && matchF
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
                                .testTag("gl_hist_back_btn"),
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
                            text = "पढ़ने का इतिहास",
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }

                    if (entries.isNotEmpty()) {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(Color.Black.copy(alpha = 0.28f))
                                .border(1.dp, RoyalGold.copy(alpha = 0.7f), RoundedCornerShape(999.dp))
                                .clickable { showClearDialog = true }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                                .testTag("gl_hist_clear_btn"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                Icons.Filled.DeleteSweep,
                                contentDescription = "साफ़ करें",
                                tint = ImperialGoldText,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = "साफ़ करें",
                                color = ImperialGoldText,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // Search pill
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
                            Text("पुस्तक का नाम या कोड खोजें...", fontSize = 12.5.sp, color = SanatanBrownLight)
                        }
                        BasicTextField(
                            value = query,
                            onValueChange = { query = it },
                            singleLine = true,
                            cursorBrush = SolidColor(Bhagwa),
                            textStyle = TextStyle(color = GranthalayMaroonDark, fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold),
                            modifier = Modifier.fillMaxWidth().testTag("gl_hist_search_input")
                        )
                    }
                    if (query.isNotEmpty()) {
                        Icon(
                            Icons.Filled.Close,
                            contentDescription = "Clear search",
                            tint = SanatanBrownLight,
                            modifier = Modifier.size(18.dp).clickable { query = "" }
                        )
                    }
                }

                // Filter chips strip
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(HistoryFilter.entries) { f ->
                        val selected = f == activeFilter
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(if (selected) RoyalGold else Color.Black.copy(alpha = 0.28f))
                                .border(1.dp, if (selected) Color.White else RoyalGold.copy(alpha = 0.6f), RoundedCornerShape(999.dp))
                                .clickable { activeFilter = f }
                                .padding(horizontal = 12.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = f.label,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (selected) GranthalayMaroonDark else Color.White
                            )
                        }
                    }
                }
            }
        },
        bottomBar = {
            GranthalayBottomNavBar(
                activeTab = "history",
                onGranthalayHome = onOpenGranthalayHome,
                onSearch = onOpenSearch,
                onPortalHome = onOpenPortalHome,
                onHistory = { reloadNonce++ },
                onAllBooks = onOpenAllBooks
            )
        }
    ) { innerPadding ->
        if (isLoading) {
            Box(
                modifier = Modifier.fillMaxSize().padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Bhagwa)
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(innerPadding),
                contentPadding = PaddingValues(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // 3-column Stats Strip
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        HistoryStatBox("कुल पढ़ी गई", totalCount.toString(), Modifier.weight(1f))
                        HistoryStatBox("आज पढ़ी गई", todayCount.toString(), Modifier.weight(1f))
                        HistoryStatBox("पूर्ण (100%)", completedCount.toString(), Modifier.weight(1f))
                    }
                }

                if (filtered.isEmpty()) {
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 24.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(SanatanCard)
                                .border(1.5.dp, SanatanGoldBorder, RoundedCornerShape(18.dp))
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                Icons.Filled.History,
                                contentDescription = null,
                                tint = GranthalaySaffron,
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = if (entries.isEmpty()) "अभी तक कोई पढ़ने का इतिहास नहीं है" else "खोज के अनुसार कोई पुस्तक नहीं मिली",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 15.sp,
                                color = GranthalayMaroonDark,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "ग्रंथालय में कोई भी पुस्तक खोलकर पढ़ें — आपकी प्रगति यहाँ सुरक्षित रहेगी।",
                                fontSize = 12.5.sp,
                                color = SanatanBrownLight,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            Button(
                                onClick = onOpenAllBooks,
                                colors = ButtonDefaults.buttonColors(containerColor = GranthalayMaroonMid),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("📚 सभी पुस्तकें देखें", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                } else {
                    items(filtered, key = { it.id + it.slug }) { item ->
                        HistoryEntryCard(
                            entry = item,
                            onOpen = {
                                if (item.slug.isNotBlank()) onOpenReader(item.slug)
                            },
                            onRemove = {
                                repo.removeLocalHistoryEntry(context, item.id, item.slug)
                                entries = entries.filterNot { it.id == item.id }
                            }
                        )
                    }
                }
            }
        }
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            containerColor = SanatanCard,
            title = {
                Text("इतिहास साफ़ करें?", fontWeight = FontWeight.ExtraBold, color = GranthalayMaroonDark)
            },
            text = {
                Text("क्या आप डिवाइस में सहेजे गए पढ़ने के पूरे इतिहास को हटाना चाहते हैं?", color = SanatanBrown)
            },
            confirmButton = {
                Button(
                    onClick = {
                        repo.clearLocalHistory(context)
                        entries = emptyList()
                        showClearDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFB91C1C))
                ) {
                    Text("हाँ, साफ़ करें", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text("रद्द करें", color = SanatanBrown)
                }
            }
        )
    }
}

@Composable
private fun HistoryStatBox(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(SanatanCard)
            .border(1.2.dp, SanatanGoldBorder, RoundedCornerShape(14.dp))
            .padding(vertical = 10.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(value, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = GranthalayMaroonMid)
        Spacer(modifier = Modifier.height(2.dp))
        Text(label, fontSize = 10.5.sp, fontWeight = FontWeight.SemiBold, color = SanatanBrownLight, maxLines = 1)
    }
}

@Composable
private fun HistoryEntryCard(
    entry: GranthalayHistoryEntry,
    onOpen: () -> Unit,
    onRemove: () -> Unit
) {
    val isDone = entry.completed || entry.progress >= 100
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White)
            .border(1.2.dp, SanatanGoldBorder, RoundedCornerShape(16.dp))
            .clickable(onClick = onOpen)
            .padding(11.dp)
            .testTag("gl_hist_card_${entry.slug}"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        AsyncImage(
            model = entry.imageUrl,
            contentDescription = entry.title,
            placeholder = painterResource(id = R.drawable.ic_launcher_logo),
            error = painterResource(id = R.drawable.ic_launcher_logo),
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(58.dp, 78.dp)
                .clip(RoundedCornerShape(9.dp))
                .background(SanatanCream)
        )
        Column(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Text(
                    text = entry.title,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.sp,
                    color = GranthalayMaroonDark,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Box(
                    modifier = Modifier
                        .padding(start = 6.dp)
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(SanatanCream)
                        .clickable(onClick = onRemove),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.Close, contentDescription = "Remove", tint = SanatanBrownLight, modifier = Modifier.size(14.dp))
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                if (entry.code.isNotBlank()) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(SanatanPillBg)
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(entry.code, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = GranthalayMaroonMid)
                    }
                }
                if (entry.lastPage.isNotBlank()) {
                    Text(entry.lastPage, fontSize = 11.sp, color = SanatanBrown)
                }
            }
            if (entry.readAtLabel.isNotBlank()) {
                Spacer(modifier = Modifier.height(3.dp))
                Text("📅 ${entry.readAtLabel}", fontSize = 10.5.sp, color = SanatanBrownLight)
            }
            Spacer(modifier = Modifier.height(7.dp))
            LinearProgressIndicator(
                progress = { (entry.progress / 100f).coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(999.dp)),
                color = if (isDone) CreditGreen else Bhagwa,
                trackColor = SanatanCream
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(
                    text = if (isDone) "✓ पूर्ण" else "${entry.progress}% पढ़ा गया",
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isDone) CreditGreen else GranthalaySaffron
                )
                Text(
                    text = "पढ़ना जारी रखें →",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = GranthalayMaroonMid
                )
            }
        }
    }
}
