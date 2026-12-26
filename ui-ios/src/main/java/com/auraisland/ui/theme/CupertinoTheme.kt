package com.auraisland.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class CupertinoColors(
    val background: Color,
    val card: Color,
    val secondaryCard: Color,
    val label: Color,
    val secondaryLabel: Color,
    val tertiaryLabel: Color,
    val separator: Color,
    val blue: Color,
    val green: Color,
    val red: Color,
    val orange: Color,
    val purple: Color,
    val indigo: Color,
    val teal: Color,
    val pink: Color,
    val gray: Color,
    val switchOffTrack: Color
)

private val LightCupertinoColors = CupertinoColors(
    background = Color(0xFFF2F2F7),
    card = Color(0xFFFFFFFF),
    secondaryCard = Color(0xFFE5E5EA),
    label = Color(0xFF000000),
    secondaryLabel = Color(0xFF6D6D72),
    tertiaryLabel = Color(0xFF8E8E93),
    separator = Color(0xFFC6C6C8),
    blue = Color(0xFF007AFF),
    green = Color(0xFF34C759),
    red = Color(0xFFFF3B30),
    orange = Color(0xFFFF9500),
    purple = Color(0xFFAF52DE),
    indigo = Color(0xFF5856D6),
    teal = Color(0xFF30B0C7),
    pink = Color(0xFFFF2D55),
    gray = Color(0xFF8E8E93),
    switchOffTrack = Color(0xFFE9E9EB)
)

private val DarkCupertinoColors = CupertinoColors(
    background = Color(0xFF000000),
    card = Color(0xFF1C1C1E),
    secondaryCard = Color(0xFF2C2C2E),
    label = Color(0xFFFFFFFF),
    secondaryLabel = Color(0xFF98989D),
    tertiaryLabel = Color(0xFF636366),
    separator = Color(0xFF38383A),
    blue = Color(0xFF0A84FF),
    green = Color(0xFF30D158),
    red = Color(0xFFFF453A),
    orange = Color(0xFFFF9F0A),
    purple = Color(0xFFBF5AF2),
    indigo = Color(0xFF5E5CE6),
    teal = Color(0xFF64D2FF),
    pink = Color(0xFFFF375F),
    gray = Color(0xFF8E8E93),
    switchOffTrack = Color(0xFF39393D)
)

val LocalCupertinoColors = staticCompositionLocalOf { LightCupertinoColors }

object CupertinoTheme {
    val colors: CupertinoColors
        @Composable get() = LocalCupertinoColors.current
}

@Composable
fun AuraCupertinoTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val palette = if (darkTheme) DarkCupertinoColors else LightCupertinoColors
    val m3Scheme = if (darkTheme) {
        darkColorScheme(
            primary = palette.blue,
            secondary = palette.green,
            background = palette.background,
            surface = palette.card,
            onBackground = palette.label,
            onSurface = palette.label
        )
    } else {
        lightColorScheme(
            primary = palette.blue,
            secondary = palette.green,
            background = palette.background,
            surface = palette.card,
            onBackground = palette.label,
            onSurface = palette.label
        )
    }

    CompositionLocalProvider(LocalCupertinoColors provides palette) {
        MaterialTheme(
            colorScheme = m3Scheme,
            content = content
        )
    }
}
