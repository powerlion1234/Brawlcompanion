package com.companion.assist.overlay

import android.app.Service
import android.content.Intent
import android.graphics.PixelFormat
import android.os.IBinder
import android.provider.Settings
import android.view.Gravity
import android.view.WindowManager
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.unit.dp
import com.companion.assist.ui.theme.CompanionTheme

class OverlayService : Service() {
    private var windowManager: WindowManager? = null
    private var overlayView: ComposeView? = null

    override fun onCreate() {
        super.onCreate()
        if (!Settings.canDrawOverlays(this)) { stopSelf(); return }
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        val view = ComposeView(this).apply {
            setContent {
                CompanionTheme {
                    Surface(color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f), shape = MaterialTheme.shapes.large) {
                        Column(Modifier.width(250.dp).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("BRAWL COMPANION", style = MaterialTheme.typography.titleMedium)
                            Text("Schnellzugriff", style = MaterialTheme.typography.bodySmall)
                            Text("Konter-Finder · Events · Statistik · Musik")
                            Button(onClick = { stopSelf() }, modifier = Modifier.fillMaxWidth()) { Text("Seitenpanel schließen") }
                        }
                    }
                }
            }
        }
        overlayView = view
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.END or Gravity.CENTER_VERTICAL
            x = 12
            y = 0
        }
        windowManager?.addView(view, params)
    }

    override fun onDestroy() {
        overlayView?.let { windowManager?.removeView(it) }
        overlayView = null
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
