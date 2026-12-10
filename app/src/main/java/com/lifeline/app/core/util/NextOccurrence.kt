package com.lifeline.app.core.util

import java.time.Instant
import java.time.LocalTime
import java.time.ZoneId

/**
 * Returns the next instant at which [time] occurs (today if still ahead, otherwise tomorrow).
 */
fun nextOccurrenceInstant(
    time: LocalTime,
    now: Instant = Instant.now(),
    zone: ZoneId = ZoneId.systemDefault()
): Instant {
    val zonedNow = now.atZone(zone)
    val candidate = zonedNow.toLocalDate().atTime(time).atZone(zone)
    return if (candidate.toInstant().isAfter(now)) {
        candidate.toInstant()
    } else {
        candidate.plusDays(1).toInstant()
    }
}
