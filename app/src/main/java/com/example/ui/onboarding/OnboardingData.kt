package com.example.ui.onboarding

import com.example.R
import com.example.data.SanatanApiClient

enum class AppLanguage(val code: String) {
    HI("hi"),
    EN("en");

    companion object {
        fun fromCode(code: String): AppLanguage = if (code == "en") EN else HI
    }
}

data class BilingualText(val hi: String, val en: String) {
    fun get(language: AppLanguage): String = if (language == AppLanguage.HI) hi else en
}

object OnboardingAssets {
    const val CIRCULAR_LOGO_URL = SanatanApiClient.LOGO_SANATANAM_CIRCLE
    const val SQUARE_LOGO_URL = SanatanApiClient.LOGO_SANATANAM
    const val MAIYA_IMAGE_URL = ""
    const val GURU_IMAGE_URL = ""
    const val SAMITI_IMAGE_URL = SanatanApiClient.LOGO_SAMITI

    val MAIYA_FALLBACK_RES = R.drawable.img_maiya_sanatanam_1796845050288
    val GURU_FALLBACK_RES = R.drawable.img_sadgurudev_ji_1796845050137
    val LOGO_FALLBACK_RES = R.drawable.shri_sanatanam_icon_1796843192976
}

object OnboardingCopy {
    const val BRAND_TITLE = "SHRI SANATANAM"
    const val STEP1_SUBTITLE_HI = "अपनी पसंदीदा भाषा चुनें"
    const val STEP1_SUBTITLE_EN = "Choose your preferred language"

    const val HINDI_CARD_TITLE = "हिन्दी (Hindi)"
    const val HINDI_CARD_DESC = "सरल एवं पावन हिंदी भाषा में आगे बढ़ें"
    const val ENGLISH_CARD_TITLE = "English"
    const val ENGLISH_CARD_DESC = "Continue in clear & refined English"

    val langBadge = BilingualText(hi = "हिंदी", en = "English")
    val btnNext = BilingualText(hi = "आगे बढ़ें", en = "Next")
    val btnFinish = BilingualText(hi = "पोर्टल में प्रवेश करें", en = "Continue to Login")

    val step2Title = BilingualText(
        hi = "श्री सनातनम् एवं माँ की कृपा",
        en = "Shri Sanatanam & Maa's Grace"
    )
    val step2Sub = BilingualText(
        hi = "शाश्वत सनातन संस्कृति का पावन संगम",
        en = "SACRED CONFLUENCE OF ETERNAL DHARMA"
    )
    val step2Body = BilingualText(
        hi = "श्री सनातनम् सनातन धर्म, वैदिक ज्ञान, संस्कार और आध्यात्मिक एकता का पावन डिजिटल संगम है—जहाँ भक्ति, सेवा और संस्कृति एक सूत्र में जुड़ते हैं।",
        en = "Shri Sanatanam is a sacred digital confluence of Sanatan Dharma, Vedic wisdom, values, and spiritual unity—bringing devotion, service, and heritage together."
    )
    val step2QuoteTitle = BilingualText(
        hi = "माँ का दिव्य आशीर्वाद: ",
        en = "Divine Blessing: "
    )
    val step2QuoteBody = BilingualText(
        hi = "“जहाँ करुणा, सत्य और निःस्वार्थ सेवा का दीप जलता है, वहाँ माँ की कृपा सदैव विराजमान रहती है।”",
        en = "“Where the lamp of compassion, truth, and selfless service burns bright, the Divine Mother's grace forever resides.”"
    )

    val step3Name = BilingualText(
        hi = "परम पूज्य सद्गुरुदेव स्वामी सच्चिदानंद जी महाराज",
        en = "Param Pujya Sadgurudev Swami Sachchidanand Ji Maharaj"
    )
    val step3Role = BilingualText(
        hi = "आध्यात्मिक प्रेरणास्रोत एवं मार्गदर्शक",
        en = "Spiritual Guide & Inspiration"
    )
    val step3MsgTitle = BilingualText(
        hi = "सद्गुरुदेव का पावन संदेश:",
        en = "Sacred Message of Sadgurudev:"
    )
    val step3MsgBody = BilingualText(
        hi = "“मानव जीवन का सर्वोच्च लक्ष्य केवल स्वयं का उत्थान नहीं, बल्कि सत्य, सद्भाव और सेवा के माध्यम से समस्त समाज में धर्म का प्रकाश फैलाना है।”",
        en = "“The highest purpose of human life is not merely personal upliftment, but spreading the light of Dharma, harmony, and selfless service across all of society.”"
    )

    val step4Title = BilingualText(
        hi = "सनातन सेवा समिति",
        en = "Sanatan Seva Samiti"
    )
    val step4Sub = BilingualText(
        hi = "धर्म • संस्कृति • संस्कार • समाजसेवा",
        en = "DHARMA • CULTURE • VALUES • SEVA"
    )
    val step4Body = BilingualText(
        hi = "सनातन सेवा समिति के माध्यम से जनकल्याणकारी कार्यों, जरूरतमंद परिवारों की सहायता, संगम संवाद नेटवर्क और सामुदायिक सेवा अभियानों से सीधे जुड़ें।",
        en = "Connect directly with social welfare drives, family support initiatives, the Sangam & Samvad community network, and organized Seva through Sanatan Seva Samiti."
    )
}
