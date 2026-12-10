package com.lifeline.app.core.navigation

import kotlinx.serialization.Serializable

@Serializable
data object TodayRoute

@Serializable
data object HistoryRoute

@Serializable
data object StatsRoute

@Serializable
data object PlansRoute

@Serializable
data object SettingsRoute

@Serializable
data class EntryEditorRoute(val entryId: Long? = null)

@Serializable
data class GoalEditorRoute(val goalId: Long? = null)

@Serializable
data class PlanItemEditorRoute(val itemId: Long? = null, val date: String? = null)

@Serializable
data object CategoriesRoute

@Serializable
data class CategoryEditorRoute(val categoryId: Long? = null)

@Serializable
data class ReflectionRoute(val date: String? = null)
