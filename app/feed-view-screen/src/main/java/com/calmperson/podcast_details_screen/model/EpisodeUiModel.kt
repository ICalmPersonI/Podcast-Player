package com.calmperson.podcast_details_screen.model

import java.net.URI
import kotlin.time.Duration

internal data class EpisodeUiModel(
    val id: Long,
    val title: String,
    val description: String,
    val artworkUrl: URI?,
    val sourceUrl: URI?,
    val publishedAt: Duration,
    val isLiked: Boolean = false
)