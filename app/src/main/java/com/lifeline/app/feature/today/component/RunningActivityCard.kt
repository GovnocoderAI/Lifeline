package com.lifeline.app.feature.today.component

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import com.lifeline.app.R
import com.lifeline.app.core.designsystem.category.icon
import com.lifeline.app.core.designsystem.theme.Spacing
import com.lifeline.app.core.util.formatElapsedClock
import com.lifeline.app.domain.model.ActivityEntry
import com.lifeline.app.domain.model.Category
import java.time.Duration
import java.time.Instant
import kotlinx.coroutines.delay

@Composable
fun RunningActivityCard(
    running: ActivityEntry?,
    category: Category?,
    onStop: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (running == null) {
        OutlinedCard(modifier = modifier.fillMaxWidth().animateContentSize()) {
            Row(
                modifier = Modifier.padding(Spacing.md),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Filled.Timer,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(32.dp)
                )
                Spacer(Modifier.width(Spacing.md))
                Column {
                    Text(
                        text = stringResource(R.string.today_no_active_title),
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = stringResource(R.string.today_no_active_message),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        return
    }

    val color = category?.let { Color(it.color) } ?: MaterialTheme.colorScheme.primary
    Card(
        modifier = modifier.fillMaxWidth().animateContentSize(),
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.12f))
    ) {
        Column(
            modifier = Modifier.padding(Spacing.md),
            verticalArrangement = Arrangement.spacedBy(Spacing.md)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(color.copy(alpha = 0.22f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = category?.icon() ?: Icons.Filled.Timer,
                        contentDescription = null,
                        tint = color
                    )
                }
                Spacer(Modifier.width(Spacing.md))
                Column {
                    Text(
                        text = stringResource(R.string.today_running_title),
                        style = MaterialTheme.typography.labelLarge,
                        color = color
                    )
                    Text(
                        text = category?.name.orEmpty(),
                        style = MaterialTheme.typography.titleLarge
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                LiveElapsed(
                    startTime = running.startTime,
                    modifier = Modifier.weight(1f)
                )
                FilledTonalButton(onClick = onStop) {
                    Icon(
                        imageVector = Icons.Filled.Stop,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(Spacing.xs))
                    Text(stringResource(R.string.today_stop))
                }
            }
        }
    }
}

@Composable
fun LiveElapsed(
    startTime: Instant,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.headlineMedium
) {
    var now by remember(startTime) { mutableStateOf(Instant.now()) }
    LaunchedEffect(startTime) {
        while (true) {
            now = Instant.now()
            delay(1_000L)
        }
    }
    Text(
        text = formatElapsedClock(Duration.between(startTime, now).seconds),
        style = style,
        modifier = modifier
    )
}
