package com.calmperson.podcast_index.api.model

import kotlinx.serialization.SerialName

data class FeedRemote(
    val id: Long,
    val title: String,
    val author: String,
    val description: String,
    val imageUrl: String
)