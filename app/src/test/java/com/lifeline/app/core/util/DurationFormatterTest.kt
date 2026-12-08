package com.lifeline.app.core.util

import org.junit.Assert.assertEquals
import org.junit.Test

class DurationFormatterTest {
    @Test
    fun formatsMinutesOnly() {
        assertEquals("45m", formatDuration(45))
    }

    @Test
    fun formatsWholeHours() {
        assertEquals("2h", formatDuration(120))
    }

    @Test
    fun formatsHoursAndMinutes() {
        assertEquals("1h 30m", formatDuration(90))
    }

    @Test
    fun formatsZero() {
        assertEquals("0m", formatDuration(0))
    }

    @Test
    fun clampsNegativeInput() {
        assertEquals("0m", formatDuration(-15))
    }
}
