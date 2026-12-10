package com.lifeline.app.feature.history

import com.lifeline.app.domain.model.ActivityEntry
import java.time.LocalDate
import java.time.ZoneOffset
import org.junit.Assert.assertEquals
import org.junit.Test

class HistoryFilterTest {

    private val zone = ZoneOffset.UTC

    private fun entry(
        id: Long,
        categoryId: Long,
        day: Int,
        note: String = "",
        tags: List<String> = emptyList(),
        minutes: Long = 60
    ): ActivityEntry {
        val start = LocalDate.of(2024, 3, day).atTime(9, 0).toInstant(zone)
        return ActivityEntry(
            id = id,
            categoryId = categoryId,
            startTime = start,
            endTime = start.plusSeconds(minutes * 60),
            note = note,
            tags = tags
        )
    }

    private val entries = listOf(
        entry(1, 10, 1, note = "Morning run", tags = listOf("health")),
        entry(2, 20, 1, note = "Read a book"),
        entry(3, 10, 2, note = "Gym", tags = listOf("strength"))
    )

    @Test
    fun filtersByCategory() {
        val result = filterHistoryEntries(entries, "", categoryId = 10, selectedDate = null, zone = zone)
        assertEquals(listOf(1L, 3L), result.map { it.id })
    }

    @Test
    fun filtersBySelectedDate() {
        val result = filterHistoryEntries(
            entries,
            query = "",
            categoryId = null,
            selectedDate = LocalDate.of(2024, 3, 2),
            zone = zone
        )
        assertEquals(listOf(3L), result.map { it.id })
    }

    @Test
    fun searchMatchesNotesCaseInsensitive() {
        val result = filterHistoryEntries(entries, "book", null, null, zone)
        assertEquals(listOf(2L), result.map { it.id })
    }

    @Test
    fun searchMatchesTags() {
        val result = filterHistoryEntries(entries, "STRENGTH", null, null, zone)
        assertEquals(listOf(3L), result.map { it.id })
    }

    @Test
    fun groupsByDayNewestFirstWithTotals() {
        val groups = groupHistoryByDay(entries, zone)

        assertEquals(
            listOf(LocalDate.of(2024, 3, 2), LocalDate.of(2024, 3, 1)),
            groups.map { it.date }
        )
        assertEquals(60L, groups[0].totalMinutes)
        assertEquals(120L, groups[1].totalMinutes)
    }
}
