package com.paramediplus.app.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.paramediplus.app.data.model.SubscriptionPlan
import com.paramediplus.app.ui.theme.Primary
import com.paramediplus.app.ui.viewmodels.SubscriptionUiState
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubscriptionPlansScreen(
    state: SubscriptionUiState,
    onPlanSelected: (String) -> Unit,
    onPaymentStart: (String, Int) -> Unit,
    onBack: () -> Unit
) {
    var selectedPlanId by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(state.pendingOrder) {
        state.pendingOrder?.let { order ->
            onPaymentStart(order.id, order.amount)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Subscription Plans") },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Back") }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                "Choose a plan that works for you",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            state.plans.forEach { plan ->
                SubscriptionPlanCard(
                    plan = plan,
                    isSelected = selectedPlanId == plan.id,
                    onClick = { selectedPlanId = plan.id }
                )
            }

            Spacer(Modifier.weight(1f))

            Button(
                onClick = { selectedPlanId?.let { onPlanSelected(it) } },
                modifier = Modifier.fillMaxWidth(),
                enabled = selectedPlanId != null && !state.isLoading,
                shape = RoundedCornerShape(12.dp)
            ) {
                if (state.isLoading) CircularProgressIndicator(Modifier.size(24.dp), color = Color.White)
                else Text("Subscribe Now", fontSize = 16.sp)
            }

            state.error?.let {
                Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
fun SubscriptionPlanCard(
    plan: SubscriptionPlan,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        border = if (isSelected) BorderStroke(2.dp, Primary) else null,
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) Primary.copy(alpha = 0.05f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        )
    ) {
        Box(Modifier.padding(16.dp)) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(plan.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text("₹${plan.price}", style = MaterialTheme.typography.titleLarge, color = Primary, fontWeight = FontWeight.ExtraBold)
                }
                Text("${plan.durationMonths} Months Duration", style = MaterialTheme.typography.bodyMedium)
                
                plan.savingsText?.let {
                    Surface(
                        color = Color(0xFF4CAF50),
                        shape = RoundedCornerShape(4.dp),
                        modifier = Modifier.padding(top = 8.dp)
                    ) {
                        Text(it, color = Color.White, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp), fontSize = 12.sp)
                    }
                }
            }
            if (plan.isRecommended) {
                Surface(
                    color = Primary,
                    shape = RoundedCornerShape(bottomStart = 8.dp),
                    modifier = Modifier.align(Alignment.TopEnd).offset(x = 16.dp, y = (-16).dp)
                ) {
                    Text("Recommended", color = Color.White, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MySubscriptionScreen(
    state: SubscriptionUiState,
    onBack: () -> Unit,
    onRenew: () -> Unit,
    onShare: () -> Unit
) {
    val (isActive, expiryDate, planName) = state.activeSubscription
    val dateFormat = remember { SimpleDateFormat("dd MMM yyyy", Locale.getDefault()) }
    
    val daysRemaining = remember(expiryDate) {
        val diff = expiryDate - System.currentTimeMillis()
        (diff / (1000 * 60 * 60 * 24)).coerceAtLeast(0)
    }
    
    val progress = remember(daysRemaining) {
        // Assume max 365 days for Yearly plan
        (daysRemaining.toFloat() / 365f).coerceIn(0f, 1f)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Subscription") },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Back") }
                },
                actions = {
                    IconButton(onClick = onShare) { Icon(Icons.Default.Share, "Share") }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier.padding(padding).fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = if (isActive) Color(0xFFE8F5E9) else Color(0xFFFFEBEE))
            ) {
                Column(Modifier.padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            if (isActive) Icons.Default.CheckCircle else Icons.Default.Error,
                            contentDescription = null,
                            tint = if (isActive) Color(0xFF4CAF50) else Color(0xFFF44336)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            if (isActive) "Active Plan: $planName" else "No Active Subscription",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    
                    if (isActive) {
                        Spacer(Modifier.height(12.dp))
                        Text("Expires on: ${dateFormat.format(Date(expiryDate))}")
                        Spacer(Modifier.height(16.dp))
                        
                        Text("$daysRemaining days remaining", style = MaterialTheme.typography.bodySmall)
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier.fillMaxWidth().height(8.dp),
                            color = Color(0xFF4CAF50),
                            trackColor = Color.White
                        )
                    }
                }
            }

            if (isActive) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Auto-Renewal", fontWeight = FontWeight.Bold)
                        Text("Renew subscription automatically", style = MaterialTheme.typography.bodySmall)
                    }
                    var checked by remember { mutableStateOf(true) }
                    Switch(checked = checked, onCheckedChange = { checked = it })
                }
            }

            Spacer(Modifier.weight(1f))

            Button(
                onClick = onRenew,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(if (isActive) "Renew / Upgrade Plan" else "Browse Plans")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyPurchasesScreen(
    state: SubscriptionUiState,
    onBack: () -> Unit
) {
    val dateFormat = remember { SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Purchases") },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Back") }
                }
            )
        }
    ) { padding ->
        if (state.isLoading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else if (state.purchases.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No transactions found", color = Color.Gray)
            }
        } else {
            LazyColumn(
                modifier = Modifier.padding(padding).fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(state.purchases) { purchase ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Row(
                            Modifier.padding(16.dp).fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(purchase.planName, fontWeight = FontWeight.Bold)
                                Text(dateFormat.format(Date(purchase.date)), style = MaterialTheme.typography.bodySmall)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("₹${purchase.amount}", fontWeight = FontWeight.ExtraBold, color = Primary)
                                Text(
                                    purchase.status,
                                    color = if (purchase.status == "SUCCESS") Color(0xFF4CAF50) else Color(0xFFF44336),
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
