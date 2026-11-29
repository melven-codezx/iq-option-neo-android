package com.iqoption.neo.domain.model

import kotlinx.serialization.Serializable

@Serializable
enum class TradeDirection {
    CALL,
    PUT
}

@Serializable
enum class TradeResult {
    WIN,
    LOSS,
    TIE
}

@Serializable
data class TradeRecord(
    val id: Long,
    val timestampLabel: String,
    val epochMillis: Long,
    val asset: String,
    val timeframeMinutes: Int,
    val strategyId: String,
    val strategyDisplayName: String,
    val direction: TradeDirection,
    val stakeUsd: Double,
    val galeLevel: Int,
    val payout: Double,
    val result: TradeResult,
    val profitUsd: Double,
    val balanceAfterUsd: Double,
    val reason: String
)
