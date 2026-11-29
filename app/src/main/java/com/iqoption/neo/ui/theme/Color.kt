package com.iqoption.neo.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import com.iqoption.neo.domain.model.AppThemeOption

@Immutable
data class NeoPalette(
    val isDark: Boolean,
    val bgDeep: Color,
    val bgMid: Color,
    val surfaceCard: Color,
    val surfaceElevated: Color,
    val cardBorder: Color,
    val cardBorderGlow: Color,
    val cyanPrimary: Color,
    val cyanBright: Color,
    val blueElectric: Color,
    val blueDeep: Color,
    val purpleNeon: Color,
    val greenWin: Color,
    val greenMuted: Color,
    val redLoss: Color,
    val redStop: Color,
    val orangeLogo: Color,
    val gold: Color,
    val goldAmber: Color,
    val goldBg: Color,
    val goldBorder: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color
)

val NeoDarkPalette = NeoPalette(
    isDark = true,
    bgDeep = Color(0xFF060A18),
    bgMid = Color(0xFF0A1128),
    surfaceCard = Color(0xFF0F183A),
    surfaceElevated = Color(0xFF15224E),
    cardBorder = Color(0xFF21346E),
    cardBorderGlow = Color(0xFF2850A8),
    cyanPrimary = Color(0xFF00D4FF),
    cyanBright = Color(0xFF1CEBFF),
    blueElectric = Color(0xFF2563EB),
    blueDeep = Color(0xFF1D4ED8),
    purpleNeon = Color(0xFF7C3AED),
    greenWin = Color(0xFF10E88A),
    greenMuted = Color(0xFF059669),
    redLoss = Color(0xFFFF4D6D),
    redStop = Color(0xFFEF4444),
    orangeLogo = Color(0xFFF97316),
    gold = Color(0xFFFACC15),
    goldAmber = Color(0xFFF59E0B),
    goldBg = Color(0xFF2A210B),
    goldBorder = Color(0xFF926E16),
    textPrimary = Color(0xFFF8FAFC),
    textSecondary = Color(0xFF94A3B8),
    textMuted = Color(0xFF64748B)
)

val OledBlackPalette = NeoDarkPalette.copy(
    bgDeep = Color(0xFF000000),
    bgMid = Color(0xFF04070F),
    surfaceCard = Color(0xFF0B0F1C),
    surfaceElevated = Color(0xFF11182C),
    cardBorder = Color(0xFF1C2747),
    cardBorderGlow = Color(0xFF00B8E6),
    cyanPrimary = Color(0xFF00E5FF),
    cyanBright = Color(0xFF40F2FF)
)

val RoyalBluePalette = NeoDarkPalette.copy(
    bgDeep = Color(0xFF071430),
    bgMid = Color(0xFF0C1F4A),
    surfaceCard = Color(0xFF122859),
    surfaceElevated = Color(0xFF193470),
    cardBorder = Color(0xFF2B4D99),
    cardBorderGlow = Color(0xFF38BDF8),
    cyanPrimary = Color(0xFF38BDF8),
    cyanBright = Color(0xFF7DD3FC)
)

val ExecutiveLightPalette = NeoPalette(
    isDark = false,
    bgDeep = Color(0xFFF1F5F9),
    bgMid = Color(0xFFE2E8F0),
    surfaceCard = Color(0xFFFFFFFF),
    surfaceElevated = Color(0xFFF8FAFC),
    cardBorder = Color(0xFFCBD5E1),
    cardBorderGlow = Color(0xFF0284C7),
    cyanPrimary = Color(0xFF0284C7),
    cyanBright = Color(0xFF0EA5E9),
    blueElectric = Color(0xFF2563EB),
    blueDeep = Color(0xFF1D4ED8),
    purpleNeon = Color(0xFF7C3AED),
    greenWin = Color(0xFF059669),
    greenMuted = Color(0xFF047857),
    redLoss = Color(0xFFDC2626),
    redStop = Color(0xFFDC2626),
    orangeLogo = Color(0xFFF97316),
    gold = Color(0xFFB45309),
    goldAmber = Color(0xFFD97706),
    goldBg = Color(0xFFFEF3C7),
    goldBorder = Color(0xFFF59E0B),
    textPrimary = Color(0xFF0F172A),
    textSecondary = Color(0xFF475569),
    textMuted = Color(0xFF64748B)
)

fun paletteForTheme(option: AppThemeOption): NeoPalette = when (option) {
    AppThemeOption.NEO_DARK -> NeoDarkPalette
    AppThemeOption.OLED_BLACK -> OledBlackPalette
    AppThemeOption.ROYAL_BLUE -> RoyalBluePalette
    AppThemeOption.EXECUTIVE_LIGHT -> ExecutiveLightPalette
}

object NeoColors {
    var activePalette by mutableStateOf(NeoDarkPalette)

    val BgDeep: Color get() = activePalette.bgDeep
    val BgMid: Color get() = activePalette.bgMid
    val SurfaceCard: Color get() = activePalette.surfaceCard
    val SurfaceElevated: Color get() = activePalette.surfaceElevated
    val CardBorder: Color get() = activePalette.cardBorder
    val CardBorderGlow: Color get() = activePalette.cardBorderGlow

    val CyanPrimary: Color get() = activePalette.cyanPrimary
    val CyanBright: Color get() = activePalette.cyanBright
    val BlueElectric: Color get() = activePalette.blueElectric
    val BlueDeep: Color get() = activePalette.blueDeep
    val PurpleNeon: Color get() = activePalette.purpleNeon

    val GreenWin: Color get() = activePalette.greenWin
    val GreenMuted: Color get() = activePalette.greenMuted
    val RedLoss: Color get() = activePalette.redLoss
    val RedStop: Color get() = activePalette.redStop
    val OrangeLogo: Color get() = activePalette.orangeLogo

    val Gold: Color get() = activePalette.gold
    val GoldAmber: Color get() = activePalette.goldAmber
    val GoldBg: Color get() = activePalette.goldBg
    val GoldBorder: Color get() = activePalette.goldBorder

    val TextPrimary: Color get() = activePalette.textPrimary
    val TextSecondary: Color get() = activePalette.textSecondary
    val TextMuted: Color get() = activePalette.textMuted
}
