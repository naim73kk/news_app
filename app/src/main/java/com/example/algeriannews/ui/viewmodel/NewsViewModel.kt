package com.example.algeriannews.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.algeriannews.data.model.Article
import com.example.algeriannews.data.repository.NewsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class NewsViewModel(
    private val newsRepository: NewsRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(NewsUiState(isLoading = true))
    val uiState: StateFlow<NewsUiState> = _uiState.asStateFlow()

    init {
        observeArticles()
        refreshNews()
    }

    fun refreshNews() {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    errorMessage = null,
                    insertedCount = null
                )
            }

            runCatching {
                newsRepository.scrapeNewArticles()
            }.onSuccess { insertedCount ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        insertedCount = insertedCount,
                        errorMessage = null
                    )
                }
            }.onFailure {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "Unable to refresh news. Please try again.",
                        insertedCount = null
                    )
                }
            }
        }
    }

    fun getArticleById(articleId: Long): Flow<Article?> {
        return newsRepository.getArticleById(articleId)
    }

    private fun observeArticles() {
        viewModelScope.launch {
            newsRepository.getArticles().collect { articles ->
                _uiState.update {
                    it.copy(articles = articles)
                }
            }
        }
    }
}

class NewsViewModelFactory(
    private val newsRepository: NewsRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(NewsViewModel::class.java)) {
            return NewsViewModel(newsRepository) as T
        }

        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
