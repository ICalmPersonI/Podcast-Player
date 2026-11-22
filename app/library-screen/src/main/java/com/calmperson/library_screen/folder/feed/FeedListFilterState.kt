package com.calmperson.library_screen.folder.feed


data class FeedListFilterState(
    val isDescend: Boolean = false,
    val sortBy: SortBy = SortBy.SAVED_DATE
) {
    enum class SortBy {
        TITLE, AUTHOR, SAVED_DATE
    }
}