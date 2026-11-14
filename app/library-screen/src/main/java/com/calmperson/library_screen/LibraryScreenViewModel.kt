package com.calmperson.library_screen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.calmperson.library_screen.model.EpisodeUiModel
import com.calmperson.library_screen.model.FeedUiModel
import com.calmperson.local_persistence.api.EpisodeRepository
import com.calmperson.local_persistence.api.FeedRepository
import com.calmperson.local_persistence.api.model.Episode
import com.calmperson.local_persistence.api.model.Feed
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class LibraryScreenViewModel @Inject constructor(
    feedRepository: FeedRepository,
    episodeRepository: EpisodeRepository
) : ViewModel() {

    internal val feeds = feedRepository.getAll().map { list -> list.map { it.toUiModel() } }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    internal val episodes = episodeRepository.getAll().map { list -> list.map { it.toUiModel() } }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    private fun Feed.toUiModel(): FeedUiModel = FeedUiModel(
        id = id,
        title = title,
        author = author,
        description = description,
        imageUrl = imageUrl
    )

    private fun Episode.toUiModel(): EpisodeUiModel = EpisodeUiModel(
        id = id,
        title = title,
        description = description,
        artworkUrl = artworkUrl,
        sourceUrl = sourceUrl
    )

}