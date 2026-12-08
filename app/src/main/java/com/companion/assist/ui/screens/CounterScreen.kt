package com.companion.assist.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.companion.assist.data.CounterRepository
import com.companion.assist.data.CounterPick
import kotlinx.coroutines.launch

@Composable
fun CounterScreen(counterUrl: String) {
    var opponent by remember { mutableStateOf("") }
    var map by remember { mutableStateOf("") }
    var mode by remember { mutableStateOf("") }
    var results by remember { mutableStateOf<List<CounterPick>>(emptyList()) }
    var message by remember { mutableStateOf("Gegner-Brawler eingeben und Konter suchen.") }
    var loading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val repo = remember { CounterRepository() }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(opponent, { opponent = it }, label = { Text("Gegnerischer Brawler") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        OutlinedTextField(map, { map = it }, label = { Text("Map (optional)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        OutlinedTextField(mode, { mode = it }, label = { Text("Spielmodus (optional)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        Button(onClick = {
            scope.launch {
                loading = true
                try {
                    val result = repo.recommend(opponent, map, mode, counterUrl)
                    results = result.picks
                    message = if (result.picks.isEmpty()) "${result.source}: Für diesen Brawler wurden keine Einträge gefunden." else result.source
                } catch (e: Exception) { message = e.message ?: "Fehler beim Suchen"; results = emptyList() }
                loading = false
            }
        }, enabled = !loading && opponent.isNotBlank(), modifier = Modifier.fillMaxWidth()) {
            Text(if (loading) "Suche…" else "Konter finden")
        }
        Text(message, style = MaterialTheme.typography.bodySmall)
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(results) { pick ->
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(14.dp)) {
                        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Text(pick.brawler, style = MaterialTheme.typography.titleMedium)
                            Text("${pick.score}/100", color = MaterialTheme.colorScheme.primary)
                        }
                        Text(pick.reason, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
        if (counterUrl.isBlank()) Text("Online-Datenbank-URL fehlt. Trage sie in Einstellungen ein.", color = MaterialTheme.colorScheme.error)
    }
}
