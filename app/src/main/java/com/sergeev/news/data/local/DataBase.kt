package com.sergeev.news.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [ArticleDbModel::class, SubscriptionsDbModel::class],
    version = 1,
    exportSchema = false
)
abstract class DataBase: RoomDatabase() {

    abstract fun getDao(): NewsDao

}