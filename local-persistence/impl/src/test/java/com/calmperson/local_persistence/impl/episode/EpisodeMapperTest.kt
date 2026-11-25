package com.calmperson.local_persistence.impl.episode

import com.calmperson.local_persistence.api.model.EpisodeLocal
import com.calmperson.local_persistence.impl.entity.EpisodeEntity
import com.calmperson.local_persistence.impl.map.EpisodeMapper
import org.junit.Assert.assertEquals
import org.junit.Test
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds


class EpisodeMapperTest {

    private fun episodeLocal(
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

    private fun episodeEntity(
        id: Long,
        title: String = "Title $id",
        author: String = "Author $id",
        publishedAt: Long = id * 100,
        savedAt: Long = id * 2000
    ) = EpisodeEntity(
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
    fun `toEntity maps EpisodeLocal to EpisodeEntity`() {
        val local = episodeLocal(1)

        val result = with(EpisodeMapper) {
            local.toEntity()
        }

        assertEquals(local.id, result.id)
        assertEquals(local.author, result.author)
        assertEquals(local.title, result.title)
        assertEquals(local.description, result.description)
        assertEquals(local.artworkUrl, result.artworkUrl)
        assertEquals(local.sourceUrl, result.sourceUrl)
        assertEquals(
            local.publishedAt.inWholeSeconds,
            result.publishedAt
        )
        assertEquals(
            local.savedAt.inWholeMilliseconds,
            result.savedAt
        )
    }

    @Test
    fun `toEntity converts publishedAt to seconds`() {
        val local = episodeLocal(
            id = 1,
            publishedAt = 5000.seconds
        )

        val result = with(EpisodeMapper) {
            local.toEntity()
        }

        assertEquals(5000L, result.publishedAt)
    }

    @Test
    fun `toEntity converts savedAt to milliseconds`() {
        val local = episodeLocal(
            id = 1,
            savedAt = 5000.milliseconds
        )

        val result = with(EpisodeMapper) {
            local.toEntity()
        }

        assertEquals(5000L, result.savedAt)
    }

    @Test
    fun `toModel maps EpisodeEntity to EpisodeLocal`() {
        val entity = episodeEntity(1)

        val result = with(EpisodeMapper) {
            entity.toModel()
        }

        assertEquals(entity.id, result.id)
        assertEquals(entity.author, result.author)
        assertEquals(entity.title, result.title)
        assertEquals(entity.description, result.description)
        assertEquals(entity.artworkUrl, result.artworkUrl)
        assertEquals(entity.sourceUrl, result.sourceUrl)
        assertEquals(
            entity.publishedAt,
            result.publishedAt.inWholeSeconds
        )
        assertEquals(
            entity.savedAt,
            result.savedAt.inWholeMilliseconds
        )
    }

    @Test
    fun `toModel converts publishedAt to Duration`() {
        val entity = episodeEntity(
            id = 1,
            publishedAt = 5000
        )

        val result = with(EpisodeMapper) {
            entity.toModel()
        }

        assertEquals(
            5000L,
            result.publishedAt.inWholeSeconds
        )
    }

    @Test
    fun `toModel converts savedAt to Duration`() {
        val entity = episodeEntity(
            id = 1,
            savedAt = 5000
        )

        val result = with(EpisodeMapper) {
            entity.toModel()
        }

        assertEquals(
            5000L,
            result.savedAt.inWholeMilliseconds
        )
    }

    @Test
    fun `toModel and toEntity preserve EpisodeLocal data`() {
        val local = episodeLocal(
            id = 1,
            title = "Kotlin Podcast",
            author = "Kotlin Team",
            publishedAt = 5000.seconds,
            savedAt = 10000.milliseconds
        )

        val result = with(EpisodeMapper) {
            local.toEntity().toModel()
        }

        assertEquals(local, result)
    }

    @Test
    fun `toEntity and toModel preserve EpisodeEntity data`() {
        val entity = episodeEntity(
            id = 1,
            title = "Kotlin Podcast",
            author = "Kotlin Team",
            publishedAt = 5000,
            savedAt = 10000
        )

        val result = with(EpisodeMapper) {
            entity.toModel().toEntity()
        }

        assertEquals(entity, result)
    }
}
