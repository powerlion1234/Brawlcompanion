package com.companion.assist.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.companion.assist.data.MatchupDb

@Composable
fun CounterInputs(
    db: MatchupDb,
    opponent: String,
    onOpponent: (String) -> Unit,
    map: String,
    onMap: (String) -> Unit,
    mode: String,
    onMode: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
            opponent, onOpponent, label = { Text("Gegnerischer Brawler") },
            modifier = Modifier.fillMaxWidth(), singleLine = true
        )
        val suggestions = if (opponent.isBlank() || db.find(opponent) != null) emptyList()
        else db.brawlerNames.filter { it.contains(opponent.trim(), ignoreCase = true) }.take(8)
        if (opponent.isNotBlank() && db.find(opponent) == null) {
            Text(
                if (suggestions.isEmpty()) "Unbekannter Brawler – nicht in der Datenbank." else "Meintest du:",
                style = MaterialTheme.typography.bodySmall
            )
        }
        if (suggestions.isNotEmpty()) {
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                suggestions.forEach { SuggestionChip(onClick = { onOpponent(it) }, label = { Text(it) }) }
            }
        }
        Text("Spielmodus", style = MaterialTheme.typography.labelMedium)
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = mode.isEmpty(), onClick = { onMode("") }, label = { Text("Alle") })
            db.modes.forEach { m ->
                FilterChip(selected = mode.equals(m, true), onClick = { onMode(m) }, label = { Text(m) })
            }
        }
        if (db.hasMapData) {
            OutlinedTextField(
                map, onMap, label = { Text("Map (optional)") },
                modifier = Modifier.fillMaxWidth(), singleLine = true
            )
        } else {
            Text("Map-Filter inaktiv: Die Datenbank enthält keine Map-Daten.", style = MaterialTheme.typography.bodySmall)
        }
    }
}
