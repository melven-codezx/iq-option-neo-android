package com.iqoption.neo.ui.screens

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Article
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.iqoption.neo.domain.model.NewsArtType
import com.iqoption.neo.domain.model.NewsArticle
import com.iqoption.neo.domain.model.NewsCategory
import com.iqoption.neo.ui.components.NeoGlassCard
import com.iqoption.neo.ui.state.NeoUiState
import com.iqoption.neo.ui.theme.NeoColors

@Composable
fun NewsScreen(uiState: NeoUiState) {
    var selectedCategory by remember { mutableStateOf(NewsCategory.ECONOMICS) }
    var selectedArticle by remember { mutableStateOf<NewsArticle?>(null) }

    val articles = remember(uiState.news, selectedCategory) {
        if (selectedCategory == NewsCategory.ECONOMICS) {
            uiState.news
        } else {
            uiState.news.filter { it.category == selectedCategory }.ifEmpty { uiState.news }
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
                imageVector = Icons.Filled.Article,
                contentDescription = null,
                tint = NeoColors.CyanPrimary,
                modifier = Modifier.size(23.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Notícias",
                color = NeoColors.TextPrimary,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            NewsCategory.entries.forEach { cat ->
                val selected = cat == selectedCategory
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
                        .clickable { selectedCategory = cat }
                        .padding(vertical = 9.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = cat.label,
                        color = if (selected) Color.White else NeoColors.TextSecondary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(articles, key = { it.id }) { article ->
                NeoGlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { selectedArticle = article },
                    contentPadding = PaddingValues(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        NewsVectorArtwork(artType = article.artType)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = article.title,
                                color = NeoColors.TextPrimary,
                                fontSize = 14.5.sp,
                                fontWeight = FontWeight.Bold,
                                lineHeight = 19.sp
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = article.timeAgo,
                                    color = NeoColors.TextSecondary,
                                    fontSize = 12.sp
                                )
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(NeoColors.SurfaceElevated)
                                        .border(1.dp, NeoColors.CardBorderGlow, RoundedCornerShape(6.dp))
                                        .padding(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = article.currencyTag,
                                        color = NeoColors.CyanPrimary,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    selectedArticle?.let { article ->
        AlertDialog(
            onDismissRequest = { selectedArticle = null },
            containerColor = NeoColors.SurfaceCard,
            title = {
                Text(article.title, color = NeoColors.TextPrimary, fontWeight = FontWeight.Bold)
            },
            text = {
                Text(
                    "${article.summary}\n\nImpacto monitorado: ${article.currencyTag} (${article.timeAgo})",
                    color = NeoColors.TextSecondary,
                    fontSize = 14.sp
                )
            },
            confirmButton = {
                TextButton(onClick = { selectedArticle = null }) {
                    Text("Entendido", color = NeoColors.CyanPrimary)
                }
            }
        )
    }
}

@Composable
private fun NewsVectorArtwork(artType: NewsArtType) {
    val bgColors = when (artType) {
        NewsArtType.US_FED -> listOf(Color(0xFF1E3A8A), Color(0xFF7F1D1D))
        NewsArtType.EURO_ZONE -> listOf(Color(0xFF0F2B6B), Color(0xFF1D4ED8))
        NewsArtType.GOLD_BULLION -> listOf(Color(0xFF451A03), Color(0xFFB45309))
        NewsArtType.TECH_OTC -> listOf(Color(0xFF064E3B), Color(0xFF0284C7))
        NewsArtType.JPY_BOJ -> listOf(Color(0xFF312E81), Color(0xFFBE123C))
    }

    Box(
        modifier = Modifier
            .size(width = 96.dp, height = 74.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(Brush.linearGradient(bgColors))
            .border(1.dp, NeoColors.CardBorder, RoundedCornerShape(10.dp))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            when (artType) {
                NewsArtType.US_FED -> {
                    for (i in 0..4) {
                        drawRect(
                            color = if (i % 2 == 0) Color.White.copy(alpha = 0.25f) else Color(0xFFEF4444).copy(alpha = 0.45f),
                            topLeft = Offset(0f, i * (size.height / 5f)),
                            size = Size(size.width, size.height / 7f)
                        )
                    }
                    drawRect(color = Color(0xFF1E3A8A), size = Size(size.width * 0.45f, size.height * 0.55f))
                }
                NewsArtType.EURO_ZONE -> {
                    drawCircle(
                        color = NeoColors.Gold,
                        radius = 24f,
                        center = Offset(size.width / 2f, size.height / 2f),
                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 4f)
                    )
                }
                NewsArtType.GOLD_BULLION -> {
                    drawRoundRect(
                        color = NeoColors.Gold,
                        topLeft = Offset(size.width * 0.16f, size.height * 0.42f),
                        size = Size(size.width * 0.68f, size.height * 0.34f),
                        cornerRadius = CornerRadius(8f, 8f)
                    )
                    drawRoundRect(
                        color = Color(0xFFFDE047),
                        topLeft = Offset(size.width * 0.26f, size.height * 0.24f),
                        size = Size(size.width * 0.48f, size.height * 0.24f),
                        cornerRadius = CornerRadius(6f, 6f)
                    )
                }
                NewsArtType.TECH_OTC, NewsArtType.JPY_BOJ -> {
                    for (i in 0..3) {
                        val h = (0.28f + i * 0.15f) * size.height
                        drawRoundRect(
                            color = NeoColors.CyanBright.copy(alpha = 0.85f),
                            topLeft = Offset(18f + i * 20f, size.height - h - 10f),
                            size = Size(12f, h),
                            cornerRadius = CornerRadius(3f, 3f)
                        )
                    }
                }
            }
        }
    }
}
