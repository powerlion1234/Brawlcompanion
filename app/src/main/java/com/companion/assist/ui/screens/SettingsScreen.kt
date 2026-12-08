package com.companion.assist.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.companion.assist.data.CompanionSettings

@Composable
fun SettingsScreen(
    settings: CompanionSettings,
    onSave: (String, String, String) -> Unit,
    onReset: () -> Unit
) {
    var tag by remember(settings.playerTag) { mutableStateOf(settings.playerTag) }
    var token by remember(settings.apiToken) { mutableStateOf(settings.apiToken) }
    var url by remember(settings.counterUrl) { mutableStateOf(settings.counterUrl) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Spielerprofil & Battlelog", style = MaterialTheme.typography.titleMedium)
        OutlinedTextField(tag, { tag = it }, label = { Text("Spieler-Tag (ohne #)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        OutlinedTextField(token, { token = it }, label = { Text("Offizieller Brawl-Stars-API-Schlüssel") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        Text("Der Schlüssel wird lokal in den privaten App-Einstellungen gespeichert. Teile ihn nicht mit anderen.", style = MaterialTheme.typography.bodySmall)
        Divider()
        Text("Online-Konterdatenbank", style = MaterialTheme.typography.titleMedium)
        OutlinedTextField(url, { url = it }, label = { Text("Direkte HTTPS-URL zur matchup.json") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        Text("Optional. Die URL muss direkt JSON liefern, z. B. eine Raw-GitHub-Datei. Ohne URL oder ohne Internet nutzt die App die mitgelieferte lokale Datenbank.", style = MaterialTheme.typography.bodySmall)
        Button(onClick = { onSave(tag, token, url) }, modifier = Modifier.fillMaxWidth()) { Text("Einstellungen speichern") }
        OutlinedButton(onClick = onReset, modifier = Modifier.fillMaxWidth()) { Text("Statistik zurücksetzen") }
        Text("Hinweis: Android/WorkManager kann Hintergrund-Synchronisierungen verzögern. Das Battlelog ist nicht live und kann selbst verzögert aktualisiert werden.", style = MaterialTheme.typography.bodySmall)
    }
}
