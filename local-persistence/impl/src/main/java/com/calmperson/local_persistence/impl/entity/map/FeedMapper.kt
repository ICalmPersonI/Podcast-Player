package com.calmperson.local_persistence.impl.entity.map

import com.calmperson.local_persistence.api.model.Feed
import com.calmperson.local_persistence.impl.entity.FeedEntity

internal object FeedMapper {

    fun Feed.toEntity(): FeedEntity = FeedEntity(
        id = id,
        title = title,
        author = author,
        description = description,
        imageUrl = imageUrl
    )

    fun FeedEntity.toModel(): Feed = Feed(
        id = id,
        title = title,
        author = author,
        description = description,
        imageUrl = imageUrl
    )

}