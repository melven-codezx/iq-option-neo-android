package com.iqoption.neo.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.iqoption.neo.domain.model.TradeRecord
import com.iqoption.neo.ui.components.NeoCyanActionButton
import com.iqoption.neo.ui.components.NeoGlassCard
import com.iqoption.neo.ui.theme.NeoColors
import java.util.Locale

@Composable
fun VictoryScreen(
    trade: TradeRecord,
    onContinue: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF060A18), Color(0xFF17130A), Color(0xFF060A18))
                )
            )
            .padding(horizontal = 24.dp, vertical = 32.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Spacer(modifier = Modifier.height(12.dp))

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                // Troféu dourado com brilho radial e coroa de louros estilizada
                Box(
                    modifier = Modifier.size(180.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawCircle(
                            brush = Brush.radialGradient(
                                listOf(
                                    NeoColors.Gold.copy(alpha = 0.40f),
                                    NeoColors.GoldAmber.copy(alpha = 0.14f),
                                    Color.Transparent
                                )
                            ),
                            radius = size.minDimension * 0.50f
                        )
                        drawArc(
                            color = NeoColors.Gold.copy(alpha = 0.65f),
                            startAngle = 140f,
                            sweepAngle = 260f,
                            useCenter = false,
                            style = Stroke(width = 6f),
                            topLeft = Offset(22f, 22f),
                            size = androidx.compose.ui.geometry.Size(
                                size.width - 44f,
                                size.height - 44f
                            )
                        )
                    }
                    Icon(
                        imageVector = Icons.Filled.EmojiEvents,
                        contentDescription = "Troféu",
                        tint = NeoColors.Gold,
                        modifier = Modifier.size(96.dp)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Parabéns!",
                    color = NeoColors.TextPrimary,
                    fontSize = 34.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Operação Vencedora",
                    color = NeoColors.Gold,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            // Card de resumo do resultado vencedor
            NeoGlassCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = NeoColors.GoldBorder.copy(alpha = 0.7f),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Resultado", color = NeoColors.TextSecondary, fontSize = 15.sp)
                    Text(
                        text = "+$${String.format(Locale.US, "%.2f", trade.profitUsd)}",
                        color = NeoColors.GreenWin,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
                HorizontalDivider(
                    color = NeoColors.CardBorder,
                    modifier = Modifier.padding(vertical = 12.dp)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Ativo", color = NeoColors.TextSecondary, fontSize = 15.sp)
                    Text(trade.asset, color = NeoColors.TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Tempo", color = NeoColors.TextSecondary, fontSize = 15.sp)
                    Text(
                        "${trade.timeframeMinutes} min",
                        color = NeoColors.TextPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            NeoCyanActionButton(
                text = "Continuar",
                onClick = onContinue
            )
        }
    }
}
