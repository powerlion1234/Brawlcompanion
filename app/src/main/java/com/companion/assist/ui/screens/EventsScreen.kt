package com.companion.assist.ui.screens

import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView

@Composable
fun EventsScreen(modifier: Modifier = Modifier) {
    androidx.compose.foundation.layout.Column(modifier.fillMaxSize()) {
        Text(
            "Live-Event-Rotation · Quelle: Brawlify",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier
        )
        AndroidView(
            modifier = Modifier.weight(1f).fillMaxSize(),
            factory = { context ->
                WebView(context).apply {
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true
                    webViewClient = WebViewClient()
                    loadUrl("https://brawlify.com/events")
                }
            },
            update = { }
        )
    }
}
