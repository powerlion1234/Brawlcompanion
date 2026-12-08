package com.companion.assist.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.companion.assist.data.CompanionSettings

@Composable
fun HomeScreen(
    settings: CompanionSettings,
    onSync: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(18.dp)) {
                Text("Dein Companion-Dashboard", style = MaterialTheme.typography.titleLarge)
                Text("Battlelog: ${settings.wins} Siege · ${settings.losses} Niederlagen")
                Text("Spieler: ${if (settings.playerTag.isBlank()) "Noch nicht verbunden" else "#${settings.playerTag}"}")
                Spacer(Modifier.height(8.dp))
                Button(onClick = onSync, modifier = Modifier.fillMaxWidth()) { Text("Battlelog jetzt synchronisieren") }
            }
        }
        Text("Nutze das Menü für Konter, Events, Statistik, Musik und Einstellungen.")
        Text("Hinweis: Battlelog-Daten können verzögert eintreffen und werden nicht live aus dem Spiel ausgelesen.", style = MaterialTheme.typography.bodySmall)
    }
}
