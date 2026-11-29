package com.iqoption.neo.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Brightness2
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import com.iqoption.neo.domain.model.AppThemeOption
import com.iqoption.neo.domain.model.BotSettings
import com.iqoption.neo.ui.components.NeoGlassCard
import com.iqoption.neo.ui.state.NeoUiState
import com.iqoption.neo.ui.theme.NeoColors
import com.iqoption.neo.ui.theme.paletteForTheme
import java.util.Locale

private enum class SettingDialog {
    STAKE, STOP_LOSS, TAKE_PROFIT, GALE, DURATION, THEME, ABOUT
}

@Composable
fun SettingsScreen(
    uiState: NeoUiState,
    onUpdateSettings: ((BotSettings) -> BotSettings) -> Unit,
    onDemoCardClick: () -> Unit,
    onResetData: () -> Unit,
    onExitToSplash: () -> Unit
) {
    var activeDialog by remember { mutableStateOf<SettingDialog?>(null) }
    val s = uiState.settings

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(NeoColors.BgDeep, NeoColors.BgMid)))
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Filled.Settings,
                contentDescription = null,
                tint = NeoColors.CyanPrimary,
                modifier = Modifier.size(23.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Definições",
                color = NeoColors.TextPrimary,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Card Modo DEMO travado (igual ao mockup)
        NeoGlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onDemoCardClick),
            backgroundColor = NeoColors.GoldBg.copy(alpha = 0.72f),
            borderColor = NeoColors.GoldBorder,
            contentPadding = PaddingValues(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(NeoColors.Gold.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.WorkspacePremium,
                            contentDescription = "DEMO",
                            tint = NeoColors.Gold,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Modo DEMO",
                            color = NeoColors.TextPrimary,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Conta de demonstração\n(sem dinheiro real)",
                            color = NeoColors.TextSecondary,
                            fontSize = 12.5.sp,
                            lineHeight = 16.sp
                        )
                    }
                }
                Icon(
                    imageVector = Icons.Filled.VerifiedUser,
                    contentDescription = "Protegido",
                    tint = NeoColors.GreenWin,
                    modifier = Modifier.size(24.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Card Parâmetros Operacionais & Risco
        NeoGlassCard(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
        ) {
            SettingNavRow(
                icon = Icons.Filled.MonetizationOn,
                iconTint = NeoColors.Gold,
                label = "Stake Padrão",
                value = "$${String.format(Locale.US, "%.2f", s.baseStakeUsd)}",
                onClick = { activeDialog = SettingDialog.STAKE }
            )
            HorizontalDivider(color = NeoColors.CardBorder)
            SettingNavRow(
                icon = Icons.Filled.Shield,
                iconTint = NeoColors.GreenWin,
                label = "Stop Loss (SL)",
                value = "${(s.stopLossPct * 100).toInt()}% ($${String.format(Locale.US, "%.2f", uiState.demoBalanceUsd * s.stopLossPct)})",
                onClick = { activeDialog = SettingDialog.STOP_LOSS }
            )
            HorizontalDivider(color = NeoColors.CardBorder)
            SettingNavRow(
                icon = Icons.Filled.TrendingUp,
                iconTint = NeoColors.GreenWin,
                label = "Take Profit (TP)",
                value = "${(s.takeProfitPct * 100).toInt()}% ($${String.format(Locale.US, "%.2f", uiState.demoBalanceUsd * s.takeProfitPct)})",
                onClick = { activeDialog = SettingDialog.TAKE_PROFIT }
            )
            HorizontalDivider(color = NeoColors.CardBorder)
            SettingNavRow(
                icon = Icons.Filled.TrendingUp,
                iconTint = NeoColors.GoldAmber,
                label = "Nível de Gale",
                value = if (s.smartMartingaleEnabled) "Smart G${s.maxGaleLevel}" else "Desligado",
                onClick = { activeDialog = SettingDialog.GALE }
            )
            HorizontalDivider(color = NeoColors.CardBorder)
            SettingNavRow(
                icon = Icons.Filled.Schedule,
                iconTint = NeoColors.PurpleNeon,
                label = "Duração dos Tickets",
                value = "${s.defaultTicketMinutes} min",
                onClick = { activeDialog = SettingDialog.DURATION }
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Card Preferências do App
        NeoGlassCard(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.Notifications,
                        contentDescription = null,
                        tint = NeoColors.PurpleNeon,
                        modifier = Modifier.size(21.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("Notificações", color = NeoColors.TextPrimary, fontSize = 14.5.sp)
                }
                Switch(
                    checked = s.notificationsEnabled,
                    onCheckedChange = { checked ->
                        onUpdateSettings { it.copy(notificationsEnabled = checked) }
                    },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = NeoColors.GreenWin
                    )
                )
            }
            HorizontalDivider(color = NeoColors.CardBorder)
            SettingNavRow(
                icon = Icons.Filled.Brightness2,
                iconTint = NeoColors.CyanPrimary,
                label = "Tema do App",
                value = s.themeName,
                onClick = { activeDialog = SettingDialog.THEME }
            )
            HorizontalDivider(color = NeoColors.CardBorder)
            SettingNavRow(
                icon = Icons.Filled.Info,
                iconTint = NeoColors.CyanPrimary,
                label = "Sobre o App",
                value = "v1.0.0",
                onClick = { activeDialog = SettingDialog.ABOUT }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedButton(
            onClick = onExitToSplash,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, NeoColors.BlueElectric),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = NeoColors.SurfaceCard,
                contentColor = NeoColors.TextPrimary
            )
        ) {
            Text("Sair", fontSize = 15.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(10.dp))
    }

    // Diálogos de configuração
    when (activeDialog) {
        SettingDialog.STAKE -> OptionPickerDialog(
            title = "Stake Padrão (Base G0)",
            options = listOf(1.00 to "$1.00", 2.00 to "$2.00", 5.00 to "$5.00"),
            onSelect = { v -> onUpdateSettings { it.copy(baseStakeUsd = v) } },
            onDismiss = { activeDialog = null }
        )
        SettingDialog.STOP_LOSS -> OptionPickerDialog(
            title = "Stop Loss por Sessão",
            options = listOf(0.15 to "15%", 0.20 to "20% (Recomendado)", 0.25 to "25%"),
            onSelect = { v -> onUpdateSettings { it.copy(stopLossPct = v) } },
            onDismiss = { activeDialog = null }
        )
        SettingDialog.TAKE_PROFIT -> OptionPickerDialog(
            title = "Take Profit por Sessão",
            options = listOf(0.20 to "20%", 0.25 to "25% (Recomendado)", 0.35 to "35%"),
            onSelect = { v -> onUpdateSettings { it.copy(takeProfitPct = v) } },
            onDismiss = { activeDialog = null }
        )
        SettingDialog.GALE -> OptionPickerDialog(
            title = "Martingale Inteligente (Teto Rígido)",
            options = listOf(0 to "Desligado (G0)", 1 to "Smart G1", 2 to "Smart G2 (Padrão)"),
            onSelect = { lvl ->
                onUpdateSettings {
                    it.copy(smartMartingaleEnabled = lvl > 0, maxGaleLevel = lvl)
                }
            },
            onDismiss = { activeDialog = null }
        )
        SettingDialog.DURATION -> OptionPickerDialog(
            title = "Duração Padrão dos Tickets",
            options = listOf(1 to "1 min (M1)", 5 to "5 min (M5)"),
            onSelect = { mins -> onUpdateSettings { it.copy(defaultTicketMinutes = mins) } },
            onDismiss = { activeDialog = null }
        )
        SettingDialog.THEME -> ThemePickerDialog(
            currentTheme = s.appTheme,
            onSelect = { theme -> onUpdateSettings { it.copy(appTheme = theme) } },
            onDismiss = { activeDialog = null }
        )
        SettingDialog.ABOUT -> AlertDialog(
            onDismissRequest = { activeDialog = null },
            containerColor = NeoColors.SurfaceCard,
            title = { Text("IQ Option NEO v1.0.0", color = NeoColors.TextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "Interface operacional 100% Kotlin baseada no Agente Autônomo DEMO.\n\n" +
                        "• Histórico base: 38 trades reais em DEMO ($43.88 -> $53.54)\n" +
                        "• Travas: PRACTICE-only, Circuit Breaker (3 losses) e Smart Gale G2.",
                    color = NeoColors.TextSecondary,
                    fontSize = 13.5.sp
                )
            },
            dismissButton = {
                TextButton(onClick = {
                    onResetData()
                    activeDialog = null
                }) {
                    Text("Restaurar Base 38 Trades", color = NeoColors.Gold)
                }
            },
            confirmButton = {
                TextButton(onClick = { activeDialog = null }) {
                    Text("Fechar", color = NeoColors.CyanPrimary)
                }
            }
        )
        null -> Unit
    }
}

@Composable
private fun SettingNavRow(
    icon: ImageVector,
    iconTint: Color,
    label: String,
    value: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(imageVector = icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(21.dp))
            Spacer(modifier = Modifier.width(12.dp))
            Text(text = label, color = NeoColors.TextPrimary, fontSize = 14.5.sp)
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text = value, color = NeoColors.TextSecondary, fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.width(4.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = NeoColors.TextMuted,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun <T> OptionPickerDialog(
    title: String,
    options: List<Pair<T, String>>,
    onSelect: (T) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = NeoColors.SurfaceCard,
        title = { Text(title, color = NeoColors.TextPrimary, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                options.forEach { (value, label) ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(NeoColors.SurfaceElevated)
                            .clickable {
                                onSelect(value)
                                onDismiss()
                            }
                            .padding(horizontal = 14.dp, vertical = 12.dp)
                    ) {
                        Text(label, color = NeoColors.TextPrimary, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", color = NeoColors.CyanPrimary)
            }
        }
    )
}

@Composable
private fun ThemePickerDialog(
    currentTheme: AppThemeOption,
    onSelect: (AppThemeOption) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = NeoColors.SurfaceCard,
        title = { Text("Escolher Tema do App", color = NeoColors.TextPrimary, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                AppThemeOption.entries.forEach { option ->
                    val p = paletteForTheme(option)
                    val selected = option == currentTheme
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (selected) NeoColors.BlueElectric.copy(alpha = 0.22f) else NeoColors.SurfaceElevated)
                            .clickable {
                                onSelect(option)
                                onDismiss()
                            }
                            .padding(horizontal = 12.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(16.dp)
                                    .clip(CircleShape)
                                    .background(p.bgDeep)
                            )
                            Box(
                                modifier = Modifier
                                    .size(16.dp)
                                    .clip(CircleShape)
                                    .background(p.cyanPrimary)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = option.displayName,
                                color = NeoColors.TextPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                            Text(
                                text = option.description,
                                color = NeoColors.TextSecondary,
                                fontSize = 11.5.sp
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Fechar", color = NeoColors.CyanPrimary)
            }
        }
    )
}
