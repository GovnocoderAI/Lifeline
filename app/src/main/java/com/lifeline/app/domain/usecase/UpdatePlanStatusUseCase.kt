package com.lifeline.app.domain.usecase

import com.lifeline.app.domain.model.PlanStatus
import com.lifeline.app.domain.model.PlannedItem
import com.lifeline.app.domain.repository.PlanRepository
import javax.inject.Inject

class UpdatePlanStatusUseCase @Inject constructor(
    private val repository: PlanRepository
) {
    suspend operator fun invoke(item: PlannedItem, status: PlanStatus) {
        repository.updateStatus(item.id, status)
    }
}
