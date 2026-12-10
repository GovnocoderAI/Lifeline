package com.lifeline.app.core.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.lifeline.app.feature.categories.CategoriesScreen
import com.lifeline.app.feature.categories.CategoryEditorScreen
import com.lifeline.app.feature.entry.EntryEditorScreen
import com.lifeline.app.feature.history.HistoryScreen
import com.lifeline.app.feature.plans.GoalEditorScreen
import com.lifeline.app.feature.plans.PlanEditorScreen
import com.lifeline.app.feature.plans.PlansScreen
import com.lifeline.app.feature.reflection.ReflectionScreen
import com.lifeline.app.feature.settings.SettingsScreen
import com.lifeline.app.feature.stats.StatsScreen
import com.lifeline.app.feature.today.TodayScreen
import java.time.LocalDate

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
        composable<PlansRoute> {
            PlansScreen(
                onAddGoal = { navController.navigate(GoalEditorRoute()) },
                onEditGoal = { goalId -> navController.navigate(GoalEditorRoute(goalId)) },
                onAddPlanItem = { date ->
                    navController.navigate(PlanItemEditorRoute(date = date.toString()))
                },
                onEditPlanItem = { itemId ->
                    navController.navigate(PlanItemEditorRoute(itemId = itemId))
                }
            )
        }
        composable<SettingsRoute> {
            SettingsScreen(
                onOpenCategories = { navController.navigate(CategoriesRoute) },
                onOpenReflection = {
                    navController.navigate(ReflectionRoute(date = LocalDate.now().toString()))
                }
            )
        }
        composable<EntryEditorRoute> {
            EntryEditorScreen(onDone = { navController.popBackStack() })
        }
        composable<GoalEditorRoute> {
            GoalEditorScreen(onDone = { navController.popBackStack() })
        }
        composable<PlanItemEditorRoute> {
            PlanEditorScreen(onDone = { navController.popBackStack() })
        }
        composable<CategoriesRoute> {
            CategoriesScreen(
                onBack = { navController.popBackStack() },
                onAddCategory = { navController.navigate(CategoryEditorRoute()) },
                onEditCategory = { categoryId ->
                    navController.navigate(CategoryEditorRoute(categoryId))
                }
            )
        }
        composable<CategoryEditorRoute> {
            CategoryEditorScreen(onDone = { navController.popBackStack() })
        }
        composable<ReflectionRoute> {
            ReflectionScreen(onDone = { navController.popBackStack() })
        }
    }
}
