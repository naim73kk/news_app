package com.example.algeriannews.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.algeriannews.data.model.Article
import kotlinx.coroutines.flow.Flow

@Dao
interface ArticleDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertArticle(article: Article): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertArticles(articles: List<Article>): List<Long>

    @Query("SELECT * FROM articles ORDER BY createdAt DESC")
    fun getAllArticles(): Flow<List<Article>>

    @Query("SELECT * FROM articles WHERE id = :articleId LIMIT 1")
    fun getArticleById(articleId: Long): Flow<Article?>

    @Query("SELECT link FROM articles WHERE source = :sourceName")
    suspend fun getLinksBySource(sourceName: String): List<String>

    @Query("SELECT EXISTS(SELECT 1 FROM articles WHERE link = :link LIMIT 1)")
    suspend fun articleExists(link: String): Boolean

    @Query("DELETE FROM articles")
    suspend fun deleteAllArticles()
}
