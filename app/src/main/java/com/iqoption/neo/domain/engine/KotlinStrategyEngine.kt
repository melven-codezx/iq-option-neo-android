package com.iqoption.neo.domain.engine

import com.iqoption.neo.domain.model.TradeDirection
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt

data class Candle(
    val fromSec: Long,
    val toSec: Long,
    val open: Double,
    val close: Double,
    val max: Double,
    val min: Double,
    val volume: Double = 0.0
)

data class StrategySignal(
    val strategyId: String,
    val strategyDisplayName: String,
    val direction: TradeDirection,
    val expirationMinutes: Int,
    val reason: String
)

data class WalkForwardSummary(
    val strategyId: String,
    val trades: Int,
    val wins: Int,
    val losses: Int,
    val winRate: Double,
    val netProfit: Double,
    val profitFactor: Double,
    val oosTrades: Int,
    val oosWinRate: Double,
    val oosNetProfit: Double,
    val score: Double
)

object TechnicalIndicators {
    fun ema(values: List<Double>, period: Int): List<Double?> {
        val out = MutableList<Double?>(values.size) { null }
        if (values.size < period || period <= 0) return out
        var sma = 0.0
        for (i in 0 until period) sma += values[i]
        sma /= period
        out[period - 1] = sma
        val k = 2.0 / (period + 1)
        var prev = sma
        for (i in period until values.size) {
            val v = values[i] * k + prev * (1.0 - k)
            out[i] = v
            prev = v
        }
        return out
    }

    fun rsi(values: List<Double>, period: Int = 14): List<Double?> {
        val out = MutableList<Double?>(values.size) { null }
        if (values.size <= period) return out
        var gainSum = 0.0
        var lossSum = 0.0
        for (i in 1..period) {
            val diff = values[i] - values[i - 1]
            if (diff >= 0) gainSum += diff else lossSum -= diff
        }
        var avgGain = gainSum / period
        var avgLoss = lossSum / period
        out[period] = if (avgLoss == 0.0) 100.0 else 100.0 - (100.0 / (1.0 + avgGain / avgLoss))
        for (i in (period + 1) until values.size) {
            val diff = values[i] - values[i - 1]
            val gain = if (diff > 0) diff else 0.0
            val loss = if (diff < 0) -diff else 0.0
            avgGain = (avgGain * (period - 1) + gain) / period
            avgLoss = (avgLoss * (period - 1) + loss) / period
            out[i] = if (avgLoss == 0.0) 100.0 else 100.0 - (100.0 / (1.0 + avgGain / avgLoss))
        }
        return out
    }

    fun bollingerBands(
        values: List<Double>,
        period: Int = 20,
        stdDevMult: Double = 2.0
    ): Triple<Double, Double, Double>? {
        if (values.size < period) return null
        val slice = values.subList(values.size - period, values.size)
        val mean = slice.average()
        var variance = 0.0
        for (v in slice) {
            val d = v - mean
            variance += d * d
        }
        val std = sqrt(variance / period)
        return Triple(mean + stdDevMult * std, mean, mean - stdDevMult * std)
    }

    fun atr(candles: List<Candle>, period: Int = 14): Double? {
        if (candles.size < period + 1) return null
        val start = candles.size - period
        var sum = 0.0
        for (i in start until candles.size) {
            val c = candles[i]
            val prevClose = candles[i - 1].close
            val tr = max(c.max - c.min, max(abs(c.max - prevClose), abs(c.min - prevClose)))
            sum += tr
        }
        return sum / period
    }

    fun stochasticK(candles: List<Candle>, period: Int = 14): Double? {
        if (candles.size < period) return null
        val slice = candles.subList(candles.size - period, candles.size)
        val highest = slice.maxOf { it.max }
        val lowest = slice.minOf { it.min }
        val span = highest - lowest
        if (span <= 0.0) return 50.0
        return ((candles.last().close - lowest) / span) * 100.0
    }
}

object KotlinStrategyEngine {

    fun analyze(
        strategyId: String,
        candles: List<Candle>,
        expirationMinutes: Int
    ): StrategySignal? = when (strategyId) {
        "pinbar_trend" -> analyzePinBarTrend(candles, expirationMinutes)
        "bollinger_rsi_reversal" -> analyzeBollingerRsi(candles, expirationMinutes)
        "mhi_trend_filtered" -> analyzeMhiTrend(candles, expirationMinutes)
        "m5_big_body_exhaustion" -> analyzeM5Exhaustion(candles, expirationMinutes)
        "ema_pullback_trend" -> analyzeEmaPullback(candles, expirationMinutes)
        "rsi_stoch_bb_confluence" -> analyzeRsiStochBb(candles, expirationMinutes)
        else -> null
    }

    private fun analyzePinBarTrend(candles: List<Candle>, expMin: Int): StrategySignal? {
        if (candles.size < 60) return null
        val closes = candles.map { it.close }
        val e21 = TechnicalIndicators.ema(closes, 21)
        val e50 = TechnicalIndicators.ema(closes, 50)
        val ema21 = e21.lastOrNull() ?: return null
        val ema50 = e50.lastOrNull() ?: return null
        val atrVal = TechnicalIndicators.atr(candles, 14) ?: return null
        val last = candles.last()
        val rng = last.max - last.min
        if (rng < atrVal * 0.7 || rng <= 0.0) return null

        val body = abs(last.close - last.open)
        val upperWick = last.max - max(last.open, last.close)
        val lowerWick = min(last.open, last.close) - last.min

        if (ema21 > ema50 && (lowerWick / rng) >= 0.60 && body <= rng * 0.35 && last.min <= ema21 && last.close > ema21) {
            val pct = ((lowerWick / rng) * 100).toInt()
            return StrategySignal(
                strategyId = "pinbar_trend",
                strategyDisplayName = "PinBar Trend",
                direction = TradeDirection.CALL,
                expirationMinutes = expMin,
                reason = "PinBar alta na EMA21>EMA50 (pavio inf $pct%)"
            )
        }
        if (ema21 < ema50 && (upperWick / rng) >= 0.60 && body <= rng * 0.35 && last.max >= ema21 && last.close < ema21) {
            val pct = ((upperWick / rng) * 100).toInt()
            return StrategySignal(
                strategyId = "pinbar_trend",
                strategyDisplayName = "PinBar Trend",
                direction = TradeDirection.PUT,
                expirationMinutes = expMin,
                reason = "PinBar baixa na EMA21<EMA50 (pavio sup $pct%)"
            )
        }
        return null
    }

    private fun analyzeBollingerRsi(candles: List<Candle>, expMin: Int): StrategySignal? {
        if (candles.size < 30) return null
        val closes = candles.map { it.close }
        val bb = TechnicalIndicators.bollingerBands(closes, 20, 2.0) ?: return null
        val rsiVal = TechnicalIndicators.rsi(closes, 14).lastOrNull() ?: return null
        val last = candles.last()
        val rng = last.max - last.min
        if (rng <= 0.0) return null
        val upperWick = last.max - max(last.open, last.close)
        val lowerWick = min(last.open, last.close) - last.min

        if (last.close <= bb.third && rsiVal <= 30.0 && lowerWick >= rng * 0.25) {
            return StrategySignal(
                strategyId = "bollinger_rsi_reversal",
                strategyDisplayName = "Bollinger + RSI Reversal",
                direction = TradeDirection.CALL,
                expirationMinutes = expMin,
                reason = "Sobrevenda BB inf + RSI=${"%.1f".format(rsiVal)}"
            )
        }
        if (last.close >= bb.first && rsiVal >= 70.0 && upperWick >= rng * 0.25) {
            return StrategySignal(
                strategyId = "bollinger_rsi_reversal",
                strategyDisplayName = "Bollinger + RSI Reversal",
                direction = TradeDirection.PUT,
                expirationMinutes = expMin,
                reason = "Sobrecompra BB sup + RSI=${"%.1f".format(rsiVal)}"
            )
        }
        return null
    }

    private fun analyzeMhiTrend(candles: List<Candle>, expMin: Int): StrategySignal? {
        if (candles.size < 60) return null
        val last = candles.last()
        val minute = ((last.toSec / 60L) % 60L).toInt()
        if (minute % 5 != 0) return null

        val closes = candles.map { it.close }
        val ema21 = TechnicalIndicators.ema(closes, 21).lastOrNull() ?: return null
        val ema50 = TechnicalIndicators.ema(closes, 50).lastOrNull() ?: return null
        val block = candles.takeLast(3)
        val greens = block.count { it.close > it.open }
        val reds = block.count { it.close < it.open }
        if (greens + reds < 3) return null

        val minority = if (greens < reds) TradeDirection.CALL else TradeDirection.PUT
        if (minority == TradeDirection.CALL && ema21 > ema50) {
            return StrategySignal(
                strategyId = "mhi_trend_filtered",
                strategyDisplayName = "MHI Trend Filtered",
                direction = TradeDirection.CALL,
                expirationMinutes = expMin,
                reason = "Minoria MHI CALL alinhada EMA21>EMA50"
            )
        }
        if (minority == TradeDirection.PUT && ema21 < ema50) {
            return StrategySignal(
                strategyId = "mhi_trend_filtered",
                strategyDisplayName = "MHI Trend Filtered",
                direction = TradeDirection.PUT,
                expirationMinutes = expMin,
                reason = "Minoria MHI PUT alinhada EMA21<EMA50"
            )
        }
        return null
    }

    private fun analyzeM5Exhaustion(candles: List<Candle>, expMin: Int): StrategySignal? {
        if (candles.size < 25) return null
        val prev = candles.subList(candles.size - 21, candles.size - 1)
        val avgRange = prev.map { it.max - it.min }.average()
        if (avgRange <= 0.0) return null
        val last = candles.last()
        val body = abs(last.close - last.open)
        if (body < avgRange * 2.0) return null
        val dir = if (last.close > last.open) TradeDirection.PUT else TradeDirection.CALL
        return StrategySignal(
            strategyId = "m5_big_body_exhaustion",
            strategyDisplayName = "M5 BigBody Exhaustion",
            direction = dir,
            expirationMinutes = max(5, expMin),
            reason = "Exaustão M5 corpo ${"%.1f".format(body / avgRange)}x média"
        )
    }

    private fun analyzeEmaPullback(candles: List<Candle>, expMin: Int): StrategySignal? {
        if (candles.size < 60) return null
        val closes = candles.map { it.close }
        val e9 = TechnicalIndicators.ema(closes, 9)
        val e21 = TechnicalIndicators.ema(closes, 21)
        val e50 = TechnicalIndicators.ema(closes, 50)
        val ema9 = e9.lastOrNull() ?: return null
        val ema21 = e21.lastOrNull() ?: return null
        val ema50 = e50.lastOrNull() ?: return null
        val ema50Prev = e50[e50.size - 6] ?: return null
        val rsiVal = TechnicalIndicators.rsi(closes, 14).lastOrNull() ?: return null
        val last = candles.last()

        if (ema9 > ema21 && ema21 > ema50 && ema50 > ema50Prev && last.min <= ema9 && last.close > ema9 && rsiVal in 45.0..65.0) {
            return StrategySignal(
                strategyId = "ema_pullback_trend",
                strategyDisplayName = "EMA Pullback Trend",
                direction = TradeDirection.CALL,
                expirationMinutes = expMin,
                reason = "Pullback EMA9 em alta, RSI=${"%.1f".format(rsiVal)}"
            )
        }
        if (ema9 < ema21 && ema21 < ema50 && ema50 < ema50Prev && last.max >= ema9 && last.close < ema9 && rsiVal in 35.0..55.0) {
            return StrategySignal(
                strategyId = "ema_pullback_trend",
                strategyDisplayName = "EMA Pullback Trend",
                direction = TradeDirection.PUT,
                expirationMinutes = expMin,
                reason = "Pullback EMA9 em baixa, RSI=${"%.1f".format(rsiVal)}"
            )
        }
        return null
    }

    private fun analyzeRsiStochBb(candles: List<Candle>, expMin: Int): StrategySignal? {
        if (candles.size < 30) return null
        val closes = candles.map { it.close }
        val bb = TechnicalIndicators.bollingerBands(closes, 20, 2.0) ?: return null
        val rsi7 = TechnicalIndicators.rsi(closes, 7).lastOrNull() ?: return null
        val stochK = TechnicalIndicators.stochasticK(candles, 14) ?: return null
        val last = candles.last()

        if (last.close < bb.third && rsi7 <= 25.0 && stochK <= 20.0) {
            return StrategySignal(
                strategyId = "rsi_stoch_bb_confluence",
                strategyDisplayName = "RSI + Stoch + BB",
                direction = TradeDirection.CALL,
                expirationMinutes = expMin,
                reason = "Confluência CALL: BB inf + RSI7=${"%.1f".format(rsi7)} + Stoch=${"%.1f".format(stochK)}"
            )
        }
        if (last.close > bb.first && rsi7 >= 75.0 && stochK >= 80.0) {
            return StrategySignal(
                strategyId = "rsi_stoch_bb_confluence",
                strategyDisplayName = "RSI + Stoch + BB",
                direction = TradeDirection.PUT,
                expirationMinutes = expMin,
                reason = "Confluência PUT: BB sup + RSI7=${"%.1f".format(rsi7)} + Stoch=${"%.1f".format(stochK)}"
            )
        }
        return null
    }

    fun evaluateWalkForward(
        strategyId: String,
        candles: List<Candle>,
        payout: Double,
        candleMinutes: Int = 1
    ): WalkForwardSummary? {
        if (candles.size < 100) return null
        val splitIdx = (candles.size * 0.70).toInt()
        val expMin = if (strategyId == "m5_big_body_exhaustion") 5 else candleMinutes
        val expCandles = max(1, expMin / max(1, candleMinutes))

        var wins = 0
        var losses = 0
        var grossWin = 0.0
        var grossLoss = 0.0
        var oosWins = 0
        var oosLosses = 0
        var oosPnl = 0.0

        var i = 60
        while (i + expCandles < candles.size) {
            val windowStart = max(0, i - 140)
            val window = candles.subList(windowStart, i + 1)
            val sig = analyze(strategyId, window, expMin)
            if (sig != null) {
                val entry = candles[i + 1].open
                val exit = candles[i + expCandles].close
                val won = (sig.direction == TradeDirection.CALL && exit > entry) ||
                    (sig.direction == TradeDirection.PUT && exit < entry)
                val tied = exit == entry
                if (!tied) {
                    val pnl = if (won) payout else -1.0
                    if (won) {
                        wins += 1
                        grossWin += payout
                    } else {
                        losses += 1
                        grossLoss += 1.0
                    }
                    if (i >= splitIdx) {
                        if (won) oosWins += 1 else oosLosses += 1
                        oosPnl += pnl
                    }
                    i += expCandles
                    continue
                }
            }
            i += 1
        }

        val total = wins + losses
        val oosTotal = oosWins + oosLosses
        if (total < 6 || oosTotal < 2) return null

        val wr = (wins.toDouble() / total) * 100.0
        val oosWr = (oosWins.toDouble() / oosTotal) * 100.0
        val net = grossWin - grossLoss
        val pf = if (grossLoss == 0.0) 9.99 else grossWin / grossLoss

        val minPf = if (strategyId == "ema_pullback_trend") 1.50 else 1.15
        val minOos = if (strategyId == "ema_pullback_trend") 65.0 else 55.0

        if (wr < 55.0 || oosWr < minOos || net <= 0.0 || oosPnl <= 0.0 || pf < minPf) {
            return null
        }

        val bonus = when (strategyId) {
            "pinbar_trend" -> 4.0
            "bollinger_rsi_reversal" -> 2.5
            "m5_big_body_exhaustion" -> 2.0
            "mhi_trend_filtered", "rsi_stoch_bb_confluence" -> 1.5
            "ema_pullback_trend" -> -2.0
            else -> 0.0
        }
        val score = (oosWr * 0.6 + wr * 0.4) + pf * 5.0 + bonus

        return WalkForwardSummary(
            strategyId = strategyId,
            trades = total,
            wins = wins,
            losses = losses,
            winRate = wr,
            netProfit = net,
            profitFactor = pf,
            oosTrades = oosTotal,
            oosWinRate = oosWr,
            oosNetProfit = oosPnl,
            score = score
        )
    }
}
