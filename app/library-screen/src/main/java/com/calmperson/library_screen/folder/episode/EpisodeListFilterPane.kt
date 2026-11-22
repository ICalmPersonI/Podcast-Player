package com.calmperson.library_screen.folder.episode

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
import com.calmperson.typography.R
import com.calmperson.typography.theme.Dimens

@Composable
internal fun EpisodeListFilterPane(
    modifier: Modifier = Modifier,
    filterState: EpisodeListFilterState,
    onClick: () -> Unit,
) {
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
                add(stringResource(if (filterState.isDescend) R.string.descending_order else R.string.ascending_order))
                add(stringResource(
                    when (filterState.sortBy) {
                        EpisodeListFilterState.SortBy.TITLE -> R.string.sorted_by_title
                        EpisodeListFilterState.SortBy.AUTHOR -> R.string.sorted_by_author
                        EpisodeListFilterState.SortBy.SAVED_DATE -> R.string.sorted_by_saved_date
                        EpisodeListFilterState.SortBy.RELEASE_DATE -> R.string.sorted_by_release_date
                    }
                ))
            }.joinToString(" · "),
            style = MaterialTheme.typography.titleMedium,
        )
    }
}
