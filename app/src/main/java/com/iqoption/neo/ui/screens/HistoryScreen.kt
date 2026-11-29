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
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.FilterAlt
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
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
import com.iqoption.neo.domain.model.TradeResult
import com.iqoption.neo.domain.risk.RiskManager
import com.iqoption.neo.ui.components.NeoGlassCard
import com.iqoption.neo.ui.state.NeoUiState
import com.iqoption.neo.ui.theme.NeoColors
import java.util.Locale

private enum class HistoryFilter(val label: String) {
    ALL("Todas"),
    WINS("Wins"),
    LOSSES("Losses")
}

@Composable
fun HistoryScreen(uiState: NeoUiState) {
    var filter by remember { mutableStateOf(HistoryFilter.ALL) }
    var onlyGale by remember { mutableStateOf(false) }

    val filteredTrades = remember(uiState.trades, filter, onlyGale) {
        uiState.trades.filter { trade ->
            val matchesRes = when (filter) {
                HistoryFilter.ALL -> true
                HistoryFilter.WINS -> trade.result == TradeResult.WIN
                HistoryFilter.LOSSES -> trade.result == TradeResult.LOSS
            }
            val matchesGale = if (onlyGale) trade.galeLevel > 0 else true
            matchesRes && matchesGale
        }
    }

    val filteredWins = filteredTrades.count { it.result == TradeResult.WIN }
    val filteredLosses = filteredTrades.count { it.result == TradeResult.LOSS }
    val filteredWr = if (filteredWins + filteredLosses == 0) 0.0 else (filteredWins.toDouble() / (filteredWins + filteredLosses)) * 100.0
    val filteredPnl = RiskManager.round2(filteredTrades.sumOf { it.profitUsd })

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(NeoColors.BgDeep, NeoColors.BgMid)))
            .padding(horizontal = 18.dp, vertical = 14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.History,
                    contentDescription = null,
                    tint = NeoColors.CyanPrimary,
                    modifier = Modifier.size(23.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Histórico de Trading",
                    color = NeoColors.TextPrimary,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            IconButton(onClick = { onlyGale = !onlyGale }) {
                Icon(
                    imageVector = Icons.Filled.FilterAlt,
                    contentDescription = "Filtrar Gale",
                    tint = if (onlyGale) NeoColors.CyanPrimary else NeoColors.TextSecondary
                )
            }
        }

        if (onlyGale) {
            Text(
                text = "Filtro extra ativo: apenas operações de recuperação (G1/G2)",
                color = NeoColors.CyanPrimary,
                fontSize = 11.5.sp,
                modifier = Modifier.padding(bottom = 6.dp)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Tabs: Todas | Wins | Losses
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            HistoryFilter.entries.forEach { tab ->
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

        Spacer(modifier = Modifier.height(12.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(filteredTrades, key = { it.id }) { trade ->
                val isWin = trade.result == TradeResult.WIN
                val resColor = if (isWin) NeoColors.GreenWin else NeoColors.RedLoss
                NeoGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 11.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(resColor.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (isWin) Icons.Filled.ArrowUpward else Icons.Filled.ArrowDownward,
                                    contentDescription = null,
                                    tint = resColor,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = trade.asset,
                                    color = NeoColors.TextPrimary,
                                    fontSize = 14.5.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${trade.timestampLabel} • ${trade.timeframeMinutes} min" +
                                        if (trade.galeLevel > 0) " • G${trade.galeLevel}" else "",
                                    color = NeoColors.TextSecondary,
                                    fontSize = 12.sp
                                )
                            }
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            val sign = if (trade.profitUsd >= 0) "+" else "-"
                            Text(
                                text = "$sign$${String.format(Locale.US, "%.2f", kotlin.math.abs(trade.profitUsd))}",
                                color = resColor,
                                fontSize = 14.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (isWin) "WIN" else "LOSS",
                                color = resColor,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Rodapé resumo exatamente como no mockup: Total Trades | Win Rate | Lucro Total
        NeoGlassCard(
            modifier = Modifier.fillMaxWidth(),
            borderColor = NeoColors.CardBorderGlow,
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Total Trades", color = NeoColors.TextSecondary, fontSize = 11.5.sp)
                    Text(
                        "${filteredTrades.size}",
                        color = NeoColors.TextPrimary,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Win Rate", color = NeoColors.TextSecondary, fontSize = 11.5.sp)
                    Text(
                        "${String.format(Locale.US, "%.1f", filteredWr)}%",
                        color = NeoColors.GreenWin,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Lucro Total", color = NeoColors.TextSecondary, fontSize = 11.5.sp)
                    val sign = if (filteredPnl >= 0) "+" else "-"
                    Text(
                        "$sign$${String.format(Locale.US, "%.2f", kotlin.math.abs(filteredPnl))}",
                        color = if (filteredPnl >= 0) NeoColors.GreenWin else NeoColors.RedLoss,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }
    }
}
