package com.sergeev.news.domain.usecase

import com.sergeev.news.domain.repository.NewsRepository
import javax.inject.Inject

class ClearAllArticleUseCase @Inject constructor(
    private val repository: NewsRepository
) {

   suspend operator fun invoke(topics: List<String>) {
        repository.clearAllArticle(topics)
    }
}