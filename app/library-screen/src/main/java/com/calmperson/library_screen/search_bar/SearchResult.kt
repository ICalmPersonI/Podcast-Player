package com.calmperson.library_screen.search_bar

import com.calmperson.local_persistence.api.model.Episode
import com.calmperson.local_persistence.api.model.Feed

sealed interface SearchResult {
    class Feeds(val data: List<Feed>) : SearchResult
    class Episodes(val data: List<Episode>) : SearchResult
}