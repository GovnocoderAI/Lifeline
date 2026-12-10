package com.lifeline.app.domain.usecase

import com.lifeline.app.domain.model.ActivityEntry
import com.lifeline.app.domain.repository.ActivityRepository
import java.time.LocalDate
import java.time.ZoneId
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class ObserveDayEntriesUseCase @Inject constructor(
    private val repository: ActivityRepository
) {
    operator fun invoke(
        date: LocalDate = LocalDate.now(),
        zone: ZoneId = ZoneId.systemDefault()
    ): Flow<List<ActivityEntry>> {
        val start = date.atStartOfDay(zone).toInstant()
        val end = date.plusDays(1).atStartOfDay(zone).toInstant()
        return repository.observeBetween(start, end)
    }
}
