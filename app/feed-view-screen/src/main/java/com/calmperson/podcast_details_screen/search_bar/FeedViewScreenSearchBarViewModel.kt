package com.calmperson.podcast_details_screen.search_bar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.calmperson.podcast_details_screen.model.EpisodeUiModel
import com.calmperson.podcast_index.api.NetworkResult
import com.calmperson.podcast_index.api.PodcastIndexRepository
import com.calmperson.podcast_index.api.model.EpisodeList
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
class FeedViewScreenSearchBarViewModel @Inject constructor(
    private val podcastIndexRepository: PodcastIndexRepository,
) : ViewModel() {

    private val _searchBarTextFiled: MutableStateFlow<String> = MutableStateFlow("")
    val searchBarTextField: StateFlow<String>
        get() = _searchBarTextFiled.asStateFlow()

    private val _searchResult: MutableStateFlow<SearchResult?> = MutableStateFlow(null)
    val searchResult: StateFlow<SearchResult?>
        get() = _searchResult.asStateFlow()

    fun updateSearchBarTextField(value: String) {
        _searchBarTextFiled.value = value
    }

    init {
        viewModelScope.launch {
            _searchBarTextFiled.debounce(100.milliseconds).onEach { query ->
                podcastIndexRepository.searchEpisodes(query).collect { result ->
                    if (result is NetworkResult.Success<EpisodeList>) {
                        _searchResult.value = SearchResult(
                            result.data.items.map { item ->
                                EpisodeUiModel(
                                    id = item.id,
                                    title = item.title,
                                    description = item.description,
                                    artworkUrl = item.artworkUrl,
                                    sourceUrl = item.sourceUrl
                                )
                            }
                        )
                    } else {
                        _searchResult.value = null
                    }
                }
            }.stateIn(viewModelScope)
        }
    }

}