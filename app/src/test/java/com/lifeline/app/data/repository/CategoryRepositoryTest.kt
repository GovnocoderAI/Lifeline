package com.lifeline.app.data.repository

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.lifeline.app.data.local.db.LifelineDatabase
import com.lifeline.app.data.seed.CategorySeeder
import com.lifeline.app.domain.model.CategoryType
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
class CategoryRepositoryTest {
    private companion object {
        const val SETTLE_MS = 50L
    }

    private lateinit var database: LifelineDatabase
    private lateinit var repository: CategoryRepositoryImpl
    private lateinit var seeder: CategorySeeder

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database =
            Room
                .inMemoryDatabaseBuilder(context, LifelineDatabase::class.java)
                .allowMainThreadQueries()
                .build()
        repository = CategoryRepositoryImpl(database.categoryDao())
        seeder = CategorySeeder(context, repository)
    }

    @After
    fun tearDown() {
        Thread.sleep(SETTLE_MS)
        database.close()
    }

    @Test
    fun seedsDefaultsOnlyOnce() =
        runBlocking {
            seeder.seedDefaultsIfEmpty()

            val seeded = repository.observeAll().first()
            assertEquals(4, seeded.size)
            assertEquals(
                setOf(CategoryType.SLEEP, CategoryType.FOOD, CategoryType.WORKOUT, CategoryType.STUDY),
                seeded.map { it.type }.toSet()
            )

            seeder.seedDefaultsIfEmpty()

            assertEquals(4, repository.observeAll().first().size)
        }

    @Test
    fun archivedCategoriesAreExcludedFromActive() =
        runBlocking {
            seeder.seedDefaultsIfEmpty()
            val sleep = repository.observeAll().first().first { it.type == CategoryType.SLEEP }

            repository.setArchived(sleep.id, true)

            assertEquals(3, repository.observeActive().first().size)
            assertEquals(4, repository.observeAll().first().size)
        }
}
