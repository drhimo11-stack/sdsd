package com.shield.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection

private val LightColors = lightColorScheme(
    primary = ShieldPrimary, onPrimary = ShieldOnPrimary,
    secondary = ShieldAccent, onSecondary = ShieldTextPrimary,
    background = ShieldBackground, onBackground = ShieldTextPrimary,
    surface = ShieldSurface, onSurface = ShieldTextPrimary,
    surfaceVariant = ShieldSurfaceVariant, onSurfaceVariant = ShieldTextPrimary,
    error = ShieldError, onError = ShieldOnPrimary
)
private val DarkColors = darkColorScheme(
    primary = ShieldPrimary, onPrimary = ShieldOnPrimary,
    secondary = ShieldAccentDark, onSecondary = ShieldTextPrimary,
    background = ShieldPrimaryDark, onBackground = ShieldSurface,
    surface = Color(0xFF1A2A40), onSurface = ShieldSurface,
    error = ShieldError, onError = ShieldOnPrimary
)

@Composable
fun ShieldTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colors = if (darkTheme) DarkColors else LightColors
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(colorScheme = colors, typography = ShieldTypography, content = content)
    }
}
