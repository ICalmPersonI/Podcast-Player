package com.calmperson.library_screen.search_bar

import androidx.core.net.toUri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.calmperson.library_screen.folder.Folder
import com.calmperson.library_screen.model.EpisodeUiModel
import com.calmperson.library_screen.model.FeedUiModel
import com.calmperson.local_persistence.api.EpisodeRepository
import com.calmperson.local_persistence.api.FeedRepository
import com.calmperson.local_persistence.api.model.EpisodeLocal
import com.calmperson.local_persistence.api.model.FeedLocal
import com.calmperson.typography.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.withContext
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds

@OptIn(FlowPreview::class)
@HiltViewModel
class LibraryScreenSearchBarViewModel @Inject constructor(
    private val feedRepository: FeedRepository,
    private val episodeRepository: EpisodeRepository
) : ViewModel() {

    private val _searchBarTextFiled: MutableStateFlow<String> = MutableStateFlow("")
    internal val searchBarTextField: StateFlow<String>
        get() = _searchBarTextFiled.asStateFlow()

    private val folder: MutableStateFlow<Folder> = MutableStateFlow(Folder.Feeds)

    internal val searchResult: StateFlow<UiState<SearchResult, Nothing>> = combine(
        folder,
        _searchBarTextFiled.debounce(400.milliseconds)
    ) { (folder, query) ->
        Pair(folder as Folder, query as String)
    }.map { (folder, query) ->
        if (query.isBlank()) {
            return@map UiState.Idle
        }
        return@map withContext(Dispatchers.IO) {
            when (folder) {
                Folder.Feeds -> {
                    val feeds = feedRepository.findBy(query).map { it.toUiModel() }
                    UiState.Success(SearchResult.Feeds(feeds))
                }
                Folder.Episodes -> {
                    val episodes = episodeRepository.findBy(query).map { it.toUiModel() }
                    UiState.Success(SearchResult.Episodes(episodes))
                }
            }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = UiState.Idle
    )

    internal fun updateSearchBarTextField(value: String) {
        _searchBarTextFiled.value = value
    }

    internal fun setFolder(folder: Folder) {
        this.folder.value = folder
    }

    private fun FeedLocal.toUiModel(): FeedUiModel = FeedUiModel(
        id = id,
        title = title,
        author = author,
        description = description,
        imageUrl = artworkUrl.toUri(),
        savedAt = savedAt,
    )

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