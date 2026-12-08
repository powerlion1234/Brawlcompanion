package com.companion.assist.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.companion.assist.data.CompanionSettings

@Composable
fun StatsScreen(settings: CompanionSettings) {
    val total = settings.wins + settings.losses
    val rate = if (total == 0) 0 else (settings.wins * 100 / total)
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Battlelog-Statistik", style = MaterialTheme.typography.titleLarge)
                Text("Siege: ${settings.wins}", style = MaterialTheme.typography.headlineSmall)
                Text("Niederlagen: ${settings.losses}", style = MaterialTheme.typography.headlineSmall)
                Text("Siegquote: $rate%")
                LinearProgressIndicator(progress = { rate / 100f }, modifier = Modifier.fillMaxWidth())
            }
        }
        Text("Die Werte werden aus neuen Battlelog-Einträgen berechnet. Unentschieden und andere Ergebnisse werden nicht als Sieg oder Niederlage gezählt.")
    }
}
