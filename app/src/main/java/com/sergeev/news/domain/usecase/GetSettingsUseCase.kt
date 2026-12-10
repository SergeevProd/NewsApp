package com.sergeev.news.domain.usecase

import com.sergeev.news.domain.entity.Settings
import com.sergeev.news.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetSettingsUseCase @Inject constructor(
    private val settingsRepository: SettingsRepository
) {
    operator fun invoke(): Flow<Settings> = settingsRepository.getSettings()
}