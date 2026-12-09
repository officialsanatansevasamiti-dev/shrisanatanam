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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.LibraryBooks
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.GranthalayBookCard
import com.example.data.GranthalayDeity
import com.example.data.HeaderUserSummary
import com.example.data.SanatanApiClient
import com.example.ui.theme.CinzelFontFamily
import com.example.ui.theme.CreditGreen
import com.example.ui.theme.ImperialGoldLine
import com.example.ui.theme.ImperialGoldSoft
import com.example.ui.theme.ImperialGoldText
import com.example.ui.theme.ImperialNavDeep
import com.example.ui.theme.ImperialNavRed
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.SanatanBrown
import com.example.ui.theme.SanatanCard
import com.example.ui.theme.SanatanCream
import com.example.ui.theme.SanatanDeepOrange
import com.example.ui.theme.SanatanGoldBorder
import com.example.ui.theme.SanatanTerracotta

val GranthalayMaroonDark = Color(0xFF3B0710)
val GranthalayMaroonMid = Color(0xFF6D161B)
val GranthalaySaffron = Color(0xFF8C2409)

@Composable
fun GranthalayBottomNavBar(
    activeTab: String, // "home", "search", "history", "books"
    onGranthalayHome: () -> Unit,
    onSearch: () -> Unit,
    onPortalHome: () -> Unit,
    onHistory: () -> Unit,
    onAllBooks: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Brush.verticalGradient(listOf(ImperialNavRed, ImperialNavDeep)))
            .navigationBarsPadding()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.5.dp)
                .background(ImperialGoldSoft)
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(66.dp)
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            GranthalayNavTab(
                icon = Icons.Filled.Home,
                label = "होमपेज",
                active = activeTab == "home",
                onClick = onGranthalayHome,
                testTag = "gl_nav_home"
            )
            GranthalayNavTab(
                icon = Icons.Filled.Search,
                label = "खोज",
                active = activeTab == "search",
                onClick = onSearch,
                testTag = "gl_nav_search"
            )

            // Center Elevated Sanatanam Medallion
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .offset(y = (-12).dp)
                    .clickable(onClick = onPortalHome)
                    .padding(horizontal = 4.dp)
                    .testTag("gl_nav_sanatanam")
            ) {
                Box(
                    modifier = Modifier
                        .size(50.dp)
                        .clip(CircleShape)
                        .background(SanatanCard)
                        .border(2.dp, RoyalGold, CircleShape)
                        .padding(2.dp),
                    contentAlignment = Alignment.Center
                ) {
                    AsyncImage(
                        model = SanatanApiClient.LOGO_SANATANAM_CIRCLE,
                        contentDescription = "सनातनम",
                        placeholder = painterResource(id = R.drawable.ic_launcher_logo),
                        error = painterResource(id = R.drawable.ic_launcher_logo),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "सनातनम",
                    color = ImperialGoldText,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }

            GranthalayNavTab(
                icon = Icons.Filled.History,
                label = "हिस्ट्री",
                active = activeTab == "history",
                onClick = onHistory,
                testTag = "gl_nav_history"
            )
            GranthalayNavTab(
                icon = Icons.AutoMirrored.Filled.LibraryBooks,
                label = "ऑल बुक्स",
                active = activeTab == "books",
                onClick = onAllBooks,
                testTag = "gl_nav_books"
            )
        }
    }
}

@Composable
private fun GranthalayNavTab(
    icon: ImageVector,
    label: String,
    active: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 6.dp)
            .testTag(testTag)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (active) ImperialGoldText else ImperialGoldSoft.copy(alpha = 0.78f),
            modifier = Modifier.size(21.dp)
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            color = if (active) ImperialGoldText else ImperialGoldSoft.copy(alpha = 0.78f),
            fontSize = 10.sp,
            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
        )
    }
}

@Composable
fun GranthalayBookImperialHeader(
    headerUser: HeaderUserSummary,
    onBack: () -> Unit,
    onOpenDashboard: () -> Unit
) {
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
                modifier = Modifier.weight(1f, fill = false)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.28f))
                        .border(1.dp, RoyalGold, CircleShape)
                        .clickable(onClick = onBack)
                        .testTag("gl_book_back_btn"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = ImperialGoldText,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(SanatanCard)
                        .border(1.5.dp, RoyalGold, CircleShape)
                        .padding(2.dp)
                ) {
                    AsyncImage(
                        model = SanatanApiClient.LOGO_GRANTHALAY,
                        contentDescription = "Granthalay",
                        placeholder = painterResource(id = R.drawable.ic_launcher_logo),
                        error = painterResource(id = R.drawable.ic_launcher_logo),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                    )
                }

                Column {
                    Text(
                        text = "GRANTHALAY",
                        fontFamily = CinzelFontFamily,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = ImperialGoldText,
                        maxLines = 1
                    )
                    Text(
                        text = "Shri Sanatanam",
                        fontSize = 10.5.sp,
                        color = ImperialGoldSoft,
                        maxLines = 1
                    )
                }
            }

            Row(
                modifier = Modifier
                    .widthIn(max = 148.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.30f))
                    .border(1.2.dp, ImperialGoldLine, CircleShape)
                    .clickable(onClick = onOpenDashboard)
                    .padding(start = 4.dp, end = 10.dp, top = 4.dp, bottom = 4.dp)
                    .testTag("gl_header_profile_pill"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                AsyncImage(
                    model = headerUser.photoUrl,
                    contentDescription = headerUser.displayName,
                    placeholder = painterResource(id = R.drawable.ic_launcher_logo),
                    error = painterResource(id = R.drawable.ic_launcher_logo),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .border(1.dp, ImperialGoldText, CircleShape)
                )
                Column {
                    Text(
                        text = headerUser.displayName,
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = headerUser.caption,
                        color = ImperialGoldSoft,
                        fontSize = 9.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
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
}

@Composable
fun GranthalayHorizontalBookCard(
    book: GranthalayBookCard,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .width(136.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(SanatanCard)
            .border(1.dp, SanatanGoldBorder, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(8.dp)
            .testTag("gl_book_card_${book.slug}")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(166.dp)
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
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(6.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(if (book.isFree) CreditGreen else GranthalayMaroonMid)
                    .padding(horizontal = 7.dp, vertical = 3.dp)
            ) {
                Text(
                    text = book.priceLabel,
                    color = Color.White,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        Spacer(modifier = Modifier.height(7.dp))
        Text(
            text = book.title,
            fontSize = 12.5.sp,
            fontWeight = FontWeight.Bold,
            color = SanatanTerracotta,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            lineHeight = 16.sp
        )
        if (book.authorOrSub.isNotBlank()) {
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = book.authorOrSub,
                fontSize = 10.5.sp,
                color = SanatanBrown,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun GranthalayCompactBookTile(
    book: GranthalayBookCard,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(SanatanCard)
            .border(1.dp, SanatanGoldBorder, RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(4.dp)
            .testTag("gl_mini_book_${book.slug}"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        AsyncImage(
            model = book.coverUrl,
            contentDescription = book.title,
            placeholder = painterResource(id = R.drawable.ic_launcher_logo),
            error = painterResource(id = R.drawable.ic_launcher_logo),
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .height(92.dp)
                .clip(RoundedCornerShape(7.dp))
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = book.title,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            color = SanatanTerracotta,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            lineHeight = 13.sp
        )
    }
}

@Composable
fun GranthalayDeityScrollRow(
    title: String,
    deities: List<GranthalayDeity>,
    onOpenDeity: (GranthalayDeity) -> Unit
) {
    if (deities.isEmpty()) return
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = title,
            fontSize = 16.sp,
            fontWeight = FontWeight.ExtraBold,
            color = GranthalayMaroonDark,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
        )
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(deities, key = { it.profileUrl }) { deity ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .width(82.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onOpenDeity(deity) }
                        .padding(vertical = 4.dp)
                ) {
                    AsyncImage(
                        model = deity.imageUrl,
                        contentDescription = deity.name,
                        placeholder = painterResource(id = R.drawable.ic_launcher_logo),
                        error = painterResource(id = R.drawable.ic_launcher_logo),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(66.dp)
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
                        textAlign = TextAlign.Center,
                        lineHeight = 14.sp
                    )
                }
            }
        }
    }
}
