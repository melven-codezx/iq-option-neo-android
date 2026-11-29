package com.iqoption.neo.domain.model

enum class NewsCategory(val label: String) {
    ECONOMICS("Econômicas"),
    MARKET("Mercado"),
    FOREX("Forex")
}

enum class NewsArtType {
    US_FED,
    EURO_ZONE,
    GOLD_BULLION,
    TECH_OTC,
    JPY_BOJ
}

data class NewsArticle(
    val id: String,
    val category: NewsCategory,
    val title: String,
    val summary: String,
    val timeAgo: String,
    val currencyTag: String,
    val artType: NewsArtType
)
