package com.calmperson.library_screen.search_bar

import com.calmperson.library_screen.model.EpisodeUiModel
import com.calmperson.library_screen.model.FeedUiModel

internal sealed interface SearchResult {
    class Feeds(val data: List<FeedUiModel>) : SearchResult
    class Episodes(val data: List<EpisodeUiModel>) : SearchResult
}