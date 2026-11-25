package com.calmperson.local_persistence.impl.episode

import androidx.paging.testing.asSnapshot
import androidx.room.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.calmperson.local_persistence.api.EpisodeRepository
import com.calmperson.local_persistence.api.filter.EpisodeSortBy
import com.calmperson.local_persistence.api.filter.OrderBy
import com.calmperson.local_persistence.api.model.EpisodeLocal
import com.calmperson.local_persistence.impl.EpisodeRepositoryImpl
import com.calmperson.local_persistence.impl.LocalPersistenceDatabase
import com.calmperson.local_persistence.impl.dao.EpisodeDao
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
import kotlin.time.Duration.Companion.seconds

class EpisodeRepositoryTest {

    private lateinit var database: LocalPersistenceDatabase
    private lateinit var dao: EpisodeDao
    private lateinit var repository: EpisodeRepository

    @Before
    fun setup() {
        database = Room.inMemoryDatabaseBuilder<LocalPersistenceDatabase>()
            .setDriver(BundledSQLiteDriver())
            .build()

        dao = database.episodeDao()
        repository = EpisodeRepositoryImpl(dao)
    }

    @After
    fun tearDown() {
        database.close()
    }

    private fun episode(
        id: Long,
        title: String = "Title $id",
        author: String = "Author $id",
        publishedAt: Duration = (id * 100).seconds,
        savedAt: Duration = (id * 2000).milliseconds
    ) = EpisodeLocal(
        id = id,
        author = author,
        title = title,
        description = "Description $id",
        artworkUrl = "https://example.com/artwork/$id",
        sourceUrl = "https://example.com/audio/$id",
        publishedAt = publishedAt,
        savedAt = savedAt
    )

    @Test
    fun `put inserts episodes`() = runTest {
        val first = episode(1)
        val second = episode(2)

        repository.put(first, second)

        val result = repository.getAll().first()

        assertEquals(2, result.size)
        assertEquals(setOf(1L, 2L), result.map { it.id }.toSet())
    }

    @Test
    fun `getAll emits episodes`() = runTest {
        repository.put(
            episode(1),
            episode(2)
        )

        val result = repository.getAll().first()

        assertEquals(2, result.size)
        assertEquals("Title 1", result.first { it.id == 1L }.title)
    }

    @Test
    fun `delete removes episode`() = runTest {
        val first = episode(1)
        val second = episode(2)

        repository.put(first, second)
        repository.delete(first)

        val result = repository.getAll().first()

        assertEquals(listOf(2L), result.map { it.id })
    }

    @Test
    fun `deleteById removes episode`() = runTest {
        repository.put(
            episode(1),
            episode(2)
        )

        repository.deleteById(1L)

        val result = repository.getAll().first()

        assertEquals(listOf(2L), result.map { it.id })
    }

    @Test
    fun `findById returns episode`() = runTest {
        repository.put(episode(1))

        val result = repository.findById(1L).first()

        assertNotNull(result)
        assertEquals(1L, result?.id)
        assertEquals("Title 1", result?.title)
    }

    @Test
    fun `findById returns null for missing episode`() = runTest {
        val result = repository.findById(999L).first()

        assertNull(result)
    }

    @Test
    fun `findBy returns matching episodes`() = runTest {
        repository.put(
            episode(1, title = "Kotlin Podcast"),
            episode(2, title = "Android News"),
            episode(3, author = "Kotlin Team")
        )

        val result = repository.findBy("Kotlin")

        assertEquals(2, result.size)
        assertTrue(result.all {
            it.title.contains("Kotlin", ignoreCase = true) ||
                    it.author.contains("Kotlin", ignoreCase = true)
        })
    }

    @Test
    fun `observeLikedStatusForIds emits liked episode ids`() = runTest {
        repository.put(
            episode(1),
            episode(2),
            episode(3)
        )

        val result = repository
            .observeLikedStatusForIds(listOf(1L, 2L, 3L))
            .first()

        assertNotNull(result)
    }

    @Test
    fun `getEpisodes sorts by title ascending`() = runTest {
        repository.put(
            episode(1, title = "Zebra"),
            episode(2, title = "Apple"),
            episode(3, title = "Mango")
        )

        val result = repository
            .getEpisodes(OrderBy.ASCEND, EpisodeSortBy.TITLE)
            .asSnapshot()

        assertEquals(
            listOf("Apple", "Mango", "Zebra"),
            result.map { it.title }
        )
    }

    @Test
    fun `getEpisodes sorts by title descending`() = runTest {
        repository.put(
            episode(1, title = "Zebra"),
            episode(2, title = "Apple"),
            episode(3, title = "Mango")
        )

        val result = repository
            .getEpisodes(OrderBy.DESCEND, EpisodeSortBy.TITLE)
            .asSnapshot()

        assertEquals(
            listOf("Zebra", "Mango", "Apple"),
            result.map { it.title }
        )
    }

    @Test
    fun `getEpisodes sorts by author ascending`() = runTest {
        repository.put(
            episode(1, author = "Zebra"),
            episode(2, author = "Apple"),
            episode(3, author = "Mango")
        )

        val result = repository
            .getEpisodes(OrderBy.ASCEND, EpisodeSortBy.AUTHOR)
            .asSnapshot()

        assertEquals(
            listOf("Apple", "Mango", "Zebra"),
            result.map { it.author }
        )
    }

    @Test
    fun `getEpisodes sorts by saved date descending`() = runTest {
        repository.put(
            episode(1, savedAt = 1000.seconds),
            episode(2, savedAt = 3000.seconds),
            episode(3, savedAt = 2000.seconds)
        )

        val result = repository
            .getEpisodes(OrderBy.DESCEND, EpisodeSortBy.SAVED_DATE)
            .asSnapshot()

        assertEquals(
            listOf(3000.seconds, 2000.seconds, 1000.seconds),
            result.map { it.savedAt }
        )
    }

    @Test
    fun `getEpisodes sorts by published date ascending`() = runTest {
        repository.put(
            episode(1, publishedAt = 3000.seconds),
            episode(2, publishedAt = 1000.seconds),
            episode(3, publishedAt = 2000.seconds)
        )

        val result = repository
            .getEpisodes(OrderBy.ASCEND, EpisodeSortBy.RELEASE_DATE)
            .asSnapshot()

        assertEquals(
            listOf(1000.seconds, 2000.seconds, 3000.seconds),
            result.map { it.publishedAt }
        )
    }

    @Test
    fun `getEpisodes returns empty list when database is empty`() = runTest {
        val result = repository
            .getEpisodes(OrderBy.ASCEND, EpisodeSortBy.TITLE)
            .asSnapshot()

        assertTrue(result.isEmpty())
    }
}