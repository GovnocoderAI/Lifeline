package com.lifeline.app.feature.today

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lifeline.app.data.timer.TimerManager
import com.lifeline.app.domain.model.ActivityEntry
import com.lifeline.app.domain.usecase.DeleteEntryUseCase
import com.lifeline.app.domain.usecase.ObserveCategoriesUseCase
import com.lifeline.app.domain.usecase.ObserveDayEntriesUseCase
import com.lifeline.app.domain.usecase.ObserveRunningActivityUseCase
import com.lifeline.app.domain.usecase.RestoreEntryUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class TodayViewModel @Inject constructor(
    observeCategories: ObserveCategoriesUseCase,
    observeRunning: ObserveRunningActivityUseCase,
    observeDayEntries: ObserveDayEntriesUseCase,
    private val timerManager: TimerManager,
    private val deleteEntry: DeleteEntryUseCase,
    private val restoreEntry: RestoreEntryUseCase
) : ViewModel() {

    val uiState: StateFlow<TodayUiState> = combine(
        observeCategories(),
        observeRunning(),
        observeDayEntries()
    ) { categories, running, entries ->
        TodayUiState(
            isLoading = false,
            categories = categories,
            running = running,
            runningCategory = running?.let { active ->
                categories.firstOrNull { it.id == active.categoryId }
            },
            todayEntries = entries
                .filter { it.endTime != null }
                .sortedByDescending { it.startTime }
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = TodayUiState()
    )

    fun start(categoryId: Long) {
        viewModelScope.launch { timerManager.start(categoryId) }
    }

    fun stop() {
        viewModelScope.launch { timerManager.stop() }
    }

    fun delete(entry: ActivityEntry) {
        viewModelScope.launch { deleteEntry(entry.id) }
    }

    fun restore(entry: ActivityEntry) {
        viewModelScope.launch { restoreEntry(entry) }
    }
}
