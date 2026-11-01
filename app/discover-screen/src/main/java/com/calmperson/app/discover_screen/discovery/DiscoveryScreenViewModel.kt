package com.calmperson.app.discover_screen.discovery

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.calmperson.podcast_index.api.NetworkResult
import com.calmperson.podcast_index.api.PodcastIndexRepository
import com.calmperson.podcast_index.api.model.Categories
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class DiscoveryScreenViewModel @Inject constructor(
    podcastIndexRepository: PodcastIndexRepository
) : ViewModel() {

    val categories: StateFlow<DiscoveryScreenState> = podcastIndexRepository.getCategories()
        .map { result ->
            when (result) {
                NetworkResult.Loading -> DiscoveryScreenState.Loading
                is NetworkResult.Error -> DiscoveryScreenState.Error(result.exception.message ?: "Something went wrong")
                is NetworkResult.Success<Categories> -> DiscoveryScreenState.Ready(result.data.list.toCategoryGroups())
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = DiscoveryScreenState.Loading
        )

    private fun List<Categories.Category>.toCategoryGroups(): List<CategoryGroupUi> {

        val categoriesById = associateBy { it.id }

        val assignedIds = CategoryGroup.entries
            .filter { it != CategoryGroup.OTHER }
            .flatMap { it.categoryIds }
            .toSet()

        val groups = CategoryGroup.entries
            .filter { it != CategoryGroup.OTHER }
            .map { group ->

                CategoryGroupUi(
                    group = group,
                    categories = group.categoryIds
                        .mapNotNull(categoriesById::get)
                )
            }.filter { it.categories.isNotEmpty() }

        val unknownCategories = filter { it.id !in assignedIds }

        return groups + if (unknownCategories.isNotEmpty()) {
            listOf(
                CategoryGroupUi(
                    group = CategoryGroup.OTHER,
                    categories = unknownCategories
                )
            )
        } else {
            emptyList()
        }
    }

}