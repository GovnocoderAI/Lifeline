package com.lifeline.app.data.backup

import kotlinx.serialization.Serializable

@Serializable
data class BackupDto(
    val version: Int = 1,
    val exportedAtEpochMilli: Long = 0L,
    val categories: List<CategoryDto> = emptyList(),
    val entries: List<EntryDto> = emptyList(),
    val goals: List<GoalDto> = emptyList(),
    val plannedItems: List<PlannedItemDto> = emptyList(),
    val reflections: List<ReflectionDto> = emptyList()
)

@Serializable
data class CategoryDto(
    val id: Long,
    val name: String,
    val icon: String,
    val color: Int,
    val type: String,
    val isArchived: Boolean,
    val sortOrder: Int,
    val createdAtEpochMilli: Long
)

@Serializable
data class EntryDto(
    val id: Long,
    val categoryId: Long,
    val startEpochMilli: Long,
    val endEpochMilli: Long? = null,
    val note: String = "",
    val rating: Int? = null,
    val energy: Int? = null,
    val mood: Int? = null,
    val tagsJson: String = "[]",
    val detailsJson: String? = null
)

@Serializable
data class GoalDto(
    val id: Long,
    val categoryId: Long,
    val metric: String,
    val target: Long,
    val period: String,
    val isActive: Boolean,
    val createdAtEpochMilli: Long
)

@Serializable
data class PlannedItemDto(
    val id: Long,
    val title: String,
    val categoryId: Long? = null,
    val dateEpochDay: Long,
    val startSecondOfDay: Int? = null,
    val plannedDurationMinutes: Int? = null,
    val checklistJson: String = "[]",
    val status: String,
    val linkedEntryId: Long? = null,
    val recurrence: String,
    val createdAtEpochMilli: Long
)

@Serializable
data class ReflectionDto(
    val id: Long,
    val dateEpochDay: Long,
    val wentWell: String = "",
    val toImprove: String = "",
    val dayScore: Int? = null,
    val createdAtEpochMilli: Long,
    val updatedAtEpochMilli: Long
)
