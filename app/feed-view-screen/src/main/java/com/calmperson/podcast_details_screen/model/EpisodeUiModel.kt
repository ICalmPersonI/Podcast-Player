package com.calmperson.podcast_details_screen.model

import android.net.Uri
import kotlin.time.Duration

internal data class EpisodeUiModel(
    val id: Long,
    val title: String,
    val description: String,
    val artworkUrl: Uri,
    val sourceUrl: Uri,
    val publishedAt: Duration,
    val isLiked: Boolean = false
)