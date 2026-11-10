package com.calmperson.podcast_details_screen.search_bar

import android.content.Context
import android.text.Html
import android.util.Log
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SearchBar
import androidx.compose.material3.SearchBarDefaults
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
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.traversalIndex
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.SubcomposeAsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.calmperson.local_persistence.api.model.Episode
import com.calmperson.podcast_details_screen.Episode
import com.calmperson.podcast_details_screen.FeedViewScreenViewModel
import com.calmperson.podcast_details_screen.model.EpisodeUiModel
import com.calmperson.typography.R
import com.calmperson.typography.R.string
import com.calmperson.typography.ShimmerBox
import com.calmperson.typography.theme.Dimens

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeedViewScreenSearchBar(
    modifier: Modifier = Modifier,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    author: String,
    onEpisodeClick: (data: Episode) -> Unit,
    viewModel: FeedViewScreenSearchBarViewModel = hiltViewModel(),
) {
    val textFieldValue by viewModel.searchBarTextField.collectAsStateWithLifecycle()
    val searchResult by viewModel.searchResult.collectAsStateWithLifecycle()

    AnimatedVisibility(
        modifier = modifier,
        visible = expanded,
        enter = fadeIn() + expandHorizontally(expandFrom = Alignment.End),
        exit = fadeOut() + shrinkHorizontally(shrinkTowards = Alignment.End)
    ) {
        Box(
            modifier = Modifier.semantics { isTraversalGroup = true },
            contentAlignment = Alignment.TopCenter
        ) {
            SearchBar(
                modifier = Modifier.semantics { traversalIndex = 0f },
                inputField = {
                    SearchBarDefaults.InputField(
                        modifier = Modifier,
                        query = textFieldValue,
                        onQueryChange = { value ->
                            if (textFieldValue != value) {
                                viewModel.updateSearchBarTextField(value)
                            }
                        },
                        onSearch = { onExpandedChange(false) },
                        expanded = expanded,
                        onExpandedChange = onExpandedChange,
                        placeholder = {
                            Text(
                                text = stringResource(R.string.feed_view_screen_search_bar_title),
                                style = MaterialTheme.typography.titleMedium,
                                overflow = TextOverflow.Ellipsis,
                                maxLines = 1
                            )
                        },
                    )
                },
                expanded = expanded,
                onExpandedChange = onExpandedChange,
            ) {
                val episodes = searchResult?.data ?: return@SearchBar
                val context = LocalContext.current
                LazyColumn {
                    itemsIndexed(episodes) { index, episode ->
                        Episode(
                            modifier = Modifier.clickable {
                                onEpisodeClick.invoke(
                                    Episode(
                                        id = episode.id,
                                        author = author,
                                        title = episode.title,
                                        description = episode.description,
                                        artworkUrl = episode.artworkUrl,
                                        sourceUrl = episode.sourceUrl
                                    )
                                )
                            },
                            context = context,
                            data = episode
                        )

                        if (index < episodes.lastIndex) {
                            HorizontalDivider(thickness = 1.dp)
                        }
                    }
                }
            }
        }
    }

}

@Composable
private fun Episode(
    modifier: Modifier,
    context: Context,
    data: EpisodeUiModel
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