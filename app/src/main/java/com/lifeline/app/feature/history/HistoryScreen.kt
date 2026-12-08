package com.lifeline.app.feature.history

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.lifeline.app.R
import com.lifeline.app.core.designsystem.component.EmptyState

@Composable
fun HistoryScreen(modifier: Modifier = Modifier) {
    EmptyState(
        icon = Icons.Filled.DateRange,
        title = stringResource(R.string.history_empty_title),
        message = stringResource(R.string.history_empty_message),
        modifier = modifier,
    )
}
