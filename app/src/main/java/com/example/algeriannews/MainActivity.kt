package com.example.algeriannews

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.room.Room
import com.example.algeriannews.data.local.AppDatabase
import com.example.algeriannews.data.repository.NewsRepository
import com.example.algeriannews.data.scraper.NewsScraper
import com.example.algeriannews.navigation.NewsNavGraph
import com.example.algeriannews.ui.viewmodel.NewsViewModel
import com.example.algeriannews.ui.viewmodel.NewsViewModelFactory

class MainActivity : ComponentActivity() {
    private val database: AppDatabase by lazy {
        Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java,
            "algerian_news.db"
        ).build()
    }

    private val newsRepository: NewsRepository by lazy {
        NewsRepository(
            articleDao = database.articleDao(),
            newsScraper = NewsScraper()
        )
    }

    private val newsViewModel: NewsViewModel by viewModels {
        NewsViewModelFactory(newsRepository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AlgerianNewsApp(newsViewModel = newsViewModel)
        }
    }
}

@Composable
private fun AlgerianNewsApp(newsViewModel: NewsViewModel) {
    MaterialTheme {
        NewsNavGraph(newsViewModel = newsViewModel)
    }
}
