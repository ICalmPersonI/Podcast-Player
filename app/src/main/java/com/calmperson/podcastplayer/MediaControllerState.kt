package com.calmperson.podcastplayer

import android.net.Uri
import androidx.annotation.OptIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import com.calmperson.player.PlayerState

sealed interface MediaControllerState {
    object Idle : MediaControllerState
    object Preparing : MediaControllerState
    data class Ready(
        val title: String,
        val author: String,
        val description: String,
        val artwork: Uri?,
        val isPlaying: Boolean,
        val duration: Long
    ) : MediaControllerState
}

fun MediaControllerState.Ready.toPlayerState(): PlayerState {
    return PlayerState(
        title = title,
        author = author,
        description = description,
        artwork = artwork,
        isPlaying = isPlaying,
        duration = duration,
    )
}

@OptIn(UnstableApi::class)
@Composable
fun MediaControllerStateListener(
    player: Player?,
    onStateChange: (MediaControllerState) -> Unit
) {
    DisposableEffect(player) {
        fun updateState(player: Player) {
            if (player.currentMediaItem == null) {
                onStateChange.invoke(MediaControllerState.Idle)
                return
            }
            if (player.isLoading) {
                onStateChange.invoke(MediaControllerState.Preparing)
                return
            }

            val metadata = player.mediaMetadata

            onStateChange.invoke(
                MediaControllerState.Ready(
                    title = metadata.title?.toString().orEmpty(),
                    author = metadata.author?.toString().orEmpty(),
                    description = metadata.description?.toString().orEmpty(),
                    artwork = metadata.artworkUri,
                    isPlaying = player.isPlaying,
                    duration = player.duration
                )
            )
        }

        val listener = object : Player.Listener {
            @OptIn(UnstableApi::class)
            override fun onEvents(
                player: Player,
                events: Player.Events
            ) {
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