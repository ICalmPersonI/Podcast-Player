package com.calmperson.podcast_details_screen.model

import kotlin.time.Duration

internal data class EpisodeUiModel(
    val id: Long,
    val title: String,
    val description: String,
    val artworkUrl: String,
    val sourceUrl: String,
    val publishedAt: Duration,
    val isLiked: Boolean = false
)