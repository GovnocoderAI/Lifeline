package com.lifeline.app.core.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.lifeline.app.feature.entry.EntryEditorScreen
import com.lifeline.app.feature.history.HistoryScreen
import com.lifeline.app.feature.plans.PlansScreen
import com.lifeline.app.feature.settings.SettingsScreen
import com.lifeline.app.feature.stats.StatsScreen
import com.lifeline.app.feature.today.TodayScreen

@Composable
fun LifelineNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = TodayRoute,
        modifier = modifier
    ) {
        composable<TodayRoute> {
            TodayScreen(
                onAddEntry = { navController.navigate(EntryEditorRoute()) },
                onEditEntry = { entryId -> navController.navigate(EntryEditorRoute(entryId)) }
            )
        }
        composable<HistoryRoute> {
            HistoryScreen(
                onEditEntry = { entryId -> navController.navigate(EntryEditorRoute(entryId)) }
            )
        }
        composable<StatsRoute> { StatsScreen() }
        composable<PlansRoute> { PlansScreen() }
        composable<SettingsRoute> { SettingsScreen() }
        composable<EntryEditorRoute> {
            EntryEditorScreen(onDone = { navController.popBackStack() })
        }
    }
}
