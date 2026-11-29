package com.iqoption.neo

import com.iqoption.neo.domain.engine.Candle
import com.iqoption.neo.domain.engine.KotlinStrategyEngine
import com.iqoption.neo.domain.model.AppThemeOption
import com.iqoption.neo.domain.model.TradeDirection
import com.iqoption.neo.ui.theme.paletteForTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class KotlinStrategyEngineTest {

    private fun syntheticCandles(count: Int, startPrice: Double = 1.1000): MutableList<Candle> {
        val list = mutableListOf<Candle>()
        var price = startPrice
        val baseTs = 1700000000L
        for (i in 0 until count) {
            val delta = if (i % 2 == 0) 0.0005 else -0.0003
            val o = price
            val c = price + delta
            val h = maxOf(o, c) + 0.0002
            val l = minOf(o, c) - 0.0002
            list.add(Candle(baseTs + i * 60L, baseTs + (i + 1) * 60L, o, c, h, l, 10.0))
            price = c
        }
        return list
    }

    @Test
    fun `m5 exhaustion detecta vela gigante de exaustao`() {
        val candles = syntheticCandles(30)
        val lastTo = candles.last().toSec
        candles.add(
            Candle(
                fromSec = lastTo,
                toSec = lastTo + 300L,
                open = 1.1050,
                close = 1.1130,
                max = 1.1135,
                min = 1.1048,
                volume = 40.0
            )
        )
        val sig = KotlinStrategyEngine.analyze("m5_big_body_exhaustion", candles, 5)
        assertNotNull(sig)
        assertEquals(TradeDirection.PUT, sig?.direction)
    }

    @Test
    fun `rsi stoch bb detecta sobrevenda extrema`() {
        val candles = syntheticCandles(40, startPrice = 1.2000)
        var price = candles.last().close
        var ts = candles.last().toSec
        repeat(5) {
            val o = price
            val c = price - 0.0045
            candles.add(Candle(ts, ts + 300L, o, c, o + 0.0002, c - 0.0002, 20.0))
            price = c
            ts += 300L
        }
        val sig = KotlinStrategyEngine.analyze("rsi_stoch_bb_confluence", candles, 5)
        assertNotNull(sig)
        assertEquals(TradeDirection.CALL, sig?.direction)
    }

    @Test
    fun `paletas de tema possuem variantes escura e clara distintas`() {
        assertTrue(paletteForTheme(AppThemeOption.NEO_DARK).isDark)
        assertTrue(paletteForTheme(AppThemeOption.OLED_BLACK).isDark)
        assertTrue(paletteForTheme(AppThemeOption.ROYAL_BLUE).isDark)
        assertTrue(!paletteForTheme(AppThemeOption.EXECUTIVE_LIGHT).isDark)
    }
}
