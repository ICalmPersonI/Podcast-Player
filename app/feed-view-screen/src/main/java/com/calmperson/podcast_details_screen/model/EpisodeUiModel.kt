package com.calmperson.podcast_details_screen.model


internal data class EpisodeUiModel(
    val id: Long,
    val title: String,
    val description: String,
    val artworkUrl: String,
    val sourceUrl: String,
    val releaseDate: Long,
    val isLiked: Boolean = false
)