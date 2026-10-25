package com.calmperson.podcast_details_screen

import android.net.Uri

data class PodcastDetailScreenData(
    val title: String,
    val author: String,
    val description: String,
    val artworkUri: Uri,
    val sourceUri: Uri
)