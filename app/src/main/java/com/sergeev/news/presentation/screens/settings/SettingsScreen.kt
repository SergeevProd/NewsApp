@file:OptIn(ExperimentalMaterial3Api::class)

package com.sergeev.news.presentation.screens.settings

import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.sergeev.news.R
import com.sergeev.news.domain.entity.Interval
import com.sergeev.news.domain.entity.Language

@Composable
fun SettingsScreen(
    modifier: Modifier = Modifier,
    viewModel: SettingsViewModel = hiltViewModel(),
    onNavigationToBack: () -> Unit
) {
    val permissionsLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { viewModel.processCommand(SettingsCommand.SwitchNotification(it)) }
    )
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            SettingTopBar(onNavigationToBack = onNavigationToBack)
        }
    ) { innerPadding ->
        val state = viewModel.state.collectAsState()
        val currentState = state.value
        LazyColumn(
            modifier = Modifier.padding(horizontal = 16.dp),
            contentPadding = innerPadding,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                SettingsCard(
                    title = "Search Language",
                    subtitle = "Select language for news search",
                    content = {
                        SettingsExposedDropdownBox(
                            items = currentState.languageOptions,
                            selectedItem = currentState.language,
                            itemAsString = { language ->
                                language.toReadableFormat()
                            },
                            onItemSelected = {
                                viewModel.processCommand(SettingsCommand.SelectedLanguage(it))
                            }
                        )
                    }
                )
            }
            item {
                SettingsCard(
                    title = "Update Interval",
                    subtitle = "Now often to update news",
                    content = {
                        SettingsExposedDropdownBox(
                            items = currentState.intervalOptions,
                            selectedItem = currentState.interval,
                            itemAsString = { interval ->
                                interval.toReadableFormat()
                            },
                            onItemSelected = {
                                viewModel.processCommand(SettingsCommand.SelectedInterval(it))
                            }
                        )
                    }
                )
            }
            item {
                SettingsCard(
                    title = "Notifications",
                    subtitle = "Show notifications about news articles",
                    content = {
                        Switch(
                            checked = currentState.notificationEnabled,
                            onCheckedChange = {enabled ->
                                if (enabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    permissionsLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
                                } else {
                                    viewModel.processCommand(SettingsCommand.SwitchNotification(enabled))
                                }
                            }
                        )
                    }
                )
            }
            item {
                SettingsCard(
                    title = "Update only via Wi-Fi",
                    subtitle = "Save mobile data",
                    content = {
                        Switch(
                            checked = currentState.wifiOnly,
                            onCheckedChange = {
                                viewModel.processCommand(SettingsCommand.SwitchWifiOnly(it))
                            }
                        )
                    }
                )
            }
        }
    }
}

@Composable
private fun SettingTopBar(
    modifier: Modifier = Modifier,
    onNavigationToBack: () -> Unit
) {
    TopAppBar(
        modifier = modifier,
        title = {
            Text(
                stringResource(R.string.settings)
            )
        },
        navigationIcon = {
            Icon(
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .clip(CircleShape)
                    .clickable {
                        onNavigationToBack()
                    },
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back button"
            )
        }
    )
}

@Composable
private fun SettingsCard(
    modifier: Modifier = Modifier,
    title: String,
    subtitle: String,
    content: @Composable () -> Unit
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = title,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = subtitle,
                fontWeight = FontWeight.Light
            )
            content()
        }
    }
}

@Composable
private fun <T> SettingsExposedDropdownBox(
    modifier: Modifier = Modifier,
    items: List<T>,
    selectedItem: T,
    onItemSelected: (T) -> Unit,
    itemAsString: @Composable (T) -> String
) {
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(
        modifier = modifier,
        expanded = expanded,
        onExpandedChange = { expanded = it }
    ) {
        TextField(
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(MenuAnchorType.PrimaryNotEditable, true),
            value = itemAsString(selectedItem),
            onValueChange = {},
            readOnly = true,
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) }
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            items.forEach { item ->
                DropdownMenuItem(
                    text = { Text(itemAsString(item)) },
                    onClick = {
                        onItemSelected(item)
                        expanded = false
                    }
                )
            }
        }
    }
}