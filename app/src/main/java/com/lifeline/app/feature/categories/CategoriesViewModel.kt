package com.lifeline.app.feature.categories

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lifeline.app.domain.model.Category
import com.lifeline.app.domain.usecase.ObserveCategoriesUseCase
import com.lifeline.app.domain.usecase.ReorderCategoriesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class CategoriesUiState(
    val isLoading: Boolean = true,
    val categories: List<Category> = emptyList()
)

@HiltViewModel
class CategoriesViewModel @Inject constructor(
    observeCategories: ObserveCategoriesUseCase,
    private val reorderCategories: ReorderCategoriesUseCase
) : ViewModel() {

    val uiState: StateFlow<CategoriesUiState> = observeCategories()
        .map { CategoriesUiState(isLoading = false, categories = it) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = CategoriesUiState()
        )

    fun moveUp(id: Long) = move(id, -1)

    fun moveDown(id: Long) = move(id, 1)

    private fun move(id: Long, direction: Int) {
        val categories = uiState.value.categories
        val index = categories.indexOfFirst { it.id == id }
        val target = index + direction
        if (index < 0 || target !in categories.indices) return

        val ids = categories.map { it.id }.toMutableList()
        val swapped = ids[index]
        ids[index] = ids[target]
        ids[target] = swapped
        viewModelScope.launch { reorderCategories(ids) }
    }
}
