package com.calmperson.player

import androidx.annotation.OptIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi

@OptIn(UnstableApi::class)
@Composable
fun PlayerStateListener(
    player: Player?,
    onStateChange: (PlayerState) -> Unit,
    onMediaItemIdChange: (Long?) -> Unit
) {
    DisposableEffect(player) {

        fun updateState(player: Player) {
            val mediaItem = player.currentMediaItem

            onMediaItemIdChange.invoke(mediaItem?.mediaId?.toLong())

            if (mediaItem == null) {
                onStateChange.invoke(PlayerState.Idle)
                return
            }

            when (player.playbackState) {
                Player.STATE_BUFFERING -> {
                    onStateChange.invoke(PlayerState.Preparing)
                }
                Player.STATE_IDLE -> {
                    onStateChange.invoke(PlayerState.Idle)
                }
                Player.STATE_ENDED -> {
                    onStateChange.invoke(PlayerState.Paused)
                }
                Player.STATE_READY -> {
                    if (player.isPlaying) {
                        onStateChange.invoke(PlayerState.Playing)
                    } else {
                        onStateChange.invoke(PlayerState.Paused)
                    }
                }
            }
        }

        val listener = object : Player.Listener {
            @OptIn(UnstableApi::class)
            override fun onEvents(player: Player, events: Player.Events) {
                updateState(player)
            }
        }

        player?.addListener(listener)

        player?.let(::updateState)

        onDispose {
            player?.removeListener(listener)
        }
    }
}