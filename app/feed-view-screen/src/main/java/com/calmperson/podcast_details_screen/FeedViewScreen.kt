package com.calmperson.podcast_details_screen

import android.content.Context
import android.text.Html
import android.util.Log
import com.calmperson.typography.R
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.SubcomposeAsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.calmperson.local_persistence.api.model.Episode
import com.calmperson.podcast_details_screen.model.EpisodeUiModel
import com.calmperson.typography.R.string
import com.calmperson.typography.theme.Dimens
import com.calmperson.typography.ShimmerBox

@Composable
fun FeedViewScreen(
    modifier: Modifier,
    viewModel: FeedViewScreenViewModel = hiltViewModel(),
    onEpisodeClick: (data: Episode) -> Unit
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    when (state) {
        FeedViewScreenState.Loading -> {
            Text(text = "Loading..")
        }

        is FeedViewScreenState.Error -> {
            Text(text = (state as FeedViewScreenState.Error).message)
        }

        is FeedViewScreenState.Ready -> {
            BoxWithConstraints(
                modifier = modifier
            ) {
                EpisodeList(
                    modifier = Modifier.fillMaxSize(),
                    height = this.maxHeight,
                    episodes = (state as FeedViewScreenState.Ready).episodes,
                    onEpisodeClick = onEpisodeClick,
                    viewModel = viewModel
                )
            }
        }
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
        modifier = modifier
            .clip(RoundedCornerShape(Dimens.RadiusM)),
        model = ImageRequest.Builder(context)
            .data(imageUrl)
            .crossfade(true)
            .build(),
        loading = { ShimmerBox() },
        error = {
            Image(
                painter = painterResource(R.drawable.no_image),
                contentDescription = stringResource(string.no_image),
                colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.onSurface)
            )
        },
        onError = { state ->
            Log.e(
                "CoilError",
                "Error loading image",
                state.result.throwable
            )
        },
        contentScale = ContentScale.Crop,
        contentDescription = stringResource(string.podcast_artwork),
    )
}

@Composable
private fun EpisodeList(
    modifier: Modifier,
    height: Dp,
    episodes: List<EpisodeUiModel>,
    onEpisodeClick: (data: Episode) -> Unit,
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
                modifier = Modifier.fillMaxWidth().height(height * 0.55f)
                    .padding(start = 68.dp, top = Dimens.SpacingContent, end = 68.dp)
                    .onGloballyPositioned { coordinates ->
                        headerHeightPx = coordinates.size.height.toFloat()
                    }
                    .parallaxLayoutModifier(listState, 2)
                    .headerFadeModifier(listState, headerHeightPx),
                imageUrl = viewModel.imageUrl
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
                Column(
                    modifier = Modifier.padding(start = 68.dp, top = Dimens.SpacingContent, end = 68.dp)
                ) {
                    Text(
                        modifier = Modifier
                            .wrapContentSize(),
                        text = viewModel.title,
                        style = MaterialTheme.typography.titleLarge,
                        overflow = TextOverflow.Ellipsis,
                        maxLines = 2
                    )
                    Text(
                        modifier = Modifier
                            .wrapContentSize(),
                        text = viewModel.author,
                        style = MaterialTheme.typography.bodyMedium,
                        overflow = TextOverflow.Ellipsis,
                        maxLines = 1
                    )
                }
                Row(
                    modifier = Modifier.padding(start = 68.dp, top = Dimens.SpacingContent, end = 68.dp)
                ) {
                    FilterChip(
                        selected = isSubscribed,
                        onClick = {
                            if (isSubscribed) {
                                viewModel.unsubscribe()
                            } else {
                                viewModel.subscribe()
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
            0 -> itemsIndexed(episodes) { index, episode ->
                Episode(
                    modifier = Modifier.clickable {
                        onEpisodeClick.invoke(
                            Episode(
                                id = episode.id,
                                author = viewModel.author,
                                title = episode.title,
                                description = episode.description,
                                artworkUrl = episode.artworkUrl,
                                sourceUrl = episode.sourceUrl
                            )
                        )
                    },
                    context = context,
                    data = episode,
                    viewModel = viewModel
                )

                if (index < episodes.lastIndex) {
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
                        append(Html.fromHtml(viewModel.description, Html.FROM_HTML_MODE_COMPACT).toString())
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
                    .size(45.dp)
                    .clip(RoundedCornerShape(Dimens.RadiusM)),
                model = ImageRequest.Builder(context)
                    .data(data.artworkUrl)
                    .crossfade(true)
                    .build(),
                loading = { ShimmerBox() },
                error = {
                    Image(
                        painter = painterResource(R.drawable.no_image),
                        contentDescription = stringResource(string.no_image),
                        colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.onSurface)
                    )
                },
                onError = { state ->
                    Log.e(
                        "CoilError",
                        "Error loading image",
                        state.result.throwable
                    )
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
                    modifier = Modifier.size(48.dp),
                    onClick = {
                        if (data.isLiked) {
                            viewModel.unlikeEpisode(data)
                        } else {
                            viewModel.likeEpisode(data)
                        }
                    },
                ) {
                    Icon(
                        modifier = Modifier.size(24.dp),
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