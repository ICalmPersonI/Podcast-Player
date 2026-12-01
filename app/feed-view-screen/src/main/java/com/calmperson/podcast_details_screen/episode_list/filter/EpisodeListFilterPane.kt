package com.calmperson.podcast_details_screen.episode_list.filter

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FilterAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.intl.Locale
import com.calmperson.podcast_details_screen.DataUtils.formatTimestamp
import com.calmperson.typography.R
import com.calmperson.typography.theme.Dimens

@Composable
internal fun EpisodeListFilterPane(
    modifier: Modifier = Modifier,
    filterState: EpisodeListFilterState,
    onClick: () -> Unit,
) {
    val locale = Locale.current
    Row(
        modifier = modifier
            .clickable { onClick() }
            .background(color = MaterialTheme.colorScheme.surface)
            .padding(Dimens.SpacingSurface),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            modifier = Modifier.size(Dimens.IconSizeS / 2),
            imageVector = Icons.Default.FilterAlt,
            contentDescription = null
        )
        Spacer(modifier = Modifier.width(Dimens.SpacingInternal))
        Text(
            text = buildList {
                add(stringResource(if (filterState.isDescend) R.string.newest_first else R.string.oldest_first))
                add(stringResource(R.string.n_episodes, filterState.maxItems))
                filterState.since?.let {
                    add(stringResource(R.string.since_n, formatTimestamp(it, locale.platformLocale)))
                }
            }.joinToString(" · "),
            style = MaterialTheme.typography.titleMedium,
        )
    }
}