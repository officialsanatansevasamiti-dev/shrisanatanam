package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.data.RegistrationReceiptData
import com.example.data.SanatanApiClient
import com.example.data.SessionManager
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.InrWalletScreen
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.PortalShellScreen
import com.example.ui.screens.RegistrationPortalScreen
import com.example.ui.screens.RegistrationReceiptScreen
import com.example.ui.screens.SamitiRegistrationScreen
import com.example.ui.screens.SanatanamRegistrationScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.WelcomeScreen
import com.example.ui.theme.ShriSanatanamTheme
import android.net.Uri
import androidx.navigation.NavType
import androidx.navigation.navArgument
import com.example.ui.screens.granthalay.GranthalayAllBooksScreen
import com.example.ui.screens.granthalay.GranthalayBookDetailScreen
import com.example.ui.screens.granthalay.GranthalayCategoryScreen
import com.example.ui.screens.granthalay.GranthalayDashboardScreen
import com.example.ui.screens.granthalay.GranthalayHistoryScreen
import com.example.ui.screens.granthalay.GranthalayMyBooksScreen
import com.example.ui.screens.granthalay.GranthalayReaderScreen
import com.example.ui.screens.granthalay.GranthalayScannerScreen
import com.example.ui.screens.granthalay.GranthalaySearchScreen
import kotlinx.coroutines.launch

object AppRoutes {
    const val SPLASH = "splash"
    const val WELCOME = "welcome"
    const val LOGIN = "login"
    const val REGISTER_HUB = "register_hub"
    const val REGISTER_SAMITI = "register_samiti"
    const val REGISTER_SANATANAM = "register_sanatanam"
    const val RECEIPT = "receipt"
    const val PORTAL_HOME = "portal_home"
    const val DASHBOARD = "dashboard"
    const val INR_WALLET = "inr_wallet"
    const val GRANTHALAY_DASHBOARD = "granthalay_dashboard"
    const val GRANTHALAY_SEARCH = "granthalay_search?q={q}"
    const val GRANTHALAY_BOOK = "granthalay_book/{slug}"
    const val GRANTHALAY_SCANNER = "granthalay_scanner"
    const val GRANTHALAY_HISTORY = "granthalay_history"
    const val GRANTHALAY_ALL_BOOKS = "granthalay_all_books"
    const val GRANTHALAY_MY_BOOKS = "granthalay_my_books"
    const val GRANTHALAY_CATEGORY = "granthalay_category/{catCode}"
    const val GRANTHALAY_READER = "granthalay_reader/{slug}"

    fun granthalaySearch(query: String = ""): String = "granthalay_search?q=${Uri.encode(query)}"
    fun granthalayBook(slug: String): String = "granthalay_book/${Uri.encode(slug)}"
    fun granthalayCategory(catCode: String): String = "granthalay_category/${Uri.encode(catCode)}"
    fun granthalayReader(slug: String): String = "granthalay_reader/${Uri.encode(slug)}"
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val sessionManager = SessionManager(applicationContext)
        val apiClient = SanatanApiClient(sessionManager)

        setContent {
            ShriSanatanamTheme {
                val navController = rememberNavController()
                val scope = rememberCoroutineScope()
                val lang by sessionManager.languageFlow.collectAsStateWithLifecycle(initialValue = "hi")

                var currentReceipt by remember { mutableStateOf<RegistrationReceiptData?>(null) }

                fun toggleLang() {
                    scope.launch {
                        sessionManager.setLanguage(if (lang == "hi") "en" else "hi")
                    }
                }

                fun setLang(newLang: String) {
                    scope.launch {
                        sessionManager.setLanguage(newLang)
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = AppRoutes.SPLASH
                ) {
                    composable(AppRoutes.SPLASH) {
                        var isChecking by remember { mutableStateOf(true) }
                        var loggedInDestination by remember { mutableStateOf(AppRoutes.WELCOME) }

                        LaunchedEffect(Unit) {
                            val hasSession = sessionManager.isLoggedIn()
                            if (hasSession) {
                                val check = apiClient.fetchDashboardData()
                                loggedInDestination = if (check.ok && check.data?.isLoggedIn == true) {
                                    AppRoutes.PORTAL_HOME
                                } else {
                                    AppRoutes.LOGIN
                                }
                            } else {
                                loggedInDestination = AppRoutes.WELCOME
                            }
                            isChecking = false
                        }

                        SplashScreen(
                            isCheckingSession = isChecking,
                            onFinished = {
                                navController.navigate(loggedInDestination) {
                                    popUpTo(AppRoutes.SPLASH) { inclusive = true }
                                    launchSingleTop = true
                                }
                            }
                        )
                    }

                    composable(AppRoutes.WELCOME) {
                        WelcomeScreen(
                            initialLang = lang,
                            onLanguageSelected = ::setLang,
                            onProceedToLogin = { selected ->
                                scope.launch {
                                    sessionManager.setLanguage(selected.code)
                                    sessionManager.setOnboardingDone(true)
                                }
                                navController.navigate(AppRoutes.LOGIN) {
                                    popUpTo(AppRoutes.WELCOME) { inclusive = true }
                                    launchSingleTop = true
                                }
                            }
                        )
                    }

                    composable(AppRoutes.LOGIN) {
                        LoginScreen(
                            apiClient = apiClient,
                            lang = lang,
                            onToggleLang = ::toggleLang,
                            onBack = null,
                            onLoginSuccess = {
                                navController.navigate(AppRoutes.PORTAL_HOME) {
                                    popUpTo(AppRoutes.LOGIN) { inclusive = true }
                                    launchSingleTop = true
                                }
                            },
                            onOpenRegistrationHub = {
                                navController.navigate(AppRoutes.REGISTER_HUB) {
                                    launchSingleTop = true
                                }
                            }
                        )
                    }

                    composable(AppRoutes.REGISTER_HUB) {
                        RegistrationPortalScreen(
                            lang = lang,
                            onSetLanguage = ::setLang,
                            onBack = { navController.popBackStack() },
                            onRegisterSamiti = {
                                navController.navigate(AppRoutes.REGISTER_SAMITI) {
                                    launchSingleTop = true
                                }
                            },
                            onRegisterSanatanam = {
                                navController.navigate(AppRoutes.REGISTER_SANATANAM) {
                                    launchSingleTop = true
                                }
                            }
                        )
                    }

                    composable(AppRoutes.REGISTER_SAMITI) {
                        SamitiRegistrationScreen(
                            apiClient = apiClient,
                            initialLang = lang,
                            onBack = { navController.popBackStack() },
                            onRegisteredSuccess = { receipt ->
                                currentReceipt = receipt
                                navController.navigate(AppRoutes.RECEIPT) {
                                    popUpTo(AppRoutes.REGISTER_HUB) { inclusive = false }
                                    launchSingleTop = true
                                }
                            }
                        )
                    }

                    composable(AppRoutes.REGISTER_SANATANAM) {
                        SanatanamRegistrationScreen(
                            apiClient = apiClient,
                            initialLang = lang,
                            onBack = { navController.popBackStack() },
                            onRegisteredSuccess = { receipt ->
                                currentReceipt = receipt
                                navController.navigate(AppRoutes.RECEIPT) {
                                    popUpTo(AppRoutes.REGISTER_HUB) { inclusive = false }
                                    launchSingleTop = true
                                }
                            }
                        )
                    }

                    composable(AppRoutes.RECEIPT) {
                        val receipt = currentReceipt
                        if (receipt == null) {
                            LaunchedEffect(Unit) {
                                navController.navigate(AppRoutes.LOGIN) {
                                    popUpTo(0) { inclusive = true }
                                }
                            }
                        } else {
                            RegistrationReceiptScreen(
                                apiClient = apiClient,
                                receipt = receipt,
                                lang = lang,
                                onGoToPortal = {
                                    navController.navigate(AppRoutes.PORTAL_HOME) {
                                        popUpTo(0) { inclusive = true }
                                        launchSingleTop = true
                                    }
                                }
                            )
                        }
                    }

                    composable(AppRoutes.PORTAL_HOME) {
                        PortalShellScreen(
                            apiClient = apiClient,
                            sessionManager = sessionManager,
                            lang = lang,
                            onOpenDashboard = {
                                navController.navigate(AppRoutes.DASHBOARD) {
                                    launchSingleTop = true
                                }
                            },
                            onOpenGranthalay = {
                                navController.navigate(AppRoutes.GRANTHALAY_DASHBOARD) {
                                    launchSingleTop = true
                                }
                            }
                        )
                    }

                    composable(AppRoutes.DASHBOARD) {
                        DashboardScreen(
                            apiClient = apiClient,
                            sessionManager = sessionManager,
                            lang = lang,
                            onBackToHome = {
                                navController.popBackStack(AppRoutes.PORTAL_HOME, inclusive = false)
                            },
                            onOpenInrWallet = {
                                navController.navigate(AppRoutes.INR_WALLET) {
                                    launchSingleTop = true
                                }
                            },
                            onOpenGranthalay = {
                                navController.navigate(AppRoutes.GRANTHALAY_DASHBOARD) {
                                    launchSingleTop = true
                                }
                            },
                            onLoggedOut = {
                                navController.navigate(AppRoutes.LOGIN) {
                                    popUpTo(0) { inclusive = true }
                                    launchSingleTop = true
                                }
                            }
                        )
                    }

                    composable(AppRoutes.INR_WALLET) {
                        InrWalletScreen(
                            apiClient = apiClient,
                            lang = lang,
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(AppRoutes.GRANTHALAY_DASHBOARD) {
                        GranthalayDashboardScreen(
                            apiClient = apiClient,
                            onBackToPortal = {
                                navController.popBackStack(AppRoutes.PORTAL_HOME, inclusive = false)
                            },
                            onOpenBook = { slug ->
                                navController.navigate(AppRoutes.granthalayBook(slug)) {
                                    launchSingleTop = true
                                }
                            },
                            onOpenSearch = {
                                navController.navigate(AppRoutes.granthalaySearch()) {
                                    launchSingleTop = true
                                }
                            },
                            onOpenScanner = {
                                navController.navigate(AppRoutes.GRANTHALAY_SCANNER) {
                                    launchSingleTop = true
                                }
                            },
                            onOpenHistory = {
                                navController.navigate(AppRoutes.GRANTHALAY_HISTORY) {
                                    launchSingleTop = true
                                }
                            },
                            onOpenAllBooks = {
                                navController.navigate(AppRoutes.GRANTHALAY_ALL_BOOKS) {
                                    launchSingleTop = true
                                }
                            },
                            onOpenMyBooks = {
                                navController.navigate(AppRoutes.GRANTHALAY_MY_BOOKS) {
                                    launchSingleTop = true
                                }
                            },
                            onOpenCategory = { catCode ->
                                navController.navigate(AppRoutes.granthalayCategory(catCode)) {
                                    launchSingleTop = true
                                }
                            }
                        )
                    }

                    composable(
                        route = AppRoutes.GRANTHALAY_SEARCH,
                        arguments = listOf(navArgument("q") {
                            type = NavType.StringType
                            defaultValue = ""
                        })
                    ) { backStackEntry ->
                        val initialQ = Uri.decode(backStackEntry.arguments?.getString("q").orEmpty())
                        GranthalaySearchScreen(
                            apiClient = apiClient,
                            initialQuery = initialQ,
                            onBack = { navController.popBackStack() },
                            onOpenGranthalayHome = {
                                navController.navigate(AppRoutes.GRANTHALAY_DASHBOARD) {
                                    popUpTo(AppRoutes.GRANTHALAY_DASHBOARD) { inclusive = true }
                                    launchSingleTop = true
                                }
                            },
                            onOpenPortalHome = {
                                navController.popBackStack(AppRoutes.PORTAL_HOME, inclusive = false)
                            },
                            onOpenBook = { slug ->
                                navController.navigate(AppRoutes.granthalayBook(slug)) {
                                    launchSingleTop = true
                                }
                            },
                            onOpenScanner = {
                                navController.navigate(AppRoutes.GRANTHALAY_SCANNER) {
                                    launchSingleTop = true
                                }
                            },
                            onOpenHistory = {
                                navController.navigate(AppRoutes.GRANTHALAY_HISTORY) {
                                    launchSingleTop = true
                                }
                            },
                            onOpenAllBooks = {
                                navController.navigate(AppRoutes.GRANTHALAY_ALL_BOOKS) {
                                    launchSingleTop = true
                                }
                            },
                            onOpenCategory = { catCode ->
                                navController.navigate(AppRoutes.granthalayCategory(catCode)) {
                                    launchSingleTop = true
                                }
                            }
                        )
                    }

                    composable(
                        route = AppRoutes.GRANTHALAY_BOOK,
                        arguments = listOf(navArgument("slug") { type = NavType.StringType })
                    ) { backStackEntry ->
                        val slug = Uri.decode(backStackEntry.arguments?.getString("slug").orEmpty())
                        GranthalayBookDetailScreen(
                            slug = slug,
                            apiClient = apiClient,
                            sessionManager = sessionManager,
                            onBack = { navController.popBackStack() },
                            onOpenGranthalayHome = {
                                navController.navigate(AppRoutes.GRANTHALAY_DASHBOARD) {
                                    popUpTo(AppRoutes.GRANTHALAY_DASHBOARD) { inclusive = true }
                                    launchSingleTop = true
                                }
                            },
                            onOpenSearch = {
                                navController.navigate(AppRoutes.granthalaySearch()) {
                                    launchSingleTop = true
                                }
                            },
                            onOpenPortalHome = {
                                navController.popBackStack(AppRoutes.PORTAL_HOME, inclusive = false)
                            },
                            onOpenDashboard = {
                                navController.navigate(AppRoutes.DASHBOARD) {
                                    launchSingleTop = true
                                }
                            },
                            onOpenWallet = {
                                navController.navigate(AppRoutes.INR_WALLET) {
                                    launchSingleTop = true
                                }
                            },
                            onOpenBook = { nextSlug ->
                                navController.navigate(AppRoutes.granthalayBook(nextSlug))
                            },
                            onOpenReader = { readSlug ->
                                navController.navigate(AppRoutes.granthalayReader(readSlug)) {
                                    launchSingleTop = true
                                }
                            },
                            onOpenHistory = {
                                navController.navigate(AppRoutes.GRANTHALAY_HISTORY) {
                                    launchSingleTop = true
                                }
                            },
                            onOpenAllBooks = {
                                navController.navigate(AppRoutes.GRANTHALAY_ALL_BOOKS) {
                                    launchSingleTop = true
                                }
                            }
                        )
                    }

                    composable(AppRoutes.GRANTHALAY_SCANNER) {
                        GranthalayScannerScreen(
                            apiClient = apiClient,
                            onBack = { navController.popBackStack() },
                            onOpenBook = { slug ->
                                navController.navigate(AppRoutes.granthalayBook(slug)) {
                                    popUpTo(AppRoutes.GRANTHALAY_SCANNER) { inclusive = true }
                                    launchSingleTop = true
                                }
                            },
                            onSearchWithCode = { code ->
                                navController.navigate(AppRoutes.granthalaySearch(code)) {
                                    popUpTo(AppRoutes.GRANTHALAY_SCANNER) { inclusive = true }
                                    launchSingleTop = true
                                }
                            }
                        )
                    }

                    composable(AppRoutes.GRANTHALAY_HISTORY) {
                        GranthalayHistoryScreen(
                            apiClient = apiClient,
                            onBack = { navController.popBackStack() },
                            onOpenGranthalayHome = {
                                navController.navigate(AppRoutes.GRANTHALAY_DASHBOARD) {
                                    popUpTo(AppRoutes.GRANTHALAY_DASHBOARD) { inclusive = true }
                                    launchSingleTop = true
                                }
                            },
                            onOpenSearch = {
                                navController.navigate(AppRoutes.granthalaySearch()) {
                                    launchSingleTop = true
                                }
                            },
                            onOpenPortalHome = {
                                navController.popBackStack(AppRoutes.PORTAL_HOME, inclusive = false)
                            },
                            onOpenAllBooks = {
                                navController.navigate(AppRoutes.GRANTHALAY_ALL_BOOKS) {
                                    launchSingleTop = true
                                }
                            },
                            onOpenReader = { slug ->
                                navController.navigate(AppRoutes.granthalayReader(slug)) {
                                    launchSingleTop = true
                                }
                            }
                        )
                    }

                    composable(AppRoutes.GRANTHALAY_ALL_BOOKS) {
                        GranthalayAllBooksScreen(
                            apiClient = apiClient,
                            onBack = { navController.popBackStack() },
                            onOpenGranthalayHome = {
                                navController.navigate(AppRoutes.GRANTHALAY_DASHBOARD) {
                                    popUpTo(AppRoutes.GRANTHALAY_DASHBOARD) { inclusive = true }
                                    launchSingleTop = true
                                }
                            },
                            onOpenSearch = {
                                navController.navigate(AppRoutes.granthalaySearch()) {
                                    launchSingleTop = true
                                }
                            },
                            onOpenPortalHome = {
                                navController.popBackStack(AppRoutes.PORTAL_HOME, inclusive = false)
                            },
                            onOpenHistory = {
                                navController.navigate(AppRoutes.GRANTHALAY_HISTORY) {
                                    launchSingleTop = true
                                }
                            },
                            onOpenReader = { slug ->
                                navController.navigate(AppRoutes.granthalayReader(slug)) {
                                    launchSingleTop = true
                                }
                            },
                            onOpenBookDetail = { slug ->
                                navController.navigate(AppRoutes.granthalayBook(slug)) {
                                    launchSingleTop = true
                                }
                            }
                        )
                    }

                    composable(AppRoutes.GRANTHALAY_MY_BOOKS) {
                        GranthalayMyBooksScreen(
                            apiClient = apiClient,
                            onBack = { navController.popBackStack() },
                            onOpenGranthalayHome = {
                                navController.navigate(AppRoutes.GRANTHALAY_DASHBOARD) {
                                    popUpTo(AppRoutes.GRANTHALAY_DASHBOARD) { inclusive = true }
                                    launchSingleTop = true
                                }
                            },
                            onOpenSearch = {
                                navController.navigate(AppRoutes.granthalaySearch()) {
                                    launchSingleTop = true
                                }
                            },
                            onOpenPortalHome = {
                                navController.popBackStack(AppRoutes.PORTAL_HOME, inclusive = false)
                            },
                            onOpenHistory = {
                                navController.navigate(AppRoutes.GRANTHALAY_HISTORY) {
                                    launchSingleTop = true
                                }
                            },
                            onOpenAllBooks = {
                                navController.navigate(AppRoutes.GRANTHALAY_ALL_BOOKS) {
                                    launchSingleTop = true
                                }
                            },
                            onOpenReader = { slug ->
                                navController.navigate(AppRoutes.granthalayReader(slug)) {
                                    launchSingleTop = true
                                }
                            },
                            onOpenBookDetail = { slug ->
                                navController.navigate(AppRoutes.granthalayBook(slug)) {
                                    launchSingleTop = true
                                }
                            }
                        )
                    }

                    composable(
                        route = AppRoutes.GRANTHALAY_CATEGORY,
                        arguments = listOf(navArgument("catCode") { type = NavType.StringType })
                    ) { backStackEntry ->
                        val catCode = Uri.decode(backStackEntry.arguments?.getString("catCode").orEmpty())
                        GranthalayCategoryScreen(
                            initialCatCode = catCode,
                            apiClient = apiClient,
                            onBack = { navController.popBackStack() },
                            onOpenGranthalayHome = {
                                navController.navigate(AppRoutes.GRANTHALAY_DASHBOARD) {
                                    popUpTo(AppRoutes.GRANTHALAY_DASHBOARD) { inclusive = true }
                                    launchSingleTop = true
                                }
                            },
                            onOpenSearch = {
                                navController.navigate(AppRoutes.granthalaySearch()) {
                                    launchSingleTop = true
                                }
                            },
                            onOpenPortalHome = {
                                navController.popBackStack(AppRoutes.PORTAL_HOME, inclusive = false)
                            },
                            onOpenHistory = {
                                navController.navigate(AppRoutes.GRANTHALAY_HISTORY) {
                                    launchSingleTop = true
                                }
                            },
                            onOpenAllBooks = {
                                navController.navigate(AppRoutes.GRANTHALAY_ALL_BOOKS) {
                                    launchSingleTop = true
                                }
                            },
                            onOpenBook = { slug ->
                                navController.navigate(AppRoutes.granthalayBook(slug)) {
                                    launchSingleTop = true
                                }
                            }
                        )
                    }

                    composable(
                        route = AppRoutes.GRANTHALAY_READER,
                        arguments = listOf(navArgument("slug") { type = NavType.StringType })
                    ) { backStackEntry ->
                        val slug = Uri.decode(backStackEntry.arguments?.getString("slug").orEmpty())
                        GranthalayReaderScreen(
                            slug = slug,
                            apiClient = apiClient,
                            onBackToDetail = {
                                navController.popBackStack()
                            }
                        )
                    }
                }
            }
        }
    }
}
