package com.paramediplus.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.paramediplus.app.data.network.ApiClient
import com.paramediplus.app.data.network.PlanDto
import com.paramediplus.app.ui.theme.Primary
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlansScreen(onBack: () -> Unit) {
    var plans by remember { mutableStateOf<List<PlanDto>>(emptyList()) }
    var message by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) { plans = ApiClient.api.plans() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Subscription Plans", fontWeight = FontWeight.SemiBold) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) } }
            )
        }
    ) { padding ->
        LazyColumn(Modifier.padding(padding).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(plans) { plan ->
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(plan.name, fontWeight = FontWeight.Bold, color = Primary)
                        Text(plan.description ?: "${plan.duration_months} months")
                        Text("₹${plan.price_paise / 100}")
                        Button(onClick = {
                            scope.launch {
                                try {
                                    val checkout = ApiClient.api.checkout(mapOf("planId" to plan.id))
                                    val orderId = checkout["orderId"]?.toString() ?: "dev_order"
                                    ApiClient.api.confirmPayment(mapOf(
                                        "planId" to plan.id,
                                        "razorpay_order_id" to orderId,
                                        "razorpay_payment_id" to "dev_pay",
                                        "razorpay_signature" to "dev",
                                    ))
                                    message = "Subscribed to ${plan.name}"
                                } catch (e: Exception) { message = e.message }
                            }
                        }) { Text("Subscribe (dev)") }
                    }
                }
            }
            message?.let { item { Text(it, color = MaterialTheme.colorScheme.primary) } }
        }
    }
}
