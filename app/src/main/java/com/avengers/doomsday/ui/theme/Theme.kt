package com.avengers.doomsday.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DoomsdayColorScheme = darkColorScheme(
    primary = DoomEmeraldBright,
    onPrimary = Color(0xFF041D0E),
    secondary = StarkGold,
    onSecondary = Color(0xFF1F1600),
    tertiary = AvengersCrimson,
    background = LatveriaDarkBg,
    onBackground = TextPrimary,
    surface = LatveriaSurface,
    onSurface = TextPrimary,
    surfaceVariant = LatveriaCard,
    onSurfaceVariant = TextSecondary,
    error = Color(0xFFFF5252),
    onError = Color.White
)

@Composable
fun AvengersDoomsdayTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = DoomsdayColorScheme,
        typography = Typography,
        content = content
    )
}