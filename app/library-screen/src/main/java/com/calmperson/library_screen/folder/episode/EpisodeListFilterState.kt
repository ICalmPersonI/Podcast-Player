package com.calmperson.library_screen.folder.episode


data class EpisodeListFilterState(
    val isDescend: Boolean = false,
    val sortBy: SortBy = SortBy.SAVED_DATE
) {
    enum class SortBy {
        TITLE, AUTHOR, SAVED_DATE, RELEASE_DATE,
    }
}