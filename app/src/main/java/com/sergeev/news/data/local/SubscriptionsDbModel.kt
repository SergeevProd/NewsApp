package com.sergeev.news.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.ForeignKey.Companion.CASCADE
import androidx.room.PrimaryKey

@Entity(
    tableName = "subscriptions",
    )
data class SubscriptionsDbModel(
    @PrimaryKey
    val topic: String
)
