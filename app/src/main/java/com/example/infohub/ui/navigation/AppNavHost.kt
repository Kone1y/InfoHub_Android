package com.example.infohub.ui.navigation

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
import com.example.infohub.data.db.entity.TodoEntity
import com.example.infohub.data.db.entity.NoteEntity
import com.example.infohub.ui.screens.home.ArticleDetailScreen
import com.example.infohub.ui.screens.home.HomeScreen
import com.example.infohub.ui.screens.notes.NoteEditorScreen
import com.example.infohub.ui.screens.notes.NotesScreen
import com.example.infohub.ui.screens.profile.ProfileScreen
import com.example.infohub.ui.screens.todo.AddTodoScreen
import com.example.infohub.ui.screens.todo.TodoScreen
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
    const val ADD_TODO = "add_todo"
    const val EDIT_TODO = "edit_todo/{todoId}"
    const val ADD_NOTE = "add_note"
    const val EDIT_NOTE = "edit_note/{noteId}"
    const val BOOKMARKS = "bookmarks"
}

@Composable
fun AppNavHost(
    navController: NavHostController,
    homeViewModel: HomeViewModel,
    weatherViewModel: WeatherViewModel,
    profileViewModel: ProfileViewModel,
    todoViewModel: TodoViewModel,
    notesViewModel: NotesViewModel,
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
                onBookmarksClick = { navController.navigate(Routes.BOOKMARKS) }
            )
        }

        composable(Routes.WEATHER) {
            WeatherScreen(
                viewModel = weatherViewModel,
                onCitySearchClick = { navController.navigate(Routes.CITY_SEARCH) }
            )
        }

        composable(Routes.TODO) {
            TodoScreen(
                viewModel = todoViewModel,
                onAddTodo = { navController.navigate(Routes.ADD_TODO) },
                onEditTodo = { todoId ->
                    navController.navigate("${Routes.EDIT_TODO}/$todoId")
                }
            )
        }

        composable(Routes.NOTES) {
            NotesScreen(
                viewModel = notesViewModel,
                onAddNote = { navController.navigate(Routes.ADD_NOTE) },
                onEditNote = { noteId ->
                    navController.navigate("${Routes.EDIT_NOTE}/$noteId")
                }
            )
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

        composable(Routes.ADD_TODO) {
            AddTodoScreen(
                onSave = { todo ->
                    todoViewModel.addTodo(todo)
                    navController.popBackStack()
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Routes.EDIT_TODO,
            arguments = listOf(navArgument("todoId") { type = NavType.LongType })
        ) { backStackEntry ->
            val todoId = backStackEntry.arguments?.getLong("todoId") ?: 0L
            LaunchedEffect(todoId) {
                val todo = todoViewModel.uiState.value.allTodos.find { it.id == todoId }
                if (todo != null) {
                    navController.currentBackStackEntry?.savedStateHandle?.set("editTodo", todo)
                }
            }
            val savedTodo = navController.currentBackStackEntry
                ?.savedStateHandle
                ?.getStateFlow<TodoEntity?>("editTodo", null)
                ?.collectAsState()
                ?.value

            if (savedTodo != null) {
                AddTodoScreen(
                    existingTodo = savedTodo,
                    onSave = { todo ->
                        todoViewModel.updateTodo(todo)
                        navController.popBackStack()
                    },
                    onBack = { navController.popBackStack() }
                )
            } else {
                LaunchedEffect(Unit) { navController.popBackStack() }
            }
        }

        composable(Routes.ADD_NOTE) {
            NoteEditorScreen(
                onSave = { note ->
                    notesViewModel.addNote(note)
                    navController.popBackStack()
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Routes.EDIT_NOTE,
            arguments = listOf(navArgument("noteId") { type = NavType.LongType })
        ) { backStackEntry ->
            val noteId = backStackEntry.arguments?.getLong("noteId") ?: 0L
            val existingNote = remember(notesViewModel) {
                kotlinx.coroutines.runBlocking {
                    try { notesViewModel.uiState.value.allNotes.find { it.id == noteId } }
                    catch (_: Exception) { null }
                }
            }
            // For safety, use LaunchedEffect pattern similar to edit todo
            LaunchedEffect(noteId) {
                val note = notesViewModel.uiState.value.allNotes.find { it.id == noteId }
                if (note != null) {
                    navController.currentBackStackEntry?.savedStateHandle?.set("editNote", note)
                }
            }
            val savedNote = navController.currentBackStackEntry
                ?.savedStateHandle
                ?.getStateFlow<NoteEntity?>("editNote", null)
                ?.collectAsState()
                ?.value

            if (savedNote != null) {
                NoteEditorScreen(
                    existingNote = savedNote,
                    onSave = { note ->
                        notesViewModel.updateNote(note)
                        navController.popBackStack()
                    },
                    onBack = { navController.popBackStack() }
                )
            } else {
                LaunchedEffect(Unit) { navController.popBackStack() }
            }
        }

        composable(Routes.BOOKMARKS) {
            // Bookmark list placeholder - reuse Todo screen pattern
            NotesScreen(
                viewModel = notesViewModel,
                onAddNote = { navController.navigate(Routes.ADD_NOTE) },
                onEditNote = { navController.navigate("${Routes.EDIT_NOTE}/$it") }
            )
        }
    }
}
