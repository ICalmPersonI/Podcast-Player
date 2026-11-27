package com.calmperson.player.player_control_screen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.calmperson.local_persistence.api.EpisodeRepository
import com.calmperson.local_persistence.api.model.EpisodeLocal
import com.calmperson.podcast_index.api.NetworkError
import com.calmperson.podcast_index.api.NetworkResult
import com.calmperson.podcast_index.api.PodcastIndexRepository
import com.calmperson.podcast_index.api.model.EpisodeRemote
import com.calmperson.podcast_index.api.model.FeedRemote
import com.calmperson.typography.UiState
import com.calmperson.typography.toUiState
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.net.URI

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel(assistedFactory = PlayerControlScreenViewModel.Factory::class)
class PlayerControlScreenViewModel @AssistedInject constructor(
    private val episodeRepository: EpisodeRepository,
    private val podcastIndexRepository: PodcastIndexRepository,
    @Assisted private val episodeId: Long
) : ViewModel() {

    @AssistedFactory
    interface Factory {
        fun create(episodeId: Long): PlayerControlScreenViewModel
    }

    internal val isLiked: StateFlow<Boolean> = episodeRepository.findById(episodeId)
        .map { it != null }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = false
        )

    private val _state = MutableStateFlow<UiState<PlayerControlScreenState, NetworkError>>(UiState.Idle)
    internal val state: StateFlow<UiState<PlayerControlScreenState, NetworkError>>
        get() = _state.asStateFlow()

    init {
        updateState()
    }

    private var episodeJob: Job? = null
    internal fun updateState() {
        episodeJob?.cancel()
        episodeJob = viewModelScope.launch {
            podcastIndexRepository.getEpisodeByEpisodeId(episodeId).flatMapLatest { result ->
                when (result) {
                    NetworkResult.Loading -> flowOf(UiState.Loading)
                    is NetworkResult.Error -> flowOf(UiState.Error(result.error))
                    is NetworkResult.Success -> {
                        val episode = result.data
                        podcastIndexRepository.getFeedByFeedId(episode.feedId).map { feedResult ->
                            feedResult.toUiState { feed -> episode.toScreenState(feed) }
                        }
                    }
                }
            }.collect { state ->
                _state.value = state
            }
        }
    }

    private fun EpisodeRemote.toScreenState(feed: FeedRemote): PlayerControlScreenState {
        return PlayerControlScreenState(
            title = title,
            author = feed.author,
            description = description,
            artworkUrl = URI(artworkUrl),
            episodeSourceUrl = URI(sourceUrl),
            feedId = feed.id,
            episodeId = id,
            publishedAt = publishedAt
        )
    }

    internal fun like(uiState: PlayerControlScreenState) {
        viewModelScope.launch {
            episodeRepository.put(
                EpisodeLocal(
                    id = uiState.episodeId,
                    title = uiState.title,
                    author = uiState.author,
                    description = uiState.description,
                    artworkUrl = uiState.artworkUrl.toString(),
                    sourceUrl = uiState.episodeSourceUrl.toString(),
                    publishedAt = uiState.publishedAt
                )
            )
        }
    }

    internal fun unlike(uiState: PlayerControlScreenState) {
        viewModelScope.launch {
            episodeRepository.deleteById(uiState.episodeId)
        }
    }

}