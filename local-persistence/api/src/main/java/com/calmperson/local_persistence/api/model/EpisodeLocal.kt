package com.calmperson.local_persistence.api.model

import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

data class EpisodeLocal(
    val id: Long,
    val author: String,
    val title: String,
    val description: String,
    val artworkUrl: String,
    val sourceUrl: String,
    val publishedAt: Duration,
    val savedAt: Duration = System.currentTimeMillis().milliseconds
)