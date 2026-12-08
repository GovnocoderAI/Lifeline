package com.lifeline.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.lifeline.app.domain.model.CategoryType
import java.time.Instant

@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val icon: String,
    val color: Int,
    val type: CategoryType,
    val isArchived: Boolean = false,
    val sortOrder: Int = 0,
    val createdAt: Instant = Instant.now()
)
