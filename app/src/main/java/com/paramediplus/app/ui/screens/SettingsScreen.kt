package com.paramediplus.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.paramediplus.app.ParamediPlusApp
import com.paramediplus.app.data.network.ApiClient
import com.paramediplus.app.data.network.LanguageDto
import com.paramediplus.app.ui.theme.Primary
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(onBack: () -> Unit) {
    val store = (LocalContext.current.applicationContext as ParamediPlusApp).sessionStore
    var langs by remember { mutableStateOf<List<LanguageDto>>(emptyList()) }
    var selected by remember { mutableStateOf("en") }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        langs = ApiClient.api.languages()
        selected = store.contentLanguageFlow().first()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings", fontWeight = FontWeight.SemiBold) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) } }
            )
        }
    ) { padding ->
        LazyColumn(Modifier.padding(padding)) {
            item { Text("Content language", modifier = Modifier.padding(16.dp), color = Primary, fontWeight = FontWeight.SemiBold) }
            items(langs) { lang ->
                ListItem(
                    headlineContent = { Text(lang.name) },
                    trailingContent = { RadioButton(selected = selected == lang.code, onClick = {
                        selected = lang.code
                        scope.launch {
                            store.setContentLanguage(lang.code)
                            ApiClient.api.updateLanguage(mapOf("contentLanguageCode" to lang.code))
                        }
                    }) },
                    modifier = Modifier.padding(horizontal = 8.dp)
                )
            }
        }
    }
}
