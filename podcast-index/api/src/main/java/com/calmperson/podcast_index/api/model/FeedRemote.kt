package com.calmperson.podcast_index.api.model

data class FeedRemote(
    val id: Long,
    val title: String,
    val author: String,
    val description: String,
    val artworkUrl: String
)