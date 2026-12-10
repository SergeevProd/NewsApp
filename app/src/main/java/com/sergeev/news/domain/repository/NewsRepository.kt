package com.sergeev.news.domain.repository

import com.sergeev.news.domain.entity.Article
import com.sergeev.news.domain.entity.Language
import com.sergeev.news.domain.entity.RefreshConfig
import kotlinx.coroutines.flow.Flow

interface NewsRepository {

    fun startBackgroundRefresh(refreshConfig: RefreshConfig)
    fun getAllSubscriptions(): Flow<List<String>>

    suspend fun addSubscription(topic: String)

    suspend fun removeSubscription(topic: String)

    suspend fun updateArticleForTopic(topic: String, language: Language): Boolean

    suspend fun updateArticleForAllSubscriptions(language: Language): List<String>

    fun getArticleByTopics(topics: List<String>): Flow<List<Article>>

    suspend fun clearAllArticle(topics: List<String>)

}