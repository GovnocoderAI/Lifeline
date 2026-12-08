package com.lifeline.app.feature.today

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.lifeline.app.R
import com.lifeline.app.core.designsystem.component.EmptyState

@Composable
fun TodayScreen(modifier: Modifier = Modifier) {
    EmptyState(
        icon = Icons.Filled.Home,
        title = stringResource(R.string.today_empty_title),
        message = stringResource(R.string.today_empty_message),
        modifier = modifier,
    )
}
