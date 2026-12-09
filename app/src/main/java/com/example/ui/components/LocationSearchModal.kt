package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.CityLocationItem
import com.example.data.CountryItem
import com.example.data.SanatanApiClient
import com.example.data.TehsilItem
import com.example.ui.theme.CreditGreen
import com.example.ui.theme.SanatanBrown
import com.example.ui.theme.SanatanBrownDark
import com.example.ui.theme.SanatanBrownLight
import com.example.ui.theme.SanatanCream
import com.example.ui.theme.SanatanGoldAccent
import com.example.ui.theme.SanatanGoldBorder
import com.example.ui.theme.SanatanIvory
import com.example.ui.theme.SanatanPillBg
import com.example.ui.theme.SanatanSaffron
import com.example.ui.theme.SanatanVermilion
import kotlinx.coroutines.launch

@Composable
fun LocationSearchDialog(
    apiClient: SanatanApiClient,
    countryName: String,
    stateName: String,
    districtId: Int,
    districtName: String,
    tehsilId: Int,
    tehsilName: String,
    onCitySelected: (CityLocationItem) -> Unit,
    onTehsilSelected: (TehsilItem) -> Unit,
    onCountrySelected: (CountryItem) -> Unit,
    onDismiss: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var activeTab by remember { mutableIntStateOf(0) } // 0: city, 1: tehsil, 2: country

    var cityQuery by remember { mutableStateOf(districtName) }
    var cityResults by remember { mutableStateOf<List<CityLocationItem>>(emptyList()) }
    var cityStatus by remember { mutableStateOf("अपना शहर या ज़िला खोजने के लिए टाइप करें") }

    var tehsilQuery by remember { mutableStateOf("") }
    var tehsilResults by remember { mutableStateOf<List<TehsilItem>>(emptyList()) }
    var tehsilStatus by remember { mutableStateOf("पहले शहर / ज़िला चुनें") }

    var countryQuery by remember { mutableStateOf(countryName) }
    var countryResults by remember { mutableStateOf<List<CountryItem>>(emptyList()) }

    fun loadCities(q: String) {
        if (q.trim().length < 2) {
            cityResults = emptyList()
            cityStatus = "कम से कम 2 अक्षर लिखें..."
            return
        }
        cityStatus = "खोजा जा रहा है..."
        scope.launch {
            val res = apiClient.searchCities(q)
            cityResults = res.data.orEmpty()
            cityStatus = if (cityResults.isEmpty()) "कोई शहर/ज़िला नहीं मिला" else ""
        }
    }

    fun loadTehsils(did: Int, q: String) {
        if (did <= 0) {
            tehsilResults = emptyList()
            tehsilStatus = "पहले शहर / ज़िला चुनें"
            return
        }
        tehsilStatus = "तहसील लोड हो रही है..."
        scope.launch {
            val res = apiClient.searchTehsils(did, q)
            tehsilResults = res.data.orEmpty()
            tehsilStatus = if (tehsilResults.isEmpty()) "कोई तहसील नहीं मिली" else ""
        }
    }

    fun loadCountries(q: String) {
        scope.launch {
            val res = apiClient.searchCountries(q)
            countryResults = res.data.orEmpty()
        }
    }

    LaunchedEffect(Unit) {
        if (districtName.length >= 2) loadCities(districtName)
        if (districtId > 0) loadTehsils(districtId, "")
        loadCountries(countryName)
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(Color(0xFFFFFDF6))
                .border(2.dp, SanatanGoldBorder, RoundedCornerShape(28.dp))
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SanatanPillBg)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "📍 स्थान चुनें (शहर / ज़िला / तहसील)",
                        color = SanatanBrown,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.5.sp
                    )
                    Text(
                        text = "खोजें और सिलेक्ट करें • राज्य स्वतः जुड़ जाएगा",
                        color = SanatanBrownLight,
                        fontSize = 11.sp
                    )
                }
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                        .border(1.dp, SanatanGoldBorder, CircleShape)
                        .clickable(onClick = onDismiss),
                    contentAlignment = Alignment.Center
                ) {
                    Text("✕", color = SanatanBrown, fontWeight = FontWeight.Bold)
                }
            }

            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Tabs
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(SanatanCream)
                        .border(1.dp, SanatanGoldBorder, RoundedCornerShape(14.dp))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    listOf("1. शहर / ज़िला", "2. तहसील", "3. देश").forEachIndexed { idx, label ->
                        val active = activeTab == idx
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (active) Brush.horizontalGradient(listOf(SanatanSaffron, SanatanVermilion))
                                    else Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))
                                )
                                .clickable {
                                    activeTab = idx
                                    if (idx == 1) loadTehsils(districtId, tehsilQuery)
                                    if (idx == 2) loadCountries(countryQuery)
                                }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                color = if (active) Color.White else SanatanBrown,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // Selected Summary Strip
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFFFFF9E6))
                        .border(1.dp, SanatanGoldAccent, RoundedCornerShape(14.dp))
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    SummaryRow("देश:", countryName.ifBlank { "—" })
                    SummaryRow("राज्य:", stateName.ifBlank { "—" })
                    SummaryRow("शहर / ज़िला:", districtName.ifBlank { "—" })
                    SummaryRow("तहसील:", tehsilName.ifBlank { "—" })
                }

                // Tab Panels
                when (activeTab) {
                    0 -> {
                        OutlinedTextField(
                            value = cityQuery,
                            onValueChange = {
                                cityQuery = it
                                loadCities(it)
                            },
                            placeholder = { Text("शहर या ज़िला लिखें (जैसे Gwalior)...", fontSize = 12.5.sp) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = SanatanVermilion,
                                unfocusedBorderColor = SanatanGoldBorder,
                                focusedContainerColor = Color.White,
                                unfocusedContainerColor = Color.White
                            )
                        )
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 120.dp, max = 210.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color.White)
                                .border(1.dp, SanatanGoldBorder, RoundedCornerShape(14.dp))
                        ) {
                            if (cityResults.isEmpty()) {
                                item {
                                    Text(
                                        text = cityStatus,
                                        color = SanatanBrownLight,
                                        fontSize = 12.sp,
                                        modifier = Modifier.padding(16.dp)
                                    )
                                }
                            } else {
                                items(cityResults) { item ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                onCitySelected(item)
                                                activeTab = 1
                                                tehsilQuery = ""
                                                loadTehsils(item.districtId, "")
                                            }
                                            .padding(horizontal = 14.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(item.city, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = SanatanBrownDark)
                                            Text("राज्य: ${item.state} • ${item.country}", fontSize = 11.sp, color = SanatanBrownLight)
                                        }
                                        Text("चुनें →", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = SanatanVermilion)
                                    }
                                    HorizontalDivider(color = Color(0xFFF5E6C8))
                                }
                            }
                        }
                    }

                    1 -> {
                        OutlinedTextField(
                            value = tehsilQuery,
                            onValueChange = {
                                tehsilQuery = it
                                loadTehsils(districtId, it)
                            },
                            placeholder = { Text("तहसील खोजें...", fontSize = 12.5.sp) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = SanatanVermilion,
                                unfocusedBorderColor = SanatanGoldBorder,
                                focusedContainerColor = Color.White,
                                unfocusedContainerColor = Color.White
                            )
                        )
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 120.dp, max = 210.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color.White)
                                .border(1.dp, SanatanGoldBorder, RoundedCornerShape(14.dp))
                        ) {
                            if (tehsilResults.isEmpty()) {
                                item {
                                    Text(
                                        text = tehsilStatus,
                                        color = SanatanBrownLight,
                                        fontSize = 12.sp,
                                        modifier = Modifier.padding(16.dp)
                                    )
                                }
                            } else {
                                items(tehsilResults) { item ->
                                    val sel = tehsilId == item.id
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(if (sel) Color(0xFFFFF6DA) else Color.White)
                                            .clickable { onTehsilSelected(item) }
                                            .padding(horizontal = 14.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(item.nameEn, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = SanatanBrownDark)
                                        Text(
                                            text = if (sel) "✓ चयनित" else "चुनें →",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (sel) CreditGreen else SanatanVermilion
                                        )
                                    }
                                    HorizontalDivider(color = Color(0xFFF5E6C8))
                                }
                            }
                        }
                    }

                    2 -> {
                        OutlinedTextField(
                            value = countryQuery,
                            onValueChange = {
                                countryQuery = it
                                loadCountries(it)
                            },
                            placeholder = { Text("देश खोजें (जैसे India)...", fontSize = 12.5.sp) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = SanatanVermilion,
                                unfocusedBorderColor = SanatanGoldBorder,
                                focusedContainerColor = Color.White,
                                unfocusedContainerColor = Color.White
                            )
                        )
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 120.dp, max = 210.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color.White)
                                .border(1.dp, SanatanGoldBorder, RoundedCornerShape(14.dp))
                        ) {
                            items(countryResults) { item ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onCountrySelected(item) }
                                        .padding(horizontal = 14.dp, vertical = 11.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(item.nameEn, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = SanatanBrownDark)
                                    Text(item.phoneCode, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = SanatanBrownLight)
                                }
                                HorizontalDivider(color = Color(0xFFF5E6C8))
                            }
                        }
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SanatanCream)
                    .padding(12.dp)
            ) {
                GlossySaffronButton(
                    text = "✓ स्थान सेव करें",
                    onClick = onDismiss,
                    height = 46.dp,
                    testTag = "location_save_button"
                )
            }
        }
    }
}

@Composable
private fun SummaryRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, color = SanatanBrownLight)
        Text(value, fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = SanatanBrownDark)
    }
}
