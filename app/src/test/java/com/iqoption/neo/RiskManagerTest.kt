package com.iqoption.neo

import com.iqoption.neo.domain.model.TradeResult
import com.iqoption.neo.domain.risk.RiskConfig
import com.iqoption.neo.domain.risk.RiskManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RiskManagerTest {

    @Test
    fun `bloqueia payout baixo e ativa circuit breaker apos 3 perdas seguidas`() {
        val rm = RiskManager(
            initialBalance = 53.54,
            config = RiskConfig(
                baseStake = 1.00,
                minPayout = 0.84,
                maxConsecutiveLosses = 3
            )
        )

        val lowPayout = rm.canTrade(payout = 0.78)
        assertFalse(lowPayout.allowed)
        assertTrue(lowPayout.reason.contains("Payout"))

        assertTrue(rm.canTrade(payout = 0.85).allowed)

        rm.recordResult(TradeResult.LOSS, -1.00, "EURUSD-OTC", nowEpochSec = 1000L)
        rm.recordResult(TradeResult.LOSS, -1.65, "GOOGLE-OTC", nowEpochSec = 1100L)
        rm.recordResult(TradeResult.LOSS, -3.35, "XAUUSD-OTC", nowEpochSec = 1200L)

        val gate = rm.canTrade(payout = 0.85)
        assertFalse(gate.allowed)
        assertTrue(gate.reason.contains("Circuit breaker"))
    }

    @Test
    fun `smart martingale calcula recuperacao calibrada pelo payout e reseta no win`() {
        val rm = RiskManager(
            initialBalance = 53.54,
            config = RiskConfig(
                baseStake = 1.00,
                minPayout = 0.84,
                smartMartingale = true,
                maxGaleLevel = 2,
                recoveryTargetProfit = 0.40,
                maxStakePct = 0.12
            )
        )

        assertEquals(1.00, rm.getStake(0.85), 0.001)
        rm.recordResult(TradeResult.LOSS, -1.00, "GOOGLE-OTC")
        assertEquals(1, rm.stats.galeLevel)
        assertEquals(1.65, rm.getStake(0.85), 0.001)

        rm.recordResult(TradeResult.LOSS, -1.65, "MSFT/AAPL-OTC")
        assertEquals(2, rm.stats.galeLevel)
        assertEquals(3.35, rm.getStake(0.85), 0.001)

        rm.recordResult(TradeResult.WIN, 2.85, "EURUSD-OTC")
        assertEquals(0, rm.stats.galeLevel)
        assertEquals(0.0, rm.stats.accumulatedCycleLoss, 0.001)
        assertEquals(1.00, rm.getStake(0.85), 0.001)
    }

    @Test
    fun `aplica cooldown de 5 minutos por ativo apos loss`() {
        val rm = RiskManager(initialBalance = 53.54)
        rm.recordResult(TradeResult.LOSS, -1.00, "META/GOOGLE-OTC", nowEpochSec = 10_000L)

        val blocked = rm.canTrade(payout = 0.85, asset = "META/GOOGLE-OTC", nowEpochSec = 10_120L)
        assertFalse(blocked.allowed)
        assertTrue(blocked.reason.contains("Cooldown"))

        val unblocked = rm.canTrade(payout = 0.85, asset = "META/GOOGLE-OTC", nowEpochSec = 10_305L)
        assertTrue(unblocked.allowed)
    }
}
