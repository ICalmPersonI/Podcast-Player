package com.calmperson.app.discover_screen

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.util.fastJoinToString
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.calmperson.podcast_index.api.NetworkResult
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel

@Composable
fun DiscoverScreen(
    modifier: Modifier = Modifier,
    viewModel: DiscoverScreenViewModel = hiltViewModel()
) {
    val result by viewModel.result.collectAsStateWithLifecycle()

    val text = when (result) {
        NetworkResult.Loading -> "Loading...."
        is NetworkResult.Success<*> -> (result as NetworkResult.Success<List<Any>>).data.fastJoinToString(separator = "\n")
        is NetworkResult.Error -> (result as NetworkResult.Error).exception.message ?: "Something went wrong"
    }

    Text(
        text = text
    )
}