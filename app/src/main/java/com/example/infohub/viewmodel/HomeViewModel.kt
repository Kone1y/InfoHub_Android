package com.example.infohub.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.infohub.data.model.Article
import com.example.infohub.data.model.NewsCategory
import com.example.infohub.data.repository.ArticleRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class HomeUiState(
    val articles: List<Article> = emptyList(),
    val selectedCategory: NewsCategory = NewsCategory.GENERAL,
    val searchQuery: String = "",
    val isSearching: Boolean = false,
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val error: String? = null,
    val bookmarkedIds: Set<String> = emptySet(),
    val currentPage: Int = 1,
    val hasMore: Boolean = true
)

class HomeViewModel(private val repository: ArticleRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        loadArticles()
    }

    fun loadArticles() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            try {
                val response = repository.getTopHeadlines(
                    category = if (_uiState.value.selectedCategory == NewsCategory.GENERAL) {
                        null
                    } else {
                        _uiState.value.selectedCategory.value
                    }
                )
                val articles = response.articles?.mapIndexed { index, article ->
                    article.copy(id = article.url.ifEmpty { "article_$index" })
                } ?: emptyList()

                _uiState.value = _uiState.value.copy(
                    articles = articles,
                    isLoading = false,
                    error = if (response.status == "error") response.message else null
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message ?: "加载失败"
                )
            }
        }
    }

    fun selectCategory(category: NewsCategory) {
        _uiState.value = _uiState.value.copy(
            selectedCategory = category,
            currentPage = 1
        )
        loadArticles()
    }

    fun updateSearchQuery(query: String) {
        _uiState.value = _uiState.value.copy(searchQuery = query)
    }

    fun search() {
        val query = _uiState.value.searchQuery.trim()
        if (query.isBlank()) {
            loadArticles()
            return
        }
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, isSearching = true)
            try {
                val response = repository.searchArticles(query)
                val articles = response.articles?.mapIndexed { index, article ->
                    article.copy(id = article.url.ifEmpty { "search_$index" })
                } ?: emptyList()

                _uiState.value = _uiState.value.copy(
                    articles = articles,
                    isLoading = false,
                    error = if (response.status == "error") response.message else null
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message ?: "搜索失败"
                )
            }
        }
    }

    fun clearSearch() {
        _uiState.value = _uiState.value.copy(
            searchQuery = "",
            isSearching = false
        )
        loadArticles()
    }

    fun toggleBookmark(article: Article) {
        viewModelScope.launch {
            val articleId = article.id.ifEmpty { article.url }
            repository.toggleBookmark(article)
            val currentIds = _uiState.value.bookmarkedIds.toMutableSet()
            if (currentIds.contains(articleId)) {
                currentIds.remove(articleId)
            } else {
                currentIds.add(articleId)
            }
            _uiState.value = _uiState.value.copy(bookmarkedIds = currentIds)
        }
    }

    fun refresh() {
        _uiState.value = _uiState.value.copy(isRefreshing = true)
        loadArticles()
    }
}

class HomeViewModelFactory(private val repository: ArticleRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        @Suppress("UNCHECKED_CAST")
        return HomeViewModel(repository) as T
    }
}
