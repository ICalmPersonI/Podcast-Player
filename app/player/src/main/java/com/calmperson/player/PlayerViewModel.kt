package com.calmperson.player

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.calmperson.podcast_index.api.NetworkError
import com.calmperson.podcast_index.api.NetworkResult
import com.calmperson.podcast_index.api.PodcastIndexRepository
import com.calmperson.podcast_index.api.model.Episode
import com.calmperson.typography.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PlayerViewModel @Inject constructor(
    private val podcastIndexRepository: PodcastIndexRepository
) : ViewModel() {

    private val _episode: MutableStateFlow<UiState<Episode.Data, NetworkError>> = MutableStateFlow(UiState.Idle)
    val episode: StateFlow<UiState<Episode.Data, NetworkError>>
        get() = _episode.asStateFlow()

    fun requestEpisode(episodeId: Long) {
        viewModelScope.launch {
            podcastIndexRepository.getEpisodeByEpisodeId(episodeId).collect { result ->
                _episode.value = when (result) {
                    NetworkResult.Loading -> UiState.Loading
                    is NetworkResult.Error -> UiState.Error(result.error)
                    is NetworkResult.Success<Episode> -> UiState.Success(result.data.episode)
                }
            }
        }
    }
}