package com.lifeline.app.feature.plans.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextDecoration
import com.lifeline.app.R
import com.lifeline.app.core.designsystem.theme.Spacing
import com.lifeline.app.core.settings.LocalAppSettings
import com.lifeline.app.core.util.formatClock
import com.lifeline.app.core.util.formatDuration
import com.lifeline.app.domain.model.PlanStatus
import com.lifeline.app.feature.plans.PlanItemUi
import com.lifeline.app.feature.plans.labelRes

@Composable
fun PlanItemCard(
    ui: PlanItemUi,
    onClick: () -> Unit,
    onToggleDone: () -> Unit,
    onStatus: (PlanStatus) -> Unit,
    onConvert: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val item = ui.item
    val status = item.status
    val color = ui.category?.let { Color(it.color) } ?: MaterialTheme.colorScheme.primary
    val use24Hour = LocalAppSettings.current.use24HourFormat
    var menuExpanded by remember { mutableStateOf(false) }

    Card(onClick = onClick, modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(
                start = Spacing.xs,
                end = Spacing.xs,
                top = Spacing.sm,
                bottom = Spacing.sm
            ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onToggleDone) {
                Icon(
                    imageVector = statusIcon(status),
                    contentDescription = stringResource(status.labelRes()),
                    tint = when (status) {
                        PlanStatus.DONE -> MaterialTheme.colorScheme.primary
                        PlanStatus.SKIPPED -> MaterialTheme.colorScheme.onSurfaceVariant
                        else -> color
                    }
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleMedium,
                    textDecoration = if (status == PlanStatus.DONE) {
                        TextDecoration.LineThrough
                    } else {
                        TextDecoration.None
                    }
                )
                val meta = metaText(ui, use24Hour)
                if (meta.isNotBlank()) {
                    Text(
                        text = meta,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (item.checklist.isNotEmpty()) {
                    val done = item.checklist.count { it.isDone }
                    Text(
                        text = stringResource(
                            R.string.planner_checklist_progress,
                            done,
                            item.checklist.size
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Box {
                IconButton(onClick = { menuExpanded = true }) {
                    Icon(
                        imageVector = Icons.Filled.MoreVert,
                        contentDescription = stringResource(R.string.action_more)
                    )
                }
                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false }
                ) {
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.plan_mark_done)) },
                        enabled = status != PlanStatus.DONE,
                        onClick = {
                            menuExpanded = false
                            onStatus(PlanStatus.DONE)
                        }
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.plan_mark_planned)) },
                        enabled = status != PlanStatus.PLANNED,
                        onClick = {
                            menuExpanded = false
                            onStatus(PlanStatus.PLANNED)
                        }
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.plan_skip)) },
                        enabled = status != PlanStatus.SKIPPED,
                        onClick = {
                            menuExpanded = false
                            onStatus(PlanStatus.SKIPPED)
                        }
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.plan_convert)) },
                        enabled = item.categoryId != null && status != PlanStatus.DONE,
                        onClick = {
                            menuExpanded = false
                            onConvert()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.action_delete)) },
                        onClick = {
                            menuExpanded = false
                            onDelete()
                        }
                    )
                }
            }
        }
    }
}

private fun statusIcon(status: PlanStatus): ImageVector = when (status) {
    PlanStatus.DONE -> Icons.Filled.CheckCircle
    PlanStatus.SKIPPED -> Icons.Filled.Cancel
    PlanStatus.PLANNED, PlanStatus.PARTIAL -> Icons.Filled.RadioButtonUnchecked
}

private fun metaText(ui: PlanItemUi, use24Hour: Boolean): String {
    val parts = buildList {
        ui.item.startTime?.let { add(it.formatClock(use24Hour)) }
        ui.item.plannedDurationMinutes?.let { add(formatDuration(it.toLong())) }
        ui.category?.let { add(it.name) }
    }
    return parts.joinToString(" · ")
}
