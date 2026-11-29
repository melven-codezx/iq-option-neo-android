package com.iqoption.neo.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import com.iqoption.neo.domain.model.AppThemeOption

val LocalNeoPalette = staticCompositionLocalOf { NeoDarkPalette }

@Composable
fun IQOptionNeoTheme(
    themeOption: AppThemeOption = AppThemeOption.NEO_DARK,
    content: @Composable () -> Unit
) {
    val palette = paletteForTheme(themeOption)
    NeoColors.activePalette = palette

    val colorScheme = if (palette.isDark) {
        darkColorScheme(
            primary = palette.cyanPrimary,
            onPrimary = palette.bgDeep,
            secondary = palette.blueElectric,
            onSecondary = palette.textPrimary,
            tertiary = palette.gold,
            background = palette.bgDeep,
            onBackground = palette.textPrimary,
            surface = palette.surfaceCard,
            onSurface = palette.textPrimary,
            surfaceVariant = palette.surfaceElevated,
            onSurfaceVariant = palette.textSecondary,
            error = palette.redLoss,
            outline = palette.cardBorder
        )
    } else {
        lightColorScheme(
            primary = palette.cyanPrimary,
            onPrimary = palette.surfaceCard,
            secondary = palette.blueElectric,
            onSecondary = palette.surfaceCard,
            tertiary = palette.gold,
            background = palette.bgDeep,
            onBackground = palette.textPrimary,
            surface = palette.surfaceCard,
            onSurface = palette.textPrimary,
            surfaceVariant = palette.surfaceElevated,
            onSurfaceVariant = palette.textSecondary,
            error = palette.redLoss,
            outline = palette.cardBorder
        )
    }

    CompositionLocalProvider(LocalNeoPalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = neoTypographyFor(palette),
            content = content
        )
    }
}
