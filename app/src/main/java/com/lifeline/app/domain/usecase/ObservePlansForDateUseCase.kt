package com.lifeline.app.domain.usecase

import com.lifeline.app.domain.model.PlannedItem
import com.lifeline.app.domain.repository.PlanRepository
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class ObservePlansForDateUseCase @Inject constructor(
    private val repository: PlanRepository
) {
    operator fun invoke(date: LocalDate): Flow<List<PlannedItem>> =
        repository.observeForDate(date)
}
