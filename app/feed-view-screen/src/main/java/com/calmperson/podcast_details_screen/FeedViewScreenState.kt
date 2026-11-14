package com.calmperson.podcast_details_screen

import com.calmperson.podcast_details_screen.model.EpisodeUiModel

internal data class FeedViewScreenState(
    val feedId: Long,
    val title: String,
    val author: String,
    val description: String,
    val imageUrl: String,
    val episodes: List<EpisodeUiModel>
)