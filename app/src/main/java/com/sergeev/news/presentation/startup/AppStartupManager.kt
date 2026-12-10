package com.sergeev.news.presentation.startup

import com.sergeev.news.domain.usecase.StartRefreshDataUseCase
import com.sergeev.news.domain.usecase.UpdateArticleForAllSubscriptionsUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AppStartupManager @Inject constructor(
    private val startRefreshDataUseCase: StartRefreshDataUseCase,
    private val updateArticleForAllSubscriptionsUseCase: UpdateArticleForAllSubscriptionsUseCase
) {
    fun startRefreshData() {
        val scope = CoroutineScope(Dispatchers.IO)
        scope.launch {
            startRefreshDataUseCase()
        }
    }
}