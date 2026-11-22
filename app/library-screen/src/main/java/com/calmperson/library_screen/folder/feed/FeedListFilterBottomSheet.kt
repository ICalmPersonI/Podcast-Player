package com.calmperson.library_screen.folder.feed

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.calmperson.typography.R.string
import com.calmperson.typography.SingleChoiceRadioListItem
import com.calmperson.typography.theme.Dimens

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeedListFilterBottomSheet(
    modifier: Modifier = Modifier,
    sheetState: SheetState,
    filterState: FeedListFilterState,
    onDescendChange: (isDescend: Boolean) -> Unit,
    onSortByChange: (sortBy: FeedListFilterState.SortBy) -> Unit,
    onDismissRequest: () -> Unit
) {
    ModalBottomSheet(
        modifier = modifier,
        onDismissRequest = onDismissRequest,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(bottom = Dimens.SpacingSurface)
        ) {

            Text(
                text = stringResource(string.filters),
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(horizontal = Dimens.SpacingSurface)
            )

            Spacer(modifier = Modifier.height(Dimens.SpacingSection))

            OrderBySection(
                isDescend = filterState.isDescend,
                onDescendChange = onDescendChange
            )

            HorizontalDivider(
                modifier = Modifier.padding(
                    horizontal = Dimens.SpacingSurface,
                    vertical = Dimens.SpacingSection
                )
            )

            SortBySection(
                sortBy = filterState.sortBy,
                onSortByChange = onSortByChange
            )

        }
    }
}

@Composable
private fun OrderBySection(
    modifier: Modifier = Modifier,
    isDescend: Boolean,
    onDescendChange: (isDescend: Boolean) -> Unit
) {
    Column(
        modifier = modifier
    ) {
        Text(
            modifier = Modifier.padding(
                start = Dimens.SpacingSurface,
            ),
            text = stringResource(string.order_by),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary,
        )
        SingleChoiceRadioListItem(
            label = stringResource(string.descending),
            selected = isDescend,
            onClick = { onDescendChange(true) }
        )
        SingleChoiceRadioListItem(
            label = stringResource(string.ascending),
            selected = !isDescend,
            onClick = { onDescendChange(false) }
        )
    }
}

@Composable
private fun SortBySection(
    modifier: Modifier = Modifier,
    sortBy: FeedListFilterState.SortBy,
    onSortByChange: (sortBy: FeedListFilterState.SortBy) -> Unit
) {
    Column(
        modifier = modifier
    ) {
        Text(
            modifier = Modifier.padding(
                start = Dimens.SpacingSurface,
            ),
            text = stringResource(string.sort_by),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary,
        )
        FeedListFilterState.SortBy.entries.forEach {
            SingleChoiceRadioListItem(
                label = stringResource(it.title()),
                selected = it == sortBy,
                onClick = { onSortByChange(it) }
            )
        }
    }
}

private fun FeedListFilterState.SortBy.title() = when (this) {
    FeedListFilterState.SortBy.TITLE -> string.title
    FeedListFilterState.SortBy.AUTHOR -> string.author
    FeedListFilterState.SortBy.SAVED_DATE -> string.saved_date
}