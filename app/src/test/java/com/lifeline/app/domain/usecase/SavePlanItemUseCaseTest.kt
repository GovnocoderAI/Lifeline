package com.lifeline.app.domain.usecase

import com.lifeline.app.domain.model.PlannedItem
import com.lifeline.app.domain.model.RecurrenceRule
import com.lifeline.app.testutil.FakePlanRepository
import java.time.LocalDate
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class SavePlanItemUseCaseTest {

    @Test
    fun expandsDailyRecurrenceIntoOccurrences() = runTest {
        val repository = FakePlanRepository()
        val useCase = SavePlanItemUseCase(repository)

        val ids = useCase(
            PlannedItem(
                title = "Walk",
                date = LocalDate.of(2024, 3, 1),
                recurrence = RecurrenceRule.DAILY
            )
        )

        assertEquals(31, ids.size)
        assertEquals(31, repository.current.size)
    }

    @Test
    fun nonRecurringPlanStaysSingle() = runTest {
        val repository = FakePlanRepository()
        val useCase = SavePlanItemUseCase(repository)

        val ids = useCase(PlannedItem(title = "Read", date = LocalDate.of(2024, 3, 1)))

        assertEquals(1, ids.size)
        assertEquals(1, repository.current.size)
    }

    @Test
    fun editingExistingOccurrenceOnlyTouchesThatRow() = runTest {
        val repository = FakePlanRepository()
        val useCase = SavePlanItemUseCase(repository)

        val ids = useCase(
            PlannedItem(
                id = 7L,
                title = "Edit",
                date = LocalDate.of(2024, 3, 1),
                recurrence = RecurrenceRule.DAILY
            )
        )

        assertEquals(listOf(7L), ids)
        assertEquals(1, repository.current.size)
    }
}
