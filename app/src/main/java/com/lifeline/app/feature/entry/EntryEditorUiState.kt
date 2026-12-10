package com.lifeline.app.feature.entry

import com.lifeline.app.domain.model.ActivityDetails
import com.lifeline.app.domain.model.Category
import com.lifeline.app.domain.model.CategoryType
import com.lifeline.app.domain.model.CustomDetails
import com.lifeline.app.domain.model.FoodDetails
import com.lifeline.app.domain.model.SleepDetails
import com.lifeline.app.domain.model.StudyDetails
import com.lifeline.app.domain.model.WorkoutDetails
import java.time.LocalDate
import java.time.LocalTime

data class EntryEditorUiState(
    val isLoading: Boolean = true,
    val isEditing: Boolean = false,
    val loadFailed: Boolean = false,
    val isSaving: Boolean = false,
    val categories: List<Category> = emptyList(),
    val selectedCategoryId: Long? = null,
    val date: LocalDate = LocalDate.now(),
    val startTime: LocalTime = LocalTime.now(),
    val endTime: LocalTime = LocalTime.now(),
    val note: String = "",
    val rating: Int? = null,
    val energy: Int? = null,
    val mood: Int? = null,
    val tagsText: String = "",
    val details: ActivityDetails? = null
) {
    val selectedCategory: Category?
        get() = categories.firstOrNull { it.id == selectedCategoryId }
}

sealed interface EditorEvent {
    data object Saved : EditorEvent
    data object Overlap : EditorEvent
    data object InvalidTime : EditorEvent
    data object SaveFailed : EditorEvent
}

fun defaultActivityDetails(type: CategoryType): ActivityDetails = when (type) {
    CategoryType.SLEEP -> SleepDetails()
    CategoryType.FOOD -> FoodDetails()
    CategoryType.WORKOUT -> WorkoutDetails()
    CategoryType.STUDY -> StudyDetails()
    CategoryType.CUSTOM -> CustomDetails()
}
