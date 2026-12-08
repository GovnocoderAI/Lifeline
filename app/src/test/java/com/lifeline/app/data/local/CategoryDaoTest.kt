package com.lifeline.app.data.local

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.lifeline.app.data.local.dao.CategoryDao
import com.lifeline.app.data.local.db.LifelineDatabase
import com.lifeline.app.data.local.entity.CategoryEntity
import com.lifeline.app.domain.model.CategoryType
import java.time.Instant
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
class CategoryDaoTest {
    private companion object {
        const val SETTLE_MS = 50L
    }

    private lateinit var database: LifelineDatabase
    private lateinit var dao: CategoryDao

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database =
            Room
                .inMemoryDatabaseBuilder(context, LifelineDatabase::class.java)
                .allowMainThreadQueries()
                .build()
        dao = database.categoryDao()
    }

    @After
    fun tearDown() {
        Thread.sleep(SETTLE_MS)
        database.close()
    }

    private fun category(
        name: String,
        type: CategoryType,
        sortOrder: Int
    ) = CategoryEntity(
        name = name,
        icon = "icon",
        color = 0,
        type = type,
        sortOrder = sortOrder,
        createdAt = Instant.ofEpochMilli(0)
    )

    @Test
    fun insertAndObserveAllSortedBySortOrder() =
        runBlocking {
            dao.upsert(category("Sleep", CategoryType.SLEEP, 0))
            dao.upsert(category("Study", CategoryType.STUDY, 1))

            val all = dao.observeAll().first()

            assertEquals(2, all.size)
            assertEquals("Sleep", all[0].name)
            assertEquals("Study", all[1].name)
        }

    @Test
    fun archivedCategoriesAreHiddenFromActive() =
        runBlocking {
            val id = dao.upsert(category("Food", CategoryType.FOOD, 0))
            dao.setArchived(id, true)

            assertEquals(0, dao.observeActive().first().size)
            assertEquals(1, dao.observeAll().first().size)
        }

    @Test
    fun reorderUpdatesSortOrder() =
        runBlocking {
            val first = dao.upsert(category("A", CategoryType.CUSTOM, 0))
            val second = dao.upsert(category("B", CategoryType.CUSTOM, 1))

            dao.updateSortOrder(second, 0)
            dao.updateSortOrder(first, 1)

            val all = dao.observeAll().first()
            assertEquals("B", all[0].name)
            assertEquals("A", all[1].name)
        }
}
