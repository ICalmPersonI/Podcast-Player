package com.calmperson.podcast_details_screen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.calmperson.local_persistence.api.EpisodeRepository
import com.calmperson.local_persistence.api.FeedRepository
import com.calmperson.local_persistence.api.model.EpisodeLocal
import com.calmperson.local_persistence.api.model.FeedLocal
import com.calmperson.podcast_details_screen.model.EpisodeUiModel
import com.calmperson.podcast_index.api.NetworkError
import com.calmperson.podcast_index.api.NetworkResult
import com.calmperson.podcast_index.api.PodcastIndexRepository
import com.calmperson.podcast_index.api.model.EpisodeRemote
import com.calmperson.podcast_index.api.model.FeedRemote
import com.calmperson.typography.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FeedViewScreenViewModel @Inject constructor(
    private val podcastIndexRepository: PodcastIndexRepository,
    private val feedRepository: FeedRepository,
    private val episodeRepository: EpisodeRepository
) : ViewModel() {

    private val _state = MutableStateFlow<UiState<FeedViewScreenState, NetworkError>>(UiState.Loading)
    internal val state: StateFlow<UiState<FeedViewScreenState, NetworkError>>
        get() = _state.asStateFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    internal fun loadFeed(feedId: Long) {
        viewModelScope.launch {
            podcastIndexRepository.getFeedByFeedId(feedId).flatMapLatest { result ->
                when (result) {
                    NetworkResult.Loading -> flowOf(UiState.Loading)
                    is NetworkResult.Error -> flowOf(UiState.Error(result.error))
                    is NetworkResult.Success<FeedRemote> -> {
                        val feed = result.data
                        podcastIndexRepository.getEpisodesByFeedId(feedId)
                            .flatMapLatest { result ->
                                when (result) {
                                    NetworkResult.Loading -> flowOf(UiState.Loading)
                                    is NetworkResult.Error -> flowOf(UiState.Error(result.error))
                                    is NetworkResult.Success<List<EpisodeRemote>> -> {
                                        val items = result.data
                                        val episodeIds = items.map { it.id }

                                        episodeRepository.observeLikedStatusForIds(episodeIds).map { likedIdsList ->
                                            val likedSet = likedIdsList.toSet()

                                            val uiModels = items.map { item ->
                                                item.toUiModel(
                                                    isLiked = likedSet.contains(item.id)
                                                )
                                            }
                                            UiState.Success(
                                                FeedViewScreenState(
                                                    feedId = feedId,
                                                    title = feed.title,
                                                    author = feed.author,
                                                    description = feed.author,
                                                    imageUrl = feed.imageUrl,
                                                    episodes = uiModels
                                                )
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

    private val _isSubscribed = MutableStateFlow(false)
    internal val isSubscribed: StateFlow<Boolean>
        get() = _isSubscribed.asStateFlow()

    internal fun updateIsSubscribed(feedId: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            feedRepository.findById(feedId)
                .map { it != null }
                .collect { _isSubscribed.value = it }
        }
    }

    internal fun subscribe(state: FeedViewScreenState) {
        viewModelScope.launch(Dispatchers.IO) {
            feedRepository.put(
                FeedLocal(
                    id = state.feedId,
                    title = state.title,
                    author = state.author,
                    description = state.description,
                    imageUrl = state.imageUrl
                )
            )
        }
    }

    internal fun unsubscribe(state: FeedViewScreenState) {
        viewModelScope.launch(Dispatchers.IO) {
            val feed = feedRepository.findById(state.feedId).first() ?: return@launch
            feedRepository.remove(feed)
        }
    }

    internal fun likeEpisode(data: EpisodeUiModel, author: String) {
        viewModelScope.launch(Dispatchers.IO) {
            episodeRepository.put(
                EpisodeLocal(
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

    internal fun unlikeEpisode(data: EpisodeUiModel) {
        viewModelScope.launch(Dispatchers.IO) {
            val episode = episodeRepository.findById(data.id).first() ?: return@launch
            episodeRepository.remove(episode)
        }
    }

    private fun EpisodeRemote.toUiModel(isLiked: Boolean): EpisodeUiModel = EpisodeUiModel(
        id = id,
        title = title,
        description = description,
        artworkUrl = artworkUrl,
        sourceUrl = sourceUrl,
        isLiked = isLiked
    )

}