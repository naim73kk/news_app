package com.example.algeriannews.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.algeriannews.data.model.Article

@Database(
    entities = [Article::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun articleDao(): ArticleDao
}
