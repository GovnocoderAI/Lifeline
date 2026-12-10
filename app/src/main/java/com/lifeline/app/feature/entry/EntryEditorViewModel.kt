package com.lifeline.app.feature.entry

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lifeline.app.domain.model.ActivityDetails
import com.lifeline.app.domain.model.ActivityEntry
import com.lifeline.app.domain.model.Category
import com.lifeline.app.domain.model.CategoryType
import com.lifeline.app.domain.usecase.GetEntryUseCase
import com.lifeline.app.domain.usecase.ObserveCategoriesUseCase
import com.lifeline.app.domain.usecase.SaveEntryResult
import com.lifeline.app.domain.usecase.SaveEntryUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import javax.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class EntryEditorViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val observeCategories: ObserveCategoriesUseCase,
    private val getEntry: GetEntryUseCase,
    private val saveEntry: SaveEntryUseCase
) : ViewModel() {

    private val entryId: Long? = savedStateHandle.get<Long>("entryId")
    private val zone: ZoneId = ZoneId.systemDefault()

    private val _uiState = MutableStateFlow(EntryEditorUiState(isEditing = entryId != null))
    val uiState: StateFlow<EntryEditorUiState> = _uiState.asStateFlow()

    private val _events = Channel<EditorEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    init {
        load()
    }

    private fun load() {
        viewModelScope.launch {
            val categories = observeCategories().first()
            if (entryId != null) {
                loadExisting(entryId, categories)
            } else {
                startNew(categories)
            }
        }
    }

    private suspend fun loadExisting(id: Long, categories: List<Category>) {
        val entry = getEntry(id)
        if (entry == null) {
            _uiState.update {
                it.copy(isLoading = false, loadFailed = true, categories = categories)
            }
            return
        }
        val start = entry.startTime.atZone(zone)
        val end = (entry.endTime ?: entry.startTime).atZone(zone)
        val category = categories.firstOrNull { it.id == entry.categoryId }
        _uiState.value = EntryEditorUiState(
            isLoading = false,
            isEditing = true,
            categories = categories,
            selectedCategoryId = entry.categoryId,
            date = start.toLocalDate(),
            startTime = start.toLocalTime().withSecond(0).withNano(0),
            endTime = end.toLocalTime().withSecond(0).withNano(0),
            note = entry.note,
            rating = entry.rating,
            energy = entry.energy,
            mood = entry.mood,
            tagsText = entry.tags.joinToString(", "),
            details = entry.details
                ?: defaultActivityDetails(category?.type ?: CategoryType.CUSTOM)
        )
    }

    private fun startNew(categories: List<Category>) {
        val now = Instant.now().atZone(zone).withSecond(0).withNano(0)
        val start = now.minusMinutes(30)
        val selected = categories.firstOrNull { !it.isArchived }
        _uiState.value = EntryEditorUiState(
            isLoading = false,
            isEditing = false,
            categories = categories,
            selectedCategoryId = selected?.id,
            date = now.toLocalDate(),
            startTime = start.toLocalTime(),
            endTime = now.toLocalTime(),
            details = selected?.let { defaultActivityDetails(it.type) }
        )
    }

    fun onCategorySelected(id: Long) {
        _uiState.update { state ->
            val category = state.categories.firstOrNull { it.id == id } ?: return@update state
            state.copy(
                selectedCategoryId = id,
                details = defaultActivityDetails(category.type)
            )
        }
    }

    fun onDateChange(date: LocalDate) = _uiState.update { it.copy(date = date) }

    fun onStartTimeChange(time: LocalTime) = _uiState.update { it.copy(startTime = time) }

    fun onEndTimeChange(time: LocalTime) = _uiState.update { it.copy(endTime = time) }

    fun onNoteChange(note: String) = _uiState.update { it.copy(note = note) }

    fun onRatingChange(value: Int?) = _uiState.update { it.copy(rating = value) }

    fun onEnergyChange(value: Int?) = _uiState.update { it.copy(energy = value) }

    fun onMoodChange(value: Int?) = _uiState.update { it.copy(mood = value) }

    fun onTagsChange(text: String) = _uiState.update { it.copy(tagsText = text) }

    fun onDetailsChange(details: ActivityDetails) = _uiState.update { it.copy(details = details) }

    fun save() {
        val state = _uiState.value
        if (state.isSaving) return
        val categoryId = state.selectedCategoryId ?: return
        val start = state.date.atTime(state.startTime).atZone(zone).toInstant()
        val end = state.date.atTime(state.endTime).atZone(zone).toInstant()
        val entry = ActivityEntry(
            id = entryId ?: 0L,
            categoryId = categoryId,
            startTime = start,
            endTime = end,
            note = state.note.trim(),
            rating = state.rating,
            energy = state.energy,
            mood = state.mood,
            tags = state.tagsText
                .split(",")
                .map { it.trim() }
                .filter { it.isNotEmpty() },
            details = state.details
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            runCatching { saveEntry(entry) }
                .onSuccess { result ->
                    when (result) {
                        is SaveEntryResult.Success -> _events.send(EditorEvent.Saved)
                        SaveEntryResult.Overlaps -> {
                            _uiState.update { it.copy(isSaving = false) }
                            _events.send(EditorEvent.Overlap)
                        }

                        SaveEntryResult.InvalidTimeRange -> {
                            _uiState.update { it.copy(isSaving = false) }
                            _events.send(EditorEvent.InvalidTime)
                        }
                    }
                }
                .onFailure {
                    _uiState.update { it.copy(isSaving = false) }
                    _events.send(EditorEvent.SaveFailed)
                }
        }
    }
}
