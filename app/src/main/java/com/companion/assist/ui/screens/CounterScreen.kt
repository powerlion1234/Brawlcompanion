package com.companion.assist.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.companion.assist.data.local.CompanionDatabase
import com.companion.assist.data.local.MatchupCounter
import kotlinx.coroutines.launch
import java.util.Locale

@Composable
fun CounterScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val dao = remember { CompanionDatabase.get(context).dao() }
    val counters by dao.observeCounters().collectAsState(initial = emptyList())
    var opponent by remember { mutableStateOf("") }
    var counter by remember { mutableStateOf("") }
    var reason by remember { mutableStateOf("") }
    var search by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    val filtered = counters.filter {
        search.isBlank() || it.opponent.contains(search, true)
    }
    Column(modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Deine Konter-Datenbank", style = MaterialTheme.typography.headlineSmall)
        Text("Speichere Matchup-Erfahrungen. Vorschläge basieren auf deinen eigenen Einträgen, nicht auf erfundenen Live-Winrates.")
        OutlinedTextField(search, { search = it }, label = { Text("Gegner suchen") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(opponent, { opponent = it }, label = { Text("Gegner-Brawler") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(counter, { counter = it }, label = { Text("Dein Konter-Pick") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(reason, { reason = it }, label = { Text("Warum funktioniert der Pick?") }, modifier = Modifier.fillMaxWidth())
        Button(onClick = {
            if (opponent.isNotBlank() && counter.isNotBlank()) {
                scope.launch {
                    dao.saveCounter(MatchupCounter(opponent = opponent.trim(), counter = counter.trim(), reason = reason.trim()))
                }
                opponent = ""; counter = ""; reason = ""
            }
        }, modifier = Modifier.fillMaxWidth()) { Text("Konter speichern") }
        Text("Passende gespeicherte Konter (${filtered.size})", style = MaterialTheme.typography.titleMedium)
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(filtered, key = { it.id }) { item ->
                Card {
                    Column(Modifier.fillMaxWidth().padding(12.dp)) {
                        Text("${item.opponent} → ${item.counter}", style = MaterialTheme.typography.titleMedium)
                        if (item.reason.isNotBlank()) Text(item.reason)
                        TextButton(onClick = { scope.launch { dao.deleteCounter(item.id) } }) { Text("Eintrag löschen") }
                    }
                }
            }
        }
    }
}
