package com.lifeline.app.domain.model

import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import kotlinx.serialization.Serializable

/**
 * A planned activity on a given day, with an optional checklist and recurrence.
 */
data class PlannedItem(
    val id: Long = 0L,
    val title: String,
    val categoryId: Long? = null,
    val date: LocalDate,
    val startTime: LocalTime? = null,
    val plannedDurationMinutes: Int? = null,
    val checklist: List<ChecklistItem> = emptyList(),
    val status: PlanStatus = PlanStatus.PLANNED,
    val linkedEntryId: Long? = null,
    val recurrence: RecurrenceRule = RecurrenceRule.NONE,
    val createdAt: Instant = Instant.now()
)

@Serializable
data class ChecklistItem(
    val text: String,
    val isDone: Boolean = false
)

enum class PlanStatus {
    PLANNED,
    DONE,
    SKIPPED,
    PARTIAL
}

enum class RecurrenceRule {
    NONE,
    DAILY,
    WEEKDAYS,
    WEEKLY
}
