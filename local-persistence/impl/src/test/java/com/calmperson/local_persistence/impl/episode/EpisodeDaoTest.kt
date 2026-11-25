package com.calmperson.local_persistence.impl.episode

import androidx.paging.PagingSource
import androidx.room.Room
import androidx.room.RoomRawQuery
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.calmperson.local_persistence.impl.LocalPersistenceDatabase
import com.calmperson.local_persistence.impl.dao.EpisodeDao
import com.calmperson.local_persistence.impl.entity.EpisodeEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test


class EpisodeDaoTest {

    private lateinit var database: LocalPersistenceDatabase
    private lateinit var dao: EpisodeDao

    @Before
    fun setup() {
        database = Room.inMemoryDatabaseBuilder<LocalPersistenceDatabase>()
            .setDriver(BundledSQLiteDriver())
            .build()

        dao = database.episodeDao()
    }

    @After
    fun tearDown() {
        database.close()
    }

    private fun episode(
        id: Long,
        title: String = "Title $id",
        author: String = "Author $id",
        description: String = "Description $id",
        publishedAt: Long = id * 100,
        savedAt: Long = id * 2000
    ) = EpisodeEntity(
        id = id,
        author = author,
        title = title,
        description = description,
        artworkUrl = "https://example.com/artwork/$id",
        sourceUrl = "https://example.com/audio/$id",
        publishedAt = publishedAt,
        savedAt = savedAt
    )

    @Test
    fun `insert adds episodes`() = runTest {
        val first = episode(1)
        val second = episode(2)

        dao.insert(first, second)

        val result = dao.getAll().first()

        assertEquals(2, result.size)
        assertEquals(setOf(1L, 2L), result.map { it.id }.toSet())
    }

    @Test
    fun `getAll emits episodes`() = runTest {
        dao.insert(
            episode(1),
            episode(2)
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
    fun `delete removes episode`() = runTest {
        val first = episode(1)
        val second = episode(2)

        dao.insert(first, second)
        dao.delete(first)

        val result = dao.getAll().first()

        assertEquals(listOf(2L), result.map { it.id })
    }

    @Test
    fun `deleteById removes episode`() = runTest {
        dao.insert(
            episode(1),
            episode(2)
        )

        dao.deleteById(1L)

        val result = dao.getAll().first()

        assertEquals(listOf(2L), result.map { it.id })
    }

    @Test
    fun `deleteById does nothing when episode does not exist`() = runTest {
        dao.insert(episode(1))

        dao.deleteById(999L)

        val result = dao.getAll().first()

        assertEquals(1, result.size)
        assertEquals(1L, result.first().id)
    }

    @Test
    fun `findById returns episode`() = runTest {
        dao.insert(episode(1))

        val result = dao.findById(1L).first()

        assertNotNull(result)
        assertEquals(1L, result?.id)
        assertEquals("Title 1", result?.title)
    }

    @Test
    fun `findById returns null for missing episode`() = runTest {
        val result = dao.findById(999L).first()

        assertNull(result)
    }

    @Test
    fun `findBy returns episodes matching title`() = runTest {
        dao.insert(
            episode(1, title = "Kotlin Podcast"),
            episode(2, title = "Android News"),
            episode(3, title = "Kotlin Development")
        )

        val result = dao.findBy("Kotlin")

        assertEquals(2, result.size)
        assertTrue(result.all {
            it.title.contains("Kotlin", ignoreCase = true)
        })
    }

    @Test
    fun `findBy returns episodes matching author`() = runTest {
        dao.insert(
            episode(1, author = "Kotlin Team"),
            episode(2, author = "Android Team"),
            episode(3, author = "Kotlin Developers")
        )

        val result = dao.findBy("Kotlin")

        assertEquals(2, result.size)
        assertTrue(result.all {
            it.author.contains("Kotlin", ignoreCase = true)
        })
    }

    @Test
    fun `findBy returns episodes matching description`() = runTest {
        dao.insert(
            episode(1, description = "Learn Kotlin programming"),
            episode(2, description = "Android development"),
            episode(3, description = "Advanced Kotlin concepts")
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
            episode(1, title = "KOTLIN PODCAST"),
            episode(2, title = "kotlin development"),
            episode(3, title = "Android News")
        )

        val result = dao.findBy("kotlin")

        assertEquals(2, result.size)
    }

    @Test
    fun `findBy returns empty list when no episodes match`() = runTest {
        dao.insert(
            episode(1, title = "Kotlin Podcast"),
            episode(2, title = "Android News")
        )

        val result = dao.findBy("Flutter")

        assertTrue(result.isEmpty())
    }

    @Test
    fun `observeLikedStatusForIds emits existing episode ids`() = runTest {
        dao.insert(
            episode(1),
            episode(2),
            episode(3)
        )

        val result = dao
            .observeLikedStatusForIds(listOf(1L, 2L, 999L))
            .first()

        assertEquals(setOf(1L, 2L), result.toSet())
    }

    @Test
    fun `observeLikedStatusForIds returns empty list when no ids exist`() = runTest {
        dao.insert(
            episode(1),
            episode(2)
        )

        val result = dao
            .observeLikedStatusForIds(listOf(10L, 20L))
            .first()

        assertTrue(result.isEmpty())
    }

    @Test
    fun `observeLikedStatusForIds returns empty list when database is empty`() = runTest {
        val result = dao
            .observeLikedStatusForIds(listOf(1L, 2L, 3L))
            .first()

        assertTrue(result.isEmpty())
    }

    @Test
    fun `getEpisodes returns matching data`() = runTest {
        dao.insert(
            episode(1),
            episode(2),
            episode(3)
        )

        val query = RoomRawQuery(
            sql = "SELECT * FROM episodeentity ORDER BY id"
        )

        val pagingSource = dao.getEpisodes(query)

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
