package com.example.algeriannews.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.algeriannews.ui.screens.ArticleDetailsScreen
import com.example.algeriannews.ui.screens.NewsListScreen
import com.example.algeriannews.ui.viewmodel.NewsViewModel

private object Routes {
    const val NewsList = "newsList"
    const val ArticleDetails = "articleDetails/{articleId}"
}

@Composable
fun NewsNavGraph(
    newsViewModel: NewsViewModel
) {
    val navController = rememberNavController()
    val uiState by newsViewModel.uiState.collectAsState()

    NavHost(
        navController = navController,
        startDestination = Routes.NewsList
    ) {
        composable(Routes.NewsList) {
            NewsListScreen(
                uiState = uiState,
                onRefresh = newsViewModel::refreshNews,
                onArticleClick = { article ->
                    navController.navigate("articleDetails/${article.id}")
                }
            )
        }

        composable(
            route = Routes.ArticleDetails,
            arguments = listOf(
                navArgument("articleId") {
                    type = NavType.LongType
                }
            )
        ) { backStackEntry ->
            val articleId = backStackEntry.arguments?.getLong("articleId") ?: return@composable
            val articleFlow = remember(articleId) {
                newsViewModel.getArticleById(articleId)
            }
            val article by articleFlow.collectAsState(initial = null)

            ArticleDetailsScreen(
                article = article,
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }
    }
}
