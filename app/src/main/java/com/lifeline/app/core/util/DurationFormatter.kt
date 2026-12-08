package com.lifeline.app.core.util

/**
 * Formats a duration expressed in whole minutes into a compact, human readable
 * string such as "45m", "2h" or "1h 30m". Negative input is clamped to zero.
 */
fun formatDuration(totalMinutes: Long): String {
    val minutes = totalMinutes.coerceAtLeast(0)
    val hours = minutes / 60
    val remainder = minutes % 60
    return when {
        hours > 0 && remainder > 0 -> "${hours}h ${remainder}m"
        hours > 0 -> "${hours}h"
        else -> "${remainder}m"
    }
}
