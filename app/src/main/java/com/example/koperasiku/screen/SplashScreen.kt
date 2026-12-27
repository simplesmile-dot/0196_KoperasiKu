package com.example.koperasiku.screen

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.koperasiku.data.repository.KoperasiRepository
import com.example.koperasiku.ui1.AppRoute

@Composable
fun SplashScreen(
    repository: KoperasiRepository,
    onResolved: (String) -> Unit
) {
    LaunchedEffect(Unit) {
        val currentSession = repository.getSession()
        if (!currentSession.isLoggedIn) {
            onResolved(AppRoute.Login.route)
            return@LaunchedEffect
        }

        // Validate session against API; TokenAuthenticator auto-refreshes if access token expired
        val profileResult = repository.getProfile()
        val updatedSession = repository.getSession()

        val target = when {
            !updatedSession.isLoggedIn -> AppRoute.Login.route
            profileResult.isSuccess -> {
                val role = profileResult.getOrNull()?.role ?: updatedSession.role
                if (role == "pengurus") AppRoute.PengurusDashboard.route else AppRoute.AnggotaDashboard.route
            }
            // Offline or temporary server error while refresh token is still present locally
            else -> if (updatedSession.role == "pengurus") AppRoute.PengurusDashboard.route else AppRoute.AnggotaDashboard.route
        }
        onResolved(target)
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("KoperasiKu", style = MaterialTheme.typography.headlineMedium)
            CircularProgressIndicator()
        }
    }
}