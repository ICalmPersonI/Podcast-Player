package com.calmperson.app.discover_screen.model

import java.net.URI

internal data class FeedUiModel(
    val id: Long,
    val title: String,
    val author: String,
    val description: String,
    val imageUrl: URI?
)