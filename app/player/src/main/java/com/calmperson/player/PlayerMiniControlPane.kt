package com.calmperson.player

import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.media3.common.Player
import androidx.media3.ui.compose.material3.indicator.LinearProgressIndicator
import coil3.compose.SubcomposeAsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.calmperson.typography.theme.Dimens
import com.calmperson.typography.R.drawable
import com.calmperson.typography.R.string
import com.calmperson.typography.ShimmerBox

@Composable
fun PlayerMiniControlPane(
    modifier: Modifier = Modifier,
    state: PlayerState,
    metadata: PlayerMetadata,
    player: Player,
    onClick: () -> Unit = { }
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

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight()
        ) {
            when (metadata) {
                is PlayerMetadata.Data -> PlayerMetadata(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onClick.invoke() },
                    metadata = metadata
                )

                PlayerMetadata.Empty -> PlayerMetadataPlaceholder(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onClick.invoke() }
                )
            }

            ControlButtons(
                modifier = Modifier
                    .wrapContentWidth()
                    .align(Alignment.CenterVertically),
                isPlaying = state is PlayerState.Playing,
                isEnabled = state is PlayerState.Paused || state is PlayerState.Playing,
                player = player
            )
        }

    }
}


@Composable
private fun PlayerMetadata(
    modifier: Modifier = Modifier,
    metadata: PlayerMetadata.Data,
) {
    val context = LocalContext.current

    ListItem(
        modifier = modifier,
        leadingContent = {
            SubcomposeAsyncImage(
                modifier = Modifier
                    .size(45.dp)
                    .clip(RoundedCornerShape(Dimens.RadiusM)),
                model = ImageRequest.Builder(context)
                    .data(metadata.artwork)
                    .crossfade(true)
                    .build(),
                loading = { ShimmerBox() },
                error = {
                    Image(
                        painter = painterResource(drawable.no_image),
                        contentDescription = stringResource(com.calmperson.typography.R.string.no_image),
                        colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.onSurface)
                    )
                },
                onError = { state ->
                    Log.e("CoilError", "Error loading image", state.result.throwable)
                },
                contentScale = ContentScale.Crop,
                contentDescription = stringResource(string.episode_artwork),
            )
        },
        headlineContent = {
            Text(
                modifier = Modifier.wrapContentSize(),
                text = metadata.title,
                style = MaterialTheme.typography.titleMedium,
                overflow = TextOverflow.Ellipsis,
                maxLines = 1
            )
        },
        supportingContent = {
            Text(
                modifier = Modifier.wrapContentSize(),
                text = metadata.author,
                style = MaterialTheme.typography.bodySmall,
                overflow = TextOverflow.Ellipsis,
                maxLines = 1
            )
        }
    )
}

@Composable
private fun PlayerMetadataPlaceholder(
    modifier: Modifier = Modifier,
) {
    ListItem(
        modifier = modifier,
        leadingContent = {
            ShimmerBox(
                modifier = Modifier
                    .size(45.dp)
                    .clip(RoundedCornerShape(Dimens.RadiusM))
            )
        },
        headlineContent = {
            TextPlaceholder(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 4.dp)
                    .clip(RoundedCornerShape(Dimens.RadiusS)),
                textStyle = MaterialTheme.typography.titleMedium,
            )
        },
        supportingContent = {
            TextPlaceholder(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(Dimens.RadiusS)),
                textStyle = MaterialTheme.typography.bodySmall
            )
        }
    )
}

@Composable
private fun TextPlaceholder(
    modifier: Modifier,
    textStyle: TextStyle
) {
    val density = LocalDensity.current
    val textMeasurer = rememberTextMeasurer()

    val height = remember(textStyle) {
        val layoutResult = textMeasurer.measure(
            text = "Text",
            style = textStyle,
            maxLines = 1
        )
        with(density) { layoutResult.size.height.toDp() }
    }

    ShimmerBox(modifier = modifier.height(height))
}

@Composable
private fun ControlButtons(
    modifier: Modifier,
    isPlaying: Boolean,
    isEnabled: Boolean,
    player: Player
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(Dimens.SpacingInternal)
    ) {
        IconButton(
            onClick = { player.seekToPreviousMediaItem() },
            enabled = isEnabled
        ) {
            Icon(
                modifier = Modifier.fillMaxSize(0.70f),
                painter = painterResource(drawable.step_backward),
                contentDescription = null
            )
        }
        IconButton(
            onClick = { if (player.isPlaying) player.pause() else player.play() },
            enabled = isEnabled
        ) {
            Icon(
                modifier = Modifier.fillMaxSize(0.9f),
                painter = painterResource(if (isPlaying) drawable.pause else drawable.play),
                contentDescription = null
            )
        }
        IconButton(
            onClick = { player.seekToNextMediaItem() },
            enabled = isEnabled
        ) {
            Icon(
                modifier = Modifier.fillMaxSize(0.70f),
                painter = painterResource(drawable.step_forward),
                contentDescription = null
            )
        }
    }
}