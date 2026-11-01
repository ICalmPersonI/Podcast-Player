package com.calmperson.app.discover_screen.discovery

sealed interface DiscoveryScreenState {
    object Loading : DiscoveryScreenState
    class Error(val message: String) : DiscoveryScreenState
    class Ready(val categories: List<CategoryGroupUi>) : DiscoveryScreenState
}