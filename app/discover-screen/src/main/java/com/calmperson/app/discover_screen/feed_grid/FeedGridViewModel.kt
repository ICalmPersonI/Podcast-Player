package com.calmperson.app.discover_screen.feed_grid

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.calmperson.app.discover_screen.model.FeedUiModel
import com.calmperson.navigation.FeedGrid
import com.calmperson.podcast_index.api.NetworkResult
import com.calmperson.podcast_index.api.PodcastIndexRepository
import com.calmperson.podcast_index.api.model.FeedList
import com.calmperson.typography.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FeedGridViewModel @Inject constructor(
    private val podcastIndexRepository: PodcastIndexRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _state: MutableStateFlow<UiState<List<FeedUiModel>>> = MutableStateFlow(UiState.Loading)
    internal val state: StateFlow<UiState<List<FeedUiModel>>>
        get() = _state.asStateFlow()

    init {
        val route = savedStateHandle.toRoute<FeedGrid>()
        val categoryId: Int = route.categoryId
        load(categoryId)
    }

    internal fun load(categoryId: Int) {
        viewModelScope.launch {
            podcastIndexRepository.trending(categoryId).collect { result ->
                _state.value = when (result) {
                    NetworkResult.Loading -> UiState.Loading
                    is NetworkResult.Error -> UiState.Error(result.exception.message)
                    is NetworkResult.Success<FeedList> -> UiState.Success(
                        data = result.data.feeds.map { it.toUiModel() }
                    )
                }
            }
        }
    }

    private fun FeedList.Feed.toUiModel(): FeedUiModel = FeedUiModel(
        id = id,
        title = title,
        author = author,
        description = description,
        imageUrl = imageUrl
    )

}