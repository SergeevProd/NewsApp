package com.sergeev.news.presentation.screens.subscription

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sergeev.news.domain.entity.Article
import com.sergeev.news.domain.usecase.AddSubscriptionUseCase
import com.sergeev.news.domain.usecase.ClearAllArticleUseCase
import com.sergeev.news.domain.usecase.GetAllSubscriptionsUseCase
import com.sergeev.news.domain.usecase.GetArticleByTopicsUseCase
import com.sergeev.news.domain.usecase.RemoveSubscriptionUseCase
import com.sergeev.news.domain.usecase.UpdateArticleForAllSubscriptionsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SubscriptionViewModel @Inject constructor(
    private val addSubscription: AddSubscriptionUseCase,
    private val clearAllArticle: ClearAllArticleUseCase,
    private val getAllSubscriptions: GetAllSubscriptionsUseCase,
    private val getArticleByTopics: GetArticleByTopicsUseCase,
    private val removeSubscription: RemoveSubscriptionUseCase,
    private val updateArticleForAllSubscriptions: UpdateArticleForAllSubscriptionsUseCase
) : ViewModel() {
    private val _state = MutableStateFlow(SubscriptionState())
    val state = _state.asStateFlow()

    init {
        observeSubscriptions()
        observeSelectedTopics()
    }
    fun processCommand(command: SubscriptionCommand) {
        when (command) {
            SubscriptionCommand.CLearArticles -> {
                viewModelScope.launch {
                    val selected = _state.value.topicSelected
                    clearAllArticle(selected)
                }
            }

            SubscriptionCommand.ClickSubscribe -> {
                viewModelScope.launch {
                    _state.update { previousState ->
                        val topic = _state.value.query.trim()
                        addSubscription(topic)
                        previousState.copy(query = "")
                    }
                }
            }

            is SubscriptionCommand.InputTopic -> {
                _state.update { previousState ->
                    previousState.copy(query = command.query)
                }
            }

            SubscriptionCommand.RefreshData -> {
                viewModelScope.launch {
                    updateArticleForAllSubscriptions()
                }
            }

            is SubscriptionCommand.RemoveSubscription -> {
                viewModelScope.launch {
                    removeSubscription(command.topic)
                }
            }

            is SubscriptionCommand.ToggleTopicSelection -> {
                _state.update { previousState ->
                    val subscriptions = previousState.subscriptions.toMutableMap()
                    val isSelected = subscriptions[command.topic] ?: false
                    subscriptions[command.topic] = !isSelected
                    previousState.copy(subscriptions = subscriptions)
                }
            }
        }
    }

    private fun observeSubscriptions() {
        getAllSubscriptions()
            .onEach { subscriptions ->
                _state.update { previousState ->
                    val newSubscriptions = subscriptions.associateWith { topic ->
                        previousState.subscriptions[topic] ?: true
                    }
                    previousState.copy(subscriptions = newSubscriptions)
                }
            }.launchIn(viewModelScope)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    private fun observeSelectedTopics() {
        state.map { it.topicSelected }
            .distinctUntilChanged()
            .flatMapLatest {
                getArticleByTopics(it)
            }
            .onEach {
                _state.update { previousState ->
                    previousState.copy(articles = it)
                }
            }
            .launchIn(viewModelScope)
    }
}

sealed interface SubscriptionCommand {

    data class InputTopic(val query: String) : SubscriptionCommand

    data object ClickSubscribe : SubscriptionCommand

    data class RemoveSubscription(val topic: String) : SubscriptionCommand

    data object CLearArticles : SubscriptionCommand

    data object RefreshData : SubscriptionCommand

    data class ToggleTopicSelection(val topic: String) : SubscriptionCommand
}

data class SubscriptionState(
    val query: String = "",
    val subscriptions: Map<String, Boolean> = mapOf(),
    val articles: List<Article> = listOf()
) {

    val isButtonEnabled: Boolean
        get() = query.isNotBlank()

    val topicSelected: List<String>
        get() = subscriptions.filter { it.value }.map { it.key }
}