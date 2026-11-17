package com.calmperson.app.discover_screen.discover.search_bar

import android.content.Context
import android.text.Html
import android.util.Log
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.SubcomposeAsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.calmperson.app.discover_screen.model.FeedUiModel
import com.calmperson.typography.NoImage
import com.calmperson.typography.R
import com.calmperson.typography.SearchBar
import com.calmperson.typography.ShimmerBox
import com.calmperson.typography.theme.Dimens

@Composable
internal fun DiscoveryScreenSearchBar(
    modifier: Modifier = Modifier,
    navigateToFeedView: (feedId: Long) -> Unit,
    viewModel: DiscoverScreenSearchBarViewModel = hiltViewModel(),
) {
    val inputFieldText by viewModel.searchBarTextField.collectAsStateWithLifecycle()
    val inputFieldState = rememberTextFieldState(inputFieldText)
    LaunchedEffect(inputFieldText) {
        if (inputFieldState.text.toString() != inputFieldText) {
            inputFieldState.edit {
                replace(0, length, inputFieldText)
            }
        }
    }

    LaunchedEffect(inputFieldState) {
        snapshotFlow { inputFieldState.text.toString() }
            .collect { text ->
                if (viewModel.searchBarTextField.value != text) {
                    viewModel.updateSearchBarTextField(text)
                }
            }
    }

    val searchResult by viewModel.searchResult.collectAsStateWithLifecycle()

    SearchBar(
        modifier = modifier,
        inputFieldState = inputFieldState,
        placeHolderText = stringResource(R.string.discover_screen_search_bar_title),
        idlePlaceholderTitle = stringResource(R.string.discovery_screen_search_bar_idle_title),
        idleSupportingText = stringResource(R.string.discovery_screen_search_bar_idle_supporting_text),
        onRetry = {
            val query = viewModel.searchBarTextField.value
            viewModel.search(query)
        },
        searchResultData = searchResult
    ) { list ->
        FeedList(
            modifier = Modifier.fillMaxSize(),
            data = list,
            navigateToFeedView = navigateToFeedView
        )
    }
}

@Composable
private fun FeedList(
    modifier: Modifier = Modifier,
    data: List<FeedUiModel>,
    navigateToFeedView: (feedId: Long) -> Unit,
) {
    val context = LocalContext.current
    LazyColumn(
        modifier = modifier,
    ) {
        items(data) { item ->
            FeedListItem(
                modifier = Modifier.clickable {
                    navigateToFeedView.invoke(item.id)
                },
                context = context,
                data = item
            )
        }
    }
}

@Composable
private fun FeedListItem(
    modifier: Modifier = Modifier,
    context: Context,
    data: FeedUiModel
) {
    ListItem(
        modifier = modifier,
        colors = ListItemDefaults.colors(
            containerColor = Color.Transparent
        ),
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
        }
    )
}
