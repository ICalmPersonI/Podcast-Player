package com.calmperson.app.discover_screen.feed_grid

import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import coil3.compose.SubcomposeAsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.calmperson.local_persistence.api.model.Feed
import com.calmperson.podcast_index.api.model.FeedList
import com.calmperson.typography.R
import com.calmperson.typography.theme.Dimens
import com.calmperson.typography.ShimmerBox

@Composable
fun FeedGridScreen(
    modifier: Modifier = Modifier,
    viewModel: FeedGridViewModel = hiltViewModel(),
    onFeedClick: (data: Feed) -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    Box(
        modifier = modifier
    ) {
        when (state) {
            FeedGridScreenState.Loading -> {
                LinearProgressIndicator(
                    modifier = Modifier
                        .fillMaxWidth()
                        .wrapContentHeight()
                        .align(Alignment.TopCenter)
                )
            }
            is FeedGridScreenState.Error -> {
                Text(modifier = modifier, text = (state as FeedGridScreenState.Error).message)
            }

            is FeedGridScreenState.Ready -> {
                FeedGrid(
                    modifier = Modifier.fillMaxSize(),
                    feedList = (state as FeedGridScreenState.Ready).data,
                    onFeedItemClick = onFeedClick
                )
            }
        }
    }
}

@Composable
private fun FeedGrid(
    modifier: Modifier,
    feedList: FeedList,
    onFeedItemClick: (data: Feed) -> Unit
) {
    LazyVerticalGrid(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(Dimens.SpacingContent),
        horizontalArrangement = Arrangement.spacedBy(Dimens.SpacingContent),
        columns = GridCells.Fixed(2)
    ) {
        items(feedList.feeds) { item ->
            FeedGridItem(
                modifier = Modifier
                    .wrapContentHeight()
                    .clickable {
                        onFeedItemClick.invoke(
                            Feed(
                                id = item.id,
                                title = item.title,
                                author = item.author,
                                description = item.description,
                                imageUrl = item.imageUrl
                            )
                        )
                    },
                data = item
            )
        }
    }
}

@Composable
private fun FeedGridItem(
    modifier: Modifier,
    data: FeedList.Feed
) {
    val context = LocalContext.current

    Column(
        modifier = modifier,
    ) {
        SubcomposeAsyncImage(
            modifier = Modifier
                .height(240.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(Dimens.RadiusM)),
            model = ImageRequest.Builder(context)
                .data(data.imageUrl)
                .crossfade(true)
                .build(),
            loading = { ShimmerBox() },
            error = {
                Image(
                    painter = painterResource(R.drawable.no_image),
                    contentDescription = stringResource(R.string.no_image),
                    colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.onSurface)
                )
            },
            onError = { state -> Log.e("CoilError", "Error loading image", state.result.throwable) },
            contentScale = ContentScale.Crop,
            contentDescription = stringResource(R.string.podcast_artwork),
        )
        Text(
            modifier = Modifier
                .padding(top = Dimens.SpacingContent)
                .wrapContentSize(),
            text = data.title,
            style = MaterialTheme.typography.titleLarge,
            overflow = TextOverflow.Ellipsis,
            maxLines = 2
        )
        Text(
            modifier = Modifier
                .padding(top = Dimens.SpacingInternal)
                .wrapContentSize(),
            text = data.author,
            style = MaterialTheme.typography.bodyMedium,
            overflow = TextOverflow.Ellipsis,
            maxLines = 1
        )
    }
}