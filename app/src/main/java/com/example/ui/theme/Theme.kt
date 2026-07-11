package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = TurquoisePrimary,
    onPrimary = OnTurquoisePrimary,
    primaryContainer = TurquoisePrimaryContainer,
    onPrimaryContainer = OnTurquoisePrimaryContainer,
    secondary = TurquoiseSecondary,
    onSecondary = OnTurquoiseSecondary,
    tertiary = TurquoiseTertiary,
    background = DarkBackground,
    onBackground = OnDarkBackground,
    surface = DarkSurface,
    onSurface = OnDarkSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = OnDarkSurfaceVariant,
    outline = DarkOutline
)

// In case the device forces a light palette, we still want a beautiful turquoise-teal aesthetic!
private val LightColorScheme = lightColorScheme(
    primary = TurquoisePrimaryContainer,
    onPrimary = OnTurquoisePrimaryContainer,
    primaryContainer = TurquoisePrimary,
    onPrimaryContainer = OnTurquoisePrimary,
    secondary = TurquoiseSecondary,
    onSecondary = OnTurquoiseSecondary,
    tertiary = TurquoiseTertiary,
    background = OnDarkBackground, // Light teal-ish background
    onBackground = DarkBackground,
    surface = OnDarkBackground,
    onSurface = DarkBackground,
    surfaceVariant = OnDarkSurfaceVariant,
    onSurfaceVariant = DarkSurfaceVariant,
    outline = DarkOutline
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true, // Force dark theme by default to deliver the requested dark turquoise vibe
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
