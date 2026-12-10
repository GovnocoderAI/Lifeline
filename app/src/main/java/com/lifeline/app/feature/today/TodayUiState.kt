package com.lifeline.app.feature.today

import com.lifeline.app.domain.model.ActivityEntry
import com.lifeline.app.domain.model.Category

data class TodayUiState(
    val isLoading: Boolean = true,
    val categories: List<Category> = emptyList(),
    val running: ActivityEntry? = null,
    val runningCategory: Category? = null,
    val todayEntries: List<ActivityEntry> = emptyList()
) {
    val activeCategories: List<Category>
        get() = categories.filter { !it.isArchived }

    fun categoryOf(entry: ActivityEntry): Category? =
        categories.firstOrNull { it.id == entry.categoryId }
}
