package com.iqoption.neo.domain.risk

data class RiskConfig(
    val baseStake: Double = 1.00,
    val minPayout: Double = 0.84,
    val stopLossPct: Double = 0.20,
    val takeProfitPct: Double = 0.25,
    val maxConsecutiveLosses: Int = 3,
    val maxTradesPerSession: Int = 10,
    val smartMartingale: Boolean = true,
    val maxGaleLevel: Int = 2,
    val recoveryTargetProfit: Double = 0.40,
    val maxStakePct: Double = 0.12,
    val assetCooldownSeconds: Long = 300L
)
