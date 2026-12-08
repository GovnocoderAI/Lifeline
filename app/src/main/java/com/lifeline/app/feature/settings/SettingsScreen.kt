package com.lifeline.app.feature.settings

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.lifeline.app.R
import com.lifeline.app.core.designsystem.component.EmptyState

@Composable
fun SettingsScreen(modifier: Modifier = Modifier) {
    EmptyState(
        icon = Icons.Filled.Settings,
        title = stringResource(R.string.settings_empty_title),
        message = stringResource(R.string.settings_empty_message),
        modifier = modifier,
    )
}
