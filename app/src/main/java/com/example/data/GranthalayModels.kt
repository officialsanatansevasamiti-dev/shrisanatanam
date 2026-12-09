package com.example.data

data class GranthalaySlide(
    val imageUrl: String,
    val linkUrl: String = "",
    val title: String = ""
)

data class GranthalayBookCard(
    val slug: String,
    val title: String,
    val coverUrl: String,
    val priceLabel: String = "निःशुल्क",
    val isFree: Boolean = true,
    val authorOrSub: String = "",
    val bookCode: String = "",
    val typeLabel: String = "",
    val fullUrl: String = "",
    val originalPriceLabel: String = "",
    val isFeatured: Boolean = false
)

data class GranthalayDeity(
    val name: String,
    val username: String = "",
    val imageUrl: String,
    val profileUrl: String
)

data class GranthalayAuthorBlock(
    val name: String,
    val role: String = "लेखक",
    val username: String = "",
    val photoUrl: String,
    val profileUrl: String,
    val books: List<GranthalayBookCard>
)

data class GranthalayCategorySection(
    val title: String,
    val categoryCode: String = "",
    val viewAllUrl: String,
    val books: List<GranthalayBookCard>
)

data class GranthalayDashboardData(
    val slides: List<GranthalaySlide> = emptyList(),
    val featuredBooks: List<GranthalayBookCard> = emptyList(),
    val maleDeities: List<GranthalayDeity> = emptyList(),
    val femaleDeities: List<GranthalayDeity> = emptyList(),
    val followingBooks: List<GranthalayBookCard> = emptyList(),
    val purchasedBooks: List<GranthalayBookCard> = emptyList(),
    val authorBlocks: List<GranthalayAuthorBlock> = emptyList(),
    val categorySections: List<GranthalayCategorySection> = emptyList(),
    val viewerName: String = "सनातन सदस्य",
    val viewerPhotoUrl: String = SanatanApiClient.LOGO_SANATANAM_CIRCLE,
    val viewerSangamUrl: String = "${SanatanApiClient.BASE_URL}/portal/dashboard.php"
)

data class GranthalayMediaItem(
    val type: String, // "image" or "video"
    val url: String,
    val thumbUrl: String,
    val label: String
)

data class GranthalayContributor(
    val name: String,
    val role: String,
    val username: String,
    val photoUrl: String,
    val profileUrl: String
)

data class GranthalayMetaRow(
    val label: String,
    val value: String
)

data class GranthalayKhandItem(
    val slug: String,
    val title: String,
    val coverUrl: String,
    val badge: String,
    val fullUrl: String
)

data class GranthalayBookDetailData(
    val slug: String,
    val title: String,
    val tagline: String = "",
    val bookCode: String = "",
    val ribbonText: String = "📖 केवल ई-बुक डिजिटल पाठ",
    val typeLabel: String = "ई-बुक",
    val language: String = "हिन्दी / संस्कृत",
    val totalPages: String = "—",
    val priceLabel: String = "निःशुल्क",
    val priceNumeric: Double = 0.0,
    val walletBalanceNumeric: Double = 0.0,
    val walletBalanceFormatted: String = "₹0.00",
    val canReadBook: Boolean = false,
    val isFreeForUser: Boolean = false,
    val hasPurchasedBook: Boolean = false,
    val isLoggedIn: Boolean = false,
    val readUrl: String = "",
    val shareTitle: String = "",
    val shareUrl: String = "",
    val mediaItems: List<GranthalayMediaItem> = emptyList(),
    val categories: List<String> = emptyList(),
    val introParagraphs: List<String> = emptyList(),
    val contributors: List<GranthalayContributor> = emptyList(),
    val relatedDeities: List<GranthalayDeity> = emptyList(),
    val publisherName: String = "श्री सनातनम् प्रकाशन",
    val publisherUrl: String = "${SanatanApiClient.BASE_URL}/sangam/profile/shri_sanatanam",
    val publisherPhotoUrl: String = SanatanApiClient.LOGO_SANATANAM,
    val metaRows: List<GranthalayMetaRow> = emptyList(),
    val relatedKhands: List<GranthalayKhandItem> = emptyList(),
    val suggestions: List<GranthalayCategorySection> = emptyList()
)

data class BookPurchaseResult(
    val ok: Boolean,
    val insufficientBalance: Boolean = false,
    val notLoggedIn: Boolean = false,
    val message: String = "",
    val amountFormatted: String = "",
    val walletFormatted: String = "",
    val readUrl: String = ""
)

data class GranthalaySearchBook(
    val slug: String,
    val title: String,
    val bookCode: String,
    val coverUrl: String,
    val priceLabel: String,
    val authorName: String = "",
    val typeLabel: String = ""
)

data class GranthalaySearchProfile(
    val name: String,
    val username: String,
    val photoUrl: String,
    val subtitle: String,
    val profileUrl: String
)

data class GranthalayBrowseCategory(
    val title: String,
    val imageUrl: String,
    val url: String,
    val countLabel: String = ""
)

data class GranthalaySearchCatalog(
    val books: List<GranthalaySearchBook> = emptyList(),
    val profiles: List<GranthalaySearchProfile> = emptyList(),
    val browseCategories: List<GranthalayBrowseCategory> = emptyList(),
    val browseDeities: List<GranthalayDeity> = emptyList(),
    val followedAuthors: List<GranthalayDeity> = emptyList()
)

// -----------------------------------------------------------------------------
// READING HISTORY (/granthalay/history.php)
// -----------------------------------------------------------------------------
data class GranthalayHistoryEntry(
    val id: String,
    val bookId: Int = 0,
    val code: String = "",
    val title: String,
    val slug: String,
    val url: String = "",
    val imageUrl: String = SanatanApiClient.LOGO_SANATANAM,
    val progress: Int = 0,
    val completed: Boolean = false,
    val lastPage: String = "",
    val readAtIso: String = "",
    val readAtLabel: String = "",
    val timestampMs: Long = 0L
)

// -----------------------------------------------------------------------------
// ALL BOOKS DIRECTORY (/granthalay/books.php)
// -----------------------------------------------------------------------------
data class GranthalayAllBookItem(
    val id: Int = 0,
    val code: String = "",
    val title: String,
    val authors: String = "श्री सनातनम् ग्रंथालय",
    val slug: String,
    val imageUrl: String = SanatanApiClient.LOGO_SANATANAM,
    val price: Double = 0.0,
    val isFree: Boolean = true,
    val isPurchased: Boolean = false,
    val isUnlocked: Boolean = true,
    val targetUrl: String = "",
    val detailUrl: String = "",
    val createdTs: Long = 0L,
    val searchHay: String = ""
)

// -----------------------------------------------------------------------------
// MY PURCHASED BOOKS (/granthalay/my-books.php)
// -----------------------------------------------------------------------------
data class GranthalayPurchasedBookItem(
    val id: Int = 0,
    val code: String = "",
    val title: String,
    val slug: String,
    val detailUrl: String = "",
    val readUrl: String = "",
    val imageUrl: String = SanatanApiClient.LOGO_SANATANAM,
    val paidAmount: Double = 0.0,
    val purchasedAt: String = "",
    val purchasedTs: Long = 0L,
    val searchHay: String = ""
)

data class GranthalayMyBooksData(
    val isLoggedIn: Boolean = true,
    val books: List<GranthalayPurchasedBookItem> = emptyList(),
    val totalSpent: Double = 0.0
)

// -----------------------------------------------------------------------------
// CATEGORY VIEW (/granthalay/?cat={code})
// -----------------------------------------------------------------------------
data class GranthalayCategoryChip(
    val code: String,
    val icon: String = "📚",
    val titleHi: String,
    val titleEn: String = "",
    val isActive: Boolean = false
)

data class GranthalayCategoryPageData(
    val catCode: String,
    val icon: String = "📚",
    val titleHi: String = "ग्रंथ श्रेणी",
    val titleEn: String = "",
    val description: String = "",
    val chips: List<GranthalayCategoryChip> = emptyList(),
    val books: List<GranthalayBookCard> = emptyList()
)

// -----------------------------------------------------------------------------
// NATIVE JSON BOOK READER (/granthalay/{slug}/read/)
// -----------------------------------------------------------------------------
data class GranthalayReaderBlock(
    val index: Int,
    val id: String,
    val tag: String, // "h1", "h2", "h3", "h4", "p", "quote", "list"
    val text: String
)

data class GranthalayBookReaderMeta(
    val id: Int = 0,
    val bookCode: String = "",
    val slug: String,
    val title: String,
    val url: String = "",
    val imageUrl: String = SanatanApiClient.LOGO_SANATANAM,
    val recordUrl: String = ""
)

data class GranthalayReaderData(
    val canReadBook: Boolean = true,
    val langTag: String = "hi-IN",
    val meta: GranthalayBookReaderMeta,
    val priceLabel: String = "",
    val walletBalanceFormatted: String = "₹0.00",
    val blocks: List<GranthalayReaderBlock> = emptyList()
)
