package com.calmperson.podcast_details_screen

sealed interface FeedViewScreenState {
    object Loading : FeedViewScreenState
    class Error(val message: String) : FeedViewScreenState
    class Ready(val data: List<FeedViewScreenData>) : FeedViewScreenState
}