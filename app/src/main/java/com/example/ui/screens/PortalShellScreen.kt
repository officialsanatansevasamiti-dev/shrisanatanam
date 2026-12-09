package com.example.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.HeaderUserSummary
import com.example.data.SanatanApiClient
import com.example.data.SessionManager
import com.example.ui.components.PortalScaffoldChrome

@Composable
fun PortalShellScreen(
    apiClient: SanatanApiClient,
    sessionManager: SessionManager,
    lang: String,
    onOpenDashboard: () -> Unit,
    onOpenGranthalay: () -> Unit = {}
) {
    val headerUser by sessionManager.headerUserFlow.collectAsStateWithLifecycle(initialValue = HeaderUserSummary())

    // Keep header profile pill fresh from server session
    LaunchedEffect(Unit) {
        apiClient.fetchDashboardData()
    }

    PortalScaffoldChrome(
        headerUser = headerUser,
        lang = lang,
        isHomeActive = true,
        onHomeClick = { },
        onOpenDashboard = onOpenDashboard,
        onOpenBooks = onOpenGranthalay
    ) {
        // Intentionally Blank Home Page Body
        Box(modifier = Modifier.fillMaxSize())
    }
}
