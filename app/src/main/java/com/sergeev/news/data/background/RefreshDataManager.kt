package com.sergeev.news.data.background

import android.content.Context
import android.util.Log
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.sergeev.news.domain.usecase.GetSettingsUseCase
import com.sergeev.news.domain.usecase.UpdateArticleForAllSubscriptionsUseCase
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.first

@HiltWorker
class RefreshDataManager @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val updateArticleForAllSubscriptionsUseCase: UpdateArticleForAllSubscriptionsUseCase,
    private val notificationHelper: NotificationHelper,
    private val getSetting: GetSettingsUseCase
) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        Log.d("RefreshDataManager", "Start")
        val updated = updateArticleForAllSubscriptionsUseCase()
        val settings = getSetting().first()
        if (updated.isNotEmpty() && settings.notificationsEnabled) {
            notificationHelper.showNewArticleNotification(updated)
        }
        Log.d("RefreshDataManager", "Finish")
        return Result.success()
    }
}