package com.lifeline.app.domain.usecase

import com.lifeline.app.domain.model.ActivityEntry
import com.lifeline.app.domain.repository.ActivityRepository
import javax.inject.Inject

/**
 * Re-inserts a previously deleted entry (used by the "Undo" snackbar action).
 */
class RestoreEntryUseCase @Inject constructor(
    private val repository: ActivityRepository
) {
    suspend operator fun invoke(entry: ActivityEntry) {
        repository.insert(entry)
    }
}
