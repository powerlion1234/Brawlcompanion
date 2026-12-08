package com.companion.assist.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.companion.assist.data.CounterRepository
import com.companion.assist.data.CounterResult
import com.companion.assist.data.LoadedDb

@Composable
fun CounterScreen(counterUrl: String) {
    val context = LocalContext.current
    val repo = remember { CounterRepository(context) }
    var loaded by remember { mutableStateOf<LoadedDb?>(null) }
    var opponent by remember { mutableStateOf("") }
    var map by remember { mutableStateOf("") }
    var mode by remember { mutableStateOf("") }
    var result by remember { mutableStateOf<CounterResult?>(null) }

    LaunchedEffect(counterUrl) {
        loaded = null
        result = null
        loaded = repo.load(counterUrl)
    }
    val db = loaded?.db

    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(loaded?.notice ?: "Datenbank wird geladen…", style = MaterialTheme.typography.bodySmall)
        if (db != null) {
            CounterInputs(db, opponent, { opponent = it }, map, { map = it }, mode, { mode = it })
            Button(
                onClick = { result = repo.recommend(db, opponent, map, mode) },
                enabled = opponent.isNotBlank(),
                modifier = Modifier.fillMaxWidth()
            ) { Text("Konter finden") }
            result?.let { CounterResults(it, Modifier.weight(1f)) }
        }
    }
}
