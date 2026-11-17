package com.calmperson.player

import androidx.core.net.toUri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.calmperson.podcast_index.api.NetworkError
import com.calmperson.podcast_index.api.NetworkResult
import com.calmperson.podcast_index.api.PodcastIndexRepository
import com.calmperson.typography.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PlayerViewModel @Inject constructor(
    private val podcastIndexRepository: PodcastIndexRepository
) : ViewModel() {

    private val _metadataUiState = MutableStateFlow<UiState<PlayerMetadata, NetworkError>>(UiState.Idle)
    val metadataUiState: StateFlow<UiState<PlayerMetadata, NetworkError>>
        get() = _metadataUiState.asStateFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    fun requestEpisode(episodeId: Long) {
        viewModelScope.launch {
            podcastIndexRepository.getEpisodeByEpisodeId(episodeId).flatMapLatest { episodeResult ->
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
            }.collect { metadata ->
                _metadataUiState.value = metadata
            }
        }
    }
}