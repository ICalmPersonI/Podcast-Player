package com.calmperson.library_screen.list

import android.content.Context
import android.text.Html
import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.SubcomposeAsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.calmperson.library_screen.model.EpisodeUiModel
import com.calmperson.typography.NoImage
import com.calmperson.typography.R.string
import com.calmperson.typography.ShimmerBox
import com.calmperson.typography.theme.Dimens

internal fun LazyListScope.episodeList(
    episodes: List<EpisodeUiModel>,
    context: Context,
    onEpisodeClick: (episodeId: Long) -> Unit,
    onDelete: (episodeId: Long) -> Unit = { }
) {
    itemsIndexed(
        items = episodes,
        key = { _, episode -> episode.id }
    ) { index, item ->
        ListItemSwipeToDismissBox(
            modifier = Modifier.animateItem(),
            onDismiss = { onDelete(item.id) }
        ) {
            Column {
                Episode(
                    modifier = Modifier,
                    context = context,
                    backgroundColor = MaterialTheme.colorScheme.surface,
                    data = item,
                    onEpisodeClick = onEpisodeClick
                )
                if (index < episodes.lastIndex) {
                    HorizontalDivider(thickness = 1.dp)
                }
            }
        }
    }
}

@Composable
internal fun Episode(
    modifier: Modifier,
    context: Context,
    backgroundColor: Color,
    data: EpisodeUiModel,
    onEpisodeClick: (episodeId: Long) -> Unit,
) {
    Column(
        modifier = modifier
            .background(backgroundColor)
            .padding(Dimens.SpacingSurface)
            .clickable { onEpisodeClick.invoke(data.id) }
    ) {
        Row(
            modifier = Modifier.padding(bottom = Dimens.SpacingInternal)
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
                modifier = Modifier.wrapContentSize().align(Alignment.CenterVertically),
                text = data.title,
                style = MaterialTheme.typography.titleMedium,
                overflow = TextOverflow.Ellipsis,
                maxLines = 2
            )
        }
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