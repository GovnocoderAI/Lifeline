package com.lifeline.app.feature.history

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lifeline.app.R
import com.lifeline.app.core.designsystem.category.icon
import com.lifeline.app.core.designsystem.component.EmptyState
import com.lifeline.app.core.designsystem.component.SwipeToDeleteEntry
import com.lifeline.app.core.designsystem.theme.Spacing
import com.lifeline.app.core.settings.LocalAppSettings
import com.lifeline.app.core.util.formatDate
import com.lifeline.app.core.util.formatDuration
import com.lifeline.app.domain.model.ActivityEntry
import com.lifeline.app.domain.model.Category
import com.lifeline.app.feature.history.component.MonthCalendar
import java.time.LocalDate
import kotlinx.coroutines.launch

@Composable
fun HistoryScreen(
    onEditEntry: (Long) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HistoryViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val deletedMessage = stringResource(R.string.today_entry_deleted)
    val undoLabel = stringResource(R.string.action_undo)
    val weekStart = LocalAppSettings.current.firstDayOfWeek

    Scaffold(
        modifier = modifier,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            Column(modifier = Modifier.padding(horizontal = Spacing.md)) {
                MonthCalendar(
                    month = state.visibleMonth,
                    selectedDate = state.selectedDate,
                    datesWithEntries = state.datesWithEntries,
                    weekStart = weekStart,
                    onPreviousMonth = viewModel::showPreviousMonth,
                    onNextMonth = viewModel::showNextMonth,
                    onDayClick = viewModel::selectDate
                )
                SearchField(
                    query = state.searchQuery,
                    onQueryChange = viewModel::onSearchChange
                )
                CategoryFilterRow(
                    categories = state.categories,
                    selectedId = state.categoryFilterId,
                    onSelect = viewModel::selectCategory
                )
                val selectedDate = state.selectedDate
                if (selectedDate != null) {
                    SelectedDayBar(date = selectedDate, onClear = viewModel::clearSelectedDate)
                }
            }
            Spacer(Modifier.height(Spacing.xs))

            when {
                state.isLoading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }

                state.days.isEmpty() -> {
                    val hasFilters = state.searchQuery.isNotBlank() ||
                        state.categoryFilterId != null ||
                        state.selectedDate != null
                    EmptyState(
                        icon = Icons.Filled.DateRange,
                        title = stringResource(R.string.history_empty_title),
                        message = stringResource(
                            if (hasFilters) {
                                R.string.history_no_results
                            } else {
                                R.string.history_empty_message
                            }
                        ),
                        modifier = Modifier.weight(1f)
                    )
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentPadding = PaddingValues(
                            horizontal = Spacing.md,
                            vertical = Spacing.sm
                        ),
                        verticalArrangement = Arrangement.spacedBy(Spacing.lg)
                    ) {
                        items(state.days, key = { it.date }) { day ->
                            DaySection(
                                day = day,
                                categoryOf = state::categoryOf,
                                onEdit = onEditEntry,
                                onDelete = { entry ->
                                    viewModel.delete(entry)
                                    scope.launch {
                                        val result = snackbarHostState.showSnackbar(
                                            message = deletedMessage,
                                            actionLabel = undoLabel
                                        )
                                        if (result == SnackbarResult.ActionPerformed) {
                                            viewModel.restore(entry)
                                        }
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchField(query: String, onQueryChange: (String) -> Unit) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        placeholder = { Text(stringResource(R.string.history_search_hint)) },
        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = stringResource(R.string.action_clear)
                    )
                }
            }
        },
        singleLine = true,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = Spacing.sm)
    )
}

@Composable
private fun CategoryFilterRow(
    categories: List<Category>,
    selectedId: Long?,
    onSelect: (Long?) -> Unit
) {
    LazyRow(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = Spacing.sm),
        horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
    ) {
        item {
            FilterChip(
                selected = selectedId == null,
                onClick = { onSelect(null) },
                label = { Text(stringResource(R.string.history_filter_all)) }
            )
        }
        items(categories, key = { it.id }) { category ->
            FilterChip(
                selected = selectedId == category.id,
                onClick = { onSelect(if (selectedId == category.id) null else category.id) },
                label = { Text(category.name) },
                leadingIcon = {
                    Icon(
                        imageVector = category.icon(),
                        contentDescription = null,
                        modifier = Modifier.size(FilterChipDefaults.IconSize)
                    )
                }
            )
        }
    }
}

@Composable
private fun SelectedDayBar(date: LocalDate, onClear: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = Spacing.xs),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = date.formatDate(),
            style = MaterialTheme.typography.titleSmall,
            modifier = Modifier.weight(1f)
        )
        TextButton(onClick = onClear) {
            Text(stringResource(R.string.history_show_month))
        }
    }
}

@Composable
private fun DaySection(
    day: HistoryDay,
    categoryOf: (Long) -> Category?,
    onEdit: (Long) -> Unit,
    onDelete: (ActivityEntry) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = day.date.formatDate(),
                style = MaterialTheme.typography.titleSmall,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = formatDuration(day.totalMinutes),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        day.entries.forEach { entry ->
            SwipeToDeleteEntry(
                entry = entry,
                category = categoryOf(entry.categoryId),
                onClick = { onEdit(entry.id) },
                onDelete = { onDelete(entry) }
            )
        }
    }
}
