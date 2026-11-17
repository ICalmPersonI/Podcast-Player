package com.calmperson.library_screen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.calmperson.library_screen.model.EpisodeUiModel
import com.calmperson.library_screen.model.FeedUiModel
import com.calmperson.local_persistence.api.EpisodeRepository
import com.calmperson.local_persistence.api.FeedRepository
import com.calmperson.local_persistence.api.model.EpisodeLocal
import com.calmperson.local_persistence.api.model.FeedLocal
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LibraryScreenViewModel @Inject constructor(
    private val feedRepository: FeedRepository,
    private val episodeRepository: EpisodeRepository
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

    internal fun deleteFeed(feedId: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            val feed = feedRepository.findById(feedId).first() ?: return@launch
            feedRepository.remove(feed)
        }
    }

    internal fun deleteEpisode(episodeId: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            val episode = episodeRepository.findById(episodeId).first() ?: return@launch
            episodeRepository.remove(episode)
        }
    }

    private fun FeedLocal.toUiModel(): FeedUiModel = FeedUiModel(
        id = id,
        title = title,
        author = author,
        description = description,
        imageUrl = imageUrl
    )

    private fun EpisodeLocal.toUiModel(): EpisodeUiModel = EpisodeUiModel(
        id = id,
        title = title,
        description = description,
        artworkUrl = artworkUrl,
        sourceUrl = sourceUrl
    )

}