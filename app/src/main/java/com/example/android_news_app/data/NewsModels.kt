package com.example.android_news_app.data

import com.squareup.moshi.Json

data class NewsResponse(
    val status: String,
    val totalResults: Int,
    val articles: List<Article>
)

data class Article(
    val source: ArticleSource?,
    val author: String?,
    val title: String?,
    val description: String?,
    val url: String?,
    @Json(name = "urlToImage") val imageUrl: String?,
    @Json(name = "publishedAt") val publishedAt: String?,
    val content: String?
)

data class ArticleSource(
    val id: String?,
    val name: String?
)

data class SourcesResponse(
    val status: String,
    val sources: List<Source>
)

data class Source(
    val id: String,
    val name: String,
    val description: String?,
    val url: String?,
    val category: String?,
    val language: String?,
    val country: String?
)