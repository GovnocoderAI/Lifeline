package com.lifeline.app.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.lifeline.app.R
import com.lifeline.app.core.designsystem.category.icon
import com.lifeline.app.core.designsystem.theme.Spacing
import com.lifeline.app.core.settings.LocalAppSettings
import com.lifeline.app.core.util.formatClock
import com.lifeline.app.core.util.formatDuration
import com.lifeline.app.domain.model.ActivityEntry
import com.lifeline.app.domain.model.Category
import java.time.Duration

/**
 * A single activity row. Shared by the Today timeline and the History day list.
 */
@Composable
fun ActivityEntryCard(
    entry: ActivityEntry,
    category: Category?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val color = category?.let { Color(it.color) } ?: MaterialTheme.colorScheme.primary
    val use24Hour = LocalAppSettings.current.use24HourFormat
    Card(onClick = onClick, modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(Spacing.md),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(color.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = category?.icon() ?: Icons.Filled.Star,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(Modifier.width(Spacing.md))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = category?.name.orEmpty(),
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.weight(1f)
                    )
                    entry.rating?.let { RatingStars(it) }
                }
                Text(
                    text = timeRangeLabel(entry, use24Hour),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (entry.note.isNotBlank()) {
                    Text(
                        text = entry.note,
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

/**
 * Wraps [ActivityEntryCard] with a swipe-to-delete gesture and a red delete background.
 */
@Composable
fun SwipeToDeleteEntry(
    entry: ActivityEntry,
    category: Category?,
    onClick: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            if (value != SwipeToDismissBoxValue.Settled) {
                onDelete()
                true
            } else {
                false
            }
        }
    )
    SwipeToDismissBox(
        state = dismissState,
        modifier = modifier,
        enableDismissFromStartToEnd = false,
        backgroundContent = { DeleteBackground() }
    ) {
        ActivityEntryCard(entry = entry, category = category, onClick = onClick)
    }
}

@Composable
private fun DeleteBackground() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(MaterialTheme.shapes.medium)
            .background(MaterialTheme.colorScheme.errorContainer)
            .padding(horizontal = Spacing.lg),
        contentAlignment = Alignment.CenterEnd
    ) {
        Icon(
            imageVector = Icons.Filled.Delete,
            contentDescription = stringResource(R.string.action_delete),
            tint = MaterialTheme.colorScheme.onErrorContainer
        )
    }
}

@Composable
private fun RatingStars(rating: Int) {
    Row {
        repeat(rating.coerceIn(0, 5)) {
            Icon(
                imageVector = Icons.Filled.Star,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(12.dp)
            )
        }
    }
}

private fun timeRangeLabel(entry: ActivityEntry, use24Hour: Boolean): String {
    val end = entry.endTime ?: return entry.startTime.formatClock(use24Hour = use24Hour)
    val minutes = Duration.between(entry.startTime, end).toMinutes().coerceAtLeast(0)
    val start = entry.startTime.formatClock(use24Hour = use24Hour)
    val endTime = end.formatClock(use24Hour = use24Hour)
    return "$start – $endTime · ${formatDuration(minutes)}"
}
