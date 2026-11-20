package com.calmperson.podcast_details_screen.episode_list.filter

import android.icu.text.SimpleDateFormat
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.res.stringResource
import com.calmperson.typography.R
import com.calmperson.typography.theme.Dimens
import java.util.Date

@Composable
internal fun FilterPane(
    modifier: Modifier = Modifier,
    filterState: EpisodeListFilterState,
    onClick: () -> Unit,
) {
    val locale = LocalLocale.current.platformLocale

    val formattedDate = remember(filterState.since, locale) {
        filterState.since?.let {
            SimpleDateFormat("MMM dd, yyyy", locale)
                .format(Date(it))
        }
    }

    Row(
        modifier = modifier
            .clickable { onClick() }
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
                formattedDate?.let { add(stringResource(R.string.since_n, it)) }
            }.joinToString(" · "),
            style = MaterialTheme.typography.titleMedium,
        )
    }
}