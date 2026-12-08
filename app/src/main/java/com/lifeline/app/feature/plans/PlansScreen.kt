package com.lifeline.app.feature.plans

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.lifeline.app.R
import com.lifeline.app.core.designsystem.component.EmptyState

@Composable
fun PlansScreen(modifier: Modifier = Modifier) {
    EmptyState(
        icon = Icons.AutoMirrored.Filled.List,
        title = stringResource(R.string.plans_empty_title),
        message = stringResource(R.string.plans_empty_message),
        modifier = modifier,
    )
}
