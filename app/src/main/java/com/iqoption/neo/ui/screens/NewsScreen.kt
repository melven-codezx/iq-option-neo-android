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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Newspaper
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.iqoption.neo.domain.model.NewsArtType
import com.iqoption.neo.domain.model.NewsArticle
import com.iqoption.neo.domain.model.NewsCategory
import com.iqoption.neo.ui.components.NeoGlassCard
import com.iqoption.neo.ui.state.NeoUiState
import com.iqoption.neo.ui.theme.NeoColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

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
        // Header: ícone jornal + Notícias
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Filled.Newspaper,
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

        // Tabs: Econômicas | Mercado | Forex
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
                        .background(
                            if (selected) {
                                Brush.horizontalGradient(listOf(NeoColors.BlueElectric, NeoColors.CyanPrimary))
                            } else {
                                Brush.horizontalGradient(listOf(NeoColors.SurfaceCard, NeoColors.SurfaceCard))
                            }
                        )
                        .border(
                            1.dp,
                            if (selected) NeoColors.CyanBright else NeoColors.CardBorder,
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
            itemsIndexed(articles, key = { _, item -> item.id }) { index, article ->
                // Os 2 primeiros cards seguem o formato editorial amplo do mockup;
                // o 3º card segue o formato horizontal compacto com barras de ouro à esquerda.
                if (index < 2) {
                    EditorialHeroNewsCard(
                        article = article,
                        bannerHeightDp = if (index == 0) 128 else 118,
                        onClick = { selectedArticle = article }
                    )
                } else {
                    CompactSideNewsCard(
                        article = article,
                        onClick = { selectedArticle = article }
                    )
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
private fun EditorialHeroNewsCard(
    article: NewsArticle,
    bannerHeightDp: Int,
    onClick: () -> Unit
) {
    NeoGlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        borderColor = NeoColors.CardBorderGlow,
        contentPadding = PaddingValues(10.dp)
    ) {
        NewsSceneArtwork(
            artType = article.artType,
            modifier = Modifier
                .fillMaxWidth()
                .height(bannerHeightDp.dp)
                .clip(RoundedCornerShape(10.dp))
                .border(1.dp, NeoColors.CardBorder, RoundedCornerShape(10.dp))
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = article.title,
            color = NeoColors.TextPrimary,
            fontSize = 15.5.sp,
            fontWeight = FontWeight.Bold,
            lineHeight = 20.sp,
            modifier = Modifier.padding(horizontal = 4.dp)
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = article.timeAgo,
                color = NeoColors.TextSecondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
            CurrencyImpactTag(tag = article.currencyTag)
        }
    }
}

@Composable
private fun CompactSideNewsCard(
    article: NewsArticle,
    onClick: () -> Unit
) {
    NeoGlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        borderColor = NeoColors.CardBorderGlow,
        contentPadding = PaddingValues(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            NewsSceneArtwork(
                artType = article.artType,
                modifier = Modifier
                    .size(width = 116.dp, height = 82.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .border(1.dp, NeoColors.CardBorder, RoundedCornerShape(10.dp))
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = article.title,
                    color = NeoColors.TextPrimary,
                    fontSize = 14.5.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 19.sp
                )
                Spacer(modifier = Modifier.height(10.dp))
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
                    CurrencyImpactTag(tag = article.currencyTag)
                }
            }
        }
    }
}

@Composable
private fun CurrencyImpactTag(tag: String) {
    val isGold = tag == "XAU"
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(7.dp))
            .background(if (isGold) NeoColors.GoldBg else NeoColors.SurfaceElevated)
            .border(
                1.dp,
                if (isGold) NeoColors.GoldBorder else NeoColors.CardBorderGlow,
                RoundedCornerShape(7.dp)
            )
            .padding(horizontal = 10.dp, vertical = 3.dp)
    ) {
        Text(
            text = tag,
            color = if (isGold) NeoColors.Gold else NeoColors.CyanPrimary,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.ExtraBold
        )
    }
}

@Composable
private fun NewsSceneArtwork(
    artType: NewsArtType,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        when (artType) {
            NewsArtType.US_FED -> drawFedBuildingScene()
            NewsArtType.EURO_ZONE -> drawEuroCentralBankScene()
            NewsArtType.GOLD_BULLION -> drawGoldVaultScene()
            NewsArtType.TECH_OTC -> drawTechOtcScene()
            NewsArtType.JPY_BOJ -> drawJpyScene()
        }
    }
}

private fun DrawScope.drawFedBuildingScene() {
    val w = size.width
    val h = size.height
    // Céu crepuscular realista atrás do Federal Reserve
    drawRect(
        brush = Brush.verticalGradient(
            listOf(Color(0xFF1E3A5F), Color(0xFF6B7280), Color(0xFFD6B48A))
        )
    )
    // Prédio neoclássico do Fed à direita
    val bLeft = w * 0.34f
    val bWidth = w * 0.64f
    val roofPath = Path().apply {
        moveTo(bLeft - 8f, h * 0.36f)
        lineTo(bLeft + bWidth * 0.50f, h * 0.14f)
        lineTo(bLeft + bWidth + 8f, h * 0.36f)
        close()
    }
    drawPath(roofPath, color = Color(0xFFCBD5E1))
    drawRect(
        color = Color(0xFFE2E8F0),
        topLeft = Offset(bLeft, h * 0.36f),
        size = Size(bWidth, h * 0.56f)
    )
    // Colunas gregas sombreadas
    val colCount = 7
    val colSpace = bWidth / (colCount + 1)
    for (i in 1..colCount) {
        val cx = bLeft + i * colSpace - 5f
        drawRect(
            color = Color(0xFF94A3B8),
            topLeft = Offset(cx, h * 0.40f),
            size = Size(10f, h * 0.50f)
        )
    }
    drawRect(color = Color(0xFF334155), topLeft = Offset(0f, h * 0.90f), size = Size(w, h * 0.10f))

    // Mastro e bandeira dos EUA ondulante à esquerda
    drawLine(
        color = Color(0xFFE2E8F0),
        start = Offset(w * 0.08f, h * 0.06f),
        end = Offset(w * 0.08f, h * 0.96f),
        strokeWidth = 5f,
        cap = StrokeCap.Round
    )
    val flagLeft = w * 0.09f
    val flagW = w * 0.44f
    val flagTop = h * 0.10f
    val flagH = h * 0.62f
    val stripeCount = 9
    val stripeH = flagH / stripeCount
    for (s in 0 until stripeCount) {
        val col = if (s % 2 == 0) Color(0xFFB91C1C) else Color(0xFFF8FAFC)
        drawRect(
            color = col,
            topLeft = Offset(flagLeft, flagTop + s * stripeH),
            size = Size(flagW, stripeH + 1f)
        )
    }
    // Cantão azul com estrelas
    val cantonW = flagW * 0.44f
    val cantonH = stripeH * 5f
    drawRect(
        color = Color(0xFF1E3A8A),
        topLeft = Offset(flagLeft, flagTop),
        size = Size(cantonW, cantonH)
    )
    for (r in 0..2) {
        for (c in 0..4) {
            drawCircle(
                color = Color.White,
                radius = 2.2f,
                center = Offset(
                    flagLeft + 8f + c * (cantonW - 16f) / 4f,
                    flagTop + 7f + r * (cantonH - 14f) / 2f
                )
            )
        }
    }
}

private fun DrawScope.drawEuroCentralBankScene() {
    val w = size.width
    val h = size.height
    drawRect(
        brush = Brush.verticalGradient(
            listOf(Color(0xFF0B1F4D), Color(0xFF1D4ED8), Color(0xFF3B82F6))
        )
    )
    // Torres espelhadas do BCE ao fundo
    val towers = listOf(
        Triple(w * 0.56f, h * 0.16f, w * 0.16f),
        Triple(w * 0.74f, h * 0.08f, w * 0.18f),
        Triple(w * 0.40f, h * 0.32f, w * 0.14f)
    )
    towers.forEach { (tx, ty, tw) ->
        drawRect(
            brush = Brush.verticalGradient(listOf(Color(0xFF93C5FD), Color(0xFF1E3A8A))),
            topLeft = Offset(tx, ty),
            size = Size(tw, h - ty)
        )
        for (row in 1..6) {
            val ly = ty + row * ((h - ty) / 7f)
            drawLine(
                color = Color.White.copy(alpha = 0.25f),
                start = Offset(tx + 3f, ly),
                end = Offset(tx + tw - 3f, ly),
                strokeWidth = 1.5f
            )
        }
    }

    // Bandeira da Zona Euro ondulante à esquerda com círculo de 12 estrelas douradas
    val flagPath = Path().apply {
        moveTo(0f, h * 0.06f)
        cubicTo(w * 0.22f, h * 0.02f, w * 0.36f, h * 0.18f, w * 0.58f, h * 0.10f)
        lineTo(w * 0.58f, h * 0.88f)
        cubicTo(w * 0.36f, h * 0.96f, w * 0.22f, h * 0.80f, 0f, h * 0.84f)
        close()
    }
    drawPath(
        path = flagPath,
        brush = Brush.linearGradient(listOf(Color(0xFF0A2A78), Color(0xFF1E40AF)))
    )
    val cx = w * 0.28f
    val cy = h * 0.48f
    val ringR = minOf(w, h) * 0.24f
    for (i in 0 until 12) {
        val angle = (i * 30.0) * (PI / 180.0)
        val sx = cx + (ringR * cos(angle)).toFloat()
        val sy = cy + (ringR * sin(angle)).toFloat()
        drawCircle(color = Color(0xFFFACC15), radius = 4.2f, center = Offset(sx, sy))
    }
}

private fun DrawScope.drawGoldVaultScene() {
    val w = size.width
    val h = size.height
    drawRect(
        brush = Brush.radialGradient(
            listOf(Color(0xFF451A03), Color(0xFF1F1204), Color(0xFF090603)),
            center = Offset(w * 0.5f, h * 0.5f),
            radius = w * 0.85f
        )
    )
    // Reflexo dourado na base
    drawOval(
        color = Color(0xFFF59E0B).copy(alpha = 0.25f),
        topLeft = Offset(w * 0.10f, h * 0.68f),
        size = Size(w * 0.80f, h * 0.24f)
    )

    fun drawIngot(left: Float, top: Float, iw: Float, ih: Float) {
        drawRoundRect(
            brush = Brush.linearGradient(
                listOf(Color(0xFFFDE047), Color(0xFFF59E0B), Color(0xFFB45309))
            ),
            topLeft = Offset(left, top),
            size = Size(iw, ih),
            cornerRadius = CornerRadius(6f, 6f)
        )
        drawRoundRect(
            color = Color(0xFFFEF08A).copy(alpha = 0.7f),
            topLeft = Offset(left + 3f, top + 3f),
            size = Size(iw - 6f, ih * 0.28f),
            cornerRadius = CornerRadius(4f, 4f)
        )
    }

    drawIngot(w * 0.12f, h * 0.54f, w * 0.44f, h * 0.24f)
    drawIngot(w * 0.44f, h * 0.54f, w * 0.44f, h * 0.24f)
    drawIngot(w * 0.28f, h * 0.30f, w * 0.46f, h * 0.25f)
}

private fun DrawScope.drawTechOtcScene() {
    val w = size.width
    val h = size.height
    drawRect(Brush.linearGradient(listOf(Color(0xFF042F2E), Color(0xFF0C4A6E))))
    for (i in 0..4) {
        val cx = w * (0.16f + i * 0.17f)
        val top = h * (0.62f - i * 0.09f)
        val bh = h * 0.26f
        drawLine(Color(0xFF38BDF8), Offset(cx, top - 12f), Offset(cx, top + bh + 12f), strokeWidth = 3f)
        drawRoundRect(
            color = if (i == 2) Color(0xFFF43F5E) else Color(0xFF10E88A),
            topLeft = Offset(cx - 8f, top),
            size = Size(16f, bh),
            cornerRadius = CornerRadius(4f, 4f)
        )
    }
}

private fun DrawScope.drawJpyScene() {
    val w = size.width
    val h = size.height
    drawRect(Brush.linearGradient(listOf(Color(0xFF1E1B4B), Color(0xFF881337))))
    drawCircle(
        color = Color(0xFFEF4444).copy(alpha = 0.85f),
        radius = minOf(w, h) * 0.28f,
        center = Offset(w * 0.50f, h * 0.48f)
    )
    drawCircle(
        color = Color.White.copy(alpha = 0.4f),
        radius = minOf(w, h) * 0.35f,
        center = Offset(w * 0.50f, h * 0.48f),
        style = Stroke(width = 2.5f)
    )
}
