package com.calmperson.player.player_control_screen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.calmperson.local_persistence.api.EpisodeRepository
import com.calmperson.podcast_index.api.NetworkResult
import com.calmperson.podcast_index.api.PodcastIndexRepository
import com.calmperson.podcast_index.api.model.Episode
import com.calmperson.podcast_index.api.model.Feed
import com.calmperson.typography.UiState
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel(
    assistedFactory = PlayerControlScreenViewModel.Factory::class
)
class PlayerControlScreenViewModel @AssistedInject constructor(
    private val episodeRepository: EpisodeRepository,
    private val podcastIndexRepository: PodcastIndexRepository,
    @Assisted private val episodeId: Long
) : ViewModel() {

    @AssistedFactory
    interface Factory {
        fun create(episodeId: Long): PlayerControlScreenViewModel
    }

    val isLiked: StateFlow<Boolean> = episodeRepository.findById(episodeId)
        .map { it != null }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = false
        )

    @OptIn(ExperimentalCoroutinesApi::class)
    val state: StateFlow<UiState<PlayerControlScreenState>> = podcastIndexRepository
        .getEpisodeByEpisodeId(episodeId)
        .flatMapLatest { episodeResult ->
            when (episodeResult) {
                is NetworkResult.Loading -> flowOf(UiState.Loading)
                is NetworkResult.Error -> flowOf(UiState.Error(episodeResult.exception.message))
                is NetworkResult.Success -> {
                    val episode = episodeResult.data.episode

                    podcastIndexRepository.getFeedByFeedId(episode.feedId).map { feedResult ->
                        when (feedResult) {
                            is NetworkResult.Loading -> UiState.Loading
                            is NetworkResult.Error -> UiState.Error(feedResult.exception.message)
                            is NetworkResult.Success -> {
                                val feed = feedResult.data.feed
                                UiState.Success(
                                    PlayerControlScreenState(
                                        title = episode.title,
                                        author = feed.author,
                                        description = episode.description,
                                        artworkUrl = episode.artworkUrl,
                                        episodeSourceUrl = episode.sourceUrl,
                                        feedId = episode.feedId
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = UiState.Loading
        )

    fun like(uiState: UiState.Success<PlayerControlScreenState>) {
        viewModelScope.launch(Dispatchers.IO) {
            episodeRepository.put(
                com.calmperson.local_persistence.api.model.Episode(
                    id = episodeId,
                    title = uiState.data.title,
                    author = uiState.data.author,
                    description = uiState.data.description,
                    artworkUrl = uiState.data.artworkUrl,
                    sourceUrl = uiState.data.episodeSourceUrl,
                )
            )
        }
    }

    fun unlike() {
        viewModelScope.launch(Dispatchers.IO) {
            val episode = episodeRepository.findById(episodeId).first() ?: return@launch
            episodeRepository.remove(episode)
        }
    }

}