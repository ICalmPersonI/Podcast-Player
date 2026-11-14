package com.calmperson.navigation

import kotlinx.serialization.Serializable
import com.calmperson.typography.R

@Serializable
data class FeedView(val feedId: Long)

@Serializable
data class FeedGrid(val categoryId: Int, val title: String)

@Serializable
sealed class BottomBarItem(val title: String, val iconResId: Int) {
    @Serializable
    object Discover : BottomBarItem("Discover", R.drawable.home)
    @Serializable
    object Library : BottomBarItem("Library", R.drawable.library)
}