package com.calmperson.app.discover_screen.feed_grid

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.calmperson.app.discover_screen.model.FeedUiModel
import com.calmperson.podcast_index.api.NetworkError
import com.calmperson.podcast_index.api.NetworkResult
import com.calmperson.podcast_index.api.PodcastIndexRepository
import com.calmperson.podcast_index.api.model.FeedRemote
import com.calmperson.typography.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FeedGridViewModel @Inject constructor(
    private val podcastIndexRepository: PodcastIndexRepository
) : ViewModel() {

    private val _state = MutableStateFlow<UiState<List<FeedUiModel>, NetworkError>>(UiState.Loading)
    internal val state: StateFlow<UiState<List<FeedUiModel>, NetworkError>>
        get() = _state.asStateFlow()

    private var feedsJob: Job? = null
    internal fun loadFeeds(categoryId: Int) {
        feedsJob?.cancel()
        feedsJob = viewModelScope.launch {
            podcastIndexRepository.trending(categoryId).collect { result ->
                _state.value = when (result) {
                    NetworkResult.Loading -> UiState.Loading
                    is NetworkResult.Error -> UiState.Error(result.error)
                    is NetworkResult.Success<List<FeedRemote>> -> UiState.Success(
                        data = result.data.map { it.toUiModel() }
                    )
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