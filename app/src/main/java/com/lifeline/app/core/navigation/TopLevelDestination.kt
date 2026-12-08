package com.lifeline.app.core.navigation

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.ui.graphics.vector.ImageVector
import com.lifeline.app.R

/**
 * The five destinations reachable from the bottom navigation bar.
 */
enum class TopLevelDestination(
    val route: Any,
    @StringRes val labelRes: Int,
    val icon: ImageVector,
) {
    TODAY(TodayRoute, R.string.nav_today, Icons.Filled.Home),
    HISTORY(HistoryRoute, R.string.nav_history, Icons.Filled.DateRange),
    STATS(StatsRoute, R.string.nav_stats, Icons.Filled.Star),
    PLANS(PlansRoute, R.string.nav_plans, Icons.AutoMirrored.Filled.List),
    SETTINGS(SettingsRoute, R.string.nav_settings, Icons.Filled.Settings),
}
