package com.calmperson.typography

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.calmperson.podcast_index.api.NetworkError
import com.calmperson.typography.theme.Dimens

@Composable
fun NetworkErrorPlaceholder(
    modifier: Modifier = Modifier,
    backgroundColor: Color = MaterialTheme.colorScheme.surface,
    error: NetworkError,
    onRetry: () -> Unit = { }
) {
    when (error) {
        NetworkError.Connection,
        NetworkError.Timeout -> TryAgain(modifier = modifier, onRetry = onRetry, backgroundColor = backgroundColor)
        is NetworkError.Http -> {
            when (error.code) {
                429, in 500..599 -> TryAgain(modifier = modifier, onRetry = onRetry, backgroundColor = backgroundColor)
                else -> UnavailableResource(modifier = modifier, backgroundColor = backgroundColor)
            }
        }
        NetworkError.Serialization,
        is NetworkError.EmptyBody,
        is NetworkError.Api,
        is NetworkError.Unknown -> UnavailableResource(modifier = modifier, backgroundColor = backgroundColor)
    }
}

@Composable
private fun TryAgain(
    modifier: Modifier = Modifier,
    backgroundColor: Color,
    onRetry: () -> Unit = {}
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(backgroundColor)
            .padding(Dimens.SpacingSection),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Image(
            modifier = Modifier.size(112.dp),
            painter = painterResource(R.drawable.database_alert),
            contentDescription = null,
            colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.primary)
        )

        Spacer(modifier = Modifier.height(Dimens.SpacingSection))

        Text(
            text = stringResource(R.string.something_went_wrong),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(Dimens.SpacingInternal))

        Text(
            text = stringResource(R.string.check_your_internet_connection),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(Dimens.SpacingXL))

        Button(
            onClick = onRetry,
            shape = RoundedCornerShape(Dimens.RadiusM),
            contentPadding = PaddingValues(horizontal = Dimens.SpacingSection)
        ) {
            Icon(
                imageVector = Icons.Default.Refresh,
                contentDescription = stringResource(R.string.retry_content),
                modifier = Modifier.size(Dimens.IconSizeS * 0.4f)
            )
            Spacer(modifier = Modifier.width(Dimens.SpacingInternal))
            Text(
                text = stringResource(R.string.try_again),
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}

@Composable
private fun UnavailableResource(
    modifier: Modifier = Modifier,
    backgroundColor: Color
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(backgroundColor)
            .padding(Dimens.SpacingSection),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Image(
            modifier = Modifier.size(112.dp),
            painter = painterResource(R.drawable.database_error),
            contentDescription = null,
            colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.primary)
        )

        Spacer(modifier = Modifier.height(Dimens.SpacingSection))

        Text(
            text = stringResource(R.string.unable_to_load_content),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(Dimens.SpacingInternal))

        Text(
            text = stringResource(R.string.unavailable_resource),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}