package com.calmperson.podcast_index.impl.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CategoriesDto(
    @SerialName("status")
    override val status: Boolean,

    @SerialName("description")
    override val description: String,

    @SerialName("feeds")
    val categories: List<Category>
) : ApiResponse {
    @Serializable
    data class Category(
        @SerialName("id")
        val id: Int
    )
}