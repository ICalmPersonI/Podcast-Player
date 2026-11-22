package com.calmperson.library_screen.folder

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxState
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.calmperson.typography.R
import com.calmperson.typography.theme.Dimens

@Composable
internal fun ListItemSwipeToDismissBox(
    modifier: Modifier = Modifier,
    dismissBoxState: SwipeToDismissBoxState = rememberSwipeToDismissBoxState(),
    onDismiss: (SwipeToDismissBoxValue) -> Unit = {},
    content: @Composable (RowScope.() -> Unit)
) {
    SwipeToDismissBox(
        modifier = modifier,
        state = dismissBoxState,
        enableDismissFromStartToEnd = false,
        enableDismissFromEndToStart = true,
        onDismiss = onDismiss,
        backgroundContent = {
            val isThresholdReached = dismissBoxState.targetValue == SwipeToDismissBoxValue.EndToStart

            val animatedBackgroundColor by animateColorAsState(
                targetValue = if (isThresholdReached) {
                    MaterialTheme.colorScheme.background
                } else {
                    MaterialTheme.colorScheme.primary
                },
                animationSpec = tween(300),
                label = "background_color"
            )

            val animatedIconTint by animateColorAsState(
                targetValue = if (isThresholdReached) {
                    MaterialTheme.colorScheme.onBackground
                } else {
                    MaterialTheme.colorScheme.onPrimary
                },
                animationSpec = tween(300),
                label = "icon_tint"
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(animatedBackgroundColor)
                    .padding(horizontal = Dimens.SpacingContent),
                contentAlignment = Alignment.CenterEnd
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = stringResource(R.string.delete_item),
                    tint = animatedIconTint
                )
            }
        },
        content = content
    )
}