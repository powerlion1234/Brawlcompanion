package com.companion.assist.ui.theme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
private val CompanionColors = darkColorScheme(
    primary = NeonPurple, secondary = NeonCyan, background = Background,
    surface = SurfaceGlass, onPrimary = Background, onSecondary = Background,
    onBackground = TextPrimary, onSurface = TextPrimary
)
@Composable
fun AssistTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = CompanionColors, content = content)
}
