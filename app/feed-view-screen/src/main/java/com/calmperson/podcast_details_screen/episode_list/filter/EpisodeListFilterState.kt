package com.calmperson.podcast_details_screen.episode_list.filter

data class EpisodeListFilterState(
    val isDescend: Boolean = true,
    val maxItems: Int = 10,
    val since: Long? = null
)