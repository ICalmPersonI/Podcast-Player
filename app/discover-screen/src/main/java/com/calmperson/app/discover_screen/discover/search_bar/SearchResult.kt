package com.calmperson.app.discover_screen.discover.search_bar

import com.calmperson.podcast_index.api.model.FeedList

data class SearchResult(
    val feeds: List<FeedList.Feed>
)