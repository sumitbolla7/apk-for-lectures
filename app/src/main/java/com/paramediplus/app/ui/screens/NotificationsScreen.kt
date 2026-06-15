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
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsScreen(onBack: () -> Unit) {
    var items by remember { mutableStateOf(emptyList<com.paramediplus.app.data.network.NotificationDto>()) }
    LaunchedEffect(Unit) { items = ApiClient.api.notifications() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Notifications", fontWeight = FontWeight.SemiBold) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) } }
            )
        }
    ) { padding ->
        if (items.isEmpty()) {
            Box(Modifier.padding(padding).fillMaxSize(), contentAlignment = androidx.compose.ui.Alignment.Center) {
                Text("Welcome to Paramedi Plus!")
            }
        } else {
            LazyColumn(Modifier.padding(padding)) {
                items(items) { n ->
                    ListItem(headlineContent = { Text(n.title) }, supportingContent = { Text(n.body ?: "") })
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeedbackScreen(onBack: () -> Unit) {
    var message by remember { mutableStateOf("") }
    var rating by remember { mutableIntStateOf(5) }
    var sent by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Feedback", fontWeight = FontWeight.SemiBold) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) } }
            )
        }
    ) { padding ->
        Column(Modifier.padding(padding).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Your feedback helps us improve Paramedi Plus")
            OutlinedTextField(value = message, onValueChange = { message = it }, label = { Text("Message") }, modifier = Modifier.fillMaxWidth().height(120.dp))
            Slider(value = rating.toFloat(), onValueChange = { rating = it.toInt() }, valueRange = 1f..5f, steps = 3)
            Text("Rating: $rating")
            Button(onClick = {
                scope.launch {
                    ApiClient.api.feedback(mapOf("message" to message, "rating" to rating, "feedbackType" to "app"))
                    sent = true
                }
            }, modifier = Modifier.fillMaxWidth()) { Text("Submit") }
            if (sent) Text("Thank you!", color = MaterialTheme.colorScheme.primary)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FaqScreen(onBack: () -> Unit) {
    var faqs by remember { mutableStateOf(emptyList<com.paramediplus.app.data.network.FaqDto>()) }
    LaunchedEffect(Unit) { faqs = ApiClient.api.faq() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("FAQ", fontWeight = FontWeight.SemiBold) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) } }
            )
        }
    ) { padding ->
        LazyColumn(Modifier.padding(padding)) {
            items(faqs) { f ->
                Column(Modifier.padding(16.dp)) {
                    Text(f.question, fontWeight = FontWeight.SemiBold)
                    Text(f.answer, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}
