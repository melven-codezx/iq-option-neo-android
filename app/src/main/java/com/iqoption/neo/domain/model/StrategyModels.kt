package com.iqoption.neo.domain.model

enum class StrategyTier {
    PRIORITY,
    ACTIVE,
    RESTRICTED
}

data class TradingStrategyInfo(
    val id: String,
    val displayName: String,
    val subtitle: String,
    val winRatePct: Double,
    val totalTrades: Int,
    val wins: Int,
    val losses: Int,
    val netProfitUsd: Double,
    val minProfitFactor: Double,
    val minOosWinRate: Double,
    val tier: StrategyTier,
    val isEnabled: Boolean,
    val isBestStrategy: Boolean,
    val accentHex: Long,
    val sparkline: List<Float>,
    val description: String
)
