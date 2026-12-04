package com.calmperson.player.player_control_screen

import android.content.Context
import android.text.Html
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderColors
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.common.C
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.ui.compose.indicators.ProgressIndicator
import androidx.media3.ui.compose.indicators.TimeText
import com.calmperson.player.PlayerState
import com.calmperson.player.player_control_screen.PlayerControlScreenTestTag.HEADER
import com.calmperson.player.player_control_screen.PlayerControlScreenTestTag.LIKE_BUTTON
import com.calmperson.player.player_control_screen.PlayerControlScreenTestTag.MAIN_CONTENT
import com.calmperson.player.player_control_screen.PlayerControlScreenTestTag.NETWORK_ERROR_PLACEHOLDER
import com.calmperson.player.player_control_screen.PlayerControlScreenTestTag.PLAYING_PROGRESS_BAR
import com.calmperson.player.player_control_screen.PlayerControlScreenTestTag.PLAY_PAUSE_BUTTON
import com.calmperson.player.player_control_screen.PlayerControlScreenTestTag.POP_BACKSTACK_BUTTON
import com.calmperson.player.player_control_screen.PlayerControlScreenTestTag.PREPARING_PROGRESS_BAR
import com.calmperson.player.player_control_screen.PlayerControlScreenTestTag.PROGRESS_BAR
import com.calmperson.player.player_control_screen.PlayerControlScreenTestTag.STEP_BACKWARD_BUTTON
import com.calmperson.player.player_control_screen.PlayerControlScreenTestTag.STEP_FORWARD_BUTTON
import com.calmperson.podcast_index.api.NetworkError
import com.calmperson.typography.AsyncImage
import com.calmperson.typography.CollapsingHeaderLayout
import com.calmperson.typography.NetworkErrorPlaceholder
import com.calmperson.typography.R.drawable
import com.calmperson.typography.R.string
import com.calmperson.typography.UiState
import com.calmperson.typography.theme.Dimens
import com.calmperson.typography.toAndroidUri
import kotlinx.coroutines.CoroutineScope
import java.net.URI
import kotlin.time.Duration.Companion.milliseconds

internal object PlayerControlScreenTestTag {
    private const val PREFIX = "player_control_screen"

    const val PROGRESS_BAR = "${PREFIX}_progress_bar"
    const val NETWORK_ERROR_PLACEHOLDER = "${PREFIX}_network_error_placeholder"
    const val MAIN_CONTENT = "${PREFIX}_main_content"
    const val POP_BACKSTACK_BUTTON = "${PREFIX}_pop_backstack_button"

    const val HEADER = "${PREFIX}_header"

    const val PREPARING_PROGRESS_BAR = "${PREFIX}_preparing_progress_bar"
    const val PLAYING_PROGRESS_BAR = "${PREFIX}_playing_progress_bar"

    const val STEP_BACKWARD_BUTTON = "${PREFIX}_step_backward_button"
    const val STEP_FORWARD_BUTTON = "${PREFIX}_step_forward_button"
    const val PLAY_PAUSE_BUTTON = "${PREFIX}_play_pause_button"
    const val LIKE_BUTTON = "${PREFIX}_like_button"
}

@Composable
private fun TopAppBar(
    modifier: Modifier = Modifier,
    popBackStack: () -> Unit
) {
    Box(
        modifier = modifier,
    ) {
        IconButton(
            modifier = Modifier
                .size(Dimens.MinClickableItemSize)
                .background(
                    MaterialTheme.colorScheme.surfaceContainerHighest,
                    shape = CircleShape
                ).align(Alignment.CenterStart)
                .testTag(POP_BACKSTACK_BUTTON),
            onClick = popBackStack
        ) {
            Icon(
                modifier = Modifier.size(Dimens.MinClickableItemSize / 2),
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = stringResource(string.return_back)
            )
        }
    }
}

@Composable
fun PlayerControlScreen(
    modifier: Modifier = Modifier,
    episodeId: Long,
    playerState: PlayerState,
    player: Player?,
    navigateToFeedView: (feedId: Long) -> Unit,
    popBackStack: () -> Unit,
    viewModel: PlayerControlScreenViewModel = hiltViewModel<PlayerControlScreenViewModel, PlayerControlScreenViewModel.Factory>(
        creationCallback = { factory -> factory.create(episodeId) }
    )
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val isLiked by viewModel.isLiked.collectAsStateWithLifecycle()

    val context = LocalContext.current
    Box(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .background(MaterialTheme.colorScheme.surface)
    ) {
        when (state) {
            UiState.Idle,
            UiState.Loading -> {
                CircularProgressIndicator(
                    modifier = Modifier
                        .size(Dimens.IconSizeL)
                        .align(Alignment.Center)
                        .testTag(PROGRESS_BAR)
                )
            }

            is UiState.Error -> {
                NetworkErrorPlaceholder(
                    modifier = Modifier.testTag(NETWORK_ERROR_PLACEHOLDER),
                    error = (state as UiState.Error<NetworkError>).error,
                    onRetry = { viewModel.updateState() }
                )
            }

            is UiState.Success<*> -> {
                val state = (state as UiState.Success<PlayerControlScreenState>).data

                val headerPaddingLeft = Dimens.SpacingSurface + Dimens.MinClickableItemSize + Dimens.SpacingContent
                val headerPaddingRight = Dimens.SpacingSurface + Dimens.MinClickableItemSize + Dimens.SpacingContent

                CollapsingHeaderLayout(
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag(MAIN_CONTENT),
                    header = {
                        Header(
                            modifier = Modifier.padding(
                                top = Dimens.SpacingContent,
                                start = headerPaddingLeft,
                                end = headerPaddingRight
                            ).clickable { navigateToFeedView.invoke(state.feedId) }
                                .testTag(HEADER),
                            artworkUrl = state.artworkUrl
                        )
                    },
                    body = {
                        Body(
                            modifier = Modifier
                                .fillMaxWidth()
                                .wrapContentHeight()
                                .background(color = MaterialTheme.colorScheme.surface),
                            headerPaddingLeft = headerPaddingLeft,
                            headerPaddingRight = headerPaddingRight,
                            state = state,
                            isLiked = isLiked,
                            onLike = {
                                viewModel.like(state)
                                Toast.makeText(context, string.liked, Toast.LENGTH_SHORT).show()
                            },
                            onUnlike = {
                                viewModel.unlike(state)
                                Toast.makeText(context, string.unliked, Toast.LENGTH_SHORT).show()
                            },
                            player = player,
                            playerState = playerState
                        )
                    },
                    footer = {
                        Footer(
                            modifier = Modifier
                                .fillMaxWidth()
                                .wrapContentHeight()
                                .padding(horizontal = Dimens.SpacingSurface)
                                .background(MaterialTheme.colorScheme.surface),
                            episodeDescription = buildAnnotatedString {
                                append(Html.fromHtml(state.description, Html.FROM_HTML_MODE_COMPACT).toString())
                            }
                        )
                    }
                )
            }
        }
        TopAppBar(
            modifier = Modifier.fillMaxWidth()
                .statusBarsPadding()
                .padding(Dimens.SpacingSurface)
                .align(Alignment.TopCenter),
            popBackStack = popBackStack
        )
    }

}

@Composable
private fun Header(
    modifier: Modifier = Modifier,
    artworkUrl: URI?
) {
    AsyncImage(
        modifier = modifier,
        imageUrl = artworkUrl?.toAndroidUri()
    )
}

@Composable
private fun Body(
    modifier: Modifier = Modifier,
    headerPaddingLeft: Dp,
    headerPaddingRight: Dp,
    state: PlayerControlScreenState,
    isLiked: Boolean,
    onLike: () -> Unit,
    onUnlike: () -> Unit,
    playerState: PlayerState,
    player: Player?
) {
    val context = LocalContext.current

    Column(
        modifier = modifier
    ) {
        Spacer(modifier = Modifier.height(Dimens.SpacingContent))
        Column(
            modifier = Modifier.padding(
                start = headerPaddingLeft,
                end = headerPaddingRight
            )
        ) {
            Text(
                modifier = Modifier.wrapContentSize(),
                text = state.title,
                style = MaterialTheme.typography.titleLarge,
                overflow = TextOverflow.Ellipsis,
                maxLines = 2
            )
            Text(
                modifier = Modifier.wrapContentSize(),
                text = state.author,
                style = MaterialTheme.typography.bodyMedium,
                overflow = TextOverflow.Ellipsis,
                maxLines = 1
            )
        }
        Spacer(modifier = Modifier.height(Dimens.SpacingContent))
        ProgressSliderPane(
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight()
                .padding(horizontal = Dimens.SpacingSurface),
            playerState = playerState,
            player = player
        )
        ControlButtons(
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight()
                .padding(horizontal = Dimens.SpacingSurface),
            context = context,
            isLiked = isLiked,
            isEnabled = playerState is PlayerState.Ready,
            isPlaying = playerState is PlayerState.Playing,
            player = player,
            onLikeButtonClick = {
                if (isLiked) onUnlike() else onLike()
            }
        )
        Spacer(modifier = Modifier.height(Dimens.SpacingContent))
        Text(
            modifier = Modifier
                .padding(horizontal = Dimens.SpacingSurface),
            text = stringResource(string.description),
            style = MaterialTheme.typography.titleLarge,
            overflow = TextOverflow.Ellipsis,
            maxLines = 1
        )
        Spacer(modifier = Modifier.height(Dimens.SpacingContent))
    }
}

@Composable
private fun Footer(
    modifier: Modifier = Modifier,
    episodeDescription: AnnotatedString
) {
    val scrollState = rememberScrollState()
    Column(
        modifier = modifier.verticalScroll(scrollState)
    ) {
        Text(
            text = episodeDescription,
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

@androidx.annotation.OptIn(UnstableApi::class)
@Composable
private fun ProgressSliderPane(
    modifier: Modifier,
    playerState: PlayerState,
    player: Player?
) {
    val locale = LocalLocale.current.platformLocale

    val duration = if (player?.duration != C.TIME_UNSET) (player?.duration ?: 0L) else 0L

    Column(
        modifier = modifier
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
                ProgressSlider(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag(PLAYING_PROGRESS_BAR),
                    player = player
                )
            }
        }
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
private fun ControlButtons(
    modifier: Modifier,
    context: Context,
    isLiked: Boolean,
    isEnabled: Boolean,
    isPlaying: Boolean,
    player: Player?,
    onLikeButtonClick: () -> Unit
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        val toastText = stringResource(string.toast_feature_coming_soon)
        IconButton(
            modifier = Modifier.size(Dimens.IconSizeS),
            onClick = { Toast.makeText(context, toastText, Toast.LENGTH_LONG).show() }
        ) {
            Icon(
                modifier = Modifier.size(Dimens.IconSizeS / 2),
                imageVector = Icons.Default.Menu,
                contentDescription = stringResource(string.more_options)
            )
        }
        IconButton(
            modifier = Modifier.size(Dimens.IconSizeM).testTag(STEP_BACKWARD_BUTTON),
            onClick = { player?.seekToPreviousMediaItem() },
            enabled = isEnabled
        ) {
            Icon(
                modifier = Modifier.size(Dimens.IconSizeM * 0.75f),
                painter = painterResource(drawable.step_backward),
                contentDescription = stringResource(string.previous_episode)
            )
        }

        IconButton(
            modifier = Modifier
                .size(Dimens.IconSizeL)
                .background(MaterialTheme.colorScheme.surfaceContainerHighest, shape = CircleShape)
                .testTag(PLAY_PAUSE_BUTTON),
            onClick = { if (isPlaying) player?.pause() else player?.play() },
            enabled = isEnabled,
        ) {
            Icon(
                modifier = Modifier.size(Dimens.IconSizeL * 0.75f),
                painter = painterResource(if (isPlaying) drawable.pause else drawable.play),
                contentDescription = stringResource(if (isPlaying) string.pause_episode else string.play_episode)
            )
        }
        IconButton(
            modifier = Modifier.size(Dimens.IconSizeM).testTag(STEP_FORWARD_BUTTON),
            onClick = { player?.seekToNextMediaItem() },
            enabled = isEnabled
        ) {
            Icon(
                modifier = Modifier.size(Dimens.IconSizeM * 0.75f),
                painter = painterResource(drawable.step_forward),
                contentDescription = stringResource(string.next_episode)
            )
        }
        IconButton(
            modifier = Modifier.size(Dimens.IconSizeS).testTag(LIKE_BUTTON),
            onClick = onLikeButtonClick
        ) {
            Icon(
                modifier = Modifier.size(Dimens.IconSizeS / 2),
                imageVector = if (isLiked) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                contentDescription = stringResource(if (isLiked) string.unlike_episode else string.like_episode)
            )
        }
    }
}

/**
 * I took the implementation of [androidx.media3.ui.compose.material3.indicator.ProgressSlider]
 * and customized it for my purposes.
 */
@androidx.annotation.OptIn(UnstableApi::class)
@Composable
private fun ProgressSlider(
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

        @OptIn(ExperimentalMaterial3Api::class)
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
                        .size(Dimens.IconSizeS / 2)
                        .background(MaterialTheme.colorScheme.primary, shape = CircleShape)
                )
            },
            track = { currentSliderState ->
                SliderDefaults.Track(
                    sliderState = currentSliderState,
                    thumbTrackGapSize = 0.dp,
                    modifier = Modifier.height(Dimens.StrokeWidthM),
                    drawStopIndicator = null
                )
            }
        )
    }
}