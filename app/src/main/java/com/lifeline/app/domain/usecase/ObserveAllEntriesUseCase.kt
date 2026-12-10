package com.lifeline.app.domain.usecase

import com.lifeline.app.domain.model.ActivityEntry
import com.lifeline.app.domain.repository.ActivityRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class ObserveAllEntriesUseCase @Inject constructor(
    private val repository: ActivityRepository
) {
    operator fun invoke(): Flow<List<ActivityEntry>> = repository.observeAll()
}
