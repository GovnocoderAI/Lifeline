package com.lifeline.app.core.util

import java.time.Instant
import java.time.LocalTime
import java.time.ZoneOffset
import org.junit.Assert.assertEquals
import org.junit.Test

class NextOccurrenceTest {

    private val zone = ZoneOffset.UTC

    @Test
    fun returnsTodayWhenTimeIsStillAhead() {
        val now = Instant.parse("2024-03-20T10:00:00Z")
        val next = nextOccurrenceInstant(LocalTime.of(18, 0), now, zone)
        assertEquals(Instant.parse("2024-03-20T18:00:00Z"), next)
    }

    @Test
    fun returnsTomorrowWhenTimeHasPassed() {
        val now = Instant.parse("2024-03-20T19:00:00Z")
        val next = nextOccurrenceInstant(LocalTime.of(18, 0), now, zone)
        assertEquals(Instant.parse("2024-03-21T18:00:00Z"), next)
    }

    @Test
    fun exactMatchRollsToTomorrow() {
        val now = Instant.parse("2024-03-20T18:00:00Z")
        val next = nextOccurrenceInstant(LocalTime.of(18, 0), now, zone)
        assertEquals(Instant.parse("2024-03-21T18:00:00Z"), next)
    }
}
