package com.paramediplus.app.ui.screens

import android.view.WindowManager
import androidx.activity.ComponentActivity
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
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import com.paramediplus.app.ParamediPlusApp
import com.paramediplus.app.data.network.ApiClient
import com.paramediplus.app.data.network.ImageDto
import com.paramediplus.app.data.network.VideoDto
import com.paramediplus.app.ui.theme.Primary
import kotlinx.coroutines.flow.first

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChapterHubScreen(chapterId: Long, title: String, onBack: () -> Unit, onSubscribe: () -> Unit) {
    var tab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Article", "Images", "Video", "Other", "Notes")
    val store = (LocalContext.current.applicationContext as ParamediPlusApp).sessionStore
    var lang by remember { mutableStateOf("en") }
    var paywall by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { lang = store.contentLanguageFlow().first() }

    val context = LocalContext.current
    DisposableEffect(tab) {
        val activity = context as? ComponentActivity
        if (tab == 4 && activity != null) {
            activity.window.setFlags(WindowManager.LayoutParams.FLAG_SECURE, WindowManager.LayoutParams.FLAG_SECURE)
        } else {
            activity?.window?.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
        }
        onDispose { activity?.window?.clearFlags(WindowManager.LayoutParams.FLAG_SECURE) }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(title, fontWeight = FontWeight.SemiBold) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
            )
        },
        bottomBar = {
            TabRow(selectedTabIndex = tab) {
                tabs.forEachIndexed { i, label ->
                    Tab(selected = tab == i, onClick = { tab = i }, text = { Text(label, maxLines = 1, style = MaterialTheme.typography.labelSmall) }, selectedContentColor = Primary)
                }
            }
        }
    ) { padding ->
        Box(Modifier.padding(padding)) {
            when (tab) {
                0 -> ArticleTab(chapterId, lang) { paywall = true }
                1 -> ImagesTab(chapterId, lang, "diagram")
                2 -> VideosTab(chapterId, lang) { paywall = true; onSubscribe() }
                3 -> ImagesTab(chapterId, lang, "clinical")
                4 -> NotesTab(chapterId, lang) { paywall = true; onSubscribe() }
            }
            if (paywall) {
                AlertDialog(
                    onDismissRequest = { paywall = false },
                    title = { Text("Subscription required") },
                    confirmButton = { TextButton(onClick = { paywall = false; onSubscribe() }) { Text("Subscribe") } },
                    dismissButton = { TextButton(onClick = { paywall = false }) { Text("Cancel") } },
                    text = { Text("Subscribe to access this content on Paramedi Plus.") }
                )
            }
        }
    }
}

@Composable
private fun ArticleTab(chapterId: Long, lang: String, onPaywall: () -> Unit) {
    var html by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(chapterId, lang) {
        try {
            val a = ApiClient.api.article(chapterId, lang)
            html = a.html_body ?: a.html_url
        } catch (e: retrofit2.HttpException) {
            if (e.code() == 402) onPaywall()
        }
    }
    val content = html ?: "about:blank"
    AndroidView(
        factory = { ctx ->
            android.webkit.WebView(ctx).apply {
                webViewClient = android.webkit.WebViewClient()
                settings.javaScriptEnabled = true
                setOnLongClickListener { true }
            }
        },
        update = { view ->
            if (view.tag != content) {
                if (content.startsWith("http")) view.loadUrl(content) else view.loadDataWithBaseURL(null, content, "text/html", "utf-8", null)
                view.tag = content
            }
        },
        modifier = Modifier.fillMaxSize()
    )
}

@Composable
private fun ImagesTab(chapterId: Long, lang: String, type: String) {
    var images by remember { mutableStateOf<List<ImageDto>>(emptyList()) }
    LaunchedEffect(chapterId, lang, type) { images = ApiClient.api.images(chapterId, lang, type) }
    LazyColumn {
        items(images) { img ->
            Text(img.title ?: "Image", modifier = Modifier.padding(8.dp))
            Text(img.image_url, modifier = Modifier.padding(horizontal = 8.dp), style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun VideosTab(chapterId: Long, lang: String, onPaywall: () -> Unit) {
    var videos by remember { mutableStateOf<List<VideoDto>>(emptyList()) }
    val context = LocalContext.current
    var player by remember { mutableStateOf<ExoPlayer?>(null) }
    LaunchedEffect(chapterId, lang) {
        try { videos = ApiClient.api.videos(chapterId, lang) }
        catch (e: retrofit2.HttpException) { if (e.code() == 402) onPaywall() }
    }
    DisposableEffect(Unit) { onDispose { player?.release() } }
    LazyColumn {
        items(videos) { v ->
            Text(v.title, Modifier.padding(8.dp))
            Button(onClick = {
                player?.release()
                player = ExoPlayer.Builder(context).build().apply {
                    setMediaItem(MediaItem.fromUri(v.playbackUrl ?: return@Button))
                    prepare(); play()
                }
            }) { Text("Play") }
            player?.let { exo ->
                AndroidView(factory = { ctx -> PlayerView(ctx).apply { this.player = exo } }, modifier = Modifier.height(200.dp).fillMaxWidth())
            }
        }
    }
}

@Composable
private fun NotesTab(chapterId: Long, lang: String, onPaywall: () -> Unit) {
    var body by remember { mutableStateOf("") }
    var watermark by remember { mutableStateOf("") }
    LaunchedEffect(chapterId, lang) {
        try {
            val n = ApiClient.api.notes(chapterId, lang)
            body = n.html_body; watermark = n.watermark ?: ""
        } catch (e: retrofit2.HttpException) { if (e.code() == 402) onPaywall() }
    }
    Column {
        if (watermark.isNotEmpty()) Text(watermark, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(8.dp))
        val content = body.ifBlank { "<p>Notes loading...</p>" }
        AndroidView(
            factory = { ctx ->
                android.webkit.WebView(ctx).apply {
                    webViewClient = android.webkit.WebViewClient()
                    settings.javaScriptEnabled = true
                    setOnLongClickListener { true }; isLongClickable = false
                }
            },
            update = { view ->
                if (view.tag != content) { view.loadDataWithBaseURL(null, content, "text/html", "utf-8", null); view.tag = content }
            },
            modifier = Modifier.fillMaxSize()
        )
    }
}
