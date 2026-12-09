package com.example.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

class GranthalayRepository(private val api: SanatanApiClient) {

    fun extractBookSlug(rawUrlOrSlug: String): String? {
        val cleaned = rawUrlOrSlug.trim()
        if (cleaned.isEmpty()) return null
        if (!cleaned.contains("/") && !cleaned.contains("?")) {
            val lower = cleaned.lowercase()
            if (lower in setOf("search.php", "scan-search.php", "history.php", "books.php", "index.php", "about.php")) {
                return null
            }
            return cleaned
        }
        val querySlug = Regex("""[?&](?:slug|book)=([^&]+)""").find(cleaned)?.groupValues?.getOrNull(1)
        if (!querySlug.isNullOrBlank()) return querySlug.trim()

        val match = Regex("""/granthalay/([^/?#]+)""").find(cleaned)
        val seg = match?.groupValues?.getOrNull(1)?.trim()?.trimEnd('/') ?: return null
        val lower = seg.lowercase()
        if (lower.isEmpty() ||
            lower.endsWith(".php") ||
            lower.endsWith(".png") ||
            lower.endsWith(".jpg") ||
            lower in setOf("index", "search", "scan-search", "history", "books", "my-books", "purchased", "about", "assets")
        ) {
            return null
        }
        return seg
    }

    fun extractCategoryCode(urlOrCode: String): String? {
        val raw = urlOrCode.trim()
        if (raw.isEmpty()) return null
        if (!raw.contains("/") && !raw.contains("?") && !raw.contains("=")) return raw
        return Regex("""[?&]cat=([^&#]+)""").find(raw)?.groupValues?.getOrNull(1)?.trim()?.takeIf { it.isNotEmpty() }
    }

    suspend fun fetchDashboard(): ApiResult<GranthalayDashboardData> = withContext(Dispatchers.Default) {
        val res = api.getHtml(SanatanApiClient.GRANTHALAY_URL)
        if (!res.ok || res.data == null) {
            return@withContext ApiResult(false, res.message.ifBlank { "Unable to load Granthalay" })
        }
        val html = res.data.second
        if (html.isBlank()) {
            return@withContext ApiResult(false, "Empty response from Granthalay server")
        }

        val slides = parseSlides(html)
        val featuredBooks = parseSectionBooks(html, listOf("Featured Books", "विशेष पुस्तकें", "featured"))
        val allDeities = parseDeityCards(html)
        val maleDeities = parseSectionDeities(html, listOf("Male Deities", "देवता")).ifEmpty { allDeities }
        val femaleDeities = parseSectionDeities(html, listOf("Female Deities", "देवी"))
        val followingBooks = parseSectionBooks(html, listOf("फ़ॉलो करते हैं", "Following"))
        val purchasedBooks = parseSectionBooks(html, listOf("Your Books", "खरीदी गई पुस्तकें"))
        val authorBlocks = parseAuthorBlocks(html)
        val categorySections = parseCategorySections(html)

        // Fallback featured/category books if server uses slightly different section headings
        val fallbackBooks = if (featuredBooks.isEmpty() && categorySections.isEmpty()) {
            parseGenericBookLinks(html)
        } else {
            emptyList()
        }

        ApiResult(
            ok = true,
            data = GranthalayDashboardData(
                slides = slides,
                featuredBooks = featuredBooks.ifEmpty { fallbackBooks.take(10) },
                maleDeities = maleDeities,
                femaleDeities = femaleDeities,
                followingBooks = followingBooks,
                purchasedBooks = purchasedBooks,
                authorBlocks = authorBlocks,
                categorySections = categorySections
            )
        )
    }

    suspend fun fetchBookDetail(slug: String): ApiResult<GranthalayBookDetailData> = withContext(Dispatchers.Default) {
        val cleanSlug = slug.trim().trim('/')
        val url = "${SanatanApiClient.GRANTHALAY_URL}$cleanSlug"
        val res = api.getHtml(url)
        if (!res.ok || res.data == null) {
            return@withContext ApiResult(false, res.message.ifBlank { "Failed to load book details" })
        }
        val html = res.data.second
        if (html.isBlank()) {
            return@withContext ApiResult(false, "Book page unavailable")
        }

        val title = firstText(html, """<h1[^>]*class="[^"]*book-title[^"]*"[^>]*>(.*?)</h1>""")
            .ifBlank { firstText(html, """<h1[^>]*>(.*?)</h1>""") }
            .ifBlank { cleanSlug.replace("-", " ") }

        val tagline = firstText(html, """class="[^"]*(?:book-tagline|tagline|book-sub)[^"]*"[^>]*>(.*?)</""")
        val bookCode = firstText(html, """class="[^"]*(?:code-badge|book-code)[^"]*"[^>]*>(.*?)</""")
            .ifBlank { firstText(html, """कोड[:\s]*([^<\n]+)""") }
        val ribbonText = firstText(html, """class="[^"]*sacred-ribbon[^"]*"[^>]*>(.*?)</""")
            .ifBlank { "📖 केवल ई-बुक डिजिटल पाठ" }

        val mediaItems = parseBookMedia(html)
        val categories = Regex("""class="[^"]*(?:cat-pill|cat-chip|book-cat)[^"]*"[^>]*>(.*?)</""", RegexOption.DOT_MATCHES_ALL)
            .findAll(html).map { api.decodeHtmlText(it.groupValues[1]) }
            .filter { it.isNotBlank() }.distinct().toList()

        val readUrl = firstJsString(html, "BOOK_READ_URL")
            .ifBlank { "${SanatanApiClient.GRANTHALAY_URL}$cleanSlug/read/" }
        val shareTitle = firstJsString(html, "SHARE_TITLE").ifBlank { title }
        val shareUrl = firstJsString(html, "SHARE_URL").ifBlank { url }
        val walletBal = firstJsNumber(html, "WALLET_BAL_NUM") ?: 0.0
        val priceNum = firstJsNumber(html, "BOOK_PRICE_NUM") ?: 0.0
        val isLoggedIn = html.contains(Regex("""IS_LOGGED_IN\s*=\s*true"""))
        val hasPurchased = html.contains("खरीदी गई") || html.contains("Already Purchased", ignoreCase = true) ||
            (html.contains("अभी पढ़ें") && priceNum > 0.0)
        val isFree = priceNum <= 0.0
        val canRead = isFree || hasPurchased || html.contains("btn-read-now") || html.contains("अभी पढ़ें")

        val priceLabel = if (isFree) "निःशुल्क" else "₹${priceNum.toInt()}"
        val walletFormatted = "₹${String.format("%.2f", walletBal)}"

        val language = firstText(html, """भाषा\s*</[^>]+>\s*<[^>]+>(.*?)</""")
            .ifBlank { firstText(html, """Language\s*</[^>]+>\s*<[^>]+>(.*?)</""") }
            .ifBlank { "हिन्दी / संस्कृत" }
        val totalPages = firstText(html, """कुल पृष्ठ\s*</[^>]+>\s*<[^>]+>(.*?)</""")
            .ifBlank { firstText(html, """Pages\s*</[^>]+>\s*<[^>]+>(.*?)</""") }
            .ifBlank { "—" }

        val introSection = extractPanel(html, "panel-intro")
        val introParagraphs = Regex("""<p[^>]*>(.*?)</p>""", RegexOption.DOT_MATCHES_ALL)
            .findAll(introSection)
            .map { api.decodeHtmlText(it.groupValues[1]) }
            .filter { it.isNotBlank() }
            .toList()
            .ifEmpty {
                val decoded = api.decodeHtmlText(introSection)
                if (decoded.isNotBlank()) listOf(decoded) else emptyList()
            }

        val authorsSection = extractPanel(html, "panel-authors")
        val contributors = parseContributors(authorsSection)

        val publisherSection = extractPanel(html, "panel-publisher")
        val publisherName = firstText(publisherSection, """class="[^"]*pub-name[^"]*"[^>]*>(.*?)</""")
            .ifBlank { firstText(publisherSection, """<strong[^>]*>(.*?)</strong>""") }
            .ifBlank { "श्री सनातनम् प्रकाशन" }
        val publisherUrl = firstAttr(publisherSection, """href="([^"]*sangam[^"]*)"""")
            .let { if (it.isNotBlank()) api.resolveAbsoluteUrl(it) else "${SanatanApiClient.BASE_URL}/sangam/profile/shri_sanatanam" }
        val publisherPhoto = firstAttr(publisherSection, """<img[^>]*src="([^"]+)"""")
            .let { if (it.isNotBlank()) api.resolveAbsoluteUrl(it) else SanatanApiClient.LOGO_SANATANAM }
        val metaRows = parseMetaRows(publisherSection)

        val khandsSection = extractPanel(html, "panel-khands")
        val relatedKhands = parseRelatedKhands(khandsSection)

        val deities = parseDeityCards(html)
        val suggestions = parseCategorySections(html, cardClassHint = "sug-book-card")

        ApiResult(
            ok = true,
            data = GranthalayBookDetailData(
                slug = cleanSlug,
                title = title,
                tagline = tagline,
                bookCode = bookCode,
                ribbonText = ribbonText,
                language = language,
                totalPages = totalPages,
                priceLabel = priceLabel,
                priceNumeric = priceNum,
                walletBalanceNumeric = walletBal,
                walletBalanceFormatted = walletFormatted,
                canReadBook = canRead,
                isFreeForUser = isFree,
                hasPurchasedBook = hasPurchased,
                isLoggedIn = isLoggedIn,
                readUrl = api.resolveAbsoluteUrl(readUrl),
                shareTitle = shareTitle,
                shareUrl = api.resolveAbsoluteUrl(shareUrl),
                mediaItems = mediaItems,
                categories = categories,
                introParagraphs = introParagraphs,
                contributors = contributors,
                relatedDeities = deities,
                publisherName = publisherName,
                publisherUrl = publisherUrl,
                publisherPhotoUrl = publisherPhoto,
                metaRows = metaRows,
                relatedKhands = relatedKhands,
                suggestions = suggestions
            )
        )
    }

    suspend fun buyBook(slug: String): BookPurchaseResult = withContext(Dispatchers.IO) {
        val cleanSlug = slug.trim().trim('/')
        val res = api.postForm(
            url = "${SanatanApiClient.GRANTHALAY_URL}$cleanSlug",
            params = mapOf("action" to "buy_book", "ajax" to "1")
        )
        if (!res.ok || res.data.isNullOrBlank()) {
            return@withContext BookPurchaseResult(
                ok = false,
                message = res.message.ifBlank { "Network error while purchasing book" }
            )
        }
        val raw = res.data.trim()
        return@withContext try {
            val json = JSONObject(raw)
            BookPurchaseResult(
                ok = json.optBoolean("ok", false),
                insufficientBalance = json.optBoolean("insufficient_balance", false),
                notLoggedIn = json.optBoolean("not_logged_in", false),
                message = json.optString("message", json.optString("msg", "")),
                amountFormatted = json.optString("amount_formatted", ""),
                walletFormatted = json.optString("wallet_formatted", ""),
                readUrl = json.optString("read_url", "").let { if (it.isNotBlank()) api.resolveAbsoluteUrl(it) else "" }
            )
        } catch (_: Exception) {
            BookPurchaseResult(ok = false, message = "Unexpected server response")
        }
    }

    suspend fun fetchSearchCatalog(): ApiResult<GranthalaySearchCatalog> = withContext(Dispatchers.Default) {
        val res = api.getHtml(SanatanApiClient.GRANTHALAY_SEARCH_URL)
        if (!res.ok || res.data == null) {
            return@withContext ApiResult(false, res.message.ifBlank { "Unable to load search catalog" })
        }
        val html = res.data.second

        val books = mutableListOf<GranthalaySearchBook>()
        extractJsJsonArray(html, "BOOKS_DATA")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                val rawSlug = o.optString("slug").ifBlank { extractBookSlug(o.optString("url")).orEmpty() }
                if (rawSlug.isBlank()) continue
                val orig = o.optDouble("price", 0.0)
                val offer = o.optDouble("offer_price", 0.0)
                val finalP = if (offer > 0) offer else orig
                val priceText = o.optString("price_label").ifBlank {
                    if (finalP <= 0.0) "निःशुल्क" else "₹${finalP.toInt()}"
                }
                books += GranthalaySearchBook(
                    slug = rawSlug,
                    title = o.optString("title"),
                    bookCode = o.optString("book_code").ifBlank { o.optString("code") },
                    coverUrl = api.resolveAbsoluteUrl(
                        o.optString("cover").ifBlank { o.optString("cover_image").ifBlank { SanatanApiClient.LOGO_SANATANAM } }
                    ),
                    priceLabel = priceText,
                    authorName = o.optString("author_name"),
                    typeLabel = o.optString("type").ifBlank { o.optString("book_type") }
                )
            }
        }

        val profiles = mutableListOf<GranthalaySearchProfile>()
        extractJsJsonArray(html, "PROFILES_DATA")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                val uname = o.optString("username").removePrefix("@")
                val url = o.optString("url").ifBlank {
                    if (uname.isNotBlank()) "${SanatanApiClient.BASE_URL}/sangam/$uname" else "${SanatanApiClient.BASE_URL}/sangam/"
                }
                profiles += GranthalaySearchProfile(
                    name = o.optString("name"),
                    username = uname,
                    photoUrl = api.resolveAbsoluteUrl(o.optString("photo").ifBlank { SanatanApiClient.LOGO_SANATANAM }),
                    subtitle = o.optString("role").ifBlank { o.optString("type") },
                    profileUrl = api.resolveAbsoluteUrl(url)
                )
            }
        }

        val browseCategories = parseBrowseCategories(html)
        val browseDeities = parseSectionDeities(html, listOf("देवी-देवता", "Deities"))
        val followedAuthors = parseSectionDeities(html, listOf("फ़ॉलो किया है", "Followed Authors"))

        ApiResult(
            ok = true,
            data = GranthalaySearchCatalog(
                books = books,
                profiles = profiles,
                browseCategories = browseCategories,
                browseDeities = browseDeities,
                followedAuthors = followedAuthors
            )
        )
    }

    // -------------------------------------------------------------------------
    // INTERNAL HTML PARSING HELPERS
    // -------------------------------------------------------------------------
    private fun parseSlides(html: String): List<GranthalaySlide> {
        val slides = mutableListOf<GranthalaySlide>()
        val slideRegex = Regex("""<(?:a|div)[^>]*class="[^"]*ss-slide[^"]*"[^>]*>(.*?)</(?:a|div)>""", RegexOption.DOT_MATCHES_ALL)
        for (m in slideRegex.findAll(html)) {
            val block = m.value
            val href = firstAttr(block, """href="([^"]+)"""")
            val img = firstAttr(block, """<img[^>]*src="([^"]+)"""")
            val alt = firstAttr(block, """alt="([^"]+)"""")
            if (img.isNotBlank()) {
                slides += GranthalaySlide(
                    imageUrl = api.resolveAbsoluteUrl(img),
                    linkUrl = if (href.isNotBlank()) api.resolveAbsoluteUrl(href) else "",
                    title = api.decodeHtmlText(alt)
                )
            }
        }
        return slides.distinctBy { it.imageUrl }
    }

    private fun parseSectionBooks(html: String, headingKeywords: List<String>): List<GranthalayBookCard> {
        for (kw in headingKeywords) {
            val idx = html.indexOf(kw, ignoreCase = true)
            if (idx >= 0) {
                val endIdx = (idx + 18000).coerceAtMost(html.length)
                val nextSection = html.indexOf("<section", idx + kw.length)
                val sliceEnd = if (nextSection in (idx + 1)..endIdx) nextSection else endIdx
                val chunk = html.substring(idx, sliceEnd)
                val parsed = parseGenericBookLinks(chunk)
                if (parsed.isNotEmpty()) return parsed
            }
        }
        return emptyList()
    }

    private fun parseGenericBookLinks(chunk: String): List<GranthalayBookCard> {
        val out = mutableListOf<GranthalayBookCard>()
        val seen = mutableSetOf<String>()
        val cardRegex = Regex("""<a\s+[^>]*href="([^"]*granthalay/[^"]+)"[^>]*>(.*?)</a>""", RegexOption.DOT_MATCHES_ALL)
        for (m in cardRegex.findAll(chunk)) {
            val href = m.groupValues[1]
            val slug = extractBookSlug(href) ?: continue
            if (!seen.add(slug)) continue
            val inner = m.groupValues[2]
            val img = firstAttr(inner, """<img[^>]*src="([^"]+)"""")
            if (img.isBlank()) continue

            val title = firstText(inner, """class="[^"]*(?:book-title|fc-title|mb-title|title)[^"]*"[^>]*>(.*?)</""")
                .ifBlank { firstText(inner, """<h3[^>]*>(.*?)</h3>""") }
                .ifBlank { api.decodeHtmlText(firstAttr(inner, """alt="([^"]+)"""")) }
                .ifBlank { slug.replace("-", " ") }

            val price = firstText(inner, """class="[^"]*(?:price-pill|book-price|price)[^"]*"[^>]*>(.*?)</""")
                .ifBlank { "निःशुल्क" }
            val strike = firstText(inner, """class="[^"]*price-strike[^"]*"[^>]*>(.*?)</""")
            val sub = firstText(inner, """class="[^"]*(?:book-author|author-name|fc-sub|book-tagline)[^"]*"[^>]*>(.*?)</""")
            val isFeat = inner.contains("featured-ribbon") || inner.contains("Featured", ignoreCase = true)

            out += GranthalayBookCard(
                slug = slug,
                title = title,
                coverUrl = api.resolveAbsoluteUrl(img),
                priceLabel = price,
                isFree = price.contains("निःशुल्क") || price.contains("Free", ignoreCase = true),
                authorOrSub = sub,
                fullUrl = api.resolveAbsoluteUrl(href),
                originalPriceLabel = strike,
                isFeatured = isFeat
            )
        }
        return out
    }

    private fun parseDeityCards(html: String): List<GranthalayDeity> {
        val out = mutableListOf<GranthalayDeity>()
        val seen = mutableSetOf<String>()
        val regex = Regex("""<a\s+[^>]*href="([^"]*sangam/[^"]+)"[^>]*>(.*?)</a>""", RegexOption.DOT_MATCHES_ALL)
        for (m in regex.findAll(html)) {
            val href = m.groupValues[1]
            val abs = api.resolveAbsoluteUrl(href)
            if (!seen.add(abs)) continue
            val inner = m.groupValues[2]
            val img = firstAttr(inner, """<img[^>]*src="([^"]+)"""")
            if (img.isBlank()) continue
            val name = firstText(inner, """class="[^"]*(?:deity-name|name|title)[^"]*"[^>]*>(.*?)</""")
                .ifBlank { api.decodeHtmlText(inner).lineSequence().firstOrNull()?.trim().orEmpty() }
            if (name.isBlank()) continue
            val uname = abs.substringAfterLast("/").trim()
            out += GranthalayDeity(
                name = name,
                username = uname,
                imageUrl = api.resolveAbsoluteUrl(img),
                profileUrl = abs
            )
        }
        return out
    }

    private fun parseSectionDeities(html: String, keywords: List<String>): List<GranthalayDeity> {
        for (kw in keywords) {
            val idx = html.indexOf(kw, ignoreCase = true)
            if (idx >= 0) {
                val endIdx = (idx + 14000).coerceAtMost(html.length)
                val nextSection = html.indexOf("<section", idx + kw.length)
                val sliceEnd = if (nextSection in (idx + 1)..endIdx) nextSection else endIdx
                val list = parseDeityCards(html.substring(idx, sliceEnd))
                if (list.isNotEmpty()) return list
            }
        }
        return emptyList()
    }

    private fun parseAuthorBlocks(html: String): List<GranthalayAuthorBlock> {
        val out = mutableListOf<GranthalayAuthorBlock>()
        val authorRegex = Regex("""class="[^"]*author-box[^"]*"[^>]*>(.*?)(?=<div[^>]*class="[^"]*author-box|</section>)""", RegexOption.DOT_MATCHES_ALL)
        for (m in authorRegex.findAll(html)) {
            val chunk = m.groupValues[1]
            val link = firstAttr(chunk, """<a[^>]*href="([^"]*sangam/[^"]+)"""")
            val photo = firstAttr(chunk, """<img[^>]*src="([^"]+)"""")
            val name = firstText(chunk, """class="[^"]*author-name[^"]*"[^>]*>(.*?)</""")
                .ifBlank { firstText(chunk, """<strong[^>]*>(.*?)</strong>""") }
            if (name.isBlank()) continue
            val role = firstText(chunk, """class="[^"]*author-role[^"]*"[^>]*>(.*?)</""").ifBlank { "लेखक" }
            val uname = firstText(chunk, """@([A-Za-z0-9_.-]+)""")
            val books = parseGenericBookLinks(chunk)
            out += GranthalayAuthorBlock(
                name = name,
                role = role,
                username = uname,
                photoUrl = api.resolveAbsoluteUrl(photo.ifBlank { SanatanApiClient.LOGO_SANATANAM }),
                profileUrl = api.resolveAbsoluteUrl(link.ifBlank { "${SanatanApiClient.BASE_URL}/sangam/" }),
                books = books
            )
        }
        return out
    }

    private fun parseCategorySections(
        html: String,
        cardClassHint: String = "section-block"
    ): List<GranthalayCategorySection> {
        val out = mutableListOf<GranthalayCategorySection>()
        val secRegex = Regex("""<section[^>]*class="[^"]*$cardClassHint[^"]*"[^>]*>(.*?)</section>""", RegexOption.DOT_MATCHES_ALL)
        for (m in secRegex.findAll(html)) {
            val chunk = m.groupValues[1]
            val title = firstText(chunk, """<h2[^>]*>(.*?)</h2>""")
                .ifBlank { firstText(chunk, """class="[^"]*sec-title[^"]*"[^>]*>(.*?)</""") }
            if (title.isBlank()) continue
            val viewAll = firstAttr(chunk, """href="([^"]*\?cat=[^"]+)"""")
            val catCode = extractCategoryCode(viewAll).orEmpty()
            val books = parseGenericBookLinks(chunk)
            if (books.isNotEmpty()) {
                out += GranthalayCategorySection(
                    title = title,
                    categoryCode = catCode,
                    viewAllUrl = if (viewAll.isNotBlank()) api.resolveAbsoluteUrl(viewAll) else "",
                    books = books
                )
            }
        }
        return out
    }

    private fun parseBrowseCategories(html: String): List<GranthalayBrowseCategory> {
        val idx = html.indexOf("श्रेणियाँ")
        if (idx < 0) return emptyList()
        val endIdx = (idx + 12000).coerceAtMost(html.length)
        val chunk = html.substring(idx, endIdx)
        val out = mutableListOf<GranthalayBrowseCategory>()
        val catRegex = Regex("""<a\s+[^>]*href="([^"]*\?cat=[^"]+)"[^>]*>(.*?)</a>""", RegexOption.DOT_MATCHES_ALL)
        for (m in catRegex.findAll(chunk)) {
            val href = m.groupValues[1]
            val inner = m.groupValues[2]
            val img = firstAttr(inner, """<img[^>]*src="([^"]+)"""")
            val title = firstText(inner, """class="[^"]*(?:cat-title|title|name)[^"]*"[^>]*>(.*?)</""")
                .ifBlank { api.decodeHtmlText(inner).lineSequence().firstOrNull()?.trim().orEmpty() }
            val count = firstText(inner, """class="[^"]*(?:count|sub)[^"]*"[^>]*>(.*?)</""")
            if (title.isNotBlank()) {
                out += GranthalayBrowseCategory(
                    title = title,
                    imageUrl = api.resolveAbsoluteUrl(img.ifBlank { SanatanApiClient.LOGO_SANATANAM }),
                    url = api.resolveAbsoluteUrl(href),
                    countLabel = count
                )
            }
        }
        return out
    }

    private fun parseBookMedia(html: String): List<GranthalayMediaItem> {
        val out = mutableListOf<GranthalayMediaItem>()
        extractJsJsonArray(html, "MEDIA")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                val url = api.resolveAbsoluteUrl(o.optString("url"))
                if (url.isBlank()) continue
                val thumb = api.resolveAbsoluteUrl(o.optString("thumb").ifBlank { url })
                out += GranthalayMediaItem(
                    type = o.optString("type", "image"),
                    url = url,
                    thumbUrl = thumb,
                    label = o.optString("label", "Photo")
                )
            }
        }
        if (out.isEmpty()) {
            val coverImg = firstAttr(html, """class="[^"]*main-cover[^"]*"[^>]*src="([^"]+)"""")
                .ifBlank { firstAttr(html, """<meta\s+property="og:image"\s+content="([^"]+)"""") }
            if (coverImg.isNotBlank()) {
                out += GranthalayMediaItem(
                    type = "image",
                    url = api.resolveAbsoluteUrl(coverImg),
                    thumbUrl = api.resolveAbsoluteUrl(coverImg),
                    label = "मुख पृष्ठ"
                )
            }
        }
        return out
    }

    private fun parseContributors(sectionHtml: String): List<GranthalayContributor> {
        if (sectionHtml.isBlank()) return emptyList()
        val out = mutableListOf<GranthalayContributor>()
        val itemRegex = Regex("""<a\s+[^>]*href="([^"]*sangam/[^"]+)"[^>]*>(.*?)</a>""", RegexOption.DOT_MATCHES_ALL)
        for (m in itemRegex.findAll(sectionHtml)) {
            val href = m.groupValues[1]
            val inner = m.groupValues[2]
            val photo = firstAttr(inner, """<img[^>]*src="([^"]+)"""")
            val name = firstText(inner, """class="[^"]*(?:author-name|name|c-name)[^"]*"[^>]*>(.*?)</""")
                .ifBlank { firstText(inner, """<strong[^>]*>(.*?)</strong>""") }
            val role = firstText(inner, """class="[^"]*(?:role|c-role)[^"]*"[^>]*>(.*?)</""")
                .ifBlank { "लेखक" }
            val uname = href.substringAfterLast("/").trim()
            if (name.isNotBlank()) {
                out += GranthalayContributor(
                    name = name,
                    role = role,
                    username = uname,
                    photoUrl = api.resolveAbsoluteUrl(photo.ifBlank { SanatanApiClient.LOGO_SANATANAM }),
                    profileUrl = api.resolveAbsoluteUrl(href)
                )
            }
        }
        return out
    }

    private fun parseMetaRows(sectionHtml: String): List<GranthalayMetaRow> {
        if (sectionHtml.isBlank()) return emptyList()
        val out = mutableListOf<GranthalayMetaRow>()
        val rowRegex = Regex("""class="[^"]*meta-row[^"]*"[^>]*>.*?<span[^>]*>(.*?)</span>.*?<span[^>]*>(.*?)</span>""", RegexOption.DOT_MATCHES_ALL)
        for (m in rowRegex.findAll(sectionHtml)) {
            val lbl = api.decodeHtmlText(m.groupValues[1])
            val valTxt = api.decodeHtmlText(m.groupValues[2])
            if (lbl.isNotBlank() && valTxt.isNotBlank()) {
                out += GranthalayMetaRow(lbl, valTxt)
            }
        }
        return out
    }

    private fun parseRelatedKhands(sectionHtml: String): List<GranthalayKhandItem> {
        if (sectionHtml.isBlank()) return emptyList()
        val out = mutableListOf<GranthalayKhandItem>()
        val regex = Regex("""<a\s+[^>]*href="([^"]*granthalay/[^"]+)"[^>]*>(.*?)</a>""", RegexOption.DOT_MATCHES_ALL)
        for (m in regex.findAll(sectionHtml)) {
            val href = m.groupValues[1]
            val slug = extractBookSlug(href) ?: continue
            val inner = m.groupValues[2]
            val img = firstAttr(inner, """<img[^>]*src="([^"]+)"""")
            val title = firstText(inner, """class="[^"]*(?:khand-title|title)[^"]*"[^>]*>(.*?)</""")
                .ifBlank { api.decodeHtmlText(inner) }
            val badge = firstText(inner, """class="[^"]*(?:khand-badge|badge)[^"]*"[^>]*>(.*?)</""")
            out += GranthalayKhandItem(
                slug = slug,
                title = title,
                coverUrl = api.resolveAbsoluteUrl(img.ifBlank { SanatanApiClient.LOGO_SANATANAM }),
                badge = badge,
                fullUrl = api.resolveAbsoluteUrl(href)
            )
        }
        return out
    }

    private fun extractPanel(html: String, panelId: String): String {
        val startRegex = Regex("""id="$panelId"[^>]*>""")
        val match = startRegex.find(html) ?: return ""
        val start = match.range.last + 1
        val nextPanel = html.indexOf("id=\"panel-", start)
        val end = if (nextPanel > start) nextPanel else (start + 12000).coerceAtMost(html.length)
        return html.substring(start, end)
    }

    private fun extractJsJsonArray(html: String, varName: String): JSONArray? {
        val m = Regex("""(?:const|let|var)\s+$varName\s*=\s*(\[.*?\])\s*;""", RegexOption.DOT_MATCHES_ALL).find(html)
            ?: return null
        return try {
            JSONArray(m.groupValues[1])
        } catch (_: Exception) {
            null
        }
    }

    private fun firstJsString(html: String, varName: String): String {
        val m = Regex("""(?:const|let|var)\s+$varName\s*=\s*(['"])(.*?)\1""").find(html)
        return m?.groupValues?.getOrNull(2).orEmpty()
    }

    private fun firstJsNumber(html: String, varName: String): Double? {
        val m = Regex("""(?:const|let|var)\s+$varName\s*=\s*([0-9]+(?:\.[0-9]+)?)""").find(html)
        return m?.groupValues?.getOrNull(1)?.toDoubleOrNull()
    }

    private fun firstText(html: String, pattern: String): String =
        Regex(pattern, setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.IGNORE_CASE))
            .find(html)?.groupValues?.getOrNull(1)?.let { api.decodeHtmlText(it) }.orEmpty()

    private fun firstAttr(html: String, pattern: String): String =
        Regex(pattern, setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.IGNORE_CASE))
            .find(html)?.groupValues?.getOrNull(1)?.trim().orEmpty()
}
