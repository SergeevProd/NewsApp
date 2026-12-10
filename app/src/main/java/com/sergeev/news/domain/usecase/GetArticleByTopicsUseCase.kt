package com.sergeev.news.domain.usecase

import com.sergeev.news.domain.entity.Article
import com.sergeev.news.domain.repository.NewsRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetArticleByTopicsUseCase @Inject constructor(
    private val repository: NewsRepository
) {

    operator fun invoke(topics: List<String>): Flow<List<Article>> {
        return repository.getArticleByTopics(topics)
    }
}