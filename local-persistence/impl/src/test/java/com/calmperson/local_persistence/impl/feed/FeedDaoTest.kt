package com.calmperson.local_persistence.impl.feed


import androidx.paging.PagingSource
import androidx.room.Room
import androidx.room.RoomRawQuery
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.calmperson.local_persistence.impl.LocalPersistenceDatabase
import com.calmperson.local_persistence.impl.dao.FeedDao
import com.calmperson.local_persistence.impl.entity.FeedEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test


class FeedDaoTest {

    private lateinit var database: LocalPersistenceDatabase
    private lateinit var dao: FeedDao

    @Before
    fun setup() {
        database = Room.inMemoryDatabaseBuilder<LocalPersistenceDatabase>()
            .setDriver(BundledSQLiteDriver())
            .build()

        dao = database.feedDao()
    }

    @After
    fun tearDown() {
        database.close()
    }

    private fun feed(
        id: Long,
        title: String = "Title $id",
        author: String = "Author $id",
        description: String = "Description $id",
        savedAt: Long = id * 2000
    ) = FeedEntity(
        id = id,
        title = title,
        author = author,
        description = description,
        artworkUrl = "https://example.com/artwork/$id",
        savedAt = savedAt
    )

    @Test
    fun `insert adds feeds`() = runTest {
        val first = feed(1)
        val second = feed(2)

        dao.insert(first, second)

        val result = dao.getAll().first()

        assertEquals(2, result.size)
        assertEquals(setOf(1L, 2L), result.map { it.id }.toSet())
    }

    @Test
    fun `getAll emits feeds`() = runTest {
        dao.insert(
            feed(1),
            feed(2)
        )

        val result = dao.getAll().first()

        assertEquals(2, result.size)
        assertEquals("Title 1", result.first { it.id == 1L }.title)
    }

    @Test
    fun `getAll returns empty list when database is empty`() = runTest {
        val result = dao.getAll().first()

        assertTrue(result.isEmpty())
    }

    @Test
    fun `delete removes feed`() = runTest {
        val first = feed(1)
        val second = feed(2)

        dao.insert(first, second)
        dao.delete(first)

        val result = dao.getAll().first()

        assertEquals(listOf(2L), result.map { it.id })
    }

    @Test
    fun `deleteById removes feed`() = runTest {
        dao.insert(
            feed(1),
            feed(2)
        )

        dao.deleteById(1L)

        val result = dao.getAll().first()

        assertEquals(listOf(2L), result.map { it.id })
    }

    @Test
    fun `deleteById does nothing when feed does not exist`() = runTest {
        dao.insert(feed(1))

        dao.deleteById(999L)

        val result = dao.getAll().first()

        assertEquals(1, result.size)
        assertEquals(1L, result.first().id)
    }

    @Test
    fun `findById returns feed`() = runTest {
        dao.insert(feed(1))

        val result = dao.findById(1L).first()

        assertNotNull(result)
        assertEquals(1L, result?.id)
        assertEquals("Title 1", result?.title)
    }

    @Test
    fun `findById returns null for missing feed`() = runTest {
        val result = dao.findById(999L).first()

        assertNull(result)
    }

    @Test
    fun `findBy returns feeds matching title`() = runTest {
        dao.insert(
            feed(1, title = "Kotlin Podcast"),
            feed(2, title = "Android News"),
            feed(3, title = "Kotlin Development")
        )

        val result = dao.findBy("Kotlin")

        assertEquals(2, result.size)
        assertTrue(result.all {
            it.title.contains("Kotlin", ignoreCase = true)
        })
    }

    @Test
    fun `findBy returns feeds matching author`() = runTest {
        dao.insert(
            feed(1, author = "Kotlin Team"),
            feed(2, author = "Android Team"),
            feed(3, author = "Kotlin Developers")
        )

        val result = dao.findBy("Kotlin")

        assertEquals(2, result.size)
        assertTrue(result.all {
            it.author.contains("Kotlin", ignoreCase = true)
        })
    }

    @Test
    fun `findBy returns feeds matching description`() = runTest {
        dao.insert(
            feed(1, description = "Learn Kotlin programming"),
            feed(2, description = "Android development"),
            feed(3, description = "Advanced Kotlin concepts")
        )

        val result = dao.findBy("Kotlin")

        assertEquals(2, result.size)
        assertTrue(result.all {
            it.description.contains("Kotlin", ignoreCase = true)
        })
    }

    @Test
    fun `findBy ignores letter case`() = runTest {
        dao.insert(
            feed(1, title = "KOTLIN PODCAST"),
            feed(2, title = "kotlin development"),
            feed(3, title = "Android News")
        )

        val result = dao.findBy("kotlin")

        assertEquals(2, result.size)
    }

    @Test
    fun `findBy returns empty list when no feeds match`() = runTest {
        dao.insert(
            feed(1, title = "Kotlin Podcast"),
            feed(2, title = "Android News")
        )

        val result = dao.findBy("Flutter")

        assertTrue(result.isEmpty())
    }

    @Test
    fun `getEpisodes returns matching data`() = runTest {
        dao.insert(
            feed(1),
            feed(2),
            feed(3)
        )

        val query = RoomRawQuery(
            sql = "SELECT * FROM feedentity ORDER BY id"
        )

        val pagingSource = dao.getFeeds(query)

        val result = pagingSource.load(
            PagingSource.LoadParams.Refresh(
                key = null,
                loadSize = 10,
                placeholdersEnabled = false
            )
        )

        assertTrue(result is PagingSource.LoadResult.Page)

        val page = result as PagingSource.LoadResult.Page

        assertEquals(3, page.data.size)
    }
}

