package com.calmperson.library_screen.search_bar

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.calmperson.library_screen.folder.Folder
import com.calmperson.library_screen.folder.episode.Episode
import com.calmperson.library_screen.folder.feed.Feed
import com.calmperson.library_screen.search_bar.LibraryScreenSearchBarTestTag.EPISODE_LIST
import com.calmperson.library_screen.search_bar.LibraryScreenSearchBarTestTag.FEED_LIST
import com.calmperson.typography.R
import com.calmperson.typography.SearchBar
import com.calmperson.typography.UiState
import kotlinx.coroutines.launch

internal object LibraryScreenSearchBarTestTag {
    private const val PREFIX = "library_screen_search_bar"

    const val FEED_LIST = "${PREFIX}_feed_list"
    const val EPISODE_LIST = "${PREFIX}_episode_list"
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun LibraryScreenSearchBar(
    modifier: Modifier = Modifier,
    folder: Folder,
    navigateToFeedView: (feedId: Long) -> Unit,
    onEpisodeClick: (episodeId: Long) -> Unit,
    viewModel: LibraryScreenSearchBarViewModel = hiltViewModel(),
) {
    LaunchedEffect(folder) {
        viewModel.updateSearchBarTextField("")
        viewModel.setFolder(folder)
    }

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

    when (folder) {
        is Folder.Feeds -> {
            val searchBarState = rememberSearchBarState()
            val coroutineScope = rememberCoroutineScope()
            SearchBar(
                modifier = modifier,
                inputFieldState = inputFieldState,
                searchBarState = searchBarState,
                coroutineScope = coroutineScope,
                placeholderText = stringResource(R.string.library_screen_search_bar_title),
                idlePlaceholderTitle = stringResource(R.string.library_feeds_search_bar_idle_title),
                idleSupportingText = stringResource(R.string.library_feeds_search_bar_idle_supporting_text),
                searchResultData = (searchResult as UiState<SearchResult.Feeds, Nothing>)
            ) { searchResult ->
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag(FEED_LIST)
                ) {
                    items(
                        items = searchResult,
                        key = { item -> item.id }
                    ) { item ->
                        Feed(
                            modifier = Modifier,
                            data = item,
                            backgroundColor = Color.Transparent,
                            navigateToFeedView = { feedId ->
                                coroutineScope.launch {
                                    searchBarState.animateToCollapsed()
                                }
                                navigateToFeedView(feedId)
                            }
                        )
                    }
                }
            }
        }
        is Folder.Episodes -> {
            val searchBarState = rememberSearchBarState()
            val coroutineScope = rememberCoroutineScope()
            SearchBar(
                modifier = modifier,
                inputFieldState = inputFieldState,
                searchBarState = searchBarState,
                coroutineScope = coroutineScope,
                placeholderText = stringResource(R.string.library_screen_search_bar_title),
                idlePlaceholderTitle = stringResource(R.string.library_episodes_search_bar_idle_title),
                idleSupportingText = stringResource(R.string.library_episodes_search_bar_idle_supporting_text),
                searchResultData = (searchResult as UiState<SearchResult.Episodes, Nothing>)
            ) { searchResult ->
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag(EPISODE_LIST)
                ) {
                    items(
                        items = searchResult,
                        key = { item -> item.id }
                    ) { item ->
                        Episode(
                            modifier = Modifier,
                            data = item,
                            backgroundColor = Color.Transparent,
                            onEpisodeClick = { episodeId ->
                                coroutineScope.launch {
                                    searchBarState.animateToCollapsed()
                                }
                                onEpisodeClick(episodeId)
                            }
                        )
                    }
                }
            }
        }
    }

}
