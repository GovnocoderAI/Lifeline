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
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneOffset
import kotlinx.coroutines.flow.first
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
class ObserveMonthEntriesUseCaseTest {

    private companion object {
        const val SETTLE_MS = 50L
    }

    private lateinit var database: LifelineDatabase
    private lateinit var repository: ActivityRepositoryImpl
    private lateinit var observeMonthEntries: ObserveMonthEntriesUseCase
    private var categoryId: Long = 0L

    @Before
    fun setUp() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, LifelineDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = ActivityRepositoryImpl(database.activityDao())
        observeMonthEntries = ObserveMonthEntriesUseCase(repository)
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

    private fun entryAt(date: LocalDate): ActivityEntry {
        val start = date.atTime(9, 0).toInstant(ZoneOffset.UTC)
        return ActivityEntry(
            categoryId = categoryId,
            startTime = start,
            endTime = start.plusSeconds(3_600)
        )
    }

    @Test
    fun returnsOnlyEntriesOfTheRequestedMonth() = runBlocking {
        repository.insert(entryAt(LocalDate.of(2024, 2, 29)))
        repository.insert(entryAt(LocalDate.of(2024, 3, 5)))
        repository.insert(entryAt(LocalDate.of(2024, 3, 20)))

        val march = observeMonthEntries(YearMonth.of(2024, 3), ZoneOffset.UTC).first()

        assertEquals(2, march.size)
    }
}
