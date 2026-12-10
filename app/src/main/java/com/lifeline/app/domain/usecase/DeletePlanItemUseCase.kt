package com.lifeline.app.domain.usecase

import com.lifeline.app.domain.repository.PlanRepository
import javax.inject.Inject

class DeletePlanItemUseCase @Inject constructor(
    private val repository: PlanRepository
) {
    suspend operator fun invoke(id: Long) = repository.delete(id)
}
