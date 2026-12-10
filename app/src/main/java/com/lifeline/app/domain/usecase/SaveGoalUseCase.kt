package com.lifeline.app.domain.usecase

import com.lifeline.app.domain.model.Goal
import com.lifeline.app.domain.repository.GoalRepository
import javax.inject.Inject

class SaveGoalUseCase @Inject constructor(
    private val repository: GoalRepository
) {
    suspend operator fun invoke(goal: Goal): Long =
        repository.upsert(goal.copy(target = goal.target.coerceAtLeast(1)))
}
