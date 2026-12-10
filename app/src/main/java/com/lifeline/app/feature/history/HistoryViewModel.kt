package com.lifeline.app.feature.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lifeline.app.domain.model.ActivityEntry
import com.lifeline.app.domain.usecase.DeleteEntryUseCase
import com.lifeline.app.domain.usecase.ObserveCategoriesUseCase
import com.lifeline.app.domain.usecase.ObserveMonthEntriesUseCase
import com.lifeline.app.domain.usecase.RestoreEntryUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class HistoryViewModel @Inject constructor(
    observeMonthEntries: ObserveMonthEntriesUseCase,
    observeCategories: ObserveCategoriesUseCase,
    private val deleteEntry: DeleteEntryUseCase,
    private val restoreEntry: RestoreEntryUseCase
) : ViewModel() {

    private val zone: ZoneId = ZoneId.systemDefault()
    private val visibleMonth = MutableStateFlow(YearMonth.now())
    private val selectedDate = MutableStateFlow<LocalDate?>(null)
    private val categoryFilterId = MutableStateFlow<Long?>(null)
    private val searchQuery = MutableStateFlow("")

    private data class Filters(
        val month: YearMonth,
        val selectedDate: LocalDate?,
        val categoryId: Long?,
        val query: String
    )

    private val filters = combine(
        visibleMonth,
        selectedDate,
        categoryFilterId,
        searchQuery
    ) { month, date, category, query ->
        Filters(month, date, category, query)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    private val monthEntries = filters.flatMapLatest { observeMonthEntries(it.month) }

    val uiState: StateFlow<HistoryUiState> = combine(
        filters,
        monthEntries,
        observeCategories()
    ) { filter, entries, categories ->
        val filtered = filterHistoryEntries(
            entries = entries,
            query = filter.query,
            categoryId = filter.categoryId,
            selectedDate = filter.selectedDate,
            zone = zone
        ).sortedByDescending { it.startTime }

        HistoryUiState(
            isLoading = false,
            visibleMonth = filter.month,
            selectedDate = filter.selectedDate,
            categoryFilterId = filter.categoryId,
            searchQuery = filter.query,
            categories = categories,
            days = groupHistoryByDay(filtered, zone),
            datesWithEntries = filtered
                .map { it.startTime.atZone(zone).toLocalDate() }
                .toSet()
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HistoryUiState()
    )

    fun showPreviousMonth() {
        visibleMonth.update { it.minusMonths(1) }
        selectedDate.value = null
    }

    fun showNextMonth() {
        visibleMonth.update { it.plusMonths(1) }
        selectedDate.value = null
    }

    fun selectDate(date: LocalDate) {
        selectedDate.update { current -> if (current == date) null else date }
    }

    fun clearSelectedDate() {
        selectedDate.value = null
    }

    fun selectCategory(id: Long?) {
        categoryFilterId.value = id
    }

    fun onSearchChange(query: String) {
        searchQuery.value = query
    }

    fun delete(entry: ActivityEntry) {
        viewModelScope.launch { deleteEntry(entry.id) }
    }

    fun restore(entry: ActivityEntry) {
        viewModelScope.launch { restoreEntry(entry) }
    }
}
