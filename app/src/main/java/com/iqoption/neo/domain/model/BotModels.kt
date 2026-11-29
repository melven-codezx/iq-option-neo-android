package com.iqoption.neo.domain.model

import kotlinx.serialization.Serializable

enum class BotExecutionState {
    IDLE,
    RUNNING,
    PAUSED,
    STOPPED_BY_RISK
}

@Serializable
enum class AppThemeOption(val displayName: String, val description: String) {
    NEO_DARK("Neo Escuro", "Azul espacial neon padrão do mockup"),
    OLED_BLACK("OLED Puro", "Preto absoluto com contraste máximo"),
    ROYAL_BLUE("Azul Clássico", "Azul marinho tradicional de trading"),
    EXECUTIVE_LIGHT("Claro Executivo", "Fundo claro de alta legibilidade diurna")
}

enum class SessionConnectionMode {
    NONE,
    LIVE_IQ_DEMO,
    OFFLINE_SIMULATOR
}

@Serializable
data class BotSettings(
    val baseStakeUsd: Double = 1.00,
    val stopLossPct: Double = 0.20,
    val takeProfitPct: Double = 0.25,
    val maxGaleLevel: Int = 2,
    val smartMartingaleEnabled: Boolean = true,
    val defaultTicketMinutes: Int = 1,
    val minPayout: Double = 0.84,
    val notificationsEnabled: Boolean = true,
    val appTheme: AppThemeOption = AppThemeOption.NEO_DARK,
    val maxConsecutiveLosses: Int = 3
) {
    val themeName: String get() = appTheme.displayName
}

enum class EquityTimeframe(val label: String) {
    H1("1H"),
    D1("1D"),
    W1("1W"),
    M1("1M")
}
