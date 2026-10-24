package com.calmperson.typography

import androidx.compose.foundation.Image
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource

@Composable
fun ImagePlaceholder(
    modifier: Modifier = Modifier
) {
    Image(
        modifier = modifier,
        painter = painterResource(R.drawable.image_placeholder),
        contentDescription = stringResource(R.string.discovery_screen_item_image_description),
        colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.onSurface)
    )
}