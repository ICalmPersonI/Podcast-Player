package com.calmperson.app.discover_screen.model

import android.net.Uri

internal data class FeedUiModel(
    val id: Long,
    val title: String,
    val author: String,
    val description: String,
    val imageUrl: Uri
)