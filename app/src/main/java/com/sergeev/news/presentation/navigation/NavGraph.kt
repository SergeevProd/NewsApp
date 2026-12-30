package com.sergeev.news.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.sergeev.news.presentation.screens.settings.SettingsScreen
import com.sergeev.news.presentation.screens.subscription.SubscriptionScreen

@Composable
fun NavGraph() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = ScreenState.Subscription.root
    ) {
        composable(ScreenState.Subscription.root) {
            SubscriptionScreen(
                onNavigationToSetting = {
                    navController.navigate(ScreenState.Setting.root)
                }
            )
        }
        composable(ScreenState.Setting.root) {
            SettingsScreen(
                onNavigationToBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}

sealed class ScreenState(val root: String) {
    data object Subscription : ScreenState("News")
    data object Setting : ScreenState("Setting")
}