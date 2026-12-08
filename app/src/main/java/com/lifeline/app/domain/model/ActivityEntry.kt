package com.lifeline.app.domain.model

import com.lifeline.app.core.serialization.NullableLocalTimeIsoSerializer
import java.time.Instant
import java.time.LocalTime
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * A single logged activity. A null [endTime] means the activity is still running.
 */
data class ActivityEntry(
    val id: Long = 0L,
    val categoryId: Long,
    val startTime: Instant,
    val endTime: Instant? = null,
    val note: String = "",
    val rating: Int? = null,
    val energy: Int? = null,
    val mood: Int? = null,
    val tags: List<String> = emptyList(),
    val details: ActivityDetails? = null
) {
    val isRunning: Boolean get() = endTime == null
}

/**
 * Category-specific payload, persisted as JSON so each category can carry its own shape.
 */
@Serializable
sealed interface ActivityDetails

@Serializable
@SerialName("sleep")
data class SleepDetails(
    val quality: Int? = null,
    @Serializable(with = NullableLocalTimeIsoSerializer::class)
    val bedTime: LocalTime? = null,
    @Serializable(with = NullableLocalTimeIsoSerializer::class)
    val wakeTime: LocalTime? = null
) : ActivityDetails

@Serializable
@SerialName("food")
data class FoodDetails(
    val mealType: MealType = MealType.SNACK,
    val description: String = "",
    val calories: Int? = null
) : ActivityDetails

@Serializable
enum class MealType {
    BREAKFAST,
    LUNCH,
    DINNER,
    SNACK
}

@Serializable
@SerialName("workout")
data class WorkoutDetails(
    val workoutType: String = "",
    val exercises: List<Exercise> = emptyList(),
    val intensity: Int? = null
) : ActivityDetails

@Serializable
data class Exercise(
    val name: String,
    val sets: Int? = null,
    val reps: Int? = null,
    val weightKg: Double? = null
)

@Serializable
@SerialName("study")
data class StudyDetails(
    val subject: String = "",
    val focusLevel: Int? = null,
    val pomodoros: Int = 0
) : ActivityDetails

@Serializable
@SerialName("custom")
data class CustomDetails(
    val text: String = ""
) : ActivityDetails
