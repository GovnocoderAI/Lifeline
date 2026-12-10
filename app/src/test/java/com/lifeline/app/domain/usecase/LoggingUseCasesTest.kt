package com.lifeline.app.domain.usecase

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.lifeline.app.data.local.db.LifelineDatabase
import com.lifeline.app.data.local.entity.CategoryEntity
import com.lifeline.app.data.repository.ActivityRepositoryImpl
import com.lifeline.app.domain.model.ActivityEntry
import com.lifeline.app.domain.model.CategoryType
import java.time.Instant
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class LoggingUseCasesTest {

    private companion object {
        const val SETTLE_MS = 50L
    }

    private lateinit var database: LifelineDatabase
    private lateinit var repository: ActivityRepositoryImpl
    private lateinit var startActivity: StartActivityUseCase
    private lateinit var stopActivity: StopActivityUseCase
    private lateinit var saveEntry: SaveEntryUseCase
    private var categoryId: Long = 0L

    @Before
    fun setUp() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, LifelineDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = ActivityRepositoryImpl(database.activityDao())
        startActivity = StartActivityUseCase(repository)
        stopActivity = StopActivityUseCase(repository)
        saveEntry = SaveEntryUseCase(repository)
        categoryId = database.categoryDao().upsert(
            CategoryEntity(
                name = "Study",
                icon = "menu_book",
                color = 0,
                type = CategoryType.STUDY,
                createdAt = Instant.ofEpochMilli(0)
            )
        )
    }

    @After
    fun tearDown() {
        Thread.sleep(SETTLE_MS)
        database.close()
    }

    @Test
    fun startingAnotherActivityStopsThePreviousOne() = runBlocking {
        val first = Instant.parse("2024-03-01T09:00:00Z")
        val second = first.plusSeconds(1_800)

        val firstId = startActivity(categoryId, first)
        val secondId = startActivity(categoryId, second)

        assertEquals(second, repository.getById(firstId)?.endTime)
        assertEquals(secondId, repository.observeRunning().first()?.id)
    }

    @Test
    fun stopActivityClosesTheRunningEntry() = runBlocking {
        val start = Instant.parse("2024-03-01T09:00:00Z")
        val id = startActivity(categoryId, start)

        val end = start.plusSeconds(600)
        stopActivity(end)

        assertEquals(end, repository.getById(id)?.endTime)
        assertNull(repository.observeRunning().first())
    }

    @Test
    fun saveRejectsInvalidTimeRange() = runBlocking {
        val start = Instant.parse("2024-03-01T10:00:00Z")
        val result = saveEntry(
            ActivityEntry(
                categoryId = categoryId,
                startTime = start,
                endTime = start.minusSeconds(60)
            )
        )
        assertEquals(SaveEntryResult.InvalidTimeRange, result)
    }

    @Test
    fun saveRejectsOverlappingEntry() = runBlocking {
        val base = Instant.parse("2024-03-01T10:00:00Z")
        repository.insert(
            ActivityEntry(
                categoryId = categoryId,
                startTime = base,
                endTime = base.plusSeconds(3_600)
            )
        )
        val result = saveEntry(
            ActivityEntry(
                categoryId = categoryId,
                startTime = base.plusSeconds(1_800),
                endTime = base.plusSeconds(5_400)
            )
        )
        assertEquals(SaveEntryResult.Overlaps, result)
    }

    @Test
    fun savePersistsValidEntry() = runBlocking {
        val base = Instant.parse("2024-03-01T10:00:00Z")
        val result = saveEntry(
            ActivityEntry(
                categoryId = categoryId,
                startTime = base,
                endTime = base.plusSeconds(600),
                note = "Focus session"
            )
        )
        assertTrue(result is SaveEntryResult.Success)
        val id = (result as SaveEntryResult.Success).id
        assertEquals("Focus session", repository.getById(id)?.note)
    }
}
