package com.calmperson.app.discover_screen.feed_grid

import androidx.core.net.toUri
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.calmperson.app.discover_screen.model.FeedUiModel
import com.calmperson.navigation.FeedGrid
import com.calmperson.podcast_index.api.NetworkError
import com.calmperson.podcast_index.api.NetworkResult
import com.calmperson.podcast_index.api.PodcastIndexRepository
import com.calmperson.podcast_index.api.model.FeedRemote
import com.calmperson.typography.UiState
import com.calmperson.typography.toUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FeedGridViewModel @Inject constructor(
    private val podcastIndexRepository: PodcastIndexRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    companion object {
        private const val MAX_FEEDS = 20
    }

    private val categoryId: Int = savedStateHandle.toRoute<FeedGrid>().categoryId

    init {
        loadFeeds()
    }

    private val _state = MutableStateFlow<UiState<List<FeedUiModel>, NetworkError>>(UiState.Loading)
    internal val state: StateFlow<UiState<List<FeedUiModel>, NetworkError>>
        get() = _state.asStateFlow()

    private var feedsJob: Job? = null
    internal fun loadFeeds() {
        feedsJob?.cancel()
        feedsJob = viewModelScope.launch {
            podcastIndexRepository.trending(categoryId, MAX_FEEDS).collect { result ->
                _state.value = result.toUiState { data -> data.map { it.toUiModel() } }
            }
        }
    }

    private fun FeedRemote.toUiModel(): FeedUiModel = FeedUiModel(
        id = id,
        title = title,
        author = author,
        description = description,
        imageUrl = imageUrl.toUri()
    )

}