package com.calmperson.player.player_control_screen

import android.content.Context
import android.net.Uri
import android.text.Html
import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderColors
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.common.C
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.ui.compose.indicators.ProgressIndicator
import androidx.media3.ui.compose.indicators.TimeText
import coil3.compose.SubcomposeAsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.calmperson.player.PlayerState
import com.calmperson.typography.NetworkError
import com.calmperson.typography.R
import com.calmperson.typography.ShimmerBox
import com.calmperson.typography.R.drawable
import com.calmperson.typography.R.string
import com.calmperson.typography.UiState
import com.calmperson.typography.theme.Dimens
import kotlinx.coroutines.CoroutineScope
import kotlin.OptIn
import kotlin.time.Duration.Companion.milliseconds

private fun Modifier.parallaxLayoutModifier(state: LazyListState, rate: Int): Modifier {
    return layout { measurable, constraints ->
        val placeable = measurable.measure(constraints)
        val scrollOffset = if (state.firstVisibleItemIndex == 0) state.firstVisibleItemScrollOffset else 0
        val height = if (rate > 0) scrollOffset / rate else scrollOffset

        layout(placeable.width, placeable.height) {
            placeable.place(0, height)
        }
    }
}

private fun Modifier.headerFadeModifier(state: LazyListState, headerHeightPx: Float): Modifier {
    return graphicsLayer {
        val scrollOffset = if (state.firstVisibleItemIndex == 0) {
            state.firstVisibleItemScrollOffset.toFloat()
        } else {
            headerHeightPx
        }
        alpha = (1f - (scrollOffset / headerHeightPx)).coerceIn(0f, 1f)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TopAppBar(
    modifier: Modifier = Modifier,
    popBackStack: () -> Unit
) {
    TopAppBar(
        modifier = modifier.fillMaxWidth(),
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Color.Transparent,
            scrolledContainerColor = Color.Transparent
        ),
        title = {},
        navigationIcon = {
            IconButton(
                modifier = Modifier
                    .padding(start = Dimens.SpacingInternal)
                    .size(Dimens.MinClickableItemSize)
                    .background(
                        MaterialTheme.colorScheme.surfaceContainerHighest,
                        shape = CircleShape
                    ),
                onClick = popBackStack
            ) {
                Icon(
                    modifier = Modifier.size(Dimens.MinClickableItemSize / 2),
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(R.string.return_back)
                )
            }
        }
    )
}


@Composable
fun PlayerControlScreen(
    modifier: Modifier = Modifier,
    playerState: PlayerState.WithMedia,
    player: Player,
    navigateToFeed: (feedId: Long) -> Unit,
    popBackStack: () -> Unit,
    viewModel: PlayerControlScreenViewModel = hiltViewModel(),
) {
    val episodeId = playerState.mediaId
    LaunchedEffect(episodeId) {
        viewModel.updateState(episodeId)
    }

    val uiState by viewModel.state.collectAsStateWithLifecycle()

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                popBackStack = popBackStack
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier.fillMaxSize().padding(
                top = 0.dp,
                start = innerPadding.calculateStartPadding(LayoutDirection.Ltr),
                end = innerPadding.calculateEndPadding(LayoutDirection.Ltr),
                bottom = innerPadding.calculateBottomPadding()
            ).consumeWindowInsets(innerPadding)
        ) {
            when (uiState) {
                UiState.Idle,
                UiState.Loading -> {
                    CircularProgressIndicator(
                        modifier = Modifier
                            .size(Dimens.IconSizeL)
                            .align(Alignment.Center)
                    )
                }

                is UiState.Error -> {
                    NetworkError(
                        modifier = Modifier
                            .wrapContentSize()
                            .padding(Dimens.SpacingSurface)
                            .align(Alignment.Center)
                    )
                }

                is UiState.Success<*> -> {
                    BoxWithConstraints(
                        modifier = Modifier.fillMaxSize().padding(
                            start = Dimens.SpacingSurface,
                            top = Dimens.SpacingSurface,
                            end = Dimens.SpacingSurface
                        ),
                    ) {
                        MainContent(
                            modifier = Modifier.fillMaxSize(),
                            height = this.maxHeight,
                            headerPaddingLeft = Dimens.MinClickableItemSize + Dimens.SpacingInternal,
                            headerPaddingRight = Dimens.MinClickableItemSize + Dimens.SpacingInternal,
                            uiState = (uiState as UiState.Success<PlayerControlScreenState>).data,
                            viewModel = viewModel,
                            playerState = playerState,
                            player = player,
                            navigateToFeed = navigateToFeed
                        )
                    }
                }
            }
        }
    }

}

@Composable
fun MainContent(
    modifier: Modifier,
    height: Dp,
    headerPaddingLeft: Dp,
    headerPaddingRight: Dp,
    uiState: PlayerControlScreenState,
    viewModel: PlayerControlScreenViewModel,
    playerState: PlayerState.WithMedia,
    player: Player,
    navigateToFeed: (feedId: Long) -> Unit
) {
    val isEpisodeLiked by viewModel.isLiked.collectAsStateWithLifecycle()

    val context = LocalContext.current

    val listState = rememberLazyListState()
    var headerHeightPx by remember { mutableFloatStateOf(0f) }

    var stickyHeaderHeightPx by remember { mutableFloatStateOf(0f) }
    val density = LocalDensity.current
    val stickyHeaderHeightDp = with(density) { stickyHeaderHeightPx.toDp() }

    LazyColumn(
        modifier = modifier,
        state = listState,
    ) {
        item {
            Header(
                modifier = Modifier.fillMaxWidth().height(height * 0.6f)
                    .padding(
                        top = Dimens.SpacingContent,
                        start = headerPaddingLeft,
                        end = headerPaddingRight
                    )
                    .onGloballyPositioned { coordinates ->
                        headerHeightPx = coordinates.size.height.toFloat()
                    }
                    .parallaxLayoutModifier(listState, 2)
                    .headerFadeModifier(listState, headerHeightPx)
                    .clickable { navigateToFeed.invoke(uiState.feedId) },
                artworkUrl = uiState.artworkUrl.toUri()
            )
        }

        stickyHeader {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentHeight()
                    .background(color = MaterialTheme.colorScheme.surface)
                    .onGloballyPositioned { coordinates ->
                        stickyHeaderHeightPx = coordinates.size.height.toFloat()
                    }
            ) {
                Column(
                    modifier = Modifier.padding(
                        top = Dimens.SpacingContent,
                        start = headerPaddingLeft,
                        end = headerPaddingRight
                    )
                ) {
                    Text(
                        modifier = Modifier.wrapContentSize(),
                        text = uiState.title,
                        style = MaterialTheme.typography.titleLarge,
                        overflow = TextOverflow.Ellipsis,
                        maxLines = 2
                    )
                    Text(
                        modifier = Modifier.wrapContentSize(),
                        text = uiState.author,
                        style = MaterialTheme.typography.bodyMedium,
                        overflow = TextOverflow.Ellipsis,
                        maxLines = 1
                    )
                }
                ProgressSliderPane(
                    modifier = Modifier
                        .fillMaxWidth()
                        .wrapContentHeight(),
                    state = playerState,
                    player = player
                )
                ControlButtons(
                    modifier = Modifier
                        .fillMaxWidth()
                        .wrapContentHeight(),
                    context = context,
                    isLiked = isEpisodeLiked,
                    isPlaying = playerState is PlayerState.Playing,
                    isEnabled = playerState is PlayerState.Paused || playerState is PlayerState.Playing,
                    player = player,
                    onLikeButtonClick = {
                        if (isEpisodeLiked) viewModel.unlike(uiState) else viewModel.like(uiState)
                    }
                )
                Spacer(modifier = Modifier.height(Dimens.SpacingContent))
                Text(
                    modifier = Modifier,
                    text = stringResource(string.description),
                    style = MaterialTheme.typography.titleLarge,
                    overflow = TextOverflow.Ellipsis,
                    maxLines = 1
                )
                Spacer(modifier = Modifier.height(Dimens.SpacingContent))
            }
        }

        item {
            Column(
                modifier = Modifier
                    .heightIn(min = height - stickyHeaderHeightDp)
                    .background(MaterialTheme.colorScheme.surface)
                    .fillMaxWidth()
            ) {
                val description = buildAnnotatedString {
                    append(Html.fromHtml(uiState.description, Html.FROM_HTML_MODE_COMPACT).toString())
                }
                Text(
                    text = description.toString(),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
    }
}


@androidx.annotation.OptIn(UnstableApi::class)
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
    artworkUrl: Uri?
) {
    val context = LocalContext.current

    SubcomposeAsyncImage(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Dimens.RadiusM)),
        model = ImageRequest.Builder(context)
            .data(artworkUrl)
            .crossfade(true)
            .build(),
        loading = { ShimmerBox() },
        error = {
            Image(
                painter = painterResource(drawable.no_image),
                contentDescription = stringResource(string.no_image),
                colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.onSurface)
            )
        },
        onError = { state ->
            Log.e("CoilError", "Error loading image", state.result.throwable)
        },
        contentScale = ContentScale.Crop,
        contentDescription = stringResource(string.podcast_artwork),
    )
}

@Composable
private fun ControlButtons(
    modifier: Modifier,
    context: Context,
    isLiked: Boolean,
    isPlaying: Boolean,
    isEnabled: Boolean,
    player: Player,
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
                contentDescription = null
            )
        }
        IconButton(
            modifier = Modifier.size(Dimens.IconSizeM),
            onClick = { player.seekToPreviousMediaItem() },
            enabled = isEnabled
        ) {
            Icon(
                modifier = Modifier.size(Dimens.IconSizeM * 0.75f),
                painter = painterResource(drawable.step_backward),
                contentDescription = null
            )
        }
        IconButton(
            modifier = Modifier
                .size(Dimens.IconSizeL)
                .background(MaterialTheme.colorScheme.surfaceContainerHighest, shape = CircleShape),
            onClick = { if (player.isPlaying) player.pause() else player.play() },
            enabled = isEnabled,
        ) {
            Icon(
                modifier = Modifier.size(Dimens.IconSizeL * 0.75f),
                painter = painterResource(if (isPlaying) drawable.pause else drawable.play),
                contentDescription = null
            )
        }
        IconButton(
            modifier = Modifier.size(Dimens.IconSizeM),
            onClick = { player.seekToNextMediaItem() },
            enabled = isEnabled
        ) {
            Icon(
                modifier = Modifier.size(Dimens.IconSizeM * 0.75f),
                painter = painterResource(drawable.step_forward),
                contentDescription = null
            )
        }
        IconButton(
            modifier = Modifier.size(Dimens.IconSizeS),
            onClick = onLikeButtonClick
        ) {
            Icon(
                modifier = Modifier.size(Dimens.IconSizeS / 2),
                imageVector = if (isLiked) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                contentDescription = null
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