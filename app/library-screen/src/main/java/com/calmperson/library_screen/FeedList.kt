package com.calmperson.library_screen

import android.content.Context
import android.text.Html
import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.SubcomposeAsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.calmperson.local_persistence.api.model.Feed
import com.calmperson.typography.R
import com.calmperson.typography.ShimmerBox
import com.calmperson.typography.theme.Dimens

fun LazyListScope.feedList(
    feeds: List<Feed>,
    context: Context,
    navigateToFeedView: (feedId: Long) -> Unit,
) {
    itemsIndexed(feeds) { index, item ->
        Feed(
            modifier = Modifier.clickable { navigateToFeedView.invoke(item.id) },
            context = context,
            data = item
        )
        if (index < feeds.lastIndex) {
            HorizontalDivider(thickness = 1.dp)
        }
    }
}

@Composable
private fun Feed(
    modifier: Modifier = Modifier,
    context: Context,
    data: Feed
) {
    ListItem(
        modifier = modifier,
        colors = ListItemDefaults.colors(
            containerColor = Color.Transparent
        ),
        leadingContent = {
            SubcomposeAsyncImage(
                modifier = Modifier
                    .size(45.dp)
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
        }
    )
}