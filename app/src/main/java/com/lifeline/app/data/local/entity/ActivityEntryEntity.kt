package com.lifeline.app.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.time.Instant

@Entity(
    tableName = "activity_entries",
    foreignKeys = [
        ForeignKey(
            entity = CategoryEntity::class,
            parentColumns = ["id"],
            childColumns = ["categoryId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("categoryId"), Index("startTime")]
)
data class ActivityEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val categoryId: Long,
    val startTime: Instant,
    val endTime: Instant? = null,
    val note: String = "",
    val rating: Int? = null,
    val energy: Int? = null,
    val mood: Int? = null,
    val tagsJson: String = "[]",
    val detailsJson: String? = null
)
