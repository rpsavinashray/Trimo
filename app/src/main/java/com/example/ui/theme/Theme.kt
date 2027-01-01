package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = AmberAccent,
    onPrimary = NavyDark,
    primaryContainer = NavySurface,
    onPrimaryContainer = AmberLight,
    secondary = BlueInfo,
    onSecondary = Color.White,
    secondaryContainer = NavyLight,
    onSecondaryContainer = BlueInfoLight,
    tertiary = GreenSuccess,
    onTertiary = Color.White,
    background = NavyDark,
    onBackground = Color.White,
    surface = NavyPrimary,
    onSurface = Color.White,
    surfaceVariant = NavySurface,
    onSurfaceVariant = TextMuted,
    error = RedError,
    onError = Color.White
)

private val LightColorScheme = lightColorScheme(
    primary = NavyPrimary,
    onPrimary = Color.White,
    primaryContainer = NavySurface,
    onPrimaryContainer = Color.White,
    secondary = AmberAccent,
    onSecondary = NavyDark,
    secondaryContainer = AmberLight,
    onSecondaryContainer = AmberDark,
    tertiary = GreenSuccess,
    onTertiary = Color.White,
    background = BackgroundLight,
    onBackground = TextPrimary,
    surface = SurfaceLight,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = TextSecondary,
    error = RedError,
    onError = Color.White
)

@Composable
fun TrimoTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    // Keep Trimo branding clean and consistent
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
