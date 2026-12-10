package com.sergeev.news.data.mapper

import com.sergeev.news.data.local.ArticleDbModel
import com.sergeev.news.data.remote.NewsResponseDto
import com.sergeev.news.domain.entity.Article
import com.sergeev.news.domain.entity.Interval
import com.sergeev.news.domain.entity.Language
import java.text.SimpleDateFormat
import java.util.Locale

fun List<ArticleDbModel>.toEntity(): List<Article> {
    return map {
        Article(
            title = it.title,
            description = it.description,
            imageUrl = it.imageUrl,
            publishedAt = it.publishedAt,
            sourceName = it.sourceName,
            url = it.url
        )
    }.distinct()
}

fun Int.toInterval(): Interval {
    return Interval.entries.first{
        it.minutes == this
    }
}

fun NewsResponseDto.toArticleDbModel(topic: String): List<ArticleDbModel> {
    return articles.map {
        ArticleDbModel(
            title = it.title,
            description = it.description,
            imageUrl = it.urlToImage,
            publishedAt = it.publishedAt.toTimestamp(),
            sourceName = it.source.name,
            url = it.url,
            topic = topic
        )
    }
}

fun Language.toQueryParam(): String {
    return when(this) {
        Language.ENGLISH -> "en"
        Language.RUSSIAN -> "ru"
        Language.FRENCH -> "fr"
        Language.GERMAN -> "de"
    }
}

fun String.toTimestamp(): Long {
    val dateFormatter = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.getDefault())
    return dateFormatter.parse(this)?.time ?: System.currentTimeMillis()
}