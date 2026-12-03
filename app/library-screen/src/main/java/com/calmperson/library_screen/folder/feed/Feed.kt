package com.calmperson.library_screen.folder.feed

import android.text.Html
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import com.calmperson.library_screen.model.FeedUiModel
import com.calmperson.typography.AsyncImage
import com.calmperson.typography.theme.Dimens
import com.calmperson.typography.toAndroidUri

@Composable
internal fun Feed(
    modifier: Modifier = Modifier,
    backgroundColor: Color,
    data: FeedUiModel,
    navigateToFeedView: (feedId: Long) -> Unit,
) {
    ListItem(
        modifier = modifier.clickable { navigateToFeedView(data.id) },
        leadingContent = {
            AsyncImage(
                modifier = Modifier.size(Dimens.IconSizeS),
                imageUrl = data.imageUrl?.toAndroidUri(),
                crossfade = false
            )
        },
        headlineContent = {
            Text(
                text = data.title,
                style = MaterialTheme.typography.titleMedium,
                overflow = TextOverflow.Ellipsis,
                maxLines = 1
            )
        },
        supportingContent = {
            Text(
                text = buildAnnotatedString {
                    append(Html.fromHtml(data.description, Html.FROM_HTML_MODE_COMPACT).toString())
                },
                style = MaterialTheme.typography.bodySmall,
                overflow = TextOverflow.Ellipsis,
                maxLines = 1
            )
        },
        colors = ListItemDefaults.colors(
            containerColor = backgroundColor
        )
    )
}