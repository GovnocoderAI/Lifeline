package com.lifeline.app.domain.usecase

import com.lifeline.app.domain.model.ActivityEntry
import com.lifeline.app.domain.repository.ActivityRepository
import java.time.Instant
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class ObserveEntriesBetweenUseCase @Inject constructor(
    private val repository: ActivityRepository
) {
    operator fun invoke(start: Instant, end: Instant): Flow<List<ActivityEntry>> =
        repository.observeBetween(start, end)
}
