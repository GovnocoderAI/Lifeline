package com.lifeline.app.domain.model

import java.time.Instant

/**
 * A target for a category over a period, e.g. "Study 2h per day".
 */
data class Goal(
    val id: Long = 0L,
    val categoryId: Long,
    val metric: GoalMetric,
    val target: Long,
    val period: GoalPeriod,
    val isActive: Boolean = true,
    val createdAt: Instant = Instant.now()
)

enum class GoalMetric {
    DURATION,
    COUNT,
    SESSIONS
}

enum class GoalPeriod {
    DAILY,
    WEEKLY,
    MONTHLY
}
