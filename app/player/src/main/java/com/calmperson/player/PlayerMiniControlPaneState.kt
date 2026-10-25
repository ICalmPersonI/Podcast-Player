package com.calmperson.player

import android.net.Uri

data class PlayerMiniControlPaneState(
    val title: String,
    val author: String,
    val description: String,
    val artwork: Uri?,
    val isPlaying: Boolean
)