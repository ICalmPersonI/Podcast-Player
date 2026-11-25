package com.calmperson.podcast_details_screen

import android.net.Uri

internal data class FeedViewScreenState(
    val feedId: Long,
    val title: String,
    val author: String,
    val description: String,
    val artworkUrl: Uri
)