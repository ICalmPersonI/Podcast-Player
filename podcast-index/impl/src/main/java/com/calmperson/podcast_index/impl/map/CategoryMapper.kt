package com.calmperson.podcast_index.impl.map

import com.calmperson.podcast_index.api.model.CategoryRemote
import com.calmperson.podcast_index.impl.dto.CategoriesDto

internal object CategoryMapper {

    fun CategoriesDto.toModel(): List<CategoryRemote> = categories.map { category ->
        CategoryRemote(
            id = category.id
        )
    }

}