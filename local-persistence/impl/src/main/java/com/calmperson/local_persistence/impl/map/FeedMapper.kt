package com.calmperson.local_persistence.impl.map

import com.calmperson.local_persistence.api.model.FeedLocal
import com.calmperson.local_persistence.impl.entity.FeedEntity

internal object FeedMapper {

    fun FeedLocal.toEntity(): FeedEntity = FeedEntity(
        id = id,
        title = title,
        author = author,
        description = description,
        imageUrl = imageUrl
    )

    fun FeedEntity.toModel(): FeedLocal = FeedLocal(
        id = id,
        title = title,
        author = author,
        description = description,
        imageUrl = imageUrl
    )

}