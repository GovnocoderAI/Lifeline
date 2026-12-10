package com.lifeline.app.domain.usecase

import com.lifeline.app.domain.logic.expandOccurrences
import com.lifeline.app.domain.model.PlannedItem
import com.lifeline.app.domain.model.RecurrenceRule
import com.lifeline.app.domain.repository.PlanRepository
import javax.inject.Inject

/**
 * Saves a plan item. New recurring items are materialized into concrete occurrences so each
 * one can be completed independently. Editing an existing item updates only that row.
 */
class SavePlanItemUseCase @Inject constructor(
    private val repository: PlanRepository
) {
    suspend operator fun invoke(item: PlannedItem): List<Long> {
        if (item.id != 0L || item.recurrence == RecurrenceRule.NONE) {
            return listOf(repository.upsert(item))
        }
        return expandOccurrences(item.date, item.recurrence).map { date ->
            repository.upsert(item.copy(id = 0L, date = date))
        }
    }
}
