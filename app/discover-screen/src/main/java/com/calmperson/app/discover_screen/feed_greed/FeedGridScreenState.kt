package com.calmperson.app.discover_screen.feed_greed

sealed interface FeedGridScreenState {
    object Loading : FeedGridScreenState
    class Error(val message: String) : FeedGridScreenState
    class Ready(val data: List<FeedGridScreenData>) : FeedGridScreenState
}