package com.example.infohub.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.infohub.data.db.dao.TodoDao
import com.example.infohub.data.db.entity.TodoEntity
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.*

data class TodoUiState(
    val activeTodos: List<TodoEntity> = emptyList(),
    val completedTodos: List<TodoEntity> = emptyList(),
    val allTodos: List<TodoEntity> = emptyList(),
    val selectedDate: Calendar = Calendar.getInstance(),
    val selectedView: CalendarView = CalendarView.MONTH,
    val todosForSelectedDate: List<TodoEntity> = emptyList(),
    val showCompleted: Boolean = false,
    val searchQuery: String = ""
)

enum class CalendarView { MONTH, WEEK, DAY }

enum class TodoPriority(val label: String, val value: Int) {
    NONE("无", 0), LOW("低", 1), MEDIUM("中", 2), HIGH("高", 3)
}

enum class RepeatMode(val label: String, val value: Int) {
    NONE("不重复", 0), DAILY("每天", 1), WEEKLY("每周", 2), MONTHLY("每月", 3), YEARLY("每年", 4)
}

class TodoViewModel(private val todoDao: TodoDao) : ViewModel() {

    private val _uiState = MutableStateFlow(TodoUiState())
    val uiState: StateFlow<TodoUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            todoDao.getActiveTodos().collect { todos ->
                _uiState.update { it.copy(activeTodos = todos) }
            }
        }
        viewModelScope.launch {
            todoDao.getCompletedTodos().collect { todos ->
                _uiState.update { it.copy(completedTodos = todos) }
            }
        }
        viewModelScope.launch {
            todoDao.getAllTodos().collect { todos ->
                _uiState.update { it.copy(allTodos = todos) }
            }
        }
    }

    fun selectDate(date: Calendar) {
        _uiState.update { it.copy(selectedDate = date) }
        loadTodosForDate()
    }

    fun switchView(view: CalendarView) {
        _uiState.update { it.copy(selectedView = view) }
    }

    fun toggleShowCompleted() {
        _uiState.update { it.copy(showCompleted = !it.showCompleted) }
    }

    private fun loadTodosForDate() {
        viewModelScope.launch {
            val cal = _uiState.value.selectedDate
            val startOfDay = Calendar.getInstance().apply {
                set(Calendar.YEAR, cal.get(Calendar.YEAR))
                set(Calendar.MONTH, cal.get(Calendar.MONTH))
                set(Calendar.DAY_OF_MONTH, cal.get(Calendar.DAY_OF_MONTH))
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }.timeInMillis
            val endOfDay = startOfDay + 24 * 60 * 60 * 1000 - 1
            val todos = todoDao.getTodosForDate(startOfDay, endOfDay)
            _uiState.update { it.copy(todosForSelectedDate = todos) }
        }
    }

    fun addTodo(todo: TodoEntity) {
        viewModelScope.launch {
            todoDao.insert(todo)
        }
    }

    fun updateTodo(todo: TodoEntity) {
        viewModelScope.launch {
            todoDao.update(todo.copy(updatedAt = System.currentTimeMillis()))
        }
    }

    fun toggleComplete(todo: TodoEntity) {
        viewModelScope.launch {
            todoDao.update(todo.copy(isCompleted = !todo.isCompleted, updatedAt = System.currentTimeMillis()))
        }
    }

    fun deleteTodo(todo: TodoEntity) {
        viewModelScope.launch {
            todoDao.delete(todo)
        }
    }
}

class TodoViewModelFactory(private val todoDao: TodoDao) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        @Suppress("UNCHECKED_CAST")
        return TodoViewModel(todoDao) as T
    }
}
