package com.calmperson.player

import android.util.Log
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.media3.session.MediaController
import androidx.media3.ui.compose.material3.indicator.LinearProgressIndicator
import coil3.compose.SubcomposeAsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.calmperson.typography.ImagePlaceholder
import com.calmperson.typography.theme.Dimens
import com.calmperson.typography.theme.TextSize
import com.calmperson.typography.theme.interFamily
import com.calmperson.typography.R.drawable

@Composable
fun PlayerMiniControlPane(
    modifier: Modifier = Modifier,
    state: PlayerMiniControlPaneState,
    mediaController: MediaController,
    onClick: () -> Unit = { }
) {
    val context = LocalContext.current

    Column(
        modifier = modifier
    ) {

        LinearProgressIndicator(
            modifier = Modifier.fillMaxWidth(),
            player = mediaController
        )

        ListItem(
            modifier = Modifier.clickable { onClick.invoke() },
            leadingContent = {
                SubcomposeAsyncImage(
                    modifier = Modifier
                        .size(45.dp)
                        .clip(RoundedCornerShape(Dimens.RadiusM)),
                    model = ImageRequest.Builder(context)
                        .data(state.artwork)
                        .crossfade(true)
                        .build(),
                    loading = { ImagePlaceholder() },
                    error = { ImagePlaceholder() },
                    onError = { state ->
                        Log.e(
                            "CoilError",
                            "Error loading image",
                            state.result.throwable
                        )
                    },
                    contentScale = ContentScale.Crop,
                    contentDescription = stringResource(com.calmperson.typography.R.string.discovery_screen_item_image_description),
                )
            },
            headlineContent = {
                Text(
                    modifier = Modifier.wrapContentSize(),
                    text = state.title,
                    fontSize = TextSize.TitleMedium,
                    fontFamily = interFamily,
                    fontWeight = FontWeight.Bold,
                    overflow = TextOverflow.Ellipsis,
                    maxLines = 1
                )
            },
            supportingContent = {
                Text(
                    modifier = Modifier.wrapContentSize(),
                    text = state.author,
                    fontSize = TextSize.BodySmall,
                    fontFamily = interFamily,
                    fontWeight = FontWeight.Normal,
                    overflow = TextOverflow.Ellipsis,
                    maxLines = 1
                )
            },
            trailingContent = {
                ControlButtons(
                    modifier = Modifier,
                    isPlaying = state.isPlaying,
                    mediaController = mediaController
                )
            }
        )
    }

}

@Composable
private fun ControlButtons(
    modifier: Modifier,
    isPlaying: Boolean,
    mediaController: MediaController
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(Dimens.SpacingInternal)
    ) {
        IconButton(
            onClick = { mediaController.seekToPreviousMediaItem() }
        ) {
            Icon(
                modifier = Modifier.fillMaxSize(0.70f),
                painter = painterResource(drawable.step_backward),
                contentDescription = null
            )
        }
        IconButton(
            onClick = { if (mediaController.isPlaying) mediaController.pause() else mediaController.play() }
        ) {
            Icon(
                modifier = Modifier.fillMaxSize(0.9f),
                painter = painterResource(if (isPlaying) drawable.pause else drawable.play),
                contentDescription = null
            )
        }
        IconButton(
            onClick = { mediaController.seekToNextMediaItem() }
        ) {
            Icon(
                modifier = Modifier.fillMaxSize(0.70f),
                painter = painterResource(drawable.step_forward),
                contentDescription = null
            )
        }
    }
}