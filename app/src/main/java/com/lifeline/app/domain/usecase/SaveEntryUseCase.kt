package com.lifeline.app.domain.usecase

import com.lifeline.app.domain.model.ActivityEntry
import com.lifeline.app.domain.repository.ActivityRepository
import javax.inject.Inject

sealed interface SaveEntryResult {
    data class Success(val id: Long) : SaveEntryResult
    data object Overlaps : SaveEntryResult
    data object InvalidTimeRange : SaveEntryResult
}

/**
 * Validates and persists a manually created or edited (completed) entry.
 */
class SaveEntryUseCase @Inject constructor(
    private val repository: ActivityRepository
) {
    suspend operator fun invoke(entry: ActivityEntry): SaveEntryResult {
        val end = entry.endTime ?: return SaveEntryResult.InvalidTimeRange
        if (!end.isAfter(entry.startTime)) return SaveEntryResult.InvalidTimeRange

        val overlaps = repository.findOverlapping(entry.startTime, end, entry.id)
        if (overlaps.isNotEmpty()) return SaveEntryResult.Overlaps

        val id = if (entry.id == 0L) {
            repository.insert(entry)
        } else {
            repository.update(entry)
            entry.id
        }
        return SaveEntryResult.Success(id)
    }
}
