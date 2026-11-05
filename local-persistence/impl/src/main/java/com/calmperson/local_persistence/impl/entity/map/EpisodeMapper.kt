package com.calmperson.local_persistence.impl.entity.map

import com.calmperson.local_persistence.api.model.Episode
import com.calmperson.local_persistence.impl.entity.EpisodeEntity

object EpisodeMapper {
    fun Episode.toEntity(): EpisodeEntity = EpisodeEntity(
        id = id,
        title = title,
        description = description,
        artworkUrl = artworkUrl,
        sourceUrl = sourceUrl
    )

    fun EpisodeEntity.toModel(): Episode = Episode(
        id = id,
        title = title,
        description = description,
        artworkUrl = artworkUrl,
        sourceUrl = sourceUrl
    )
}