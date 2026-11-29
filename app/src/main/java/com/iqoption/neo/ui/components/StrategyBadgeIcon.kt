package com.iqoption.neo.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

/**
 * Ícones vetoriais exclusivos para cada estratégia, desenhados fielmente ao estilo
 * neon da aba "Estratégias" do mockup.
 */
@Composable
fun StrategyBadgeIcon(
    strategyId: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(44.dp)
            .clip(RoundedCornerShape(13.dp))
            .background(
                Brush.radialGradient(
                    listOf(
                        accentColor.copy(alpha = 0.28f),
                        accentColor.copy(alpha = 0.10f)
                    )
                )
            )
            .border(1.2.dp, accentColor.copy(alpha = 0.65f), RoundedCornerShape(13.dp))
            .padding(8.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val stroke = Stroke(width = 4.2f, cap = StrokeCap.Round, join = StrokeJoin.Round)

            when (strategyId) {
                // 1. PinBar Trend -> Seta diagonal ascendente em zigue-zague (Trend Follow)
                "pinbar_trend" -> {
                    val path = Path().apply {
                        moveTo(w * 0.12f, h * 0.80f)
                        lineTo(w * 0.42f, h * 0.50f)
                        lineTo(w * 0.56f, h * 0.62f)
                        lineTo(w * 0.88f, h * 0.18f)
                    }
                    drawPath(path, color = accentColor, style = stroke)
                    val head = Path().apply {
                        moveTo(w * 0.66f, h * 0.18f)
                        lineTo(w * 0.88f, h * 0.18f)
                        lineTo(w * 0.88f, h * 0.40f)
                    }
                    drawPath(head, color = accentColor, style = stroke)
                }

                // 2. Bollinger + RSI -> Ciclo circular com duas setas (Martingale / Reversão Cíclica)
                "bollinger_rsi_reversal" -> {
                    drawArc(
                        color = accentColor,
                        startAngle = -35f,
                        sweepAngle = 140f,
                        useCenter = false,
                        style = stroke,
                        topLeft = Offset(w * 0.14f, h * 0.14f),
                        size = Size(w * 0.72f, h * 0.72f)
                    )
                    drawArc(
                        color = accentColor,
                        startAngle = 145f,
                        sweepAngle = 140f,
                        useCenter = false,
                        style = stroke,
                        topLeft = Offset(w * 0.14f, h * 0.14f),
                        size = Size(w * 0.72f, h * 0.72f)
                    )
                    val arrowTop = Path().apply {
                        moveTo(w * 0.68f, h * 0.12f)
                        lineTo(w * 0.84f, h * 0.24f)
                        lineTo(w * 0.66f, h * 0.34f)
                    }
                    drawPath(arrowTop, color = accentColor, style = stroke)
                    val arrowBot = Path().apply {
                        moveTo(w * 0.32f, h * 0.88f)
                        lineTo(w * 0.16f, h * 0.76f)
                        lineTo(w * 0.34f, h * 0.66f)
                    }
                    drawPath(arrowBot, color = accentColor, style = stroke)
                }

                // 3. MHI Trend Filtered -> Curva em V/S de reversão rápida (Reversal Master)
                "mhi_trend_filtered" -> {
                    val path = Path().apply {
                        moveTo(w * 0.15f, h * 0.32f)
                        lineTo(w * 0.44f, h * 0.78f)
                        lineTo(w * 0.86f, h * 0.20f)
                    }
                    drawPath(path, color = accentColor, style = stroke)
                    val head = Path().apply {
                        moveTo(w * 0.64f, h * 0.22f)
                        lineTo(w * 0.86f, h * 0.20f)
                        lineTo(w * 0.84f, h * 0.42f)
                    }
                    drawPath(head, color = accentColor, style = stroke)
                }

                // 4. M5 BigBody Exhaustion -> Cronômetro Turbo com raio (Scalping Turbo)
                "m5_big_body_exhaustion" -> {
                    drawLine(
                        color = accentColor,
                        start = Offset(w * 0.40f, h * 0.08f),
                        end = Offset(w * 0.60f, h * 0.08f),
                        strokeWidth = 4f,
                        cap = StrokeCap.Round
                    )
                    drawCircle(
                        color = accentColor,
                        radius = w * 0.36f,
                        center = Offset(w * 0.50f, h * 0.56f),
                        style = stroke
                    )
                    val bolt = Path().apply {
                        moveTo(w * 0.56f, h * 0.34f)
                        lineTo(w * 0.40f, h * 0.56f)
                        lineTo(w * 0.54f, h * 0.56f)
                        lineTo(w * 0.44f, h * 0.78f)
                    }
                    drawPath(bolt, color = accentColor, style = stroke)
                }

                // 5. EMA Pullback Trend -> Alvo concêntrico com agulha (Range / Pullback Precision)
                "ema_pullback_trend" -> {
                    drawCircle(
                        color = accentColor,
                        radius = w * 0.38f,
                        center = Offset(w * 0.46f, h * 0.54f),
                        style = stroke
                    )
                    drawCircle(
                        color = accentColor,
                        radius = w * 0.17f,
                        center = Offset(w * 0.46f, h * 0.54f),
                        style = stroke
                    )
                    drawLine(
                        color = accentColor,
                        start = Offset(w * 0.46f, h * 0.54f),
                        end = Offset(w * 0.88f, h * 0.14f),
                        strokeWidth = 4f,
                        cap = StrokeCap.Round
                    )
                }

                // 6. RSI + Stoch + BB -> Rompimento de resistência com seta ascendente (Breakout Pro)
                else -> {
                    drawLine(
                        color = accentColor.copy(alpha = 0.75f),
                        start = Offset(w * 0.10f, h * 0.52f),
                        end = Offset(w * 0.90f, h * 0.52f),
                        strokeWidth = 3.5f,
                        cap = StrokeCap.Round
                    )
                    val arrow = Path().apply {
                        moveTo(w * 0.18f, h * 0.84f)
                        lineTo(w * 0.82f, h * 0.18f)
                    }
                    drawPath(arrow, color = accentColor, style = stroke)
                    val head = Path().apply {
                        moveTo(w * 0.58f, h * 0.18f)
                        lineTo(w * 0.82f, h * 0.18f)
                        lineTo(w * 0.82f, h * 0.42f)
                    }
                    drawPath(head, color = accentColor, style = stroke)
                }
            }
        }
    }
}
