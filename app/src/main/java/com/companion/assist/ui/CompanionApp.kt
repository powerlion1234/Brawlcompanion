package com.companion.assist.ui

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import com.companion.assist.data.*
import com.companion.assist.overlay.OverlayService
import com.companion.assist.ui.screens.*
import kotlinx.coroutines.launch

private enum class Page(val label: String) {
    HOME("Übersicht"), COUNTER("Konter-Finder"), EVENTS("Events & Maps"),
    STATS("Statistik"), MUSIC("Musik"), SETTINGS("Einstellungen")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CompanionApp() {
    val context = LocalContext.current
    val store = remember { SettingsStore(context) }
    val settings by store.settings.collectAsState(initial = CompanionSettings())
    val scope = rememberCoroutineScope()
    var page by remember { mutableStateOf(Page.HOME) }
    var status by remember { mutableStateOf("") }
    val api = remember { BrawlApiClient() }

    LaunchedEffect(Unit) {
        // WorkManager performs background synchronization when credentials are configured.
    }

    ModalNavigationDrawer(
        drawerContent = {
            ModalDrawerSheet {
                Text("BRAWL COMPANION", style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(20.dp))
                Page.entries.forEach { item ->
                    NavigationDrawerItem(
                        label = { Text(item.label) },
                        selected = page == item,
                        onClick = { page = item },
                        modifier = Modifier.padding(horizontal = 10.dp)
                    )
                }
            }
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(page.label) },
                    navigationIcon = {
                        IconButton(onClick = { /* drawer is opened by scaffold gesture */ }) {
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
                        }) { Icon(Icons.Default.PictureInPictureAlt, contentDescription = "Overlay") }
                    }
                )
            }
        ) { padding ->
            Column(Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
                if (status.isNotBlank()) {
                    Text(status, color = MaterialTheme.colorScheme.secondary)
                    Spacer(Modifier.height(8.dp))
                }
                when (page) {
                    Page.HOME -> HomeScreen(settings, onNavigate = { page = it }, onSync = {
                        scope.launch {
                            status = try {
                                BattleLogSync(api, store).sync(settings).message
                            } catch (e: Exception) { "Synchronisierung fehlgeschlagen: ${e.message}" }
                        }
                    })
                    Page.COUNTER -> CounterScreen(settings.counterUrl)
                    Page.EVENTS -> EventsScreen(api)
                    Page.STATS -> StatsScreen(settings)
                    Page.MUSIC -> MusicScreen()
                    Page.SETTINGS -> SettingsScreen(settings, onSave = { tag, token, url ->
                        scope.launch {
                            store.saveConnection(tag, token, url)
                            status = "Einstellungen gespeichert."
                        }
                    }, onReset = { scope.launch { store.resetStats() } })
                }
            }
        }
    }
}
