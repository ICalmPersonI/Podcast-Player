package com.calmperson.library_screen.model

import kotlin.time.Duration

internal data class FeedUiModel(
    val id: Long,
    val title: String,
    val author: String,
    val description: String,
    val imageUrl: String,
    val savedAt: Duration
)