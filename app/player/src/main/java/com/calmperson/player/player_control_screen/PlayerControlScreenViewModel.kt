package com.calmperson.player.player_control_screen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.calmperson.local_persistence.api.EpisodeRepository
import com.calmperson.podcast_index.api.NetworkResult
import com.calmperson.podcast_index.api.PodcastIndexRepository
import com.calmperson.typography.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
@OptIn(ExperimentalCoroutinesApi::class)
class PlayerControlScreenViewModel @Inject constructor(
    private val episodeRepository: EpisodeRepository,
    private val podcastIndexRepository: PodcastIndexRepository
) : ViewModel() {

    private val episodeId = MutableStateFlow<Long?>(null)

    val isLiked: StateFlow<Boolean> = episodeId.filterNotNull().flatMapLatest { id ->
        episodeRepository.findById(id).map { it != null }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = false
    )

    val state: StateFlow<UiState<PlayerControlScreenState>> = episodeId.filterNotNull().flatMapLatest { id ->
        podcastIndexRepository
            .getEpisodeByEpisodeId(id)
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
                                            feedId = episode.feedId,
                                            episodeId = episode.id
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = UiState.Idle
    )

    fun updateState(episodeId: Long) {
        this.episodeId.value = episodeId
    }

    fun like(uiState: UiState.Success<PlayerControlScreenState>) {
        viewModelScope.launch(Dispatchers.IO) {
            episodeRepository.put(
                com.calmperson.local_persistence.api.model.Episode(
                    id = uiState.data.episodeId,
                    title = uiState.data.title,
                    author = uiState.data.author,
                    description = uiState.data.description,
                    artworkUrl = uiState.data.artworkUrl,
                    sourceUrl = uiState.data.episodeSourceUrl,
                )
            )
        }
    }

    fun unlike(uiState: UiState.Success<PlayerControlScreenState>) {
        viewModelScope.launch(Dispatchers.IO) {
            val episode = episodeRepository.findById(uiState.data.episodeId).first() ?: return@launch
            episodeRepository.remove(episode)
        }
    }

}