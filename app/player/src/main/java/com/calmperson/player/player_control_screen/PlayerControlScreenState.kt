package com.calmperson.player.player_control_screen

import java.net.URI
import kotlin.time.Duration

internal data class PlayerControlScreenState(
    val title: String,
    val author: String,
    val description: String,
    val artworkUrl: URI,
    val episodeSourceUrl: String,
    val feedId: Long,
    val episodeId: Long,
    val publishedAt: Duration
)