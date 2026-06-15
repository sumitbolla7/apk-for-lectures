package com.paramediplus.app.ui.screens

import androidx.compose.foundation.clickable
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
import com.paramediplus.app.data.network.CourseDto
import com.paramediplus.app.data.network.YearDto
import com.paramediplus.app.ui.theme.Primary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CourseListScreen(onBack: () -> Unit, onYear: (Int, String, Int) -> Unit) {
    var courses by remember { mutableStateOf<List<CourseDto>>(emptyList()) }
    var years by remember { mutableStateOf<List<YearDto>>(emptyList()) }
    var selectedCourse by remember { mutableStateOf<CourseDto?>(null) }

    LaunchedEffect(Unit) { courses = ApiClient.api.courses() }
    LaunchedEffect(selectedCourse) {
        selectedCourse?.let { years = ApiClient.api.years(it.id) }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(selectedCourse?.name ?: "Courses", fontWeight = FontWeight.SemiBold) },
                navigationIcon = {
                    IconButton(onClick = {
                        if (selectedCourse != null) selectedCourse = null else onBack()
                    }) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            )
        }
    ) { padding ->
        LazyColumn(Modifier.padding(padding)) {
            if (selectedCourse == null) {
                items(courses) { c ->
                    ListItem(
                        headlineContent = { Text(c.name, color = Primary, fontWeight = FontWeight.Medium) },
                        supportingContent = { Text(c.description ?: "") },
                        modifier = Modifier.clickable { selectedCourse = c }
                    )
                }
            } else {
                items(years) { y ->
                    ListItem(
                        headlineContent = { Text(y.name) },
                        modifier = Modifier.clickable { onYear(selectedCourse!!.id, selectedCourse!!.name, y.id) }
                    )
                }
            }
        }
    }
}
