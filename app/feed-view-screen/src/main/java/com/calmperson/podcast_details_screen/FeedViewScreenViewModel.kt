package com.calmperson.podcast_details_screen

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.calmperson.navigation.FeedView
import com.calmperson.podcast_index.api.NetworkResult
import com.calmperson.podcast_index.api.PodcastIndexRepository
import com.calmperson.podcast_index.api.model.EpisodeList
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds

@OptIn(FlowPreview::class)
@HiltViewModel
class FeedViewScreenViewModel @Inject constructor(
    private val podcastIndexRepository: PodcastIndexRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _state: MutableStateFlow<FeedViewScreenState> = MutableStateFlow(FeedViewScreenState.Loading)
    val state: StateFlow<FeedViewScreenState>
        get() = _state.asStateFlow()

    val feedId: Long
    val title: String
    val author: String
    val imageUrl: String

    init {
        val route = savedStateHandle.toRoute<FeedView>()

        this.feedId = route.feedId
        this.title = route.title
        this.author = route.author
        this.imageUrl = route.imageUrl

        viewModelScope.launch {
            podcastIndexRepository.getEpisodesByFeedId(feedId).collect { result ->
                when (result) {
                    is NetworkResult.Error -> _state.value = FeedViewScreenState.Error(result.exception.message ?: "Something went wrong")
                    NetworkResult.Loading -> _state.value = FeedViewScreenState.Loading
                    is NetworkResult.Success<EpisodeList> -> _state.value = FeedViewScreenState.Ready(
                        data = result.data
                    )
                }
            }
        }
    }

}