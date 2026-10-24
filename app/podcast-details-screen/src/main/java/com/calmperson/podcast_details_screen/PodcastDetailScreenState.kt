package com.calmperson.podcast_details_screen

sealed interface PodcastDetailScreenState {
    object Loading : PodcastDetailScreenState
    class Error(val message: String) : PodcastDetailScreenState
    class Ready(val data: List<PodcastDetailScreenData>) : PodcastDetailScreenState
}