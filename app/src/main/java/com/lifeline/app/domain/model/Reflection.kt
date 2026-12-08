package com.lifeline.app.domain.model

import java.time.Instant
import java.time.LocalDate

/**
 * End-of-day reflection. There is at most one reflection per [date].
 */
data class Reflection(
    val id: Long = 0L,
    val date: LocalDate,
    val wentWell: String = "",
    val toImprove: String = "",
    val dayScore: Int? = null,
    val createdAt: Instant = Instant.now(),
    val updatedAt: Instant = Instant.now()
)
