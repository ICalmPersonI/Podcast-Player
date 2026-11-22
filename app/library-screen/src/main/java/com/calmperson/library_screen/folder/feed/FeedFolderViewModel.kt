package com.calmperson.library_screen.folder.feed

import androidx.core.net.toUri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import androidx.paging.map
import com.calmperson.library_screen.model.FeedUiModel
import com.calmperson.local_persistence.api.FeedRepository
import com.calmperson.local_persistence.api.filter.FeedSortBy
import com.calmperson.local_persistence.api.filter.OrderBy
import com.calmperson.local_persistence.api.model.FeedLocal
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
class FeedFolderViewModel @Inject constructor(
    private val feedRepository: FeedRepository
) : ViewModel() {

    private val _feedListFilterState = MutableStateFlow(FeedListFilterState())
    val feedListFilterState: StateFlow<FeedListFilterState>
        get() = _feedListFilterState.asStateFlow()

    internal val feedList = _feedListFilterState.flatMapLatest { filterState ->
        feedRepository.getFeeds(
            orderBy = if (filterState.isDescend) OrderBy.DESCEND else OrderBy.ASCEND,
            sortBy = when (filterState.sortBy) {
                FeedListFilterState.SortBy.TITLE -> FeedSortBy.TITLE
                FeedListFilterState.SortBy.AUTHOR -> FeedSortBy.AUTHOR
                FeedListFilterState.SortBy.SAVED_DATE -> FeedSortBy.SAVED_DATE
            }
        )
    }.map { list ->
        list.map { it.toUiModel() }
    }.cachedIn(viewModelScope).stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = PagingData.empty()
    )

    internal fun updateFeedListFilterState(state: FeedListFilterState) {
        _feedListFilterState.value = state
    }

    internal fun deleteFeed(feedId: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            feedRepository.deleteById(feedId)
        }
    }

    private fun FeedLocal.toUiModel(): FeedUiModel = FeedUiModel(
        id = id,
        title = title,
        author = author,
        description = description,
        imageUrl = imageUrl.toUri(),
        savedAt = savedAt
    )

}