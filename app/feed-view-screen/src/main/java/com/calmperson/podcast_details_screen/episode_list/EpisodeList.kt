package com.calmperson.podcast_details_screen.episode_list

import android.text.Html
import android.util.Log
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
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.intl.Locale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.calmperson.podcast_details_screen.DataUtils.formatTimestamp
import com.calmperson.podcast_details_screen.model.EpisodeUiModel
import com.calmperson.podcast_index.api.NetworkError
import com.calmperson.typography.AsyncImage
import com.calmperson.typography.EmptyListPlaceholder
import com.calmperson.typography.NetworkErrorPlaceholder
import com.calmperson.typography.R
import com.calmperson.typography.R.string
import com.calmperson.typography.UiState
import com.calmperson.typography.theme.Dimens
import com.calmperson.typography.toAndroidUri


internal fun LazyListScope.episodeList(
    episodes: UiState<List<EpisodeUiModel>, NetworkError>,
    availableHeight: Dp,
    onEpisodeClick: (episodeId: Long) -> Unit,
    onLike: (EpisodeUiModel) -> Unit,
    onUnlike: (EpisodeUiModel) -> Unit,
    onRetry: () -> Unit
) {
    when (episodes) {
        UiState.Idle,
        UiState.Loading -> {
            item {
                Box(
                    modifier = Modifier
                        .heightIn(min = availableHeight)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(Dimens.IconSizeL)
                    )
                }
            }
        }
        is UiState.Error<NetworkError> -> {
            item {
                NetworkErrorPlaceholder(
                    modifier = Modifier.heightIn(min = availableHeight),
                    error = episodes.error,
                    onRetry = onRetry
                )
            }
        }
        is UiState.Success<List<EpisodeUiModel>> -> {
            val list = episodes.data
            if (list.isEmpty()) {
                item {
                    EmptyListPlaceholder(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(Dimens.SpacingL),
                        title = stringResource(string.empty_episode_list_title),
                        description = stringResource(string.empty_episode_list_description)
                    )
                }
            } else {
                itemsIndexed(
                    items = list,
                    key = { _, item -> item.id }
                ) { index, episode ->
                    Episode(
                        modifier = Modifier.clickable {
                            onEpisodeClick.invoke(episode.id)
                        },
                        data = episode,
                        onLike = onLike,
                        onUnlike = onUnlike
                    )

                    if (index < list.lastIndex) {
                        HorizontalDivider(thickness = 1.dp)
                    }
                }
            }
        }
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