package com.example.naturenearby.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Color(0xFF2E7D32),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFB7F0B1),
    onPrimaryContainer = Color(0xFF002204),
    secondary = Color(0xFF52634F),
    tertiary = Color(0xFF39656B)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF9CD797),
    onPrimary = Color(0xFF00390B),
    primaryContainer = Color(0xFF145C1F),
    onPrimaryContainer = Color(0xFFB7F0B1),
    secondary = Color(0xFFB9CCB4),
    tertiary = Color(0xFFA1CED5)
)

@Composable
fun NatureNearbyTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        content = content
    )
}
