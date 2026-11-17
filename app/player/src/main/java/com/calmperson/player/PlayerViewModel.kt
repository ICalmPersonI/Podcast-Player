package com.calmperson.player

import androidx.core.net.toUri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.calmperson.local_persistence.api.PlayerStateRepository
import com.calmperson.podcast_index.api.NetworkError
import com.calmperson.podcast_index.api.NetworkResult
import com.calmperson.podcast_index.api.PodcastIndexRepository
import com.calmperson.typography.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class PlayerViewModel @Inject constructor(
    private val podcastIndexRepository: PodcastIndexRepository,
    private val playerStateRepository: PlayerStateRepository
) : ViewModel() {

    val metadataUiState: StateFlow<UiState<PlayerMetadata, NetworkError>> = playerStateRepository.getEpisodeId()
        .filterNotNull()
        .flatMapLatest(::requestMetadata)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = UiState.Idle
        )

    private suspend fun requestMetadata(episodeId: Long): Flow<UiState<PlayerMetadata, NetworkError>> {
        return podcastIndexRepository.getEpisodeByEpisodeId(episodeId).flatMapLatest { episodeResult ->
            when (episodeResult) {
                is NetworkResult.Loading -> flowOf(UiState.Loading)
                is NetworkResult.Error -> flowOf(UiState.Error(episodeResult.error))
                is NetworkResult.Success -> {
                    val episode = episodeResult.data.episode

                    podcastIndexRepository.getFeedByFeedId(episode.feedId).map { feedResult ->
                        when (feedResult) {
                            is NetworkResult.Loading -> UiState.Loading
                            is NetworkResult.Error -> UiState.Error(feedResult.error)
                            is NetworkResult.Success -> {
                                val feed = feedResult.data.feed
                                UiState.Success(
                                    PlayerMetadata(
                                        id = episodeId.toString(),
                                        title = episode.title,
                                        author = feed.author,
                                        description = episode.description,
                                        artworkUri = episode.artworkUrl.toUri(),
                                        sourceUri = episode.sourceUrl.toUri()
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    fun setEpisode(episodeId: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            playerStateRepository.setEpisodeId(episodeId)
        }
    }

}