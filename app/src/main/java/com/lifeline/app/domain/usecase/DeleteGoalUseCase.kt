package com.lifeline.app.domain.usecase

import com.lifeline.app.domain.repository.GoalRepository
import javax.inject.Inject

class DeleteGoalUseCase @Inject constructor(
    private val repository: GoalRepository
) {
    suspend operator fun invoke(id: Long) = repository.delete(id)
}
