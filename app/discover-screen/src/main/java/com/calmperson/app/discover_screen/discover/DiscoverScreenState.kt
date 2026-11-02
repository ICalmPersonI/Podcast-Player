package com.calmperson.app.discover_screen.discover

sealed interface DiscoverScreenState {
    object Loading : DiscoverScreenState
    class Error(val message: String) : DiscoverScreenState
    class Ready(val categories: List<CategoryGroupUi>) : DiscoverScreenState
}