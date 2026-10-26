package com.calmperson.player

import android.net.Uri

data class PlayerState(
    val title: String,
    val author: String,
    val description: String,
    val artwork: Uri?,
    val isPlaying: Boolean,
    val duration: Long
)