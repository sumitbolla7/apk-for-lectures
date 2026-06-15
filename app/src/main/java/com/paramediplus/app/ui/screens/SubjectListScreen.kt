package com.paramediplus.app.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.material.icons.filled.Lock
import androidx.compose.ui.graphics.Color
import com.paramediplus.app.ParamediPlusApp
import com.paramediplus.app.data.network.ApiClient
import androidx.compose.ui.platform.LocalContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubjectListScreen(yearId: Int, yearName: String, onBack: () -> Unit, onSubject: (Int, String) -> Unit) {
    var subjects by remember { mutableStateOf(emptyList<com.paramediplus.app.data.network.SubjectDto>()) }
    val store = (LocalContext.current.applicationContext as ParamediPlusApp).sessionStore
    val subStatus by store.subscriptionFlow.collectAsState(Triple(false, 0L, ""))

    LaunchedEffect(yearId) { subjects = ApiClient.api.subjects(yearId) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(yearName, fontWeight = FontWeight.SemiBold) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) } }
            )
        }
    ) { padding ->
        LazyColumn(Modifier.padding(padding)) {
            items(subjects) { s ->
                val isPremium = s.id % 2 == 0 // Dummy logic for premium
                val canAccess = !isPremium || subStatus.first
                
                ListItem(
                    headlineContent = { Text(s.name) },
                    trailingContent = {
                        if (isPremium && !subStatus.first) {
                            Icon(Icons.Default.Lock, null, tint = Color.Gray)
                        }
                    },
                    modifier = Modifier.clickable { 
                        if (canAccess) onSubject(s.id, s.name)
                        else { /* Show Subscribe Dialog or toast */ }
                    }
                )
            }
        }
    }
}
