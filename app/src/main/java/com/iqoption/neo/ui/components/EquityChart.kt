package com.iqoption.neo.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.iqoption.neo.ui.theme.NeoColors

@Composable
fun EquityChart(
    points: List<Double>,
    latestLabel: String,
    modifier: Modifier = Modifier
) {
    val safePoints = if (points.size >= 2) points else listOf(43.88, 53.54)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(176.dp)
            .padding(horizontal = 4.dp, vertical = 4.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val minVal = (safePoints.minOrNull() ?: 0.0) - 0.6
            val maxVal = (safePoints.maxOrNull() ?: 1.0) + 0.6
            val span = (maxVal - minVal).coerceAtLeast(0.5)

            val padLeft = 10f
            val padRight = 18f
            val padTop = 34f
            val padBottom = 14f
            val w = size.width - padLeft - padRight
            val h = size.height - padTop - padBottom

            // Linhas horizontais sutis de grade
            for (i in 0..3) {
                val y = padTop + (h / 3f) * i
                drawLine(
                    color = Color(0xFF1E2D5E),
                    start = Offset(padLeft, y),
                    end = Offset(size.width - padRight, y),
                    strokeWidth = 1.2f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f))
                )
            }

            val coords = safePoints.mapIndexed { idx, value ->
                val x = padLeft + (idx.toFloat() / (safePoints.size - 1)) * w
                val y = padTop + (1f - ((value - minVal) / span).toFloat()) * h
                Offset(x, y)
            }

            val linePath = Path().apply {
                moveTo(coords.first().x, coords.first().y)
                for (i in 1 until coords.size) {
                    lineTo(coords[i].x, coords[i].y)
                }
            }

            val fillPath = Path().apply {
                addPath(linePath)
                lineTo(coords.last().x, size.height - padBottom)
                lineTo(coords.first().x, size.height - padBottom)
                close()
            }

            drawPath(
                path = fillPath,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        NeoColors.CyanPrimary.copy(alpha = 0.34f),
                        NeoColors.BlueElectric.copy(alpha = 0.04f),
                        Color.Transparent
                    ),
                    startY = padTop,
                    endY = size.height
                )
            )

            // Brilho externo neon + linha principal
            drawPath(
                path = linePath,
                color = NeoColors.CyanPrimary.copy(alpha = 0.28f),
                style = Stroke(width = 10f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
            drawPath(
                path = linePath,
                color = NeoColors.CyanBright,
                style = Stroke(width = 4.5f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )

            val last = coords.last()
            drawCircle(
                color = NeoColors.CyanPrimary.copy(alpha = 0.35f),
                radius = 16f,
                center = last
            )
            drawCircle(
                color = Color.White,
                radius = 7f,
                center = last
            )
            drawCircle(
                color = NeoColors.CyanBright,
                radius = 4f,
                center = last
            )
        }

        // Badge flutuante com valor atual (como no mockup)
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(end = 6.dp, top = 2.dp)
                .background(NeoColors.SurfaceElevated, RoundedCornerShape(8.dp))
                .border(1.dp, NeoColors.CardBorderGlow, RoundedCornerShape(8.dp))
                .padding(horizontal = 9.dp, vertical = 3.dp)
        ) {
            Text(
                text = latestLabel,
                color = NeoColors.TextPrimary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
