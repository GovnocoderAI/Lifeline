package com.lifeline.app.domain.usecase

import com.lifeline.app.domain.model.Goal
import com.lifeline.app.domain.repository.GoalRepository
import javax.inject.Inject

class GetGoalUseCase @Inject constructor(
    private val repository: GoalRepository
) {
    suspend operator fun invoke(id: Long): Goal? = repository.getById(id)
}
