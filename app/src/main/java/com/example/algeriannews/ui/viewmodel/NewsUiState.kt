package com.example.algeriannews.ui.viewmodel

import com.example.algeriannews.data.model.Article

data class NewsUiState(
    val isLoading: Boolean = false,
    val articles: List<Article> = emptyList(),
    val errorMessage: String? = null,
    val insertedCount: Int? = null
)
