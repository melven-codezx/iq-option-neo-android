package com.iqoption.neo.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

@Composable
fun SparklineChart(
    points: List<Float>,
    lineColor: Color,
    modifier: Modifier = Modifier
) {
    val safe = if (points.size >= 2) points else listOf(0.4f, 0.7f)
    Canvas(
        modifier = modifier
            .width(66.dp)
            .height(26.dp)
    ) {
        val min = safe.minOrNull() ?: 0f
        val max = safe.maxOrNull() ?: 1f
        val span = (max - min).coerceAtLeast(0.05f)
        val path = Path()
        safe.forEachIndexed { idx, v ->
            val x = (idx.toFloat() / (safe.size - 1)) * size.width
            val y = size.height - ((v - min) / span) * (size.height - 4f) - 2f
            if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        drawPath(
            path = path,
            color = lineColor,
            style = Stroke(width = 3.2f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        val lastY = size.height - ((safe.last() - min) / span) * (size.height - 4f) - 2f
        drawCircle(color = lineColor, radius = 4f, center = Offset(size.width, lastY))
    }
}
