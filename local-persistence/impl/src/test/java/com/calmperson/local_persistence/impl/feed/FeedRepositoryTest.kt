package com.calmperson.local_persistence.impl.feed


import androidx.paging.testing.asSnapshot
import androidx.room.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.calmperson.local_persistence.api.FeedRepository
import com.calmperson.local_persistence.api.filter.FeedSortBy
import com.calmperson.local_persistence.api.filter.OrderBy
import com.calmperson.local_persistence.api.model.FeedLocal
import com.calmperson.local_persistence.impl.FeedRepositoryImpl
import com.calmperson.local_persistence.impl.LocalPersistenceDatabase
import com.calmperson.local_persistence.impl.dao.FeedDao
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds


class FeedRepositoryTest {

    private lateinit var database: LocalPersistenceDatabase
    private lateinit var dao: FeedDao
    private lateinit var repository: FeedRepository

    @Before
    fun setup() {
        database = Room.inMemoryDatabaseBuilder<LocalPersistenceDatabase>()
            .setDriver(BundledSQLiteDriver())
            .build()

        dao = database.feedDao()
        repository = FeedRepositoryImpl(dao)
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
        savedAt: Duration = (id * 2000).milliseconds
    ) = FeedLocal(
        id = id,
        title = title,
        author = author,
        description = description,
        artworkUrl = "https://example.com/artwork/$id",
        savedAt = savedAt
    )

    @Test
    fun `put inserts feeds`() = runTest {
        val first = feed(1)
        val second = feed(2)

        repository.put(first, second)

        val result = repository.getAll().first()

        assertEquals(2, result.size)
        assertEquals(setOf(1L, 2L), result.map { it.id }.toSet())
    }

    @Test
    fun `getAll emits feeds`() = runTest {
        repository.put(
            feed(1),
            feed(2)
        )

        val result = repository.getAll().first()

        assertEquals(2, result.size)
        assertEquals("Title 1", result.first { it.id == 1L }.title)
    }

    @Test
    fun `getAll returns empty list when database is empty`() = runTest {
        val result = repository.getAll().first()

        assertTrue(result.isEmpty())
    }

    @Test
    fun `delete removes feed`() = runTest {
        val first = feed(1)
        val second = feed(2)

        repository.put(first, second)
        repository.delete(first)

        val result = repository.getAll().first()

        assertEquals(listOf(2L), result.map { it.id })
    }

    @Test
    fun `deleteById removes feed`() = runTest {
        repository.put(
            feed(1),
            feed(2)
        )

        repository.deleteById(1L)

        val result = repository.getAll().first()

        assertEquals(listOf(2L), result.map { it.id })
    }

    @Test
    fun `findById returns feed`() = runTest {
        repository.put(feed(1))

        val result = repository.findById(1L).first()

        assertNotNull(result)
        assertEquals(1L, result?.id)
        assertEquals("Title 1", result?.title)
    }

    @Test
    fun `findById returns null for missing feed`() = runTest {
        val result = repository.findById(999L).first()

        assertNull(result)
    }

    @Test
    fun `findBy returns matching feeds`() = runTest {
        repository.put(
            feed(1, title = "Kotlin Podcast"),
            feed(2, title = "Android News"),
            feed(3, author = "Kotlin Team")
        )

        val result = repository.findBy("Kotlin")

        assertEquals(2, result.size)
        assertTrue(result.all {
            it.title.contains("Kotlin", ignoreCase = true) ||
                    it.author.contains("Kotlin", ignoreCase = true)
        })
    }

    @Test
    fun `findBy returns empty list when no feeds match`() = runTest {
        repository.put(
            feed(1, title = "Kotlin Podcast"),
            feed(2, title = "Android News")
        )

        val result = repository.findBy("Flutter")

        assertTrue(result.isEmpty())
    }

    @Test
    fun `getFeeds sorts by title ascending`() = runTest {
        repository.put(
            feed(1, title = "Zebra"),
            feed(2, title = "Apple"),
            feed(3, title = "Mango")
        )

        val result = repository
            .getFeeds(OrderBy.ASCEND, FeedSortBy.TITLE)
            .asSnapshot()

        assertEquals(
            listOf("Apple", "Mango", "Zebra"),
            result.map { it.title }
        )
    }

    @Test
    fun `getFeeds sorts by title descending`() = runTest {
        repository.put(
            feed(1, title = "Zebra"),
            feed(2, title = "Apple"),
            feed(3, title = "Mango")
        )

        val result = repository
            .getFeeds(OrderBy.DESCEND, FeedSortBy.TITLE)
            .asSnapshot()

        assertEquals(
            listOf("Zebra", "Mango", "Apple"),
            result.map { it.title }
        )
    }

    @Test
    fun `getFeeds sorts by author ascending`() = runTest {
        repository.put(
            feed(1, author = "Zebra"),
            feed(2, author = "Apple"),
            feed(3, author = "Mango")
        )

        val result = repository
            .getFeeds(OrderBy.ASCEND, FeedSortBy.AUTHOR)
            .asSnapshot()

        assertEquals(
            listOf("Apple", "Mango", "Zebra"),
            result.map { it.author }
        )
    }

    @Test
    fun `getFeeds sorts by saved date descending`() = runTest {
        repository.put(
            feed(1, savedAt = 1000.milliseconds),
            feed(2, savedAt = 3000.milliseconds),
            feed(3, savedAt = 2000.milliseconds)
        )

        val result = repository
            .getFeeds(OrderBy.DESCEND, FeedSortBy.SAVED_DATE)
            .asSnapshot()

        assertEquals(
            listOf(3000.milliseconds, 2000.milliseconds, 1000.milliseconds),
            result.map { it.savedAt }
        )
    }

    @Test
    fun `getFeeds sorts by saved date ascending`() = runTest {
        repository.put(
            feed(1, savedAt = 3000.milliseconds),
            feed(2, savedAt = 1000.milliseconds),
            feed(3, savedAt = 2000.milliseconds)
        )

        val result = repository
            .getFeeds(OrderBy.ASCEND, FeedSortBy.SAVED_DATE)
            .asSnapshot()

        assertEquals(
            listOf(1000.milliseconds, 2000.milliseconds, 3000.milliseconds),
            result.map { it.savedAt }
        )
    }

    @Test
    fun `getFeeds returns empty list when database is empty`() = runTest {
        val result = repository
            .getFeeds(OrderBy.ASCEND, FeedSortBy.TITLE)
            .asSnapshot()

        assertTrue(result.isEmpty())
    }
}

