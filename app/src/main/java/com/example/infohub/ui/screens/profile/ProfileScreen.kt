package com.example.infohub.ui.screens.profile

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.infohub.viewmodel.ProfileViewModel
import com.example.infohub.viewmodel.ThemeMode
import kotlinx.coroutines.flow.collectLatest

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    viewModel: ProfileViewModel,
    bookmarkCount: Int = 0,
    onBookmarksClick: () -> Unit = {},
    onThemeModeChange: (ThemeMode) -> Unit = {}
) {
    var currentTheme by remember { mutableStateOf(ThemeMode.SYSTEM) }

    LaunchedEffect(Unit) {
        viewModel.themeMode.collectLatest { mode ->
            currentTheme = mode
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("我的") })
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {
            ListItem(
                headlineContent = { Text("InfoHub 用户") },
                leadingContent = {
                    Icon(
                        Icons.Default.Person,
                        contentDescription = null,
                        modifier = Modifier.size(40.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            )

            Divider()

            ListItem(
                headlineContent = { Text("我的收藏") },
                supportingContent = { Text("$bookmarkCount 篇文章") },
                leadingContent = {
                    Icon(Icons.Default.Bookmark, contentDescription = null)
                },
                modifier = Modifier.clickable(onClick = onBookmarksClick)
            )

            Divider()

            Text(
                text = "外观设置",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.outline,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )

            ThemeMode.values().forEach { mode ->
                ListItem(
                    headlineContent = { Text(mode.label) },
                    leadingContent = {
                        RadioButton(
                            selected = currentTheme == mode,
                            onClick = { onThemeModeChange(mode) }
                        )
                    },
                    modifier = Modifier.clickable { onThemeModeChange(mode) }
                )
            }

            Divider()

            Text(
                text = "关于",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.outline,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )

            ListItem(
                headlineContent = { Text("版本") },
                supportingContent = { Text("1.0.0 (Phase 1)") },
                leadingContent = {
                    Icon(Icons.Default.Info, contentDescription = null)
                }
            )
        }
    }
}
