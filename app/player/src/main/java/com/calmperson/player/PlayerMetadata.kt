package com.calmperson.player

import java.net.URI

data class PlayerMetadata(
    val id: String,
    val title: String? = null,
    val author: String? = null,
    val description: String? = null,
    val artworkUrl: URI? = null,
    val sourceUrl: URI? = null
)