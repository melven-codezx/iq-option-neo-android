package com.iqoption.neo.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val NeoDarkColorScheme = darkColorScheme(
    primary = NeoColors.CyanPrimary,
    onPrimary = NeoColors.BgDeep,
    secondary = NeoColors.BlueElectric,
    onSecondary = NeoColors.TextPrimary,
    tertiary = NeoColors.Gold,
    background = NeoColors.BgDeep,
    onBackground = NeoColors.TextPrimary,
    surface = NeoColors.SurfaceCard,
    onSurface = NeoColors.TextPrimary,
    surfaceVariant = NeoColors.SurfaceElevated,
    onSurfaceVariant = NeoColors.TextSecondary,
    error = NeoColors.RedLoss,
    outline = NeoColors.CardBorder
)

@Composable
fun IQOptionNeoTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = NeoDarkColorScheme,
        typography = NeoTypography,
        content = content
    )
}
