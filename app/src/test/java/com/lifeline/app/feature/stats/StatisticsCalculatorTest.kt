package com.lifeline.app.feature.stats

import com.lifeline.app.domain.model.ActivityEntry
import com.lifeline.app.domain.model.Category
import com.lifeline.app.domain.model.CategoryType
import com.lifeline.app.domain.model.Goal
import com.lifeline.app.domain.model.GoalMetric
import com.lifeline.app.domain.model.GoalPeriod
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneOffset
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class StatisticsCalculatorTest {

    private val zone = ZoneOffset.UTC
    private val now = LocalDateTime.of(2024, 3, 20, 12, 0).toInstant(zone)
    private val weekStart = DayOfWeek.MONDAY
    private val locale = Locale.US

    private val categories = listOf(
        Category(id = 1, name = "Sleep", icon = "bedtime", color = 0, type = CategoryType.SLEEP),
        Category(id = 2, name = "Study", icon = "menu_book", color = 0, type = CategoryType.STUDY),
        Category(
            id = 3,
            name = "Workout",
            icon = "fitness_center",
            color = 0,
            type = CategoryType.WORKOUT
        )
    )

    private fun entry(
        categoryId: Long,
        date: LocalDate,
        minutes: Long,
        rating: Int? = null
    ): ActivityEntry {
        val start = date.atTime(9, 0).toInstant(zone)
        return ActivityEntry(
            categoryId = categoryId,
            startTime = start,
            endTime = start.plusSeconds(minutes * 60),
            rating = rating
        )
    }

    private fun compute(
        entries: List<ActivityEntry>,
        period: StatsPeriod = StatsPeriod.WEEK,
        goals: List<Goal> = emptyList()
    ) = computeStats(entries, categories, goals, period, now, zone, weekStart, locale)

    @Test
    fun weeklyBucketsAndComparison() {
        val entries = listOf(
            entry(2, LocalDate.of(2024, 3, 18), 60),
            entry(1, LocalDate.of(2024, 3, 20), 90),
            entry(3, LocalDate.of(2024, 3, 13), 120)
        )

        val result = compute(entries)

        assertEquals(7, result.buckets.size)
        assertEquals(60L, result.buckets[0].minutes)
        assertEquals(90L, result.buckets[2].minutes)
        assertEquals(150L, result.totalMinutes)
        assertEquals(30L, result.comparisonMinutes)
        assertEquals(2, result.entryCount)
        assertTrue(result.hasData)
    }

    @Test
    fun distributionSortedByMinutes() {
        val entries = listOf(
            entry(2, LocalDate.of(2024, 3, 18), 60),
            entry(1, LocalDate.of(2024, 3, 20), 90)
        )

        val result = compute(entries)

        assertEquals(2, result.slices.size)
        assertEquals(1L, result.slices[0].category?.id)
        assertEquals(90L, result.slices[0].minutes)
        assertEquals(0.6, result.slices[0].fraction.toDouble(), 0.001)
    }

    @Test
    fun streaksUseAllTimeDates() {
        val entries = listOf(
            entry(2, LocalDate.of(2024, 2, 1), 30),
            entry(2, LocalDate.of(2024, 2, 2), 30),
            entry(2, LocalDate.of(2024, 2, 3), 30),
            entry(2, LocalDate.of(2024, 2, 4), 30),
            entry(2, LocalDate.of(2024, 3, 18), 30),
            entry(2, LocalDate.of(2024, 3, 19), 30),
            entry(2, LocalDate.of(2024, 3, 20), 30)
        )

        val result = compute(entries)

        assertEquals(3, result.currentStreak)
        assertEquals(4, result.bestStreak)
    }

    @Test
    fun metricsAndGoalCompletion() {
        val goal = Goal(
            categoryId = 2,
            metric = GoalMetric.DURATION,
            target = 30,
            period = GoalPeriod.DAILY,
            isActive = true
        )
        val entries = listOf(
            entry(1, LocalDate.of(2024, 3, 20), 420, rating = 5),
            entry(1, LocalDate.of(2024, 3, 19), 480),
            entry(2, LocalDate.of(2024, 3, 20), 45, rating = 4),
            entry(3, LocalDate.of(2024, 3, 19), 60),
            entry(3, LocalDate.of(2024, 3, 20), 60)
        )

        val result = compute(entries, goals = listOf(goal))

        assertEquals(450L, result.averageSleepMinutes ?: -1L)
        assertEquals(2.0, result.workoutsPerWeek, 0.001)
        assertEquals(45L, result.studyMinutes)
        assertEquals(1, result.goalsMet)
        assertEquals(1, result.goalsTotal)
        assertEquals(4.5, requireNotNull(result.averageRating), 0.001)
    }
}
