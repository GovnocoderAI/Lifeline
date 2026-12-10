package com.lifeline.app.domain.usecase

import com.lifeline.app.domain.model.ActivityEntry
import com.lifeline.app.domain.repository.ActivityRepository
import java.time.YearMonth
import java.time.ZoneId
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class ObserveMonthEntriesUseCase @Inject constructor(
    private val repository: ActivityRepository
) {
    operator fun invoke(
        month: YearMonth,
        zone: ZoneId = ZoneId.systemDefault()
    ): Flow<List<ActivityEntry>> {
        val start = month.atDay(1).atStartOfDay(zone).toInstant()
        val end = month.plusMonths(1).atDay(1).atStartOfDay(zone).toInstant()
        return repository.observeBetween(start, end)
    }
}
