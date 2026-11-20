package com.calmperson.podcast_index.impl.map

import com.calmperson.podcast_index.api.model.EpisodeRemote
import com.calmperson.podcast_index.impl.dto.EpisodeDto
import com.calmperson.podcast_index.impl.dto.EpisodeListDto
import kotlin.time.Duration.Companion.seconds

internal object EpisodeMapper {

    fun EpisodeListDto.toModel(): List<EpisodeRemote> = episodes.map { episode ->
        EpisodeRemote(
            id = episode .id,
            title = episode.title,
            description = episode.description,
            artworkUrl = episode.artworkUrl,
            sourceUrl = episode.sourceUrl,
            feedId = episode.feedId,
            publishedAt = episode.publishedAt.seconds
        )
    }

    fun EpisodeDto.toModel(): EpisodeRemote = EpisodeRemote(
        id = episode.id,
        title = episode.title,
        description = episode.description,
        artworkUrl = episode.artworkUrl,
        sourceUrl = episode.sourceUrl,
        feedId = episode.feedId,
        publishedAt = episode.publishedAt.seconds
    )
}