package com.calmperson.app.discover_screen.feed_greed

import com.calmperson.podcast_index.api.model.FeedList

sealed interface FeedGridScreenState {
    object Loading : FeedGridScreenState
    class Error(val message: String) : FeedGridScreenState
    class Ready(val data: FeedList) : FeedGridScreenState
}