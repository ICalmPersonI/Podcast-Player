package com.calmperson.app.discover_screen.feed_grid

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.calmperson.app.discover_screen.model.FeedUiModel
import com.calmperson.podcast_index.api.NetworkError
import com.calmperson.podcast_index.api.PodcastIndexRepository
import com.calmperson.podcast_index.api.model.FeedRemote
import com.calmperson.typography.UiState
import com.calmperson.typography.toUiState
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.net.URI

@HiltViewModel(assistedFactory = FeedGridScreenViewModel.Factory::class)
class FeedGridScreenViewModel @AssistedInject constructor(
    private val podcastIndexRepository: PodcastIndexRepository,
    @Assisted private val categoryId: Int
) : ViewModel() {

    @AssistedFactory
    interface Factory {
        fun create(categoryId: Int): FeedGridScreenViewModel
    }

    companion object {
        private const val MAX_FEEDS = 20
    }

    private val _state = MutableStateFlow<UiState<List<FeedUiModel>, NetworkError>>(UiState.Loading)
    internal val state: StateFlow<UiState<List<FeedUiModel>, NetworkError>>
        get() = _state.asStateFlow()

    init {
        loadFeeds()
    }

    private var feedsJob: Job? = null
    internal fun loadFeeds() {
        feedsJob?.cancel()
        feedsJob = viewModelScope.launch {
            podcastIndexRepository.getTrendingByCategoryId(categoryId, MAX_FEEDS).collect { result ->
                _state.value = result.toUiState { data -> data.map { it.toUiModel() } }
            }
        }
    }

    private fun FeedRemote.toUiModel(): FeedUiModel = FeedUiModel(
        id = id,
        title = title,
        author = author,
        description = description,
        imageUrl = URI(artworkUrl)
    )

}