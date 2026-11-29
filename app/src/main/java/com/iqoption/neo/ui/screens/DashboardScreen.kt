package com.iqoption.neo.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.iqoption.neo.domain.model.EquityTimeframe
import com.iqoption.neo.ui.components.DemoCrownBadge
import com.iqoption.neo.ui.components.EquityChart
import com.iqoption.neo.ui.components.NeoCyanActionButton
import com.iqoption.neo.ui.components.NeoGlassCard
import com.iqoption.neo.ui.state.NeoUiState
import com.iqoption.neo.ui.theme.NeoColors
import java.util.Locale

@Composable
fun DashboardScreen(
    uiState: NeoUiState,
    onSelectTimeframe: (EquityTimeframe) -> Unit,
    onStartBotClick: () -> Unit,
    onDemoBadgeClick: () -> Unit
) {
    var showAuditModal by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(NeoColors.BgDeep, NeoColors.BgMid))
            )
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 12.dp)
    ) {
        // Barra superior: Menu + Badge DEMO travado
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { showAuditModal = true }) {
                Icon(
                    imageVector = Icons.Filled.Menu,
                    contentDescription = "Resumo Auditado",
                    tint = NeoColors.TextPrimary
                )
            }
            DemoCrownBadge(onClick = onDemoBadgeClick)
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Saldo DEMO e Lucro
        val isLiveApi = uiState.loginState.connectionMode == com.iqoption.neo.domain.model.SessionConnectionMode.LIVE_IQ_DEMO
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Meu Saldo DEMO",
                color = NeoColors.TextSecondary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = if (isLiveApi) "• IQ Option API" else "• Simulador",
                color = if (isLiveApi) NeoColors.GreenWin else NeoColors.CyanPrimary,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "$${String.format(Locale.US, "%.2f", uiState.demoBalanceUsd)}",
            color = NeoColors.TextPrimary,
            fontSize = 38.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = (-1).sp
        )

        val isPositive = uiState.netProfitUsd >= 0.0
        val pnlSign = if (isPositive) "+" else "-"
        val pctSign = if (uiState.netProfitPct >= 0.0) "+" else "-"
        val pnlColor = if (isPositive) NeoColors.GreenWin else NeoColors.RedLoss
        Text(
            text = "Lucro Hoje: $pnlSign$${String.format(Locale.US, "%.2f", kotlin.math.abs(uiState.netProfitUsd))} ($pctSign${String.format(Locale.US, "%.1f", kotlin.math.abs(uiState.netProfitPct))}%)",
            color = pnlColor,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Card do Gráfico de Equity + Seletor 1H / 1D / 1W / 1M
        NeoGlassCard(
            modifier = Modifier.fillMaxWidth(),
            borderColor = NeoColors.CardBorderGlow,
            contentPadding = PaddingValues(12.dp)
        ) {
            EquityChart(
                points = uiState.equityPoints,
                latestLabel = "$${String.format(Locale.US, "%.2f", uiState.demoBalanceUsd)}"
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                EquityTimeframe.entries.forEach { tf ->
                    val selected = tf == uiState.selectedTimeframe
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (selected) NeoColors.BlueElectric else Color.Transparent)
                            .clickable { onSelectTimeframe(tf) }
                            .padding(horizontal = 16.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = tf.label,
                            color = if (selected) Color.White else NeoColors.TextSecondary,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // 3 Cards KPI: Win Rate | Trades | Lucro Total
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            DashboardKpiCard(
                modifier = Modifier.weight(1f),
                icon = Icons.Filled.EmojiEvents,
                iconTint = NeoColors.Gold,
                label = "Win Rate",
                value = "${String.format(Locale.US, "%.1f", uiState.winRatePct)}%",
                valueColor = NeoColors.TextPrimary
            )
            DashboardKpiCard(
                modifier = Modifier.weight(1f),
                icon = Icons.Filled.BarChart,
                iconTint = NeoColors.GreenWin,
                label = "Trades",
                value = "${uiState.totalTrades}",
                valueColor = NeoColors.TextPrimary
            )
            DashboardKpiCard(
                modifier = Modifier.weight(1f),
                icon = Icons.Filled.Star,
                iconTint = NeoColors.Gold,
                label = "Lucro Total",
                value = "${if (uiState.netProfitUsd >= 0) "+" else "-"}$${String.format(Locale.US, "%.2f", kotlin.math.abs(uiState.netProfitUsd))}",
                valueColor = if (uiState.netProfitUsd >= 0) NeoColors.GreenWin else NeoColors.RedLoss
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Botão CTA principal "Iniciar Bot"
        NeoCyanActionButton(
            text = "Iniciar Bot",
            onClick = onStartBotClick,
            leadingIcon = {
                Icon(
                    imageVector = Icons.Filled.PlayArrow,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }
        )
        Spacer(modifier = Modifier.height(12.dp))
    }

    if (showAuditModal) {
        AlertDialog(
            onDismissRequest = { showAuditModal = false },
            containerColor = NeoColors.SurfaceCard,
            title = {
                Text("IQ Option NEO — Auditoria DEMO", color = NeoColors.TextPrimary, fontWeight = FontWeight.Bold)
            },
            text = {
                Text(
                    "Baseado no relatório técnico validado:\n" +
                        "• Conta travada em PRACTICE (DEMO)\n" +
                        "• Saldo inicial de referência: $43.88 USD\n" +
                        "• Estratégia líder: PinBar Trend (100% nas 8 operações auditadas)\n" +
                        "• Risco: Payout ≥ 84%, Circuit Breaker 3 losses, Smart Gale teto G2.",
                    color = NeoColors.TextSecondary,
                    fontSize = 13.5.sp
                )
            },
            confirmButton = {
                TextButton(onClick = { showAuditModal = false }) {
                    Text("Fechar", color = NeoColors.CyanPrimary)
                }
            }
        )
    }
}

@Composable
private fun DashboardKpiCard(
    modifier: Modifier,
    icon: ImageVector,
    iconTint: Color,
    label: String,
    value: String,
    valueColor: Color
) {
    NeoGlassCard(
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 12.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = iconTint,
                modifier = Modifier.size(22.dp)
            )
            Text(
                text = label,
                color = NeoColors.TextSecondary,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = value,
                color = valueColor,
                fontSize = 16.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}
