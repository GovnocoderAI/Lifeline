package com.lifeline.app.data.local.db

import androidx.room.TypeConverter
import com.lifeline.app.domain.model.CategoryType
import com.lifeline.app.domain.model.GoalMetric
import com.lifeline.app.domain.model.GoalPeriod
import com.lifeline.app.domain.model.PlanStatus
import com.lifeline.app.domain.model.RecurrenceRule
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime

/**
 * Room type converters. Simple value types (times, enums) are stored natively;
 * rich payloads (details, tags, checklists) live as JSON strings built by mappers.
 */
class Converters {
    @TypeConverter
    fun instantToEpochMilli(value: Instant): Long = value.toEpochMilli()

    @TypeConverter
    fun epochMilliToInstant(value: Long): Instant = Instant.ofEpochMilli(value)

    @TypeConverter
    fun localDateToEpochDay(value: LocalDate): Long = value.toEpochDay()

    @TypeConverter
    fun epochDayToLocalDate(value: Long): LocalDate = LocalDate.ofEpochDay(value)

    @TypeConverter
    fun localTimeToSecondOfDay(value: LocalTime): Int = value.toSecondOfDay()

    @TypeConverter
    fun secondOfDayToLocalTime(value: Int): LocalTime = LocalTime.ofSecondOfDay(value.toLong())

    @TypeConverter
    fun categoryTypeToString(value: CategoryType): String = value.name

    @TypeConverter
    fun stringToCategoryType(value: String): CategoryType = CategoryType.valueOf(value)

    @TypeConverter
    fun goalMetricToString(value: GoalMetric): String = value.name

    @TypeConverter
    fun stringToGoalMetric(value: String): GoalMetric = GoalMetric.valueOf(value)

    @TypeConverter
    fun goalPeriodToString(value: GoalPeriod): String = value.name

    @TypeConverter
    fun stringToGoalPeriod(value: String): GoalPeriod = GoalPeriod.valueOf(value)

    @TypeConverter
    fun planStatusToString(value: PlanStatus): String = value.name

    @TypeConverter
    fun stringToPlanStatus(value: String): PlanStatus = PlanStatus.valueOf(value)

    @TypeConverter
    fun recurrenceRuleToString(value: RecurrenceRule): String = value.name

    @TypeConverter
    fun stringToRecurrenceRule(value: String): RecurrenceRule = RecurrenceRule.valueOf(value)
}
