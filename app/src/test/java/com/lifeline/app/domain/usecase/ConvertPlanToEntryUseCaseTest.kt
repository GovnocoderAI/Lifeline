package com.lifeline.app.domain.usecase

import com.lifeline.app.domain.model.ActivityEntry
import com.lifeline.app.domain.model.PlanStatus
import com.lifeline.app.domain.model.PlannedItem
import com.lifeline.app.testutil.FakeActivityRepository
import com.lifeline.app.testutil.FakePlanRepository
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneOffset
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ConvertPlanToEntryUseCaseTest {

    private val zone = ZoneOffset.UTC
    private val now = LocalDateTime.of(2024, 3, 20, 12, 0).toInstant(zone)

    @Test
    fun convertsPlanAndMarksItDone() = runTest {
        val activityRepository = FakeActivityRepository()
        val planRepository = FakePlanRepository()
        val useCase = ConvertPlanToEntryUseCase(planRepository, SaveEntryUseCase(activityRepository))

        val id = planRepository.upsert(
            PlannedItem(
                title = "Read a chapter",
                categoryId = 1L,
                date = LocalDate.of(2024, 3, 20),
                startTime = LocalTime.of(10, 0),
                plannedDurationMinutes = 30
            )
        )
        val result = useCase(planRepository.getById(id)!!, now, zone)

        assertTrue(result is ConvertPlanResult.Success)
        assertEquals(1, activityRepository.current.size)
        assertEquals("Read a chapter", activityRepository.current.first().note)
        val saved = planRepository.getById(id)!!
        assertEquals(PlanStatus.DONE, saved.status)
        assertNotNull(saved.linkedEntryId)
    }

    @Test
    fun requiresCategory() = runTest {
        val activityRepository = FakeActivityRepository()
        val planRepository = FakePlanRepository()
        val useCase = ConvertPlanToEntryUseCase(planRepository, SaveEntryUseCase(activityRepository))

        val id = planRepository.upsert(
            PlannedItem(
                title = "No category",
                categoryId = null,
                date = LocalDate.of(2024, 3, 20),
                startTime = LocalTime.of(10, 0)
            )
        )

        assertEquals(ConvertPlanResult.NoCategory, useCase(planRepository.getById(id)!!, now, zone))
        assertEquals(0, activityRepository.current.size)
    }

    @Test
    fun rejectsOverlappingTime() = runTest {
        val date = LocalDate.of(2024, 3, 20)
        val start = date.atTime(10, 0).toInstant(zone)
        val activityRepository = FakeActivityRepository(
            listOf(
                ActivityEntry(
                    categoryId = 1L,
                    startTime = start,
                    endTime = start.plusSeconds(1_800)
                )
            )
        )
        val planRepository = FakePlanRepository()
        val useCase = ConvertPlanToEntryUseCase(planRepository, SaveEntryUseCase(activityRepository))

        val id = planRepository.upsert(
            PlannedItem(
                title = "Overlap",
                categoryId = 1L,
                date = date,
                startTime = LocalTime.of(10, 0),
                plannedDurationMinutes = 30
            )
        )

        assertEquals(ConvertPlanResult.Overlaps, useCase(planRepository.getById(id)!!, now, zone))
    }
}
