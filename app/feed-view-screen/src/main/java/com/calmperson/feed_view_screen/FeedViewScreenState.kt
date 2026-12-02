package com.calmperson.feed_view_screen

import java.net.URI

internal data class FeedViewScreenState(
    val feedId: Long,
    val title: String,
    val author: String,
    val description: String,
    val artworkUrl: URI?
)