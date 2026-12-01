package com.calmperson.typography

import android.net.Uri
import androidx.core.net.toUri
import com.calmperson.podcast_index.api.NetworkError
import com.calmperson.podcast_index.api.NetworkResult
import java.net.URI

fun <T, R> NetworkResult<T>.toUiState(
    success: (T) -> R
): UiState<R, NetworkError> = when (this) {
    is NetworkResult.Loading -> UiState.Loading
    is NetworkResult.Error -> UiState.Error(error)
    is NetworkResult.Success -> UiState.Success(success(this.data))
}

fun URI.toAndroidUri(): Uri = this.toString().toUri()