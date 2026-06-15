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
import com.paramediplus.app.data.network.QuestionDto
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TestSeriesListScreen(onBack: () -> Unit, onOpen: (Long, String) -> Unit, onLeaderboard: (Long, String) -> Unit) {
    var tests by remember { mutableStateOf(emptyList<com.paramediplus.app.data.network.TestSeriesDto>()) }
    LaunchedEffect(Unit) { tests = ApiClient.api.testSeries() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Test Series", fontWeight = FontWeight.SemiBold) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) } }
            )
        }
    ) { padding ->
        LazyColumn(Modifier.padding(padding)) {
            items(tests) { t ->
                ListItem(
                    headlineContent = { Text(t.title) },
                    supportingContent = { Text("${t.question_count ?: 0} questions") },
                    modifier = Modifier.clickable { onOpen(t.id, t.title) }
                )
                TextButton(onClick = { onLeaderboard(t.id, t.title) }, modifier = Modifier.padding(start = 16.dp)) { Text("Leaderboard") }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TestExamScreen(testId: Long, title: String, onBack: () -> Unit) {
    var questions by remember { mutableStateOf<List<QuestionDto>>(emptyList()) }
    val answers = remember { mutableStateMapOf<Long, String>() }
    var result by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(testId) {
        questions = ApiClient.api.testSeriesDetail(testId).questions
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(title, fontWeight = FontWeight.SemiBold) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) } }
            )
        }
    ) { padding ->
        LazyColumn(Modifier.padding(padding).padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            items(questions) { q ->
                Text(q.question_text, fontWeight = FontWeight.Medium)
                listOf("A" to q.option_a, "B" to q.option_b, "C" to q.option_c, "D" to q.option_d).forEach { (k, v) ->
                    if (!v.isNullOrBlank()) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            RadioButton(selected = answers[q.id] == k, onClick = { answers[q.id] = k })
                            Text("$k. $v")
                        }
                    }
                }
            }
            item {
                Button(onClick = {
                    scope.launch {
                        val res = ApiClient.api.submitTest(testId, mapOf("answers" to answers.mapValues { it.value }))
                        result = "Score: ${res["score"]}"
                    }
                }, modifier = Modifier.fillMaxWidth()) { Text("Submit") }
                result?.let { Text(it, color = MaterialTheme.colorScheme.primary) }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LeaderboardScreen(testId: Long, title: String, onBack: () -> Unit) {
    var rows by remember { mutableStateOf(emptyList<com.paramediplus.app.data.network.LeaderboardDto>()) }
    LaunchedEffect(testId) { rows = ApiClient.api.leaderboard(testId) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Leaderboard", fontWeight = FontWeight.SemiBold) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) } }
            )
        }
    ) { padding ->
        LazyColumn(Modifier.padding(padding)) {
            items(rows) { r ->
                ListItem(headlineContent = { Text("#${r.rank} ${r.name}") }, supportingContent = { Text("Score: ${r.score}") })
            }
        }
    }
}
