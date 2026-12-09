package com.example.ui.screens.granthalay

import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.FormatListBulleted
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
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
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.GranthalayBookReaderMeta
import com.example.data.GranthalayReaderBlock
import com.example.data.GranthalayReaderData
import com.example.data.GranthalaySubPagesRepository
import com.example.data.SanatanApiClient
import com.example.ui.theme.Bhagwa
import com.example.ui.theme.ImperialGoldText
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.SanatanBrown
import com.example.ui.theme.SanatanCard
import com.example.ui.theme.SanatanCream
import com.example.ui.theme.SanatanGoldBorder
import kotlinx.coroutines.launch
import java.util.Locale

private data class TocHeadingEntry(
    val blockIndex: Int,
    val level: Int, // 1..4
    val title: String,
    val hasChildren: Boolean,
    val parentIndices: List<Int>
)

@Composable
fun GranthalayReaderScreen(
    slug: String,
    apiClient: SanatanApiClient,
    onBackToDetail: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val repo = remember(apiClient) { GranthalaySubPagesRepository(apiClient) }

    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var readerData by remember {
        mutableStateOf(
            GranthalayReaderData(
                meta = GranthalayBookReaderMeta(slug = slug, title = slug.replace("-", " "))
            )
        )
    }

    var darkTheme by remember { mutableStateOf(false) }
    var horizontalMode by remember { mutableStateOf(false) }
    var fontSizeSp by remember { mutableFloatStateOf(17f) }
    var speechRate by remember { mutableFloatStateOf(1.0f) }
    var activeBlockIdx by remember { mutableIntStateOf(0) }
    var isSpeaking by remember { mutableStateOf(false) }
    var tocDrawerOpen by remember { mutableStateOf(false) }
    var reloadNonce by remember { mutableIntStateOf(0) }

    val listState = rememberLazyListState()
    val expandedHeadings = remember { mutableStateMapOf<Int, Boolean>() }

    // Android native TextToSpeech
    var ttsReady by remember { mutableStateOf(false) }
    val ttsRef = remember { mutableStateOf<TextToSpeech?>(null) }

    LaunchedEffect(slug, reloadNonce) {
        isLoading = true
        errorMessage = null
        val res = repo.fetchBookReader(slug)
        if (res.ok && res.data != null) {
            readerData = res.data
            if (res.data.canReadBook && res.data.blocks.isNotEmpty()) {
                repo.recordReadingProgress(context, res.data.meta, 0, res.data.blocks.size)
            }
        } else {
            errorMessage = res.message.ifBlank { "Unable to open reader" }
        }
        isLoading = false
    }

    DisposableEffect(readerData.langTag) {
        var engine: TextToSpeech? = null
        engine = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val loc = Locale.forLanguageTag(readerData.langTag.ifBlank { "hi-IN" })
                engine?.language = loc
                ttsReady = true
            }
        }
        ttsRef.value = engine
        onDispose {
            try {
                engine.stop()
                engine.shutdown()
            } catch (_: Exception) {
            }
            ttsRef.value = null
            ttsReady = false
        }
    }

    fun stopSpeaking() {
        isSpeaking = false
        try {
            ttsRef.value?.stop()
        } catch (_: Exception) {
        }
    }

    fun speakFrom(index: Int) {
        val blocks = readerData.blocks
        if (blocks.isEmpty() || index !in blocks.indices) {
            stopSpeaking()
            return
        }
        val engine = ttsRef.value
        if (engine == null || !ttsReady) {
            activeBlockIdx = index
            return
        }
        activeBlockIdx = index
        isSpeaking = true
        engine.setSpeechRate(speechRate)
        engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {}
            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
                scope.launch { isSpeaking = false }
            }
            override fun onError(utteranceId: String?, errorCode: Int) {
                scope.launch { isSpeaking = false }
            }

            override fun onDone(utteranceId: String?) {
                scope.launch {
                    val idxDone = utteranceId?.removePrefix("blk_")?.toIntOrNull()
                    if (isSpeaking && idxDone != null && idxDone + 1 < readerData.blocks.size) {
                        val nextIdx = idxDone + 1
                        speakFrom(nextIdx)
                        if (!horizontalMode) {
                            listState.animateScrollToItem(nextIdx)
                        }
                        repo.recordReadingProgress(context, readerData.meta, nextIdx, readerData.blocks.size)
                    } else {
                        isSpeaking = false
                    }
                }
            }
        })
        engine.speak(blocks[index].text, TextToSpeech.QUEUE_FLUSH, null, "blk_$index")
        scope.launch {
            repo.recordReadingProgress(context, readerData.meta, index, blocks.size)
        }
    }

    // Build collapsible TOC tree (H1 -> H2 -> H3 -> H4) matching read.php
    val tocEntries = remember(readerData.blocks) {
        val headings = readerData.blocks.mapNotNull { blk ->
            val lvl = when (blk.tag) {
                "h1" -> 1
                "h2" -> 2
                "h3" -> 3
                "h4" -> 4
                else -> null
            }
            if (lvl != null) Triple(blk.index, lvl, blk.text) else null
        }
        val stack = mutableListOf<Pair<Int, Int>>() // level, blockIndex
        headings.mapIndexed { i, (blkIdx, lvl, title) ->
            while (stack.isNotEmpty() && stack.last().first >= lvl) {
                stack.removeAt(stack.lastIndex)
            }
            val parents = stack.map { it.second }
            val hasChild = (i + 1 < headings.size) && headings[i + 1].second > lvl
            stack.add(lvl to blkIdx)
            TocHeadingEntry(
                blockIndex = blkIdx,
                level = lvl,
                title = title,
                hasChildren = hasChild,
                parentIndices = parents
            )
        }
    }

    val pageChunks = remember(readerData.blocks) {
        readerData.blocks.chunked(6)
    }
    val pagerState = rememberPagerState(pageCount = { pageChunks.size.coerceAtLeast(1) })

    val visibleFirstIdx by remember {
        derivedStateOf { listState.firstVisibleItemIndex }
    }
    LaunchedEffect(visibleFirstIdx, horizontalMode) {
        if (!horizontalMode && !isSpeaking && readerData.canReadBook && readerData.blocks.isNotEmpty()) {
            activeBlockIdx = visibleFirstIdx.coerceIn(0, readerData.blocks.lastIndex)
            repo.recordReadingProgress(context, readerData.meta, activeBlockIdx, readerData.blocks.size)
        }
    }
    LaunchedEffect(pagerState.currentPage, horizontalMode) {
        if (horizontalMode && readerData.canReadBook && readerData.blocks.isNotEmpty()) {
            val idx = (pagerState.currentPage * 6).coerceIn(0, readerData.blocks.lastIndex)
            activeBlockIdx = idx
            repo.recordReadingProgress(context, readerData.meta, idx, readerData.blocks.size)
        }
    }

    val readerBg = if (darkTheme) Color(0xFF140F0D) else Color(0xFFFDF9F0)
    val readerText = if (darkTheme) Color(0xFFF6E9D7) else Color(0xFF23160D)
    val headingColor = if (darkTheme) Color(0xFFFCD34D) else Color(0xFF7C191D)
    val subbarBg = if (darkTheme) Color(0xFF241915) else Color(0xFFFFF7ED)

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            containerColor = readerBg,
            topBar = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    // Sticky Maroon-Gold Cover+Title+Code+TOC Header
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
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            AsyncImage(
                                model = readerData.meta.imageUrl,
                                contentDescription = readerData.meta.title,
                                placeholder = painterResource(id = R.drawable.ic_launcher_logo),
                                error = painterResource(id = R.drawable.ic_launcher_logo),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(36.dp, 46.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .border(1.dp, RoyalGold, RoundedCornerShape(6.dp))
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = readerData.meta.title,
                                    color = Color.White,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                    if (readerData.meta.bookCode.isNotBlank()) {
                                        Text(
                                            text = readerData.meta.bookCode,
                                            color = ImperialGoldText,
                                            fontSize = 10.5.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    if (readerData.blocks.isNotEmpty()) {
                                        val pct = (((activeBlockIdx + 1).toFloat() / readerData.blocks.size) * 100).toInt().coerceIn(0, 100)
                                        Text("• $pct%", color = Color.White.copy(alpha = 0.85f), fontSize = 10.5.sp, fontWeight = FontWeight.SemiBold)
                                    }
                                }
                            }
                            if (tocEntries.isNotEmpty()) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color.Black.copy(alpha = 0.28f))
                                        .border(1.dp, RoyalGold, RoundedCornerShape(10.dp))
                                        .clickable { tocDrawerOpen = true }
                                        .testTag("gl_reader_toc_btn"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Filled.Menu, contentDescription = "अनुक्रमणिका", tint = ImperialGoldText, modifier = Modifier.size(20.dp))
                                }
                            }
                        }
                        Box(modifier = Modifier.fillMaxWidth().height(1.5.dp).background(RoyalGold))
                    }

                    // Reader Subbar: Scroll Mode, Theme, Speech Rate, Detail Back
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(subbarBg)
                            .border(0.5.dp, SanatanGoldBorder)
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            SubbarActionPill(
                                label = if (horizontalMode) "↔️ Left-Right" else "↕️ Up-Down",
                                dark = darkTheme,
                                onClick = { horizontalMode = !horizontalMode }
                            )
                            SubbarActionPill(
                                label = if (darkTheme) "☀️ Light" else "🌙 Dark",
                                dark = darkTheme,
                                onClick = { darkTheme = !darkTheme }
                            )
                            SubbarActionPill(
                                label = "${speechRate}x",
                                dark = darkTheme,
                                onClick = {
                                    speechRate = when (speechRate) {
                                        0.75f -> 1.0f
                                        1.0f -> 1.25f
                                        1.25f -> 1.5f
                                        1.5f -> 1.8f
                                        else -> 0.75f
                                    }
                                    if (isSpeaking) speakFrom(activeBlockIdx)
                                }
                            )
                        }
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(GranthalayMaroonMid)
                                .clickable {
                                    stopSpeaking()
                                    onBackToDetail()
                                }
                                .padding(horizontal = 9.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, tint = Color.White, modifier = Modifier.size(13.dp))
                            Text("Detail", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            },
            bottomBar = {
                if (readerData.canReadBook && readerData.blocks.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(GranthalayMaroonDark)
                            .navigationBarsPadding()
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        ReaderBottomIconButton(Icons.Filled.ChevronLeft, "Previous") {
                            val prev = (activeBlockIdx - 1).coerceAtLeast(0)
                            activeBlockIdx = prev
                            scope.launch {
                                if (horizontalMode) pagerState.animateScrollToPage(prev / 6) else listState.animateScrollToItem(prev)
                            }
                            if (isSpeaking) speakFrom(prev)
                        }
                        ReaderBottomTextButton("A-") {
                            fontSizeSp = (fontSizeSp - 1.5f).coerceAtLeast(13f)
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(if (isSpeaking) Color(0xFFB91C1C) else RoyalGold)
                                .clickable {
                                    if (isSpeaking) stopSpeaking() else speakFrom(activeBlockIdx)
                                }
                                .padding(horizontal = 18.dp, vertical = 8.dp)
                                .testTag("gl_reader_tts_btn"),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(
                                    imageVector = if (isSpeaking) Icons.Filled.Stop else Icons.AutoMirrored.Filled.VolumeUp,
                                    contentDescription = if (isSpeaking) "Stop Audio" else "Read Aloud",
                                    tint = if (isSpeaking) Color.White else GranthalayMaroonDark,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = if (isSpeaking) "रोकें" else "सुनें",
                                    color = if (isSpeaking) Color.White else GranthalayMaroonDark,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                        ReaderBottomTextButton("A+") {
                            fontSizeSp = (fontSizeSp + 1.5f).coerceAtMost(28f)
                        }
                        ReaderBottomIconButton(Icons.Filled.ChevronRight, "Next") {
                            val next = (activeBlockIdx + 1).coerceAtMost(readerData.blocks.lastIndex)
                            activeBlockIdx = next
                            scope.launch {
                                if (horizontalMode) pagerState.animateScrollToPage(next / 6) else listState.animateScrollToItem(next)
                            }
                            if (isSpeaking) speakFrom(next)
                        }
                    }
                }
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
                        Text(errorMessage.orEmpty(), color = headingColor, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(onClick = { reloadNonce++ }, colors = ButtonDefaults.buttonColors(containerColor = Bhagwa)) {
                            Text("पुनः प्रयास करें", color = Color.White)
                        }
                    }
                }
                !readerData.canReadBook -> {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(innerPadding).padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(68.dp)
                                .clip(CircleShape)
                                .background(GranthalayMaroonMid)
                                .border(2.dp, RoyalGold, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.Lock, contentDescription = null, tint = ImperialGoldText, modifier = Modifier.size(32.dp))
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "यह प्रीमियम ग्रंथ लॉक है",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = headingColor
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        if (readerData.priceLabel.isNotBlank()) {
                            Text("मूल्य: ${readerData.priceLabel}", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Bhagwa)
                        }
                        Text(
                            text = "पूर्ण ग्रंथ पढ़ने के लिए पुस्तक विवरण पृष्ठ से इसे अनलॉक करें।",
                            fontSize = 13.sp,
                            color = readerText.copy(alpha = 0.8f),
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(18.dp))
                        Button(
                            onClick = onBackToDetail,
                            colors = ButtonDefaults.buttonColors(containerColor = GranthalayMaroonMid),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("🛒 पुस्तक विवरण / खरीद पृष्ठ खोलें", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                readerData.blocks.isEmpty() -> {
                    Box(modifier = Modifier.fillMaxSize().padding(innerPadding).padding(24.dp), contentAlignment = Alignment.Center) {
                        Text("पुस्तक की सामग्री उपलब्ध नहीं है।", color = readerText, fontWeight = FontWeight.SemiBold)
                    }
                }
                horizontalMode -> {
                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier.fillMaxSize().padding(innerPadding)
                    ) { page ->
                        val chunk = pageChunks[page]
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            chunk.forEach { block ->
                                ReaderBlockView(
                                    block = block,
                                    isSpeakingHere = isSpeaking && activeBlockIdx == block.index,
                                    fontSizeSp = fontSizeSp,
                                    readerText = readerText,
                                    headingColor = headingColor,
                                    darkTheme = darkTheme,
                                    onTap = { speakFrom(block.index) }
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "पृष्ठ ${page + 1} / ${pageChunks.size}",
                                fontSize = 11.5.sp,
                                color = readerText.copy(alpha = 0.6f),
                                modifier = Modifier.align(Alignment.CenterHorizontally)
                            )
                        }
                    }
                }
                else -> {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize().padding(innerPadding),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        itemsIndexed(readerData.blocks, key = { _, b -> b.id }) { _, block ->
                            ReaderBlockView(
                                block = block,
                                isSpeakingHere = isSpeaking && activeBlockIdx == block.index,
                                fontSizeSp = fontSizeSp,
                                readerText = readerText,
                                headingColor = headingColor,
                                darkTheme = darkTheme,
                                onTap = { speakFrom(block.index) }
                            )
                        }
                    }
                }
            }
        }

        // Collapsible Hierarchical TOC Drawer (H1 -> H2 -> H3 -> H4)
        AnimatedVisibility(visible = tocDrawerOpen, enter = fadeIn(), exit = fadeOut()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.55f))
                    .clickable { tocDrawerOpen = false }
            )
        }
        AnimatedVisibility(
            visible = tocDrawerOpen,
            enter = slideInHorizontally(initialOffsetX = { it }),
            exit = slideOutHorizontally(targetOffsetX = { it }),
            modifier = Modifier.align(Alignment.CenterEnd)
        ) {
            Surface(
                modifier = Modifier.width(305.dp).fillMaxHeight(),
                color = if (darkTheme) Color(0xFF1F1612) else Color.White,
                shadowElevation = 14.dp
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(GranthalayMaroonMid)
                            .statusBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.AutoMirrored.Filled.FormatListBulleted, contentDescription = null, tint = ImperialGoldText)
                            Text("अनुक्रमणिका (TOC)", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                        }
                        Icon(
                            Icons.Filled.Close,
                            contentDescription = "Close TOC",
                            tint = Color.White,
                            modifier = Modifier.clickable { tocDrawerOpen = false }
                        )
                    }

                    val tocTextColor = if (darkTheme) Color(0xFFF6E9D7) else SanatanBrown
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        itemsIndexed(tocEntries) { _, entry ->
                            val isVisible = entry.parentIndices.all { pIdx ->
                                expandedHeadings[pIdx] ?: true
                            }
                            if (isVisible) {
                                val isExpanded = expandedHeadings[entry.blockIndex] ?: true
                                val indent = ((entry.level - 1) * 14).dp
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(start = indent)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(
                                            if (activeBlockIdx == entry.blockIndex) RoyalGold.copy(alpha = 0.25f) else Color.Transparent
                                        )
                                        .clickable {
                                            tocDrawerOpen = false
                                            activeBlockIdx = entry.blockIndex
                                            scope.launch {
                                                if (horizontalMode) {
                                                    pagerState.animateScrollToPage(entry.blockIndex / 6)
                                                } else {
                                                    listState.animateScrollToItem(entry.blockIndex)
                                                }
                                            }
                                            if (isSpeaking) speakFrom(entry.blockIndex)
                                        }
                                        .padding(horizontal = 8.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (entry.hasChildren) {
                                        Icon(
                                            imageVector = if (isExpanded) Icons.Filled.KeyboardArrowDown else Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                            contentDescription = "Toggle subheadings",
                                            tint = headingColor,
                                            modifier = Modifier
                                                .size(20.dp)
                                                .clickable {
                                                    expandedHeadings[entry.blockIndex] = !isExpanded
                                                }
                                        )
                                    } else {
                                        Spacer(modifier = Modifier.width(8.dp))
                                    }
                                    Text(
                                        text = entry.title,
                                        color = if (entry.level <= 2) headingColor else tocTextColor,
                                        fontWeight = if (entry.level <= 2) FontWeight.Bold else FontWeight.Medium,
                                        fontSize = when (entry.level) {
                                            1 -> 13.5.sp
                                            2 -> 12.8.sp
                                            else -> 12.sp
                                        },
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SubbarActionPill(label: String, dark: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(if (dark) Color(0xFF3A2821) else Color.White)
            .border(1.dp, if (dark) RoyalGold.copy(alpha = 0.5f) else SanatanGoldBorder, RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 5.dp)
    ) {
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = if (dark) ImperialGoldText else GranthalayMaroonDark
        )
    }
}

@Composable
private fun ReaderBottomIconButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    cd: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.14f))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = cd, tint = ImperialGoldText)
    }
}

@Composable
private fun ReaderBottomTextButton(text: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.14f))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(text, color = ImperialGoldText, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
    }
}

@Composable
private fun ReaderBlockView(
    block: GranthalayReaderBlock,
    isSpeakingHere: Boolean,
    fontSizeSp: Float,
    readerText: Color,
    headingColor: Color,
    darkTheme: Boolean,
    onTap: () -> Unit
) {
    val highlightBg = when {
        isSpeakingHere && darkTheme -> Color(0xFF3F2E14)
        isSpeakingHere -> Color(0xFFFEF3C7)
        block.tag == "quote" && darkTheme -> Color(0xFF221A14)
        block.tag == "quote" -> Color(0xFFFFF8E8)
        else -> Color.Transparent
    }
    val borderStroke = when {
        isSpeakingHere -> BorderStroke(1.5.dp, RoyalGold)
        block.tag == "quote" -> BorderStroke(1.dp, SanatanGoldBorder)
        else -> null
    }

    val modifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(10.dp))
        .background(highlightBg)
        .let { if (borderStroke != null) it.border(borderStroke, RoundedCornerShape(10.dp)) else it }
        .clickable(onClick = onTap)
        .padding(horizontal = if (highlightBg == Color.Transparent) 2.dp else 10.dp, vertical = 6.dp)

    Box(modifier = modifier) {
        when (block.tag) {
            "h1" -> Text(
                text = block.text,
                color = headingColor,
                fontSize = (fontSizeSp + 6f).sp,
                fontWeight = FontWeight.ExtraBold,
                lineHeight = (fontSizeSp + 14f).sp
            )
            "h2" -> Text(
                text = block.text,
                color = headingColor,
                fontSize = (fontSizeSp + 3.5f).sp,
                fontWeight = FontWeight.ExtraBold,
                lineHeight = (fontSizeSp + 11f).sp
            )
            "h3", "h4" -> Text(
                text = block.text,
                color = headingColor.copy(alpha = 0.92f),
                fontSize = (fontSizeSp + 1.5f).sp,
                fontWeight = FontWeight.Bold,
                lineHeight = (fontSizeSp + 9f).sp
            )
            "quote" -> Text(
                text = "❝ ${block.text} ❞",
                color = if (darkTheme) Color(0xFFFDE68A) else GranthalayMaroonMid,
                fontSize = fontSizeSp.sp,
                fontStyle = FontStyle.Italic,
                fontWeight = FontWeight.Medium,
                lineHeight = (fontSizeSp * 1.6f).sp
            )
            "list" -> Text(
                text = "• ${block.text}",
                color = readerText,
                fontSize = fontSizeSp.sp,
                lineHeight = (fontSizeSp * 1.6f).sp
            )
            else -> Text(
                text = block.text,
                color = readerText,
                fontSize = fontSizeSp.sp,
                lineHeight = (fontSizeSp * 1.65f).sp
            )
        }
    }
}
