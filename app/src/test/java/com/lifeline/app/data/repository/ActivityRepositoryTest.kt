package com.lifeline.app.data.repository

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.lifeline.app.data.local.db.LifelineDatabase
import com.lifeline.app.data.local.entity.CategoryEntity
import com.lifeline.app.domain.model.ActivityEntry
import com.lifeline.app.domain.model.CategoryType
import com.lifeline.app.domain.model.Exercise
import com.lifeline.app.domain.model.SleepDetails
import com.lifeline.app.domain.model.WorkoutDetails
import java.time.Instant
import java.time.LocalTime
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ActivityRepositoryTest {
    private companion object {
        const val SETTLE_MS = 50L
    }

    private lateinit var database: LifelineDatabase
    private lateinit var repository: ActivityRepositoryImpl
    private var categoryId: Long = 0L

    @Before
    fun setUp() =
        runBlocking {
            val context = ApplicationProvider.getApplicationContext<Context>()
            database =
                Room
                    .inMemoryDatabaseBuilder(context, LifelineDatabase::class.java)
                    .allowMainThreadQueries()
                    .build()
            repository = ActivityRepositoryImpl(database.activityDao())
            categoryId =
                database.categoryDao().upsert(
                    CategoryEntity(
                        name = "Workout",
                        icon = "fitness_center",
                        color = 0,
                        type = CategoryType.WORKOUT,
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
    fun workoutDetailsAndTagsRoundTripThroughJson() =
        runBlocking {
            val start = Instant.parse("2024-02-10T18:00:00Z")
            val entry =
                ActivityEntry(
                    categoryId = categoryId,
                    startTime = start,
                    endTime = start.plusSeconds(3600),
                    note = "Push day",
                    rating = 4,
                    energy = 3,
                    mood = 5,
                    tags = listOf("gym", "evening"),
                    details =
                    WorkoutDetails(
                        workoutType = "Strength",
                        exercises = listOf(Exercise(name = "Bench press", sets = 3, reps = 8, weightKg = 60.0)),
                        intensity = 4
                    )
                )

            val id = repository.insert(entry)
            val loaded = requireNotNull(repository.getById(id))

            assertEquals(entry.details, loaded.details)
            assertEquals(entry.tags, loaded.tags)
            assertEquals(entry.note, loaded.note)
            assertEquals(entry.rating, loaded.rating)
        }

    @Test
    fun sleepDetailsWithTimesRoundTrip() =
        runBlocking {
            val start = Instant.parse("2024-02-10T23:00:00Z")
            val entry =
                ActivityEntry(
                    categoryId = categoryId,
                    startTime = start,
                    endTime = start.plusSeconds(8 * 3600),
                    details =
                    SleepDetails(
                        quality = 5,
                        bedTime = LocalTime.of(23, 0),
                        wakeTime = LocalTime.of(7, 30)
                    )
                )

            val id = repository.insert(entry)
            val loaded = requireNotNull(repository.getById(id))

            assertEquals(entry.details, loaded.details)
        }
}
