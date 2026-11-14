package com.calmperson.library_screen.search_bar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.calmperson.library_screen.Folder
import com.calmperson.library_screen.model.EpisodeUiModel
import com.calmperson.library_screen.model.FeedUiModel
import com.calmperson.local_persistence.api.EpisodeRepository
import com.calmperson.local_persistence.api.FeedRepository
import com.calmperson.local_persistence.api.model.Episode
import com.calmperson.local_persistence.api.model.Feed
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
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

    private val _searchResult: MutableStateFlow<SearchResult?> = MutableStateFlow(null)
    internal val searchResult: StateFlow<SearchResult?>
        get() = _searchResult.asStateFlow()

    private val folder: MutableStateFlow<Folder> = MutableStateFlow(Folder.Feeds)

    init {
        viewModelScope.launch {
            combine(
                folder,
                _searchBarTextFiled.debounce(100.milliseconds)
            ) { (mode, query) ->
                Pair(mode as Folder, query as String)
            }.onEach { (folder, query) ->
                if (query.isBlank()) {
                    _searchResult.value = null
                    return@onEach
                }
                withContext(Dispatchers.IO) {
                    _searchResult.value = when (folder) {
                        Folder.Feeds -> SearchResult.Feeds(feedRepository.findByPrefix(query).map { it.toUiModel() })
                        Folder.Episodes -> SearchResult.Episodes(episodeRepository.findByPrefix(query).map { it.toUiModel() })
                    }
                }

            }.stateIn(viewModelScope)
        }
    }

    internal fun updateSearchBarTextField(value: String) {
        _searchBarTextFiled.value = value
    }

    internal fun setFolder(folder: Folder) {
        this.folder.value = folder
    }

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