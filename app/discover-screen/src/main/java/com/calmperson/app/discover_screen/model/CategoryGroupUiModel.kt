package com.calmperson.app.discover_screen.model

import com.calmperson.podcast_index.api.model.Categories

data class CategoryGroupUiModel(
    val group: CategoryGroup,
    val categories: List<Categories.Category>
)