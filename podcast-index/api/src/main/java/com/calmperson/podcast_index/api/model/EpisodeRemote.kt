package com.calmperson.podcast_index.api.model


data class EpisodeRemote(
    val id: Long,
    val title: String,
    val description: String,
    val artworkUrl: String,
    val sourceUrl: String,
    val feedId: Long,
    val releaseDate: Long
)