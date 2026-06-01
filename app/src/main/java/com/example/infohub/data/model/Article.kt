package com.example.infohub.data.model

import com.google.gson.annotations.SerializedName

data class Article(
    val id: String = "",
    val source: Source?,
    val author: String?,
    val title: String,
    val description: String?,
    val url: String,
    val urlToImage: String?,
    val publishedAt: String,
    val content: String?,
    val category: String = "general"
)

data class Source(
    val id: String?,
    val name: String?
)

data class NewsResponse(
    val status: String?,
    val totalResults: Int?,
    val articles: List<Article>?,
    val code: String?,
    val message: String?
)

enum class NewsCategory(val value: String, val label: String) {
    GENERAL("general", "全部"),
    TECHNOLOGY("technology", "科技"),
    BUSINESS("business", "财经"),
    SPORTS("sports", "体育"),
    ENTERTAINMENT("entertainment", "娱乐")
}
