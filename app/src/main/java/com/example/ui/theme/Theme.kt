package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = GreenPrimary,
    onPrimary = Color.White,
    primaryContainer = GreenLight,
    onPrimaryContainer = GreenSecondary,
    secondary = OrangeAlert,
    onSecondary = Color.White,
    secondaryContainer = OrangeLight,
    onSecondaryContainer = OrangeAlert,
    tertiary = BlueInfo,
    onTertiary = Color.White,
    tertiaryContainer = BlueLight,
    onTertiaryContainer = BlueInfo,
    background = BackgroundLight,
    onBackground = TextPrimary,
    surface = SurfaceLight,
    onSurface = TextPrimary,
    surfaceVariant = BorderLight,
    onSurfaceVariant = TextSecondary
)

private val DarkColorScheme = darkColorScheme(
    primary = GreenAccent,
    onPrimary = Color.Black,
    primaryContainer = GreenPrimary,
    onPrimaryContainer = GreenLight,
    secondary = OrangeAlert,
    onSecondary = Color.White,
    tertiary = BlueInfo,
    background = Color(0xFF121412),
    onBackground = Color(0xFFE1E3E0),
    surface = Color(0xFF1E211E),
    onSurface = Color(0xFFE1E3E0)
)

@Composable
fun MittiConnectTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
