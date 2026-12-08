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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.companion.assist.data.local.CompanionDatabase
import com.companion.assist.data.local.GameSession
import kotlinx.coroutines.launch
import java.text.DateFormat
import java.util.Date

@Composable
fun TrackerScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val dao = remember { CompanionDatabase.get(context).dao() }
    val sessions by dao.observeSessions().collectAsState(initial = emptyList())
    var wins by remember { mutableIntStateOf(0) }
    var losses by remember { mutableIntStateOf(0) }
    var note by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    val totalWins = sessions.sumOf { it.wins }
    val totalLosses = sessions.sumOf { it.losses }
    Column(modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
        Text("Session-Tracker", style = MaterialTheme.typography.headlineSmall)
        Text("Gesamt: $totalWins Siege · $totalLosses Niederlagen · ${sessions.size} Sessions")
        androidx.compose.foundation.layout.Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(wins.toString(), { wins = it.toIntOrNull()?.coerceIn(0, 999) ?: 0 }, label = { Text("Siege") }, modifier = Modifier.weight(1f))
            OutlinedTextField(losses.toString(), { losses = it.toIntOrNull()?.coerceIn(0, 999) ?: 0 }, label = { Text("Niederlagen") }, modifier = Modifier.weight(1f))
        }
        OutlinedTextField(note, { note = it }, label = { Text("Notiz") }, modifier = Modifier.fillMaxWidth())
        Button(onClick = {
            scope.launch {
                dao.saveSession(GameSession(startedAt = System.currentTimeMillis(), wins = wins, losses = losses, note = note))
                wins = 0; losses = 0; note = ""
            }
        }, modifier = Modifier.fillMaxWidth()) { Text("Session speichern") }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(sessions, key = { it.id }) { session ->
                Card {
                    Column(Modifier.fillMaxWidth().padding(12.dp)) {
                        Text(DateFormat.getDateTimeInstance().format(Date(session.startedAt)))
                        Text("${session.wins} Siege · ${session.losses} Niederlagen")
                        if (session.note.isNotBlank()) Text(session.note)
                    }
                }
            }
        }
    }
}
