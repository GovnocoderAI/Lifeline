package com.lifeline.app.feature.reflection

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lifeline.app.R
import com.lifeline.app.core.designsystem.component.ScoreSelector
import com.lifeline.app.core.designsystem.theme.Spacing
import com.lifeline.app.core.util.formatDate
import kotlinx.coroutines.flow.collectLatest

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReflectionScreen(
    onDone: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ReflectionViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val savedMessage = stringResource(R.string.reflection_saved)
    val saveFailedMessage = stringResource(R.string.entry_editor_error_save)

    LaunchedEffect(Unit) {
        viewModel.events.collectLatest { event ->
            when (event) {
                ReflectionEvent.Saved -> snackbarHostState.showSnackbar(savedMessage)
                ReflectionEvent.SaveFailed -> snackbarHostState.showSnackbar(saveFailedMessage)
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
                title = { Text(stringResource(R.string.reflection_title)) },
                navigationIcon = {
                    IconButton(onClick = onDone) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.action_back)
                        )
                    }
                },
                actions = {
                    TextButton(onClick = viewModel::save, enabled = !state.isLoading) {
                        Text(stringResource(R.string.action_save))
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(Spacing.md),
            verticalArrangement = Arrangement.spacedBy(Spacing.md)
        ) {
            Text(
                text = state.date.formatDate(),
                style = MaterialTheme.typography.titleMedium
            )
            OutlinedTextField(
                value = state.wentWell,
                onValueChange = viewModel::onWentWellChange,
                label = { Text(stringResource(R.string.reflection_went_well)) },
                placeholder = { Text(stringResource(R.string.reflection_went_well_hint)) },
                minLines = 4,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = state.toImprove,
                onValueChange = viewModel::onToImproveChange,
                label = { Text(stringResource(R.string.reflection_to_improve)) },
                placeholder = { Text(stringResource(R.string.reflection_to_improve_hint)) },
                minLines = 4,
                modifier = Modifier.fillMaxWidth()
            )
            Text(
                text = stringResource(R.string.reflection_day_score),
                style = MaterialTheme.typography.labelLarge
            )
            ScoreSelector(value = state.dayScore, onChange = viewModel::onDayScoreChange)
        }
    }
}
