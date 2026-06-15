package com.paramediplus.app.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.paramediplus.app.ParamediPlusApp
import com.paramediplus.app.data.network.ApiClient
import com.paramediplus.app.ui.components.*
import com.paramediplus.app.ui.theme.AccentOrange
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainHomeScreen(onNavigate: (String) -> Unit) {
    val context = LocalContext.current
    val store = (context.applicationContext as ParamediPlusApp).sessionStore
    val scope = rememberCoroutineScope()
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    var daily by remember { mutableStateOf<String?>(null) }
    var userName by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        try {
            val me = ApiClient.api.me()
            userName = me.user.name ?: me.user.phone
            daily = ApiClient.api.dailyDose()?.body ?: ApiClient.api.dailyDose()?.title
        } catch (_: Exception) { }
    }

    val drawerItems = listOf(
        DrawerItem("courses", "Courses"),
        DrawerItem("test-series", "Test Series"),
        DrawerItem("subscription", "My Subscription"),
        DrawerItem("plans", "Subscription Plans"),
        DrawerItem("purchases", "My Purchases"),
        DrawerItem("notifications", "Notifications"),
        DrawerItem("profile", "Profile"),
        DrawerItem("settings", "Settings"),
        DrawerItem("feedback", "Feedback"),
        DrawerItem("faq", "FAQ"),
        DrawerItem("share", "Share App"),
        DrawerItem("contact", "Contact Us"),
        DrawerItem("instagram", "Instagram"),
        DrawerItem("logout", "Logout"),
    )

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            AppDrawerContent(drawerItems, onItem = { id ->
                scope.launch { drawerState.close() }
                when (id) {
                    "share" -> context.startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"; putExtra(Intent.EXTRA_TEXT, "Download Paramedi Plus — medical learning app!")
                    }, "Share"))
                    "contact" -> context.startActivity(Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:contact@paramediplus.com")))
                    "instagram" -> context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://instagram.com/paramediplus")))
                    "logout" -> scope.launch { store.clear(); onNavigate("login") }
                    else -> onNavigate(id)
                }
            }, onClose = { scope.launch { drawerState.close() } })
        }
    ) {
        MainShell(title = "Paramedi Plus", onMenu = { scope.launch { drawerState.open() } }) { padding ->
            Column(Modifier.padding(padding).verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Welcome${userName?.let { ", $it" } ?: ""}", style = MaterialTheme.typography.headlineSmall)
                daily?.let {
                    Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = AccentOrange.copy(0.15f))) {
                        Column(Modifier.padding(16.dp)) {
                            Text("Daily Dose", fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
                            Text(it)
                        }
                    }
                }
                SectionHeader("Quick access")
                InfoCard("Browse courses", "Degree-wise subjects & chapters") { onNavigate("courses") }
                InfoCard("Test series", "Practice exams & leaderboard") { onNavigate("test-series") }
                InfoCard("Subscription", "Unlock premium content") { onNavigate("plans") }
            }
        }
    }
}
