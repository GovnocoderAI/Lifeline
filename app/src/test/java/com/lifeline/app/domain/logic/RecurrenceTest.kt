package com.lifeline.app.domain.logic

import com.lifeline.app.domain.model.RecurrenceRule
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

class RecurrenceTest {

    @Test
    fun noneReturnsSingleDate() {
        val start = LocalDate.of(2024, 3, 1)
        assertEquals(listOf(start), expandOccurrences(start, RecurrenceRule.NONE))
    }

    @Test
    fun dailyIncludesEveryDayInHorizon() {
        val start = LocalDate.of(2024, 3, 1)
        val dates = expandOccurrences(start, RecurrenceRule.DAILY, horizonDays = 3)
        assertEquals(
            listOf(
                LocalDate.of(2024, 3, 1),
                LocalDate.of(2024, 3, 2),
                LocalDate.of(2024, 3, 3),
                LocalDate.of(2024, 3, 4)
            ),
            dates
        )
    }

    @Test
    fun weeklyStepsSevenDays() {
        val start = LocalDate.of(2024, 3, 1)
        val dates = expandOccurrences(start, RecurrenceRule.WEEKLY, horizonDays = 30)
        assertEquals(
            listOf(
                LocalDate.of(2024, 3, 1),
                LocalDate.of(2024, 3, 8),
                LocalDate.of(2024, 3, 15),
                LocalDate.of(2024, 3, 22),
                LocalDate.of(2024, 3, 29)
            ),
            dates
        )
    }

    @Test
    fun weekdaysSkipWeekends() {
        val start = LocalDate.of(2024, 3, 1) // Friday
        val dates = expandOccurrences(start, RecurrenceRule.WEEKDAYS, horizonDays = 7)
        assertEquals(
            listOf(
                LocalDate.of(2024, 3, 1),
                LocalDate.of(2024, 3, 4),
                LocalDate.of(2024, 3, 5),
                LocalDate.of(2024, 3, 6),
                LocalDate.of(2024, 3, 7),
                LocalDate.of(2024, 3, 8)
            ),
            dates
        )
    }
}
