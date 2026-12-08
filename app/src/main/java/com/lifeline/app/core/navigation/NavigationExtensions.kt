package com.lifeline.app.core.navigation

import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy

/**
 * True when this destination belongs to [destination]'s route hierarchy.
 */
fun NavDestination?.isOn(destination: TopLevelDestination): Boolean {
    val hierarchy = this?.hierarchy ?: return false
    return hierarchy.any { node -> node.hasRoute(destination.route::class) }
}
