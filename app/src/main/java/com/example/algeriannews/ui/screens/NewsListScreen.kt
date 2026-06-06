package com.example.algeriannews.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.algeriannews.data.model.Article
import com.example.algeriannews.ui.viewmodel.NewsUiState
import java.text.DateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewsListScreen(
    uiState: NewsUiState,
    onRefresh: () -> Unit,
    onArticleClick: (Article) -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    Text(text = "Algerian News")
                },
                actions = {
                    TextButton(
                        onClick = onRefresh,
                        enabled = !uiState.isLoading
                    ) {
                        Text(text = "Refresh")
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when {
                uiState.isLoading -> {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                uiState.articles.isNotEmpty() -> {
                    ArticleList(
                        articles = uiState.articles,
                        errorMessage = uiState.errorMessage,
                        insertedCount = uiState.insertedCount,
                        onArticleClick = onArticleClick
                    )
                }

                uiState.errorMessage != null -> {
                    StateMessage(
                        title = "Refresh failed",
                        message = uiState.errorMessage,
                        buttonText = "Try again",
                        onButtonClick = onRefresh
                    )
                }

                uiState.articles.isEmpty() -> {
                    StateMessage(
                        title = "No articles yet",
                        message = "Refresh to load the latest Algerian news.",
                        buttonText = "Refresh",
                        onButtonClick = onRefresh
                    )
                }

                else -> Unit
            }
        }
    }
}

@Composable
private fun ArticleList(
    articles: List<Article>,
    errorMessage: String?,
    insertedCount: Int?,
    onArticleClick: (Article) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        errorMessage?.let { message ->
            item {
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }

        insertedCount?.let { count ->
            item {
                Text(
                    text = "$count new article${if (count == 1) "" else "s"} added",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        items(
            items = articles,
            key = { article -> article.id }
        ) { article ->
            ArticleCard(
                article = article,
                onClick = { onArticleClick(article) }
            )
        }
    }
}

@Composable
private fun ArticleCard(
    article: Article,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = article.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = article.source,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = formatDate(article.createdAt),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Text(
                text = article.content,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )

            Button(
                onClick = onClick,
                modifier = Modifier.align(Alignment.End)
            ) {
                Text(text = "Open")
            }
        }
    }
}

@Composable
private fun StateMessage(
    title: String,
    message: String,
    buttonText: String,
    onButtonClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )
        Text(
            text = message,
            modifier = Modifier.padding(top = 8.dp),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Button(
            onClick = onButtonClick,
            modifier = Modifier.padding(top = 20.dp)
        ) {
            Text(text = buttonText)
        }
    }
}

private fun formatDate(timestamp: Long): String {
    return DateFormat
        .getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT, Locale.getDefault())
        .format(Date(timestamp))
}

@Preview(showBackground = true)
@Composable
private fun NewsListScreenPreview() {
    MaterialTheme {
        NewsListScreen(
            uiState = NewsUiState(
                articles = listOf(
                    Article(
                        id = 1,
                        title = "Algerian News headline",
                        content = "A short article preview appears here so readers can scan the story before opening it.",
                        link = "https://example.com/article",
                        source = "ObservAlgerie",
                        createdAt = System.currentTimeMillis()
                    )
                ),
                insertedCount = 1
            ),
            onRefresh = {},
            onArticleClick = {}
        )
    }
}
