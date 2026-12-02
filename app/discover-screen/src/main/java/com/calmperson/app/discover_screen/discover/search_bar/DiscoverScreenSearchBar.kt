package com.calmperson.app.discover_screen.discover.search_bar

import android.text.Html
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSearchBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.calmperson.app.discover_screen.discover.search_bar.DiscoverScreenSearchBarTestTag.FEED_LIST
import com.calmperson.app.discover_screen.model.FeedUiModel
import com.calmperson.typography.AsyncImage
import com.calmperson.typography.R
import com.calmperson.typography.SearchBar
import com.calmperson.typography.theme.Dimens
import com.calmperson.typography.toAndroidUri
import kotlinx.coroutines.launch

internal object DiscoverScreenSearchBarTestTag {
    private const val PREFIX = "discover_screen_search_bar"
    const val FEED_LIST = "${PREFIX}_feed_list"
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun DiscoverScreenSearchBar(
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
    val searchBarState = rememberSearchBarState()
    val coroutineScope = rememberCoroutineScope()
    SearchBar(
        modifier = modifier,
        inputFieldState = inputFieldState,
        searchBarState = searchBarState,
        coroutineScope = coroutineScope,
        placeholderText = stringResource(R.string.discover_screen_search_bar_title),
        idlePlaceholderTitle = stringResource(R.string.discovery_screen_search_bar_idle_title),
        idleSupportingText = stringResource(R.string.discovery_screen_search_bar_idle_supporting_text),
        onRetry = {
            val query = viewModel.searchBarTextField.value
            viewModel.search(query)
        },
        searchResultData = searchResult
    ) { list ->
        FeedList(
            modifier = Modifier
                .fillMaxSize()
                .testTag(FEED_LIST),
            list = list,
            navigateToFeedView = { feedId ->
                coroutineScope.launch {
                    searchBarState.animateToCollapsed()
                }
                navigateToFeedView(feedId)
            }
        )
    }
}

@Composable
private fun FeedList(
    modifier: Modifier = Modifier,
    list: List<FeedUiModel>,
    navigateToFeedView: (feedId: Long) -> Unit,
) {
    LazyColumn(
        modifier = modifier,
    ) {
        items(
            items = list,
            key = { item -> item.id }
        ) { item ->
            FeedListItem(
                modifier = Modifier.clickable {
                    navigateToFeedView.invoke(item.id)
                },
                data = item
            )
        }
    }
}

@Composable
private fun FeedListItem(
    modifier: Modifier = Modifier,
    data: FeedUiModel
) {
    ListItem(
        modifier = modifier,
        colors = ListItemDefaults.colors(
            containerColor = Color.Transparent
        ),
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
        }
    )
}
