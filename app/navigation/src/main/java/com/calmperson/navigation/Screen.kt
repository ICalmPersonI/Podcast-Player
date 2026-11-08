package com.calmperson.navigation

import kotlinx.serialization.Serializable
import com.calmperson.typography.R

@Serializable
data class FeedView(
    val feedId: Long,
    val title: String,
    val author: String,
    val description: String,
    val imageUrl: String
)

@Serializable
data class FeedGrid(
    val categoryId: Long
)

@Serializable
sealed class BottomBarItem(val title: String, val iconResId: Int) {
    @Serializable
    object Discover : BottomBarItem("Discover", R.drawable.home)
    @Serializable
    object Library : BottomBarItem("Library", R.drawable.library)
}