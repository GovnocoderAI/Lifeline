package com.lifeline.app.feature.plans

import androidx.lifecycle.SavedStateHandle
import com.lifeline.app.domain.model.Category
import com.lifeline.app.domain.model.CategoryType
import com.lifeline.app.domain.usecase.DeleteGoalUseCase
import com.lifeline.app.domain.usecase.GetGoalUseCase
import com.lifeline.app.domain.usecase.ObserveCategoriesUseCase
import com.lifeline.app.domain.usecase.SaveGoalUseCase
import com.lifeline.app.testutil.FakeCategoryRepository
import com.lifeline.app.testutil.FakeGoalRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class GoalEditorViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private val category = Category(
        id = 1L,
        name = "Study",
        icon = "menu_book",
        color = 0,
        type = CategoryType.STUDY,
        sortOrder = 0
    )

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun savesGoalForSelectedCategory() = runTest(dispatcher) {
        val categories = FakeCategoryRepository(listOf(category))
        val goals = FakeGoalRepository()
        val viewModel = GoalEditorViewModel(
            savedStateHandle = SavedStateHandle(),
            observeCategories = ObserveCategoriesUseCase(categories),
            getGoal = GetGoalUseCase(goals),
            saveGoal = SaveGoalUseCase(goals),
            deleteGoal = DeleteGoalUseCase(goals)
        )
        advanceUntilIdle()

        val events = mutableListOf<GoalEditorEvent>()
        val job = launch { viewModel.events.collect { events += it } }

        viewModel.onTargetChange("90")
        viewModel.save()
        advanceUntilIdle()

        assertTrue(events.contains(GoalEditorEvent.Saved))
        assertEquals(1, goals.current.size)
        assertEquals(90L, goals.current.first().target)
        job.cancel()
    }
}
