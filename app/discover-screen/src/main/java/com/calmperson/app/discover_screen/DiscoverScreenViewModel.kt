package com.calmperson.app.discover_screen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.calmperson.remote_repository.api.NetworkResult
import com.calmperson.remote_repository.api.RemoteRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class DiscoverScreenViewModel @Inject constructor(
    private val remoteRepository: RemoteRepository
) : ViewModel() {

    val result: StateFlow<NetworkResult<String>> = remoteRepository.search("batman university").stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = NetworkResult.Loading
    )

}