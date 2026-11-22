package com.calmperson.local_persistence.impl.map

import com.calmperson.local_persistence.api.model.EpisodeLocal
import com.calmperson.local_persistence.impl.entity.EpisodeEntity
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

internal object EpisodeMapper {
    fun EpisodeLocal.toEntity(): EpisodeEntity = EpisodeEntity(
        id = id,
        author = author,
        title = title,
        description = description,
        artworkUrl = artworkUrl,
        sourceUrl = sourceUrl,
        publishedAt = publishedAt.inWholeSeconds,
        savedAt = savedAt.inWholeMilliseconds
    )

    fun EpisodeEntity.toModel(): EpisodeLocal = EpisodeLocal(
        id = id,
        author = author,
        title = title,
        description = description,
        artworkUrl = artworkUrl,
        sourceUrl = sourceUrl,
        publishedAt = publishedAt.seconds,
        savedAt = savedAt.milliseconds
    )
}