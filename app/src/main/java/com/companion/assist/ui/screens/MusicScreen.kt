package com.companion.assist.ui.screens

import android.media.AudioManager
import android.view.KeyEvent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

@Composable
fun MusicScreen() {
    val context = LocalContext.current
    val audio = context.getSystemService(AudioManager::class.java)
    fun send(key: Int) {
        val now = android.os.SystemClock.uptimeMillis()
        audio.dispatchMediaKeyEvent(KeyEvent(now, now, KeyEvent.ACTION_DOWN, key, 0))
        audio.dispatchMediaKeyEvent(KeyEvent(now, now, KeyEvent.ACTION_UP, key, 0))
    }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Steuert die aktive Android-Mediensitzung. Eine Wiedergabe-App muss bereits verbunden sein.")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { send(KeyEvent.KEYCODE_MEDIA_PREVIOUS) }, modifier = Modifier.weight(1f)) { Text("Zurück") }
            Button(onClick = { send(KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE) }, modifier = Modifier.weight(1f)) { Text("Play / Pause") }
            OutlinedButton(onClick = { send(KeyEvent.KEYCODE_MEDIA_NEXT) }, modifier = Modifier.weight(1f)) { Text("Weiter") }
        }
    }
}
