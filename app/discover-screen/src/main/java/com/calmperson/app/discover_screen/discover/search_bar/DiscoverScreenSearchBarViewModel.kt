package com.calmperson.app.discover_screen.discover.search_bar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.calmperson.app.discover_screen.model.FeedUiModel
import com.calmperson.podcast_index.api.NetworkResult
import com.calmperson.podcast_index.api.PodcastIndexRepository
import com.calmperson.podcast_index.api.model.FeedList
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds

@OptIn(FlowPreview::class)
@HiltViewModel
class DiscoverScreenSearchBarViewModel @Inject constructor(
    private val podcastIndexRepository: PodcastIndexRepository
) : ViewModel() {

    private val _searchBarTextFiled: MutableStateFlow<String> = MutableStateFlow("")
    internal val searchBarTextField: StateFlow<String>
        get() = _searchBarTextFiled.asStateFlow()

    private val _searchResult: MutableStateFlow<SearchResult?> = MutableStateFlow(null)
    internal val searchResult: StateFlow<SearchResult?>
        get() = _searchResult.asStateFlow()

    internal fun updateSearchBarTextField(value: String) {
        _searchBarTextFiled.value = value
    }

    init {
        viewModelScope.launch {
            _searchBarTextFiled.debounce(100.milliseconds).onEach { query ->
                podcastIndexRepository.search(query).collect { result ->
                    if (result is NetworkResult.Success<FeedList>) {
                        val feeds = result.data.feeds.map { it.toUiModel() }
                        _searchResult.value = SearchResult(feeds)
                    } else {
                        _searchResult.value = null
                    }
                }
            }.stateIn(viewModelScope)
        }
    }

    private fun FeedList.Feed.toUiModel(): FeedUiModel = FeedUiModel(
        id = id,
        title = title,
        author = author,
        description = description,
        imageUrl = imageUrl
    )

}