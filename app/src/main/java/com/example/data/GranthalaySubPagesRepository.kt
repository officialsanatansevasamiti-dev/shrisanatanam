package com.example.data

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class GranthalaySubPagesRepository(private val api: SanatanApiClient) {

    companion object {
        private const val PREFS_NAME = "sanatanam_granthalay_prefs"
        private const val HISTORY_KEY = "sanatanam_granthalay_reading_history_v1"
        private const val MAX_HISTORY_ITEMS = 60
    }

    private val baseRepo = GranthalayRepository(api)

    // -------------------------------------------------------------------------
    // READING HISTORY (/granthalay/history.php + Local Cache Sync)
    // -------------------------------------------------------------------------
    suspend fun fetchReadingHistory(context: Context): ApiResult<List<GranthalayHistoryEntry>> =
        withContext(Dispatchers.Default) {
            val localList = loadLocalHistory(context)
            val res = api.getHtml(SanatanApiClient.GRANTHALAY_HISTORY_URL)
            if (!res.ok || res.data == null) {
                return@withContext if (localList.isNotEmpty()) {
                    ApiResult(true, data = localList)
                } else {
                    ApiResult(false, res.message.ifBlank { "Unable to load reading history" })
                }
            }

            val html = res.data.second
            val serverList = parseHistoryJson(html)
            val merged = mergeHistories(serverList, localList)
            ApiResult(true, data = merged)
        }

    fun loadLocalHistory(context: Context): List<GranthalayHistoryEntry> {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val raw = prefs.getString(HISTORY_KEY, null).orEmpty()
        if (raw.isBlank()) return emptyList()
        return try {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    add(parseHistoryObject(o))
                }
            }.sortedByDescending { it.timestampMs }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun saveLocalHistoryEntry(context: Context, entry: GranthalayHistoryEntry) {
        val current = loadLocalHistory(context).toMutableList()
        current.removeAll {
            (entry.slug.isNotBlank() && it.slug.equals(entry.slug, ignoreCase = true)) ||
                (entry.code.isNotBlank() && it.code.equals(entry.code, ignoreCase = true)) ||
                it.id == entry.id
        }
        current.add(0, entry)
        persistLocalHistory(context, current.take(MAX_HISTORY_ITEMS))
    }

    fun removeLocalHistoryEntry(context: Context, id: String, slug: String) {
        val current = loadLocalHistory(context).filterNot {
            it.id == id || (slug.isNotBlank() && it.slug.equals(slug, ignoreCase = true))
        }
        persistLocalHistory(context, current)
    }

    fun clearLocalHistory(context: Context) {
        persistLocalHistory(context, emptyList())
    }

    private fun persistLocalHistory(context: Context, items: List<GranthalayHistoryEntry>) {
        val arr = JSONArray()
        items.forEach { e ->
            arr.put(JSONObject().apply {
                put("id", e.id)
                put("book_id", e.bookId)
                put("code", e.code)
                put("title", e.title)
                put("slug", e.slug)
                put("url", e.url)
                put("image", e.imageUrl)
                put("progress", e.progress)
                put("completed", e.completed)
                put("last_page", e.lastPage)
                put("read_at_iso", e.readAtIso)
                put("read_at_label", e.readAtLabel)
                put("timestamp_ms", e.timestampMs)
            })
        }
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(HISTORY_KEY, arr.toString())
            .apply()
    }

    private fun parseHistoryJson(html: String): List<GranthalayHistoryEntry> {
        val arr = extractJsJsonArray(html, "SERVER_HISTORY") ?: return emptyList()
        return buildList {
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                add(parseHistoryObject(o))
            }
        }
    }

    private fun parseHistoryObject(o: JSONObject): GranthalayHistoryEntry {
        val slug = o.optString("slug").ifBlank {
            baseRepo.extractBookSlug(o.optString("url")).orEmpty()
        }
        return GranthalayHistoryEntry(
            id = o.optString("id").ifBlank { slug.ifBlank { o.optString("book_id") } },
            bookId = o.optInt("book_id", 0),
            code = o.optString("code"),
            title = o.optString("title", "सनातन ग्रंथ"),
            slug = slug,
            url = api.resolveAbsoluteUrl(o.optString("url").ifBlank { "${SanatanApiClient.GRANTHALAY_URL}$slug" }),
            imageUrl = api.resolveAbsoluteUrl(o.optString("image").ifBlank { SanatanApiClient.LOGO_SANATANAM }),
            progress = o.optInt("progress", 0).coerceIn(0, 100),
            completed = o.optBoolean("completed", false) || o.optInt("progress", 0) >= 100,
            lastPage = o.optString("last_page"),
            readAtIso = o.optString("read_at_iso"),
            readAtLabel = o.optString("read_at_label"),
            timestampMs = o.optLong("timestamp_ms", 0L)
        )
    }

    private fun mergeHistories(
        server: List<GranthalayHistoryEntry>,
        local: List<GranthalayHistoryEntry>
    ): List<GranthalayHistoryEntry> {
        val byKey = LinkedHashMap<String, GranthalayHistoryEntry>()
        (server + local).forEach { entry ->
            val key = entry.slug.ifBlank { entry.code.ifBlank { entry.id } }.lowercase()
            val prev = byKey[key]
            if (prev == null || entry.timestampMs > prev.timestampMs) {
                byKey[key] = entry
            }
        }
        return byKey.values.sortedByDescending { it.timestampMs }
    }

    // -------------------------------------------------------------------------
    // ALL BOOKS DIRECTORY (/granthalay/books.php)
    // -------------------------------------------------------------------------
    suspend fun fetchAllBooks(): ApiResult<List<GranthalayAllBookItem>> =
        withContext(Dispatchers.Default) {
            val res = api.getHtml(SanatanApiClient.GRANTHALAY_ALL_BOOKS_URL)
            if (!res.ok || res.data == null) {
                return@withContext ApiResult(false, res.message.ifBlank { "Unable to load all books" })
            }
            val html = res.data.second
            val arr = extractJsJsonArray(html, "ALL_BOOKS")
            if (arr != null) {
                val list = buildList {
                    for (i in 0 until arr.length()) {
                        val o = arr.optJSONObject(i) ?: continue
                        val slug = o.optString("slug").ifBlank {
                            baseRepo.extractBookSlug(o.optString("detail_url")).orEmpty()
                        }
                        if (slug.isBlank()) continue
                        val price = o.optDouble("price", 0.0)
                        val isFree = o.optBoolean("is_free", price <= 0.0)
                        val isPurchased = o.optBoolean("is_purchased", false)
                        val isUnlocked = o.optBoolean("is_unlocked", isFree || isPurchased)
                        add(
                            GranthalayAllBookItem(
                                id = o.optInt("id", i + 1),
                                code = o.optString("code"),
                                title = o.optString("title"),
                                authors = o.optString("authors", "श्री सनातनम् ग्रंथालय"),
                                slug = slug,
                                imageUrl = api.resolveAbsoluteUrl(o.optString("image").ifBlank { SanatanApiClient.LOGO_SANATANAM }),
                                price = price,
                                isFree = isFree,
                                isPurchased = isPurchased,
                                isUnlocked = isUnlocked,
                                targetUrl = api.resolveAbsoluteUrl(o.optString("target_url")),
                                detailUrl = api.resolveAbsoluteUrl(o.optString("detail_url")),
                                createdTs = o.optLong("created_ts", 0L),
                                searchHay = o.optString("search_hay")
                            )
                        )
                    }
                }
                return@withContext ApiResult(true, data = list)
            }

            ApiResult(false, "पुस्तक सूची पार्स नहीं हो सकी")
        }

    // -------------------------------------------------------------------------
    // MY PURCHASED BOOKS (/granthalay/my-books.php)
    // -------------------------------------------------------------------------
    suspend fun fetchMyPurchasedBooks(): ApiResult<GranthalayMyBooksData> =
        withContext(Dispatchers.Default) {
            val res = api.getHtml(SanatanApiClient.GRANTHALAY_MY_BOOKS_URL)
            if (!res.ok || res.data == null) {
                return@withContext ApiResult(false, res.message.ifBlank { "Unable to load purchased books" })
            }
            val finalUrl = res.data.first
            val html = res.data.second
            if (finalUrl.contains("login.php") || html.contains("id=\"loginForm\"") || html.contains("कृपया लॉगिन करें")) {
                return@withContext ApiResult(
                    ok = true,
                    data = GranthalayMyBooksData(isLoggedIn = false, books = emptyList(), totalSpent = 0.0)
                )
            }

            val arr = extractJsJsonArray(html, "PURCHASED_BOOKS") ?: JSONArray()
            var totalSpent = 0.0
            val books = buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    val slug = o.optString("slug").ifBlank {
                        baseRepo.extractBookSlug(o.optString("detail_url")).orEmpty()
                    }
                    if (slug.isBlank()) continue
                    val paid = o.optDouble("paid_amount", 0.0)
                    totalSpent += paid
                    add(
                        GranthalayPurchasedBookItem(
                            id = o.optInt("id", i + 1),
                            code = o.optString("code"),
                            title = o.optString("title"),
                            slug = slug,
                            detailUrl = api.resolveAbsoluteUrl(o.optString("detail_url")),
                            readUrl = api.resolveAbsoluteUrl(o.optString("read_url")),
                            imageUrl = api.resolveAbsoluteUrl(o.optString("image").ifBlank { SanatanApiClient.LOGO_SANATANAM }),
                            paidAmount = paid,
                            purchasedAt = o.optString("purchased_at"),
                            purchasedTs = o.optLong("purchased_ts", 0L),
                            searchHay = o.optString("search_hay")
                        )
                    )
                }
            }
            ApiResult(true, data = GranthalayMyBooksData(isLoggedIn = true, books = books, totalSpent = totalSpent))
        }

    // -------------------------------------------------------------------------
    // CATEGORY VIEW (/granthalay/?cat={code}&format={f}&sort={s}&q={q})
    // -------------------------------------------------------------------------
    suspend fun fetchCategoryPage(
        catCode: String,
        format: String = "",
        sort: String = "newest",
        query: String = ""
    ): ApiResult<GranthalayCategoryPageData> = withContext(Dispatchers.Default) {
        val url = buildString {
            append(SanatanApiClient.GRANTHALAY_URL)
            append("?cat=").append(Uri.encode(catCode))
            if (format.isNotBlank()) append("&format=").append(Uri.encode(format))
            if (sort.isNotBlank()) append("&sort=").append(Uri.encode(sort))
            if (query.isNotBlank()) append("&q=").append(Uri.encode(query))
        }
        val res = api.getHtml(url)
        if (!res.ok || res.data == null) {
            return@withContext ApiResult(false, res.message.ifBlank { "Unable to load category" })
        }
        val html = res.data.second

        val heroChunk = Regex("""class="[^"]*cat-hero[^"]*"[^>]*>(.*?)</div>\s*</div>""", RegexOption.DOT_MATCHES_ALL)
            .find(html)?.value ?: html
        val icon = firstText(heroChunk, """class="[^"]*cat-hero-icon[^"]*"[^>]*>(.*?)</div>""").ifBlank { "📚" }
        val titleHi = firstText(heroChunk, """<h1[^>]*>(.*?)</h1>""").ifBlank { catCode }
        val titleEn = firstText(heroChunk, """class="[^"]*cat-en-sub[^"]*"[^>]*>(.*?)</div>""")
        val desc = firstText(heroChunk, """class="[^"]*cat-desc[^"]*"[^>]*>(.*?)</p>""")

        val chips = mutableListOf<GranthalayCategoryChip>()
        val chipRegex = Regex("""<a\s+href="([^"]*\?cat=[^"]+)"\s+class="([^"]*cat-chip[^"]*)"[^>]*>(.*?)</a>""", RegexOption.DOT_MATCHES_ALL)
        for (m in chipRegex.findAll(html)) {
            val href = m.groupValues[1]
            val cls = m.groupValues[2]
            val inner = m.groupValues[3]
            val code = baseRepo.extractCategoryCode(href) ?: continue
            val cleanText = api.decodeHtmlText(inner)
            val iconChar = cleanText.split(" ").firstOrNull()?.takeIf { it.length <= 4 }.orEmpty()
            val label = if (iconChar.isNotBlank()) cleanText.removePrefix(iconChar).trim() else cleanText
            chips += GranthalayCategoryChip(
                code = code,
                icon = iconChar.ifBlank { "📖" },
                titleHi = label.ifBlank { code },
                isActive = cls.contains("active") || code.equals(catCode, ignoreCase = true)
            )
        }

        val books = mutableListOf<GranthalayBookCard>()
        val cardRegex = Regex("""<a\s+href="([^"]*granthalay/[^"]+)"\s+class="[^"]*book-card[^"]*"[^>]*>(.*?)</a>""", RegexOption.DOT_MATCHES_ALL)
        for (m in cardRegex.findAll(html)) {
            val href = m.groupValues[1]
            val slug = baseRepo.extractBookSlug(href) ?: continue
            val inner = m.groupValues[2]
            val img = firstAttr(inner, """<img[^>]*src="([^"]+)"""")
            val title = firstText(inner, """class="[^"]*book-title[^"]*"[^>]*>(.*?)</div>""").ifBlank { slug }
            val tagline = firstText(inner, """class="[^"]*book-tagline[^"]*"[^>]*>(.*?)</div>""")
            val price = firstText(inner, """class="[^"]*price-pill[^"]*"[^>]*>(.*?)</span>""").ifBlank { "निःशुल्क" }
            val strike = firstText(inner, """class="[^"]*price-strike[^"]*"[^>]*>(.*?)</span>""")
            val isFeat = inner.contains("featured-ribbon")
            books += GranthalayBookCard(
                slug = slug,
                title = title,
                coverUrl = api.resolveAbsoluteUrl(img.ifBlank { SanatanApiClient.LOGO_SANATANAM }),
                priceLabel = price,
                isFree = price.contains("निःशुल्क") || price.contains("Free", ignoreCase = true),
                authorOrSub = tagline,
                fullUrl = api.resolveAbsoluteUrl(href),
                originalPriceLabel = strike,
                isFeatured = isFeat
            )
        }

        ApiResult(
            ok = true,
            data = GranthalayCategoryPageData(
                catCode = catCode,
                icon = icon,
                titleHi = titleHi,
                titleEn = titleEn,
                description = desc,
                chips = chips.distinctBy { it.code },
                books = books.distinctBy { it.slug }
            )
        )
    }

    // -------------------------------------------------------------------------
    // NATIVE BOOK READER (/granthalay/{slug}/read/)
    // -------------------------------------------------------------------------
    suspend fun fetchBookReader(slug: String): ApiResult<GranthalayReaderData> =
        withContext(Dispatchers.Default) {
            val cleanSlug = slug.trim().trim('/')
            val url = "${SanatanApiClient.GRANTHALAY_URL}$cleanSlug/read/"
            val res = api.getHtml(url)
            if (!res.ok || res.data == null) {
                return@withContext ApiResult(false, res.message.ifBlank { "Unable to load book reader" })
            }
            val html = res.data.second
            if (html.isBlank()) {
                return@withContext ApiResult(false, "Empty reader page")
            }

            val canRead = !Regex("""CAN_READ_BOOK\s*=\s*false""").containsMatchIn(html) &&
                !html.contains("class=\"lock-screen\"")
            val langTag = firstJsString(html, "BOOK_LANG").ifBlank { "hi-IN" }

            val metaJson = extractJsJsonObject(html, "BOOK_META")
            val meta = GranthalayBookReaderMeta(
                id = metaJson?.optInt("id", 0) ?: 0,
                bookCode = metaJson?.optString("code").orEmpty()
                    .ifBlank { firstText(html, """class="[^"]*r-head-code[^"]*"[^>]*>(.*?)</div>""") },
                slug = metaJson?.optString("slug").orEmpty().ifBlank { cleanSlug },
                title = metaJson?.optString("title").orEmpty()
                    .ifBlank { firstText(html, """class="[^"]*r-head-title[^"]*"[^>]*>(.*?)</div>""") }
                    .ifBlank { cleanSlug.replace("-", " ") },
                url = api.resolveAbsoluteUrl(metaJson?.optString("url").orEmpty().ifBlank { "${SanatanApiClient.GRANTHALAY_URL}$cleanSlug" }),
                imageUrl = api.resolveAbsoluteUrl(
                    metaJson?.optString("image").orEmpty()
                        .ifBlank { firstAttr(html, """class="[^"]*r-head-cover[^"]*"[^>]*src="([^"]+)"""") }
                        .ifBlank { SanatanApiClient.LOGO_SANATANAM }
                ),
                recordUrl = api.resolveAbsoluteUrl(
                    metaJson?.optString("recordUrl").orEmpty().ifBlank { "${url}?action=record_reading_history" }
                )
            )

            val priceLabel = firstText(html, """class="[^"]*lock-price[^"]*"[^>]*>(.*?)</div>""")
            val walletBal = firstText(html, """आपका वॉलेट शेष[:\s]*(.*?)</p>""")

            val blocks = mutableListOf<GranthalayReaderBlock>()
            if (canRead) {
                val blockRegex = Regex(
                    """<div\s+class="[^"]*r-block\s+rb-([a-z0-9]+)[^"]*"[^>]*data-idx="(\d+)"[^>]*>(.*?)</div>""",
                    setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.IGNORE_CASE)
                )
                for (m in blockRegex.findAll(html)) {
                    val tag = m.groupValues[1].lowercase()
                    val idx = m.groupValues[2].toIntOrNull() ?: blocks.size
                    val txt = api.decodeHtmlText(m.groupValues[3])
                    if (txt.isNotBlank()) {
                        blocks += GranthalayReaderBlock(
                            index = idx,
                            id = "blk-$idx",
                            tag = tag,
                            text = txt
                        )
                    }
                }
            }

            ApiResult(
                ok = true,
                data = GranthalayReaderData(
                    canReadBook = canRead,
                    langTag = langTag,
                    meta = meta,
                    priceLabel = priceLabel,
                    walletBalanceFormatted = walletBal.ifBlank { "₹0.00" },
                    blocks = blocks
                )
            )
        }

    suspend fun recordReadingProgress(
        context: Context,
        meta: GranthalayBookReaderMeta,
        blockIndex: Int,
        totalBlocks: Int
    ) {
        if (totalBlocks <= 0) return
        val progress = (((blockIndex + 1).toFloat() / totalBlocks.toFloat()) * 100f).toInt().coerceIn(1, 100)
        val completed = blockIndex >= totalBlocks - 1 || progress >= 100
        val nowMs = System.currentTimeMillis()
        val label = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()).format(Date(nowMs))
        val iso = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US).format(Date(nowMs))

        val entry = GranthalayHistoryEntry(
            id = "hist_${meta.slug}",
            bookId = meta.id,
            code = meta.bookCode,
            title = meta.title,
            slug = meta.slug,
            url = meta.url.ifBlank { "${SanatanApiClient.GRANTHALAY_URL}${meta.slug}" },
            imageUrl = meta.imageUrl,
            progress = progress,
            completed = completed,
            lastPage = "पैरा ${blockIndex + 1}/$totalBlocks",
            readAtIso = iso,
            readAtLabel = label,
            timestampMs = nowMs
        )
        saveLocalHistoryEntry(context, entry)

        val payload = JSONObject().apply {
            put("actually_read", true)
            put("block_index", blockIndex)
            put("total_blocks", totalBlocks)
            put("progress", progress)
            put("completed", completed)
            put("last_page", entry.lastPage)
        }
        val target = meta.recordUrl.ifBlank { "${SanatanApiClient.GRANTHALAY_URL}${meta.slug}/read/?action=record_reading_history" }
        api.postJson(target, payload)
    }

    // -------------------------------------------------------------------------
    // PARSING UTILITIES
    // -------------------------------------------------------------------------
    private fun extractJsJsonArray(html: String, varName: String): JSONArray? {
        val m = Regex("""(?:const|let|var)\s+$varName\s*=\s*(\[.*?\])\s*;""", RegexOption.DOT_MATCHES_ALL)
            .find(html) ?: return null
        return try {
            JSONArray(m.groupValues[1])
        } catch (_: Exception) {
            null
        }
    }

    private fun extractJsJsonObject(html: String, varName: String): JSONObject? {
        val m = Regex("""(?:const|let|var)\s+$varName\s*=\s*(\{.*?\})\s*;""", RegexOption.DOT_MATCHES_ALL)
            .find(html) ?: return null
        return try {
            JSONObject(m.groupValues[1])
        } catch (_: Exception) {
            null
        }
    }

    private fun firstJsString(html: String, varName: String): String {
        val m = Regex("""(?:const|let|var)\s+$varName\s*=\s*(['"])(.*?)\1""").find(html)
        return m?.groupValues?.getOrNull(2).orEmpty()
    }

    private fun firstText(html: String, pattern: String): String =
        Regex(pattern, setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.IGNORE_CASE))
            .find(html)?.groupValues?.getOrNull(1)?.let { api.decodeHtmlText(it) }.orEmpty()

    private fun firstAttr(html: String, pattern: String): String =
        Regex(pattern, setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.IGNORE_CASE))
            .find(html)?.groupValues?.getOrNull(1)?.trim().orEmpty()
}
