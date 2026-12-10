package com.lifeline.app.domain.usecase

import com.lifeline.app.domain.model.PlannedItem
import com.lifeline.app.domain.repository.PlanRepository
import javax.inject.Inject

class GetPlanItemUseCase @Inject constructor(
    private val repository: PlanRepository
) {
    suspend operator fun invoke(id: Long): PlannedItem? = repository.getById(id)
}
