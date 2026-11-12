package com.calmperson.podcast_details_screen

import com.calmperson.podcast_details_screen.model.EpisodeUiModel

sealed interface FeedViewScreenState {
    object Loading : FeedViewScreenState
    class Error(val message: String) : FeedViewScreenState
    class Ready(
        val feedId: Long,
        val title: String,
        val author: String,
        val description: String,
        val imageUrl: String,
        val episodes: List<EpisodeUiModel>
    ) : FeedViewScreenState
}