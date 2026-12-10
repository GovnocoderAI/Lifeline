package com.lifeline.app.feature.plans

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lifeline.app.domain.logic.calculateGoalProgress
import com.lifeline.app.domain.logic.startOfWeek
import com.lifeline.app.domain.model.Goal
import com.lifeline.app.domain.usecase.DeleteGoalUseCase
import com.lifeline.app.domain.usecase.ObserveCategoriesUseCase
import com.lifeline.app.domain.usecase.ObserveEntriesBetweenUseCase
import com.lifeline.app.domain.usecase.ObserveGoalsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.Instant
import java.time.ZoneId
import java.time.temporal.WeekFields
import java.util.Locale
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class GoalsViewModel @Inject constructor(
    observeGoals: ObserveGoalsUseCase,
    observeCategories: ObserveCategoriesUseCase,
    observeEntriesBetween: ObserveEntriesBetweenUseCase,
    private val deleteGoal: DeleteGoalUseCase
) : ViewModel() {

    private val zone: ZoneId = ZoneId.systemDefault()
    private val weekStart = WeekFields.of(Locale.getDefault()).firstDayOfWeek
    private val now: Instant = Instant.now()
    private val today = now.atZone(zone).toLocalDate()
    private val windowStartDate = minOf(startOfWeek(today, weekStart), today.withDayOfMonth(1))
    private val windowStart = windowStartDate.atStartOfDay(zone).toInstant()
    private val windowEnd = now.plusSeconds(1)

    val uiState: StateFlow<GoalsUiState> = combine(
        observeGoals(),
        observeCategories(),
        observeEntriesBetween(windowStart, windowEnd)
    ) { goals, categories, entries ->
        val items = goals
            .map { goal ->
                GoalItem(
                    goal = goal,
                    category = categories.firstOrNull { it.id == goal.categoryId },
                    progress = calculateGoalProgress(goal, entries, now, zone, weekStart)
                )
            }
            .sortedWith(
                compareBy({ !it.goal.isActive }, { it.category?.sortOrder ?: Int.MAX_VALUE })
            )
        GoalsUiState(isLoading = false, goals = items)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = GoalsUiState()
    )

    fun delete(goal: Goal) {
        viewModelScope.launch { deleteGoal(goal.id) }
    }
}
