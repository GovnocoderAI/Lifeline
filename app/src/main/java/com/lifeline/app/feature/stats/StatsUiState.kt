package com.lifeline.app.feature.stats

import com.lifeline.app.domain.model.Category

enum class StatsPeriod {
    WEEK,
    MONTH,
    YEAR
}

data class StatsBucket(
    val label: String,
    val minutes: Long,
    val averageRating: Double?
)

data class CategorySlice(
    val category: Category?,
    val minutes: Long,
    val fraction: Float
)

data class StatsUiState(
    val isLoading: Boolean = true,
    val period: StatsPeriod = StatsPeriod.WEEK,
    val totalMinutes: Long = 0,
    val entryCount: Int = 0,
    val averageRating: Double? = null,
    val averageSleepMinutes: Long? = null,
    val workoutsPerWeek: Double = 0.0,
    val studyMinutes: Long = 0,
    val buckets: List<StatsBucket> = emptyList(),
    val slices: List<CategorySlice> = emptyList(),
    val currentStreak: Int = 0,
    val bestStreak: Int = 0,
    val goalsMet: Int = 0,
    val goalsTotal: Int = 0,
    val comparisonMinutes: Long = 0,
    val bestBucketLabel: String? = null,
    val bestBucketMinutes: Long = 0,
    val topCategoryName: String? = null,
    val topCategoryMinutes: Long = 0,
    val hasData: Boolean = false
)
