package com.lifeline.app.domain.logic

import com.lifeline.app.domain.model.ActivityEntry
import com.lifeline.app.domain.model.Goal
import com.lifeline.app.domain.model.GoalMetric
import com.lifeline.app.domain.model.GoalPeriod
import java.time.DayOfWeek
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

data class GoalProgress(
    val current: Long,
    val target: Long,
    val fraction: Float
) {
    val isComplete: Boolean get() = current >= target
}

/**
 * Computes progress for the goal's current period (day/week/month) from activity entries.
 * - DURATION: total minutes
 * - COUNT: number of entries
 * - SESSIONS: number of distinct days with at least one entry
 */
fun calculateGoalProgress(
    goal: Goal,
    entries: List<ActivityEntry>,
    now: Instant,
    zone: ZoneId,
    weekStart: DayOfWeek = DayOfWeek.MONDAY
): GoalProgress {
    val today = now.atZone(zone).toLocalDate()
    val periodStartDate = when (goal.period) {
        GoalPeriod.DAILY -> today
        GoalPeriod.WEEKLY -> startOfWeek(today, weekStart)
        GoalPeriod.MONTHLY -> today.withDayOfMonth(1)
    }
    val periodStart = periodStartDate.atStartOfDay(zone).toInstant()
    val relevant = entries.filter { entry ->
        entry.categoryId == goal.categoryId &&
            !entry.startTime.isBefore(periodStart) &&
            !entry.startTime.isAfter(now)
    }

    val current = when (goal.metric) {
        GoalMetric.DURATION -> relevant.sumOf { entry ->
            Duration.between(entry.startTime, entry.endTime ?: now)
                .toMinutes()
                .coerceAtLeast(0)
        }

        GoalMetric.COUNT -> relevant.size.toLong()

        GoalMetric.SESSIONS ->
            relevant
                .map { it.startTime.atZone(zone).toLocalDate() }
                .distinct()
                .size
                .toLong()
    }

    val target = goal.target.coerceAtLeast(1)
    return GoalProgress(
        current = current,
        target = target,
        fraction = (current.toFloat() / target).coerceIn(0f, 1f)
    )
}

fun startOfWeek(date: LocalDate, weekStart: DayOfWeek): LocalDate {
    val diff = (date.dayOfWeek.value - weekStart.value + 7) % 7
    return date.minusDays(diff.toLong())
}
