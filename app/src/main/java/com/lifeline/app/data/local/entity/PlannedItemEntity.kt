package com.lifeline.app.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.lifeline.app.domain.model.PlanStatus
import com.lifeline.app.domain.model.RecurrenceRule
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime

@Entity(
    tableName = "planned_items",
    foreignKeys = [
        ForeignKey(
            entity = CategoryEntity::class,
            parentColumns = ["id"],
            childColumns = ["categoryId"],
            onDelete = ForeignKey.SET_NULL
        ),
        ForeignKey(
            entity = ActivityEntryEntity::class,
            parentColumns = ["id"],
            childColumns = ["linkedEntryId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [Index("categoryId"), Index("linkedEntryId"), Index("date")]
)
data class PlannedItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val categoryId: Long? = null,
    val date: LocalDate,
    val startTime: LocalTime? = null,
    val plannedDurationMinutes: Int? = null,
    val checklistJson: String = "[]",
    val status: PlanStatus = PlanStatus.PLANNED,
    val linkedEntryId: Long? = null,
    val recurrence: RecurrenceRule = RecurrenceRule.NONE,
    val createdAt: Instant = Instant.now()
)
