package com.calmperson.podcast_index.impl.map

import com.calmperson.podcast_index.api.model.EpisodeRemote
import com.calmperson.podcast_index.impl.dto.EpisodeDto
import com.calmperson.podcast_index.impl.dto.EpisodeListDto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.time.Duration.Companion.seconds

class EpisodeMapperTest {

    @Test
    fun `map episode list dto to episode remote list`() {
        val dto = EpisodeListDto(
            status = true,
            description = "Success",
            episodes = listOf(
                EpisodeListDto.Episode(
                    id = 1L,
                    title = "Episode 1",
                    description = "Description 1",
                    artworkUrl = "artwork1.jpg",
                    sourceUrl = "source1.mp3",
                    feedId = 10L,
                    publishedAt = 1000L
                ),
                EpisodeListDto.Episode(
                    id = 2L,
                    title = "Episode 2",
                    description = "Description 2",
                    artworkUrl = "artwork2.jpg",
                    sourceUrl = "source2.mp3",
                    feedId = 20L,
                    publishedAt = 2000L
                )
            ),
            count = 2
        )

        val result = with(EpisodeMapper) {
            dto.toModel()
        }

        assertEquals(
            listOf(
                EpisodeRemote(
                    id = 1L,
                    title = "Episode 1",
                    description = "Description 1",
                    artworkUrl = "artwork1.jpg",
                    sourceUrl = "source1.mp3",
                    feedId = 10L,
                    publishedAt = 1000.seconds
                ),
                EpisodeRemote(
                    id = 2L,
                    title = "Episode 2",
                    description = "Description 2",
                    artworkUrl = "artwork2.jpg",
                    sourceUrl = "source2.mp3",
                    feedId = 20L,
                    publishedAt = 2000.seconds
                )
            ),
            result
        )
    }

    @Test
    fun `map empty episode list`() {
        val dto = EpisodeListDto(
            status = true,
            description = "Success",
            episodes = emptyList(),
            count = 0
        )

        val result = with(EpisodeMapper) {
            dto.toModel()
        }

        assertTrue(result.isEmpty())
    }

    @Test
    fun `map episode dto to episode remote`() {
        val dto = EpisodeDto(
            status = true,
            description = "Success",
            episode = EpisodeDto.Data(
                id = 1L,
                title = "Episode 1",
                description = "Episode description",
                artworkUrl = "artwork.jpg",
                sourceUrl = "source.mp3",
                feedId = 10L,
                publishedAt = 1000L
            )
        )

        val result = with(EpisodeMapper) {
            dto.toModel()
        }

        assertEquals(
            EpisodeRemote(
                id = 1L,
                title = "Episode 1",
                description = "Episode description",
                artworkUrl = "artwork.jpg",
                sourceUrl = "source.mp3",
                feedId = 10L,
                publishedAt = 1000.seconds
            ),
            result
        )
    }
}