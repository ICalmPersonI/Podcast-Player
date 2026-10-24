package com.calmperson.app.discover_screen

import android.util.Log
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import coil3.compose.SubcomposeAsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.calmperson.typography.theme.Dimens
import com.calmperson.typography.ImagePlaceholder
import com.calmperson.typography.theme.TextSize
import com.calmperson.typography.theme.interFamily

@Composable
fun DiscoverScreen(
    modifier: Modifier = Modifier,
    viewModel: DiscoverScreenViewModel = hiltViewModel(),
    onFeedItemClick: (data: DiscoveryScreenData) -> Unit
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    when (state) {
        DiscoveryScreenState.Loading -> {
            Text(modifier = modifier, text = "Loading..")
        }
        is DiscoveryScreenState.Error -> {
            Text(modifier = modifier, text = (state as DiscoveryScreenState.Error).message)
        }

        is DiscoveryScreenState.Ready -> {
            FeedGrid(
                modifier = modifier,
                items = (state as DiscoveryScreenState.Ready).data,
                onFeedItemClick = onFeedItemClick
            )
        }
    }

}

@Composable
fun FeedGrid(
    modifier: Modifier,
    items: List<DiscoveryScreenData>,
    onFeedItemClick: (data: DiscoveryScreenData) -> Unit
) {
    LazyVerticalGrid(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(Dimens.SpacingContent),
        horizontalArrangement = Arrangement.spacedBy(Dimens.SpacingContent),
        columns = GridCells.Fixed(2)
    ) {
        items(items) { item ->
            FeedGridItem(
                modifier = Modifier.wrapContentHeight().clickable {
                    onFeedItemClick.invoke(item)
                },
                data = item
            )
        }
    }
}

@Composable
fun FeedGridItem(
    modifier: Modifier,
    data: DiscoveryScreenData
) {
    val context = LocalContext.current

    Column(
        modifier = modifier,
    ) {
        SubcomposeAsyncImage(
            modifier = Modifier.height(240.dp).fillMaxWidth().clip(RoundedCornerShape(Dimens.RadiusM)),
            model = ImageRequest.Builder(context)
                .data(data.imageUrl)
                .crossfade(true)
                .build(),
            loading = { ImagePlaceholder() },
            error = { ImagePlaceholder() },
            onError = { state -> Log.e("CoilError", "Error loading image", state.result.throwable) },
            contentScale = ContentScale.Crop,
            contentDescription = stringResource(com.calmperson.typography.R.string.discovery_screen_item_image_description),
        )
        Text(
            modifier = Modifier.padding(top = Dimens.SpacingContent).wrapContentSize(),
            text = data.title,
            fontSize = TextSize.TitleLarge,
            fontFamily = interFamily,
            fontWeight = FontWeight.Bold,
            overflow = TextOverflow.Ellipsis,
            maxLines = 2
        )
        Text(
            modifier = Modifier.padding(top = Dimens.SpacingInternal).wrapContentSize(),
            text = data.author,
            fontSize = TextSize.BodyMedium,
            fontFamily = interFamily,
            fontWeight = FontWeight.Normal,
            overflow = TextOverflow.Ellipsis,
            maxLines = 1
        )
    }
}