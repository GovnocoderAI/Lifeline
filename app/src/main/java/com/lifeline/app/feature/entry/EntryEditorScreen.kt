package com.lifeline.app.feature.entry

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lifeline.app.R
import com.lifeline.app.core.designsystem.category.icon
import com.lifeline.app.core.designsystem.component.DateField
import com.lifeline.app.core.designsystem.component.ScoreSelector
import com.lifeline.app.core.designsystem.component.TimeField
import com.lifeline.app.core.designsystem.theme.Spacing
import com.lifeline.app.core.settings.LocalAppSettings
import com.lifeline.app.feature.entry.component.CategoryDetailsForm
import kotlinx.coroutines.flow.collectLatest

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EntryEditorScreen(
    onDone: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: EntryEditorViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val use24Hour = LocalAppSettings.current.use24HourFormat

    val overlapMessage = stringResource(R.string.entry_editor_error_overlap)
    val invalidTimeMessage = stringResource(R.string.entry_editor_error_invalid_time)
    val saveFailedMessage = stringResource(R.string.entry_editor_error_save)

    LaunchedEffect(Unit) {
        viewModel.events.collectLatest { event ->
            when (event) {
                EditorEvent.Saved -> onDone()
                EditorEvent.Overlap -> snackbarHostState.showSnackbar(overlapMessage)
                EditorEvent.InvalidTime -> snackbarHostState.showSnackbar(invalidTimeMessage)
                EditorEvent.SaveFailed -> snackbarHostState.showSnackbar(saveFailedMessage)
            }
        }
    }

    Scaffold(
        modifier = modifier,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                windowInsets = WindowInsets(0, 0, 0, 0),
                title = {
                    Text(
                        stringResource(
                            if (state.isEditing) {
                                R.string.entry_editor_title_edit
                            } else {
                                R.string.entry_editor_title_new
                            }
                        )
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onDone) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.action_back)
                        )
                    }
                },
                actions = {
                    if (state.isSaving) {
                        CircularProgressIndicator(
                            modifier = Modifier
                                .padding(end = Spacing.md)
                                .size(20.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        TextButton(
                            onClick = viewModel::save,
                            enabled = state.selectedCategoryId != null
                        ) {
                            Text(stringResource(R.string.action_save))
                        }
                    }
                }
            )
        }
    ) { padding ->
        if (state.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }
        if (state.loadFailed) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Text(stringResource(R.string.entry_editor_error_loading))
            }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(Spacing.md),
            verticalArrangement = Arrangement.spacedBy(Spacing.md)
        ) {
            CategorySelector(
                state = state,
                onCategorySelected = viewModel::onCategorySelected
            )

            DateField(date = state.date, onDateChange = viewModel::onDateChange)
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
                TimeField(
                    label = stringResource(R.string.entry_editor_start),
                    time = state.startTime,
                    onTimeChange = viewModel::onStartTimeChange,
                    modifier = Modifier.weight(1f),
                    use24Hour = use24Hour
                )
                TimeField(
                    label = stringResource(R.string.entry_editor_end),
                    time = state.endTime,
                    onTimeChange = viewModel::onEndTimeChange,
                    modifier = Modifier.weight(1f),
                    use24Hour = use24Hour
                )
            }

            state.details?.let { details ->
                CategoryDetailsForm(
                    details = details,
                    onDetailsChange = viewModel::onDetailsChange
                )
            }

            OutlinedTextField(
                value = state.note,
                onValueChange = viewModel::onNoteChange,
                label = { Text(stringResource(R.string.entry_editor_note)) },
                placeholder = { Text(stringResource(R.string.entry_editor_note_hint)) },
                minLines = 3,
                modifier = Modifier.fillMaxWidth()
            )

            ScoreRow(
                label = stringResource(R.string.entry_editor_rating),
                value = state.rating,
                onChange = viewModel::onRatingChange
            )
            ScoreRow(
                label = stringResource(R.string.entry_editor_energy),
                value = state.energy,
                onChange = viewModel::onEnergyChange
            )
            ScoreRow(
                label = stringResource(R.string.entry_editor_mood),
                value = state.mood,
                onChange = viewModel::onMoodChange
            )

            OutlinedTextField(
                value = state.tagsText,
                onValueChange = viewModel::onTagsChange,
                label = { Text(stringResource(R.string.entry_editor_tags)) },
                placeholder = { Text(stringResource(R.string.entry_editor_tags_hint)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun CategorySelector(
    state: EntryEditorUiState,
    onCategorySelected: (Long) -> Unit
) {
    val categories = state.categories.filter { !it.isArchived }
    LazyRow(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
        items(categories, key = { it.id }) { category ->
            FilterChip(
                selected = state.selectedCategoryId == category.id,
                onClick = { onCategorySelected(category.id) },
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
private fun ScoreRow(label: String, value: Int?, onChange: (Int?) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
        Text(text = label, style = MaterialTheme.typography.labelLarge)
        ScoreSelector(value = value, onChange = onChange)
    }
}
