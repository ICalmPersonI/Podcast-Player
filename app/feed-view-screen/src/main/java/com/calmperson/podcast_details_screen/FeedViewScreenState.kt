package com.calmperson.podcast_details_screen

import com.calmperson.podcast_index.api.model.EpisodeList

sealed interface FeedViewScreenState {
    object Loading : FeedViewScreenState
    class Error(val message: String) : FeedViewScreenState
    class Ready(val data: EpisodeList) : FeedViewScreenState
}