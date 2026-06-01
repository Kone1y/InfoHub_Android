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
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    viewModel: ProfileViewModel,
    bookmarkCount: Int = 0,
    onBookmarksClick: () -> Unit = {},
    onThemeModeChange: (ThemeMode) -> Unit = {}
) {
    var currentTheme by remember { mutableStateOf(ThemeMode.SYSTEM) }
    var nickname by remember { mutableStateOf("InfoHub 用户") }
    var language by remember { mutableStateOf("zh") }
    var showNicknameDialog by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        launch { viewModel.themeMode.collectLatest { mode -> currentTheme = mode } }
        launch { viewModel.nickname.collectLatest { name -> nickname = name } }
        launch { viewModel.language.collectLatest { lang -> language = lang } }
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
            // User header
            ListItem(
                headlineContent = { Text(nickname) },
                leadingContent = {
                    Icon(
                        Icons.Default.Person,
                        contentDescription = null,
                        modifier = Modifier.size(40.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                },
                trailingContent = {
                    TextButton(onClick = { showNicknameDialog = true }) {
                        Text("编辑")
                    }
                }
            )

            Divider()

            ListItem(
                headlineContent = { Text("我的收藏") },
                supportingContent = { Text("$bookmarkCount 篇文章") },
                leadingContent = { Icon(Icons.Default.Bookmark, contentDescription = null) },
                modifier = Modifier.clickable(onClick = onBookmarksClick)
            )

            Divider()

            // Theme settings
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
                            onClick = {
                                scope.launch { viewModel.setThemeMode(mode) }
                                onThemeModeChange(mode)
                            }
                        )
                    },
                    modifier = Modifier.clickable {
                        scope.launch { viewModel.setThemeMode(mode) }
                        onThemeModeChange(mode)
                    }
                )
            }

            Divider()

            // Language settings
            Text(
                text = "语言设置",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.outline,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )

            listOf(
                "zh" to "中文",
                "en" to "English"
            ).forEach { (code, label) ->
                ListItem(
                    headlineContent = { Text(label) },
                    leadingContent = {
                        RadioButton(
                            selected = language == code,
                            onClick = {
                                scope.launch { viewModel.setLanguage(code) }
                            }
                        )
                    },
                    modifier = Modifier.clickable {
                        scope.launch { viewModel.setLanguage(code) }
                    }
                )
            }

            Divider()

            // About
            Text(
                text = "关于",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.outline,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )

            ListItem(
                headlineContent = { Text("版本") },
                supportingContent = { Text("2.0.0 (Phase 1+2)") },
                leadingContent = { Icon(Icons.Default.Info, contentDescription = null) }
            )
        }
    }

    // Nickname dialog
    if (showNicknameDialog) {
        var editName by remember { mutableStateOf(nickname) }
        AlertDialog(
            onDismissRequest = { showNicknameDialog = false },
            title = { Text("编辑昵称") },
            text = {
                OutlinedTextField(
                    value = editName,
                    onValueChange = { editName = it },
                    singleLine = true,
                    label = { Text("昵称") }
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    scope.launch { viewModel.setNickname(editName) }
                    showNicknameDialog = false
                }) { Text("保存") }
            },
            dismissButton = {
                TextButton(onClick = { showNicknameDialog = false }) { Text("取消") }
            }
        )
    }
}
