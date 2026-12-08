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
import com.companion.assist.data.local.DraftNote
import kotlinx.coroutines.launch

@Composable
fun DraftScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val dao = remember { CompanionDatabase.get(context).dao() }
    val notes by dao.observeNotes().collectAsState(initial = emptyList())
    var title by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    Column(modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
        Text("Draft & Konter – Notizen", style = MaterialTheme.typography.headlineSmall)
        OutlinedTextField(title, { title = it }, label = { Text("Brawler / Map / Matchup") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(body, { body = it }, label = { Text("Eigene Draft-Notiz") }, modifier = Modifier.fillMaxWidth())
        Button(onClick = {
            if (title.isNotBlank() && body.isNotBlank()) {
                scope.launch { dao.saveNote(DraftNote(title = title.trim(), body = body.trim())) }
                title = ""; body = ""
            }
        }, modifier = Modifier.fillMaxWidth()) { Text("Notiz speichern") }
        Text("Gespeicherte Notizen (${notes.size})", style = MaterialTheme.typography.titleMedium)
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(notes, key = { it.id }) { note ->
                Card {
                    Column(Modifier.fillMaxWidth().padding(12.dp)) {
                        Text(note.title, style = MaterialTheme.typography.titleMedium)
                        Text(note.body)
                        TextButton(onClick = { scope.launch { dao.deleteNote(note.id) } }) { Text("Löschen") }
                    }
                }
            }
        }
    }
}
