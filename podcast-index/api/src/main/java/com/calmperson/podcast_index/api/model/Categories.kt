package com.calmperson.podcast_index.api.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Categories(
    @SerialName("feeds")
    val list: List<Category>
) {
    @Serializable
    data class Category(
        @SerialName("id")
        val id: Long,
        @SerialName("name")
        val name: String
    )
}