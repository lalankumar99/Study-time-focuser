package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val StudyFocusDarkColorScheme = darkColorScheme(
    primary = ElectricCyan,
    onPrimary = Color(0xFF001F29),
    primaryContainer = Color(0xFF0E294B),
    onPrimaryContainer = ElectricCyan,
    secondary = ElectricBlue,
    onSecondary = Color.White,
    secondaryContainer = DeepNavyCard,
    onSecondaryContainer = TextWhite,
    tertiary = EmeraldSuccess,
    onTertiary = Color(0xFF00210E),
    background = DeepNavyBackground,
    onBackground = TextWhite,
    surface = DeepNavySurface,
    onSurface = TextWhite,
    surfaceVariant = DeepNavyCard,
    onSurfaceVariant = TextSecondaryBlue,
    outline = GlassBorderBlue,
    error = CoralAlert,
    onError = Color.White
)

private val StudyFocusLightColorScheme = lightColorScheme(
    primary = LightPrimaryBlue,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD3E3FD),
    onPrimaryContainer = Color(0xFF041E49),
    secondary = LightAccentCyan,
    onSecondary = Color.White,
    secondaryContainer = LightCard,
    onSecondaryContainer = LightTextPrimary,
    tertiary = Color(0xFF00875A),
    onTertiary = Color.White,
    background = LightBackground,
    onBackground = LightTextPrimary,
    surface = LightSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = Color(0xFFE8EEF5),
    onSurfaceVariant = LightTextSecondary,
    outline = Color(0xFFCBD5E1),
    error = Color(0xFFD32F2F),
    onError = Color.White
)

@Composable
fun StudyFocusProTheme(
    themeMode: String = "DARK",
    content: @Composable () -> Unit
) {
    val useDark = when (themeMode) {
        "LIGHT" -> false
        "SYSTEM" -> isSystemInDarkTheme()
        else -> true
    }

    val colorScheme = if (useDark) StudyFocusDarkColorScheme else StudyFocusLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
