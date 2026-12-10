package com.sergeev.news.domain.usecase

import com.sergeev.news.domain.repository.NewsRepository
import com.sergeev.news.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.first
import javax.inject.Inject

class UpdateArticleForAllSubscriptionsUseCase @Inject constructor(
    private val repository: NewsRepository,
    private val settingsRepository: SettingsRepository
) {

   suspend operator fun invoke(): List<String> {
       val setting = settingsRepository.getSettings().first()
        return repository.updateArticleForAllSubscriptions(setting.language)
    }
}