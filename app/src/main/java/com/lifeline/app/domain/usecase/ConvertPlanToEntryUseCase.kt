package com.lifeline.app.domain.usecase

import com.lifeline.app.domain.model.ActivityEntry
import com.lifeline.app.domain.model.PlanStatus
import com.lifeline.app.domain.model.PlannedItem
import com.lifeline.app.domain.repository.PlanRepository
import java.time.Instant
import java.time.ZoneId
import javax.inject.Inject

sealed interface ConvertPlanResult {
    data class Success(val entryId: Long) : ConvertPlanResult
    data object NoCategory : ConvertPlanResult
    data object Overlaps : ConvertPlanResult
    data object InvalidTime : ConvertPlanResult
}

/**
 * Turns a planned item into a real logged entry and marks the plan as done.
 */
class ConvertPlanToEntryUseCase @Inject constructor(
    private val planRepository: PlanRepository,
    private val saveEntry: SaveEntryUseCase
) {
    suspend operator fun invoke(
        item: PlannedItem,
        now: Instant = Instant.now(),
        zone: ZoneId = ZoneId.systemDefault()
    ): ConvertPlanResult {
        val categoryId = item.categoryId ?: return ConvertPlanResult.NoCategory
        val time = item.startTime ?: now.atZone(zone).toLocalTime().withSecond(0).withNano(0)
        val start = item.date.atTime(time).atZone(zone).toInstant()
        val durationMinutes = (item.plannedDurationMinutes ?: DEFAULT_DURATION_MINUTES).coerceAtLeast(1)
        val end = start.plusSeconds(durationMinutes * 60L)

        val entry = ActivityEntry(
            categoryId = categoryId,
            startTime = start,
            endTime = end,
            note = item.title
        )

        return when (val result = saveEntry(entry)) {
            is SaveEntryResult.Success -> {
                planRepository.upsert(
                    item.copy(status = PlanStatus.DONE, linkedEntryId = result.id)
                )
                ConvertPlanResult.Success(result.id)
            }

            SaveEntryResult.Overlaps -> ConvertPlanResult.Overlaps
            SaveEntryResult.InvalidTimeRange -> ConvertPlanResult.InvalidTime
        }
    }

    private companion object {
        const val DEFAULT_DURATION_MINUTES = 30
    }
}
