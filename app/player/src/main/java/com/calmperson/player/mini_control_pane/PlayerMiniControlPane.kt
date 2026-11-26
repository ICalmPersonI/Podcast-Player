package com.calmperson.player.mini_control_pane

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.media3.common.Player
import androidx.media3.ui.compose.material3.indicator.LinearProgressIndicator
import com.calmperson.player.PlayerMetadata
import com.calmperson.player.PlayerState
import com.calmperson.typography.AsyncImage
import com.calmperson.typography.theme.Dimens
import com.calmperson.typography.R.drawable
import com.calmperson.typography.R.string
import com.calmperson.typography.toAndroidUri

@Composable
fun PlayerMiniControlPane(
    modifier: Modifier = Modifier,
    state: PlayerState,
    metadata: PlayerMetadata,
    player: Player?,
    navigateToPlayerControlScreen: () -> Unit
) {
    Column(
        modifier = modifier
    ) {
        when (state) {
            PlayerState.Idle -> return
            is PlayerState.Preparing -> {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.secondary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                )
            }

            is PlayerState.Paused,
            is PlayerState.Playing -> {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth(),
                    player = player
                )
            }
        }

        ListItem(
            modifier = Modifier.clickable { navigateToPlayerControlScreen.invoke() },
            leadingContent = {
                AsyncImage(
                    modifier = Modifier
                        .size(Dimens.IconSizeS),
                    imageUrl = metadata.artworkUrl?.toAndroidUri()
                )
            },
            headlineContent = {
                Text(
                    modifier = Modifier.wrapContentSize(),
                    text = metadata.title ?: stringResource(string.unknown),
                    style = MaterialTheme.typography.titleMedium,
                    overflow = TextOverflow.Ellipsis,
                    maxLines = 1
                )
            },
            supportingContent = {
                Text(
                    modifier = Modifier.wrapContentSize(),
                    text = metadata.author ?: stringResource(string.unknown),
                    style = MaterialTheme.typography.bodySmall,
                    overflow = TextOverflow.Ellipsis,
                    maxLines = 1
                )
            },
            trailingContent = {
                ControlButtons(
                    modifier = Modifier.wrapContentWidth(),
                    isPlaying = state is PlayerState.Playing,
                    isEnabled = player != null && (state is PlayerState.Paused || state is PlayerState.Playing),
                    player = player
                )
            }
        )

    }
}

@Composable
private fun ControlButtons(
    modifier: Modifier,
    isPlaying: Boolean,
    isEnabled: Boolean,
    player: Player?
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(Dimens.SpacingInternal)
    ) {
        IconButton(
            onClick = { player?.seekToPreviousMediaItem() },
            enabled = isEnabled
        ) {
            Icon(
                modifier = Modifier.fillMaxSize(0.70f),
                painter = painterResource(drawable.step_backward),
                contentDescription = stringResource(string.previous_episode)
            )
        }
        IconButton(
            onClick = { if (isPlaying) player?.pause() else player?.play() },
            enabled = isEnabled
        ) {
            Icon(
                modifier = Modifier.fillMaxSize(0.9f),
                painter = painterResource(if (isPlaying) drawable.pause else drawable.play),
                contentDescription = stringResource(if (isPlaying) string.pause_episode else string.play_episode)
            )
        }
        IconButton(
            onClick = { player?.seekToNextMediaItem() },
            enabled = isEnabled
        ) {
            Icon(
                modifier = Modifier.fillMaxSize(0.70f),
                painter = painterResource(drawable.step_forward),
                contentDescription = stringResource(string.next_episode)
            )
        }
    }
}