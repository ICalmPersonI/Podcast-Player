package com.calmperson.typography

import android.net.Uri
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layout
import androidx.core.net.toUri
import com.calmperson.podcast_index.api.NetworkError
import com.calmperson.podcast_index.api.NetworkResult
import java.net.URI

fun Modifier.parallaxLayoutModifier(state: LazyListState, rate: Int): Modifier {
    return layout { measurable, constraints ->
        val placeable = measurable.measure(constraints)
        val scrollOffset =
            if (state.firstVisibleItemIndex == 0) state.firstVisibleItemScrollOffset else 0
        val height = if (rate > 0) scrollOffset / rate else scrollOffset

        layout(placeable.width, placeable.height) {
            placeable.place(0, height)
        }
    }
}

fun Modifier.headerFadeModifier(state: LazyListState, headerHeightPx: Float): Modifier {
    return graphicsLayer {
        val scrollOffset = if (state.firstVisibleItemIndex == 0) {
            state.firstVisibleItemScrollOffset.toFloat()
        } else {
            headerHeightPx
        }
        alpha = (1f - (scrollOffset / headerHeightPx)).coerceIn(0f, 1f)
    }
}

fun <T, R> NetworkResult<T>.toUiState(
    success: (T) -> R
): UiState<R, NetworkError> = when (this) {
    is NetworkResult.Loading -> UiState.Loading
    is NetworkResult.Error -> UiState.Error(error)
    is NetworkResult.Success -> UiState.Success(success(this.data))
}

fun URI.toAndroidUri(): Uri = this.toString().toUri()