package com.sergeev.news.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy.Companion.IGNORE
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface NewsDao {

    @Insert(onConflict = IGNORE)
    suspend fun addSubscription(subscriptionsDbModel: SubscriptionsDbModel)

    @Query("SELECT * FROM subscriptions")
    fun getAllSubscriptions(): Flow<List<SubscriptionsDbModel>>

    @Transaction
    @Delete
    suspend fun removeSubscription(subscriptionsDbModel: SubscriptionsDbModel)

    @Query("SELECT * FROM articles WHERE topic IN (:topics) ORDER BY publishedAt DESC")
    fun getArticleByTopics(topics: List<String>): Flow<List<ArticleDbModel>>

    @Query("DELETE FROM articles WHERE topic IN (:topics)")
    suspend fun clearAllArticleByTopics(topics: List<String>)

    @Insert(onConflict = IGNORE)
    suspend fun addArticle(article: List<ArticleDbModel>) : List<Long>



}