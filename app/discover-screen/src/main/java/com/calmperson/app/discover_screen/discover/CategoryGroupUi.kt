package com.calmperson.app.discover_screen.discover

import com.calmperson.podcast_index.api.model.Categories

data class CategoryGroupUi(
    val group: CategoryGroup,
    val categories: List<Categories.Category>
)