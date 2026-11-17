package com.calmperson.player

import android.net.Uri

data class PlayerMetadata(
    val id: String,
    val title: String? = null,
    val author: String? = null,
    val description: String? = null,
    val artworkUri: Uri? = null,
    val sourceUri: Uri? = null
)