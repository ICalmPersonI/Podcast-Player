package com.calmperson.library_screen.search_bar

import com.calmperson.library_screen.model.EpisodeUiModel
import com.calmperson.library_screen.model.FeedUiModel

internal sealed interface SearchResult {
    data class Feeds(val list: List<FeedUiModel>) : AbstractList<FeedUiModel>(), SearchResult {
        override val size: Int
            get() = list.size

        override fun get(index: Int): FeedUiModel = list[index]
    }

    data class Episodes(val list: List<EpisodeUiModel>) : AbstractList<EpisodeUiModel>(), SearchResult {
        override val size: Int
            get() = list.size

        override fun get(index: Int): EpisodeUiModel = list[index]
    }

}