package com.sergeev.news.data.repository

import android.util.Log
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.sergeev.news.data.background.RefreshDataManager
import com.sergeev.news.data.local.ArticleDbModel
import com.sergeev.news.data.local.NewsDao
import com.sergeev.news.data.local.SubscriptionsDbModel
import com.sergeev.news.data.mapper.toArticleDbModel
import com.sergeev.news.data.mapper.toEntity
import com.sergeev.news.data.mapper.toQueryParam
import com.sergeev.news.data.remote.NewsApiService
import com.sergeev.news.domain.entity.Article
import com.sergeev.news.domain.entity.Language
import com.sergeev.news.domain.entity.RefreshConfig
import com.sergeev.news.domain.repository.NewsRepository
import jakarta.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit

class NewsRepositoryImpl @Inject constructor(
    private val newsDao: NewsDao,
    private val newsApiService: NewsApiService,
    private val workManager: WorkManager
) : NewsRepository {

    override fun getAllSubscriptions(): Flow<List<String>> {
        return newsDao.getAllSubscriptions().map { subscriptions ->
            subscriptions.map {
                it.topic
            }
        }
    }

    override suspend fun addSubscription(topic: String) {
        newsDao.addSubscription(SubscriptionsDbModel(topic))
    }

    override suspend fun removeSubscription(topic: String) {
        newsDao.removeSubscription(SubscriptionsDbModel(topic))
    }

    override suspend fun updateArticleForTopic(topic: String, language: Language): Boolean {
        val response = loadArticle(topic, language)
        val ids = newsDao.addArticle(response)
        return ids.any { it != -1L }
    }

    private suspend fun loadArticle(topic: String, language: Language): List<ArticleDbModel> {
        return try {
            newsApiService.loadArticle(topic,language.toQueryParam()).toArticleDbModel(topic)
        } catch (e: Exception) {
            if (e is CancellationException) {
                throw e
            }
            Log.e("NewsRepositoryImpl", e.stackTraceToString())
            listOf()
        }
    }

    override suspend fun updateArticleForAllSubscriptions(language: Language): List<String> {
        val updatedTopics = mutableListOf<String>()
        val subscriptions = newsDao.getAllSubscriptions().first()
        coroutineScope {
            subscriptions.forEach {
                launch {
                    val updated = updateArticleForTopic(it.topic, language)
                    if(updated) {
                        updatedTopics.add(it.topic)
                    }
                }
            }
        }
        return updatedTopics
    }

    override fun startBackgroundRefresh(refreshConfig: RefreshConfig) {

        val constraints = androidx.work.Constraints.Builder()
            .setRequiredNetworkType(
                if (refreshConfig.wifiOnly) {
                    NetworkType.UNMETERED
                } else {
                    NetworkType.CONNECTED
                }
            )
            .setRequiresBatteryNotLow(true)
            .build()

        val request = PeriodicWorkRequestBuilder<RefreshDataManager>(
            refreshConfig.interval.minutes.toLong(), TimeUnit.MINUTES
        )
            .setConstraints(constraints)
            .build()
        workManager.enqueueUniquePeriodicWork(
            uniqueWorkName = "Refresh data",
            existingPeriodicWorkPolicy = ExistingPeriodicWorkPolicy.CANCEL_AND_REENQUEUE,
            request = request
        )
    }

    override fun getArticleByTopics(topics: List<String>): Flow<List<Article>> {
        return newsDao.getArticleByTopics(topics).map { articleDbModels ->
            articleDbModels.toEntity()
        }
    }

    override suspend fun clearAllArticle(topics: List<String>) {
        newsDao.clearAllArticleByTopics(topics)
    }
}