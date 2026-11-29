package com.iqoption.neo.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.iqoption.neo.ui.components.IqOptionBrandMark
import com.iqoption.neo.ui.theme.NeoColors
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(onFinished: () -> Unit) {
    var targetProgress by remember { mutableFloatStateOf(0.1f) }
    val progress by animateFloatAsState(
        targetValue = targetProgress,
        animationSpec = tween(durationMillis = 1500),
        label = "splash_progress"
    )

    LaunchedEffect(Unit) {
        targetProgress = 1f
        delay(1750L)
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF040714), Color(0xFF0A1438), Color(0xFF050918))
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 48.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Spacer(modifier = Modifier.height(12.dp))

            // Cabeçalho da marca exatamente como no mockup
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                IqOptionBrandMark(sizeDp = 74)
                Spacer(modifier = Modifier.height(18.dp))
                Text(
                    text = "IQ Option",
                    color = NeoColors.TextPrimary,
                    fontSize = 36.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.5).sp
                )
                Text(
                    text = "NEO",
                    color = NeoColors.CyanBright,
                    fontSize = 38.sp,
                    fontWeight = FontWeight.ExtraBold,
                    fontStyle = FontStyle.Italic,
                    letterSpacing = 3.sp
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "AI Trading Bot",
                    color = NeoColors.TextPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Smarter • Faster • Pro",
                    color = NeoColors.TextSecondary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            // Ilustração vetorial do robô neon + candles em alta (100% Compose Canvas)
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
            ) {
                // Halo radial azul/roxo
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(
                            NeoColors.BlueElectric.copy(alpha = 0.35f),
                            NeoColors.PurpleNeon.copy(alpha = 0.14f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.35f, size.height * 0.55f),
                        radius = size.width * 0.55f
                    ),
                    center = Offset(size.width * 0.35f, size.height * 0.55f),
                    radius = size.width * 0.55f
                )

                // Silhueta estilizada do robô AI à esquerda
                val robotCenter = Offset(size.width * 0.27f, size.height * 0.48f)
                drawCircle(
                    color = Color(0xFF0E1B44),
                    radius = 58f,
                    center = robotCenter
                )
                drawCircle(
                    color = NeoColors.CyanPrimary,
                    radius = 58f,
                    center = robotCenter,
                    style = Stroke(width = 4f)
                )
                // Visor / olho neon
                drawCircle(
                    color = NeoColors.CyanBright,
                    radius = 18f,
                    center = Offset(robotCenter.x + 14f, robotCenter.y - 6f)
                )
                drawCircle(
                    color = Color.White,
                    radius = 7f,
                    center = Offset(robotCenter.x + 17f, robotCenter.y - 6f)
                )
                // Ombros / circuito
                val shoulderPath = Path().apply {
                    moveTo(robotCenter.x - 75f, size.height * 0.92f)
                    quadraticTo(
                        robotCenter.x, size.height * 0.68f,
                        robotCenter.x + 82f, size.height * 0.92f
                    )
                }
                drawPath(
                    path = shoulderPath,
                    color = NeoColors.CyanPrimary.copy(alpha = 0.7f),
                    style = Stroke(width = 4f, cap = StrokeCap.Round)
                )

                // Candlesticks ascendentes à direita
                val candles = listOf(
                    Triple(0.54f, 0.70f, true),
                    Triple(0.62f, 0.62f, false),
                    Triple(0.70f, 0.52f, true),
                    Triple(0.78f, 0.40f, true),
                    Triple(0.86f, 0.26f, true)
                )
                candles.forEach { (xFrac, topFrac, bullish) ->
                    val cx = size.width * xFrac
                    val topY = size.height * topFrac
                    val bodyH = if (bullish) 52f else 34f
                    val col = if (bullish) NeoColors.CyanBright else NeoColors.RedLoss
                    drawLine(
                        color = col,
                        start = Offset(cx, topY - 18f),
                        end = Offset(cx, topY + bodyH + 18f),
                        strokeWidth = 3f
                    )
                    drawRoundRect(
                        color = col,
                        topLeft = Offset(cx - 10f, topY),
                        size = Size(20f, bodyH),
                        cornerRadius = CornerRadius(4f, 4f)
                    )
                }

                // Onda neon inferior
                val wave = Path().apply {
                    moveTo(0f, size.height * 0.88f)
                    cubicTo(
                        size.width * 0.35f, size.height * 0.65f,
                        size.width * 0.65f, size.height * 0.98f,
                        size.width, size.height * 0.62f
                    )
                }
                drawPath(
                    path = wave,
                    brush = Brush.horizontalGradient(
                        listOf(NeoColors.PurpleNeon, NeoColors.CyanBright)
                    ),
                    style = Stroke(width = 5f, cap = StrokeCap.Round)
                )
            }

            // Barra de progresso inferior + "Carregando..."
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.78f)
                        .height(10.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Color(0xFF142048))
                        .border(1.dp, NeoColors.CardBorder, RoundedCornerShape(50))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(progress.coerceIn(0.05f, 1f))
                            .height(10.dp)
                            .clip(RoundedCornerShape(50))
                            .background(
                                Brush.horizontalGradient(
                                    listOf(NeoColors.BlueElectric, NeoColors.CyanBright)
                                )
                            )
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Carregando...",
                        color = NeoColors.TextPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Modo exclusivo DEMO (PRACTICE)",
                    color = NeoColors.Gold,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }
    }
}
