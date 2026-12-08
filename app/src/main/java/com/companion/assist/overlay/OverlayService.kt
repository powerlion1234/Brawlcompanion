package com.companion.assist.overlay

import android.app.Service
import android.content.Intent
import android.graphics.PixelFormat
import android.os.IBinder
import android.provider.Settings
import android.view.Gravity
import android.view.WindowManager
import android.view.WindowManager.LayoutParams
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.unit.dp
import com.companion.assist.ui.theme.AssistTheme
import com.companion.assist.data.settings.SettingsStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

class OverlayService : Service() {
    private lateinit var windowManager: WindowManager
    private lateinit var overlayView: ComposeView
    private lateinit var params: LayoutParams
    private val expanded = mutableStateOf(false)
    private val cyanAccent = mutableStateOf(true)
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var dragDistance = 0f

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        if (!Settings.canDrawOverlays(this)) {
            stopSelf()
            return
        }
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        params = LayoutParams(
            dp(30), dp(128),
            LayoutParams.TYPE_APPLICATION_OVERLAY,
            LayoutParams.FLAG_NOT_FOCUSABLE or LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.RIGHT or Gravity.CENTER_VERTICAL
        }
        overlayView = ComposeView(this).apply {
            setContent {
                AssistTheme {
                    OverlayPanel(
                        expanded = expanded.value,
                        cyanAccent = cyanAccent.value,
                        onToggle = { changeExpanded(!expanded.value) },
                        onSwipe = { delta ->
                            dragDistance += delta
                            if (!expanded.value && dragDistance < -30f) changeExpanded(true)
                            if (expanded.value && dragDistance > 30f) changeExpanded(false)
                        }
                    )
                }
            }
        }
        try {
            windowManager.addView(overlayView, params)
            val settingsStore = SettingsStore(this)
            serviceScope.launch {
                settingsStore.overlayAlphaFlow.collect { value ->
                    if (::overlayView.isInitialized) overlayView.alpha = value
                }
            }
            serviceScope.launch {
                settingsStore.cyanAccentFlow.collect { value -> cyanAccent.value = value }
            }
        } catch (_: Exception) {
            stopSelf()
        }
    }

    private fun changeExpanded(value: Boolean) {
        expanded.value = value
        dragDistance = 0f
        if (::overlayView.isInitialized) {
            params.width = dp(if (value) 292 else 30)
            params.height = dp(if (value) 440 else 128)
            try { windowManager.updateViewLayout(overlayView, params) } catch (_: Exception) { }
        }
    }

    override fun onDestroy() {
        serviceScope.cancel()
        if (::overlayView.isInitialized) {
            try { windowManager.removeView(overlayView) } catch (_: Exception) { }
        }
        super.onDestroy()
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}

@Composable
private fun OverlayPanel(
    expanded: Boolean,
    cyanAccent: Boolean,
    onToggle: () -> Unit,
    onSwipe: (Float) -> Unit
) {
    Box(
        modifier = Modifier.fillMaxSize().pointerInput(expanded) {
            detectHorizontalDragGestures(
                onHorizontalDrag = { _, amount -> onSwipe(amount) },
                onDragEnd = { }
            )
        },
        contentAlignment = Alignment.CenterEnd
    ) {
        val accent = if (cyanAccent) Color(0xFF55E6F2) else Color(0xFFB66CFF)
        if (expanded) {
            Column(
                modifier = Modifier.fillMaxHeight().background(
                    Color(0xEA171827), RoundedCornerShape(topStart = 22.dp, bottomStart = 22.dp)
                ).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text("BRAWL COMPANION", color = accent, style = MaterialTheme.typography.titleMedium)
                Text("Glass Overlay", color = Color.White)
                Text("Draft & Konter", color = Color.White)
                Text("Audio & Musik", color = Color.White)
                Text("Session-Tracker", color = Color.White)
                Text("Das Panel ist unabhängig vom Spielclient.", color = Color.LightGray)
                Button(onClick = onToggle) { Text("Schließen") }
            }
        } else {
            Box(
                modifier = Modifier.fillMaxSize().background(
                    accent.copy(alpha = 0.80f), RoundedCornerShape(topStart = 14.dp, bottomStart = 14.dp)
                ),
                contentAlignment = Alignment.Center
            ) { Text("‹", color = Color.White) }
        }
    }
}
