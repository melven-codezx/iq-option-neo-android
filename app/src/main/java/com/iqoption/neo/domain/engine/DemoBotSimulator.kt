package com.iqoption.neo.domain.engine

import com.iqoption.neo.domain.model.BotSettings
import com.iqoption.neo.domain.model.TradeDirection
import com.iqoption.neo.domain.model.TradeRecord
import com.iqoption.neo.domain.model.TradeResult
import com.iqoption.neo.domain.model.TradingStrategyInfo
import com.iqoption.neo.domain.risk.RiskConfig
import com.iqoption.neo.domain.risk.RiskManager
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.random.Random

data class SimulatedAssetCandidate(
    val asset: String,
    val payout: Double,
    val timeframeMinutes: Int
)

/**
 * Simulador autônomo fiel ao Walk-Forward + RiskManager do relatório técnico.
 * Executa apenas em conta DEMO simulada, respeitando payout mínimo, cooldown,
 * circuit breaker e Smart Capped Martingale até G2.
 */
class DemoBotSimulator(
    private val random: Random = Random.Default
) {
    private val otcWatchlist = listOf(
        SimulatedAssetCandidate("GOOGLE-OTC", 0.85, 1),
        SimulatedAssetCandidate("MSFT/AAPL-OTC", 0.84, 1),
        SimulatedAssetCandidate("EURUSD-OTC", 0.84, 1),
        SimulatedAssetCandidate("GBPJPY-OTC", 0.86, 5),
        SimulatedAssetCandidate("USDZAR-OTC", 0.84, 1),
        SimulatedAssetCandidate("NZDUSD-OTC", 0.86, 5),
        SimulatedAssetCandidate("XAUUSD-OTC", 0.85, 1),
        SimulatedAssetCandidate("US30/JP225-OTC", 0.84, 1)
    )

    fun createRiskManager(currentBalance: Double, settings: BotSettings): RiskManager {
        return RiskManager(
            initialBalance = currentBalance,
            config = RiskConfig(
                baseStake = settings.baseStakeUsd,
                minPayout = settings.minPayout,
                stopLossPct = settings.stopLossPct,
                takeProfitPct = settings.takeProfitPct,
                maxConsecutiveLosses = settings.maxConsecutiveLosses,
                maxTradesPerSession = 10,
                smartMartingale = settings.smartMartingaleEnabled,
                maxGaleLevel = settings.maxGaleLevel
            )
        )
    }

    fun pickQualifiedPair(
        enabledStrategies: List<TradingStrategyInfo>,
        defaultTicketMinutes: Int
    ): Pair<SimulatedAssetCandidate, TradingStrategyInfo> {
        val pool = enabledStrategies.ifEmpty { SeedTradeData.initialStrategies() }
        // Prioriza estratégias com melhor desempenho histórico (PinBar Trend / Bollinger+RSI)
        val weighted = buildList {
            pool.forEach { s ->
                val weight = when (s.id) {
                    "pinbar_trend" -> 5
                    "bollinger_rsi_reversal" -> 3
                    "mhi_trend_filtered", "m5_big_body_exhaustion" -> 2
                    else -> 1
                }
                repeat(weight) { add(s) }
            }
        }
        val strategy = weighted[random.nextInt(weighted.size)]
        val baseAsset = otcWatchlist[random.nextInt(otcWatchlist.size)]
        val tf = if (strategy.id == "m5_big_body_exhaustion") 5 else defaultTicketMinutes
        return baseAsset.copy(timeframeMinutes = tf) to strategy
    }

    fun executeSimulatedTrade(
        nextTradeId: Long,
        riskManager: RiskManager,
        candidate: SimulatedAssetCandidate,
        strategy: TradingStrategyInfo,
        nowEpochSec: Long
    ): TradeRecord? {
        val gate = riskManager.canTrade(
            payout = candidate.payout,
            asset = candidate.asset,
            nowEpochSec = nowEpochSec
        )
        if (!gate.allowed) return null

        val galeLevel = riskManager.stats.galeLevel
        val stake = riskManager.getStake(candidate.payout)
        val direction = if (random.nextBoolean()) TradeDirection.CALL else TradeDirection.PUT

        // Probabilidade calibrada pela taxa empírica da estratégia
        val winProb = when (strategy.id) {
            "pinbar_trend" -> 0.78
            "bollinger_rsi_reversal" -> 0.70
            "m5_big_body_exhaustion" -> 0.66
            "mhi_trend_filtered" -> 0.62
            else -> 0.57
        }
        val isWin = random.nextDouble() < winProb
        val result = if (isWin) TradeResult.WIN else TradeResult.LOSS
        val profit = if (isWin) {
            RiskManager.round2(stake * candidate.payout)
        } else {
            RiskManager.round2(-stake)
        }

        riskManager.recordResult(
            result = result,
            profitUsd = profit,
            asset = candidate.asset,
            nowEpochSec = nowEpochSec
        )

        val formatter = SimpleDateFormat("HH:mm", Locale.getDefault())
        val timeLabel = formatter.format(Date(nowEpochSec * 1000L))
        val reason = if (isWin) {
            "Sinal DEMO confirmado (${strategy.displayName}, G$galeLevel)"
        } else {
            "Reversão adversa no fechamento (${strategy.displayName}, G$galeLevel)"
        }

        return TradeRecord(
            id = nextTradeId,
            timestampLabel = timeLabel,
            epochMillis = nowEpochSec * 1000L,
            asset = candidate.asset,
            timeframeMinutes = candidate.timeframeMinutes,
            strategyId = strategy.id,
            strategyDisplayName = strategy.displayName,
            direction = direction,
            stakeUsd = stake,
            galeLevel = galeLevel,
            payout = candidate.payout,
            result = result,
            profitUsd = profit,
            balanceAfterUsd = riskManager.stats.currentBalance,
            reason = reason
        )
    }
}
