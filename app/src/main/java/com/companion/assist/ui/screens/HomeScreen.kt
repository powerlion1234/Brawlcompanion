package com.companion.assist.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun HomeScreen(modifier: Modifier = Modifier) {
    Column(modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("Dein Gaming-Dashboard", style = MaterialTheme.typography.headlineSmall)
        Text("Companion-Funktionen ohne Eingriff in den Spielclient.")
        HomeCard("Draft & Konter", "Eigene Matchup-Konter speichern und später wiederfinden.")
        HomeCard("Live-Events", "Aktuelle Rotation über die Live-Event-Seite von Brawlify anzeigen.")
        HomeCard("Synchronisierung", "Brawler-, Map- und Modus-Stammdaten werden bei Netzwerkverfügbarkeit aktualisiert.")
    }
}

@Composable
private fun HomeCard(title: String, description: String) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(description, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
