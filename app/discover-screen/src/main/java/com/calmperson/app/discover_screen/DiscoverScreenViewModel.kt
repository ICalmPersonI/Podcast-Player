package com.calmperson.app.discover_screen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.calmperson.podcast_index.api.NetworkResult
import com.calmperson.podcast_index.api.PodcastIndexRepository
import com.calmperson.podcast_index.api.model.FeedList
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class DiscoverScreenViewModel @Inject constructor(
    private val podcastIndexRepository: PodcastIndexRepository
) : ViewModel() {

    val state: StateFlow<DiscoveryScreenState> = podcastIndexRepository.search("Food")
        .map { result ->
            when (result) {
                NetworkResult.Loading -> DiscoveryScreenState.Loading
                is NetworkResult.Error -> DiscoveryScreenState.Error(result.exception.message ?: "Something went wrong")
                is NetworkResult.Success<FeedList> -> DiscoveryScreenState.Ready(
                    data = result.data.feeds.map {
                        DiscoveryScreenData(
                            id = it.id,
                            title = it.title,
                            author = it.author,
                            imageUrl = it.image
                        )
                    }
                )
            }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = DiscoveryScreenState.Loading
    )

}