package com.paramediplus.app.ui.screens

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import com.paramediplus.app.data.network.ApiClient

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PurchasesScreen(onBack: () -> Unit) {
    var purchases by remember { mutableStateOf(emptyList<com.paramediplus.app.data.network.PurchaseDto>()) }
    var subs by remember { mutableStateOf(emptyList<com.paramediplus.app.data.network.SubscriptionDto>()) }

    LaunchedEffect(Unit) {
        purchases = ApiClient.api.purchases()
        subs = ApiClient.api.subscriptions()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Purchases", fontWeight = FontWeight.SemiBold) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) } }
            )
        }
    ) { padding ->
        LazyColumn(Modifier.padding(padding)) {
            item { ListItem(headlineContent = { Text("Subscriptions", fontWeight = FontWeight.Bold) }) }
            items(subs) { s ->
                ListItem(headlineContent = { Text(s.name ?: "Plan") }, supportingContent = { Text(s.status ?: "") })
            }
            item { ListItem(headlineContent = { Text("Payments", fontWeight = FontWeight.Bold) }) }
            items(purchases) { p ->
                ListItem(headlineContent = { Text(p.plan_name ?: "Payment") }, supportingContent = { Text(p.status ?: "") })
            }
        }
    }
}
