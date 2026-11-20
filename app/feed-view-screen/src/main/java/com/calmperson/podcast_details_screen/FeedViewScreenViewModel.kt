package com.calmperson.podcast_details_screen

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.calmperson.local_persistence.api.EpisodeRepository
import com.calmperson.local_persistence.api.FeedRepository
import com.calmperson.local_persistence.api.model.EpisodeLocal
import com.calmperson.local_persistence.api.model.FeedLocal
import com.calmperson.navigation.FeedView
import com.calmperson.podcast_details_screen.episode_list.filter.EpisodeListFilterState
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
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class FeedViewScreenViewModel @Inject constructor(
    private val podcastIndexRepository: PodcastIndexRepository,
    private val feedRepository: FeedRepository,
    private val episodeRepository: EpisodeRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    companion object {
        internal val MAX_EPISODES_PER_PAGE_OPTIONS = listOf(10, 20, 30, 40, 50)
    }

    private val feedId: Long

    private val _state = MutableStateFlow<UiState<FeedViewScreenState, NetworkError>>(UiState.Loading)
    internal val state: StateFlow<UiState<FeedViewScreenState, NetworkError>>
        get() = _state.asStateFlow()

    init {
        val route = savedStateHandle.toRoute<FeedView>()
        this.feedId = route.feedId
        loadFeed()
    }

    private val _episodeListFilterState = MutableStateFlow(EpisodeListFilterState())
    val episodeListFilterState: StateFlow<EpisodeListFilterState>
        get() = _episodeListFilterState.asStateFlow()

    fun updateEpisodeListFilterState(state: EpisodeListFilterState) {
        _episodeListFilterState.value = state
    }

    private val _episodes = MutableStateFlow<NetworkResult<List<EpisodeRemote>>>(NetworkResult.Loading)
    internal val episodes: StateFlow<UiState<List<EpisodeUiModel>, NetworkError>> = _episodes.flatMapLatest { result ->
        when (result) {
            NetworkResult.Loading -> flowOf(UiState.Loading)
            is NetworkResult.Error -> flowOf(UiState.Error(result.error))
            is NetworkResult.Success<List<EpisodeRemote>> -> {
                val episodes = result.data
                val episodeIds = episodes.map { it.id }

                episodeRepository.observeLikedStatusForIds(episodeIds).map { likedIdsList ->
                    val likedSet = likedIdsList.toSet()
                    val uiModels = episodes.map { item ->
                        item.toUiModel(
                            isLiked = likedSet.contains(item.id)
                        )
                    }
                    UiState.Success(uiModels)
                }
            }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = UiState.Loading
    )

    init {
        _episodeListFilterState.onEach { filterState ->
            loadEpisodes(filterState)
        }.launchIn(viewModelScope)
    }

    private var feedJob: Job? = null
    internal fun loadFeed() {
        feedJob?.cancel()
        feedJob = viewModelScope.launch {
            podcastIndexRepository.getFeedByFeedId(feedId).collect { result ->
                _state.value = when (result) {
                    NetworkResult.Loading -> UiState.Loading
                    is NetworkResult.Error -> UiState.Error(result.error)
                    is NetworkResult.Success<FeedRemote> -> {
                        val feed = result.data
                        UiState.Success(
                            FeedViewScreenState(
                                feedId = feedId,
                                title = feed.title,
                                author = feed.author,
                                description = feed.author,
                                imageUrl = feed.imageUrl
                            )
                        )
                    }
                }
            }
        }
    }

    private var episodesJob: Job? = null
    internal fun loadEpisodes(filterState: EpisodeListFilterState) {
        episodesJob?.cancel()
        episodesJob = viewModelScope.launch {
            podcastIndexRepository.getEpisodesByFeedId(
                id = feedId,
                max = filterState.maxItems,
                since = filterState.since
            ).collect { result ->
                _episodes.value = when (result) {
                    is NetworkResult.Success<List<EpisodeRemote>> -> {
                        NetworkResult.Success(
                            data = if (filterState.isDescend) {
                                result.data.sortedByDescending { it.publishedAt }
                            } else {
                                result.data.sortedBy { it.publishedAt }
                            }
                        )
                    }
                    is NetworkResult.Loading,
                    is NetworkResult.Error -> result
                }
            }
        }
    }

    internal val isSubscribed = feedRepository.findById(feedId)
        .map { it != null }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = false
        )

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
        publishedAt = publishedAt,
        isLiked = isLiked
    )

}