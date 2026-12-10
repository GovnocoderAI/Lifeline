package com.lifeline.app.domain.logic

import com.lifeline.app.domain.model.ActivityEntry
import com.lifeline.app.domain.model.Goal
import com.lifeline.app.domain.model.GoalMetric
import com.lifeline.app.domain.model.GoalPeriod
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneOffset
import org.junit.Assert.assertEquals
import org.junit.Test

class GoalProgressTest {

    private val zone = ZoneOffset.UTC
    private val now: Instant = LocalDateTime.of(2024, 3, 20, 12, 0).toInstant(zone)

    private fun entry(categoryId: Long, month: Int, day: Int, minutes: Long): ActivityEntry {
        val start = LocalDateTime.of(2024, month, day, 9, 0).toInstant(zone)
        return ActivityEntry(
            categoryId = categoryId,
            startTime = start,
            endTime = start.plusSeconds(minutes * 60)
        )
    }

    private fun goal(
        metric: GoalMetric,
        period: GoalPeriod,
        target: Long,
        categoryId: Long = 1L
    ) = Goal(
        categoryId = categoryId,
        metric = metric,
        target = target,
        period = period
    )

    @Test
    fun dailyDurationCountsOnlyToday() {
        val entries = listOf(
            entry(1, 3, 20, 30),
            entry(1, 3, 20, 40),
            entry(1, 3, 19, 60)
        )

        val progress = calculateGoalProgress(
            goal = goal(GoalMetric.DURATION, GoalPeriod.DAILY, 120),
            entries = entries,
            now = now,
            zone = zone
        )

        assertEquals(70L, progress.current)
        assertEquals(120L, progress.target)
    }

    @Test
    fun weeklyDurationStartsOnMonday() {
        val entries = listOf(
            entry(1, 3, 18, 60),
            entry(1, 3, 20, 30),
            entry(1, 3, 17, 90)
        )

        val progress = calculateGoalProgress(
            goal = goal(GoalMetric.DURATION, GoalPeriod.WEEKLY, 120),
            entries = entries,
            now = now,
            zone = zone,
            weekStart = DayOfWeek.MONDAY
        )

        assertEquals(90L, progress.current)
    }

    @Test
    fun sessionsCountDistinctDays() {
        val entries = listOf(
            entry(1, 3, 18, 30),
            entry(1, 3, 18, 30),
            entry(1, 3, 20, 30)
        )

        val progress = calculateGoalProgress(
            goal = goal(GoalMetric.SESSIONS, GoalPeriod.WEEKLY, 3),
            entries = entries,
            now = now,
            zone = zone
        )

        assertEquals(2L, progress.current)
    }

    @Test
    fun monthlyCountIgnoresOtherMonths() {
        val entries = listOf(
            entry(1, 3, 2, 30),
            entry(1, 3, 10, 30),
            entry(1, 3, 20, 30),
            entry(1, 2, 28, 30)
        )

        val progress = calculateGoalProgress(
            goal = goal(GoalMetric.COUNT, GoalPeriod.MONTHLY, 5),
            entries = entries,
            now = now,
            zone = zone
        )

        assertEquals(3L, progress.current)
    }

    @Test
    fun ignoresOtherCategories() {
        val entries = listOf(
            entry(1, 3, 20, 30),
            entry(2, 3, 20, 90)
        )

        val progress = calculateGoalProgress(
            goal = goal(GoalMetric.DURATION, GoalPeriod.DAILY, 120, categoryId = 1L),
            entries = entries,
            now = now,
            zone = zone
        )

        assertEquals(30L, progress.current)
    }

    @Test
    fun startOfWeekReturnsMonday() {
        assertEquals(
            LocalDate.of(2024, 3, 18),
            startOfWeek(LocalDate.of(2024, 3, 20), DayOfWeek.MONDAY)
        )
    }
}
