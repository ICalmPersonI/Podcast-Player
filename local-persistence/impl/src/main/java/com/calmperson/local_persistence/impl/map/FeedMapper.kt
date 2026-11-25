package com.calmperson.local_persistence.impl.map

import com.calmperson.local_persistence.api.model.FeedLocal
import com.calmperson.local_persistence.impl.entity.FeedEntity
import kotlin.time.Duration.Companion.milliseconds

internal object FeedMapper {

    fun FeedLocal.toEntity(): FeedEntity = FeedEntity(
        id = id,
        title = title,
        author = author,
        description = description,
        artworkUrl = artworkUrl,
        savedAt = savedAt.inWholeMilliseconds
    )

    fun FeedEntity.toModel(): FeedLocal = FeedLocal(
        id = id,
        title = title,
        author = author,
        description = description,
        artworkUrl = artworkUrl,
        savedAt = savedAt.milliseconds
    )

}