package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.SanatanApiClient
import com.example.ui.theme.PortalCream
import com.example.ui.theme.PortalMaroon700
import com.example.ui.theme.PortalMaroon800
import com.example.ui.theme.PortalMaroon900
import com.example.ui.theme.PortalOrange500
import com.example.ui.theme.PortalOrange600
import kotlinx.coroutines.launch

private data class PortalPillar(val title: String, val desc: String)
private data class PortalStep(val step: String, val title: String, val desc: String)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RegistrationPortalScreen(
    lang: String,
    onSetLanguage: (String) -> Unit,
    onBack: () -> Unit,
    onRegisterSamiti: () -> Unit,
    onRegisterSanatanam: () -> Unit
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()
    val scope = rememberCoroutineScope()
    val isHi = lang == "hi"

    fun openUrl(url: String) {
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        } catch (_: Exception) {
        }
    }

    val samitiParagraphs = if (isHi) listOf(
        "सनातन सेवा समिति केवल एक औपचारिक संगठन नहीं, बल्कि निस्वार्थ सेवा, करुणा और सामाजिक उत्तरदायित्व को समर्पित एक सक्रिय जन-पहल है। समाज में ऐसे अनेक परिवार, विद्यार्थी, बुजुर्ग और जरूरतमंद लोग हैं जिन्हें सही समय पर सहायता, मार्गदर्शन, शिक्षा, स्वास्थ्य सहयोग या आपातकालीन समर्थन की आवश्यकता होती है। समिति में पंजीकरण करके आप केवल दर्शक नहीं रहते, बल्कि सकारात्मक बदलाव के प्रत्यक्ष वाहक बनते हैं।",
        "आज के व्यस्त और व्यक्तिवादी जीवन में जब समाज के प्रति सामूहिक संवेदना को सुदृढ़ करने की आवश्यकता पहले से कहीं अधिक बढ़ गई है, तब एक संगठित मंच का महत्व स्पष्ट हो जाता है। व्यक्तिगत स्तर पर किया गया प्रयास सीमित हो सकता है, लेकिन जब संवेदनशील नागरिक एक समिति के रूप में एकजुट होते हैं, तो वही प्रयास व्यापक और दीर्घकालिक प्रभाव डालता है।",
        "समिति में पंजीकरण करने का एक बड़ा लाभ यह है कि आपको संरचित और विश्वसनीय माध्यम मिलता है। कई लोग सेवा करना चाहते हैं, पर उन्हें सही दिशा, विश्वसनीय टीम या अवसर नहीं मिल पाता। समिति के माध्यम से आप स्थानीय तथा व्यापक स्तर की सेवा गतिविधियों, जागरूकता अभियानों, सामुदायिक सहयोग और परोपकारी कार्यों से सीधे जुड़ सकते हैं।",
        "इसके अतिरिक्त, समिति से जुड़ने से आपको समान विचारधारा वाले सेवाभावी साथियों का नेटवर्क मिलता है। यहाँ हर सदस्य की क्षमता—चाहे वह समय देना हो, संगठनात्मक कौशल हो, संसाधन जुटाना हो, मार्गदर्शन करना हो या जमीनी स्तर पर सक्रिय रहना हो—का सम्मान और सदुपयोग किया जाता है। पारदर्शिता, अनुशासन और सेवा-भाव ही इसकी वास्तविक शक्ति है।",
        "यदि आप चाहते हैं कि आपके जीवन का एक हिस्सा समाज की भलाई, संस्कृति की रक्षा और कमजोर वर्गों के सशक्तिकरण में लगे, तो सनातन सेवा समिति में पंजीकरण करना एक अत्यंत सार्थक और दूरगामी कदम है।"
    ) else listOf(
        "Sanatan Seva Samiti is much more than a formal body—it is an active, purpose-driven movement dedicated to selfless service (seva), compassion, and social responsibility. Across communities, there are families, students, elders, and vulnerable individuals who need timely help, guidance, educational support, healthcare assistance, or community care. By registering with the Samiti, you move from being a passive observer to becoming an active catalyst of positive change.",
        "In today’s fast-paced world where collective empathy and community solidarity need deliberate nurturing, having an organized platform makes a decisive difference. Individual goodwill can sometimes feel limited in reach, but when compassionate people come together under a structured Samiti, everyday kindness scales into meaningful, lasting community impact.",
        "One of the greatest advantages of registering with the Samiti is gaining a clear, structured, and trustworthy channel to contribute. Many people genuinely want to serve society, yet do not know where to start or lack a reliable team. Through the Samiti, members can engage in social welfare drives, awareness initiatives, community support, and collaborative service projects.",
        "Registering also connects you with a dedicated circle of like-minded volunteers and contributors. Every member brings distinct strengths—whether dedicating time, organizing events, coordinating resources, mentoring youth, or helping on the ground. Transparency, discipline, and a spirit of service form the backbone of this collective effort.",
        "If you want your time and energy to contribute toward uplifting society, preserving dharmic values of service, and strengthening community bonds, registering in Sanatan Seva Samiti is a meaningful and impactful step."
    )

    val samitiPillars = if (isHi) listOf(
        PortalPillar("1. निस्वार्थ समाज सेवा और जनकल्याण", "जरूरतमंद वर्गों की सहायता, सामाजिक उत्थान और मानवीय संवेदना पर आधारित व्यावहारिक सेवा कार्यों में सक्रिय भागीदारी का अवसर।"),
        PortalPillar("2. संगठित और प्रभावी स्वयंसेवा", "बिखरे हुए प्रयासों के बजाय एक सुव्यवस्थित टीम और स्पष्ट उद्देश्य के साथ काम करना, जिससे हर कार्य का ठोस परिणाम दिखे।"),
        PortalPillar("3. सांस्कृतिक एवं नैतिक मूल्यों का संवर्धन", "सेवा, त्याग, सद्भाव और पारस्परिक सम्मान जैसे सनातन मूल्यों को आधुनिक समाज के व्यावहारिक जीवन में जीवंत बनाए रखना।"),
        PortalPillar("4. विश्वसनीय समुदाय और मार्गदर्शन", "अनुभवी कार्यकर्ताओं, मार्गदर्शकों और सहयोगियों के साथ जुड़कर सामाजिक कार्यों को सही दिशा और निरंतरता प्रदान करना।"),
        PortalPillar("5. आपातकालीन व सामुदायिक सहयोग", "कठिन परिस्थितियों या स्थानीय आवश्यकताओं के समय एकजुट होकर त्वरित और संवेदनशील सहायता व्यवस्था में योगदान देना।"),
        PortalPillar("6. व्यक्तिगत एवं सामाजिक सार्थकता", "अपने समय, ऊर्जा और कौशल का ऐसा उपयोग करना जो समाज को संबल दे और स्वयं को भी आत्मिक संतोष व उद्देश्य का अनुभव कराए।")
    ) else listOf(
        PortalPillar("1. Selfless Service & Social Welfare", "Take part in practical initiatives aimed at helping people in need, supporting community wellbeing, and turning compassion into action."),
        PortalPillar("2. Organized Volunteer Impact", "Work alongside a coordinated team with clear goals rather than isolated efforts, creating stronger and more consistent outcomes."),
        PortalPillar("3. Cultural & Ethical Values in Action", "Uphold timeless principles of seva, empathy, harmony, and mutual respect through everyday social engagement."),
        PortalPillar("4. Trusted Community & Guidance", "Collaborate with experienced volunteers, mentors, and fellow members who bring stability, clarity, and shared purpose."),
        PortalPillar("5. Collective Support in Need", "Stand together during pressing local needs or challenging situations to offer timely, dignified community support."),
        PortalPillar("6. Purposeful Personal Contribution", "Channel your skills, time, and goodwill into work that strengthens society while bringing deep personal fulfillment.")
    )

    val sanatanamParagraphs = if (isHi) listOf(
        "श्री सनातनम् हमारी शाश्वत सांस्कृतिक, वैचारिक और आध्यात्मिक विरासत को आधुनिक समय की आवश्यकताओं और संवाद से जोड़ने वाला एक व्यापक मंच है। \"सनातन\" का अर्थ है जो शाश्वत है, सत्य और धर्म (कर्तव्य, न्याय, करुणा और संतुलन) पर आधारित है। श्री सनातनम् में आपको केवल अतीत की बातें नहीं मिलतीं, बल्कि उन शाश्वत सिद्धांतों की ऐसी समझ मिलती है जो आज के जीवन, परिवार, समाज और व्यक्तित्व निर्माण में मार्गदर्शक बनती हैं।",
        "श्री सनातनम् के अंतर्गत संगम (Sangam) और सामुदायिक जुड़ाव की अवधारणा विशेष रूप से महत्वपूर्ण है। यहाँ विभिन्न क्षेत्रों के लोग, विचारशील पाठक, संस्कृति प्रेमी, युवा और मार्गदर्शक एक साथ जुड़ते हैं ताकि विचारों का आदान-प्रदान हो सके, सांस्कृतिक पहचान मजबूत हो और एक स्वस्थ, जागरूक तथा संस्कारित समुदाय का निर्माण हो सके।",
        "श्री सनातनम् में आपको क्या-क्या देखने और अनुभव करने को मिलता है? इसमें सांस्कृतिक विरासत, परंपराओं के पीछे के गूढ़ अर्थ, जीवन-दर्शन, नैतिक शिक्षा, समाज-संवाद, प्रेरक विचारों और विभिन्न पहलों व प्रोफ़ाइलों का संगम शामिल है। यह मंच लोगों को अपनी जड़ों से जोड़ते हुए उन्हें आधुनिक जगत में आत्मविश्वास और स्पष्टता के साथ आगे बढ़ने की प्रेरणा देता है।",
        "आज की तेज़ रफ़्तार दुनिया में जहाँ व्यक्ति अक्सर अपनी पहचान, परंपरा और आंतरिक संतुलन से दूर महसूस करता है, वहाँ श्री सनातनम् एक ऐसा आत्मीय स्थान प्रदान करता है जहाँ संवाद, सम्मान और समझ को प्राथमिकता दी जाती है। यहाँ जुड़कर आप सीख भी सकते हैं, अपने विचार साझा भी कर सकते हैं और दूसरों के अनुभवों से समृद्ध भी हो सकते हैं।",
        "संक्षेप में, श्री सनातनम् संस्कृति, ज्ञान, संवाद और समुदाय का ऐसा संगम है जो व्यक्ति को भीतर से सशक्त बनाता है और समाज को संस्कारों व एकता के सूत्र में पिरोता है।"
    ) else listOf(
        "Shri Sanatanam is a comprehensive platform that bridges timeless cultural, philosophical, and spiritual heritage with contemporary life and meaningful dialogue. The word Sanatan represents what is enduring, rooted in truth, dharma (right conduct, duty, justice, and harmony), and inner balance. In Shri Sanatanam, heritage is not treated merely as a relic of the past, but as a living source of clarity and wisdom for modern life.",
        "A vital aspect of Shri Sanatanam is Sangam—the coming together of people, ideas, traditions, and community spirit. It brings together seekers, cultural enthusiasts, thinkers, youth, and families so that knowledge is shared openly, cultural roots are understood deeply, and a thoughtful, connected community continues to grow.",
        "What can you find and experience within Shri Sanatanam? It encompasses cultural traditions, the deeper meaning behind customs and festivals, life philosophy, ethical values, community profiles, thoughtful discussions, and initiatives designed to keep timeless wisdom accessible and relevant in everyday life.",
        "In an era where people often feel disconnected from their cultural roots or overwhelmed by noise, Shri Sanatanam offers a grounded, respectful space for learning, reflection, and connection. Being part of it allows you to learn from shared wisdom, express constructive ideas, and grow alongside others.",
        "In essence, Shri Sanatanam is a confluence of heritage, wisdom, dialogue, and community—helping individuals stay grounded in timeless values while engaging thoughtfully with the modern world."
    )

    val sanatanamPillars = if (isHi) listOf(
        PortalPillar("1. शाश्वत सांस्कृतिक एवं वैचारिक धरोहर", "भारतीय परंपराओं, पर्वों, दर्शन और जीवन मूल्यों के वास्तविक अर्थ को सरल, प्रासंगिक और आधुनिक भाषा में समझने का अवसर।"),
        PortalPillar("2. संगम और जीवंत सामुदायिक जुड़ाव", "समान सोच और सांस्कृतिक जुड़ाव रखने वाले लोगों से जुड़ने, संवाद करने और एक मजबूत नेटवर्क बनाने का मंच।"),
        PortalPillar("3. जीवन-दर्शन, मूल्य और आत्मविकास", "अनुशासन, करुणा, संयम, कर्तव्यबोध और सकारात्मक दृष्टिकोण को दैनिक जीवन में अपनाने के लिए प्रेरणादायक सामग्री व विमर्श।"),
        PortalPillar("4. नई पीढ़ी को जड़ों से जोड़ने का माध्यम", "युवाओं और आने वाली पीढ़ी को अपनी संस्कृति, इतिहास और संस्कारों से सहज व गर्वपूर्ण तरीके से जोड़ने का प्रयास।"),
        PortalPillar("5. सार्थक संवाद और जागरूकता", "सामाजिक-सांस्कृतिक विषयों पर स्वस्थ चर्चा, जागरूकता और सकारात्मक दृष्टिकोण के प्रसार के लिए एक विश्वसनीय स्थान।"),
        PortalPillar("6. समग्र व्यक्तित्व और एकता की भावना", "केवल सूचना तक सीमित न रहकर आचरण, विचार और समाज के प्रति जिम्मेदारी में संतुलन विकसित करने की यात्रा।")
    ) else listOf(
        PortalPillar("1. Timeless Cultural & Philosophical Roots", "Explore Indian traditions, heritage, and core values in a clear, accessible way that resonates with contemporary life."),
        PortalPillar("2. Sangam & Community Connection", "Connect with people who value cultural continuity, healthy dialogue, and collaborative community presence."),
        PortalPillar("3. Life Philosophy & Inner Clarity", "Engage with ideas around discipline, compassion, balance, duty, and mindful living for personal and family wellbeing."),
        PortalPillar("4. Connecting Younger Generations", "Help youth and future generations understand and take pride in their cultural heritage and enduring values."),
        PortalPillar("5. Thoughtful Dialogue & Awareness", "Participate in constructive conversations and initiatives that promote cultural awareness and social harmony."),
        PortalPillar("6. Holistic Growth & Unity", "Cultivate alignment between knowledge, character, and responsibility toward family and society.")
    )

    val steps = if (isHi) listOf(
        PortalStep("चरण 1", "अपना विकल्प चुनें", "ऊपर या नीचे दिए गए बटन में से सनातन सेवा समिति या श्री सनातनम् (अथवा दोनों) का पंजीकरण लिंक चुनें।"),
        PortalStep("चरण 2", "आधिकारिक फ़ॉर्म भरें", "खुलने वाले पंजीकरण पृष्ठ पर अपनी आवश्यक जानकारी सही-सही भरें और विवरण की पुष्टि करें।"),
        PortalStep("चरण 3", "प्रोफ़ाइल व गतिविधियों से जुड़ें", "पंजीकरण के बाद संबंधित प्रोफ़ाइल पेज देखें और सेवा व संगम की आगामी गतिविधियों से जुड़ें।")
    ) else listOf(
        PortalStep("Step 1", "Choose Your Path", "Select the registration link for Sanatan Seva Samiti, Shri Sanatanam, or both from the buttons above or below."),
        PortalStep("Step 2", "Complete the Official Form", "Fill in your details accurately on the registration page and review your submission carefully."),
        PortalStep("Step 3", "Explore Profiles & Connect", "Visit the respective profile page and stay connected with upcoming service and Sangam initiatives.")
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PortalCream)
            .systemBarsPadding()
    ) {
        // Sticky Top Utility Header Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White.copy(alpha = 0.95f))
                .border(1.dp, Color(0xFFFED7AA))
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFFFF8F1))
                        .border(1.dp, Color(0xFFFDBA74), CircleShape)
                        .clickable(onClick = onBack),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = PortalMaroon900,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .size(9.dp)
                        .clip(CircleShape)
                        .background(PortalOrange600)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (isHi) "पंजीकरण पोर्टल • सनातन सेवा समिति एवं श्री सनातनम्"
                    else "Registration Portal • Sanatan Seva Samiti & Shri Sanatanam",
                    color = PortalMaroon900,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Bilingual Switcher
            Row(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(Color(0xFFFFEDD5))
                    .border(1.dp, Color(0xFFFDBA74), CircleShape)
                    .padding(3.dp)
            ) {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(if (isHi) PortalOrange600 else Color.Transparent)
                        .clickable { onSetLanguage("hi") }
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                        .testTag("portal_lang_hi")
                ) {
                    Text(
                        text = "हिन्दी",
                        color = if (isHi) Color.White else PortalMaroon900,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(if (!isHi) PortalOrange600 else Color.Transparent)
                        .clickable { onSetLanguage("en") }
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                        .testTag("portal_lang_en")
                ) {
                    Text(
                        text = "English",
                        color = if (!isHi) Color.White else PortalMaroon900,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Scrollable Portal Content
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // HERO SECTION
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color.White)
                    .border(1.dp, Color(0xFFFED7AA), RoundedCornerShape(24.dp))
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color(0xFFFEF3C7))
                        .border(1.dp, Color(0xFFFCD34D), CircleShape)
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = if (isHi) "✦ आधिकारिक सदस्यता एवं पंजीकरण द्वार" else "✦ Official Membership & Registration Gateway",
                        color = Color(0xFF78350F),
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = if (isHi) "सनातन सेवा समिति और श्री सनातनम् में जुड़ें"
                    else "Join Sanatan Seva Samiti & Shri Sanatanam",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = PortalMaroon900,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = if (isHi) "निःस्वार्थ समाज सेवा, सांस्कृतिक चेतना और सार्थक संगम से जुड़ने के लिए दोनों पंजीकरण विकल्प सबसे ऊपर दिए गए हैं। अपनी सुविधा के अनुसार पंजीकरण करें और विस्तृत जानकारी नीचे पढ़ें।"
                    else "Choose your registration path upfront below for selfless community service, cultural heritage, and meaningful connection—then explore detailed information further down the page.",
                    fontSize = 13.sp,
                    color = Color(0xFF57534E),
                    lineHeight = 20.sp,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(18.dp))

                // CARD 1: SANATAN SEVA SAMITI
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(Brush.verticalGradient(listOf(Color(0xFFFFF7ED), Color.White)))
                        .border(2.dp, Color(0xFFFED7AA), RoundedCornerShape(18.dp))
                        .padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(96.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.White)
                            .border(1.dp, Color(0xFFFED7AA), RoundedCornerShape(16.dp))
                            .padding(8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        AsyncImage(
                            model = SanatanApiClient.LOGO_SAMITI,
                            contentDescription = "Sanatan Seva Samiti Logo",
                            placeholder = painterResource(id = R.drawable.shri_sanatanam_icon_1796843192976),
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color(0xFFFFEDD5))
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = if (isHi) "सेवा एवं समाज कल्याण" else "Service & Social Welfare",
                            color = Color(0xFF9A3412),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = if (isHi) "सनातन सेवा समिति" else "Sanatan Seva Samiti",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = PortalMaroon900
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (isHi) "सामुदायिक सेवा, जनकल्याणकारी कार्यों, जरूरतमंदों की सहायता और सामाजिक सरोकारों से प्रत्यक्ष जुड़ने के लिए समिति में पंजीकरण करें।"
                        else "Register with the Samiti to participate in community service, social welfare initiatives, supporting those in need, and grassroots impact.",
                        fontSize = 12.5.sp,
                        color = Color(0xFF57534E),
                        textAlign = TextAlign.Center,
                        lineHeight = 19.sp
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    HorizontalDivider(color = Color(0xFFFFEDD5))
                    Spacer(modifier = Modifier.height(12.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Brush.horizontalGradient(listOf(PortalOrange600, PortalOrange500, Color(0xFFD97706))))
                            .clickable(onClick = onRegisterSamiti)
                            .padding(vertical = 13.dp)
                            .testTag("portal_register_samiti_btn"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (isHi) "समिति में पंजीकरण करें →" else "Register for Samiti →",
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White)
                            .border(1.dp, Color(0xFFFDBA74), RoundedCornerShape(12.dp))
                            .clickable { openUrl("https://shrisanatanam.com/sangam/profile/sanatan_seva_samiti") }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (isHi) "समिति प्रोफ़ाइल देखें ↗" else "View Samiti Profile ↗",
                            color = PortalMaroon900,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // CARD 2: SHRI SANATANAM
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(Brush.verticalGradient(listOf(Color(0xFFFFFBEB), Color.White)))
                        .border(2.dp, Color(0xFFFCD34D), RoundedCornerShape(18.dp))
                        .padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(96.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.White)
                            .border(1.dp, Color(0xFFFDE68A), RoundedCornerShape(16.dp))
                            .padding(8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        AsyncImage(
                            model = SanatanApiClient.LOGO_SANATANAM,
                            contentDescription = "Shri Sanatanam Logo",
                            placeholder = painterResource(id = R.drawable.shri_sanatanam_icon_1796843192976),
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color(0xFFFEF3C7))
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = if (isHi) "संस्कृति, ज्ञान एवं संगम" else "Heritage, Wisdom & Sangam",
                            color = Color(0xFF78350F),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = if (isHi) "श्री सनातनम्" else "Shri Sanatanam",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = PortalMaroon900
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (isHi) "भारतीय सांस्कृतिक मूल्यों, ज्ञान-संवाद, आध्यात्मिक-सामाजिक संगम और जागरूक समुदाय का हिस्सा बनने के लिए श्री सनातनम् में पंजीकरण करें।"
                        else "Register with Shri Sanatanam to connect with timeless cultural wisdom, value-driven dialogue, community initiatives, and the Sangam network.",
                        fontSize = 12.5.sp,
                        color = Color(0xFF57534E),
                        textAlign = TextAlign.Center,
                        lineHeight = 19.sp
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    HorizontalDivider(color = Color(0xFFFEF3C7))
                    Spacer(modifier = Modifier.height(12.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Brush.horizontalGradient(listOf(PortalMaroon800, Color(0xFF991B1B), Color(0xFFC2410C))))
                            .clickable(onClick = onRegisterSanatanam)
                            .padding(vertical = 13.dp)
                            .testTag("portal_register_sanatanam_btn"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (isHi) "श्री सनातनम् में पंजीकरण करें →" else "Register for Shri Sanatanam →",
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White)
                            .border(1.dp, Color(0xFFFCD34D), RoundedCornerShape(12.dp))
                            .clickable { openUrl("https://shrisanatanam.com/sangam/profile/shri_sanatanam") }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (isHi) "श्री सनातनम् प्रोफ़ाइल देखें ↗" else "View Shri Sanatanam Profile ↗",
                            color = PortalMaroon900,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                HorizontalDivider(color = Color(0xFFE7E5E4))
                Spacer(modifier = Modifier.height(12.dp))

                // Quick Jump Pills
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    JumpPill(
                        text = if (isHi) "समिति में पंजीकरण क्यों करें?" else "Why Register in Samiti?",
                        bg = Color(0xFFFFF7ED),
                        border = Color(0xFFFED7AA),
                        fg = Color(0xFF7C2D12)
                    ) { scope.launch { scrollState.animateScrollTo(900) } }

                    JumpPill(
                        text = if (isHi) "श्री सनातनम् में क्या है?" else "What is Shri Sanatanam?",
                        bg = Color(0xFFFFFBEB),
                        border = Color(0xFFFDE68A),
                        fg = Color(0xFF78350F)
                    ) { scope.launch { scrollState.animateScrollTo(2100) } }

                    JumpPill(
                        text = if (isHi) "तुलना एवं पंजीकरण प्रक्रिया" else "Comparison & How to Register",
                        bg = Color(0xFFF5F5F4),
                        border = Color(0xFFD6D3D1),
                        fg = Color(0xFF292524)
                    ) { scope.launch { scrollState.animateScrollTo(3300) } }
                }
            }

            // DETAILED SECTION 1: WHY SAMITI
            DetailedOrgSection(
                badge = if (isHi) "विस्तृत मार्गदर्शिका • भाग 1" else "Detailed Guide • Part 1",
                badgeBg = Color(0xFFFFEDD5),
                badgeFg = Color(0xFF9A3412),
                title = if (isHi) "सनातन सेवा समिति में पंजीकरण क्यों करें?" else "Why Register in Sanatan Seva Samiti?",
                ctaText = if (isHi) "समिति पंजीकरण फ़ॉर्म →" else "Samiti Registration Form →",
                ctaBg = PortalOrange600,
                profileText = if (isHi) "प्रोफ़ाइल देखें ↗" else "View Profile ↗",
                borderColor = Color(0xFFFED7AA),
                paragraphs = samitiParagraphs,
                pillars = samitiPillars,
                onCtaClick = onRegisterSamiti,
                onProfileClick = { openUrl("https://shrisanatanam.com/sangam/profile/sanatan_seva_samiti") }
            )

            // DETAILED SECTION 2: WHAT IS SHRI SANATANAM
            DetailedOrgSection(
                badge = if (isHi) "विस्तृत परिचय • भाग 2" else "Detailed Overview • Part 2",
                badgeBg = Color(0xFFFEF3C7),
                badgeFg = Color(0xFF78350F),
                title = if (isHi) "श्री सनातनम् में क्या है?" else "What is Shri Sanatanam?",
                ctaText = if (isHi) "श्री सनातनम् पंजीकरण फ़ॉर्म →" else "Shri Sanatanam Registration Form →",
                ctaBg = PortalMaroon800,
                profileText = if (isHi) "प्रोफ़ाइल देखें ↗" else "View Profile ↗",
                borderColor = Color(0xFFFCD34D),
                paragraphs = sanatanamParagraphs,
                pillars = sanatanamPillars,
                onCtaClick = onRegisterSanatanam,
                onProfileClick = { openUrl("https://shrisanatanam.com/sangam/profile/shri_sanatanam") }
            )

            // SECTION 3: COMPARISON & REGISTRATION STEPS
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(Brush.verticalGradient(listOf(Color(0xFFFFF7ED), Color.White, Color(0xFFFFFBEB))))
                    .border(1.dp, Color(0xFFFED7AA), RoundedCornerShape(24.dp))
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = if (isHi) "दोनों का समन्वय और पंजीकरण कैसे करें?" else "How They Complement Each Other & How to Register",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = PortalMaroon900,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = if (isHi) "आप अपनी रुचि, समय और उद्देश्य के अनुसार सनातन सेवा समिति, श्री सनातनम् या दोनों में पंजीकरण कर सकते हैं।"
                    else "Depending on your interest, availability, and goals, you can register with Sanatan Seva Samiti, Shri Sanatanam, or both.",
                    fontSize = 13.sp,
                    color = Color(0xFF57534E),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )

                CompareCard(
                    heading = if (isHi) "सनातन सेवा समिति (केंद्र: सेवा एवं कार्य)" else "Sanatan Seva Samiti (Focus: Seva & Action)",
                    points = if (isHi) listOf(
                        "प्रमुख फोकस: जमीनी समाज सेवा, जनकल्याण और जरूरतमंदों की सहायता।",
                        "भूमिका: सक्रिय स्वयंसेवक, सहयोगी या सेवा अभियान के सहभागी।",
                        "पंजीकरण लिंक: samiti_user.php के माध्यम से सीधा पंजीकरण।"
                    ) else listOf(
                        "Core Focus: Hands-on community service, social welfare, and helping those in need.",
                        "Your Role: Active volunteer, supporter, or participant in welfare and service drives.",
                        "Registration Link: Direct registration via samiti_user.php."
                    ),
                    btnText = if (isHi) "समिति में पंजीकरण करें →" else "Register for Samiti →",
                    btnColor = PortalOrange600,
                    borderColor = Color(0xFFFED7AA),
                    onClick = onRegisterSamiti
                )

                CompareCard(
                    heading = if (isHi) "श्री सनातनम् (केंद्र: संस्कृति, ज्ञान एवं संगम)" else "Shri Sanatanam (Focus: Heritage, Wisdom & Sangam)",
                    points = if (isHi) listOf(
                        "प्रमुख फोकस: सांस्कृतिक विरासत, वैचारिक समझ, मूल्य और संगम जुड़ाव।",
                        "भूमिका: जिज्ञासु सदस्य, संस्कृति प्रेमी, संवादकर्ता और समुदाय का हिस्सा।",
                        "पंजीकरण लिंक: sanatanam_user.php के माध्यम से सीधा पंजीकरण।"
                    ) else listOf(
                        "Core Focus: Cultural heritage, dharmic values, knowledge, and Sangam connection.",
                        "Your Role: Engaged member, cultural learner, contributor to dialogue, and community participant.",
                        "Registration Link: Direct registration via sanatanam_user.php."
                    ),
                    btnText = if (isHi) "श्री सनातनम् में पंजीकरण करें →" else "Register for Shri Sanatanam →",
                    btnColor = PortalMaroon800,
                    borderColor = Color(0xFFFCD34D),
                    onClick = onRegisterSanatanam
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color.White)
                        .border(1.dp, Color(0xFFE7E5E4), RoundedCornerShape(18.dp))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = if (isHi) "पंजीकरण की सरल प्रक्रिया" else "Simple Steps to Register",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = PortalMaroon900
                    )
                    steps.forEach { st ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color(0xFFFFF7ED))
                                .border(1.dp, Color(0xFFFED7AA), RoundedCornerShape(14.dp))
                                .padding(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(PortalOrange600)
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                            ) {
                                Text(st.step, color = Color.White, fontSize = 10.5.sp, fontWeight = FontWeight.ExtraBold)
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(st.title, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = PortalMaroon900)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(st.desc, fontSize = 12.sp, color = Color(0xFF57534E), lineHeight = 18.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(PortalOrange600)
                            .clickable(onClick = onRegisterSamiti)
                            .padding(vertical = 13.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (isHi) "सनातन सेवा समिति में पंजीकरण करें" else "Register for Sanatan Seva Samiti",
                            color = Color.White,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(PortalMaroon800)
                            .clickable(onClick = onRegisterSanatanam)
                            .padding(vertical = 13.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (isHi) "श्री सनातनम् में पंजीकरण करें" else "Register for Shri Sanatanam",
                            color = Color.White,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Maroon Footer
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(PortalMaroon900)
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = if (isHi) "सनातन सेवा समिति • श्री सनातनम्" else "Sanatan Seva Samiti • Shri Sanatanam",
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (isHi) "सेवा, संस्कार, ज्ञान और संगठित समाज के निर्माण हेतु समर्पित।"
                    else "Dedicated to seva, cultural values, wisdom, and a connected community.",
                    color = Color(0xFFFED7AA),
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun JumpPill(
    text: String,
    bg: Color,
    border: Color,
    fg: Color,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(bg)
            .border(1.dp, border, CircleShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 7.dp)
    ) {
        Text(text, color = fg, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun DetailedOrgSection(
    badge: String,
    badgeBg: Color,
    badgeFg: Color,
    title: String,
    ctaText: String,
    ctaBg: Color,
    profileText: String,
    borderColor: Color,
    paragraphs: List<String>,
    pillars: List<PortalPillar>,
    onCtaClick: () -> Unit,
    onProfileClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(Color.White)
            .border(1.dp, borderColor, RoundedCornerShape(24.dp))
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .clip(CircleShape)
                .background(badgeBg)
                .padding(horizontal = 10.dp, vertical = 4.dp)
        ) {
            Text(badge, color = badgeFg, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
        Text(title, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = PortalMaroon900)
        Box(
            modifier = Modifier
                .width(76.dp)
                .height(3.dp)
                .clip(CircleShape)
                .background(Brush.horizontalGradient(listOf(PortalOrange600, Color(0xFFEAB308), PortalMaroon700)))
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(ctaBg)
                    .clickable(onClick = onCtaClick)
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Text(ctaText, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFFFFF7ED))
                    .border(1.dp, Color(0xFFFDBA74), RoundedCornerShape(10.dp))
                    .clickable(onClick = onProfileClick)
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Text(profileText, color = PortalMaroon900, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
        }

        paragraphs.forEach { p ->
            Text(p, fontSize = 13.5.sp, color = Color(0xFF44403C), lineHeight = 21.sp)
        }

        pillars.forEach { pillar ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(PortalCream)
                    .border(1.dp, Color(0xFFFED7AA), RoundedCornerShape(14.dp))
                    .padding(14.dp)
            ) {
                Text(pillar.title, fontSize = 14.5.sp, fontWeight = FontWeight.Bold, color = PortalMaroon900)
                Spacer(modifier = Modifier.height(4.dp))
                Text(pillar.desc, fontSize = 12.5.sp, color = Color(0xFF57534E), lineHeight = 19.sp)
            }
        }
    }
}

@Composable
private fun CompareCard(
    heading: String,
    points: List<String>,
    btnText: String,
    btnColor: Color,
    borderColor: Color,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White)
            .border(1.dp, borderColor, RoundedCornerShape(16.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(heading, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = PortalMaroon900)
        points.forEach { pt ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("●", color = PortalOrange600, fontSize = 10.sp, modifier = Modifier.padding(top = 3.dp))
                Text(pt, fontSize = 12.5.sp, color = Color(0xFF44403C), lineHeight = 18.sp)
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(10.dp))
                .background(btnColor)
                .clickable(onClick = onClick)
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Text(btnText, color = Color.White, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
        }
    }
}
