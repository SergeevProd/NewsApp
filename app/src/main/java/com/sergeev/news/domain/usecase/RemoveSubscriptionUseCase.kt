package com.sergeev.news.domain.usecase

import com.sergeev.news.domain.repository.NewsRepository
import javax.inject.Inject

class RemoveSubscriptionUseCase @Inject constructor(
    private val repository: NewsRepository
) {

   suspend operator fun invoke(topic: String) {
        repository.removeSubscription(topic)
    }
}