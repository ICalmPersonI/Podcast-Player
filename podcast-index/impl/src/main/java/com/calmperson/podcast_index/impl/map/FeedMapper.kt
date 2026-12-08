package com.calmperson.podcast_index.impl.map

import com.calmperson.podcast_index.api.model.FeedRemote
import com.calmperson.podcast_index.impl.dto.FeedDto
import com.calmperson.podcast_index.impl.dto.FeedListDto

internal object FeedMapper {

    fun FeedListDto.toModel(): List<FeedRemote> = feeds.map { feed ->
        FeedRemote(
            id = feed.id,
            title = feed.title,
            author = feed.author,
            description = feed.description,
            artworkUrl = feed.imageUrl
        )
    }

    fun FeedDto.toModel(): FeedRemote = FeedRemote(
        id = feed.id,
        title = feed.title,
        author = feed.author,
        description = feed.description,
        artworkUrl = feed.imageUrl
    )

}