package com.lifeline.app.data.local

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.lifeline.app.data.local.dao.ActivityDao
import com.lifeline.app.data.local.db.LifelineDatabase
import com.lifeline.app.data.local.entity.ActivityEntryEntity
import com.lifeline.app.data.local.entity.CategoryEntity
import com.lifeline.app.domain.model.CategoryType
import java.time.Instant
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ActivityDaoTest {
    private companion object {
        const val SETTLE_MS = 50L
    }

    private lateinit var database: LifelineDatabase
    private lateinit var dao: ActivityDao

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database =
            Room
                .inMemoryDatabaseBuilder(context, LifelineDatabase::class.java)
                .allowMainThreadQueries()
                .build()
        dao = database.activityDao()
    }

    @After
    fun tearDown() {
        Thread.sleep(SETTLE_MS)
        database.close()
    }

    private suspend fun insertCategory(): Long =
        database.categoryDao().upsert(
            CategoryEntity(
                name = "Workout",
                icon = "fitness_center",
                color = 0,
                type = CategoryType.WORKOUT,
                createdAt = Instant.ofEpochMilli(0)
            )
        )

    private fun entry(
        categoryId: Long,
        start: Instant,
        end: Instant?
    ) = ActivityEntryEntity(
        categoryId = categoryId,
        startTime = start,
        endTime = end
    )

    @Test
    fun observeBetweenFiltersByStartTime() =
        runBlocking {
            val categoryId = insertCategory()
            val base = Instant.parse("2024-01-01T10:00:00Z")
            dao.insert(entry(categoryId, base, base.plusSeconds(3600)))
            dao.insert(entry(categoryId, base.plusSeconds(7200), base.plusSeconds(10800)))

            val withinWindow =
                dao
                    .observeBetween(base.minusSeconds(1), base.plusSeconds(4000))
                    .first()

            assertEquals(1, withinWindow.size)
            assertEquals(2, dao.observeAll().first().size)
        }

    @Test
    fun runningEntryIsExposedUntilStopped() =
        runBlocking {
            val categoryId = insertCategory()
            val id = dao.insert(entry(categoryId, Instant.ofEpochMilli(0), null))

            assertEquals(id, dao.observeRunning().first()?.id)

            dao.setEndTime(id, Instant.ofEpochSecond(60))

            assertNull(dao.observeRunning().first())
        }
}
