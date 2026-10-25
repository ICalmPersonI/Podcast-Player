package com.calmperson.podcast_details_screen

import android.net.Uri
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.calmperson.navigation.PodcastDetails
import com.calmperson.podcast_index.api.NetworkResult
import com.calmperson.podcast_index.api.PodcastIndexRepository
import com.calmperson.podcast_index.api.model.Episodes
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import androidx.core.net.toUri

@HiltViewModel
class PodcastDetailScreenViewModel @Inject constructor(
    private val podcastIndexRepository: PodcastIndexRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _state: MutableStateFlow<PodcastDetailScreenState> = MutableStateFlow(PodcastDetailScreenState.Loading)
    val state: StateFlow<PodcastDetailScreenState>
        get() = _state.asStateFlow()

    init {
        val route = savedStateHandle.toRoute<PodcastDetails>()
        val feedId: Long = route.feedId
        load(feedId)
    }

    fun load(feedId: Long) {
        viewModelScope.launch {
            podcastIndexRepository.getEpisodesByFeedId(feedId).collect { result ->
                when (result) {
                    is NetworkResult.Error -> _state.value = PodcastDetailScreenState.Error(result.exception.message ?: "Something went wrong")
                    NetworkResult.Loading -> _state.value = PodcastDetailScreenState.Loading
                    is NetworkResult.Success<Episodes> -> _state.value = PodcastDetailScreenState.Ready(
                        data = result.data.items.map {
                            PodcastDetailScreenData(
                                title = it.title,
                                author = "",
                                description = it.description,
                                artworkUri = it.artworkUrl.toUri(),
                                sourceUri = it.sourceUrl.toUri()
                            )
                        }
                    )
                }
            }
        }
    }

}