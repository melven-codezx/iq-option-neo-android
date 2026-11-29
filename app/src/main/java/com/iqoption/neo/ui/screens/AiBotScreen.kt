package com.iqoption.neo.ui.screens

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.iqoption.neo.domain.model.BotExecutionState
import com.iqoption.neo.ui.components.NeoGlassCard
import com.iqoption.neo.ui.state.NeoUiState
import com.iqoption.neo.ui.theme.NeoColors
import java.util.Locale

@Composable
fun AiBotScreen(
    uiState: NeoUiState,
    onBack: () -> Unit,
    onPauseOrResume: () -> Unit,
    onStopAll: () -> Unit
) {
    val runtime = uiState.botRuntime
    val isRunning = runtime.executionState == BotExecutionState.RUNNING
    val isPaused = runtime.executionState == BotExecutionState.PAUSED

    val infiniteTransition = rememberInfiniteTransition(label = "bot_pulse")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ring_scale"
    )

    val hours = runtime.elapsedSeconds / 3600
    val mins = (runtime.elapsedSeconds % 3600) / 60
    val secs = runtime.elapsedSeconds % 60
    val timerText = String.format(Locale.US, "%02d:%02d:%02d", hours, mins, secs)

    val statusDotColor = when (runtime.executionState) {
        BotExecutionState.RUNNING -> NeoColors.GreenWin
        BotExecutionState.PAUSED -> NeoColors.Gold
        BotExecutionState.STOPPED_BY_RISK -> NeoColors.RedLoss
        BotExecutionState.IDLE -> NeoColors.TextMuted
    }
    val statusBadgeText = when (runtime.executionState) {
        BotExecutionState.RUNNING -> "Online"
        BotExecutionState.PAUSED -> "Pausado"
        BotExecutionState.STOPPED_BY_RISK -> "Protegido"
        BotExecutionState.IDLE -> "Standby"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(NeoColors.BgDeep, NeoColors.BgMid)))
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // TopBar: <  AI Bot  ● Online
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Voltar",
                        tint = NeoColors.TextPrimary
                    )
                }
                Text(
                    text = "AI Bot",
                    color = NeoColors.TextPrimary,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(9.dp)
                        .clip(CircleShape)
                        .background(statusDotColor)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = statusBadgeText,
                    color = NeoColors.TextPrimary,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Anel central brilhante com ícone do Robô AI, estado e timer
        Box(
            modifier = Modifier
                .size(214.dp)
                .scale(if (isRunning) pulse else 1f)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        listOf(
                            NeoColors.CyanPrimary.copy(alpha = 0.22f),
                            NeoColors.SurfaceCard,
                            NeoColors.BgDeep
                        )
                    )
                )
                .border(
                    width = 3.dp,
                    brush = Brush.sweepGradient(
                        listOf(NeoColors.CyanBright, NeoColors.BlueElectric, NeoColors.CyanBright)
                    ),
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = Icons.Filled.SmartToy,
                    contentDescription = "AI Bot",
                    tint = NeoColors.CyanBright,
                    modifier = Modifier.size(56.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = when (runtime.executionState) {
                        BotExecutionState.RUNNING -> "OPERANDO..."
                        BotExecutionState.PAUSED -> "PAUSADO"
                        BotExecutionState.STOPPED_BY_RISK -> "TRAVA DE RISCO"
                        BotExecutionState.IDLE -> "PRONTO"
                    },
                    color = if (runtime.executionState == BotExecutionState.STOPPED_BY_RISK) NeoColors.RedLoss else NeoColors.CyanBright,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = timerText,
                    color = NeoColors.TextPrimary,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = runtime.statusDetail,
            color = NeoColors.TextSecondary,
            fontSize = 12.5.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 8.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        // 3 linhas de parâmetros operacionais exatamente como no mockup
        BotInfoRow(
            icon = Icons.Filled.MonetizationOn,
            iconTint = NeoColors.CyanPrimary,
            label = "Stake",
            value = "$${String.format(Locale.US, "%.2f", runtime.currentStakeUsd)}" +
                if (runtime.currentGaleLevel > 0) " (G${runtime.currentGaleLevel})" else ""
        )
        Spacer(modifier = Modifier.height(10.dp))
        BotInfoRow(
            icon = Icons.Filled.Schedule,
            iconTint = NeoColors.CyanPrimary,
            label = "Duração",
            value = "${uiState.settings.defaultTicketMinutes} min"
        )
        Spacer(modifier = Modifier.height(10.dp))
        BotInfoRow(
            icon = Icons.Filled.Shield,
            iconTint = NeoColors.CyanPrimary,
            label = "Gestão de Risco",
            value = if (uiState.settings.smartMartingaleEnabled) {
                "Moderada (G${uiState.settings.maxGaleLevel})"
            } else {
                "Mão Fixa"
            }
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Botão Pausar / Retomar Bot (vermelho/laranja vibrante)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(
                    Brush.horizontalGradient(
                        if (isRunning) {
                            listOf(Color(0xFFDC2626), Color(0xFFF97316))
                        } else {
                            listOf(NeoColors.BlueElectric, NeoColors.CyanPrimary)
                        }
                    )
                )
                .clickable(onClick = onPauseOrResume),
            contentAlignment = Alignment.Center
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (isRunning) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = when {
                        isRunning -> "Pausar Bot"
                        isPaused -> "Retomar Bot"
                        else -> "Iniciar Bot"
                    },
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Botão Parar Tudo
        OutlinedButton(
            onClick = {
                onStopAll()
                onBack()
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, NeoColors.CardBorderGlow),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = NeoColors.SurfaceCard,
                contentColor = NeoColors.TextPrimary
            )
        ) {
            Icon(
                imageVector = Icons.Filled.Stop,
                contentDescription = null,
                tint = NeoColors.TextPrimary,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Parar Tudo",
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun BotInfoRow(
    icon: ImageVector,
    iconTint: Color,
    label: String,
    value: String
) {
    NeoGlassCard(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp)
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
                        .background(NeoColors.SurfaceElevated),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = iconTint,
                        modifier = Modifier.size(19.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = label,
                    color = NeoColors.TextSecondary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
            }
            Text(
                text = value,
                color = NeoColors.TextPrimary,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
