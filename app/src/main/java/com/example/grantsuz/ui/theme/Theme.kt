package com.example.grantsuz.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary             = Blue600,
    onPrimary           = White,
    primaryContainer    = Blue50,
    onPrimaryContainer  = Navy800,
    secondary           = Gold500,
    onSecondary         = White,
    secondaryContainer  = Gold100,
    onSecondaryContainer = Slate900,
    background          = Slate50,
    onBackground        = Slate900,
    surface             = White,
    onSurface           = Slate900,
    surfaceVariant      = Slate100,
    onSurfaceVariant    = Slate500,
    outline             = Slate300,
    outlineVariant      = Slate100,
    error               = Red500,
    errorContainer      = Red50,
    onError             = White
)

private val DarkColors = darkColorScheme(
    primary             = Blue400,
    onPrimary           = Navy900,
    primaryContainer    = Navy700,
    onPrimaryContainer  = Blue100,
    secondary           = Gold400,
    onSecondary         = Slate900,
    secondaryContainer  = Color(0xFF451A03),
    onSecondaryContainer = Gold400,
    background          = Slate900,
    onBackground        = Slate100,
    surface             = Slate800,
    onSurface           = Slate100,
    surfaceVariant      = Slate700,
    onSurfaceVariant    = Slate300,
    outline             = Slate700,
    outlineVariant      = Slate800,
    error               = Color(0xFFF87171),
    errorContainer      = Color(0xFF7F1D1D),
    onError             = White
)

@Composable
fun GrantyUzTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = Typography,
        content = content
    )
}