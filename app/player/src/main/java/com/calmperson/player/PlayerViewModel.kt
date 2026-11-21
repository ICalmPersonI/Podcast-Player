package com.calmperson.player

import androidx.core.net.toUri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.calmperson.local_persistence.api.PlayerStateRepository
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
                    val episode = episodeResult.data
                    podcastIndexRepository.getFeedByFeedId(episode.feedId).map { feedResult ->
                        feedResult.toUiState { feed -> episode.toMetadata(feed.author) }
                    }
                }
            }
        }
    }

    private fun EpisodeRemote.toMetadata(author: String): PlayerMetadata {
        return PlayerMetadata(
            id = id.toString(),
            title = title,
            author = author,
            description = description,
            artworkUri = artworkUrl.toUri(),
            sourceUri = sourceUrl.toUri()
        )
    }

    fun setEpisode(episodeId: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            playerStateRepository.setEpisodeId(episodeId)
        }
    }

}