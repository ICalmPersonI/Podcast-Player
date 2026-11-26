package com.calmperson.podcast_details_screen.episode_list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.calmperson.local_persistence.api.EpisodeRepository
import com.calmperson.local_persistence.api.model.EpisodeLocal
import com.calmperson.podcast_details_screen.episode_list.filter.EpisodeListFilterState
import com.calmperson.podcast_details_screen.model.EpisodeUiModel
import com.calmperson.podcast_index.api.NetworkError
import com.calmperson.podcast_index.api.NetworkResult
import com.calmperson.podcast_index.api.PodcastIndexRepository
import com.calmperson.podcast_index.api.model.EpisodeRemote
import com.calmperson.typography.UiState
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.net.URI

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel(assistedFactory = EpisodeListViewModel.Factory::class)
class EpisodeListViewModel @AssistedInject constructor(
    private val podcastIndexRepository: PodcastIndexRepository,
    private val episodeRepository: EpisodeRepository,
    @Assisted private val feedId: Long
) : ViewModel() {

    @AssistedFactory
    interface Factory {
        fun create(feedId: Long): EpisodeListViewModel
    }

    companion object {
        internal val MAX_EPISODES_PER_PAGE_OPTIONS = listOf(10, 25, 50, 100)
    }

    private val _episodeListFilterState = MutableStateFlow(EpisodeListFilterState())
    val filterState: StateFlow<EpisodeListFilterState>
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
                    is NetworkResult.Loading,
                    is NetworkResult.Error -> result
                    is NetworkResult.Success<List<EpisodeRemote>> -> {
                        NetworkResult.Success(
                            data = if (filterState.isDescend) {
                                result.data.sortedByDescending { it.publishedAt }
                            } else {
                                result.data.sortedBy { it.publishedAt }
                            }
                        )
                    }
                }
            }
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
                    artworkUrl = data.artworkUrl.toString(),
                    sourceUrl = data.sourceUrl.toString(),
                    publishedAt = data.publishedAt
                )
            )
        }
    }

    internal fun unlikeEpisode(data: EpisodeUiModel) {
        viewModelScope.launch(Dispatchers.IO) {
            episodeRepository.deleteById(data.id)
        }
    }

    private fun EpisodeRemote.toUiModel(isLiked: Boolean): EpisodeUiModel = EpisodeUiModel(
        id = id,
        title = title,
        description = description,
        artworkUrl = URI(artworkUrl),
        sourceUrl = URI(sourceUrl),
        publishedAt = publishedAt,
        isLiked = isLiked
    )

}