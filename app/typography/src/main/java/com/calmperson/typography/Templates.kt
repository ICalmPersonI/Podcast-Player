package com.calmperson.typography

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import com.calmperson.typography.theme.Dimens

fun Modifier.parallaxLayoutModifier(state: LazyListState, rate: Int): Modifier {
    return layout { measurable, constraints ->
        val placeable = measurable.measure(constraints)
        val scrollOffset = if (state.firstVisibleItemIndex == 0) state.firstVisibleItemScrollOffset else 0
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

@Composable
fun NetworkError(
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Image(
            modifier = Modifier.fillMaxSize(0.5f).align(Alignment.CenterHorizontally),
            painter = painterResource(R.drawable.network_off),
            contentDescription = null,
            colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.onSurface)
        )
        Spacer(modifier = Modifier.height(Dimens.SpacingInternal))
        Text(
            modifier = Modifier.wrapContentSize().align(Alignment.CenterHorizontally),
            text = stringResource(R.string.something_went_wrong),
            style = MaterialTheme.typography.titleLarge,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun NoImage(
    modifier: Modifier = Modifier
) {
    Image(
        modifier = modifier,
        painter = painterResource(R.drawable.no_image),
        contentDescription = stringResource(R.string.no_image),
        colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.onSurface)
    )
}

@Composable
fun ShimmerBox(
    modifier: Modifier = Modifier
) {
    val baseColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f)
    val highlightColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.25f)

    val shimmerColors = listOf(baseColor, highlightColor, baseColor)

    val transition = rememberInfiniteTransition(label = "ShimmerTransition")
    val translateAnim by transition.animateFloat(
        initialValue = -300f,
        targetValue = 1200f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = 1000,
                easing = LinearEasing
            ),
            repeatMode = RepeatMode.Restart
        ),
        label = "ShimmerTranslate"
    )

    val brush = Brush.linearGradient(
        colors = shimmerColors,
        start = Offset(translateAnim - 150f, 0f),
        end = Offset(translateAnim + 150f, 0f)
    )

    Box(modifier = modifier.background(brush))
}