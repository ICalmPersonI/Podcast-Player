package com.calmperson.app.discover_screen.discover.search_bar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.calmperson.app.discover_screen.model.FeedUiModel
import com.calmperson.podcast_index.api.NetworkError
import com.calmperson.podcast_index.api.NetworkResult
import com.calmperson.podcast_index.api.PodcastIndexRepository
import com.calmperson.podcast_index.api.model.FeedRemote
import com.calmperson.typography.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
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

    private val _searchResult = MutableStateFlow<UiState<List<FeedUiModel>, NetworkError>>(UiState.Idle)
    internal val searchResult: StateFlow<UiState<List<FeedUiModel>, NetworkError>>
        get() = _searchResult.asStateFlow()

    internal fun updateSearchBarTextField(value: String) {
        _searchBarTextFiled.value = value
    }

    init {
        viewModelScope.launch {
            _searchBarTextFiled.debounce(400.milliseconds)
                .onEach(::search)
                .stateIn(viewModelScope)
        }
    }

    private var searchJob: Job? = null
    internal fun search(query: String) {
        searchJob?.cancel()

        if (query.isBlank()) {
            _searchResult.value = UiState.Idle
            return
        }

        searchJob = viewModelScope.launch {
            podcastIndexRepository.search(query).collect { result ->
                _searchResult.value = when (result) {
                    NetworkResult.Loading -> UiState.Loading
                    is NetworkResult.Error -> UiState.Error(result.error)
                    is NetworkResult.Success<List<FeedRemote>> -> {
                        val feeds = result.data.map { it.toUiModel() }
                        UiState.Success(feeds)
                    }
                }
            }
        }
    }

    private fun FeedRemote.toUiModel(): FeedUiModel = FeedUiModel(
        id = id,
        title = title,
        author = author,
        description = description,
        imageUrl = imageUrl
    )

}