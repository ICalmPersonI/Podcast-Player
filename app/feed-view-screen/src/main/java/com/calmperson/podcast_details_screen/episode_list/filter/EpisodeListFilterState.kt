package com.calmperson.podcast_details_screen.episode_list.filter

import kotlin.time.Duration

data class EpisodeListFilterState(
    val isDescend: Boolean = true,
    val maxItems: Int = 10,
    val since: Duration? = null
)