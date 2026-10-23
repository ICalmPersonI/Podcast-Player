package com.calmperson.app.discover_screen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.calmperson.podcast_index.api.NetworkResult
import com.calmperson.podcast_index.api.PodcastIndexRepository
import com.calmperson.podcast_index.api.PodcastSearchResponse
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

    val result: StateFlow<NetworkResult<List<PodcastSearchResponse.PodcastFeed>>> = podcastIndexRepository.search("batman university").stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = NetworkResult.Loading
    )

}