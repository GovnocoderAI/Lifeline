package com.lifeline.app.feature.plans

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lifeline.app.domain.model.Category
import com.lifeline.app.domain.model.Goal
import com.lifeline.app.domain.model.GoalMetric
import com.lifeline.app.domain.model.GoalPeriod
import com.lifeline.app.domain.usecase.DeleteGoalUseCase
import com.lifeline.app.domain.usecase.GetGoalUseCase
import com.lifeline.app.domain.usecase.ObserveCategoriesUseCase
import com.lifeline.app.domain.usecase.SaveGoalUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.Instant
import javax.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class GoalEditorUiState(
    val isLoading: Boolean = true,
    val isEditing: Boolean = false,
    val loadFailed: Boolean = false,
    val categories: List<Category> = emptyList(),
    val selectedCategoryId: Long? = null,
    val metric: GoalMetric = GoalMetric.DURATION,
    val period: GoalPeriod = GoalPeriod.DAILY,
    val targetText: String = "60",
    val isActive: Boolean = true,
    val createdAt: Instant = Instant.now()
)

sealed interface GoalEditorEvent {
    data object Saved : GoalEditorEvent
    data object SaveFailed : GoalEditorEvent
}

@HiltViewModel
class GoalEditorViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val observeCategories: ObserveCategoriesUseCase,
    private val getGoal: GetGoalUseCase,
    private val saveGoal: SaveGoalUseCase,
    private val deleteGoal: DeleteGoalUseCase
) : ViewModel() {

    private val goalId: Long? = savedStateHandle.get<Long>("goalId")

    private val _uiState = MutableStateFlow(GoalEditorUiState(isEditing = goalId != null))
    val uiState: StateFlow<GoalEditorUiState> = _uiState.asStateFlow()

    private val _events = Channel<GoalEditorEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    init {
        load()
    }

    private fun load() {
        viewModelScope.launch {
            val categories = observeCategories().first()
            if (goalId == null) {
                val selected = categories.firstOrNull { !it.isArchived }
                _uiState.value = GoalEditorUiState(
                    isLoading = false,
                    categories = categories,
                    selectedCategoryId = selected?.id
                )
                return@launch
            }
            val goal = getGoal(goalId)
            if (goal == null) {
                _uiState.update {
                    it.copy(isLoading = false, loadFailed = true, categories = categories)
                }
                return@launch
            }
            _uiState.value = GoalEditorUiState(
                isLoading = false,
                isEditing = true,
                categories = categories,
                selectedCategoryId = goal.categoryId,
                metric = goal.metric,
                period = goal.period,
                targetText = goal.target.toString(),
                isActive = goal.isActive,
                createdAt = goal.createdAt
            )
        }
    }

    fun onCategorySelected(id: Long) = _uiState.update { it.copy(selectedCategoryId = id) }

    fun onMetricSelected(metric: GoalMetric) = _uiState.update { it.copy(metric = metric) }

    fun onPeriodSelected(period: GoalPeriod) = _uiState.update { it.copy(period = period) }

    fun onTargetChange(text: String) =
        _uiState.update { it.copy(targetText = text.filter(Char::isDigit).take(6)) }

    fun onActiveChange(active: Boolean) = _uiState.update { it.copy(isActive = active) }

    fun save() {
        val state = _uiState.value
        val categoryId = state.selectedCategoryId ?: return
        val target = state.targetText.toLongOrNull()?.coerceAtLeast(1) ?: 1
        val goal = Goal(
            id = goalId ?: 0L,
            categoryId = categoryId,
            metric = state.metric,
            target = target,
            period = state.period,
            isActive = state.isActive,
            createdAt = state.createdAt
        )
        viewModelScope.launch {
            runCatching { saveGoal(goal) }
                .onSuccess { _events.send(GoalEditorEvent.Saved) }
                .onFailure { _events.send(GoalEditorEvent.SaveFailed) }
        }
    }

    fun delete() {
        val id = goalId ?: return
        viewModelScope.launch {
            runCatching { deleteGoal(id) }
                .onSuccess { _events.send(GoalEditorEvent.Saved) }
                .onFailure { _events.send(GoalEditorEvent.SaveFailed) }
        }
    }
}
