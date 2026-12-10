package com.lifeline.app.feature.plans

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.lifeline.app.R
import java.time.LocalDate

@Composable
fun PlansScreen(
    onAddGoal: () -> Unit,
    onEditGoal: (Long) -> Unit,
    onAddPlanItem: (LocalDate) -> Unit,
    onEditPlanItem: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by rememberSaveable { mutableStateOf(0) }

    Column(modifier = modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = selectedTab) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text(stringResource(R.string.plans_tab_goals)) }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text(stringResource(R.string.plans_tab_planner)) }
            )
        }
        when (selectedTab) {
            0 -> GoalsScreen(
                onAddGoal = onAddGoal,
                onEditGoal = onEditGoal,
                modifier = Modifier.weight(1f)
            )

            else -> PlannerScreen(
                onAddPlanItem = onAddPlanItem,
                onEditPlanItem = onEditPlanItem,
                modifier = Modifier.weight(1f)
            )
        }
    }
}
