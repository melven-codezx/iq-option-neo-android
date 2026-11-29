package com.iqoption.neo.domain.risk

import com.iqoption.neo.domain.model.TradeResult
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToLong

data class RiskGateResult(
    val allowed: Boolean,
    val reason: String
)

data class SessionRiskStats(
    val initialBalance: Double,
    val currentBalance: Double,
    val peakBalance: Double,
    val maxDrawdown: Double = 0.0,
    val tradesCount: Int = 0,
    val wins: Int = 0,
    val losses: Int = 0,
    val ties: Int = 0,
    val consecutiveLosses: Int = 0,
    val galeLevel: Int = 0,
    val accumulatedCycleLoss: Double = 0.0
) {
    val netProfit: Double
        get() = RiskManager.round2(currentBalance - initialBalance)

    val winRate: Double
        get() {
            val decided = wins + losses
            return if (decided == 0) 0.0 else (wins.toDouble() / decided) * 100.0
        }
}

/**
 * Motor de Gestão de Risco fiel ao relatório técnico:
 * - Payout mínimo (>= 84%)
 * - Stop-Loss (-20%) e Take-Profit (+25%) por sessão
 * - Circuit Breaker em 3 losses consecutivos
 * - Cooldown de 5 minutos por ativo após loss
 * - Martingale Inteligente com teto G2 calibrado pelo payout real
 */
class RiskManager(
    initialBalance: Double,
    val config: RiskConfig = RiskConfig()
) {
    private val assetCooldownUntilEpochSec = mutableMapOf<String, Long>()

    var stats: SessionRiskStats = SessionRiskStats(
        initialBalance = round2(initialBalance),
        currentBalance = round2(initialBalance),
        peakBalance = round2(initialBalance)
    )
        private set

    fun canTrade(payout: Double, asset: String? = null, nowEpochSec: Long = 0L): RiskGateResult {
        AccountSafetyGuard.enforceDemoOnly("PRACTICE")

        if (payout < config.minPayout) {
            return RiskGateResult(
                allowed = false,
                reason = "Payout (${(payout * 100).toInt()}%) abaixo do mínimo (${(config.minPayout * 100).toInt()}%)."
            )
        }
        if (stats.tradesCount >= config.maxTradesPerSession) {
            return RiskGateResult(
                allowed = false,
                reason = "Limite máximo de ${config.maxTradesPerSession} operações na sessão atingido."
            )
        }
        if (stats.consecutiveLosses >= config.maxConsecutiveLosses) {
            return RiskGateResult(
                allowed = false,
                reason = "Circuit breaker ativado (${stats.consecutiveLosses} perdas consecutivas)."
            )
        }

        val stopLossLimit = -round2(stats.initialBalance * config.stopLossPct)
        if (stats.netProfit <= stopLossLimit) {
            return RiskGateResult(
                allowed = false,
                reason = "Stop-Loss da sessão atingido ($${"%.2f".format(stats.netProfit)})."
            )
        }

        val takeProfitLimit = round2(stats.initialBalance * config.takeProfitPct)
        if (stats.netProfit >= takeProfitLimit) {
            return RiskGateResult(
                allowed = false,
                reason = "Stop-Win da sessão atingido (+$${"%.2f".format(stats.netProfit)})."
            )
        }

        if (asset != null && nowEpochSec > 0L) {
            val blockedUntil = assetCooldownUntilEpochSec[asset] ?: 0L
            if (nowEpochSec < blockedUntil) {
                val remaining = blockedUntil - nowEpochSec
                return RiskGateResult(
                    allowed = false,
                    reason = "Cooldown ativo para $asset (${remaining}s restantes)."
                )
            }
        }

        val nextStake = getStake(payout)
        if (nextStake > stats.currentBalance) {
            return RiskGateResult(
                allowed = false,
                reason = "Saldo DEMO insuficiente para stake calculado ($${"%.2f".format(nextStake)})."
            )
        }

        return RiskGateResult(allowed = true, reason = "OK")
    }

    fun getStake(payout: Double = config.minPayout): Double {
        if (!config.smartMartingale || stats.galeLevel == 0 || stats.accumulatedCycleLoss <= 0.0) {
            return round2(min(config.baseStake, stats.currentBalance))
        }

        val effectivePayout = max(payout, config.minPayout)
        val target = if (stats.galeLevel == 1) config.recoveryTargetProfit else config.recoveryTargetProfit * 0.5
        val needed = (stats.accumulatedCycleLoss + target) / effectivePayout
        val maxAllowed = round2(stats.currentBalance * config.maxStakePct)
        val clamped = min(max(needed, config.baseStake), maxAllowed)
        return round2(clamped)
    }

    fun recordResult(
        result: TradeResult,
        profitUsd: Double,
        asset: String,
        nowEpochSec: Long = 0L
    ) {
        val newBalance = round2(stats.currentBalance + profitUsd)
        val newPeak = max(stats.peakBalance, newBalance)
        val currentDd = round2(newPeak - newBalance)
        val newMaxDd = max(stats.maxDrawdown, currentDd)

        var wins = stats.wins
        var losses = stats.losses
        var ties = stats.ties
        var consecLosses = stats.consecutiveLosses
        var galeLevel = stats.galeLevel
        var cycleLoss = stats.accumulatedCycleLoss

        when (result) {
            TradeResult.WIN -> {
                wins += 1
                consecLosses = 0
                galeLevel = 0
                cycleLoss = 0.0
            }
            TradeResult.LOSS -> {
                losses += 1
                consecLosses += 1
                if (nowEpochSec > 0L) {
                    assetCooldownUntilEpochSec[asset] = nowEpochSec + config.assetCooldownSeconds
                }
                if (config.smartMartingale && config.maxGaleLevel > 0) {
                    if (galeLevel < config.maxGaleLevel) {
                        galeLevel += 1
                        cycleLoss = round2(cycleLoss + kotlin.math.abs(profitUsd))
                    } else {
                        // Teto G2 atingido: reseta ciclo para proteger a banca
                        galeLevel = 0
                        cycleLoss = 0.0
                    }
                }
            }
            TradeResult.TIE -> {
                ties += 1
            }
        }

        stats = stats.copy(
            currentBalance = newBalance,
            peakBalance = newPeak,
            maxDrawdown = newMaxDd,
            tradesCount = stats.tradesCount + 1,
            wins = wins,
            losses = losses,
            ties = ties,
            consecutiveLosses = consecLosses,
            galeLevel = galeLevel,
            accumulatedCycleLoss = cycleLoss
        )
    }

    companion object {
        fun round2(value: Double): Double = (value * 100.0).roundToLong() / 100.0
    }
}
