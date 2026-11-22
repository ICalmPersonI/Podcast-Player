package com.calmperson.podcast_details_screen

import android.text.Html
import android.util.Log
import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import com.calmperson.typography.R
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.SubcomposeAsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.calmperson.podcast_details_screen.episode_list.episodeList
import com.calmperson.podcast_index.api.NetworkError
import com.calmperson.typography.NetworkErrorPlaceholder
import com.calmperson.typography.NoImage
import com.calmperson.typography.R.string
import com.calmperson.typography.theme.Dimens
import com.calmperson.typography.ShimmerBox
import com.calmperson.typography.UiState
import com.calmperson.typography.headerFadeModifier
import com.calmperson.typography.parallaxLayoutModifier
import com.calmperson.podcast_details_screen.episode_list.filter.EpisodeListFilterBottomSheet
import com.calmperson.podcast_details_screen.episode_list.filter.EpisodeListFilterState
import com.calmperson.podcast_details_screen.episode_list.filter.EpisodeListFilterPane
import com.calmperson.podcast_details_screen.model.EpisodeUiModel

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
                )
                .align(Alignment.CenterStart),
            onClick = popBackStack
        ) {
            Icon(
                modifier = Modifier.size(Dimens.MinClickableItemSize / 2),
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = stringResource(R.string.return_back)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeedViewScreen(
    modifier: Modifier,
    onEpisodeClick: (episodeId: Long) -> Unit,
    popBackStack: () -> Unit,
    playerMiniControlPane: @Composable (modifier: Modifier) -> Unit,
    playerControlScreenBackHandler: @Composable () -> Unit,
    viewModel: FeedViewScreenViewModel = hiltViewModel(),
) {
    val context = LocalContext.current

    val state by viewModel.state.collectAsStateWithLifecycle()
    val episodes by viewModel.episodes.collectAsStateWithLifecycle()
    val isSubscribed by viewModel.isSubscribed.collectAsStateWithLifecycle()

    val filterState by viewModel.episodeListFilterState.collectAsStateWithLifecycle()
    val filterSheetState = rememberModalBottomSheetState()
    var isFilterSheetOpen by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .background(MaterialTheme.colorScheme.surface)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            when (state) {
                UiState.Idle,
                UiState.Loading -> {
                    CircularProgressIndicator(
                        modifier = Modifier
                            .size(Dimens.IconSizeL)
                            .align(Alignment.Center)
                    )
                }

                is UiState.Error -> {
                    NetworkErrorPlaceholder(
                        error = (state as UiState.Error<NetworkError>).error,
                        onRetry = {
                            viewModel.loadFeed()
                            viewModel.loadEpisodes(viewModel.episodeListFilterState.value)
                        }
                    )
                }

                is UiState.Success<FeedViewScreenState> -> {
                    BoxWithConstraints(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(
                                horizontal = Dimens.SpacingSurface
                            )
                    ) {
                        val state = (state as UiState.Success<FeedViewScreenState>).data
                        Content(
                            modifier = Modifier.fillMaxSize(),

                            height = this.maxHeight,
                            headerPaddingLeft = Dimens.SpacingSurface + Dimens.MinClickableItemSize + Dimens.SpacingContent,
                            headerPaddingRight = Dimens.SpacingSurface + Dimens.MinClickableItemSize + Dimens.SpacingContent,

                            state = state,
                            isSubscribed = isSubscribed,
                            onSubscribe = {
                                viewModel.subscribe(state)
                                Toast.makeText(context, string.subscribed, Toast.LENGTH_SHORT).show()
                            },
                            onUnsubscribe = {
                                viewModel.unsubscribe(state)
                                Toast.makeText(context, string.unsubscribed, Toast.LENGTH_SHORT).show()
                            },

                            onEpisodesFilterPaneClick = { isFilterSheetOpen = true },
                            episodesFilterState = filterState,
                            episodes = episodes,
                            onEpisodeClick = onEpisodeClick,
                            onEpisodeListRetry = { viewModel.loadEpisodes(filterState) },
                            onLikeEpisode = { data ->
                                viewModel.likeEpisode(data, state.author)
                                Toast.makeText(context, string.liked, Toast.LENGTH_SHORT).show()
                            },
                            onUnlikeEpisode = { data ->
                                viewModel.unlikeEpisode(data)
                                Toast.makeText(context, string.unliked, Toast.LENGTH_SHORT).show()
                            }
                        )
                        if (isFilterSheetOpen) {
                            EpisodeListFilterBottomSheet(
                                sheetState = filterSheetState,
                                filterState = filterState,
                                onDismissRequest = { isFilterSheetOpen = false },
                                onDescendChange = { isDescend ->
                                    viewModel.updateEpisodeListFilterState(
                                        state = filterState.copy(
                                            isDescend = isDescend
                                        )
                                    )
                                },
                                onMaxItemsChange = { max ->
                                    viewModel.updateEpisodeListFilterState(
                                        state = filterState.copy(
                                            maxItems = max
                                        )
                                    )
                                },
                                onSinceChange = { date ->
                                    viewModel.updateEpisodeListFilterState(
                                        state = filterState.copy(
                                            since = date
                                        )
                                    )
                                },
                            )
                        }
                    }
                }
            }
            TopAppBar(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(Dimens.SpacingSurface)
                    .align(Alignment.TopCenter),
                popBackStack = popBackStack
            )
        }
        playerMiniControlPane(
            Modifier
                .fillMaxWidth()
                .wrapContentHeight()
        )
    }
    playerControlScreenBackHandler()
}

@Composable
private fun Content(
    modifier: Modifier,

    height: Dp,
    headerPaddingLeft: Dp,
    headerPaddingRight: Dp,

    state: FeedViewScreenState,
    isSubscribed: Boolean,
    onSubscribe: () -> Unit,
    onUnsubscribe: () -> Unit,

    onEpisodesFilterPaneClick: () -> Unit,
    episodesFilterState: EpisodeListFilterState,
    episodes: UiState<List<EpisodeUiModel>, NetworkError>,
    onEpisodeClick: (episodeId: Long) -> Unit,
    onEpisodeListRetry: () -> Unit,
    onLikeEpisode: (data: EpisodeUiModel) -> Unit,
    onUnlikeEpisode: (data: EpisodeUiModel) -> Unit,
) {
    val context = LocalContext.current

    val listState = rememberLazyListState()
    var headerHeightPx by remember { mutableFloatStateOf(0f) }

    val tabTitles = listOf(stringResource(string.episodes), stringResource(string.about))
    var selectedTabIndex by remember { mutableIntStateOf(0) }

    var stickyHeaderHeightPx by remember { mutableFloatStateOf(0f) }
    val density = LocalDensity.current
    val stickyHeaderHeightDp = with(density) { stickyHeaderHeightPx.toDp() }

    LazyColumn(
        modifier = modifier,
        state = listState,
    ) {

        item {
            Artwork(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(height * 0.40f)
                    .padding(
                        top = Dimens.SpacingContent,
                        start = headerPaddingLeft,
                        end = headerPaddingRight
                    )
                    .onGloballyPositioned { coordinates ->
                        headerHeightPx = coordinates.size.height.toFloat()
                    }
                    .parallaxLayoutModifier(listState, 2)
                    .headerFadeModifier(listState, headerHeightPx),
                imageUrl = state.imageUrl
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
                Spacer(modifier = Modifier.height(Dimens.SpacingContent))
                Header(
                    modifier = Modifier.padding(
                        start = headerPaddingLeft,
                        end = headerPaddingRight
                    ),
                    state = state,
                )
                Spacer(modifier = Modifier.height(Dimens.SpacingContent))
                FeedActions(
                    modifier = Modifier.padding(
                        start = headerPaddingLeft,
                        end = headerPaddingRight
                    ),
                    isSubscribed = isSubscribed,
                    onSubscribeButtonClick = {
                        if (isSubscribed) onUnsubscribe() else onSubscribe()
                    }
                )
                SecondaryTabRow(
                    selectedTabIndex = selectedTabIndex
                ) {
                    tabTitles.forEachIndexed { index, titleText ->
                        Tab(
                            modifier = Modifier.wrapContentWidth(),
                            selected = selectedTabIndex == index,
                            onClick = { selectedTabIndex = index },
                            text = {
                                Text(
                                    text = titleText,
                                    style = MaterialTheme.typography.titleMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        )
                    }
                }
                if (selectedTabIndex == 0) {
                    EpisodeListFilterPane(
                        modifier = Modifier
                            .heightIn(min = Dimens.MinClickableItemSize)
                            .fillMaxWidth(),
                        filterState = episodesFilterState,
                        onClick = onEpisodesFilterPaneClick
                    )
                }
            }
        }

        val minHeight = height - stickyHeaderHeightDp
        when (selectedTabIndex) {
            0 -> episodeList(
                episodes = episodes,
                context = context,
                availableHeight = minHeight,
                onEpisodeClick = onEpisodeClick,
                onLike = onLikeEpisode,
                onUnlike = onUnlikeEpisode,
                onRetry = onEpisodeListRetry
            )
            1 -> item {
                Text(
                    modifier = Modifier
                        .heightIn(min = minHeight)
                        .padding(Dimens.SpacingSurface)
                        .background(MaterialTheme.colorScheme.surface)
                        .fillMaxWidth(),
                    style = MaterialTheme.typography.bodyMedium,
                    text = buildAnnotatedString {
                        append(
                            Html.fromHtml(state.description, Html.FROM_HTML_MODE_COMPACT).toString()
                        )
                    }
                )
            }
        }
    }
}

@Composable
private fun Artwork(
    modifier: Modifier,
    imageUrl: String
) {
    val context = LocalContext.current

    SubcomposeAsyncImage(
        modifier = modifier.clip(RoundedCornerShape(Dimens.RadiusM)),
        model = ImageRequest.Builder(context)
            .data(imageUrl)
            .crossfade(true)
            .build(),
        loading = { ShimmerBox() },
        error = { NoImage() },
        onError = { state ->
            Log.e("CoilError", "Error loading image", state.result.throwable)
        },
        contentScale = ContentScale.Crop,
        contentDescription = stringResource(string.podcast_artwork),
    )
}

@Composable
private fun Header(
    modifier: Modifier,
    state: FeedViewScreenState
) {
    Column(modifier = modifier) {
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
}

@Composable
private fun FeedActions(
    modifier: Modifier,
    isSubscribed: Boolean,
    onSubscribeButtonClick: () -> Unit
) {
    Row(modifier = modifier) {
        SubscribeFeedButton(
            isSubscribed = isSubscribed,
            onClick = onSubscribeButtonClick
        )
    }
}

@Composable
private fun SubscribeFeedButton(
    modifier: Modifier = Modifier,
    isSubscribed: Boolean,
    onClick: () -> Unit
) {
    val containerColor by animateColorAsState(
        targetValue = if (isSubscribed) {
            MaterialTheme.colorScheme.secondaryContainer
        } else {
            Color.Transparent
        },
        animationSpec = tween(durationMillis = 200),
        label = "subscribe_container_color"
    )

    val contentColor by animateColorAsState(
        targetValue = if (isSubscribed) {
            MaterialTheme.colorScheme.onSecondaryContainer
        } else {
            MaterialTheme.colorScheme.primary
        },
        animationSpec = tween(durationMillis = 200),
        label = "subscribe_content_color"
    )

    val borderColor by animateColorAsState(
        targetValue = if (isSubscribed) {
            Color.Transparent
        } else {
            MaterialTheme.colorScheme.outline
        },
        animationSpec = tween(durationMillis = 200),
        label = "subscribe_border_color"
    )

    OutlinedButton(
        modifier = modifier,
        onClick = onClick,
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = containerColor,
            contentColor = contentColor
        ),
        border = BorderStroke(
            width = ButtonDefaults.outlinedButtonBorder().width,
            color = borderColor
        )
    ) {
        AnimatedContent(
            targetState = isSubscribed,
            transitionSpec = {
                val enter = fadeIn(animationSpec = tween(150))
                val exit = fadeOut(animationSpec = tween(150))
                enter togetherWith exit
            },
            label = "subscribe_text_transition"
        ) { subscribed ->
            Text(
                text = stringResource(
                    id = if (subscribed) string.unfollow else string.follow
                ),
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}