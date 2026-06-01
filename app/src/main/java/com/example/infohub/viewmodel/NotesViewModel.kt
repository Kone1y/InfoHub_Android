package com.example.infohub.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.infohub.data.db.dao.NoteDao
import com.example.infohub.data.db.entity.NoteEntity
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class NotesUiState(
    val allNotes: List<NoteEntity> = emptyList(),
    val searchQuery: String = "",
    val isSearching: Boolean = false,
    val selectedCategory: String = "all",
    val categories: List<String> = emptyList()
)

class NotesViewModel(private val noteDao: NoteDao) : ViewModel() {

    private val _uiState = MutableStateFlow(NotesUiState())
    val uiState: StateFlow<NotesUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            noteDao.getAllNotes().collect { notes ->
                _uiState.update { it.copy(allNotes = notes) }
            }
        }
        viewModelScope.launch {
            noteDao.getAllCategories().collect { cats ->
                _uiState.update { it.copy(categories = cats) }
            }
        }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun selectCategory(category: String) {
        _uiState.update { it.copy(selectedCategory = category) }
    }

    fun addNote(note: NoteEntity) {
        viewModelScope.launch {
            val html = note.content
            val plain = stripHtml(html)
            noteDao.insert(note.copy(plainText = plain))
        }
    }

    fun updateNote(note: NoteEntity) {
        viewModelScope.launch {
            val html = note.content
            val plain = stripHtml(html)
            noteDao.update(note.copy(plainText = plain, updatedAt = System.currentTimeMillis()))
        }
    }

    fun deleteNote(note: NoteEntity) {
        viewModelScope.launch {
            noteDao.delete(note)
        }
    }

    fun togglePin(note: NoteEntity) {
        viewModelScope.launch {
            noteDao.update(note.copy(isPinned = !note.isPinned, updatedAt = System.currentTimeMillis()))
        }
    }

    private fun stripHtml(html: String): String {
        return html.replace(Regex("<[^>]*>"), "").trim()
    }

    val searchResults: StateFlow<List<NoteEntity>> = _uiState
        .map { state ->
            if (state.searchQuery.isBlank()) state.allNotes
            else {
                val q = state.searchQuery.lowercase()
                state.allNotes.filter { note ->
                    note.title.lowercase().contains(q) ||
                    note.plainText.lowercase().contains(q) ||
                    note.tags.lowercase().contains(q)
                }
            }
        }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
}

class NotesViewModelFactory(private val noteDao: NoteDao) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        @Suppress("UNCHECKED_CAST")
        return NotesViewModel(noteDao) as T
    }
}
