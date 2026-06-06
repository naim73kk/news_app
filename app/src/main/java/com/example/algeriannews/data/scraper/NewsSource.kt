package com.example.algeriannews.data.scraper

data class NewsSource(
    val name: String,
    val homeUrl: String,
    val domain: String,
    val articlePathRegex: Regex,
    val blockedPaths: Set<String>,
    val titleSelectors: List<String>,
    val contentSelectors: List<String>,
    val linkSelectors: List<String>
)
