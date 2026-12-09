package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.CallMade
import androidx.compose.material.icons.automirrored.filled.CallReceived
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.InrWalletData
import com.example.data.SanatanApiClient
import com.example.data.WalletTransactionItem
import com.example.ui.components.SanatanToastOverlay
import com.example.ui.theme.CreditGreen
import com.example.ui.theme.CreditGreenBg
import com.example.ui.theme.DarkBhagwa
import com.example.ui.theme.DebitRed
import com.example.ui.theme.DebitRedBg
import com.example.ui.theme.LalBan
import com.example.ui.theme.LiveGreen
import com.example.ui.theme.PortalCream
import com.example.ui.theme.SanatanBrown
import com.example.ui.theme.SanatanBrownLight
import com.example.ui.theme.SanatanCard
import com.example.ui.theme.SanatanGoldBorder
import com.example.ui.theme.SanatanTerracotta
import com.example.ui.theme.SinduriBright
import com.example.ui.theme.SinduriMain
import com.example.ui.theme.WalletBorderWarm
import com.example.ui.theme.WalletCreamBg
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private enum class WalletActivePanel {
    NONE,
    ADD_MONEY,
    WITHDRAW_MONEY
}

@Composable
fun InrWalletScreen(
    apiClient: SanatanApiClient,
    lang: String,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val isHi = lang == "hi"

    var wallet by remember { mutableStateOf(InrWalletData()) }
    var isLoading by remember { mutableStateOf(true) }
    var isSubmitting by remember { mutableStateOf(false) }

    var activePanel by remember { mutableStateOf(WalletActivePanel.NONE) }
    var addStep by remember { mutableIntStateOf(1) }
    var addAmount by remember { mutableStateOf("") }
    var addBankingName by remember { mutableStateOf("") }
    var addTransactionId by remember { mutableStateOf("") }
    var agreeAdd by remember { mutableStateOf(false) }

    var wdAmount by remember { mutableStateOf("") }
    var wdBankingName by remember { mutableStateOf("") }
    var wdMobileOrUpi by remember { mutableStateOf("") }
    var agreeWd by remember { mutableStateOf(false) }

    var toastMessage by remember { mutableStateOf<String?>(null) }

    val pulseTransition = rememberInfiniteTransition(label = "live_pulse")
    val liveAlpha by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0.3f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
        label = "live_dot"
    )

    fun showToast(msg: String) {
        scope.launch {
            toastMessage = msg
            delay(3000)
            if (toastMessage == msg) toastMessage = null
        }
    }

    fun openExternal(url: String) {
        if (url.isBlank()) return
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        } catch (_: Exception) {
        }
    }

    fun refreshWallet() {
        isLoading = true
        scope.launch {
            val res = apiClient.fetchInrWalletData()
            isLoading = false
            if (res.ok && res.data != null) {
                wallet = res.data
            } else {
                showToast(res.message.ifBlank { "Unable to refresh wallet" })
            }
        }
    }

    LaunchedEffect(Unit) {
        refreshWallet()
    }

    BackHandler(enabled = true) {
        if (activePanel != WalletActivePanel.NONE) {
            activePanel = WalletActivePanel.NONE
        } else {
            onBack()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PortalCream)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
        ) {
            // Top Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SanatanCard)
                    .border(1.dp, SanatanGoldBorder)
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(WalletCreamBg)
                            .border(1.dp, WalletBorderWarm, CircleShape)
                            .clickable(onClick = onBack)
                            .testTag("wallet_back_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = SanatanTerracotta
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = if (isHi) "INR वॉलेट / INR Wallet" else "INR Wallet",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = SanatanTerracotta
                    )
                }

                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(WalletCreamBg)
                        .border(1.dp, WalletBorderWarm, CircleShape)
                        .clickable { refreshWallet() }
                        .testTag("wallet_refresh_button"),
                    contentAlignment = Alignment.Center
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = LalBan)
                    } else {
                        Icon(Icons.Filled.Refresh, contentDescription = "Refresh", tint = LalBan)
                    }
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Server Flash Banner
                if (wallet.flashOk.isNotBlank()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(CreditGreenBg)
                            .border(1.dp, CreditGreen, RoundedCornerShape(14.dp))
                            .padding(12.dp)
                    ) {
                        Text(text = wallet.flashOk, color = CreditGreen, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
                if (wallet.flashErr.isNotBlank()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(DebitRedBg)
                            .border(1.dp, DebitRed, RoundedCornerShape(14.dp))
                            .padding(12.dp)
                    ) {
                        Text(text = wallet.flashErr, color = DebitRed, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }

                // Live Balance Hero Card (matching inr-wallet.php)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(Brush.linearGradient(listOf(LalBan, SinduriMain, SinduriBright)))
                        .padding(18.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isHi) "उपलब्ध शेष राशि / Available Balance" else "Available Balance",
                            color = Color.White.copy(alpha = 0.90f),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Row(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.22f))
                                .padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .alpha(liveAlpha)
                                    .clip(CircleShape)
                                    .background(LiveGreen)
                            )
                            Text(
                                text = if (isHi) "सक्रिय • Live" else "Live",
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = wallet.balanceFormatted,
                        color = Color.White,
                        fontSize = 34.sp,
                        fontWeight = FontWeight.ExtraBold
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                activePanel = if (activePanel == WalletActivePanel.ADD_MONEY) {
                                    WalletActivePanel.NONE
                                } else {
                                    addStep = 1
                                    WalletActivePanel.ADD_MONEY
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.White,
                                contentColor = LalBan
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("wallet_add_money_button")
                        ) {
                            Text(
                                text = if (isHi) "+ राशि जोड़ें" else "+ Add Money",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.sp
                            )
                        }

                        OutlinedButton(
                            onClick = {
                                activePanel = if (activePanel == WalletActivePanel.WITHDRAW_MONEY) {
                                    WalletActivePanel.NONE
                                } else {
                                    WalletActivePanel.WITHDRAW_MONEY
                                }
                            },
                            border = androidx.compose.foundation.BorderStroke(1.5.dp, Color.White),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = Color.White.copy(alpha = 0.14f),
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("wallet_withdraw_money_button")
                        ) {
                            Text(
                                text = if (isHi) "- राशि निकालें" else "- Withdraw",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.sp
                            )
                        }
                    }
                }

                // Expandable 3-Step Add Money Panel
                AnimatedVisibility(visible = activePanel == WalletActivePanel.ADD_MONEY) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(SanatanCard)
                            .border(1.5.dp, WalletBorderWarm, RoundedCornerShape(20.dp))
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = if (isHi) "राशि जोड़ें (चरण $addStep / 3)" else "Add Money (Step $addStep / 3)",
                            fontSize = 15.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = LalBan
                        )

                        when (addStep) {
                            1 -> {
                                OutlinedTextField(
                                    value = addAmount,
                                    onValueChange = { addAmount = it.filter { ch -> ch.isDigit() || ch == '.' } },
                                    label = { Text(if (isHi) "राशि (₹) *" else "Amount (₹) *") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    singleLine = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("add_money_amount_input")
                                )
                                OutlinedTextField(
                                    value = addBankingName,
                                    onValueChange = { addBankingName = it },
                                    label = { Text(if (isHi) "बैंकिंग नाम *" else "Banking Name *") },
                                    singleLine = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("add_money_banking_name_input")
                                )
                                Button(
                                    onClick = {
                                        val amt = addAmount.toDoubleOrNull() ?: 0.0
                                        if (amt <= 0.0 || addBankingName.isBlank()) {
                                            showToast(if (isHi) "सही राशि व बैंकिंग नाम दर्ज करें" else "Enter valid amount and banking name")
                                        } else {
                                            addStep = 2
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = DarkBhagwa),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth().height(48.dp)
                                ) {
                                    Text(if (isHi) "आगे बढ़ें (QR देखें) →" else "Next (View QR) →", fontWeight = FontWeight.Bold)
                                }
                            }

                            2 -> {
                                Text(
                                    text = if (isHi) "नीचे दिए गए UPI QR पर ₹$addAmount का भुगतान करें:"
                                    else "Scan and pay ₹$addAmount using the official UPI QR below:",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = SanatanTerracotta
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(WalletCreamBg)
                                        .border(1.5.dp, WalletBorderWarm, RoundedCornerShape(16.dp))
                                        .padding(14.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    AsyncImage(
                                        model = SanatanApiClient.WALLET_QR_URL,
                                        contentDescription = "Official UPI QR Code",
                                        placeholder = painterResource(id = R.drawable.shri_sanatanam_icon_1796843192976),
                                        contentScale = ContentScale.Fit,
                                        modifier = Modifier.size(210.dp)
                                    )
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                    OutlinedButton(
                                        onClick = { addStep = 1 },
                                        modifier = Modifier.weight(1f).height(48.dp),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Text(if (isHi) "← पीछे" else "← Back", fontWeight = FontWeight.Bold, color = SanatanTerracotta)
                                    }
                                    Button(
                                        onClick = { addStep = 3 },
                                        colors = ButtonDefaults.buttonColors(containerColor = DarkBhagwa),
                                        modifier = Modifier.weight(1f).height(48.dp),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Text(if (isHi) "भुगतान हो गया →" else "Paid, Next →", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }

                            3 -> {
                                OutlinedTextField(
                                    value = addTransactionId,
                                    onValueChange = { addTransactionId = it },
                                    label = { Text(if (isHi) "ट्रांज़ैक्शन / UTR नंबर *" else "Transaction ID / UTR *") },
                                    singleLine = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("add_money_utr_input")
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.clickable { agreeAdd = !agreeAdd }
                                ) {
                                    Checkbox(
                                        checked = agreeAdd,
                                        onCheckedChange = { agreeAdd = it },
                                        colors = CheckboxDefaults.colors(checkedColor = DarkBhagwa)
                                    )
                                    Text(
                                        text = if (isHi) "मैंने ₹$addAmount का भुगतान कर दिया है और दिया गया विवरण सही है।"
                                        else "I confirm I have paid ₹$addAmount and details are accurate.",
                                        fontSize = 12.sp,
                                        color = SanatanBrown
                                    )
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                    OutlinedButton(
                                        onClick = { addStep = 2 },
                                        modifier = Modifier.weight(0.42f).height(48.dp),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Text(if (isHi) "← पीछे" else "← Back", color = SanatanTerracotta)
                                    }
                                    Button(
                                        onClick = {
                                            if (addTransactionId.isBlank() || !agreeAdd) {
                                                showToast(if (isHi) "UTR नंबर और सहमति आवश्यक है" else "UTR ID and confirmation required")
                                                return@Button
                                            }
                                            isSubmitting = true
                                            scope.launch {
                                                val res = apiClient.submitAddMoney(addAmount, addBankingName, addTransactionId)
                                                isSubmitting = false
                                                if (res.data != null) wallet = res.data
                                                if (res.ok) {
                                                    addAmount = ""
                                                    addBankingName = ""
                                                    addTransactionId = ""
                                                    agreeAdd = false
                                                    activePanel = WalletActivePanel.NONE
                                                    showToast(res.message.ifBlank { "Request submitted!" })
                                                } else {
                                                    showToast(res.message.ifBlank { "Submission failed" })
                                                }
                                            }
                                        },
                                        enabled = !isSubmitting,
                                        colors = ButtonDefaults.buttonColors(containerColor = CreditGreen),
                                        modifier = Modifier
                                            .weight(0.58f)
                                            .height(48.dp)
                                            .testTag("submit_add_money_button"),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        if (isSubmitting) {
                                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = Color.White)
                                        } else {
                                            Text(if (isHi) "अनुरोध सबमिट करें" else "Submit Request", fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Expandable Withdraw Money Panel
                AnimatedVisibility(visible = activePanel == WalletActivePanel.WITHDRAW_MONEY) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(SanatanCard)
                            .border(1.5.dp, WalletBorderWarm, RoundedCornerShape(20.dp))
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = if (isHi) "राशि निकासी अनुरोध" else "Withdraw Money Request",
                            fontSize = 15.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = LalBan
                        )
                        OutlinedTextField(
                            value = wdAmount,
                            onValueChange = { wdAmount = it.filter { ch -> ch.isDigit() || ch == '.' } },
                            label = { Text(if (isHi) "राशि (₹) *" else "Amount (₹) *") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("withdraw_amount_input")
                        )
                        OutlinedTextField(
                            value = wdBankingName,
                            onValueChange = { wdBankingName = it },
                            label = { Text(if (isHi) "खाताधारक / बैंकिंग नाम *" else "Account Holder Name *") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("withdraw_banking_name_input")
                        )
                        OutlinedTextField(
                            value = wdMobileOrUpi,
                            onValueChange = { wdMobileOrUpi = it },
                            label = { Text(if (isHi) "मोबाइल नंबर या UPI ID *" else "Mobile Number or UPI ID *") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("withdraw_upi_input")
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.clickable { agreeWd = !agreeWd }
                        ) {
                            Checkbox(
                                checked = agreeWd,
                                onCheckedChange = { agreeWd = it },
                                colors = CheckboxDefaults.colors(checkedColor = LalBan)
                            )
                            Text(
                                text = if (isHi) "मेरे द्वारा दिया गया UPI/मोबाइल विवरण पूर्णतः सही है।"
                                else "I confirm my withdrawal UPI/mobile details are accurate.",
                                fontSize = 12.sp,
                                color = SanatanBrown
                            )
                        }
                        Button(
                            onClick = {
                                val amt = wdAmount.toDoubleOrNull() ?: 0.0
                                if (amt <= 0.0 || wdBankingName.isBlank() || wdMobileOrUpi.isBlank() || !agreeWd) {
                                    showToast(if (isHi) "सभी विवरण और सहमति आवश्यक है" else "All fields and consent are required")
                                    return@Button
                                }
                                isSubmitting = true
                                scope.launch {
                                    val res = apiClient.submitWithdrawMoney(wdAmount, wdBankingName, wdMobileOrUpi)
                                    isSubmitting = false
                                    if (res.data != null) wallet = res.data
                                    if (res.ok) {
                                        wdAmount = ""
                                        wdBankingName = ""
                                        wdMobileOrUpi = ""
                                        agreeWd = false
                                        activePanel = WalletActivePanel.NONE
                                        showToast(res.message.ifBlank { "Withdrawal submitted!" })
                                    } else {
                                        showToast(res.message.ifBlank { "Withdrawal failed" })
                                    }
                                }
                            },
                            enabled = !isSubmitting,
                            colors = ButtonDefaults.buttonColors(containerColor = LalBan),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("submit_withdraw_button"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            if (isSubmitting) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = Color.White)
                            } else {
                                Text(if (isHi) "निकासी सबमिट करें" else "Submit Withdrawal", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                // Transaction History
                Text(
                    text = if (isHi) "लेन-देन विवरण" else "Transaction History",
                    fontSize = 15.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = SanatanTerracotta
                )

                if (wallet.transactions.isEmpty() && !isLoading) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(SanatanCard)
                            .border(1.dp, SanatanGoldBorder, RoundedCornerShape(16.dp))
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (isHi) "अभी कोई लेन-देन उपलब्ध नहीं है।" else "No transactions recorded yet.",
                            color = SanatanBrownLight,
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    wallet.transactions.forEach { tx ->
                        TransactionRowCard(
                            item = tx,
                            isHi = isHi,
                            onViewReceipt = { openExternal(tx.receiptUrl) }
                        )
                    }
                }
            }
        }

        SanatanToastOverlay(
            message = toastMessage,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}

@Composable
private fun TransactionRowCard(
    item: WalletTransactionItem,
    isHi: Boolean,
    onViewReceipt: () -> Unit
) {
    val accent = if (item.isCredit) CreditGreen else DebitRed
    val bgTint = if (item.isCredit) CreditGreenBg else DebitRedBg

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(SanatanCard)
            .border(1.2.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(16.dp))
            .clickable(onClick = onViewReceipt)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(bgTint),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (item.isCredit) Icons.AutoMirrored.Filled.CallReceived else Icons.AutoMirrored.Filled.CallMade,
                    contentDescription = if (item.isCredit) "Credit" else "Debit",
                    tint = accent,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = item.actorLabel.ifBlank { if (item.isCredit) "Credit" else "Debit" },
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.5.sp,
                    color = SanatanTerracotta
                )
                if (item.timestampText.isNotBlank()) {
                    Text(
                        text = item.timestampText,
                        fontSize = 11.sp,
                        color = SanatanBrownLight
                    )
                }
                if (item.receiptUrl.isNotBlank()) {
                    Text(
                        text = if (isHi) "रसीद देखें →" else "View Receipt →",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkBhagwa,
                        textDecoration = TextDecoration.Underline
                    )
                }
            }
        }

        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = item.amountText,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 14.5.sp,
                color = accent
            )
            if (item.statusLabel.isNotBlank()) {
                Spacer(modifier = Modifier.height(3.dp))
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(bgTint)
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = item.statusLabel,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = accent
                    )
                }
            }
        }
    }
}
