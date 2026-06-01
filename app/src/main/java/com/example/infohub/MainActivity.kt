package com.example.infohub

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.infohub.ui.navigation.AppNavHost
import com.example.infohub.ui.navigation.Routes
import com.example.infohub.ui.theme.InfoHubTheme
import com.example.infohub.viewmodel.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val app = application as InfoHubApp

        setContent {
            var darkTheme by remember { mutableStateOf(false) }

            InfoHubTheme(darkTheme = darkTheme) {
                InfoHubAppContent(
                    app = app,
                    darkTheme = darkTheme,
                    onDarkThemeChange = { darkTheme = it }
                )
            }
        }
    }
}

data class BottomNavItem(
    val route: String,
    val label: String,
    val icon: ImageVector
)

val bottomNavItems = listOf(
    BottomNavItem(Routes.HOME, "首页", Icons.Default.Home),
    BottomNavItem(Routes.WEATHER, "天气", Icons.Default.Cloud),
    BottomNavItem(Routes.TODO, "待办", Icons.Default.CheckCircle),
    BottomNavItem(Routes.NOTES, "笔记", Icons.Default.EditNote),
    BottomNavItem(Routes.PROFILE, "我的", Icons.Default.Person)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InfoHubAppContent(
    app: InfoHubApp,
    darkTheme: Boolean,
    onDarkThemeChange: (Boolean) -> Unit
) {
    val navController = rememberNavController()

    val homeViewModel: HomeViewModel = viewModel(
        factory = HomeViewModelFactory(app.articleRepository)
    )
    val weatherViewModel: WeatherViewModel = viewModel(
        factory = WeatherViewModelFactory(app.weatherRepository)
    )
    val profileViewModel = ProfileViewModel(context = app)
    val todoViewModel: TodoViewModel = viewModel(
        factory = TodoViewModelFactory(app.database.todoDao())
    )
    val notesViewModel: NotesViewModel = viewModel(
        factory = NotesViewModelFactory(app.database.noteDao())
    )

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    val showBottomBar = bottomNavItems.any { item ->
        currentDestination?.hierarchy?.any { it.route == item.route } == true
    }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    bottomNavItems.forEach { item ->
                        val selected = currentDestination?.hierarchy?.any { it.route == item.route } == true
                        NavigationBarItem(
                            icon = { Icon(item.icon, contentDescription = item.label) },
                            label = { Text(item.label) },
                            selected = selected,
                            onClick = {
                                if (!selected) {
                                    navController.navigate(item.route) {
                                        popUpTo(Routes.HOME) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            }
                        )
                    }
                }
            }
        }
    ) { _ ->
        AppNavHost(
            navController = navController,
            homeViewModel = homeViewModel,
            weatherViewModel = weatherViewModel,
            profileViewModel = profileViewModel,
            todoViewModel = todoViewModel,
            notesViewModel = notesViewModel,
            onThemeModeChange = { mode ->
                when (mode) {
                    ThemeMode.SYSTEM -> {}
                    ThemeMode.LIGHT -> onDarkThemeChange(false)
                    ThemeMode.DARK -> onDarkThemeChange(true)
                }
            }
        )
    }
}
