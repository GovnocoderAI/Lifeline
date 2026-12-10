package com.lifeline.app.domain.usecase

import com.lifeline.app.domain.model.Goal
import com.lifeline.app.domain.repository.GoalRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class ObserveGoalsUseCase @Inject constructor(
    private val repository: GoalRepository
) {
    operator fun invoke(): Flow<List<Goal>> = repository.observeAll()
}
