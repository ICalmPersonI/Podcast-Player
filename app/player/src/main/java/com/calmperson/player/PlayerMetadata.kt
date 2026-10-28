package com.calmperson.player

import android.net.Uri

sealed interface PlayerMetadata {
    object Empty : PlayerMetadata
    data class Data(
        val title: String,
        val author: String,
        val description: String,
        val artwork: Uri?
    ) : PlayerMetadata
}