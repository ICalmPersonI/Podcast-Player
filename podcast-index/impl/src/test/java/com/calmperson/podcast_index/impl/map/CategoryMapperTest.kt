package com.calmperson.podcast_index.impl.map

import com.calmperson.podcast_index.api.model.CategoryRemote
import com.calmperson.podcast_index.impl.dto.CategoriesDto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CategoryMapperTest {

    @Test
    fun `map categories dto to category remote list`() {
        val dto = CategoriesDto(
            status = true,
            description = "Success",
            categories = listOf(
                CategoriesDto.Category(id = 1),
                CategoriesDto.Category(id = 2),
                CategoriesDto.Category(id = 3)
            )
        )

        val result = with(CategoryMapper) {
            dto.toModel()
        }

        assertEquals(
            listOf(
                CategoryRemote(id = 1),
                CategoryRemote(id = 2),
                CategoryRemote(id = 3)
            ),
            result
        )
    }

    @Test
    fun `map empty categories list`() {
        val dto = CategoriesDto(
            status = true,
            description = "Success",
            categories = emptyList()
        )

        val result = with(CategoryMapper) {
            dto.toModel()
        }

        assertTrue(result.isEmpty())
    }
}