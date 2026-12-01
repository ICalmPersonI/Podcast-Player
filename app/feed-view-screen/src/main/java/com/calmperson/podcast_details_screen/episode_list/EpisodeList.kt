package com.calmperson.podcast_details_screen.episode_list

import android.text.Html
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.intl.Locale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.calmperson.podcast_details_screen.DataUtils.formatTimestamp
import com.calmperson.podcast_details_screen.episode_list.filter.EpisodeListFilterBottomSheet
import com.calmperson.podcast_details_screen.episode_list.filter.EpisodeListFilterPane
import com.calmperson.podcast_details_screen.model.EpisodeUiModel
import com.calmperson.podcast_index.api.NetworkError
import com.calmperson.typography.AsyncImage
import com.calmperson.typography.EmptyListPlaceholder
import com.calmperson.typography.NetworkErrorPlaceholder
import com.calmperson.typography.R.string
import com.calmperson.typography.UiState
import com.calmperson.typography.theme.Dimens
import com.calmperson.typography.toAndroidUri

object TestTag {
    const val PROGRESS_BAR = "progress_bar"
    const val NETWORK_ERROR_PLACEHOLDER = "network_error_place_holder"
    const val EMPTY_LIST_PLACEHOLDER = "empty_list_placeholder"
    const val EPISODE_LIST = "episode_list"
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun EpisodeList(
    modifier: Modifier = Modifier,
    author: String,
    onEpisodeClick: (episodeId: Long) -> Unit,
    viewModel: EpisodeListViewModel
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    val filterState by viewModel.filterState.collectAsStateWithLifecycle()
    val filterSheetState = rememberModalBottomSheetState()
    var isFilterSheetOpen by remember { mutableStateOf(false) }

    val context = LocalContext.current

    Box(
        modifier = modifier
    ) {
        val scrollState = rememberScrollState()
        when (state) {
            UiState.Idle,
            UiState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(scrollState)
                        .testTag(TestTag.PROGRESS_BAR),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(Dimens.IconSizeL)
                    )
                }
            }
            is UiState.Error -> {
                NetworkErrorPlaceholder(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(scrollState)
                        .testTag(TestTag.NETWORK_ERROR_PLACEHOLDER),
                    error = (state as UiState.Error<NetworkError>).error,
                    onRetry = { viewModel.loadEpisodes(filterState) }
                )
            }
            is UiState.Success<*> -> {
                val list = (state as UiState.Success<List<EpisodeUiModel>>).data
                if (list.isEmpty()) {
                    EmptyListPlaceholder(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(scrollState)
                            .testTag(TestTag.EMPTY_LIST_PLACEHOLDER),
                        title = stringResource(string.empty_episode_list_title),
                        description = stringResource(string.empty_episode_list_description)
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag(TestTag.EPISODE_LIST)
                    ) {
                        stickyHeader {
                            EpisodeListFilterPane(
                                modifier = Modifier
                                    .heightIn(min = Dimens.MinClickableItemSize)
                                    .fillMaxWidth(),
                                filterState = filterState,
                                onClick = { isFilterSheetOpen = true }
                            )
                        }
                        itemsIndexed(
                            items = list,
                            key = { _, item -> item.id }
                        ) { index, data ->
                            Episode(
                                modifier = Modifier.clickable {
                                    onEpisodeClick.invoke(data.id)
                                }.animateItem(),
                                data = data,
                                onLike = {
                                    viewModel.likeEpisode(data, author)
                                    Toast.makeText(context, string.liked, Toast.LENGTH_SHORT).show()
                                },
                                onUnlike = {
                                    viewModel.unlikeEpisode(data)
                                    Toast.makeText(context, string.unliked, Toast.LENGTH_SHORT).show()
                                }
                            )

                            if (index < list.lastIndex) {
                                HorizontalDivider(thickness = 1.dp)
                            }
                        }
                    }
                }
            }
        }
    }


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

@Composable
private fun Episode(
    modifier: Modifier,
    data: EpisodeUiModel,
    onLike: (EpisodeUiModel) -> Unit,
    onUnlike: (EpisodeUiModel) -> Unit
) {
    val locale = Locale.current
    Column(
        modifier = modifier
            .background(MaterialTheme.colorScheme.surface)
            .padding(Dimens.SpacingSurface)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth()
        ) {
            AsyncImage(
                modifier = modifier.size(Dimens.IconSizeS),
                imageUrl = data.artworkUrl.toAndroidUri(),
                crossfade = false
            )
            Spacer(modifier = Modifier.width(Dimens.SpacingInternal))
            Text(
                modifier = Modifier
                    .weight(1f)
                    .align(Alignment.CenterVertically),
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
                        if (data.isLiked) onUnlike(data) else onLike(data)
                    },
                ) {
                    Icon(
                        modifier = Modifier.size(Dimens.MinClickableItemSize / 2),
                        imageVector = if (data.isLiked) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = stringResource(if (data.isLiked) string.unlike_episode else string.like_episode)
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
        Spacer(modifier = Modifier.height(Dimens.SpacingInternal))
        Text(
            modifier = Modifier.wrapContentSize(),
            text = stringResource(string.published_at, formatTimestamp(data.publishedAt, locale.platformLocale)),
            style = MaterialTheme.typography.bodySmall,
            overflow = TextOverflow.Ellipsis,
            maxLines = 1
        )
    }
}