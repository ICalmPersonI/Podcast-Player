package com.calmperson.player

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.calmperson.local_persistence.api.EpisodeRepository
import com.calmperson.podcast_index.api.NetworkResult
import com.calmperson.podcast_index.api.PodcastIndexRepository
import com.calmperson.podcast_index.api.model.Episode
import com.calmperson.typography.UiState
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel(
    assistedFactory = PlayerControlScreenViewModel.Factory::class
)
class PlayerControlScreenViewModel @AssistedInject constructor(
    private val episodeRepository: EpisodeRepository,
    private val podcastIndexRepository: PodcastIndexRepository,
    @Assisted private val episodeId: Long,
    @Assisted private val author: String
) : ViewModel() {

    @AssistedFactory
    interface Factory {
        fun create(episodeId: Long, author: String): PlayerControlScreenViewModel
    }

    val isLiked: StateFlow<Boolean> = episodeRepository.findById(episodeId).map { it != null }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = false
    )

    private val _likeState = MutableStateFlow<UiState<Unit>>(UiState.Idle)
    val likeState: StateFlow<UiState<Unit>> = _likeState.asStateFlow()

    fun like() {
        viewModelScope.launch(Dispatchers.IO) {
            podcastIndexRepository.getEpisodeByEpisodeId(episodeId).collect { result ->
                _likeState.value =  when (result) {
                    NetworkResult.Loading -> UiState.Loading
                    is NetworkResult.Error -> UiState.Error(result.exception.message)
                    is NetworkResult.Success<Episode> -> {
                        val data = result.data.episode
                        episodeRepository.put(
                            com.calmperson.local_persistence.api.model.Episode(
                                id = data.id,
                                title = data.title,
                                author = author,
                                description = data.description,
                                artworkUrl = data.artworkUrl,
                                sourceUrl = data.sourceUrl,
                            )
                        )
                        UiState.Idle
                    }
                }
            }
        }
    }

    fun unlike() {
        viewModelScope.launch(Dispatchers.IO) {
            val episode = episodeRepository.findById(episodeId).first() ?: return@launch
            episodeRepository.remove(episode)
        }
    }

}