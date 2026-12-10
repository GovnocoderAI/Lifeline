package com.lifeline.app

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.lifeline.app.core.navigation.LifelineBottomBar
import com.lifeline.app.core.navigation.LifelineNavHost
import com.lifeline.app.core.navigation.TopLevelDestination
import com.lifeline.app.core.navigation.isOn

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LifelineApp(navController: NavHostController = rememberNavController()) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination
    val currentTopLevel = TopLevelDestination.entries
        .firstOrNull { currentDestination.isOn(it) }

    Scaffold(
        topBar = {
            if (currentTopLevel != null) {
                CenterAlignedTopAppBar(
                    title = { Text(stringResource(currentTopLevel.labelRes)) }
                )
            }
        },
        bottomBar = {
            if (currentTopLevel != null) {
                LifelineBottomBar(
                    currentDestination = currentDestination,
                    onNavigate = { destination ->
                        navController.navigate(destination.route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        LifelineNavHost(
            navController = navController,
            modifier = Modifier.padding(innerPadding)
        )
    }
}
