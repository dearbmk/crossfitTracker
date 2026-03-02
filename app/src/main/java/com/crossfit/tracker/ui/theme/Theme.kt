package com.crossfit.tracker.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = CrossFitOrange,
    onPrimary = CrossFitBlack,
    primaryContainer = CrossFitOrangeDim,
    onPrimaryContainer = CrossFitTextPrimary,
    secondary = CrossFitOrange,
    onSecondary = CrossFitBlack,
    secondaryContainer = Color(0xFF3A2615),
    onSecondaryContainer = CrossFitTextPrimary,
    background = CrossFitDarkBg,
    onBackground = CrossFitTextPrimary,
    surface = CrossFitDarkSurface,
    onSurface = CrossFitTextPrimary,
    surfaceVariant = CrossFitDarkSurfaceVariant,
    onSurfaceVariant = CrossFitTextSecondary,
    error = CrossFitError,
    onError = CrossFitTextPrimary,
    outline = CrossFitOrange.copy(alpha = 0.2f),
)

@Composable
fun CrossFitTrackerTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        typography = Typography,
        content = content
    )
}
