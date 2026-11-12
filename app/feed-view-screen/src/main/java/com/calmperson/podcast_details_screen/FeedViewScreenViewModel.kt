package com.calmperson.podcast_details_screen

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.calmperson.local_persistence.api.EpisodeRepository
import com.calmperson.local_persistence.api.FeedRepository
import com.calmperson.local_persistence.api.model.Episode
import com.calmperson.local_persistence.api.model.Feed
import com.calmperson.navigation.FeedView
import com.calmperson.podcast_details_screen.model.EpisodeUiModel
import com.calmperson.podcast_index.api.NetworkResult
import com.calmperson.podcast_index.api.PodcastIndexRepository
import com.calmperson.podcast_index.api.model.EpisodeList
import com.calmperson.typography.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FeedViewScreenViewModel @Inject constructor(
    private val podcastIndexRepository: PodcastIndexRepository,
    private val feedRepository: FeedRepository,
    private val episodeRepository: EpisodeRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _state: MutableStateFlow<FeedViewScreenState> = MutableStateFlow(FeedViewScreenState.Loading)
    val state: StateFlow<FeedViewScreenState>
        get() = _state.asStateFlow()

    val feedId: Long

    init {
        val route = savedStateHandle.toRoute<FeedView>()
        this.feedId = route.feedId
        loadFeed()
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    private fun loadFeed() {
        viewModelScope.launch {
            podcastIndexRepository.getFeedByFeedId(feedId).flatMapLatest { result ->
                when (result) {
                    is NetworkResult.Error -> flowOf(FeedViewScreenState.Error(result.exception.message ?: "Unknown error"))
                    NetworkResult.Loading -> flowOf(FeedViewScreenState.Loading)
                    is NetworkResult.Success<com.calmperson.podcast_index.api.model.Feed> -> {
                        val feed = result.data.feed
                        podcastIndexRepository.getEpisodesByFeedId(feedId)
                            .flatMapLatest { result ->
                                when (result) {
                                    is NetworkResult.Error -> {
                                        flowOf(FeedViewScreenState.Error(result.exception.message ?: "Unknown error"))
                                    }
                                    NetworkResult.Loading -> {
                                        flowOf(FeedViewScreenState.Loading)
                                    }
                                    is NetworkResult.Success<EpisodeList> -> {
                                        val items = result.data.items
                                        val episodeIds = items.map { it.id }

                                        episodeRepository.observeLikedStatusForIds(episodeIds).map { likedIdsList ->
                                            val likedSet = likedIdsList.toSet()

                                            val uiModels = items.map { item ->
                                                EpisodeUiModel(
                                                    id = item.id,
                                                    title = item.title,
                                                    description = item.description,
                                                    artworkUrl = item.artworkUrl,
                                                    sourceUrl = item.sourceUrl,
                                                    isLiked = likedSet.contains(item.id)
                                                )
                                            }
                                            FeedViewScreenState.Ready(
                                                feedId = feedId,
                                                title = feed.title,
                                                author = feed.author,
                                                description = feed.author,
                                                imageUrl = feed.imageUrl,
                                                episodes = uiModels
                                            )
                                        }
                                    }
                                }
                            }
                    }
                }

            }.collect { uiState ->
                _state.value = uiState
            }
        }
    }

    val isSubscribed: StateFlow<Boolean> = feedRepository.findById(feedId)
        .map { it != null }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = false
        )

    fun subscribe(uiState: FeedViewScreenState.Ready) {
        viewModelScope.launch(Dispatchers.IO) {
            feedRepository.put(
                Feed(
                    id = uiState.feedId,
                    title = uiState.title,
                    author = uiState.author,
                    description = uiState.description,
                    imageUrl = uiState.imageUrl
                )
            )
        }
    }

    fun unsubscribe() {
        viewModelScope.launch(Dispatchers.IO) {
            val feed = feedRepository.findById(feedId).first() ?: return@launch
            feedRepository.remove(feed)
        }
    }

    fun likeEpisode(data: EpisodeUiModel, author: String) {
        viewModelScope.launch(Dispatchers.IO) {
            episodeRepository.put(
                Episode(
                    id = data.id,
                    title = data.title,
                    author = author,
                    description = data.description,
                    artworkUrl = data.artworkUrl,
                    sourceUrl = data.sourceUrl,
                )
            )
        }
    }

    fun unlikeEpisode(data: EpisodeUiModel) {
        viewModelScope.launch(Dispatchers.IO) {
            val episode = episodeRepository.findById(data.id).first() ?: return@launch
            episodeRepository.remove(episode)
        }
    }

}