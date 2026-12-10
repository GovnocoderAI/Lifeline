package com.lifeline.app.feature.stats

import com.lifeline.app.domain.logic.calculateGoalProgress
import com.lifeline.app.domain.logic.startOfWeek
import com.lifeline.app.domain.model.ActivityEntry
import com.lifeline.app.domain.model.Category
import com.lifeline.app.domain.model.CategoryType
import com.lifeline.app.domain.model.Goal
import java.time.DayOfWeek
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.Month
import java.time.ZoneId
import java.time.format.TextStyle
import java.time.temporal.ChronoUnit
import java.util.Locale
import java.util.SortedSet
import kotlin.math.roundToLong

/**
 * Pure aggregation for the Statistics screen. Everything is derived from the full entry list so
 * streaks can be computed all-time while charts/scalars are scoped to the selected period.
 */
fun computeStats(
    allEntries: List<ActivityEntry>,
    categories: List<Category>,
    goals: List<Goal>,
    period: StatsPeriod,
    now: Instant,
    zone: ZoneId,
    weekStart: DayOfWeek,
    locale: Locale
): StatsUiState {
    val today = now.atZone(zone).toLocalDate()
    val periodStartDate: LocalDate
    val periodEndDate: LocalDate
    val previousStartDate: LocalDate
    when (period) {
        StatsPeriod.WEEK -> {
            val start = startOfWeek(today, weekStart)
            periodStartDate = start
            periodEndDate = start.plusWeeks(1)
            previousStartDate = start.minusWeeks(1)
        }

        StatsPeriod.MONTH -> {
            val start = today.withDayOfMonth(1)
            periodStartDate = start
            periodEndDate = start.plusMonths(1)
            previousStartDate = start.minusMonths(1)
        }

        StatsPeriod.YEAR -> {
            val start = today.withDayOfYear(1)
            periodStartDate = start
            periodEndDate = start.plusYears(1)
            previousStartDate = start.minusYears(1)
        }
    }

    val periodStart = periodStartDate.atStartOfDay(zone).toInstant()
    val periodEnd = periodEndDate.atStartOfDay(zone).toInstant()
    val previousStart = previousStartDate.atStartOfDay(zone).toInstant()

    val periodEntries = allEntries.filter {
        !it.startTime.isBefore(periodStart) && it.startTime.isBefore(periodEnd)
    }
    val previousEntries = allEntries.filter {
        !it.startTime.isBefore(previousStart) && it.startTime.isBefore(periodStart)
    }

    fun minutes(entry: ActivityEntry): Long =
        Duration.between(entry.startTime, entry.endTime ?: now).toMinutes().coerceAtLeast(0)

    val totalMinutes = periodEntries.sumOf { minutes(it) }
    val previousMinutes = previousEntries.sumOf { minutes(it) }

    val categoryTypeById = categories.associate { it.id to it.type }
    val categoryById = categories.associateBy { it.id }

    fun entriesOfType(type: CategoryType) =
        periodEntries.filter { categoryTypeById[it.categoryId] == type }

    val ratings = periodEntries.mapNotNull { it.rating }
    val averageRating = ratings.takeIf { it.isNotEmpty() }?.average()

    val sleepEntries = entriesOfType(CategoryType.SLEEP)
    val averageSleep = sleepEntries
        .takeIf { it.isNotEmpty() }
        ?.map { minutes(it) }
        ?.average()
        ?.roundToLong()

    val periodDays = ChronoUnit.DAYS.between(periodStartDate, periodEndDate)
        .toDouble()
        .coerceAtLeast(1.0)
    val workoutCount = entriesOfType(CategoryType.WORKOUT).size
    val workoutsPerWeek = workoutCount / (periodDays / 7.0)
    val studyMinutes = entriesOfType(CategoryType.STUDY).sumOf { minutes(it) }

    val buckets = buildBuckets(
        period = period,
        periodEntries = periodEntries,
        periodStartDate = periodStartDate,
        periodEndDate = periodEndDate,
        zone = zone,
        locale = locale,
        minutesOf = ::minutes
    )

    val slices = periodEntries
        .groupBy { it.categoryId }
        .mapNotNull { (categoryId, entries) ->
            val entryMinutes = entries.sumOf { minutes(it) }
            if (entryMinutes <= 0) {
                null
            } else {
                CategorySlice(
                    category = categoryById[categoryId],
                    minutes = entryMinutes,
                    fraction = if (totalMinutes > 0) entryMinutes.toFloat() / totalMinutes else 0f
                )
            }
        }
        .sortedByDescending { it.minutes }

    val dates = allEntries.map { it.startTime.atZone(zone).toLocalDate() }.toSortedSet()
    val activeGoals = goals.filter { it.isActive }
    val goalsMet = activeGoals.count { goal ->
        val progress = calculateGoalProgress(goal, allEntries, now, zone, weekStart)
        progress.current >= progress.target
    }

    val bestBucket = buckets.filter { it.minutes > 0 }.maxByOrNull { it.minutes }
    val topSlice = slices.firstOrNull()

    return StatsUiState(
        isLoading = false,
        period = period,
        totalMinutes = totalMinutes,
        entryCount = periodEntries.size,
        averageRating = averageRating,
        averageSleepMinutes = averageSleep,
        workoutsPerWeek = workoutsPerWeek,
        studyMinutes = studyMinutes,
        buckets = buckets,
        slices = slices,
        currentStreak = currentStreak(dates, today),
        bestStreak = bestStreak(dates),
        goalsMet = goalsMet,
        goalsTotal = activeGoals.size,
        comparisonMinutes = totalMinutes - previousMinutes,
        bestBucketLabel = bestBucket?.label,
        bestBucketMinutes = bestBucket?.minutes ?: 0,
        topCategoryName = topSlice?.category?.name,
        topCategoryMinutes = topSlice?.minutes ?: 0,
        hasData = periodEntries.isNotEmpty()
    )
}

private fun buildBuckets(
    period: StatsPeriod,
    periodEntries: List<ActivityEntry>,
    periodStartDate: LocalDate,
    periodEndDate: LocalDate,
    zone: ZoneId,
    locale: Locale,
    minutesOf: (ActivityEntry) -> Long
): List<StatsBucket> {
    if (period == StatsPeriod.YEAR) {
        return (1..12).map { monthValue ->
            val month = Month.of(monthValue)
            val entries = periodEntries.filter {
                it.startTime.atZone(zone).toLocalDate().month == month
            }
            StatsBucket(
                label = month.getDisplayName(TextStyle.SHORT, locale),
                minutes = entries.sumOf { minutesOf(it) },
                averageRating = entries.mapNotNull { it.rating }.takeIf { it.isNotEmpty() }?.average()
            )
        }
    }

    val days = ChronoUnit.DAYS.between(periodStartDate, periodEndDate).toInt()
    return (0 until days).map { offset ->
        val date = periodStartDate.plusDays(offset.toLong())
        val entries = periodEntries.filter { it.startTime.atZone(zone).toLocalDate() == date }
        val label = if (period == StatsPeriod.WEEK) {
            date.dayOfWeek.getDisplayName(TextStyle.SHORT, locale)
        } else {
            date.dayOfMonth.toString()
        }
        StatsBucket(
            label = label,
            minutes = entries.sumOf { minutesOf(it) },
            averageRating = entries.mapNotNull { it.rating }.takeIf { it.isNotEmpty() }?.average()
        )
    }
}

private fun bestStreak(dates: SortedSet<LocalDate>): Int {
    var best = 0
    var run = 0
    var previous: LocalDate? = null
    for (date in dates) {
        run = if (previous != null && date == previous.plusDays(1)) run + 1 else 1
        if (run > best) best = run
        previous = date
    }
    return best
}

private fun currentStreak(dates: SortedSet<LocalDate>, today: LocalDate): Int {
    var cursor = if (today in dates) today else today.minusDays(1)
    if (cursor !in dates) return 0
    var count = 0
    while (cursor in dates) {
        count++
        cursor = cursor.minusDays(1)
    }
    return count
}
