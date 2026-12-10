package com.lifeline.app.feature.stats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lifeline.app.domain.usecase.ObserveAllEntriesUseCase
import com.lifeline.app.domain.usecase.ObserveCategoriesUseCase
import com.lifeline.app.domain.usecase.ObserveGoalsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.Instant
import java.time.ZoneId
import java.time.temporal.WeekFields
import java.util.Locale
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

@HiltViewModel
class StatsViewModel @Inject constructor(
    observeAllEntries: ObserveAllEntriesUseCase,
    observeCategories: ObserveCategoriesUseCase,
    observeGoals: ObserveGoalsUseCase
) : ViewModel() {

    private val period = MutableStateFlow(StatsPeriod.WEEK)
    private val zone: ZoneId = ZoneId.systemDefault()
    private val weekStart = WeekFields.of(Locale.getDefault()).firstDayOfWeek
    private val locale: Locale = Locale.getDefault()
    private val now: Instant = Instant.now()

    val uiState: StateFlow<StatsUiState> = combine(
        period,
        observeAllEntries(),
        observeCategories(),
        observeGoals()
    ) { selectedPeriod, entries, categories, goals ->
        computeStats(
            allEntries = entries,
            categories = categories,
            goals = goals,
            period = selectedPeriod,
            now = now,
            zone = zone,
            weekStart = weekStart,
            locale = locale
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = StatsUiState()
    )

    fun selectPeriod(period: StatsPeriod) {
        this.period.value = period
    }
}
