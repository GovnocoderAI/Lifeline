package com.lifeline.app.core.util

import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale

private val clockFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm")

fun Instant.formatClock(zone: ZoneId = ZoneId.systemDefault()): String =
    atZone(zone).toLocalTime().format(clockFormatter)

fun Instant.formatDate(zone: ZoneId = ZoneId.systemDefault()): String =
    atZone(zone).toLocalDate().format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM))

fun LocalDate.formatDate(): String =
    format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM))

fun LocalTime.formatClock(): String = format(clockFormatter)

fun Instant.elapsedMinutes(now: Instant = Instant.now()): Long =
    Duration.between(this, now).toMinutes().coerceAtLeast(0)

/**
 * Formats a raw second count as HH:MM:SS (hours are not capped at 24).
 */
fun formatElapsedClock(totalSeconds: Long): String {
    val seconds = totalSeconds.coerceAtLeast(0)
    val hours = seconds / 3600
    val minutes = (seconds % 3600) / 60
    val secs = seconds % 60
    return String.format(Locale.US, "%02d:%02d:%02d", hours, minutes, secs)
}
