package com.calmperson.player

import android.net.Uri

data class PlayerMetadata(
    val title: String? = null,
    val author: String? = null,
    val description: String? = null,
    val artworkUrl: Uri? = null
)