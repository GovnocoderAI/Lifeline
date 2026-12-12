package com.lifeline.app.feature.entry

import androidx.lifecycle.SavedStateHandle
import com.lifeline.app.domain.model.ActivityEntry
import com.lifeline.app.domain.model.Category
import com.lifeline.app.domain.model.CategoryType
import com.lifeline.app.domain.usecase.GetEntryUseCase
import com.lifeline.app.domain.usecase.ObserveCategoriesUseCase
import com.lifeline.app.domain.usecase.SaveEntryUseCase
import com.lifeline.app.testutil.FakeActivityRepository
import com.lifeline.app.testutil.FakeCategoryRepository
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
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
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class EntryEditorViewModelTest {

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

    private fun viewModel(activity: FakeActivityRepository): EntryEditorViewModel {
        val categories = FakeCategoryRepository(listOf(category))
        return EntryEditorViewModel(
            savedStateHandle = SavedStateHandle(),
            observeCategories = ObserveCategoriesUseCase(categories),
            getEntry = GetEntryUseCase(activity),
            saveEntry = SaveEntryUseCase(activity)
        )
    }

    @Test
    fun defaultsToFirstCategory() = runTest(dispatcher) {
        val viewModel = viewModel(FakeActivityRepository())
        advanceUntilIdle()

        assertEquals(1L, viewModel.uiState.value.selectedCategoryId ?: -1L)
        assertNotNull(viewModel.uiState.value.details)
    }

    @Test
    fun savesValidEntry() = runTest(dispatcher) {
        val repository = FakeActivityRepository()
        val viewModel = viewModel(repository)
        advanceUntilIdle()

        val events = mutableListOf<EditorEvent>()
        val job = launch { viewModel.events.collect { events += it } }

        viewModel.onStartTimeChange(LocalTime.of(10, 0))
        viewModel.onEndTimeChange(LocalTime.of(11, 0))
        viewModel.save()
        advanceUntilIdle()

        assertTrue(events.contains(EditorEvent.Saved))
        assertEquals(1, repository.current.size)
        job.cancel()
    }

    @Test
    fun reportsOverlap() = runTest(dispatcher) {
        val today = LocalDate.now()
        val start = today.atTime(10, 0).atZone(ZoneId.systemDefault()).toInstant()
        val repository = FakeActivityRepository(
            listOf(
                ActivityEntry(
                    categoryId = 1L,
                    startTime = start,
                    endTime = start.plusSeconds(3_600)
                )
            )
        )
        val viewModel = viewModel(repository)
        advanceUntilIdle()

        val events = mutableListOf<EditorEvent>()
        val job = launch { viewModel.events.collect { events += it } }

        viewModel.onStartTimeChange(LocalTime.of(10, 0))
        viewModel.onEndTimeChange(LocalTime.of(11, 0))
        viewModel.save()
        advanceUntilIdle()

        assertTrue(events.contains(EditorEvent.Overlap))
        job.cancel()
    }

    @Test
    fun reportsInvalidTimeRange() = runTest(dispatcher) {
        val viewModel = viewModel(FakeActivityRepository())
        advanceUntilIdle()

        val events = mutableListOf<EditorEvent>()
        val job = launch { viewModel.events.collect { events += it } }

        viewModel.onStartTimeChange(LocalTime.of(11, 0))
        viewModel.onEndTimeChange(LocalTime.of(10, 0))
        viewModel.save()
        advanceUntilIdle()

        assertTrue(events.contains(EditorEvent.InvalidTime))
        job.cancel()
    }
}
