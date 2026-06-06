package com.example.algeriannews.data.scraper

object NewsSources {
    val all: List<NewsSource> = listOf(
        NewsSource(
            name = "ObservAlgerie",
            homeUrl = "https://observalgerie.com/",
            domain = "observalgerie.com",
            articlePathRegex = Regex("^/\\d{4}/\\d{2}/\\d{2}/[^/]+/[^/]+/?$"),
            blockedPaths = emptySet(),
            titleSelectors = listOf(
                "h1.entry-title",
                "h1"
            ),
            contentSelectors = listOf(
                "div.entry-content[itemprop=text]",
                "div.entry-content"
            ),
            linkSelectors = listOf(
                "a"
            )
        ),
        NewsSource(
            name = "TSA Algerie - Diasporas",
            homeUrl = "https://www.tsa-algerie.com/category/diasporas/",
            domain = "www.tsa-algerie.com",
            articlePathRegex = Regex("^/[^/?#]+/?$"),
            blockedPaths = setOf(
                "/category/diasporas/",
                "/category/actualite/",
                "/category/economie/",
                "/category/societe/",
                "/category/sport/",
                "/category/international/",
                "/category/videos/",
                "/contact/",
                "/publicite/",
                "/abonnement/",
                "/conditions-generales/",
                "/mentions-legales/",
                "/politique-de-confidentialite/"
            ),
            titleSelectors = listOf(
                "h1.article-title",
                "h1"
            ),
            contentSelectors = listOf(
                "div.article-content[itemprop=articleBody]",
                "div.article-content"
            ),
            linkSelectors = listOf(
                "a"
            )
        ),
        NewsSource(
            name = "Visa Algerie",
            homeUrl = "https://www.visa-algerie.com/",
            domain = "visa-algerie.com",
            articlePathRegex = Regex("^/[^/?#]+/?$"),
            blockedPaths = setOf(
                "/",
                "/actualites/",
                "/category/",
                "/videos/",
                "/lieux/",
                "/contact/",
                "/mentions-legales/",
                "/a-propos-de-nous/",
                "/demande-de-visa-pour-lalgerie-en-2024/",
                "/algerie-ferries-billet-de-bateau-prix-et-conseils/",
                "/passeport-algerie-demande-renouvellement-expiration-et-prix/",
                "/air-algerie-informations-et-guide-pratique/"
            ),
            titleSelectors = listOf(
                "h1.main-title",
                "h1"
            ),
            contentSelectors = listOf(
                "section.post-content"
            ),
            linkSelectors = listOf(
                "h2.main-title a",
                "a"
            )
        )
    )
}
