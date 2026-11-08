package com.calmperson.podcast_details_screen.search_bar

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SearchBar
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.traversalIndex
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.calmperson.local_persistence.api.model.Episode
import com.calmperson.podcast_details_screen.Episode
import com.calmperson.podcast_index.api.model.EpisodeList
import com.calmperson.typography.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeedViewScreenSearchBar(
    modifier: Modifier = Modifier,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    author: String,
    onEpisodeClick: (data: Episode) -> Unit,
    viewModel: FeedViewScreenSearchBarViewModel = hiltViewModel(),
) {
    val textFieldValue by viewModel.searchBarTextField.collectAsStateWithLifecycle()
    val searchResult by viewModel.searchResult.collectAsStateWithLifecycle()

    AnimatedVisibility(
        modifier = modifier,
        visible = expanded,
        enter = fadeIn() + expandHorizontally(expandFrom = Alignment.End),
        exit = fadeOut() + shrinkHorizontally(shrinkTowards = Alignment.End)
    ) {
        Box(
            modifier = Modifier.semantics { isTraversalGroup = true },
            contentAlignment = Alignment.TopCenter
        ) {
            SearchBar(
                modifier = Modifier.semantics { traversalIndex = 0f },
                inputField = {
                    SearchBarDefaults.InputField(
                        modifier = Modifier,
                        query = textFieldValue,
                        onQueryChange = { value ->
                            if (textFieldValue != value) {
                                viewModel.updateSearchBarTextField(value)
                            }
                        },
                        onSearch = { onExpandedChange(false) },
                        expanded = expanded,
                        onExpandedChange = onExpandedChange,
                        placeholder = {
                            Text(
                                text = stringResource(R.string.feed_view_screen_search_bar_title),
                                style = MaterialTheme.typography.titleMedium,
                                overflow = TextOverflow.Ellipsis,
                                maxLines = 1
                            )
                        },
                    )
                },
                expanded = expanded,
                onExpandedChange = onExpandedChange,
            ) {
                val episodes = searchResult?.episodeList?.items ?: return@SearchBar
                val context = LocalContext.current
                LazyColumn {
                    itemsIndexed(episodes) { index, episode ->
                        Episode(
                            modifier = Modifier.clickable {
                                onEpisodeClick.invoke(
                                    Episode(
                                        id = episode.id,
                                        author = author,
                                        title = episode.title,
                                        description = episode.description,
                                        artworkUrl = episode.artworkUrl,
                                        sourceUrl = episode.sourceUrl
                                    )
                                )
                            },
                            context = context,
                            episode = episode
                        )

                        if (index < episodes.lastIndex) {
                            HorizontalDivider(thickness = 1.dp)
                        }
                    }
                }
            }
        }
    }

}