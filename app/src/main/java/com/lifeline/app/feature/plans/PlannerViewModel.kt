package com.lifeline.app.feature.plans

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lifeline.app.domain.model.PlanStatus
import com.lifeline.app.domain.model.PlannedItem
import com.lifeline.app.domain.usecase.ConvertPlanResult
import com.lifeline.app.domain.usecase.ConvertPlanToEntryUseCase
import com.lifeline.app.domain.usecase.DeletePlanItemUseCase
import com.lifeline.app.domain.usecase.ObserveCategoriesUseCase
import com.lifeline.app.domain.usecase.ObservePlansForDateUseCase
import com.lifeline.app.domain.usecase.UpdatePlanStatusUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface PlannerEvent {
    data object Converted : PlannerEvent
    data object NoCategory : PlannerEvent
    data object Overlap : PlannerEvent
    data object Error : PlannerEvent
}

@HiltViewModel
class PlannerViewModel @Inject constructor(
    observePlansForDate: ObservePlansForDateUseCase,
    observeCategories: ObserveCategoriesUseCase,
    private val updateStatus: UpdatePlanStatusUseCase,
    private val deletePlan: DeletePlanItemUseCase,
    private val convertPlan: ConvertPlanToEntryUseCase
) : ViewModel() {

    private val selectedDate = MutableStateFlow(LocalDate.now())

    private val _events = Channel<PlannerEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    private val plans = selectedDate.flatMapLatest { observePlansForDate(it) }

    val uiState: StateFlow<PlannerUiState> = combine(
        selectedDate,
        plans,
        observeCategories()
    ) { date, items, categories ->
        val sorted = items.sortedWith(
            compareBy<PlannedItem>(
                { it.startTime?.toSecondOfDay() ?: Int.MAX_VALUE },
                { it.title }
            )
        )
        PlannerUiState(
            isLoading = false,
            selectedDate = date,
            items = sorted.map { item ->
                PlanItemUi(item = item, category = categories.firstOrNull { it.id == item.categoryId })
            },
            categories = categories
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = PlannerUiState()
    )

    fun previousDay() = selectedDate.update { it.minusDays(1) }

    fun nextDay() = selectedDate.update { it.plusDays(1) }

    fun goToToday() {
        selectedDate.value = LocalDate.now()
    }

    fun setStatus(item: PlannedItem, status: PlanStatus) {
        viewModelScope.launch { updateStatus(item, status) }
    }

    fun delete(item: PlannedItem) {
        viewModelScope.launch { deletePlan(item.id) }
    }

    fun convert(item: PlannedItem) {
        viewModelScope.launch {
            when (convertPlan(item)) {
                is ConvertPlanResult.Success -> _events.send(PlannerEvent.Converted)
                ConvertPlanResult.NoCategory -> _events.send(PlannerEvent.NoCategory)
                ConvertPlanResult.Overlaps -> _events.send(PlannerEvent.Overlap)
                ConvertPlanResult.InvalidTime -> _events.send(PlannerEvent.Error)
            }
        }
    }
}
