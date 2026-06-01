package com.example.infohub.data.repository

import com.example.infohub.data.api.NewsApiService
import com.example.infohub.data.db.dao.ArticleDao
import com.example.infohub.data.db.entity.ArticleEntity
import com.example.infohub.data.model.Article
import com.example.infohub.data.model.NewsResponse
import com.example.infohub.data.model.Source
import com.example.infohub.util.Constants
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ArticleRepository(
    private val apiService: NewsApiService,
    private val articleDao: ArticleDao
) {
    suspend fun getTopHeadlines(
        category: String? = null,
        page: Int = 1
    ): NewsResponse {
        return apiService.getTopHeadlines(
            country = "cn",
            category = category,
            page = page,
            apiKey = Constants.NEWS_API_KEY
        )
    }

    suspend fun searchArticles(query: String, page: Int = 1): NewsResponse {
        return apiService.searchArticles(
            query = query,
            page = page,
            apiKey = Constants.NEWS_API_KEY
        )
    }

    suspend fun toggleBookmark(article: Article) {
        val entity = ArticleEntity(
            id = article.id.ifEmpty { article.url },
            sourceName = article.source?.name,
            author = article.author,
            title = article.title,
            description = article.description,
            url = article.url,
            urlToImage = article.urlToImage,
            publishedAt = article.publishedAt,
            content = article.content,
            category = article.category
        )
        if (articleDao.isBookmarked(entity.id)) {
            articleDao.deleteById(entity.id)
        } else {
            articleDao.insert(entity)
        }
    }

    suspend fun isBookmarked(articleId: String): Boolean {
        return articleDao.isBookmarked(articleId)
    }

    fun getBookmarkedArticles(): Flow<List<ArticleEntity>> {
        return articleDao.getAllBookmarked()
    }

    fun getBookmarkCount(): Flow<Int> {
        return articleDao.getBookmarkCount()
    }

    fun mapToArticle(entity: ArticleEntity): Article {
        return Article(
            id = entity.id,
            source = Source(id = null, name = entity.sourceName),
            author = entity.author,
            title = entity.title,
            description = entity.description,
            url = entity.url,
            urlToImage = entity.urlToImage,
            publishedAt = entity.publishedAt,
            content = entity.content,
            category = entity.category
        )
    }
}
