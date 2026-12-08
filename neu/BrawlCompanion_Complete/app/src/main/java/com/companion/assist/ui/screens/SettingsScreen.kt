package com.companion.assist.ui.screens

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.companion.assist.data.settings.SettingsStore
import com.companion.assist.data.sync.BrawlSyncWorker
import com.companion.assist.overlay.OverlayService
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val store = remember { SettingsStore(context) }
    val alpha by store.overlayAlphaFlow.collectAsState(initial = 0.94f)
    val cyan by store.cyanAccentFlow.collectAsState(initial = true)
    val haptics by store.hapticsFlow.collectAsState(initial = true)
    val scope = rememberCoroutineScope()
    Column(modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("Einstellungen", style = MaterialTheme.typography.headlineSmall)
        Text("Design: Glassmorphism · Neon-Lila${if (cyan) " · Cyan" else ""}")
        Text("Overlay-Transparenz: ${(alpha * 100).toInt()} %")
        Slider(value = alpha, onValueChange = { value -> scope.launch { store.setOverlayAlpha(value) } }, valueRange = 0.55f..1f)
        androidx.compose.foundation.layout.Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Cyan-Akzent")
            Switch(checked = cyan, onCheckedChange = { value -> scope.launch { store.setCyanAccent(value) } })
        }
        androidx.compose.foundation.layout.Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Haptisches Feedback")
            Switch(checked = haptics, onCheckedChange = { value -> scope.launch { store.setHaptics(value) } })
        }
        Button(onClick = {
            context.startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:${context.packageName}")))
        }, modifier = Modifier.fillMaxWidth()) { Text("Android-Overlay-Berechtigung") }
        Button(onClick = {
            context.startService(Intent(context, OverlayService::class.java))
        }, modifier = Modifier.fillMaxWidth()) { Text("Overlay starten") }
        Button(onClick = {
            context.stopService(Intent(context, OverlayService::class.java))
        }, modifier = Modifier.fillMaxWidth()) { Text("Overlay stoppen") }
        Button(onClick = {
            WorkManager.getInstance(context).enqueue(OneTimeWorkRequestBuilder<BrawlSyncWorker>().build())
        }, modifier = Modifier.fillMaxWidth()) { Text("Daten jetzt synchronisieren") }
        Text("Brawler-/Map-Stammdaten: BrawlAPI. Live-Events: Brawlify-Webansicht. Die Datenquellen sind Community-Angebote, nicht offiziell von Supercell.")
    }
}
