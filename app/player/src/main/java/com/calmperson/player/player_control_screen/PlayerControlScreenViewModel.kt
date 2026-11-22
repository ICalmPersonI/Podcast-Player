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
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.filterNotNull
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

    internal val isLiked: StateFlow<Boolean> = episodeId.filterNotNull().flatMapLatest { id ->
        episodeRepository.findById(id).map { it != null }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = false
    )

    internal val state: StateFlow<UiState<PlayerControlScreenState, NetworkError>> = episodeId
        .filterNotNull()
        .flatMapLatest(::observeEpisode)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = UiState.Idle
        )

    private fun observeEpisode(id: Long): Flow<UiState<PlayerControlScreenState, NetworkError>> {
        return podcastIndexRepository.getEpisodeByEpisodeId(id).flatMapLatest { result ->
            when (result) {
                is NetworkResult.Loading -> flowOf(UiState.Loading)
                is NetworkResult.Error -> flowOf(UiState.Error(result.error))
                is NetworkResult.Success -> {
                    val episode = result.data
                    podcastIndexRepository.getFeedByFeedId(episode.feedId).map { feedResult ->
                        feedResult.toUiState { feed -> episode.toScreenState(feed) }
                    }
                }
            }
        }
    }

    private fun EpisodeRemote.toScreenState(feed: FeedRemote): PlayerControlScreenState {
        return PlayerControlScreenState(
            title = title,
            author = feed.author,
            description = description,
            artworkUrl = artworkUrl,
            episodeSourceUrl = sourceUrl,
            feedId = feed.id,
            episodeId = id,
            publishedAt = publishedAt
        )
    }

    internal fun updateState(episodeId: Long) {
        this.episodeId.value = episodeId
    }

    internal fun like(uiState: PlayerControlScreenState) {
        viewModelScope.launch(Dispatchers.IO) {
            episodeRepository.put(
                EpisodeLocal(
                    id = uiState.episodeId,
                    title = uiState.title,
                    author = uiState.author,
                    description = uiState.description,
                    artworkUrl = uiState.artworkUrl,
                    sourceUrl = uiState.episodeSourceUrl,
                    publishedAt = uiState.publishedAt
                )
            )
        }
    }

    internal fun unlike(uiState: PlayerControlScreenState) {
        viewModelScope.launch(Dispatchers.IO) {
            episodeRepository.deleteById(uiState.episodeId)
        }
    }

}