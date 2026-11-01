package com.calmperson.app.discover_screen.feed_greed

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.calmperson.navigation.FeedGrid
import com.calmperson.podcast_index.api.NetworkResult
import com.calmperson.podcast_index.api.PodcastIndexRepository
import com.calmperson.podcast_index.api.model.FeedList
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.collections.map

@HiltViewModel
class FeedGridViewModel @Inject constructor(
    private val podcastIndexRepository: PodcastIndexRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _state: MutableStateFlow<FeedGridScreenState> = MutableStateFlow(FeedGridScreenState.Loading)
    val state: StateFlow<FeedGridScreenState>
        get() = _state.asStateFlow()

    init {
        val route = savedStateHandle.toRoute<FeedGrid>()
        val categoryId: Int = route.categoryId
        load(categoryId)
    }

    fun load(categoryId: Int) {
        viewModelScope.launch {
            podcastIndexRepository.trending(categoryId).collect { result ->
                _state.value = when (result) {
                    NetworkResult.Loading -> FeedGridScreenState.Loading
                    is NetworkResult.Error -> FeedGridScreenState.Error(result.exception.message ?: "Something went wrong")
                    is NetworkResult.Success<FeedList> -> FeedGridScreenState.Ready(
                        data = result.data.feeds.map {
                            FeedGridScreenData(
                                id = it.id,
                                title = it.title,
                                author = it.author,
                                imageUrl = it.image
                            )
                        }
                    )
                }
            }
        }
    }

}