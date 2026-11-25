package com.calmperson.podcast_index.impl.map

import com.calmperson.podcast_index.api.model.FeedRemote
import com.calmperson.podcast_index.impl.dto.FeedDto
import com.calmperson.podcast_index.impl.dto.FeedListDto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FeedMapperTest {

    @Test
    fun `map feed list dto to feed remote list`() {
        val dto = FeedListDto(
            status = true,
            description = "Success",
            feeds = listOf(
                FeedListDto.Feed(
                    id = 1L,
                    title = "Feed 1",
                    author = "Author 1",
                    description = "Description 1",
                    imageUrl = "image1.jpg"
                ),
                FeedListDto.Feed(
                    id = 2L,
                    title = "Feed 2",
                    author = "Author 2",
                    description = "Description 2",
                    imageUrl = "image2.jpg"
                )
            ),
            count = 2
        )

        val result = with(FeedMapper) {
            dto.toModel()
        }

        assertEquals(
            listOf(
                FeedRemote(
                    id = 1L,
                    title = "Feed 1",
                    author = "Author 1",
                    description = "Description 1",
                    artworkUrl = "image1.jpg"
                ),
                FeedRemote(
                    id = 2L,
                    title = "Feed 2",
                    author = "Author 2",
                    description = "Description 2",
                    artworkUrl = "image2.jpg"
                )
            ),
            result
        )
    }

    @Test
    fun `map empty feeds list`() {
        val dto = FeedListDto(
            status = true,
            description = "Success",
            feeds = emptyList(),
            count = 0
        )

        val result = with(FeedMapper) {
            dto.toModel()
        }

        assertTrue(result.isEmpty())
    }

    @Test
    fun `map feed dto to feed remote`() {
        val dto = FeedDto(
            status = true,
            description = "Success",
            feed = FeedDto.Data(
                id = 1L,
                title = "Feed 1",
                author = "Author 1",
                description = "Feed description",
                imageUrl = "image.jpg"
            )
        )

        val result = with(FeedMapper) {
            dto.toModel()
        }

        assertEquals(
            FeedRemote(
                id = 1L,
                title = "Feed 1",
                author = "Author 1",
                description = "Feed description",
                artworkUrl = "image.jpg"
            ),
            result
        )
    }
}