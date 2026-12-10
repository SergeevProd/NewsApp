@file:OptIn(ExperimentalMaterial3Api::class)

package com.sergeev.news.presentation.screens.subscription

import android.content.Intent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import coil3.compose.AsyncImage
import com.sergeev.news.R
import com.sergeev.news.domain.entity.Article
import com.sergeev.news.presentation.ui.theme.CustomIcons
import com.sergeev.news.presentation.util.dateFormat

@Composable
fun SubscriptionScreen(
    modifier: Modifier = Modifier,
    onNavigationToSetting: () -> Unit,
    viewModel: SubscriptionViewModel = hiltViewModel()
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            SubscribeTopAppBar(
                onRefreshDataClick = {
                    viewModel.processCommand(SubscriptionCommand.RefreshData)
                },
                onClearClick = {
                    viewModel.processCommand(SubscriptionCommand.CLearArticles)
                },
                onSettingClick = onNavigationToSetting
            )
        }
    ) { innerPadding ->
        val state by viewModel.state.collectAsState()
        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = innerPadding
        ) {
            item {
                Subscription(
                    query = state.query,
                    isSubscriptionEnabledButton = state.isButtonEnabled,
                    subscriptions = state.subscriptions,
                    onQueryChange = {
                        viewModel.processCommand(SubscriptionCommand.InputTopic(it))
                    },
                    onTopicClick = {
                        viewModel.processCommand(SubscriptionCommand.ToggleTopicSelection(it))
                    },
                    onButtonClick = {
                        viewModel.processCommand(SubscriptionCommand.ClickSubscribe)
                    },
                    onDeleteTopicClick = {
                        viewModel.processCommand(SubscriptionCommand.RemoveSubscription(it))
                    }
                )
            }
            if (state.articles.isNotEmpty()) {
                item {
                    Spacer(modifier = Modifier.height(8.dp))
                    HorizontalDivider()
                }
                item {
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        text = stringResource(R.string.articles, state.articles.size),
                        fontWeight = FontWeight.Bold
                    )
                }
                item {
                    Spacer(modifier = Modifier.height(16.dp))
                    HorizontalDivider()
                }
                items(
                    items = state.articles,
                    key = { it.url }
                ) {
                    Spacer(modifier = Modifier.height(16.dp))
                    ArticleCard(article = it)
                }
            } else if(state.subscriptions.isNotEmpty()) {
                item {
                    HorizontalDivider()
                }
                item {
                    Text(
                        modifier = Modifier.fillMaxWidth(),
                        text = stringResource(R.string.no_articles_for_selected_subscriptions),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
private fun SubscribeTopAppBar(
    modifier: Modifier = Modifier,
    onRefreshDataClick: () -> Unit,
    onClearClick: () -> Unit,
    onSettingClick: () -> Unit
) {
    TopAppBar(
        modifier = modifier,
        title = {
            Text(
                text = stringResource(R.string.my_news)
            )
        },
        actions = {
            Icon(
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable {
                        onRefreshDataClick()
                    }
                    .padding(8.dp),
                imageVector = Icons.Default.Refresh,
                contentDescription = stringResource(R.string.update_subscriptions)
            )
            Icon(
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable {
                        onClearClick()
                    }
                    .padding(8.dp),
                imageVector = Icons.Default.Clear,
                contentDescription = stringResource(R.string.clear_subscriptions)
            )
            Icon(
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable {
                        onSettingClick()
                    }
                    .padding(8.dp),
                imageVector = Icons.Default.Settings,
                contentDescription = stringResource(R.string.setting)
            )
        }
    )
}

@Composable
private fun SubscriptionChip(
    modifier: Modifier = Modifier,
    topic: String,
    isSelected: Boolean,
    onSubscriptionClick: (String) -> Unit,
    onDeleteSubscriptionClick: (String) -> Unit
) {
    FilterChip(
        modifier = modifier,
        selected = isSelected,
        onClick = { onSubscriptionClick(topic) },
        label = { Text(text = topic) },
        trailingIcon = {
            Icon(
                modifier = Modifier
                    .size(16.dp)
                    .clickable {
                        onDeleteSubscriptionClick(topic)
                    },
                imageVector = Icons.Default.Clear,
                contentDescription = stringResource(R.string.clear_subscription)
            )
        }
    )
}

@Composable
private fun Subscription(
    modifier: Modifier = Modifier,
    query: String,
    isSubscriptionEnabledButton: Boolean,
    subscriptions: Map<String, Boolean>,
    onQueryChange: (String) -> Unit,
    onButtonClick: () -> Unit,
    onTopicClick: (String) -> Unit,
    onDeleteTopicClick: (String) -> Unit
) {
    Column(
        modifier = modifier.padding(horizontal = 16.dp)
    ) {
        OutlinedTextField(
            modifier = Modifier.fillMaxWidth(),
            value = query,
            onValueChange = onQueryChange,
            label = { Text(text = stringResource(R.string.what_are_you_interested_in)) },
            singleLine = true
        )
    }
    Spacer(modifier = Modifier.height(8.dp))
    Button(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        onClick = onButtonClick,
        enabled = isSubscriptionEnabledButton,
    ) {
        Icon(
            imageVector = Icons.Default.Add,
            contentDescription = stringResource(R.string.icon_add)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = stringResource(R.string.add_topic_button)
        )
    }
    Spacer(modifier = Modifier.height(8.dp))
    if (subscriptions.isNotEmpty()) {
        Text(
            modifier = Modifier.padding(horizontal = 16.dp),
            text = stringResource(R.string.subscriptions, subscriptions.size),
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(8.dp))
        LazyRow(
            modifier = Modifier.padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            subscriptions.forEach { topic, isSelected ->
                item(key = topic) {
                    SubscriptionChip(
                        topic = topic,
                        isSelected = isSelected,
                        onSubscriptionClick = onTopicClick,
                        onDeleteSubscriptionClick = onDeleteTopicClick,
                    )
                }
            }
        }
    } else {
        Text(
            modifier = Modifier.fillMaxWidth(),
            text = stringResource(R.string.no_subscriptions),
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun ArticleCard(
    modifier: Modifier = Modifier,
    article: Article
) {
    Card(
        modifier = modifier.padding(horizontal = 16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        article.imageUrl?.let { imageUrl ->
            AsyncImage(
                model = imageUrl,
                contentDescription = "Image for article ${article.title}",
                contentScale = ContentScale.FillWidth,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(200.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
        }
        Text(
            modifier = Modifier.padding(horizontal = 16.dp),
            text = article.title,
            fontWeight = FontWeight.Bold,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(8.dp))
        if (article.description.isNotEmpty()) {
            Text(
                modifier = Modifier.padding(horizontal = 16.dp),
                text = article.description,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(8.dp))
        }
        Row(
            modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = article.sourceName,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = article.publishedAt.dateFormat(),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 12.sp
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val context = LocalContext.current
            Button(
                modifier = Modifier.weight(1f),
                onClick = {
                     val intent = Intent(Intent.ACTION_VIEW, article.url.toUri())
                    context.startActivity(intent)
                },
            ) {
                Icon(
                    imageVector = CustomIcons.IconsOpenInNew,
                    contentDescription = stringResource(R.string.read_article)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.read)
                )
            }
            Button(
                modifier = Modifier.weight(1f),
                onClick = {
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, "${article.title}/n/n${article.url}")
                    }
                    context.startActivity(intent)
                },
            ) {
                Icon(
                    imageVector = Icons.Default.Share,
                    contentDescription = stringResource(R.string.share_icon)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.share_button)
                )
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
    }
}