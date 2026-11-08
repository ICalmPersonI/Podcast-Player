package com.calmperson.podcast_details_screen

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.calmperson.local_persistence.api.FeedRepository
import com.calmperson.local_persistence.api.model.Feed
import com.calmperson.navigation.FeedView
import com.calmperson.podcast_index.api.NetworkResult
import com.calmperson.podcast_index.api.PodcastIndexRepository
import com.calmperson.podcast_index.api.model.EpisodeList
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import okhttp3.Dispatcher
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds

@HiltViewModel
class FeedViewScreenViewModel @Inject constructor(
    private val podcastIndexRepository: PodcastIndexRepository,
    private val feedRepository: FeedRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _state: MutableStateFlow<FeedViewScreenState> = MutableStateFlow(FeedViewScreenState.Loading)
    val state: StateFlow<FeedViewScreenState>
        get() = _state.asStateFlow()

    private val _isSubscribed: MutableStateFlow<Boolean> = MutableStateFlow(false)
    val isSubscribed: StateFlow<Boolean>
        get() = _isSubscribed.asStateFlow()

    val feedId: Long
    val title: String
    val author: String
    val description: String
    val imageUrl: String

    init {
        val route = savedStateHandle.toRoute<FeedView>()

        this.feedId = route.feedId
        this.title = route.title
        this.author = route.author
        this.description = route.description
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

        isSubscribed(feedId)
    }

    fun subscribe() {
        viewModelScope.launch(Dispatchers.IO) {
            feedRepository.put(
                Feed(
                    id = feedId,
                    title = title,
                    author = author,
                    description = "",
                    imageUrl = imageUrl
                )
            )
            _isSubscribed.value = feedRepository.findById(feedId) != null
        }
    }

    fun unsubscribe() {
        viewModelScope.launch(Dispatchers.IO) {
            val feed = feedRepository.findById(feedId) ?: return@launch
            feedRepository.remove(feed)
            _isSubscribed.value = feedRepository.findById(feedId) != null
        }
    }

    private fun isSubscribed(feedId: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            _isSubscribed.value = feedRepository.findById(feedId) != null
        }
    }

}