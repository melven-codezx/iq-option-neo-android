package com.iqoption.neo.domain.model

import kotlinx.serialization.Serializable

enum class BotExecutionState {
    IDLE,
    RUNNING,
    PAUSED,
    STOPPED_BY_RISK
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
    val themeName: String = "Neo Escuro",
    val maxConsecutiveLosses: Int = 3
)

enum class EquityTimeframe(val label: String) {
    H1("1H"),
    D1("1D"),
    W1("1W"),
    M1("1M")
}
