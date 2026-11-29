package com.iqoption.neo.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Article
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.iqoption.neo.ui.navigation.NeoRoute
import com.iqoption.neo.ui.theme.NeoColors

data class BottomTabItem(
    val route: String,
    val label: String,
    val icon: ImageVector
)

val neoBottomTabs = listOf(
    BottomTabItem(NeoRoute.DASHBOARD, "Início", Icons.Filled.Home),
    BottomTabItem(NeoRoute.STRATEGIES, "Estratégias", Icons.Filled.ShowChart),
    BottomTabItem(NeoRoute.HISTORY, "Histórico", Icons.Filled.History),
    BottomTabItem(NeoRoute.NEWS, "Notícias", Icons.Filled.Article),
    BottomTabItem(NeoRoute.SETTINGS, "Definições", Icons.Filled.Settings)
)

@Composable
fun NeoBottomBar(
    currentRoute: String?,
    onNavigate: (String) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(NeoColors.BgMid)
            .border(width = 1.dp, color = NeoColors.CardBorder)
            .navigationBarsPadding()
            .padding(vertical = 8.dp, horizontal = 4.dp),
        horizontalArrangement = Arrangement.SpaceAround,
        verticalAlignment = Alignment.CenterVertically
    ) {
        neoBottomTabs.forEach { tab ->
            val selected = currentRoute == tab.route
            val tint = if (selected) NeoColors.CyanPrimary else NeoColors.TextMuted
            Column(
                modifier = Modifier
                    .clickable { onNavigate(tab.route) }
                    .padding(horizontal = 8.dp, vertical = 2.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Icon(
                    imageVector = tab.icon,
                    contentDescription = tab.label,
                    tint = tint,
                    modifier = Modifier.size(22.dp)
                )
                Text(
                    text = tab.label,
                    color = tint,
                    fontSize = 11.sp,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                )
            }
        }
    }
}
