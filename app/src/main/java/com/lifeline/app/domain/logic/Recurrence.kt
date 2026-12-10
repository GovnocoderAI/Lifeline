package com.lifeline.app.domain.logic

import com.lifeline.app.domain.model.RecurrenceRule
import java.time.DayOfWeek
import java.time.LocalDate

/**
 * Expands a recurring plan into concrete dates over a horizon, so each occurrence can be
 * checked off independently. Kept simple on purpose (no RRULE engine yet).
 */
fun expandOccurrences(
    start: LocalDate,
    rule: RecurrenceRule,
    horizonDays: Int = 30
): List<LocalDate> {
    if (rule == RecurrenceRule.NONE) return listOf(start)
    val end = start.plusDays(horizonDays.toLong())
    return when (rule) {
        RecurrenceRule.NONE -> listOf(start)

        RecurrenceRule.DAILY -> generateSequence(start) { it.plusDays(1) }
            .takeWhile { !it.isAfter(end) }
            .toList()

        RecurrenceRule.WEEKDAYS -> generateSequence(start) { it.plusDays(1) }
            .takeWhile { !it.isAfter(end) }
            .filter { it.dayOfWeek != DayOfWeek.SATURDAY && it.dayOfWeek != DayOfWeek.SUNDAY }
            .toList()

        RecurrenceRule.WEEKLY -> generateSequence(start) { it.plusWeeks(1) }
            .takeWhile { !it.isAfter(end) }
            .toList()
    }
}
