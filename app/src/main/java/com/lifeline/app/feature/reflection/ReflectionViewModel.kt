package com.lifeline.app.feature.reflection

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lifeline.app.domain.model.Reflection
import com.lifeline.app.domain.usecase.GetReflectionUseCase
import com.lifeline.app.domain.usecase.SaveReflectionUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.Instant
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ReflectionUiState(
    val isLoading: Boolean = true,
    val date: LocalDate = LocalDate.now(),
    val wentWell: String = "",
    val toImprove: String = "",
    val dayScore: Int? = null,
    val existingId: Long = 0L,
    val createdAt: Instant = Instant.now()
)

sealed interface ReflectionEvent {
    data object Saved : ReflectionEvent
    data object SaveFailed : ReflectionEvent
}

@HiltViewModel
class ReflectionViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getReflection: GetReflectionUseCase,
    private val saveReflection: SaveReflectionUseCase
) : ViewModel() {

    private val date: LocalDate = savedStateHandle.get<String>("date")
        ?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
        ?: LocalDate.now()

    private val _uiState = MutableStateFlow(ReflectionUiState(date = date))
    val uiState: StateFlow<ReflectionUiState> = _uiState.asStateFlow()

    private val _events = Channel<ReflectionEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    init {
        load()
    }

    private fun load() {
        viewModelScope.launch {
            val existing = getReflection(date)
            if (existing == null) {
                _uiState.update { it.copy(isLoading = false) }
            } else {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        wentWell = existing.wentWell,
                        toImprove = existing.toImprove,
                        dayScore = existing.dayScore,
                        existingId = existing.id,
                        createdAt = existing.createdAt
                    )
                }
            }
        }
    }

    fun onWentWellChange(value: String) = _uiState.update { it.copy(wentWell = value) }

    fun onToImproveChange(value: String) = _uiState.update { it.copy(toImprove = value) }

    fun onDayScoreChange(value: Int?) = _uiState.update { it.copy(dayScore = value) }

    fun save() {
        val state = _uiState.value
        val reflection = Reflection(
            id = state.existingId,
            date = state.date,
            wentWell = state.wentWell.trim(),
            toImprove = state.toImprove.trim(),
            dayScore = state.dayScore,
            createdAt = state.createdAt,
            updatedAt = Instant.now()
        )
        viewModelScope.launch {
            runCatching { saveReflection(reflection) }
                .onSuccess { id ->
                    _uiState.update { it.copy(existingId = id) }
                    _events.send(ReflectionEvent.Saved)
                }
                .onFailure { _events.send(ReflectionEvent.SaveFailed) }
        }
    }
}
