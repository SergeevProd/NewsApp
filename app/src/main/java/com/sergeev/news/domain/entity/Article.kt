package com.sergeev.news.domain.entity

data class Article(
    val title: String,
    val description: String,
    val imageUrl: String?,
    val publishedAt: Long,
    val sourceName: String,
    val url: String
)
