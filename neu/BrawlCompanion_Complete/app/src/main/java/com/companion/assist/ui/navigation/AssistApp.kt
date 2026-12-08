package com.companion.assist.ui.navigation

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.PictureInPictureAlt
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.companion.assist.overlay.OverlayService
import com.companion.assist.ui.screens.AudioScreen
import com.companion.assist.ui.screens.DraftScreen
import com.companion.assist.ui.screens.CounterScreen
import com.companion.assist.ui.screens.EventsScreen
import com.companion.assist.ui.screens.HomeScreen
import com.companion.assist.ui.screens.SettingsScreen
import com.companion.assist.ui.screens.TrackerScreen
import kotlinx.coroutines.launch

private enum class Destination(val label: String) {
    HOME("Übersicht"), DRAFT("Draft-Notizen"), COUNTERS("Konter-Empfehlungen"), EVENTS("Live-Events"),
    AUDIO("Audio & Musik"), TRACKER("Session-Tracker"), SETTINGS("Einstellungen")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AssistApp() {
    var selected by remember { mutableStateOf(Destination.HOME) }
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                Text("BRAWL COMPANION", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(20.dp))
                Destination.entries.forEach { destination ->
                    NavigationDrawerItem(
                        label = { Text(destination.label) },
                        selected = selected == destination,
                        onClick = { selected = destination; scope.launch { drawerState.close() } },
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )
                }
            }
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Brawl Companion") },
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(Icons.Default.Menu, contentDescription = "Menü")
                        }
                    },
                    actions = {
                        IconButton(onClick = {
                            if (Settings.canDrawOverlays(context)) {
                                context.startService(Intent(context, OverlayService::class.java))
                            } else {
                                context.startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:${context.packageName}")))
                            }
                        }) { Icon(Icons.Default.PictureInPictureAlt, contentDescription = "Overlay starten") }
                    }
                )
            }
        ) { padding ->
            when (selected) {
                Destination.HOME -> HomeScreen(Modifier.padding(padding))
                Destination.DRAFT -> DraftScreen(Modifier.padding(padding))
                Destination.COUNTERS -> CounterScreen(Modifier.padding(padding))
                Destination.EVENTS -> EventsScreen(Modifier.padding(padding))
                Destination.AUDIO -> AudioScreen(Modifier.padding(padding))
                Destination.TRACKER -> TrackerScreen(Modifier.padding(padding))
                Destination.SETTINGS -> SettingsScreen(Modifier.padding(padding))
            }
        }
    }
}
