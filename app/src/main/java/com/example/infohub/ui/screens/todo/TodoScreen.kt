package com.example.infohub.ui.screens.todo

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.infohub.ui.components.CalendarView
import com.example.infohub.ui.components.TodoItem
import com.example.infohub.viewmodel.*
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodoScreen(
    viewModel: TodoViewModel,
    onAddTodo: () -> Unit,
    onEditTodo: (Long) -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    var currentMonth by remember { mutableStateOf(Calendar.getInstance()) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("待办日程", style = MaterialTheme.typography.headlineMedium) }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddTodo) {
                Icon(Icons.Default.Add, contentDescription = "添加待办")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Calendar
            CalendarView(
                currentMonth = currentMonth,
                selectedDate = uiState.selectedDate,
                todosForMonth = uiState.allTodos,
                onDateSelected = { viewModel.selectDate(it) },
                onMonthChanged = { currentMonth = it }
            )

            Divider(modifier = Modifier.padding(vertical = 8.dp))

            // Selected date todos
            val dateStr = "${uiState.selectedDate.get(Calendar.MONTH) + 1}月${uiState.selectedDate.get(Calendar.DAY_OF_MONTH)}日的待办"
            Text(
                text = dateStr,
                style = MaterialTheme.typography.titleSmall,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                color = MaterialTheme.colorScheme.outline
            )

            val todosToShow = if (uiState.showCompleted) {
                uiState.activeTodos + uiState.completedTodos
            } else {
                uiState.activeTodos
            }

            // Filter by selected date
            val filteredTodos = remember(uiState.selectedDate, todosToShow) {
                val selCal = uiState.selectedDate
                todosToShow.filter { todo ->
                    todo.dueDate?.let { dueDate ->
                        val dueCal = Calendar.getInstance().apply { timeInMillis = dueDate }
                        dueCal.get(Calendar.YEAR) == selCal.get(Calendar.YEAR) &&
                        dueCal.get(Calendar.MONTH) == selCal.get(Calendar.MONTH) &&
                        dueCal.get(Calendar.DAY_OF_MONTH) == selCal.get(Calendar.DAY_OF_MONTH)
                    } ?: false
                }
            }

            if (filteredTodos.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "当天没有待办",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.outline
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(vertical = 4.dp)
                ) {
                    items(filteredTodos, key = { it.id }) { todo ->
                        TodoItem(
                            todo = todo,
                            onToggleComplete = { viewModel.toggleComplete(todo) },
                            onClick = { onEditTodo(todo.id) },
                            onDelete = { viewModel.deleteTodo(todo) }
                        )
                    }
                }
            }
        }
    }
}
