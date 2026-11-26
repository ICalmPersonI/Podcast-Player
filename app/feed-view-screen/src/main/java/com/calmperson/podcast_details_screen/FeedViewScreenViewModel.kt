package com.calmperson.podcast_details_screen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.calmperson.local_persistence.api.FeedRepository
import com.calmperson.local_persistence.api.model.FeedLocal
import com.calmperson.podcast_index.api.NetworkError
import com.calmperson.podcast_index.api.PodcastIndexRepository
import com.calmperson.podcast_index.api.model.FeedRemote
import com.calmperson.typography.UiState
import com.calmperson.typography.toUiState
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.net.URI

@HiltViewModel(assistedFactory = FeedViewScreenViewModel.Factory::class)
class FeedViewScreenViewModel @AssistedInject constructor(
    private val podcastIndexRepository: PodcastIndexRepository,
    private val feedRepository: FeedRepository,
    @Assisted private val feedId: Long
) : ViewModel() {

    @AssistedFactory
    interface Factory {
        fun create(feedId: Long): FeedViewScreenViewModel
    }

    private val _state = MutableStateFlow<UiState<FeedViewScreenState, NetworkError>>(UiState.Loading)
    internal val state: StateFlow<UiState<FeedViewScreenState, NetworkError>>
        get() = _state.asStateFlow()

    init {
        loadFeed()
    }

    private var feedJob: Job? = null
    internal fun loadFeed() {
        feedJob?.cancel()
        feedJob = viewModelScope.launch {
            podcastIndexRepository.getFeedByFeedId(feedId).collect { result ->
                _state.value = result.toUiState { data -> data.toScreenState() }
            }
        }
    }

    internal val isSubscribed = feedRepository.findById(feedId)
        .map { it != null }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = false
        )

    internal fun subscribe(state: FeedViewScreenState) {
        viewModelScope.launch(Dispatchers.IO) {
            feedRepository.put(
                FeedLocal(
                    id = state.feedId,
                    title = state.title,
                    author = state.author,
                    description = state.description,
                    artworkUrl = state.artworkUrl.toString()
                )
            )
        }
    }

    internal fun unsubscribe(state: FeedViewScreenState) {
        viewModelScope.launch(Dispatchers.IO) {
            feedRepository.deleteById(state.feedId)
        }
    }

    private fun FeedRemote.toScreenState(): FeedViewScreenState = FeedViewScreenState(
        feedId = id,
        title = title,
        author = author,
        description = description,
        artworkUrl = URI(artworkUrl)
    )

}