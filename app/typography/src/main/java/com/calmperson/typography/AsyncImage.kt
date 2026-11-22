package com.calmperson.typography

import android.net.Uri
import android.util.Log
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import coil3.compose.AsyncImagePainter
import coil3.compose.rememberAsyncImagePainter
import coil3.compose.rememberConstraintsSizeResolver
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.calmperson.typography.theme.Dimens

@Composable
fun AsyncImage(
    modifier: Modifier = Modifier,
    imageUrl: Uri?,
    crossfade: Boolean = true
) {
    val context = LocalContext.current

    val sizeResolver = rememberConstraintsSizeResolver()

    val request = remember(imageUrl) {
        ImageRequest.Builder(context)
            .data(imageUrl)
            .size(sizeResolver)
            .crossfade(crossfade)
            .listener(
                onError = { _, result ->
                    Log.e(
                        "Coil",
                        "Error loading image: $imageUrl",
                        result.throwable
                    )
                }
            )
            .build()
    }

    val painter = rememberAsyncImagePainter(
        model = request,
        contentScale = ContentScale.Crop
    )

    val state by painter.state.collectAsState()

    Box(
        modifier = modifier
            .then(sizeResolver)
            .clip(RoundedCornerShape(Dimens.RadiusM)),
        contentAlignment = Alignment.Center
    ) {
        when (state) {
            AsyncImagePainter.State.Empty,
            is AsyncImagePainter.State.Loading -> ShimmerBox(
                modifier = Modifier.fillMaxSize()
            )
            is AsyncImagePainter.State.Error -> NoImage(
                modifier = Modifier.fillMaxSize()
            )
            is AsyncImagePainter.State.Success -> Image(
                modifier = Modifier.fillMaxSize(),
                painter = painter,
                contentDescription = null,
                contentScale = ContentScale.Crop
            )
        }
    }
}

@Composable
private fun NoImage(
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
private fun ShimmerBox(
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
        label = "shimmer_translate"
    )

    val brush = Brush.linearGradient(
        colors = shimmerColors,
        start = Offset(translateAnim - 150f, 0f),
        end = Offset(translateAnim + 150f, 0f)
    )

    Box(modifier = modifier.background(brush))
}