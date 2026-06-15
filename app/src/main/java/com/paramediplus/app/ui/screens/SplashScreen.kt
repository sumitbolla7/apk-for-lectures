package com.paramediplus.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.paramediplus.app.ParamediPlusApp
import com.paramediplus.app.data.network.ApiClient
import com.paramediplus.app.ui.theme.Primary
import com.paramediplus.app.ui.theme.PrimaryDark
import com.paramediplus.app.ui.theme.Secondary
import kotlinx.coroutines.flow.first

@Composable
fun SplashScreen(onDone: (Boolean) -> Unit) {
    val store = (androidx.compose.ui.platform.LocalContext.current.applicationContext as ParamediPlusApp).sessionStore
    LaunchedEffect(Unit) {
        val token = store.tokenFlow.first()
        var loggedIn = !token.isNullOrBlank()
        if (loggedIn) {
            try { ApiClient.api.me() } catch (_: Exception) {
                store.clear()
                loggedIn = false
            }
        }
        kotlinx.coroutines.delay(800)
        onDone(loggedIn)
    }
    Box(
        Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Primary, PrimaryDark, Secondary))),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("Paramedi Plus", color = MaterialTheme.colorScheme.onPrimary, fontSize = 32.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(24.dp))
            CircularProgressIndicator(color = MaterialTheme.colorScheme.onPrimary)
            Spacer(Modifier.height(12.dp))
            Text("Medical learning platform", color = MaterialTheme.colorScheme.onPrimary.copy(0.8f))
        }
    }
}
