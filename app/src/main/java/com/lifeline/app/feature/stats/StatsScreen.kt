package com.lifeline.app.feature.stats

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lifeline.app.R
import com.lifeline.app.core.designsystem.component.EmptyState
import com.lifeline.app.core.designsystem.theme.Spacing
import com.lifeline.app.core.util.formatDuration
import com.lifeline.app.feature.stats.component.CategoryDonut
import com.lifeline.app.feature.stats.component.RatingLineChart
import com.lifeline.app.feature.stats.component.StatCard
import com.lifeline.app.feature.stats.component.TimeBarChart
import java.util.Locale

@Composable
fun StatsScreen(
    modifier: Modifier = Modifier,
    viewModel: StatsViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    if (state.isLoading) {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    Column(modifier = modifier.fillMaxSize()) {
        PeriodSelector(
            selected = state.period,
            onSelect = viewModel::selectPeriod,
            modifier = Modifier.padding(horizontal = Spacing.md, vertical = Spacing.sm)
        )

        if (!state.hasData) {
            EmptyState(
                icon = Icons.Filled.BarChart,
                title = stringResource(R.string.stats_empty_title),
                message = stringResource(R.string.stats_empty_message),
                modifier = Modifier.weight(1f)
            )
            return@Column
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = Spacing.md, vertical = Spacing.sm),
            verticalArrangement = Arrangement.spacedBy(Spacing.md)
        ) {
            item { SummaryRow(state) }
            item {
                ChartCard(title = stringResource(R.string.stats_tracked_time)) {
                    TimeBarChart(
                        buckets = state.buckets,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp)
                    )
                }
            }
            item {
                ChartCard(title = stringResource(R.string.stats_distribution)) {
                    CategoryDonut(slices = state.slices, modifier = Modifier.fillMaxWidth())
                }
            }
            item { RatingCard(state) }
            item { MetricsGrid(state) }
            item { InsightsCard(state) }
        }
    }
}

@Composable
private fun PeriodSelector(
    selected: StatsPeriod,
    onSelect: (StatsPeriod) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
    ) {
        StatsPeriod.entries.forEach { period ->
            FilterChip(
                selected = selected == period,
                onClick = { onSelect(period) },
                label = { Text(stringResource(period.labelRes())) }
            )
        }
    }
}

@Composable
private fun SummaryRow(state: StatsUiState) {
    val dash = stringResource(R.string.stats_value_dash)
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
    ) {
        StatCard(
            label = stringResource(R.string.stats_total_time),
            value = formatDuration(state.totalMinutes),
            modifier = Modifier.weight(1f)
        )
        StatCard(
            label = stringResource(R.string.stats_entries),
            value = state.entryCount.toString(),
            modifier = Modifier.weight(1f)
        )
        StatCard(
            label = stringResource(R.string.stats_avg_rating),
            value = state.averageRating?.let { String.format(Locale.getDefault(), "%.1f", it) } ?: dash,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun ChartCard(title: String, content: @Composable () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(Spacing.md),
            verticalArrangement = Arrangement.spacedBy(Spacing.sm)
        ) {
            Text(text = title, style = MaterialTheme.typography.titleMedium)
            content()
        }
    }
}

@Composable
private fun RatingCard(state: StatsUiState) {
    ChartCard(title = stringResource(R.string.stats_rating_trend)) {
        if (state.buckets.any { it.averageRating != null }) {
            RatingLineChart(
                buckets = state.buckets,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
            )
        } else {
            Text(
                text = stringResource(R.string.stats_no_ratings),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun MetricsGrid(state: StatsUiState) {
    val dash = stringResource(R.string.stats_value_dash)
    val metrics = listOf(
        stringResource(R.string.stats_avg_sleep) to
            (state.averageSleepMinutes?.let { formatDuration(it) } ?: dash),
        stringResource(R.string.stats_workouts_per_week) to
            String.format(Locale.getDefault(), "%.1f", state.workoutsPerWeek),
        stringResource(R.string.stats_study_time) to formatDuration(state.studyMinutes),
        stringResource(R.string.stats_current_streak) to
            stringResource(R.string.stats_streak_value, state.currentStreak),
        stringResource(R.string.stats_best_streak) to
            stringResource(R.string.stats_streak_value, state.bestStreak),
        stringResource(R.string.stats_goals) to
            stringResource(R.string.stats_goals_value, state.goalsMet, state.goalsTotal)
    )

    Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
        metrics.chunked(2).forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
            ) {
                row.forEach { (label, value) ->
                    StatCard(label = label, value = value, modifier = Modifier.weight(1f))
                }
                if (row.size == 1) {
                    Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun InsightsCard(state: StatsUiState) {
    val comparisonText = when {
        state.comparisonMinutes > 0 ->
            stringResource(R.string.stats_comparison_more, formatDuration(state.comparisonMinutes))

        state.comparisonMinutes < 0 ->
            stringResource(R.string.stats_comparison_less, formatDuration(-state.comparisonMinutes))

        else -> stringResource(R.string.stats_comparison_same)
    }

    val bestLabel = state.bestBucketLabel
    val bestText = if (bestLabel != null) {
        val duration = formatDuration(state.bestBucketMinutes)
        if (state.period == StatsPeriod.YEAR) {
            stringResource(R.string.stats_best_month, bestLabel, duration)
        } else {
            stringResource(R.string.stats_best_day, bestLabel, duration)
        }
    } else {
        null
    }

    val topName = state.topCategoryName
    val topText = if (topName != null) {
        stringResource(
            R.string.stats_top_category,
            topName,
            formatDuration(state.topCategoryMinutes)
        )
    } else {
        null
    }

    val insights = listOfNotNull(comparisonText, bestText, topText)

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(Spacing.md),
            verticalArrangement = Arrangement.spacedBy(Spacing.xs)
        ) {
            Text(
                text = stringResource(R.string.stats_insights),
                style = MaterialTheme.typography.titleMedium
            )
            insights.forEach { insight ->
                Text(
                    text = "• $insight",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

private fun StatsPeriod.labelRes(): Int = when (this) {
    StatsPeriod.WEEK -> R.string.stats_period_week
    StatsPeriod.MONTH -> R.string.stats_period_month
    StatsPeriod.YEAR -> R.string.stats_period_year
}
