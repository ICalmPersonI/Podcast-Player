package com.calmperson.podcast_index.api.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Categories(
    @SerialName("status")
    override val status: Boolean,

    @SerialName("description")
    override val description: String,

    @SerialName("feeds")
    val list: List<Category>
) : ApiResponse {
    @Serializable
    data class Category(
        @SerialName("id")
        val id: Int
    )
}