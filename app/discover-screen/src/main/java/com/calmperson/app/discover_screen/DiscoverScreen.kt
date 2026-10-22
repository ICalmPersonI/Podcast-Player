package com.calmperson.app.discover_screen

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.calmperson.remote_repository.api.NetworkResult
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel

@Composable
fun DiscoverScreen(
    modifier: Modifier = Modifier,
    viewModel: DiscoverScreenViewModel = hiltViewModel()
) {
    val result by viewModel.result.collectAsStateWithLifecycle()

    val text = when (result) {
        NetworkResult.Loading -> "Loading...."
        is NetworkResult.Success<String> -> (result as NetworkResult.Success<String>).data
        is NetworkResult.Error -> (result as NetworkResult.Error).exception.message ?: "Something went wrong"
    }

    Text(
        text = text
    )
}