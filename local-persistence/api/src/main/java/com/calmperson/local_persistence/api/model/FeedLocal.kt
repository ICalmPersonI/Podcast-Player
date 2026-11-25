package com.calmperson.local_persistence.api.model

import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

data class FeedLocal(
    val id: Long,
    val title: String,
    val author: String,
    val description: String,
    val artworkUrl: String,
    val savedAt: Duration = System.currentTimeMillis().milliseconds
)