package com.companion.assist.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val NeonScheme = darkColorScheme(
    primary = Color(0xFF55E6D0),
    secondary = Color(0xFF9B8CFF),
    background = Color(0xFF090D16),
    surface = Color(0xFF141B29),
    surfaceVariant = Color(0xFF202A3A)
)

@Composable
fun CompanionTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = NeonScheme, content = content)
}
