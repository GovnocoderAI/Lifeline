package com.lifeline.app.feature.categories

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lifeline.app.core.designsystem.category.CategoryColorPalette
import com.lifeline.app.domain.model.Category
import com.lifeline.app.domain.model.CategoryType
import com.lifeline.app.domain.usecase.GetCategoryUseCase
import com.lifeline.app.domain.usecase.ObserveCategoriesUseCase
import com.lifeline.app.domain.usecase.SaveCategoryUseCase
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

data class CategoryEditorUiState(
    val isLoading: Boolean = true,
    val isEditing: Boolean = false,
    val loadFailed: Boolean = false,
    val name: String = "",
    val iconKey: String = "sparkle",
    val color: Int = CategoryColorPalette.first(),
    val isArchived: Boolean = false,
    val type: CategoryType = CategoryType.CUSTOM,
    val sortOrder: Int = 0,
    val createdAt: Instant = Instant.now()
)

sealed interface CategoryEditorEvent {
    data object Saved : CategoryEditorEvent
    data object NameRequired : CategoryEditorEvent
    data object SaveFailed : CategoryEditorEvent
}

@HiltViewModel
class CategoryEditorViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val observeCategories: ObserveCategoriesUseCase,
    private val getCategory: GetCategoryUseCase,
    private val saveCategory: SaveCategoryUseCase
) : ViewModel() {

    private val categoryId: Long? = savedStateHandle.get<Long>("categoryId")

    private val _uiState = MutableStateFlow(CategoryEditorUiState(isEditing = categoryId != null))
    val uiState: StateFlow<CategoryEditorUiState> = _uiState.asStateFlow()

    private val _events = Channel<CategoryEditorEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    init {
        load()
    }

    private fun load() {
        viewModelScope.launch {
            val categories = observeCategories().first()
            if (categoryId == null) {
                _uiState.value = CategoryEditorUiState(
                    isLoading = false,
                    sortOrder = (categories.maxOfOrNull { it.sortOrder } ?: -1) + 1
                )
                return@launch
            }
            val category = getCategory(categoryId)
            if (category == null) {
                _uiState.update { it.copy(isLoading = false, loadFailed = true) }
                return@launch
            }
            _uiState.value = CategoryEditorUiState(
                isLoading = false,
                isEditing = true,
                name = category.name,
                iconKey = category.icon,
                color = category.color,
                isArchived = category.isArchived,
                type = category.type,
                sortOrder = category.sortOrder,
                createdAt = category.createdAt
            )
        }
    }

    fun onNameChange(name: String) = _uiState.update { it.copy(name = name) }

    fun onIconChange(iconKey: String) = _uiState.update { it.copy(iconKey = iconKey) }

    fun onColorChange(color: Int) = _uiState.update { it.copy(color = color) }

    fun onArchivedChange(archived: Boolean) = _uiState.update { it.copy(isArchived = archived) }

    fun save() {
        val state = _uiState.value
        if (state.name.isBlank()) {
            viewModelScope.launch { _events.send(CategoryEditorEvent.NameRequired) }
            return
        }
        val category = Category(
            id = categoryId ?: 0L,
            name = state.name.trim(),
            icon = state.iconKey,
            color = state.color,
            type = state.type,
            isArchived = state.isArchived,
            sortOrder = state.sortOrder,
            createdAt = state.createdAt
        )
        viewModelScope.launch {
            runCatching { saveCategory(category) }
                .onSuccess { _events.send(CategoryEditorEvent.Saved) }
                .onFailure { _events.send(CategoryEditorEvent.SaveFailed) }
        }
    }
}
