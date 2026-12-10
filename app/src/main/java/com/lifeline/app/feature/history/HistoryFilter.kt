package com.lifeline.app.feature.history

import com.lifeline.app.domain.model.ActivityEntry
import java.time.Duration
import java.time.LocalDate
import java.time.ZoneId

/**
 * Pure filtering used by the History screen: by category, selected day and free-text search
 * across notes and tags (case-insensitive).
 */
fun filterHistoryEntries(
    entries: List<ActivityEntry>,
    query: String,
    categoryId: Long?,
    selectedDate: LocalDate?,
    zone: ZoneId
): List<ActivityEntry> {
    val trimmed = query.trim()
    return entries.filter { entry ->
        val matchesCategory = categoryId == null || entry.categoryId == categoryId
        val matchesDate = selectedDate == null ||
            entry.startTime.atZone(zone).toLocalDate() == selectedDate
        val matchesQuery = trimmed.isEmpty() ||
            entry.note.contains(trimmed, ignoreCase = true) ||
            entry.tags.any { it.contains(trimmed, ignoreCase = true) }
        matchesCategory && matchesDate && matchesQuery
    }
}

/**
 * Groups entries by local day (newest first) and totals their durations.
 */
fun groupHistoryByDay(entries: List<ActivityEntry>, zone: ZoneId): List<HistoryDay> =
    entries
        .groupBy { it.startTime.atZone(zone).toLocalDate() }
        .toSortedMap(compareByDescending { it })
        .map { (date, dayEntries) ->
            val totalMinutes = dayEntries.sumOf { entry ->
                val end = entry.endTime ?: entry.startTime
                Duration.between(entry.startTime, end).toMinutes().coerceAtLeast(0)
            }
            HistoryDay(
                date = date,
                entries = dayEntries.sortedBy { it.startTime },
                totalMinutes = totalMinutes
            )
        }
