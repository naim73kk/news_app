package com.example.algeriannews.data.repository

import android.util.Log
import com.example.algeriannews.data.local.ArticleDao
import com.example.algeriannews.data.model.Article
import com.example.algeriannews.data.scraper.NewsScraper
import com.example.algeriannews.data.scraper.NewsSources
import kotlinx.coroutines.flow.Flow

private const val TAG = "NewsRepository"

class NewsRepository(
    private val articleDao: ArticleDao,
    private val newsScraper: NewsScraper
) {
    fun getArticles(): Flow<List<Article>> {
        return articleDao.getAllArticles()
    }

    fun getArticleById(articleId: Long): Flow<Article?> {
        return articleDao.getArticleById(articleId)
    }

    suspend fun scrapeNewArticles(): Int {
        var insertedCount = 0

        NewsSources.all.forEach { source ->
            Log.d(TAG, "Scraping source: ${source.name}")

            runCatching {
                val existingLinks = articleDao.getLinksBySource(source.name).toSet()
                val homeHtml = newsScraper.fetchHtml(source.homeUrl)
                if (homeHtml.isBlank()) {
                    Log.w(TAG, "Skipping ${source.name}: homepage is empty")
                    return@runCatching
                }

                val homepageArticles = newsScraper.findHomepageArticles(source, homeHtml)
                if (homepageArticles.isEmpty()) {
                    Log.w(TAG, "Skipping ${source.name}: no article links found")
                    return@runCatching
                }

                val articlesToScrape = if (existingLinks.isEmpty()) {
                    homepageArticles.take(1)
                } else {
                    homepageArticles.takeWhile { articleLink -> articleLink.link !in existingLinks }
                }

                Log.d(
                    TAG,
                    "${source.name}: ${articlesToScrape.size} new candidate articles, ${existingLinks.size} existing links"
                )

                articlesToScrape.asReversed().forEach { articleLink ->
                    runCatching {
                        if (articleDao.articleExists(articleLink.link)) {
                            Log.d(TAG, "Skipping duplicate article: ${articleLink.link}")
                            return@runCatching
                        }

                        val articleHtml = newsScraper.fetchHtml(articleLink.link)
                        if (articleHtml.isBlank()) {
                            Log.w(TAG, "Skipping article with empty HTML: ${articleLink.link}")
                            return@runCatching
                        }

                        val (title, content) = newsScraper.extractArticleDetails(source, articleHtml)

                        if (title.isBlank() || content.isBlank()) {
                            Log.w(TAG, "Skipping article with empty title/content: ${articleLink.link}")
                            return@runCatching
                        }

                        val insertedId = articleDao.insertArticle(
                            Article(
                                title = title,
                                content = content,
                                link = articleLink.link,
                                source = source.name,
                                createdAt = System.currentTimeMillis()
                            )
                        )

                        if (insertedId != -1L) {
                            insertedCount++
                            Log.d(TAG, "Inserted article: ${articleLink.link}")
                        } else {
                            Log.d(TAG, "Room ignored duplicate article: ${articleLink.link}")
                        }
                    }.onFailure { error ->
                        Log.w(TAG, "Failed to scrape article: ${articleLink.link}", error)
                    }
                }
            }.onFailure { error ->
                Log.w(TAG, "Failed to scrape source: ${source.name}", error)
            }
        }

        Log.d(TAG, "Scraping finished. Inserted articles: $insertedCount")
        return insertedCount
    }
}
