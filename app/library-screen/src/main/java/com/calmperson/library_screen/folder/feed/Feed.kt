package com.calmperson.library_screen.folder.feed

import android.content.Context
import android.text.Html
import android.util.Log
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import coil3.compose.SubcomposeAsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.calmperson.library_screen.model.FeedUiModel
import com.calmperson.typography.NoImage
import com.calmperson.typography.R
import com.calmperson.typography.ShimmerBox
import com.calmperson.typography.theme.Dimens

@Composable
internal fun Feed(
    modifier: Modifier = Modifier,
    context: Context,
    backgroundColor: Color,
    data: FeedUiModel,
    navigateToFeedView: (feedId: Long) -> Unit,
) {
    ListItem(
        modifier = modifier.clickable { navigateToFeedView(data.id) },
        leadingContent = {
            SubcomposeAsyncImage(
                modifier = Modifier
                    .size(Dimens.IconSizeS)
                    .clip(RoundedCornerShape(Dimens.RadiusM)),
                model = ImageRequest.Builder(context)
                    .data(data.imageUrl)
                    .crossfade(true)
                    .build(),
                loading = { ShimmerBox() },
                error = { NoImage() },
                onError = { state ->
                    Log.e("CoilError", "Error loading image", state.result.throwable)
                },
                contentScale = ContentScale.Crop,
                contentDescription = stringResource(R.string.podcast_artwork),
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