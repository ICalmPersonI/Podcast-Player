package com.calmperson.app.discover_screen.discover

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.calmperson.app.discover_screen.model.CategoryGroup
import com.calmperson.app.discover_screen.model.CategoryGroupUiModel
import com.calmperson.app.discover_screen.model.CategoryId
import com.calmperson.podcast_index.api.NetworkError
import com.calmperson.podcast_index.api.NetworkResult
import com.calmperson.podcast_index.api.PodcastIndexRepository
import com.calmperson.podcast_index.api.model.CategoryRemote
import com.calmperson.typography.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DiscoverScreenViewModel @Inject constructor(
    private val podcastIndexRepository: PodcastIndexRepository
) : ViewModel() {

    private val _categories = MutableStateFlow<UiState<List<CategoryGroupUiModel>, NetworkError>>(UiState.Loading)
    internal val categories: StateFlow<UiState<List<CategoryGroupUiModel>, NetworkError>>
        get() = _categories.asStateFlow()

    init {
        loadCategories()
    }

    private var categoriesJob: Job? = null
    internal fun loadCategories() {
        categoriesJob?.cancel()
        categoriesJob = viewModelScope.launch {
            podcastIndexRepository.getCategories()
                .map { result ->
                    when (result) {
                        NetworkResult.Loading -> UiState.Loading
                        is NetworkResult.Error -> UiState.Error(result.error)
                        is NetworkResult.Success<List<CategoryRemote>> -> UiState.Success(
                            data = result.data.toCategoryGroups()
                        )
                    }
                }.collect { state ->
                    _categories.value = state
                }
        }
    }

    private fun List<CategoryRemote>.toCategoryGroups(): List<CategoryGroupUiModel> {
        val categoriesById = associateBy { it.id }

        val assignedIds = CategoryGroup.entries
            .filter { it != CategoryGroup.OTHER }
            .flatMap { it.categoryIds }
            .toSet()

        val groups = CategoryGroup.entries
            .filter { it != CategoryGroup.OTHER }
            .map { group ->
                CategoryGroupUiModel(
                    group = group,
                    categories = group.categoryIds.mapNotNull(categoriesById::get).map { CategoryId(it.id) }
                )
            }.filter { it.categories.isNotEmpty() }

        val unknownCategories = filter { it.id !in assignedIds }.map { CategoryId(it.id) }

        return groups + if (unknownCategories.isNotEmpty()) {
            listOf(
                CategoryGroupUiModel(
                    group = CategoryGroup.OTHER,
                    categories = unknownCategories
                )
            )
        } else {
            emptyList()
        }
    }

}