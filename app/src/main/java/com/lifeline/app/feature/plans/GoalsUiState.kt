package com.lifeline.app.feature.plans

import com.lifeline.app.domain.logic.GoalProgress
import com.lifeline.app.domain.model.Category
import com.lifeline.app.domain.model.Goal

data class GoalsUiState(
    val isLoading: Boolean = true,
    val goals: List<GoalItem> = emptyList()
)

data class GoalItem(
    val goal: Goal,
    val category: Category?,
    val progress: GoalProgress
)
