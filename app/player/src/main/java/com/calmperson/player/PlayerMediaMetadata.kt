package com.calmperson.player

import java.net.URI

data class PlayerMediaMetadata(
    val mediaId: Long,
    val title: String,
    val author: String,
    val description: String,
    val artworkUrl: URI? = null,
    val sourceUrl: URI
)