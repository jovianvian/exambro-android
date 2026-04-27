package com.sph.exambrowser.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColors = lightColorScheme(
    primary = AppColors.MaroonPrimary,
    onPrimary = AppColors.CardSurface,
    secondary = AppColors.MaroonSecondary,
    onSecondary = AppColors.CardSurface,
    background = AppColors.CreamBackground,
    onBackground = AppColors.TextPrimary,
    surface = AppColors.CardSurface,
    onSurface = AppColors.TextPrimary,
    surfaceVariant = AppColors.CreamElevated,
    outline = AppColors.BorderSoft,
    error = AppColors.Danger,
)

private val DarkColors = darkColorScheme(
    primary = AppColors.MaroonSecondary,
    secondary = AppColors.MaroonPrimary,
)

@Composable
fun SphExamBrowserTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = AppTypography,
        shapes = AppShapes,
        content = content,
    )
}

