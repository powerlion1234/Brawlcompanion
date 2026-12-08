package com.companion.assist.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.companion.assist.data.CounterPick
import com.companion.assist.data.CounterResult

@Composable
fun CounterResults(result: CounterResult, modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        result.notes.forEach { Text(it, style = MaterialTheme.typography.bodySmall) }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(result.picks) { CounterCard(it) }
        }
    }
}

@Composable
private fun CounterCard(pick: CounterPick) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Text(pick.brawler, style = MaterialTheme.typography.titleMedium)
                Text("${pick.score}/100", color = MaterialTheme.colorScheme.primary)
            }
            Text(
                pick.reason.ifEmpty { "Keine Begründung hinterlegt." },
                style = MaterialTheme.typography.bodySmall
            )
            val modeText = if (pick.modes.isEmpty()) "Modi: keine Angabe" else "Modi: ${pick.modes.joinToString()}"
            val mapText = if (pick.maps.isEmpty()) "Maps: keine Daten" else "Maps: ${pick.maps.joinToString()}"
            Text("$modeText${if (pick.modeVerified) " ✓" else ""}", style = MaterialTheme.typography.labelSmall)
            Text("$mapText${if (pick.mapVerified) " ✓" else ""}", style = MaterialTheme.typography.labelSmall)
        }
    }
}
