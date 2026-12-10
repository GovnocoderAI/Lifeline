package com.lifeline.app.feature.history

import com.lifeline.app.domain.model.ActivityEntry
import com.lifeline.app.domain.model.Category
import java.time.LocalDate
import java.time.YearMonth

data class HistoryUiState(
    val isLoading: Boolean = true,
    val visibleMonth: YearMonth = YearMonth.now(),
    val selectedDate: LocalDate? = null,
    val categoryFilterId: Long? = null,
    val searchQuery: String = "",
    val categories: List<Category> = emptyList(),
    val days: List<HistoryDay> = emptyList(),
    val datesWithEntries: Set<LocalDate> = emptySet()
) {
    fun categoryOf(categoryId: Long): Category? =
        categories.firstOrNull { it.id == categoryId }
}

data class HistoryDay(
    val date: LocalDate,
    val entries: List<ActivityEntry>,
    val totalMinutes: Long
)
