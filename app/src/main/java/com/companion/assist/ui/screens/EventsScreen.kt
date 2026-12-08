package com.companion.assist.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.companion.assist.data.BrawlApiClient
import com.companion.assist.data.EventItem
import kotlinx.coroutines.launch

@Composable
fun EventsScreen(api: BrawlApiClient) {
    var events by remember { mutableStateOf<List<EventItem>>(emptyList()) }
    var message by remember { mutableStateOf("Events werden geladen…") }
    var loading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    fun refresh() {
        scope.launch {
            loading = true
            try {
                events = api.eventRotation()
                message = if (events.isEmpty()) "Die API hat keine Event-Daten geliefert." else "Aktuelle Rotation · ${events.size} Einträge"
            } catch (e: Exception) {
                message = "Events konnten nicht geladen werden: ${e.message}"
            }
            loading = false
        }
    }
    LaunchedEffect(Unit) { refresh() }
    Column(Modifier.fillMaxSize()) {
        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
            Text(message, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
            TextButton(onClick = { refresh() }, enabled = !loading) { Text("Aktualisieren") }
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(events) { event ->
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(14.dp)) {
                        Text(event.mode, style = MaterialTheme.typography.titleMedium)
                        Text(event.map)
                        if (event.start.isNotBlank() || event.end.isNotBlank()) {
                            Text("${event.start} – ${event.end}", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
    }
}
