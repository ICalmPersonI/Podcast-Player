package com.calmperson.player.player_control_screen

internal data class PlayerControlScreenState(
    val title: String,
    val author: String,
    val description: String,
    val artworkUrl: String,
    val episodeSourceUrl: String,
    val feedId: Long,
    val episodeId: Long
)