package com.calmperson.library_screen.folder.episode

import androidx.core.net.toUri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import androidx.paging.map
import com.calmperson.library_screen.model.EpisodeUiModel
import com.calmperson.local_persistence.api.EpisodeRepository
import com.calmperson.local_persistence.api.filter.EpisodeSortBy
import com.calmperson.local_persistence.api.filter.OrderBy
import com.calmperson.local_persistence.api.model.EpisodeLocal
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class EpisodeFolderViewModel @Inject constructor(
    private val episodeRepository: EpisodeRepository
) : ViewModel() {

    private val _episodeListFilterState = MutableStateFlow(EpisodeListFilterState())
    val episodeListFilterState: StateFlow<EpisodeListFilterState>
        get() = _episodeListFilterState.asStateFlow()

    internal val episodeList = _episodeListFilterState.flatMapLatest { filterState ->
        episodeRepository.getEpisodes(
            orderBy = if (filterState.isDescend) OrderBy.DESCEND else OrderBy.ASCEND,
            sortBy = when (filterState.sortBy) {
                EpisodeListFilterState.SortBy.TITLE -> EpisodeSortBy.TITLE
                EpisodeListFilterState.SortBy.AUTHOR -> EpisodeSortBy.AUTHOR
                EpisodeListFilterState.SortBy.SAVED_DATE -> EpisodeSortBy.SAVED_DATE
                EpisodeListFilterState.SortBy.RELEASE_DATE -> EpisodeSortBy.RELEASE_DATE
            }
        )
    }.map { pagingData ->
        pagingData.map { it.toUiModel() }
    }.cachedIn(viewModelScope).stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = PagingData.empty()
    )

    internal fun updateEpisodeListFilterState(state: EpisodeListFilterState) {
        _episodeListFilterState.value = state
    }

    internal fun deleteEpisode(episodeId: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            episodeRepository.deleteById(episodeId)
        }
    }

    private fun EpisodeLocal.toUiModel(): EpisodeUiModel = EpisodeUiModel(
        id = id,
        title = title,
        author = author,
        description = description,
        artworkUrl = artworkUrl.toUri(),
        sourceUrl = sourceUrl.toUri(),
        publishedAt = publishedAt,
        savedAt = savedAt
    )

}