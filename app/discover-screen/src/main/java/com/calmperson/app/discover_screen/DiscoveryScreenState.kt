package com.calmperson.app.discover_screen

sealed interface DiscoveryScreenState {
    object Loading : DiscoveryScreenState
    class Error(val message: String) : DiscoveryScreenState
    class Ready(val data: List<DiscoveryScreenData>) : DiscoveryScreenState
}