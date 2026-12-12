package com.lifeline.app.feature.reflection

import androidx.lifecycle.SavedStateHandle
import com.lifeline.app.domain.usecase.GetReflectionUseCase
import com.lifeline.app.domain.usecase.SaveReflectionUseCase
import com.lifeline.app.testutil.FakeReflectionRepository
import java.time.LocalDate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ReflectionViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private val date = LocalDate.of(2024, 3, 20)

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun savesReflectionForDate() = runTest(dispatcher) {
        val repository = FakeReflectionRepository()
        val viewModel = ReflectionViewModel(
            savedStateHandle = SavedStateHandle(mapOf("date" to date.toString())),
            getReflection = GetReflectionUseCase(repository),
            saveReflection = SaveReflectionUseCase(repository)
        )
        advanceUntilIdle()

        viewModel.onWentWellChange("Great focus")
        viewModel.onDayScoreChange(5)
        viewModel.save()
        advanceUntilIdle()

        val saved = repository.getForDate(date)
        assertEquals("Great focus", saved?.wentWell)
        assertEquals(5, saved?.dayScore)
    }
}
