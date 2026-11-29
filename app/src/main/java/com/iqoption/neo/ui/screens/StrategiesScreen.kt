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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AutoGraph
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.iqoption.neo.domain.model.StrategyTier
import com.iqoption.neo.domain.model.TradingStrategyInfo
import com.iqoption.neo.ui.components.NeoGlassCard
import com.iqoption.neo.ui.components.SparklineChart
import com.iqoption.neo.ui.state.NeoUiState
import com.iqoption.neo.ui.theme.NeoColors
import java.util.Locale

private enum class StrategyFilter(val label: String) {
    ALL("Todas"),
    TOP("Top"),
    ACTIVE("Ativas")
}

@Composable
fun StrategiesScreen(
    uiState: NeoUiState,
    onToggleStrategy: (String, Boolean) -> Unit
) {
    var filter by remember { mutableStateOf(StrategyFilter.ALL) }
    var inspectedStrategy by remember { mutableStateOf<TradingStrategyInfo?>(null) }

    val filtered = remember(uiState.strategies, filter) {
        when (filter) {
            StrategyFilter.ALL -> uiState.strategies
            StrategyFilter.TOP -> uiState.strategies.filter { it.winRatePct >= 60.0 || it.tier == StrategyTier.PRIORITY }
            StrategyFilter.ACTIVE -> uiState.strategies.filter { it.isEnabled }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(NeoColors.BgDeep, NeoColors.BgMid)))
            .padding(horizontal = 18.dp, vertical = 14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Filled.ShowChart,
                contentDescription = null,
                tint = NeoColors.CyanPrimary,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Estratégias",
                color = NeoColors.TextPrimary,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Chips: Todas | Top | Ativas
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            StrategyFilter.entries.forEach { tab ->
                val selected = tab == filter
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (selected) NeoColors.BlueElectric else NeoColors.SurfaceCard)
                        .border(
                            1.dp,
                            if (selected) NeoColors.CyanPrimary else NeoColors.CardBorder,
                            RoundedCornerShape(10.dp)
                        )
                        .clickable { filter = tab }
                        .padding(vertical = 9.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = tab.label,
                        color = if (selected) Color.White else NeoColors.TextSecondary,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(filtered, key = { it.id }) { strat ->
                val accent = Color(strat.accentHex)
                NeoGlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { inspectedStrategy = strat },
                    borderColor = if (strat.isEnabled) NeoColors.CardBorderGlow else NeoColors.CardBorder,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(accent.copy(alpha = 0.20f))
                                    .border(1.dp, accent.copy(alpha = 0.55f), RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AutoGraph,
                                    contentDescription = null,
                                    tint = accent,
                                    modifier = Modifier.size(21.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = strat.displayName,
                                    color = NeoColors.TextPrimary,
                                    fontSize = 14.5.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${String.format(Locale.US, "%.1f", strat.winRatePct)}% Win Rate",
                                    color = if (strat.winRatePct >= 60.0) NeoColors.GreenWin else NeoColors.TextSecondary,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            SparklineChart(points = strat.sparkline, lineColor = accent)
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(if (strat.isEnabled) accent else NeoColors.SurfaceElevated)
                                    .border(1.dp, if (strat.isEnabled) accent else NeoColors.CardBorder, CircleShape)
                                    .clickable { onToggleStrategy(strat.id, !strat.isEnabled) },
                                contentAlignment = Alignment.Center
                            ) {
                                if (strat.isEnabled) {
                                    Icon(
                                        imageVector = Icons.Filled.Check,
                                        contentDescription = "Ativa",
                                        tint = Color.White,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        uiState.bestStrategy?.let { best ->
            Spacer(modifier = Modifier.height(10.dp))
            NeoGlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { inspectedStrategy = best },
                backgroundColor = NeoColors.GoldBg,
                borderColor = NeoColors.GoldBorder,
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.WorkspacePremium,
                            contentDescription = null,
                            tint = NeoColors.Gold,
                            modifier = Modifier.size(26.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Melhor Estratégia",
                                color = NeoColors.TextSecondary,
                                fontSize = 11.5.sp
                            )
                            Text(
                                text = "${best.displayName} ${String.format(Locale.US, "%.1f", best.winRatePct)}%",
                                color = NeoColors.Gold,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = NeoColors.Gold
                    )
                }
            }
        }
    }

    inspectedStrategy?.let { s ->
        AlertDialog(
            onDismissRequest = { inspectedStrategy = null },
            containerColor = NeoColors.SurfaceCard,
            title = {
                Text(s.displayName, color = NeoColors.TextPrimary, fontWeight = FontWeight.Bold)
            },
            text = {
                Text(
                    "${s.description}\n\n" +
                        "• Placar ao vivo: ${s.wins}W / ${s.losses}L (${s.totalTrades} trades)\n" +
                        "• PnL acumulado: ${if (s.netProfitUsd >= 0) "+" else "-"}$${String.format(Locale.US, "%.2f", kotlin.math.abs(s.netProfitUsd))}\n" +
                        "• Piso Walk-Forward: PF ≥ ${String.format(Locale.US, "%.2f", s.minProfitFactor)} | OOS ≥ ${String.format(Locale.US, "%.0f", s.minOosWinRate)}%",
                    color = NeoColors.TextSecondary,
                    fontSize = 13.5.sp
                )
            },
            confirmButton = {
                TextButton(onClick = { inspectedStrategy = null }) {
                    Text("Fechar", color = NeoColors.CyanPrimary)
                }
            }
        )
    }
}
