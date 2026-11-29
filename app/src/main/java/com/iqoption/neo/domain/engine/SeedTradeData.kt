package com.iqoption.neo.domain.engine

import com.iqoption.neo.domain.model.NewsArtType
import com.iqoption.neo.domain.model.NewsArticle
import com.iqoption.neo.domain.model.NewsCategory
import com.iqoption.neo.domain.model.StrategyTier
import com.iqoption.neo.domain.model.TradeDirection
import com.iqoption.neo.domain.model.TradeRecord
import com.iqoption.neo.domain.model.TradeResult
import com.iqoption.neo.domain.model.TradingStrategyInfo

object SeedTradeData {

    const val INITIAL_REPORT_BALANCE = 43.88

    fun initialStrategies(): List<TradingStrategyInfo> = listOf(
        TradingStrategyInfo(
            id = "pinbar_trend",
            displayName = "PinBar Trend",
            subtitle = "Pavio ≥60% + EMA21/50 + Filtro ATR",
            winRatePct = 100.0,
            totalTrades = 8,
            wins = 8,
            losses = 0,
            netProfitUsd = 8.99,
            minProfitFactor = 1.15,
            minOosWinRate = 55.0,
            tier = StrategyTier.PRIORITY,
            isEnabled = true,
            isBestStrategy = true,
            accentHex = 0xFF8B5CF6,
            sparkline = listOf(0.2f, 0.35f, 0.42f, 0.60f, 0.72f, 0.85f, 1.0f),
            description = "Líder absoluta ao vivo (8W/0L). Opera rejeições de pavio ≥60% tocando a EMA21 alinhada com EMA50."
        ),
        TradingStrategyInfo(
            id = "bollinger_rsi_reversal",
            displayName = "Bollinger + RSI Reversal",
            subtitle = "BB(20,2) + RSI(14) + Rejeição de Pavio",
            winRatePct = 100.0,
            totalTrades = 1,
            wins = 1,
            losses = 0,
            netProfitUsd = 0.84,
            minProfitFactor = 1.15,
            minOosWinRate = 55.0,
            tier = StrategyTier.PRIORITY,
            isEnabled = true,
            isBestStrategy = false,
            accentHex = 0xFF0EA5E9,
            sparkline = listOf(0.35f, 0.45f, 0.50f, 0.62f, 0.75f, 0.80f, 0.92f),
            description = "Reversão de exaustão nas bandas de Bollinger com confirmação de sobrecompra/sobrevenda no RSI."
        ),
        TradingStrategyInfo(
            id = "mhi_trend_filtered",
            displayName = "MHI Trend Filtered",
            subtitle = "Minoria bloco 5m + Filtro EMA21/50",
            winRatePct = 60.0,
            totalTrades = 5,
            wins = 3,
            losses = 2,
            netProfitUsd = 0.55,
            minProfitFactor = 1.15,
            minOosWinRate = 55.0,
            tier = StrategyTier.ACTIVE,
            isEnabled = true,
            isBestStrategy = false,
            accentHex = 0xFF6366F1,
            sparkline = listOf(0.45f, 0.55f, 0.48f, 0.60f, 0.65f, 0.62f, 0.70f),
            description = "Lógica probabilística de blocos M5 operando apenas a favor da tendência macro."
        ),
        TradingStrategyInfo(
            id = "m5_big_body_exhaustion",
            displayName = "M5 BigBody Exhaustion",
            subtitle = "Corpo ≥2.0x média 20 velas M5",
            winRatePct = 66.7,
            totalTrades = 0,
            wins = 0,
            losses = 0,
            netProfitUsd = 0.00,
            minProfitFactor = 1.15,
            minOosWinRate = 55.0,
            tier = StrategyTier.ACTIVE,
            isEnabled = true,
            isBestStrategy = false,
            accentHex = 0xFFF59E0B,
            sparkline = listOf(0.40f, 0.44f, 0.55f, 0.52f, 0.68f, 0.71f, 0.76f),
            description = "Reversão estatística imediata após velas M5 anômalas de exaustão em OTC."
        ),
        TradingStrategyInfo(
            id = "ema_pullback_trend",
            displayName = "EMA Pullback Trend",
            subtitle = "EMA 9/21/50 + Inclinação 5 velas",
            winRatePct = 55.6,
            totalTrades = 18,
            wins = 10,
            losses = 8,
            netProfitUsd = 0.48,
            minProfitFactor = 1.50,
            minOosWinRate = 65.0,
            tier = StrategyTier.RESTRICTED,
            isEnabled = true,
            isBestStrategy = false,
            accentHex = 0xFF06B6D4,
            sparkline = listOf(0.40f, 0.58f, 0.72f, 0.48f, 0.52f, 0.55f, 0.56f),
            description = "Restrita após análise empírica: exige Profit Factor ≥ 1.50 e OOS WR ≥ 65% no Walk-Forward."
        ),
        TradingStrategyInfo(
            id = "rsi_stoch_bb_confluence",
            displayName = "RSI + Stoch + BB Confluence",
            subtitle = "Confluência Tripla BB + RSI(7) + StochK(14)",
            winRatePct = 33.3,
            totalTrades = 6,
            wins = 2,
            losses = 4,
            netProfitUsd = -1.20,
            minProfitFactor = 1.15,
            minOosWinRate = 55.0,
            tier = StrategyTier.ACTIVE,
            isEnabled = true,
            isBestStrategy = false,
            accentHex = 0xFFEF4444,
            sparkline = listOf(0.65f, 0.58f, 0.45f, 0.52f, 0.40f, 0.36f, 0.34f),
            description = "Alta seletividade M5 (62.5% em validação cega), monitorada para ajuste fino em OTC."
        )
    )

    fun initialAuditedTrades(): List<TradeRecord> {
        data class Raw(
            val id: Long,
            val ts: String,
            val asset: String,
            val tf: Int,
            val strat: String,
            val stratName: String,
            val dir: TradeDirection,
            val stake: Double,
            val gale: Int,
            val payout: Double,
            val res: TradeResult,
            val pnl: Double,
            val bal: Double
        )

        val raw = listOf(
            Raw(1, "05:41", "GOOGLE-OTC", 1, "mhi_trend_filtered", "MHI Trend Filtered", TradeDirection.CALL, 1.00, 0, 0.85, TradeResult.WIN, 0.85, 44.73),
            Raw(2, "05:57", "NZDUSD-OTC", 5, "ema_pullback_trend", "EMA Pullback Trend", TradeDirection.PUT, 1.00, 0, 0.86, TradeResult.LOSS, -1.00, 43.73),
            Raw(3, "05:59", "US30/JP225-OTC", 1, "ema_pullback_trend", "EMA Pullback Trend", TradeDirection.PUT, 1.00, 0, 0.84, TradeResult.WIN, 0.84, 44.57),
            Raw(4, "06:05", "NZDUSD-OTC", 5, "ema_pullback_trend", "EMA Pullback Trend", TradeDirection.PUT, 1.00, 0, 0.86, TradeResult.WIN, 0.86, 45.43),
            Raw(5, "06:06", "GOOGLE-OTC", 1, "mhi_trend_filtered", "MHI Trend Filtered", TradeDirection.CALL, 1.00, 0, 0.85, TradeResult.WIN, 0.85, 46.28),
            Raw(6, "06:19", "META/GOOGLE-OTC", 1, "ema_pullback_trend", "EMA Pullback Trend", TradeDirection.CALL, 1.00, 0, 0.84, TradeResult.WIN, 0.84, 47.12),
            Raw(7, "06:21", "GOOGLE-OTC", 1, "mhi_trend_filtered", "MHI Trend Filtered", TradeDirection.CALL, 1.00, 0, 0.85, TradeResult.WIN, 0.85, 47.97),
            Raw(8, "06:22", "US30/JP225-OTC", 1, "ema_pullback_trend", "EMA Pullback Trend", TradeDirection.PUT, 1.00, 0, 0.84, TradeResult.WIN, 0.84, 48.81),
            Raw(9, "06:26", "META/GOOGLE-OTC", 1, "ema_pullback_trend", "EMA Pullback Trend", TradeDirection.CALL, 1.00, 0, 0.84, TradeResult.LOSS, -1.00, 47.81),
            Raw(10, "06:29", "US30/JP225-OTC", 1, "ema_pullback_trend", "EMA Pullback Trend", TradeDirection.PUT, 1.00, 0, 0.84, TradeResult.WIN, 0.84, 48.65),
            Raw(11, "06:35", "NZDUSD-OTC", 5, "ema_pullback_trend", "EMA Pullback Trend", TradeDirection.PUT, 1.00, 0, 0.86, TradeResult.WIN, 0.86, 49.51),
            Raw(12, "06:39", "NZDUSD-OTC", 1, "ema_pullback_trend", "EMA Pullback Trend", TradeDirection.PUT, 1.00, 0, 0.86, TradeResult.WIN, 0.86, 50.37),
            Raw(13, "07:03", "NVDA/AMD-OTC", 1, "ema_pullback_trend", "EMA Pullback Trend", TradeDirection.PUT, 1.00, 0, 0.84, TradeResult.LOSS, -1.00, 49.37),
            Raw(14, "07:04", "US30/JP225-OTC", 1, "ema_pullback_trend", "EMA Pullback Trend", TradeDirection.CALL, 1.00, 0, 0.84, TradeResult.LOSS, -1.00, 48.37),
            Raw(15, "07:06", "GOOGLE-OTC", 1, "mhi_trend_filtered", "MHI Trend Filtered", TradeDirection.CALL, 1.00, 0, 0.85, TradeResult.LOSS, -1.00, 47.37),
            Raw(16, "14:59", "USDCHF-OTC", 1, "rsi_stoch_bb_confluence", "RSI + Stoch + BB", TradeDirection.PUT, 1.00, 0, 0.84, TradeResult.LOSS, -1.00, 46.37),
            Raw(17, "15:01", "XAUUSD-OTC", 1, "ema_pullback_trend", "EMA Pullback Trend", TradeDirection.CALL, 1.00, 0, 0.85, TradeResult.LOSS, -1.00, 45.37),
            Raw(18, "15:09", "XAUUSD-OTC", 1, "ema_pullback_trend", "EMA Pullback Trend", TradeDirection.PUT, 1.00, 0, 0.85, TradeResult.WIN, 0.85, 46.22),
            Raw(19, "15:11", "EURUSD-OTC", 1, "pinbar_trend", "PinBar Trend", TradeDirection.PUT, 1.00, 0, 0.84, TradeResult.WIN, 0.84, 47.06),
            Raw(20, "15:12", "XAUUSD-OTC", 1, "ema_pullback_trend", "EMA Pullback Trend", TradeDirection.PUT, 1.00, 0, 0.85, TradeResult.WIN, 0.85, 47.91),
            Raw(21, "03:35", "USDZAR-OTC", 1, "bollinger_rsi_reversal", "Bollinger + RSI", TradeDirection.CALL, 1.00, 0, 0.84, TradeResult.WIN, 0.84, 48.75),
            Raw(22, "03:36", "EURGBP-OTC", 1, "mhi_trend_filtered", "MHI Trend Filtered", TradeDirection.PUT, 1.00, 0, 0.86, TradeResult.LOSS, -1.00, 47.75),
            Raw(23, "03:38", "GOOGLE-OTC", 1, "pinbar_trend", "PinBar Trend", TradeDirection.PUT, 1.65, 1, 0.85, TradeResult.WIN, 1.40, 49.15),
            Raw(24, "03:42", "GOOGLE-OTC", 1, "pinbar_trend", "PinBar Trend", TradeDirection.PUT, 1.00, 0, 0.85, TradeResult.WIN, 0.85, 50.00),
            Raw(25, "03:50", "GBPJPY-OTC", 5, "pinbar_trend", "PinBar Trend", TradeDirection.PUT, 1.00, 0, 0.86, TradeResult.WIN, 0.86, 50.86),
            Raw(26, "03:52", "XAU/XAG-OTC", 1, "ema_pullback_trend", "EMA Pullback Trend", TradeDirection.PUT, 1.00, 0, 0.84, TradeResult.WIN, 0.84, 51.70),
            Raw(27, "04:42", "NFLX/AMZN-OTC", 1, "ema_pullback_trend", "EMA Pullback Trend", TradeDirection.CALL, 1.00, 0, 0.84, TradeResult.LOSS, -1.00, 50.70),
            Raw(28, "04:49", "GOOGLE-OTC", 1, "pinbar_trend", "PinBar Trend", TradeDirection.CALL, 1.65, 1, 0.85, TradeResult.WIN, 1.40, 52.10),
            Raw(29, "04:50", "NFLX/AMZN-OTC", 1, "ema_pullback_trend", "EMA Pullback Trend", TradeDirection.CALL, 1.00, 0, 0.84, TradeResult.LOSS, -1.00, 51.10),
            Raw(30, "04:52", "EURJPY-OTC", 1, "rsi_stoch_bb_confluence", "RSI + Stoch + BB", TradeDirection.CALL, 1.67, 1, 0.84, TradeResult.WIN, 1.40, 52.50),
            Raw(31, "04:54", "XAU/XAG-OTC", 1, "ema_pullback_trend", "EMA Pullback Trend", TradeDirection.PUT, 1.00, 0, 0.84, TradeResult.LOSS, -1.00, 51.50),
            Raw(32, "04:55", "GOOGLE-OTC", 1, "pinbar_trend", "PinBar Trend", TradeDirection.PUT, 1.65, 1, 0.85, TradeResult.WIN, 1.40, 52.90),
            Raw(33, "05:05", "EURJPY-OTC", 1, "rsi_stoch_bb_confluence", "RSI + Stoch + BB", TradeDirection.CALL, 1.00, 0, 0.84, TradeResult.LOSS, -1.00, 51.90),
            Raw(34, "05:20", "MSFT/AAPL-OTC", 1, "pinbar_trend", "PinBar Trend", TradeDirection.PUT, 1.00, 0, 0.84, TradeResult.WIN, 0.84, 52.74),
            Raw(35, "05:25", "META/GOOGLE-OTC", 5, "rsi_stoch_bb_confluence", "RSI + Stoch + BB", TradeDirection.PUT, 1.00, 0, 0.84, TradeResult.LOSS, -1.00, 51.74),
            Raw(36, "05:30", "NVDA/AMD-OTC", 5, "rsi_stoch_bb_confluence", "RSI + Stoch + BB", TradeDirection.CALL, 1.67, 1, 0.84, TradeResult.WIN, 1.40, 53.14),
            Raw(37, "05:35", "META/GOOGLE-OTC", 5, "rsi_stoch_bb_confluence", "RSI + Stoch + BB", TradeDirection.PUT, 1.00, 0, 0.84, TradeResult.LOSS, -1.00, 52.14),
            Raw(38, "05:40", "MSFT/AAPL-OTC", 1, "pinbar_trend", "PinBar Trend", TradeDirection.PUT, 1.67, 1, 0.84, TradeResult.WIN, 1.40, 53.54)
        )

        val baseEpoch = 1795930860000L
        return raw.map { r ->
            TradeRecord(
                id = r.id,
                timestampLabel = r.ts,
                epochMillis = baseEpoch + r.id * 180_000L,
                asset = r.asset,
                timeframeMinutes = r.tf,
                strategyId = r.strat,
                strategyDisplayName = r.stratName,
                direction = r.dir,
                stakeUsd = r.stake,
                galeLevel = r.gale,
                payout = r.payout,
                result = r.res,
                profitUsd = r.pnl,
                balanceAfterUsd = r.bal,
                reason = "Execução DEMO auditada (${r.stratName}, G${r.gale})"
            )
        }.reversed() // Mais recente primeiro na interface
    }

    fun initialNews(): List<NewsArticle> = listOf(
        NewsArticle(
            id = "n1",
            category = NewsCategory.ECONOMICS,
            title = "Fed mantém juros e sinaliza cautela para 2026",
            summary = "Ata do FOMC reforça postura dependente de dados, elevando volatilidade em pares USD e índices OTC.",
            timeAgo = "Há 2h",
            currencyTag = "USD",
            artType = NewsArtType.US_FED
        ),
        NewsArticle(
            id = "n2",
            category = NewsCategory.FOREX,
            title = "Euro reage a novos dados da economia da zona euro",
            summary = "PMI industrial acima das projeções dá suporte ao EURUSD e EURJPY nas janelas de M1 e M5.",
            timeAgo = "Há 3h",
            currencyTag = "EUR",
            artType = NewsArtType.EURO_ZONE
        ),
        NewsArticle(
            id = "n3",
            category = NewsCategory.MARKET,
            title = "Ouro mantém alta com incerteza global",
            summary = "XAUUSD e XAU/XAG-OTC registram liquidez elevada e pavios de rejeição favoráveis ao PinBar Trend.",
            timeAgo = "Há 4h",
            currencyTag = "XAU",
            artType = NewsArtType.GOLD_BULLION
        ),
        NewsArticle(
            id = "n4",
            category = NewsCategory.MARKET,
            title = "Big Techs lideram volume em pares sintéticos OTC",
            summary = "GOOGLE-OTC e MSFT/AAPL-OTC sustentam payouts de 84%–85% com alta aderência em microtendências.",
            timeAgo = "Há 5h",
            currencyTag = "OTC",
            artType = NewsArtType.TECH_OTC
        ),
        NewsArticle(
            id = "n5",
            category = NewsCategory.FOREX,
            title = "Iene oscila após declarações do Banco do Japão",
            summary = "GBPJPY-OTC e EURJPY-OTC apresentam movimentos técnicos limpos próximos às médias EMA21 e EMA50.",
            timeAgo = "Há 6h",
            currencyTag = "JPY",
            artType = NewsArtType.JPY_BOJ
        )
    )
}
