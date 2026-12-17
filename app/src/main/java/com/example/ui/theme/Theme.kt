package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection

private val WeatherDarkColorScheme = darkColorScheme(
    primary = Color(0xFF7CC6FE),
    onPrimary = Color(0xFF06233D),
    secondary = Color(0xFFFFD166),
    onSecondary = Color(0xFF2B1E00),
    tertiary = Color(0xFF64DFDF),
    background = Color(0xFF0C2340),
    onBackground = Color.White,
    surface = Color(0xFF142D4C),
    onSurface = Color.White,
    surfaceVariant = Color(0x26FFFFFF),
    onSurfaceVariant = Color(0xFFDDEAF7)
)

@Composable
fun IranWeatherTheme(
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = WeatherDarkColorScheme,
            typography = Typography,
            content = content
        )
    }
}
