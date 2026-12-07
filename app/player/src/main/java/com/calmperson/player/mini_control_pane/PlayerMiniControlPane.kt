package com.calmperson.player.mini_control_pane

import androidx.annotation.OptIn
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.ui.compose.material3.indicator.LinearProgressIndicator
import com.calmperson.player.PlayerMediaMetadata
import com.calmperson.player.PlayerState
import com.calmperson.player.mini_control_pane.PlayerMiniControlPaneTestTag.PLAYING_PROGRESS_BAR
import com.calmperson.player.mini_control_pane.PlayerMiniControlPaneTestTag.PLAY_PAUSE_BUTTON
import com.calmperson.player.mini_control_pane.PlayerMiniControlPaneTestTag.PREPARING_PROGRESS_BAR
import com.calmperson.player.mini_control_pane.PlayerMiniControlPaneTestTag.ROOT
import com.calmperson.player.mini_control_pane.PlayerMiniControlPaneTestTag.STEP_BACKWARD_BUTTON
import com.calmperson.player.mini_control_pane.PlayerMiniControlPaneTestTag.STEP_FORWARD_BUTTON
import com.calmperson.typography.AsyncImage
import com.calmperson.typography.theme.Dimens
import com.calmperson.typography.R.drawable
import com.calmperson.typography.R.string
import com.calmperson.typography.toAndroidUri

internal object PlayerMiniControlPaneTestTag {
    private const val PREFIX = "player_mini_control_pane"

    const val ROOT = "${PREFIX}_root"

    const val PREPARING_PROGRESS_BAR = "${PREFIX}_preparing_progress_bar"
    const val PLAYING_PROGRESS_BAR = "${PREFIX}_playing_progress_bar"

    const val STEP_BACKWARD_BUTTON = "${PREFIX}_step_backward_button"
    const val STEP_FORWARD_BUTTON = "${PREFIX}_step_forward_button"
    const val PLAY_PAUSE_BUTTON = "${PREFIX}_play_pause_button"
}

@OptIn(UnstableApi::class)
@Composable
fun PlayerMiniControlPane(
    modifier: Modifier = Modifier,
    playerMediaMetadata: PlayerMediaMetadata,
    playerState: PlayerState,
    player: Player?,
    navigateToPlayerControlScreen: () -> Unit
) {

    Column(
        modifier = modifier
            .clickable { navigateToPlayerControlScreen.invoke() }
            .testTag(ROOT)
    ) {
        when (playerState) {
            PlayerState.Idle,
            PlayerState.Preparing -> {
                LinearProgressIndicator(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag(PREPARING_PROGRESS_BAR),
                    color = MaterialTheme.colorScheme.secondary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                )
            }

            is PlayerState.Ready -> {
                LinearProgressIndicator(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag(PLAYING_PROGRESS_BAR),
                    player = player
                )
            }
        }

        ListItem(
            modifier = Modifier,
            leadingContent = {
                AsyncImage(
                    modifier = Modifier.size(Dimens.IconSizeS),
                    imageUrl = playerMediaMetadata.artworkUrl?.toAndroidUri()
                )
            },
            headlineContent = {
                Text(
                    modifier = Modifier.wrapContentSize(),
                    text = playerMediaMetadata.title,
                    style = MaterialTheme.typography.titleMedium,
                    overflow = TextOverflow.Ellipsis,
                    maxLines = 1
                )
            },
            supportingContent = {
                Text(
                    modifier = Modifier.wrapContentSize(),
                    text = playerMediaMetadata.author,
                    style = MaterialTheme.typography.bodySmall,
                    overflow = TextOverflow.Ellipsis,
                    maxLines = 1
                )
            },
            trailingContent = {
                ControlButtons(
                    modifier = Modifier.wrapContentWidth(),
                    isEnabled = playerState is PlayerState.Ready,
                    isPlaying = playerState is PlayerState.Playing,
                    player = player
                )
            }
        )

    }
}

@Composable
private fun ControlButtons(
    modifier: Modifier,
    isEnabled: Boolean,
    isPlaying: Boolean,
    player: Player?
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(Dimens.SpacingInternal)
    ) {
        IconButton(
            modifier = Modifier.testTag(STEP_BACKWARD_BUTTON),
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
            modifier = Modifier.testTag(PLAY_PAUSE_BUTTON),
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
            modifier = Modifier.testTag(STEP_FORWARD_BUTTON),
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