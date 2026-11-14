package com.calmperson.app.discover_screen.discover

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.calmperson.app.discover_screen.model.CategoryGroup
import com.calmperson.app.discover_screen.model.CategoryGroupUiModel
import com.calmperson.app.discover_screen.model.CategoryId
import com.calmperson.podcast_index.api.NetworkResult
import com.calmperson.podcast_index.api.PodcastIndexRepository
import com.calmperson.podcast_index.api.model.Categories
import com.calmperson.typography.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class DiscoverScreenViewModel @Inject constructor(
    podcastIndexRepository: PodcastIndexRepository
) : ViewModel() {

    internal val categories: StateFlow<UiState<List<CategoryGroupUiModel>>> = podcastIndexRepository.getCategories()
        .map { result ->
            when (result) {
                NetworkResult.Loading -> UiState.Loading
                is NetworkResult.Error -> UiState.Error(result.exception.message)
                is NetworkResult.Success<Categories> -> UiState.Success(
                    data = result.data.list.toCategoryGroups()
                )
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = UiState.Loading
        )

    private fun List<Categories.Category>.toCategoryGroups(): List<CategoryGroupUiModel> {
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