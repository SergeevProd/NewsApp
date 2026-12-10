package com.sergeev.news.domain.usecase

import com.sergeev.news.domain.entity.Language
import com.sergeev.news.domain.entity.Settings
import com.sergeev.news.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class UpdateLanguageUseCase @Inject constructor(
    private val settingsRepository: SettingsRepository
) {
    suspend operator fun invoke(language: Language) {
        settingsRepository.updateLanguage(language)
    }
}