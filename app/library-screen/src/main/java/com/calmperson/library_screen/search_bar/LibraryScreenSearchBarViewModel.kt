package com.calmperson.library_screen.search_bar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.calmperson.local_persistence.api.EpisodeRepository
import com.calmperson.local_persistence.api.FeedRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.merge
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
    val searchBarTextField: StateFlow<String>
        get() = _searchBarTextFiled.asStateFlow()

    private val _searchResult: MutableStateFlow<SearchResult?> = MutableStateFlow(null)
    val searchResult: StateFlow<SearchResult?>
        get() = _searchResult.asStateFlow()

    private val mode: MutableStateFlow<SearchBarMode> = MutableStateFlow(SearchBarMode.Feeds)

    init {
        viewModelScope.launch {
            combine(
                mode,
                _searchBarTextFiled.debounce(100.milliseconds)
            ) { (mode, query) ->
                Pair(mode as SearchBarMode, query as String)
            }.onEach { (mode, query) ->
                if (query.isBlank()) {
                    _searchResult.value = null
                    return@onEach
                }
                withContext(Dispatchers.IO) {
                    _searchResult.value = when (mode) {
                        SearchBarMode.Episodes -> SearchResult.Episodes(episodeRepository.findByPrefix(query))
                        SearchBarMode.Feeds -> SearchResult.Feeds(feedRepository.findByPrefix(query))
                    }
                }

            }.stateIn(viewModelScope)
        }
    }

    fun updateSearchBarTextField(value: String) {
        _searchBarTextFiled.value = value
    }

    fun setMode(mode: SearchBarMode) {
        this.mode.value = mode
    }

}