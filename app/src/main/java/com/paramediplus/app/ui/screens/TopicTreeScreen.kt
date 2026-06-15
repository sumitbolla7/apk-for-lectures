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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.paramediplus.app.ParamediPlusApp
import com.paramediplus.app.data.network.ApiClient
import com.paramediplus.app.data.network.ContentNodeDto
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.first

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopicTreeScreen(subjectId: Int, subjectName: String, onBack: () -> Unit, onChapter: (Long, String) -> Unit) {
    val store = (LocalContext.current.applicationContext as ParamediPlusApp).sessionStore
    val scope = rememberCoroutineScope()
    var lang by remember { mutableStateOf("en") }
    var nodes by remember { mutableStateOf<List<ContentNodeDto>>(emptyList()) }

    LaunchedEffect(subjectId) {
        lang = store.contentLanguageFlow().first()
        nodes = ApiClient.api.contentTree(subjectId, lang).nodes
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(subjectName, fontWeight = FontWeight.SemiBold) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) } }
            )
        }
    ) { padding ->
        LazyColumn(Modifier.padding(padding)) {
            items(flatten(nodes)) { node ->
                ListItem(
                    headlineContent = { Text(node.title, modifier = Modifier.padding(start = (node.depth * 16).dp)) },
                    modifier = Modifier.clickable {
                        if (node.node_type == "chapter" || node.node_type == "topic") {
                            scope.launch {
                                try {
                                    val ch = ApiClient.api.chapterForNode(node.id)
                                    onChapter(ch.id, ch.title ?: node.title)
                                } catch (_: Exception) { }
                            }
                        }
                    }
                )
            }
        }
    }
}

private data class FlatNode(val id: Long, val title: String, val node_type: String, val depth: Int)

private fun flatten(nodes: List<ContentNodeDto>, depth: Int = 0): List<FlatNode> = buildList {
    nodes.forEach { n ->
        add(FlatNode(n.id, n.title, n.node_type, depth))
        n.children?.let { addAll(flatten(it, depth + 1)) }
    }
}
