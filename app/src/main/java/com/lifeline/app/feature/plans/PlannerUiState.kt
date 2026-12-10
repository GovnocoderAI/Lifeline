package com.lifeline.app.feature.plans

import com.lifeline.app.domain.model.Category
import com.lifeline.app.domain.model.PlanStatus
import com.lifeline.app.domain.model.PlannedItem
import java.time.LocalDate

data class PlannerUiState(
    val isLoading: Boolean = true,
    val selectedDate: LocalDate = LocalDate.now(),
    val items: List<PlanItemUi> = emptyList(),
    val categories: List<Category> = emptyList()
) {
    val total: Int get() = items.size
    val doneCount: Int get() = items.count { it.item.status == PlanStatus.DONE }
    val adherenceFraction: Float
        get() = if (total == 0) 0f else doneCount.toFloat() / total
}

data class PlanItemUi(
    val item: PlannedItem,
    val category: Category?
)
