package com.lifeline.app.feature.stats

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.lifeline.app.R
import com.lifeline.app.core.designsystem.component.EmptyState

@Composable
fun StatsScreen(modifier: Modifier = Modifier) {
    EmptyState(
        icon = Icons.Filled.Star,
        title = stringResource(R.string.stats_empty_title),
        message = stringResource(R.string.stats_empty_message),
        modifier = modifier,
    )
}
