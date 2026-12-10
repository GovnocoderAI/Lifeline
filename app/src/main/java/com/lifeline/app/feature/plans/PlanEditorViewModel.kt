package com.lifeline.app.feature.plans

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lifeline.app.domain.model.Category
import com.lifeline.app.domain.model.ChecklistItem
import com.lifeline.app.domain.model.PlanStatus
import com.lifeline.app.domain.model.PlannedItem
import com.lifeline.app.domain.model.RecurrenceRule
import com.lifeline.app.domain.usecase.DeletePlanItemUseCase
import com.lifeline.app.domain.usecase.GetPlanItemUseCase
import com.lifeline.app.domain.usecase.ObserveCategoriesUseCase
import com.lifeline.app.domain.usecase.SavePlanItemUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import javax.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PlanEditorUiState(
    val isLoading: Boolean = true,
    val isEditing: Boolean = false,
    val loadFailed: Boolean = false,
    val categories: List<Category> = emptyList(),
    val title: String = "",
    val categoryId: Long? = null,
    val date: LocalDate = LocalDate.now(),
    val hasTime: Boolean = false,
    val startTime: LocalTime = LocalTime.of(9, 0),
    val durationText: String = "",
    val checklist: List<ChecklistItem> = emptyList(),
    val recurrence: RecurrenceRule = RecurrenceRule.NONE,
    val status: PlanStatus = PlanStatus.PLANNED,
    val linkedEntryId: Long? = null,
    val createdAt: Instant = Instant.now()
)

sealed interface PlanEditorEvent {
    data object Saved : PlanEditorEvent
    data object DeleteDone : PlanEditorEvent
    data object TitleRequired : PlanEditorEvent
    data object DurationInvalid : PlanEditorEvent
    data object SaveFailed : PlanEditorEvent
}

@HiltViewModel
class PlanEditorViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val observeCategories: ObserveCategoriesUseCase,
    private val getItem: GetPlanItemUseCase,
    private val saveItem: SavePlanItemUseCase,
    private val deleteItem: DeletePlanItemUseCase
) : ViewModel() {

    private val itemId: Long? = savedStateHandle.get<Long>("itemId")
    private val defaultDate: LocalDate? = savedStateHandle.get<String>("date")?.let { raw ->
        runCatching { LocalDate.parse(raw) }.getOrNull()
    }

    private val _uiState = MutableStateFlow(PlanEditorUiState(isEditing = itemId != null))
    val uiState: StateFlow<PlanEditorUiState> = _uiState.asStateFlow()

    private val _events = Channel<PlanEditorEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    init {
        load()
    }

    private fun load() {
        viewModelScope.launch {
            val categories = observeCategories().first()
            if (itemId == null) {
                _uiState.value = PlanEditorUiState(
                    isLoading = false,
                    categories = categories,
                    date = defaultDate ?: LocalDate.now()
                )
                return@launch
            }
            val item = getItem(itemId)
            if (item == null) {
                _uiState.update {
                    it.copy(isLoading = false, loadFailed = true, categories = categories)
                }
                return@launch
            }
            _uiState.value = PlanEditorUiState(
                isLoading = false,
                isEditing = true,
                categories = categories,
                title = item.title,
                categoryId = item.categoryId,
                date = item.date,
                hasTime = item.startTime != null,
                startTime = item.startTime ?: LocalTime.of(9, 0),
                durationText = item.plannedDurationMinutes?.toString().orEmpty(),
                checklist = item.checklist,
                recurrence = item.recurrence,
                status = item.status,
                linkedEntryId = item.linkedEntryId,
                createdAt = item.createdAt
            )
        }
    }

    fun onTitleChange(title: String) = _uiState.update { it.copy(title = title) }

    fun onCategorySelected(id: Long?) = _uiState.update { it.copy(categoryId = id) }

    fun onDateChange(date: LocalDate) = _uiState.update { it.copy(date = date) }

    fun onHasTimeChange(hasTime: Boolean) = _uiState.update { it.copy(hasTime = hasTime) }

    fun onStartTimeChange(time: LocalTime) = _uiState.update { it.copy(startTime = time) }

    fun onDurationChange(text: String) =
        _uiState.update { it.copy(durationText = text.filter(Char::isDigit).take(4)) }

    fun onRecurrenceChange(rule: RecurrenceRule) = _uiState.update { it.copy(recurrence = rule) }

    fun onAddChecklist(text: String) {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return
        _uiState.update { it.copy(checklist = it.checklist + ChecklistItem(trimmed)) }
    }

    fun onToggleChecklist(index: Int) {
        _uiState.update { state ->
            state.copy(
                checklist = state.checklist.mapIndexed { i, item ->
                    if (i == index) item.copy(isDone = !item.isDone) else item
                }
            )
        }
    }

    fun onRemoveChecklist(index: Int) {
        _uiState.update { state ->
            state.copy(checklist = state.checklist.filterIndexed { i, _ -> i != index })
        }
    }

    fun save() {
        val state = _uiState.value
        if (state.title.isBlank()) {
            viewModelScope.launch { _events.send(PlanEditorEvent.TitleRequired) }
            return
        }
        val duration = if (state.durationText.isBlank()) {
            null
        } else {
            state.durationText.toIntOrNull()?.takeIf { it > 0 }
        }
        if (state.durationText.isNotBlank() && duration == null) {
            viewModelScope.launch { _events.send(PlanEditorEvent.DurationInvalid) }
            return
        }

        val item = PlannedItem(
            id = itemId ?: 0L,
            title = state.title.trim(),
            categoryId = state.categoryId,
            date = state.date,
            startTime = if (state.hasTime) state.startTime else null,
            plannedDurationMinutes = duration,
            checklist = state.checklist,
            status = state.status,
            linkedEntryId = state.linkedEntryId,
            recurrence = state.recurrence,
            createdAt = state.createdAt
        )
        viewModelScope.launch {
            runCatching { saveItem(item) }
                .onSuccess { _events.send(PlanEditorEvent.Saved) }
                .onFailure { _events.send(PlanEditorEvent.SaveFailed) }
        }
    }

    fun delete() {
        val id = itemId ?: return
        viewModelScope.launch {
            runCatching { deleteItem(id) }
                .onSuccess { _events.send(PlanEditorEvent.DeleteDone) }
                .onFailure { _events.send(PlanEditorEvent.SaveFailed) }
        }
    }
}
