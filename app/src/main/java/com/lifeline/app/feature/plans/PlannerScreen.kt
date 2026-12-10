package com.lifeline.app.feature.plans

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.EventNote
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lifeline.app.R
import com.lifeline.app.core.designsystem.component.EmptyState
import com.lifeline.app.core.designsystem.theme.Spacing
import com.lifeline.app.core.util.formatDate
import com.lifeline.app.domain.model.PlanStatus
import com.lifeline.app.feature.plans.component.PlanItemCard
import java.time.LocalDate
import kotlinx.coroutines.flow.collectLatest

@Composable
fun PlannerScreen(
    onAddPlanItem: (LocalDate) -> Unit,
    onEditPlanItem: (Long) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: PlannerViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val convertedMessage = stringResource(R.string.plan_converted)
    val noCategoryMessage = stringResource(R.string.plan_convert_no_category)
    val overlapMessage = stringResource(R.string.plan_convert_overlap)
    val errorMessage = stringResource(R.string.entry_editor_error_save)

    LaunchedEffect(Unit) {
        viewModel.events.collectLatest { event ->
            val message = when (event) {
                PlannerEvent.Converted -> convertedMessage
                PlannerEvent.NoCategory -> noCategoryMessage
                PlannerEvent.Overlap -> overlapMessage
                PlannerEvent.Error -> errorMessage
            }
            snackbarHostState.showSnackbar(message)
        }
    }

    Scaffold(
        modifier = modifier,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { onAddPlanItem(state.selectedDate) },
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text(stringResource(R.string.planner_add)) }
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

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            DateNavigationHeader(
                date = state.selectedDate,
                onPrevious = viewModel::previousDay,
                onNext = viewModel::nextDay,
                onToday = viewModel::goToToday,
                modifier = Modifier.padding(horizontal = Spacing.md, vertical = Spacing.sm)
            )

            if (state.total > 0) {
                AdherenceCard(
                    done = state.doneCount,
                    total = state.total,
                    fraction = state.adherenceFraction,
                    modifier = Modifier.padding(horizontal = Spacing.md)
                )
            }

            if (state.items.isEmpty()) {
                EmptyState(
                    icon = Icons.Filled.EventNote,
                    title = stringResource(R.string.planner_empty_title),
                    message = stringResource(R.string.planner_empty_message),
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(
                        start = Spacing.md,
                        end = Spacing.md,
                        top = Spacing.sm,
                        bottom = 96.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(Spacing.sm)
                ) {
                    items(state.items, key = { it.item.id }) { ui ->
                        PlanItemCard(
                            ui = ui,
                            onClick = { onEditPlanItem(ui.item.id) },
                            onToggleDone = {
                                val next = if (ui.item.status == PlanStatus.DONE) {
                                    PlanStatus.PLANNED
                                } else {
                                    PlanStatus.DONE
                                }
                                viewModel.setStatus(ui.item, next)
                            },
                            onStatus = { status -> viewModel.setStatus(ui.item, status) },
                            onConvert = { viewModel.convert(ui.item) },
                            onDelete = { viewModel.delete(ui.item) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DateNavigationHeader(
    date: LocalDate,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onToday: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onPrevious) {
                Icon(
                    imageVector = Icons.Filled.ChevronLeft,
                    contentDescription = stringResource(R.string.planner_previous_day)
                )
            }
            Text(
                text = date.formatDate(),
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = onNext) {
                Icon(
                    imageVector = Icons.Filled.ChevronRight,
                    contentDescription = stringResource(R.string.planner_next_day)
                )
            }
        }
        if (date != LocalDate.now()) {
            TextButton(onClick = onToday) {
                Text(stringResource(R.string.planner_today))
            }
        }
    }
}

@Composable
private fun AdherenceCard(
    done: Int,
    total: Int,
    fraction: Float,
    modifier: Modifier = Modifier
) {
    Card(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(Spacing.md),
            verticalArrangement = Arrangement.spacedBy(Spacing.sm)
        ) {
            Text(
                text = stringResource(R.string.planner_adherence, done, total),
                style = MaterialTheme.typography.labelLarge
            )
            LinearProgressIndicator(
                progress = { fraction },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
