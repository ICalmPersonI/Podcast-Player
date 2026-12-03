package com.calmperson.library_screen.folder.episode

import android.text.Html
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import com.calmperson.library_screen.model.EpisodeUiModel
import com.calmperson.typography.AsyncImage
import com.calmperson.typography.theme.Dimens
import com.calmperson.typography.toAndroidUri

@Composable
internal fun Episode(
    modifier: Modifier,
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
            AsyncImage(
                modifier = Modifier.size(Dimens.IconSizeS),
                imageUrl = data.artworkUrl?.toAndroidUri(),
                crossfade = false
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