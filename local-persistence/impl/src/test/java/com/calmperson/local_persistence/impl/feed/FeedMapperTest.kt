package com.calmperson.local_persistence.impl.feed

import com.calmperson.local_persistence.api.model.FeedLocal
import com.calmperson.local_persistence.impl.entity.FeedEntity
import com.calmperson.local_persistence.impl.map.FeedMapper
import org.junit.Assert.assertEquals
import org.junit.Test
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds


class FeedMapperTest {

    private fun feedLocal(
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

    private fun feedEntity(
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
    fun `toEntity maps FeedLocal to FeedEntity`() {
        val local = feedLocal(1)

        val result = with(FeedMapper) {
            local.toEntity()
        }

        assertEquals(local.id, result.id)
        assertEquals(local.title, result.title)
        assertEquals(local.author, result.author)
        assertEquals(local.description, result.description)
        assertEquals(local.artworkUrl, result.artworkUrl)
        assertEquals(
            local.savedAt.inWholeMilliseconds,
            result.savedAt
        )
    }

    @Test
    fun `toEntity converts savedAt to milliseconds`() {
        val local = feedLocal(
            id = 1,
            savedAt = 5000.milliseconds
        )

        val result = with(FeedMapper) {
            local.toEntity()
        }

        assertEquals(5000L, result.savedAt)
    }

    @Test
    fun `toModel maps FeedEntity to FeedLocal`() {
        val entity = feedEntity(1)

        val result = with(FeedMapper) {
            entity.toModel()
        }

        assertEquals(entity.id, result.id)
        assertEquals(entity.title, result.title)
        assertEquals(entity.author, result.author)
        assertEquals(entity.description, result.description)
        assertEquals(entity.artworkUrl, result.artworkUrl)
        assertEquals(
            entity.savedAt,
            result.savedAt.inWholeMilliseconds
        )
    }

    @Test
    fun `toModel converts savedAt to Duration`() {
        val entity = feedEntity(
            id = 1,
            savedAt = 5000
        )

        val result = with(FeedMapper) {
            entity.toModel()
        }

        assertEquals(
            5000L,
            result.savedAt.inWholeMilliseconds
        )
    }

    @Test
    fun `toModel and toEntity preserve FeedLocal data`() {
        val local = feedLocal(
            id = 1,
            title = "Kotlin Podcast",
            author = "Kotlin Team",
            description = "Kotlin development podcast",
            savedAt = 5000.milliseconds
        )

        val result = with(FeedMapper) {
            local.toEntity().toModel()
        }

        assertEquals(local, result)
    }

    @Test
    fun `toEntity and toModel preserve FeedEntity data`() {
        val entity = feedEntity(
            id = 1,
            title = "Kotlin Podcast",
            author = "Kotlin Team",
            description = "Kotlin development podcast",
            savedAt = 5000
        )

        val result = with(FeedMapper) {
            entity.toModel().toEntity()
        }

        assertEquals(entity, result)
    }
}
