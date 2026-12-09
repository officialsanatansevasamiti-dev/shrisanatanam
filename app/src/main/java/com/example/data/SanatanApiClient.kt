package com.example.data

import android.text.Html
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.FormBody
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

class SanatanApiClient(private val sessionManager: SessionManager) {

    companion object {
        const val BASE_URL = "https://shrisanatanam.com"
        const val LOGIN_URL = "$BASE_URL/login.php"
        const val SAMITI_REG_URL = "$BASE_URL/register/samiti_user.php"
        const val SANATANAM_REG_URL = "$BASE_URL/register/sanatanam_user.php"
        const val RECEIPT_URL = "$BASE_URL/portal/user-registration-receipt.php"
        const val DASHBOARD_URL = "$BASE_URL/portal/dashboard.php"
        const val INR_WALLET_URL = "$BASE_URL/portal/inr-wallet.php"
        const val GRANTHALAY_URL = "$BASE_URL/granthalay/"
        const val GRANTHALAY_SEARCH_URL = "$BASE_URL/granthalay/search.php"
        const val GRANTHALAY_HISTORY_URL = "$BASE_URL/granthalay/history.php"
        const val GRANTHALAY_ALL_BOOKS_URL = "$BASE_URL/granthalay/books.php"
        const val GRANTHALAY_MY_BOOKS_URL = "$BASE_URL/granthalay/my-books.php"
        const val GRANTHALAY_ABOUT_URL = "$BASE_URL/granthalay/about.php"
        const val LOGOUT_URL = "$BASE_URL/logout/"
        const val LOGO_SANATANAM = "$BASE_URL/shri-sanatanam-logo.png"
        const val LOGO_SANATANAM_CIRCLE = "$BASE_URL/shrisanatanam-logo.png"
        const val LOGO_GRANTHALAY = "$BASE_URL/granthalay/granthalay.png"
        const val LOGO_SAMITI = "$BASE_URL/sanatansevasamiti/sanatansevasamiti.png"
        const val SAMITI_QR_URL = "$BASE_URL/admin/assets/qr.png"
        const val WALLET_QR_URL = "$BASE_URL/admin/assets/upi.png"
    }

    private val cookieJar = PersistentCookieJar(sessionManager)

    private val client: OkHttpClient = OkHttpClient.Builder()
        .cookieJar(cookieJar)
        .connectTimeout(25, TimeUnit.SECONDS)
        .readTimeout(35, TimeUnit.SECONDS)
        .writeTimeout(35, TimeUnit.SECONDS)
        .followRedirects(true)
        .followSslRedirects(true)
        .build()

    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    private fun enc(v: String): String = URLEncoder.encode(v, "UTF-8")

    private fun decodeHtml(raw: String): String {
        val cleaned = raw.replace(Regex("<br\\s*/?>", RegexOption.IGNORE_CASE), "\n")
            .replace(Regex("<[^>]+>"), "")
        return Html.fromHtml(cleaned, Html.FROM_HTML_MODE_LEGACY).toString().trim()
    }

    fun decodeHtmlText(raw: String): String = decodeHtml(raw)

    fun resolveAbsoluteUrl(path: String): String = resolveUrl(path)

    private fun resolveUrl(path: String): String {
        val p = path.trim()
        if (p.isEmpty()) return ""
        if (p.startsWith("http://") || p.startsWith("https://")) return p
        return "$BASE_URL/${p.trimStart('/')}"
    }

    suspend fun getHtml(url: String): ApiResult<Pair<String, String>> = withContext(Dispatchers.IO) {
        try {
            val req = Request.Builder()
                .url(resolveUrl(url))
                .header("User-Agent", "Mozilla/5.0 (Linux; Android 14) ShriSanatanamApp/1.9")
                .get()
                .build()
            client.newCall(req).execute().use { resp ->
                val body = resp.body?.string().orEmpty()
                val finalUrl = resp.request.url.toString()
                if (!resp.isSuccessful && body.isBlank()) {
                    ApiResult(false, "Server returned HTTP ${resp.code}")
                } else {
                    ApiResult(true, data = finalUrl to body)
                }
            }
        } catch (e: Exception) {
            ApiResult(false, e.localizedMessage ?: "Network error")
        }
    }

    suspend fun postForm(url: String, params: Map<String, String>): ApiResult<String> = withContext(Dispatchers.IO) {
        try {
            val formBuilder = FormBody.Builder()
            params.forEach { (k, v) -> formBuilder.add(k, v) }
            val req = Request.Builder()
                .url(resolveUrl(url))
                .header("User-Agent", "Mozilla/5.0 (Linux; Android 14) ShriSanatanamApp/1.9")
                .header("X-Requested-With", "XMLHttpRequest")
                .post(formBuilder.build())
                .build()
            client.newCall(req).execute().use { resp ->
                val body = resp.body?.string().orEmpty()
                if (!resp.isSuccessful && body.isBlank()) {
                    ApiResult(false, "Server returned HTTP ${resp.code}")
                } else {
                    ApiResult(true, data = body)
                }
            }
        } catch (e: Exception) {
            ApiResult(false, e.localizedMessage ?: "Network error")
        }
    }

    suspend fun postJson(url: String, jsonBody: JSONObject): ApiResult<String> = withContext(Dispatchers.IO) {
        try {
            val req = Request.Builder()
                .url(resolveUrl(url))
                .header("User-Agent", "Mozilla/5.0 (Linux; Android 14) ShriSanatanamApp/1.9")
                .header("X-Requested-With", "XMLHttpRequest")
                .post(jsonBody.toString().toRequestBody(jsonMediaType))
                .build()
            client.newCall(req).execute().use { resp ->
                val body = resp.body?.string().orEmpty()
                if (!resp.isSuccessful && body.isBlank()) {
                    ApiResult(false, "Server returned HTTP ${resp.code}")
                } else {
                    ApiResult(true, data = body)
                }
            }
        } catch (e: Exception) {
            ApiResult(false, e.localizedMessage ?: "Network error")
        }
    }

    // -------------------------------------------------------------------------
    // LOGIN & RECOVERY
    // -------------------------------------------------------------------------
    suspend fun login(
        identifier: String,
        password: String,
        remember: Boolean
    ): ApiResult<String> = withContext(Dispatchers.IO) {
        try {
            val bodyJson = JSONObject().apply {
                put("identifier", identifier.trim())
                put("password", password)
                put("remember", remember)
            }.toString()

            val req = Request.Builder()
                .url("$LOGIN_URL?ajax=login")
                .post(bodyJson.toRequestBody(jsonMediaType))
                .build()

            client.newCall(req).execute().use { resp ->
                val raw = resp.body?.string().orEmpty()
                val json = JSONObject(raw)
                if (json.optBoolean("ok", false)) {
                    sessionManager.setLoggedIn(true, identifier.trim())
                    ApiResult(true, "Login Successful!", json.optString("redirect", DASHBOARD_URL))
                } else {
                    ApiResult(false, json.optString("msg", "Invalid credentials"))
                }
            }
        } catch (e: Exception) {
            ApiResult(false, e.localizedMessage ?: "Network error")
        }
    }

    suspend fun forgetUsername(contact: String): ApiResult<String> = withContext(Dispatchers.IO) {
        try {
            val form = FormBody.Builder()
                .add("contact", contact.trim())
                .build()
            val req = Request.Builder()
                .url("$LOGIN_URL?ajax=forget_username")
                .post(form)
                .build()
            client.newCall(req).execute().use { resp ->
                val json = JSONObject(resp.body?.string().orEmpty())
                ApiResult(json.optBoolean("ok", false), json.optString("msg", "Request processed"))
            }
        } catch (e: Exception) {
            ApiResult(false, e.localizedMessage ?: "Network error")
        }
    }

    suspend fun forgetPassword(identifier: String): ApiResult<String> = withContext(Dispatchers.IO) {
        try {
            val form = FormBody.Builder()
                .add("identifier", identifier.trim())
                .build()
            val req = Request.Builder()
                .url("$LOGIN_URL?ajax=forget_password")
                .post(form)
                .build()
            client.newCall(req).execute().use { resp ->
                val json = JSONObject(resp.body?.string().orEmpty())
                ApiResult(json.optBoolean("ok", false), json.optString("msg", "Request processed"))
            }
        } catch (e: Exception) {
            ApiResult(false, e.localizedMessage ?: "Network error")
        }
    }

    // -------------------------------------------------------------------------
    // REGISTRATION HELPERS (REFERRAL, USERNAME, SANGATHAN, LOCATION, OTP, PLANS)
    // -------------------------------------------------------------------------
    suspend fun checkUsername(username: String, isSamiti: Boolean): ApiResult<Boolean> =
        withContext(Dispatchers.IO) {
            val primaryBase = if (isSamiti) SAMITI_REG_URL else SANATANAM_REG_URL
            try {
                val req = Request.Builder()
                    .url("$primaryBase?ajax=check_username&u=${enc(username)}")
                    .get()
                    .build()
                client.newCall(req).execute().use { resp ->
                    val raw = resp.body?.string().orEmpty()
                    if (raw.trim().startsWith("{")) {
                        val json = JSONObject(raw)
                        return@withContext ApiResult(
                            ok = json.optBoolean("ok", false),
                            message = json.optString("msg", ""),
                            data = json.optBoolean("ok", false)
                        )
                    }
                }
                // Fallback to samiti_user.php check_username if sanatanam_user.php does not implement ajax=check_username
                if (!isSamiti) {
                    val fbReq = Request.Builder()
                        .url("$SAMITI_REG_URL?ajax=check_username&u=${enc(username)}")
                        .get()
                        .build()
                    client.newCall(fbReq).execute().use { fbResp ->
                        val fbRaw = fbResp.body?.string().orEmpty()
                        if (fbRaw.trim().startsWith("{")) {
                            val json = JSONObject(fbRaw)
                            return@withContext ApiResult(
                                ok = json.optBoolean("ok", false),
                                message = json.optString("msg", ""),
                                data = json.optBoolean("ok", false)
                            )
                        }
                    }
                }
                ApiResult(false, "Unable to check username", false)
            } catch (e: Exception) {
                ApiResult(false, e.localizedMessage ?: "Network error", false)
            }
        }

    suspend fun lookupReferral(code: String, isSamiti: Boolean): ApiResult<ReferralInfo> =
        withContext(Dispatchers.IO) {
            val base = if (isSamiti) SAMITI_REG_URL else SANATANAM_REG_URL
            try {
                val req = Request.Builder()
                    .url("$base?ajax=referral&code=${enc(code.trim())}")
                    .get()
                    .build()
                client.newCall(req).execute().use { resp ->
                    val raw = resp.body?.string().orEmpty()
                    if (raw.trim().startsWith("{")) {
                        val json = JSONObject(raw)
                        if (json.optBoolean("ok", false)) {
                            return@withContext ApiResult(
                                ok = true,
                                data = ReferralInfo(
                                    name = json.optString("name", "Shri Sanatanam"),
                                    username = json.optString("username", "@$code"),
                                    photoUrl = resolveUrl(json.optString("photo", LOGO_SANATANAM))
                                )
                            )
                        }
                    }
                }
                if (!isSamiti) {
                    val fbReq = Request.Builder()
                        .url("$SAMITI_REG_URL?ajax=referral&code=${enc(code.trim())}")
                        .get()
                        .build()
                    client.newCall(fbReq).execute().use { resp ->
                        val raw = resp.body?.string().orEmpty()
                        if (raw.trim().startsWith("{")) {
                            val json = JSONObject(raw)
                            if (json.optBoolean("ok", false)) {
                                return@withContext ApiResult(
                                    ok = true,
                                    data = ReferralInfo(
                                        name = json.optString("name", "Shri Sanatanam"),
                                        username = json.optString("username", "@$code"),
                                        photoUrl = resolveUrl(json.optString("photo", LOGO_SANATANAM))
                                    )
                                )
                            }
                        }
                    }
                }
                ApiResult(false, "Referral code not found")
            } catch (e: Exception) {
                ApiResult(false, e.localizedMessage ?: "Network error")
            }
        }

    suspend fun getSangathans(): ApiResult<List<SangathanItem>> = withContext(Dispatchers.IO) {
        try {
            val req = Request.Builder()
                .url("$SAMITI_REG_URL?ajax=sangathans")
                .get()
                .build()
            client.newCall(req).execute().use { resp ->
                val json = JSONObject(resp.body?.string().orEmpty())
                if (!json.optBoolean("ok", false)) {
                    return@withContext ApiResult(false, "Failed to load organisations")
                }
                val arr = json.optJSONArray("list") ?: JSONArray()
                val items = buildList {
                    for (i in 0 until arr.length()) {
                        val o = arr.getJSONObject(i)
                        add(
                            SangathanItem(
                                id = o.optInt("id"),
                                code = o.optString("code"),
                                name = o.optString("name"),
                                photoUrl = resolveUrl(o.optString("photo", LOGO_SANATANAM))
                            )
                        )
                    }
                }
                ApiResult(true, data = items)
            }
        } catch (e: Exception) {
            ApiResult(false, e.localizedMessage ?: "Network error")
        }
    }

    suspend fun searchCountries(q: String): ApiResult<List<CountryItem>> = withContext(Dispatchers.IO) {
        try {
            val req = Request.Builder()
                .url("$SAMITI_REG_URL?ajax=countries&q=${enc(q.trim())}")
                .get()
                .build()
            client.newCall(req).execute().use { resp ->
                val json = JSONObject(resp.body?.string().orEmpty())
                val arr = json.optJSONArray("list") ?: JSONArray()
                val items = buildList {
                    for (i in 0 until arr.length()) {
                        val o = arr.getJSONObject(i)
                        add(
                            CountryItem(
                                id = o.optInt("id"),
                                nameEn = o.optString("name_en"),
                                nameHi = o.optString("name_hi"),
                                phoneCode = o.optString("phone_code", "+91"),
                                isoCode = o.optString("iso_code", "IN")
                            )
                        )
                    }
                }
                ApiResult(true, data = items)
            }
        } catch (e: Exception) {
            ApiResult(false, e.localizedMessage ?: "Network error")
        }
    }

    suspend fun searchCities(q: String): ApiResult<List<CityLocationItem>> = withContext(Dispatchers.IO) {
        try {
            val req = Request.Builder()
                .url("$SAMITI_REG_URL?ajax=cities&q=${enc(q.trim())}")
                .get()
                .build()
            client.newCall(req).execute().use { resp ->
                val json = JSONObject(resp.body?.string().orEmpty())
                val arr = json.optJSONArray("list") ?: JSONArray()
                val items = buildList {
                    for (i in 0 until arr.length()) {
                        val o = arr.getJSONObject(i)
                        add(
                            CityLocationItem(
                                districtId = o.optInt("district_id"),
                                city = o.optString("city"),
                                stateId = o.optInt("state_id"),
                                state = o.optString("state"),
                                countryId = o.optInt("country_id"),
                                country = o.optString("country")
                            )
                        )
                    }
                }
                ApiResult(true, data = items)
            }
        } catch (e: Exception) {
            ApiResult(false, e.localizedMessage ?: "Network error")
        }
    }

    suspend fun searchTehsils(districtId: Int, q: String): ApiResult<List<TehsilItem>> =
        withContext(Dispatchers.IO) {
            try {
                val req = Request.Builder()
                    .url("$SAMITI_REG_URL?ajax=tehsils&district_id=$districtId&q=${enc(q.trim())}")
                    .get()
                    .build()
                client.newCall(req).execute().use { resp ->
                    val json = JSONObject(resp.body?.string().orEmpty())
                    val arr = json.optJSONArray("list") ?: JSONArray()
                    val items = buildList {
                        for (i in 0 until arr.length()) {
                            val o = arr.getJSONObject(i)
                            add(
                                TehsilItem(
                                    id = o.optInt("id"),
                                    nameEn = o.optString("name_en"),
                                    nameHi = o.optString("name_hi")
                                )
                            )
                        }
                    }
                    ApiResult(true, data = items)
                }
            } catch (e: Exception) {
                ApiResult(false, e.localizedMessage ?: "Network error")
            }
        }

    suspend fun sendEmailOtp(email: String, name: String, isSamiti: Boolean): ApiResult<Unit> =
        withContext(Dispatchers.IO) {
            val base = if (isSamiti) SAMITI_REG_URL else SANATANAM_REG_URL
            try {
                val form = FormBody.Builder()
                    .add("sub", "send")
                    .add("email", email.trim())
                    .add("name", name.ifBlank { "User" })
                    .build()
                val req = Request.Builder()
                    .url("$base?ajax=email_otp")
                    .post(form)
                    .build()
                client.newCall(req).execute().use { resp ->
                    val json = JSONObject(resp.body?.string().orEmpty())
                    ApiResult(json.optBoolean("ok", false), json.optString("msg", ""))
                }
            } catch (e: Exception) {
                ApiResult(false, e.localizedMessage ?: "Network error")
            }
        }

    suspend fun verifyEmailOtp(otp: String, isSamiti: Boolean): ApiResult<Unit> =
        withContext(Dispatchers.IO) {
            val base = if (isSamiti) SAMITI_REG_URL else SANATANAM_REG_URL
            try {
                val form = FormBody.Builder()
                    .add("sub", "verify")
                    .add("otp", otp.trim())
                    .build()
                val req = Request.Builder()
                    .url("$base?ajax=email_otp")
                    .post(form)
                    .build()
                client.newCall(req).execute().use { resp ->
                    val json = JSONObject(resp.body?.string().orEmpty())
                    ApiResult(json.optBoolean("ok", false), json.optString("msg", "Invalid or expired OTP"))
                }
            } catch (e: Exception) {
                ApiResult(false, e.localizedMessage ?: "Network error")
            }
        }

    suspend fun fetchSamitiPlans(): ApiResult<List<SubscriptionPlan>> = withContext(Dispatchers.IO) {
        try {
            val req = Request.Builder().url(SAMITI_REG_URL).get().build()
            client.newCall(req).execute().use { resp ->
                val html = resp.body?.string().orEmpty()
                val regex = Regex("""plans\s*:\s*(\[\s*\{.*?\}\s*\])""", RegexOption.DOT_MATCHES_ALL)
                val match = regex.find(html)
                if (match != null) {
                    val arr = JSONArray(match.groupValues[1])
                    val list = buildList {
                        for (i in 0 until arr.length()) {
                            val o = arr.getJSONObject(i)
                            val ageRaw = if (o.isNull("age_limit_max")) null else o.optInt("age_limit_max", 0).takeIf { it > 0 }
                            add(
                                SubscriptionPlan(
                                    id = o.optInt("id"),
                                    planCode = o.optString("plan_code"),
                                    planTitle = o.optString("plan_title"),
                                    price = o.optDouble("price", 0.0),
                                    membershipType = o.optString("membership_type"),
                                    validityType = o.optString("validity_type"),
                                    ageLimitMax = ageRaw,
                                    badgeIcon = o.optString("badge_icon", "").takeIf { it.isNotBlank() }?.let { resolveUrl(it) }
                                )
                            )
                        }
                    }
                    return@withContext ApiResult(true, data = list)
                }
                ApiResult(false, "Could not load membership plans from server")
            }
        } catch (e: Exception) {
            ApiResult(false, e.localizedMessage ?: "Network error")
        }
    }

    // -------------------------------------------------------------------------
    // FINAL REGISTRATION SUBMISSIONS + RECEIPT FETCH
    // -------------------------------------------------------------------------
    suspend fun registerSamiti(payload: JSONObject): ApiResult<RegistrationReceiptData> =
        withContext(Dispatchers.IO) {
            try {
                val req = Request.Builder()
                    .url("$SAMITI_REG_URL?ajax=register")
                    .post(payload.toString().toRequestBody(jsonMediaType))
                    .build()

                client.newCall(req).execute().use { resp ->
                    val raw = resp.body?.string().orEmpty()
                    val json = JSONObject(raw)
                    if (!json.optBoolean("ok", false)) {
                        return@withContext ApiResult(false, json.optString("msg", "Registration failed"))
                    }
                    val redirectUrl = json.optString("redirect", RECEIPT_URL).ifBlank { RECEIPT_URL }
                    val serverReceipt = fetchReceiptFromServer(redirectUrl)
                    val fallback = RegistrationReceiptData(
                        fullName = payload.optString("fullName"),
                        username = payload.optString("username"),
                        email = payload.optString("email"),
                        password = json.optString("password", ""),
                        mobileNumber = payload.optString("mobile"),
                        registeredBy = "Self Registration",
                        registeredAt = SimpleDateFormat("dd-MM-yyyy HH:mm", Locale.getDefault()).format(Date()),
                        profileImageUrl = LOGO_SANATANAM,
                        profileLocalDataUrl = payload.optString("profileDataUrl")
                    )
                    val finalReceipt = serverReceipt?.copy(
                        profileLocalDataUrl = payload.optString("profileDataUrl")
                    ) ?: fallback
                    ApiResult(true, "Success", finalReceipt)
                }
            } catch (e: Exception) {
                ApiResult(false, e.localizedMessage ?: "Network error")
            }
        }

    suspend fun registerSanatanam(payload: JSONObject): ApiResult<RegistrationReceiptData> =
        withContext(Dispatchers.IO) {
            try {
                val req = Request.Builder()
                    .url("$SANATANAM_REG_URL?ajax=register")
                    .post(payload.toString().toRequestBody(jsonMediaType))
                    .build()

                client.newCall(req).execute().use { resp ->
                    val raw = resp.body?.string().orEmpty()
                    val json = JSONObject(raw)
                    if (!json.optBoolean("ok", false)) {
                        return@withContext ApiResult(false, json.optString("msg", "Registration failed"))
                    }
                    val redirectUrl = json.optString("redirect", RECEIPT_URL).ifBlank { RECEIPT_URL }
                    val serverReceipt = fetchReceiptFromServer(redirectUrl)
                    val chosenUser = payload.optString("username")
                    val chosenPass = payload.optString("password")
                    val fallback = RegistrationReceiptData(
                        fullName = payload.optString("fullName"),
                        username = json.optString("username", chosenUser).ifBlank { chosenUser },
                        email = payload.optString("email"),
                        password = json.optString("password", chosenPass).ifBlank { chosenPass },
                        mobileNumber = payload.optString("mobile"),
                        registeredBy = "Self Registration",
                        registeredAt = SimpleDateFormat("dd-MM-yyyy HH:mm", Locale.getDefault()).format(Date()),
                        profileImageUrl = LOGO_SANATANAM,
                        profileLocalDataUrl = payload.optString("profileDataUrl")
                    )
                    val finalReceipt = serverReceipt?.let { rec ->
                        rec.copy(
                            username = rec.username.ifBlank { chosenUser },
                            password = rec.password.ifBlank { chosenPass },
                            profileLocalDataUrl = payload.optString("profileDataUrl")
                        )
                    } ?: fallback
                    ApiResult(true, "Success", finalReceipt)
                }
            } catch (e: Exception) {
                ApiResult(false, e.localizedMessage ?: "Network error")
            }
        }

    private fun fetchReceiptFromServer(url: String = RECEIPT_URL): RegistrationReceiptData? {
        return try {
            val req = Request.Builder().url(resolveUrl(url)).get().build()
            client.newCall(req).execute().use { resp ->
                val html = resp.body?.string().orEmpty()
                if (!html.contains("USER REGISTRATION RECEIPT")) return null

                fun byId(id: String): String {
                    val r = Regex("""id="$id"[^>]*>(.*?)</""", setOf(RegexOption.DOT_MATCHES_ALL))
                    return r.find(html)?.groupValues?.getOrNull(1)?.let { decodeHtml(it) }.orEmpty()
                }

                fun byLabel(label: String): String {
                    val r = Regex(
                        """<span class="label">\s*${Regex.escape(label)}\s*</span>\s*<span[^>]*class="value"[^>]*>(.*?)</span>""",
                        setOf(RegexOption.DOT_MATCHES_ALL)
                    )
                    return r.find(html)?.groupValues?.getOrNull(1)?.let { decodeHtml(it) }.orEmpty()
                }

                val profileSrc = Regex("""id="profilePhoto"[^>]*src="([^"]+)"""")
                    .find(html)?.groupValues?.getOrNull(1)?.let { resolveUrl(it) } ?: LOGO_SANATANAM

                val fullName = byId("nameValue").ifBlank { byId("userName") }
                val rawUser = byId("usernameValue").removePrefix("@")
                val email = byId("emailValue")
                val pass = byId("passwordValue").let { if (it == "—") "" else it }
                val mobile = byLabel("MOBILE")
                val regBy = byLabel("REGISTERED BY").ifBlank { "Self Registration" }
                val regAt = byLabel("DATE").ifBlank {
                    SimpleDateFormat("dd-MM-yyyy HH:mm", Locale.getDefault()).format(Date())
                }

                RegistrationReceiptData(
                    fullName = fullName.ifBlank { "Member" },
                    username = rawUser,
                    email = email,
                    password = pass,
                    mobileNumber = mobile,
                    registeredBy = regBy,
                    registeredAt = regAt,
                    profileImageUrl = profileSrc
                )
            }
        } catch (_: Exception) {
            null
        }
    }

    // -------------------------------------------------------------------------
    // PORTAL / DASHBOARD
    // -------------------------------------------------------------------------
    suspend fun fetchDashboardData(): ApiResult<DashboardData> = withContext(Dispatchers.IO) {
        try {
            val req = Request.Builder().url(DASHBOARD_URL).get().build()
            client.newCall(req).execute().use { resp ->
                val finalUrl = resp.request.url.toString()
                val html = resp.body?.string().orEmpty()
                if (finalUrl.contains("login.php") || html.contains("id=\"loginForm\"")) {
                    sessionManager.setLoggedIn(false)
                    return@withContext ApiResult(false, "Session expired", DashboardData(isLoggedIn = false))
                }

                fun matchFirst(pattern: String): String =
                    Regex(pattern, setOf(RegexOption.DOT_MATCHES_ALL))
                        .find(html)?.groupValues?.getOrNull(1)?.let { decodeHtml(it) }.orEmpty()

                fun matchAttr(pattern: String): String =
                    Regex(pattern, setOf(RegexOption.DOT_MATCHES_ALL))
                        .find(html)?.groupValues?.getOrNull(1)?.trim().orEmpty()

                val coverPhoto = matchAttr("""id="coverImageEl"\s+src="([^"]+)"""").ifBlank { LOGO_SANATANAM }
                val profilePhoto = matchAttr("""id="avatarImageEl"\s+src="([^"]+)"""").ifBlank { LOGO_SANATANAM }
                val profileFrame = matchAttr("""class="frame-overlay-img"[^>]*src="([^"]+)"""")
                val frameRibbon = matchFirst("""class="frame-ribbon">(.*?)</span>""")
                val displayName = matchFirst("""class="user-fullname">(.*?)</h1>""").ifBlank { "सनातन सदस्य" }
                val handleLine = matchFirst("""class="handle-badge-line"[^>]*>.*?<span>@([^<]+)</span>""")
                val badgeIcon = matchAttr("""class="verified-m-badge"[^>]*>\s*<img\s+src="([^"]+)"""")
                val hasVerified = html.contains("class=\"verified-m-badge\"")
                val membershipLabel = matchFirst("""class="sadasyata-tag"[^>]*>.*?सदस्यता:\s*(.*?)</span>""")
                val padTitle = matchFirst("""class="pad-tag"[^>]*>.*?पद:\s*(.*?)</span>""")
                val bio = matchFirst("""class="bio-box">(.*?)</p>""")
                val locationText = matchFirst("""class="place-pill"[^>]*>.*?<span>(.*?)</span>""")

                val orgLink = matchAttr("""<a\s+href="([^"]+)"\s+class="org-card"""")
                    .ifBlank { "$BASE_URL/sangam/profile/shri_sanatanam" }
                val orgPhoto = matchAttr("""class="org-card"[^>]*>.*?<img\s+src="([^"]+)"""").ifBlank { LOGO_SANATANAM }
                val orgName = matchFirst("""class="org-name">(.*?)</div>""").ifBlank { "Shri Sanatanam" }
                val orgTagline = matchFirst("""class="org-tagline">(.*?)</div>""").ifBlank { "सनातन का शाश्वत मार्ग" }

                val walletAmounts = Regex("""class="wallet-amount-val">(.*?)</div>""", RegexOption.DOT_MATCHES_ALL)
                    .findAll(html).map { decodeHtml(it.groupValues[1]) }.toList()
                val inrDisplay = walletAmounts.getOrNull(0) ?: "₹ 0.00"
                val ppDisplay = walletAmounts.getOrNull(1) ?: "0 Pts"

                val refCode = matchFirst("""id="refCodeUpperEl">(.*?)</div>""").ifBlank { "SNMP-000001" }
                val refLink = matchFirst("""id="refLinkTextEl">(.*?)</div>""")
                    .ifBlank { "$SANATANAM_REG_URL?ref=$refCode" }

                val drawerLinks = Regex("""onclick="location\.href='([^']+)'"""")
                    .findAll(html).map { it.groupValues[1] }.toList()

                val profileUrl = drawerLinks.firstOrNull { it.contains("/sangam/profile/") && !it.contains("/share/") && !it.contains("/id-card/") }
                    ?: "$BASE_URL/sangam/profile/${handleLine.ifBlank { refCode }}"
                val shareUrl = drawerLinks.firstOrNull { it.contains("/sangam/profile/share/") }
                    ?: "$BASE_URL/sangam/profile/share/${handleLine.ifBlank { refCode }}"
                val idCardUrl = drawerLinks.firstOrNull { it.contains("/sangam/profile/id-card/") }
                    ?: "$BASE_URL/sangam/profile/id-card/${handleLine.ifBlank { refCode }}"

                sessionManager.setLoggedIn(true)
                sessionManager.updateHeaderSummary(
                    displayName = displayName,
                    username = handleLine,
                    photoUrl = resolveUrl(profilePhoto),
                    caption = if (hasVerified) "समिति सदस्य" else "सनातन सदस्य"
                )

                ApiResult(
                    ok = true,
                    data = DashboardData(
                        isLoggedIn = true,
                        displayName = displayName,
                        username = handleLine,
                        identity = refCode,
                        bio = bio,
                        locationText = locationText,
                        profilePhotoUrl = resolveUrl(profilePhoto),
                        coverPhotoUrl = resolveUrl(coverPhoto),
                        profileFrameUrl = resolveUrl(profileFrame),
                        badgeIconUrl = resolveUrl(badgeIcon),
                        frameRibbon = frameRibbon,
                        isSamitiUser = hasVerified,
                        membershipLabel = membershipLabel,
                        padTitle = padTitle,
                        orgName = orgName,
                        orgTagline = orgTagline,
                        orgPhotoUrl = resolveUrl(orgPhoto),
                        orgLinkUrl = resolveUrl(orgLink),
                        inrBalanceDisplay = inrDisplay,
                        ppBalanceDisplay = ppDisplay,
                        referralCode = refCode,
                        referralLink = refLink,
                        profileUrl = profileUrl,
                        shareProfileUrl = shareUrl,
                        idCardUrl = idCardUrl
                    )
                )
            }
        } catch (e: Exception) {
            ApiResult(false, e.localizedMessage ?: "Network error")
        }
    }

    // -------------------------------------------------------------------------
    // INR WALLET (REAL FETCH + ADD MONEY + WITHDRAW MONEY)
    // -------------------------------------------------------------------------
    suspend fun fetchInrWalletData(): ApiResult<InrWalletData> = withContext(Dispatchers.IO) {
        try {
            val req = Request.Builder().url(INR_WALLET_URL).get().build()
            client.newCall(req).execute().use { resp ->
                val finalUrl = resp.request.url.toString()
                val html = resp.body?.string().orEmpty()
                if (finalUrl.contains("login.php") || html.contains("id=\"loginForm\"")) {
                    return@withContext ApiResult(false, "Please log in first")
                }
                ApiResult(true, data = parseInrWalletHtml(html))
            }
        } catch (e: Exception) {
            ApiResult(false, e.localizedMessage ?: "Network error")
        }
    }

    suspend fun submitAddMoney(
        amount: String,
        bankingName: String,
        transactionId: String
    ): ApiResult<InrWalletData> = withContext(Dispatchers.IO) {
        try {
            val form = FormBody.Builder()
                .add("wallet_action", "add_money_submit")
                .add("amount", amount.trim())
                .add("banking_name", bankingName.trim())
                .add("transaction_id", transactionId.trim())
                .add("agree_add", "1")
                .build()

            val req = Request.Builder()
                .url(INR_WALLET_URL)
                .post(form)
                .build()

            client.newCall(req).execute().use { resp ->
                val html = resp.body?.string().orEmpty()
                val data = parseInrWalletHtml(html)
                val ok = data.flashErr.isBlank()
                val msg = data.flashOk.ifBlank { data.flashErr }
                ApiResult(ok, msg, data)
            }
        } catch (e: Exception) {
            ApiResult(false, e.localizedMessage ?: "Network error")
        }
    }

    suspend fun submitWithdrawMoney(
        amount: String,
        bankingName: String,
        mobileOrUpi: String
    ): ApiResult<InrWalletData> = withContext(Dispatchers.IO) {
        try {
            val form = FormBody.Builder()
                .add("wallet_action", "withdraw_money_submit")
                .add("wd_amount", amount.trim())
                .add("wd_banking_name", bankingName.trim())
                .add("wd_mobile_or_upi", mobileOrUpi.trim())
                .add("agree_wd", "1")
                .build()

            val req = Request.Builder()
                .url(INR_WALLET_URL)
                .post(form)
                .build()

            client.newCall(req).execute().use { resp ->
                val html = resp.body?.string().orEmpty()
                val data = parseInrWalletHtml(html)
                val ok = data.flashErr.isBlank()
                val msg = data.flashOk.ifBlank { data.flashErr }
                ApiResult(ok, msg, data)
            }
        } catch (e: Exception) {
            ApiResult(false, e.localizedMessage ?: "Network error")
        }
    }

    private fun parseInrWalletHtml(html: String): InrWalletData {
        val lang = Regex("""<html\s+lang="([^"]+)"""").find(html)?.groupValues?.getOrNull(1) ?: "hi"
        val balStr = Regex("""class="iw-bal">(.*?)</div>""", RegexOption.DOT_MATCHES_ALL)
            .find(html)?.groupValues?.getOrNull(1)?.let { decodeHtml(it) } ?: "₹0.00"
        val balNum = balStr.replace("₹", "").replace(",", "").trim().toDoubleOrNull() ?: 0.0

        val flashOk = Regex("""class="iw-flash iw-flash-ok">(.*?)</div>""", RegexOption.DOT_MATCHES_ALL)
            .find(html)?.groupValues?.getOrNull(1)?.let { decodeHtml(it) }.orEmpty()
        val flashErr = Regex("""class="iw-flash iw-flash-err">(.*?)</div>""", RegexOption.DOT_MATCHES_ALL)
            .find(html)?.groupValues?.getOrNull(1)?.let { decodeHtml(it) }.orEmpty()

        val txRegex = Regex(
            """<a\s+class="iw-row\s+(iw-row-cr|iw-row-dr)"\s+href="([^"]+)">(.*?)</a>""",
            RegexOption.DOT_MATCHES_ALL
        )
        val transactions = txRegex.findAll(html).map { m ->
            val cls = m.groupValues[1]
            val href = m.groupValues[2]
            val inner = m.groupValues[3]

            val party = Regex("""class="iw-party">(.*?)</div>""", RegexOption.DOT_MATCHES_ALL)
                .find(inner)?.groupValues?.getOrNull(1)?.let { decodeHtml(it) }.orEmpty()
            val time = Regex("""class="iw-time">(.*?)</div>""", RegexOption.DOT_MATCHES_ALL)
                .find(inner)?.groupValues?.getOrNull(1)?.let { decodeHtml(it) }.orEmpty()
            val amt = Regex("""class="iw-amt[^"]*">(.*?)</div>""", RegexOption.DOT_MATCHES_ALL)
                .find(inner)?.groupValues?.getOrNull(1)?.let { decodeHtml(it) }.orEmpty()
            val st = Regex("""class="iw-st">(.*?)</span>""", RegexOption.DOT_MATCHES_ALL)
                .find(inner)?.groupValues?.getOrNull(1)?.let { decodeHtml(it) }.orEmpty()

            val txId = href.substringAfterLast("/").trim()
            WalletTransactionItem(
                txId = txId,
                isCredit = cls == "iw-row-cr",
                actorLabel = party,
                timestampText = time,
                amountText = amt,
                statusLabel = st,
                receiptUrl = resolveUrl(href)
            )
        }.toList()

        return InrWalletData(
            balance = balNum,
            balanceFormatted = balStr,
            lang = lang,
            flashOk = flashOk,
            flashErr = flashErr,
            transactions = transactions
        )
    }

    suspend fun logout() = withContext(Dispatchers.IO) {
        try {
            client.newCall(Request.Builder().url(LOGOUT_URL).get().build()).execute().close()
        } catch (_: Exception) {
        }
        cookieJar.clear()
        sessionManager.clearSession()
    }
}
