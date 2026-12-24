package com.fexed.spacecadetpinball.ui.settings.composable

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.fexed.spacecadetpinball.ui.leaderboard.LeaderboardScreen
import com.fexed.spacecadetpinball.ui.leaderboard.LeaderboardViewModel
import com.fexed.spacecadetpinball.ui.settings.SettingsConstants.ROUTE_LEADERBOARD
import com.fexed.spacecadetpinball.ui.settings.SettingsConstants.ROUTE_SETTINGS
import com.fexed.spacecadetpinball.ui.settings.SettingsScreen

@Composable
fun SettingsNavHost(onClose: () -> Unit) {
    val navController = rememberNavController()
    val cheatArg = LeaderboardViewModel.ARG_CHEAT

    NavHost(navController = navController, startDestination = ROUTE_SETTINGS) {
        composable(route = ROUTE_SETTINGS) {
            SettingsScreen(
                onClose = onClose,
                onOpenLeaderboard = { cheat -> navController.navigate("$ROUTE_LEADERBOARD/$cheat") },
            )
        }
        composable(
            route = "$ROUTE_LEADERBOARD/{$cheatArg}",
            arguments = listOf(navArgument(cheatArg) { type = NavType.BoolType }),
        ) {
            LeaderboardScreen(onBack = { navController.popBackStack() })
        }
    }
}
