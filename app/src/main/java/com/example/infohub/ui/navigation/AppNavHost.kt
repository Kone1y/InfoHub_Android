package com.example.infohub.ui.navigation

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.*
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.infohub.data.model.Article
import com.example.infohub.ui.screens.home.ArticleDetailScreen
import com.example.infohub.ui.screens.home.HomeScreen
import com.example.infohub.ui.screens.notes.NotesPlaceholderScreen
import com.example.infohub.ui.screens.profile.ProfileScreen
import com.example.infohub.ui.screens.todo.TodoPlaceholderScreen
import com.example.infohub.ui.screens.weather.CitySearchScreen
import com.example.infohub.ui.screens.weather.WeatherScreen
import com.example.infohub.viewmodel.*
import com.google.gson.Gson

object Routes {
    const val HOME = "home"
    const val WEATHER = "weather"
    const val TODO = "todo"
    const val NOTES = "notes"
    const val PROFILE = "profile"
    const val ARTICLE_DETAIL = "article_detail"
    const val CITY_SEARCH = "city_search"
    const val BOOKMARKS = "bookmarks"
}

@Composable
fun AppNavHost(
    navController: NavHostController,
    homeViewModel: HomeViewModel,
    weatherViewModel: WeatherViewModel,
    profileViewModel: ProfileViewModel,
    onThemeModeChange: (ThemeMode) -> Unit
) {
    NavHost(
        navController = navController,
        startDestination = Routes.HOME,
        enterTransition = { fadeIn() },
        exitTransition = { fadeOut() }
    ) {
        composable(Routes.HOME) {
            HomeScreen(
                viewModel = homeViewModel,
                onArticleClick = { article ->
                    val json = Gson().toJson(article)
                    val encoded = java.net.URLEncoder.encode(json, "UTF-8")
                    navController.navigate("${Routes.ARTICLE_DETAIL}/$encoded")
                },
                onBookmarksClick = {
                    navController.navigate(Routes.BOOKMARKS)
                }
            )
        }

        composable(Routes.WEATHER) {
            WeatherScreen(
                viewModel = weatherViewModel,
                onCitySearchClick = {
                    navController.navigate(Routes.CITY_SEARCH)
                }
            )
        }

        composable(Routes.TODO) {
            TodoPlaceholderScreen()
        }

        composable(Routes.NOTES) {
            NotesPlaceholderScreen()
        }

        composable(Routes.PROFILE) {
            ProfileScreen(
                viewModel = profileViewModel,
                onThemeModeChange = onThemeModeChange
            )
        }

        composable(
            route = "${Routes.ARTICLE_DETAIL}/{articleJson}",
            arguments = listOf(navArgument("articleJson") { type = NavType.StringType })
        ) { backStackEntry ->
            val encodedJson = backStackEntry.arguments?.getString("articleJson") ?: ""
            val json = runCatching { java.net.URLDecoder.decode(encodedJson, "UTF-8") }.getOrDefault("")
            val article = runCatching { Gson().fromJson(json, Article::class.java) }.getOrNull()
            if (article != null) {
                val isBookmarked = homeViewModel.uiState.value.bookmarkedIds
                    .contains(article.id.ifEmpty { article.url })

                ArticleDetailScreen(
                    article = article,
                    isBookmarked = isBookmarked,
                    onBack = { navController.popBackStack() },
                    onToggleBookmark = { homeViewModel.toggleBookmark(article) }
                )
            } else {
                LaunchedEffect(Unit) { navController.popBackStack() }
            }
        }

        composable(Routes.CITY_SEARCH) {
            CitySearchScreen(
                viewModel = viewModel(),
                onCitySelected = { city ->
                    weatherViewModel.changeCity(city)
                    navController.popBackStack()
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.BOOKMARKS) {
            // Bookmark list - placeholder for now, full implementation in Phase 2
            TodoPlaceholderScreen()
        }
    }
}
