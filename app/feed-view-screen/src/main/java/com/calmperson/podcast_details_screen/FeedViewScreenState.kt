package com.calmperson.podcast_details_screen

import com.calmperson.podcast_details_screen.model.EpisodeUiModel

sealed interface FeedViewScreenState {
    object Loading : FeedViewScreenState
    class Error(val message: String) : FeedViewScreenState
    class Ready(val episodes: List<EpisodeUiModel>) : FeedViewScreenState
}