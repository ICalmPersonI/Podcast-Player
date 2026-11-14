package com.calmperson.podcast_details_screen

import android.content.Context
import android.text.Html
import android.util.Log
import com.calmperson.typography.R
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.SubcomposeAsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.calmperson.podcast_details_screen.model.EpisodeUiModel
import com.calmperson.typography.NetworkError
import com.calmperson.typography.NoImage
import com.calmperson.typography.R.string
import com.calmperson.typography.theme.Dimens
import com.calmperson.typography.ShimmerBox
import com.calmperson.typography.UiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TopAppBar(
    modifier: Modifier = Modifier,
    popBackStack: () -> Unit
) {
    Box(modifier = modifier.fillMaxWidth()) {
        TopAppBar(
            modifier = modifier,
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
}

@Composable
fun FeedViewScreen(
    modifier: Modifier,
    viewModel: FeedViewScreenViewModel = hiltViewModel(),
    onEpisodeClick: (episodeId: Long) -> Unit,
    popBackStack: () -> Unit,
    playerMiniControlPane: @Composable (modifier: Modifier) -> Unit,
    playerControlScreenBackHandler: @Composable () -> Unit
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                popBackStack = popBackStack
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(
                top = 0.dp,
                start = innerPadding.calculateStartPadding(LayoutDirection.Ltr),
                end = innerPadding.calculateEndPadding(LayoutDirection.Ltr),
                bottom = innerPadding.calculateBottomPadding()
            ).consumeWindowInsets(innerPadding)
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
                        NetworkError(
                            modifier = Modifier
                                .wrapContentSize()
                                .padding(Dimens.SpacingSurface)
                                .align(Alignment.Center)
                        )
                    }

                    is UiState.Success<FeedViewScreenState> -> {
                        BoxWithConstraints(
                            modifier = Modifier.fillMaxSize().padding(
                                start = Dimens.SpacingSurface,
                                top = Dimens.SpacingSurface,
                                end = Dimens.SpacingSurface
                            )
                        ) {
                            EpisodeList(
                                modifier = Modifier.fillMaxSize(),
                                height = this.maxHeight,
                                headerPaddingLeft = Dimens.MinClickableItemSize + Dimens.SpacingInternal * 3,
                                headerPaddingRight = Dimens.MinClickableItemSize + Dimens.SpacingInternal * 3,
                                uiState = (state as UiState.Success<*>).data as FeedViewScreenState,
                                onEpisodeClick = onEpisodeClick,
                                viewModel = viewModel
                            )
                        }
                    }
                }
            }
            playerMiniControlPane(
                Modifier.fillMaxWidth().wrapContentHeight()
            )
        }
        playerControlScreenBackHandler()
    }
}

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

@Composable
private fun Header(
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
private fun EpisodeList(
    modifier: Modifier,
    height: Dp,
    headerPaddingLeft: Dp,
    headerPaddingRight: Dp,
    uiState: FeedViewScreenState,
    onEpisodeClick: (episodeId: Long) -> Unit,
    viewModel: FeedViewScreenViewModel
) {
    val isSubscribed by viewModel.isSubscribed.collectAsStateWithLifecycle()

    val context = LocalContext.current

    val listState = rememberLazyListState()
    var headerHeightPx by remember { mutableFloatStateOf(0f) }

    val titles = listOf(stringResource(string.episodes), stringResource(string.about))
    var selectedTabIndex by remember { mutableIntStateOf(0) }

    var stickyHeaderHeightPx by remember { mutableFloatStateOf(0f) }
    val density = LocalDensity.current
    val stickyHeaderHeightDp = with(density) { stickyHeaderHeightPx.toDp() }

    LazyColumn(
        modifier = modifier,
        state = listState,
    ) {

        item {
            Header(
                modifier = Modifier.fillMaxWidth().height(height * 0.40f)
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
                imageUrl = uiState.imageUrl
            )
        }


        stickyHeader {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(color = MaterialTheme.colorScheme.surface)
                    .onGloballyPositioned { coordinates ->
                        stickyHeaderHeightPx = coordinates.size.height.toFloat()
                    }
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
                Spacer(modifier = Modifier.height(Dimens.SpacingContent))
                Row(
                    modifier = Modifier.padding(
                        start = headerPaddingLeft,
                        end = headerPaddingRight
                    )
                ) {
                    FilterChip(
                        selected = isSubscribed,
                        onClick = {
                            if (isSubscribed) {
                                viewModel.unsubscribe()
                            } else {
                                viewModel.subscribe(uiState)
                            }
                        },
                        label = {
                            Text(
                                text = stringResource(if (isSubscribed) string.unfollow else string.follow),
                                style = MaterialTheme.typography.labelMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    )
                }
                SecondaryTabRow(
                    selectedTabIndex = selectedTabIndex
                ) {
                    titles.forEachIndexed { index, titleText ->
                        Tab(
                            modifier = Modifier.wrapContentWidth(),
                            selected = selectedTabIndex == index,
                            onClick = { selectedTabIndex = index },
                            text = { Text(titleText) }
                        )
                    }
                }
            }
        }

        when (selectedTabIndex) {
            0 -> itemsIndexed(uiState.episodes) { index, episode ->
                Episode(
                    modifier = Modifier.clickable {
                        onEpisodeClick.invoke(episode.id)
                    },
                    context = context,
                    data = episode,
                    author = uiState.author,
                    viewModel = viewModel
                )

                if (index < uiState.episodes.lastIndex) {
                    HorizontalDivider(thickness = 1.dp)
                }
            }
            1 -> item {
                Text(
                    modifier = Modifier
                        .heightIn(min = height - stickyHeaderHeightDp)
                        .padding(Dimens.SpacingSurface)
                        .background(MaterialTheme.colorScheme.surface)
                        .fillMaxWidth(),
                    style = MaterialTheme.typography.bodyMedium,
                    text = buildAnnotatedString {
                        append(Html.fromHtml(uiState.description, Html.FROM_HTML_MODE_COMPACT).toString())
                    }
                )
            }
        }
    }

}

@Composable
fun Episode(
    modifier: Modifier,
    context: Context,
    data: EpisodeUiModel,
    author: String,
    viewModel: FeedViewScreenViewModel
) {
    Column(
        modifier = modifier
            .background(MaterialTheme.colorScheme.surface)
            .padding(Dimens.SpacingSurface)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth()
        ) {
            SubcomposeAsyncImage(
                modifier = Modifier
                    .size(Dimens.IconSizeS)
                    .clip(RoundedCornerShape(Dimens.RadiusM)),
                model = ImageRequest.Builder(context)
                    .data(data.artworkUrl)
                    .crossfade(true)
                    .build(),
                loading = { ShimmerBox() },
                error = { NoImage() },
                onError = { state ->
                    Log.e("CoilError", "Error loading image", state.result.throwable)
                },
                contentScale = ContentScale.Crop,
                contentDescription = stringResource(string.episode_artwork),
            )
            Spacer(modifier = Modifier.width(Dimens.SpacingInternal))
            Text(
                modifier = Modifier.weight(1f).align(Alignment.CenterVertically),
                text = data.title,
                style = MaterialTheme.typography.titleMedium,
                overflow = TextOverflow.Ellipsis,
                maxLines = 2
            )
            Spacer(modifier = Modifier.width(Dimens.SpacingInternal))
            Box(
                modifier = Modifier.fillMaxHeight(),
                contentAlignment = Alignment.CenterEnd
            ) {
                IconButton(
                    modifier = Modifier.size(Dimens.MinClickableItemSize),
                    onClick = {
                        if (data.isLiked) {
                            viewModel.unlikeEpisode(data)
                        } else {
                            viewModel.likeEpisode(data, author)
                        }
                    },
                ) {
                    Icon(
                        modifier = Modifier.size(Dimens.MinClickableItemSize / 2),
                        imageVector = if (data.isLiked) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = null
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(Dimens.SpacingInternal))
        Text(
            modifier = Modifier.wrapContentSize(),
            text = buildAnnotatedString {
                append(Html.fromHtml(data.description, Html.FROM_HTML_MODE_COMPACT).toString())
            },
            style = MaterialTheme.typography.bodySmall,
            overflow = TextOverflow.Ellipsis,
            maxLines = 2
        )
    }
}