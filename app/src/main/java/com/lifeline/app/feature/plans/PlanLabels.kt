package com.lifeline.app.feature.plans

import androidx.annotation.StringRes
import com.lifeline.app.R
import com.lifeline.app.core.util.formatDuration
import com.lifeline.app.domain.model.GoalMetric
import com.lifeline.app.domain.model.GoalPeriod
import com.lifeline.app.domain.model.PlanStatus
import com.lifeline.app.domain.model.RecurrenceRule

@StringRes
fun GoalMetric.labelRes(): Int = when (this) {
    GoalMetric.DURATION -> R.string.goal_metric_duration
    GoalMetric.COUNT -> R.string.goal_metric_count
    GoalMetric.SESSIONS -> R.string.goal_metric_sessions
}

@StringRes
fun GoalPeriod.labelRes(): Int = when (this) {
    GoalPeriod.DAILY -> R.string.goal_period_daily
    GoalPeriod.WEEKLY -> R.string.goal_period_weekly
    GoalPeriod.MONTHLY -> R.string.goal_period_monthly
}

@StringRes
fun RecurrenceRule.labelRes(): Int = when (this) {
    RecurrenceRule.NONE -> R.string.recurrence_none
    RecurrenceRule.DAILY -> R.string.recurrence_daily
    RecurrenceRule.WEEKDAYS -> R.string.recurrence_weekdays
    RecurrenceRule.WEEKLY -> R.string.recurrence_weekly
}

@StringRes
fun PlanStatus.labelRes(): Int = when (this) {
    PlanStatus.PLANNED -> R.string.plan_status_planned
    PlanStatus.DONE -> R.string.plan_status_done
    PlanStatus.SKIPPED -> R.string.plan_status_skipped
    PlanStatus.PARTIAL -> R.string.plan_status_partial
}

fun formatGoalValue(metric: GoalMetric, value: Long): String =
    if (metric == GoalMetric.DURATION) formatDuration(value) else value.toString()
