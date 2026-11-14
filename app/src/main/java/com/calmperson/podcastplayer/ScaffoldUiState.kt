package com.calmperson.podcastplayer

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector

data class ScaffoldUiState(
    val title: String? = null,
    val isTopBarVisible: Boolean = true,
    val isBottomBarVisible: Boolean = true,
    val isNavigationButtonEnabled: Boolean = false,
    val onNavigationClick: () -> Unit = {},
    val actions: List<ScaffoldAction> = emptyList(),
    val searchBar: (@Composable () -> Unit)? = null
)

data class ScaffoldAction(
    val id: String,
    val icon: ImageVector,
    val contentDescription: String,
    val onClick: () -> Unit
)