package com.calmperson.player

import androidx.annotation.OptIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi

@OptIn(UnstableApi::class)
@Composable
fun PlayerStateListener(
    player: Player?,
    onStateChange: (PlayerState) -> Unit,
    onChangeMetadata: (PlayerMetadata) -> Unit
) {
    DisposableEffect(player) {
        fun updateState(player: Player) {
            if (player.currentMediaItem == null) {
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

            override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                onChangeMetadata(PlayerMetadata.Empty)
            }

            override fun onMediaMetadataChanged(mediaMetadata: MediaMetadata) {
                val metadata = PlayerMetadata.Data(
                    title = mediaMetadata.title?.toString().orEmpty(),
                    author = mediaMetadata.author?.toString().orEmpty(),
                    description = mediaMetadata.description?.toString().orEmpty(),
                    artwork = mediaMetadata.artworkUri
                )
                onChangeMetadata(metadata)
            }
        }

        player?.addListener(listener)

        player?.let(::updateState)

        onDispose {
            player?.removeListener(listener)
        }
    }
}