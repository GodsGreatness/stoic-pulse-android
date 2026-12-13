package com.stoicpulse.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkColors = darkColorScheme(
    primary = AntiqueGold,
    onPrimary = ObsidianBg,
    primaryContainer = GoldContainer,
    onPrimaryContainer = WarmGold,
    secondary = WarmGold,
    background = ObsidianBg,
    onBackground = ParchmentText,
    surface = SlateSurface,
    onSurface = ParchmentText,
    surfaceVariant = SlateCard,
    onSurfaceVariant = MutedSlateText,
    outline = SlateBorder,
    error = RoseError,
)

private val ColorContainerLight = androidx.compose.ui.graphics.Color(0xFFECE2C6)

private val LightColors = lightColorScheme(
    primary = LightPrimary,
    onPrimary = LightSurface,
    primaryContainer = ColorContainerLight,
    onPrimaryContainer = LightInk,
    background = LightBg,
    onBackground = LightInk,
    surface = LightSurface,
    onSurface = LightInk,
    surfaceVariant = LightCard,
    onSurfaceVariant = LightMuted,
    error = RoseError,
)

@Composable
fun StoicPulseTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val scheme = if (darkTheme) DarkColors else LightColors
    MaterialTheme(
        colorScheme = scheme,
        typography = StoicTypography,
        content = content,
    )
}
