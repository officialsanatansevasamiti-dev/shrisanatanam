package com.example.data

data class ApiResult<T>(
    val ok: Boolean,
    val message: String = "",
    val data: T? = null
)

data class ReferralInfo(
    val name: String,
    val username: String,
    val photoUrl: String
)

data class SangathanItem(
    val id: Int,
    val code: String,
    val name: String,
    val photoUrl: String
)

data class CountryItem(
    val id: Int,
    val nameEn: String,
    val nameHi: String,
    val phoneCode: String,
    val isoCode: String
)

data class CityLocationItem(
    val districtId: Int,
    val city: String,
    val stateId: Int,
    val state: String,
    val countryId: Int,
    val country: String
)

data class TehsilItem(
    val id: Int,
    val nameEn: String,
    val nameHi: String
)

data class SubscriptionPlan(
    val id: Int,
    val planCode: String,
    val planTitle: String,
    val price: Double,
    val membershipType: String,
    val validityType: String,
    val ageLimitMax: Int?,
    val badgeIcon: String?
)

data class CroppedImageResult(
    val dataUrl: String,
    val sizeKb: Int,
    val width: Int,
    val height: Int
)

data class RegistrationReceiptData(
    val fullName: String,
    val username: String,
    val email: String,
    val password: String,
    val mobileNumber: String = "",
    val registeredBy: String = "Self Registration",
    val registeredAt: String = "",
    val profileImageUrl: String = "",
    val profileLocalDataUrl: String = "",
    val identity: String = "",
    val applicationCode: String = ""
)

data class DashboardData(
    val isLoggedIn: Boolean = true,
    val displayName: String = "सनातन सदस्य",
    val username: String = "",
    val identity: String = "",
    val bio: String = "",
    val locationText: String = "",
    val profilePhotoUrl: String = "https://shrisanatanam.com/shri-sanatanam-logo.png",
    val coverPhotoUrl: String = "https://shrisanatanam.com/shri-sanatanam-logo.png",
    val profileFrameUrl: String = "",
    val badgeIconUrl: String = "",
    val frameRibbon: String = "",
    val isSamitiUser: Boolean = false,
    val membershipLabel: String = "",
    val padTitle: String = "",
    val orgName: String = "Shri Sanatanam",
    val orgTagline: String = "सनातन का शाश्वत मार्ग",
    val orgPhotoUrl: String = "https://shrisanatanam.com/shri-sanatanam-logo.png",
    val orgLinkUrl: String = "https://shrisanatanam.com/sangam/profile/shri_sanatanam",
    val inrBalanceDisplay: String = "₹ 0.00",
    val ppBalanceDisplay: String = "0 Pts",
    val referralCode: String = "SNMP-000001",
    val referralLink: String = "https://shrisanatanam.com/register/sanatanam_user.php?ref=SNMP-000001",
    val profileUrl: String = "",
    val shareProfileUrl: String = "",
    val idCardUrl: String = ""
)

data class WalletTransactionItem(
    val txId: String,
    val isCredit: Boolean,
    val actorLabel: String,
    val timestampText: String,
    val amountText: String,
    val statusLabel: String,
    val receiptUrl: String
)

data class InrWalletData(
    val balance: Double = 0.0,
    val balanceFormatted: String = "₹0.00",
    val lang: String = "hi",
    val flashOk: String = "",
    val flashErr: String = "",
    val transactions: List<WalletTransactionItem> = emptyList()
)
