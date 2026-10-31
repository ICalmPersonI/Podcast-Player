package com.calmperson.player

import android.text.Html
import android.util.Log
import androidx.annotation.OptIn
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderColors
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.media3.common.C
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.ui.compose.indicators.ProgressIndicator
import androidx.media3.ui.compose.indicators.TimeText
import coil3.compose.SubcomposeAsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.calmperson.typography.ShimmerBox
import com.calmperson.typography.R.drawable
import com.calmperson.typography.R.string
import com.calmperson.typography.theme.Dimens
import kotlinx.coroutines.CoroutineScope
import kotlin.time.Duration.Companion.milliseconds


@OptIn(UnstableApi::class)
@Composable
fun PlayerControlScreen(
    modifier: Modifier = Modifier,
    state: PlayerState,
    metadata: PlayerMetadata,
    player: Player
) {
    BoxWithConstraints(
        modifier = modifier
    ) {
        val mainContentHeight = maxHeight * 0.9f

        val scrollState = rememberScrollState()
        Column(
            modifier = Modifier.verticalScroll(scrollState)
        ) {
            Column(
                modifier = Modifier.height(mainContentHeight)
            ) {
                Header(
                    modifier = Modifier
                        .fillMaxWidth()
                        .fillMaxHeight(0.65f),
                    metadata = metadata
                )

                Spacer(modifier = Modifier.height(Dimens.SpacingContent))

                ProgressSliderPane(
                    modifier = Modifier
                        .fillMaxWidth()
                        .wrapContentHeight(),
                    state = state,
                    player = player
                )

                Spacer(modifier = Modifier.height(Dimens.SpacingContent))

                ControlButtons(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    isPlaying = state is PlayerState.Playing,
                    isEnabled = state is PlayerState.Paused || state is PlayerState.Playing,
                    player = player
                )
            }

            Spacer(modifier = Modifier.height(Dimens.SpacingContent))

            Surface(
                modifier = Modifier
                    .wrapContentHeight()
                    .padding(Dimens.SpacingSurface),
                shape = RoundedCornerShape(Dimens.RadiusM),
                tonalElevation = 2.dp,
                shadowElevation = 4.dp
            ) {
                Column(
                    modifier = Modifier.padding(Dimens.SpacingContent)
                ) {
                    Text(
                        modifier = Modifier.padding(bottom = Dimens.SpacingContent),
                        text = stringResource(string.description),
                        style = MaterialTheme.typography.titleLarge,
                        overflow = TextOverflow.Ellipsis,
                        maxLines = 1
                    )
                    val description = metadata.description?.let { html ->
                        buildAnnotatedString {
                            append(Html.fromHtml(html, Html.FROM_HTML_MODE_COMPACT).toString())
                        }
                    } ?: stringResource(string.unknown)
                    Text(
                        text = description.toString(),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }

            }

        }

    }
}


@OptIn(UnstableApi::class)
@Composable
fun ProgressSliderPane(
    modifier: Modifier,
    state: PlayerState,
    player: Player
) {
    val locale = LocalLocale.current.platformLocale

    var duration by remember { mutableLongStateOf(0L) }
    LaunchedEffect(state) {
        duration = if (player.duration != C.TIME_UNSET) player.duration else 0L
    }

    Column(
        modifier = modifier
    ) {
        ProgressSlider(
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight(),
            player = player
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {

            fun formatDuration(duration: Long): String {
                return duration.milliseconds.toComponents { hours, minutes, seconds, _ ->
                    String.format(locale, "%02d:%02d:%02d", hours, minutes, seconds)
                }
            }

            TimeText(player = player) {
                Text(
                    text = formatDuration(currentPositionMs),
                    style = MaterialTheme.typography.bodyMedium,
                    overflow = TextOverflow.Ellipsis,
                    maxLines = 1
                )
            }
            Text(
                text = formatDuration(duration),
                style = MaterialTheme.typography.bodyMedium,
                overflow = TextOverflow.Ellipsis,
                maxLines = 1
            )
        }
    }
}

@Composable
fun Header(
    modifier: Modifier,
    metadata: PlayerMetadata,
) {
    val context = LocalContext.current

    Column(
        modifier = modifier,
    ) {
        SubcomposeAsyncImage(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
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
            contentDescription = stringResource(string.podcast_artwork),
        )
        Text(
            modifier = Modifier
                .padding(top = Dimens.SpacingContent)
                .wrapContentSize(),
            text = metadata.title ?: stringResource(string.unknown),
            style = MaterialTheme.typography.titleLarge,
            overflow = TextOverflow.Ellipsis,
            maxLines = 2
        )
        Text(
            modifier = Modifier
                .padding(top = Dimens.SpacingInternal)
                .wrapContentSize(),
            text = metadata.author ?: stringResource(string.unknown),
            style = MaterialTheme.typography.bodyMedium,
            overflow = TextOverflow.Ellipsis,
            maxLines = 1
        )
    }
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
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            modifier = Modifier.size(52.dp),
            onClick = { player.seekToPreviousMediaItem() },
            enabled = isEnabled
        ) {
            Icon(
                modifier = Modifier.size(45.dp),
                painter = painterResource(drawable.step_backward),
                contentDescription = null
            )
        }
        IconButton(
            modifier = Modifier
                .size(84.dp)
                .background(MaterialTheme.colorScheme.surfaceContainerHighest, shape = CircleShape),
            onClick = { if (player.isPlaying) player.pause() else player.play() },
            enabled = isEnabled,
        ) {
            Icon(
                modifier = Modifier.size(64.dp),
                painter = painterResource(if (isPlaying) drawable.pause else drawable.play),
                contentDescription = null
            )
        }
        IconButton(
            modifier = Modifier.size(52.dp),
            onClick = { player.seekToNextMediaItem() },
            enabled = isEnabled
        ) {
            Icon(
                modifier = Modifier.size(45.dp),
                painter = painterResource(drawable.step_forward),
                contentDescription = null
            )
        }
    }
}

/**
 * I took the implementation of [androidx.media3.ui.compose.material3.indicator.ProgressSlider]
 * and customized it for my purposes.
 */
@OptIn(UnstableApi::class)
@Composable
fun ProgressSlider(
    player: Player?,
    modifier: Modifier = Modifier,
    onValueChange: ((Float) -> Unit)? = null,
    onValueChangeFinished: (() -> Unit)? = null,
    scope: CoroutineScope = rememberCoroutineScope(),
    colors: SliderColors = SliderDefaults.colors(),
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
) {
    var sliderWidthPx by remember { mutableIntStateOf(0) }
    ProgressIndicator(player, totalTickCount = sliderWidthPx, scope) {
        var isDragging by remember { mutableStateOf(false) }
        var seekPosition by remember { mutableFloatStateOf(0f) }

        @kotlin.OptIn(ExperimentalMaterial3Api::class)
        Slider(
            value = if (isDragging) seekPosition else currentPositionProgress,
            onValueChange = {
                isDragging = true
                seekPosition = it
                onValueChange?.invoke(it)
            },
            onValueChangeFinished = {
                updateCurrentPositionProgress(seekPosition)
                isDragging = false
                onValueChangeFinished?.invoke()
            },
            // Beware the order: This measurement will happen first and it is unaware of any final size
            // changes made by the subsequent modifier of Material3 Slider. This means that the correct
            // number of pixels will be fed into ProgressStateWithTickCount class because those pixels
            // will actually represent the visible and draggable Track. The final size of ProgressSlider
            // might end up larger due to application of padding (minimumInteractiveComponentSize), but
            // that should not affect the position update interval.
            modifier = modifier.onSizeChanged { (w, _) -> sliderWidthPx = w },
            enabled = changingProgressEnabled,
            colors = colors,
            interactionSource = interactionSource,
            thumb = {
                Box(
                    modifier = Modifier
                        .size(16.dp)
                        .background(MaterialTheme.colorScheme.primary, shape = CircleShape)
                )
            },
            track = { currentSliderState ->
                SliderDefaults.Track(
                    sliderState = currentSliderState,
                    thumbTrackGapSize = 0.dp,
                    modifier = Modifier.height(2.dp),
                    drawStopIndicator = null
                )
            }
        )
    }
}