package com.lifeline.app.domain.model

import java.time.Instant

/**
 * A way to group activities: sleep, food, workout, study or a user-defined one.
 */
data class Category(
    val id: Long = 0L,
    val name: String,
    val icon: String,
    val color: Int,
    val type: CategoryType,
    val isArchived: Boolean = false,
    val sortOrder: Int = 0,
    val createdAt: Instant = Instant.now()
)

enum class CategoryType {
    SLEEP,
    FOOD,
    WORKOUT,
    STUDY,
    CUSTOM
}
