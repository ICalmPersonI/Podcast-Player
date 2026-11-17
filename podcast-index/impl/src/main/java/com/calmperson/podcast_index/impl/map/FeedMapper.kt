package com.calmperson.podcast_index.impl.map

import com.calmperson.podcast_index.api.model.CategoryRemote
import com.calmperson.podcast_index.impl.dto.EpisodeListDto
import com.calmperson.podcast_index.impl.dto.FeedListDto
import com.calmperson.podcast_index.api.model.FeedRemote
import com.calmperson.podcast_index.api.model.EpisodeRemote
import com.calmperson.podcast_index.impl.dto.CategoriesDto
import com.calmperson.podcast_index.impl.dto.EpisodeDto
import com.calmperson.podcast_index.impl.dto.FeedDto

internal object FeedMapper {

    fun FeedListDto.toModel(): List<FeedRemote> = feeds.map { feed ->
        FeedRemote(
            id = feed.id,
            title = feed.title,
            author = feed.author,
            description = feed.description,
            imageUrl = feed.imageUrl
        )
    }

    fun EpisodeListDto.toModel(): List<EpisodeRemote> = episodes.map { episode ->
        EpisodeRemote(
            id = episode .id,
            title = episode.title,
            description = episode.description,
            artworkUrl = episode.artworkUrl,
            sourceUrl = episode.sourceUrl,
            feedId = episode.feedId
        )
    }

    fun FeedDto.toModel(): FeedRemote = FeedRemote(
        id = feed.id,
        title = feed.title,
        author = feed.author,
        description = feed.description,
        imageUrl = feed.imageUrl
    )

    fun EpisodeDto.toModel(): EpisodeRemote = EpisodeRemote(
        id = episode.id,
        title = episode.title,
        description = episode.description,
        artworkUrl = episode.artworkUrl,
        sourceUrl = episode.sourceUrl,
        feedId = episode.feedId
    )

    fun CategoriesDto.toModel(): List<CategoryRemote> = categories.map { category ->
        CategoryRemote(
            id = category.id
        )
    }


}