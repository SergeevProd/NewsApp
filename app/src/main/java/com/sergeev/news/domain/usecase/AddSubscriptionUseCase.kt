package com.sergeev.news.domain.usecase

import com.sergeev.news.domain.repository.NewsRepository
import com.sergeev.news.domain.repository.SettingsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.coroutines.coroutineContext

class AddSubscriptionUseCase @Inject constructor(
    private val repository: NewsRepository,
    private val settingsRepository: SettingsRepository
) {

    suspend operator fun invoke(topic: String) {
        repository.addSubscription(topic)
        val setting = settingsRepository.getSettings().first()
        CoroutineScope(currentCoroutineContext()).launch {
            repository.updateArticleForTopic(topic,setting.language)
        }
    }
}