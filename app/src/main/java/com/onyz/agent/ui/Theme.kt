package com.onyz.agent.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val OnyzDark = darkColorScheme(
    primary = Color(0xFFB39DFF),
    onPrimary = Color(0xFF1A1040),
    primaryContainer = Color(0xFF4B3B9E),
    onPrimaryContainer = Color(0xFFE9E2FF),
    secondary = Color(0xFFFF9BD2),
    onSecondary = Color(0xFF3A0B2A),
    secondaryContainer = Color(0xFF6B2450),
    onSecondaryContainer = Color(0xFFFFD9EC),
    tertiary = Color(0xFF7FE0C4),
    onTertiary = Color(0xFF04352B),
    background = Color(0xFF0E0A22),
    onBackground = Color(0xFFE9E2FF),
    surface = Color(0xFF14102B),
    onSurface = Color(0xFFE9E2FF),
    surfaceVariant = Color(0xFF241C4A),
    onSurfaceVariant = Color(0xFFCFC4F5),
    outline = Color(0xFF5A4E8A),
    error = Color(0xFFFFB4AB),
)

@Composable
fun OnyzAgentTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = OnyzDark, content = content)
}
