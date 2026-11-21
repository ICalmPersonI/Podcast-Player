package com.calmperson.podcast_details_screen.episode_list.filter

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.RadioButton
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.intl.Locale
import com.calmperson.podcast_details_screen.FeedViewScreenViewModel.Companion.MAX_EPISODES_PER_PAGE_OPTIONS
import com.calmperson.podcast_details_screen.DataUtils.formatTimestamp
import com.calmperson.typography.R
import com.calmperson.typography.R.string
import com.calmperson.typography.theme.Dimens
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun EpisodeListFilterBottomSheet(
    modifier: Modifier = Modifier,
    sheetState: SheetState,
    filterState: EpisodeListFilterState,
    onDescendChange: (isDescend: Boolean) -> Unit,
    onMaxItemsChange: (max: Int) -> Unit,
    onSinceChange: (timestamp: Duration?) -> Unit,
    onDismissRequest: () -> Unit
) {
    var isDatePickerDialogVisible by remember { mutableStateOf(false) }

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

            MaxEpisodesSection(
                maxItems = filterState.maxItems,
                onMaxItemsChange = onMaxItemsChange
            )

            HorizontalDivider(
                modifier = Modifier.padding(
                    horizontal = Dimens.SpacingSurface,
                    vertical = Dimens.SpacingSection
                )
            )

            SinceDatePickerSection(
                modifier = Modifier,
                since = filterState.since,
                onClick = { isDatePickerDialogVisible = true },
                onSinceChange = onSinceChange
            )
        }
    }

    if (isDatePickerDialogVisible) {
        SinceDataPickerDialog(
            modifier = Modifier,
            since = filterState.since,
            onDismissRequest = { isDatePickerDialogVisible = false },
            onConfirmButtonClick = { timestamp ->
                onSinceChange(timestamp)
                isDatePickerDialogVisible = false
            },
            onDismissButtonClick = {
                onSinceChange(null)
                isDatePickerDialogVisible = false
            },
            onCancelButtonClick = { isDatePickerDialogVisible = false }
        )
    }
}

@Composable
private fun SingleChoiceRadioListItem(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    ListItem(
        headlineContent = { Text(text = label) },
        leadingContent = {
            RadioButton(
                selected = selected,
                onClick = null
            )
        },
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                role = Role.RadioButton,
                onClick = onClick
            ),
        colors = ListItemDefaults.colors(
            containerColor = Color.Transparent
        )
    )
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
            label = stringResource(R.string.newest_first),
            selected = isDescend,
            onClick = { onDescendChange(true) }
        )
        SingleChoiceRadioListItem(
            label = stringResource(R.string.oldest_first),
            selected = !isDescend,
            onClick = { onDescendChange(false) }
        )
    }
}

@Composable
private fun MaxEpisodesSection(
    modifier: Modifier = Modifier,
    maxItems: Int,
    onMaxItemsChange: (max: Int) -> Unit
) {
    Column(
        modifier = modifier
    ) {
        Text(
            modifier = Modifier.padding(
                start = Dimens.SpacingSurface,
            ),
            text = stringResource(string.max_items),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary,
        )
        MAX_EPISODES_PER_PAGE_OPTIONS.forEach { count ->
            SingleChoiceRadioListItem(
                label = count.toString(),
                selected = maxItems == count,
                onClick = { onMaxItemsChange(count) }
            )
        }
    }
}

@Composable
private fun SinceDatePickerSection(
    modifier: Modifier = Modifier,
    since: Duration?,
    onClick: () -> Unit,
    onSinceChange: (Duration?) -> Unit
) {
    val locale = Locale.current

    val formattedDate = since?.let {
        formatTimestamp(it, locale.platformLocale)
    } ?: stringResource(string.any_date)

    Column(
        modifier = modifier
    ) {
        Text(
            modifier = Modifier.padding(
                start = Dimens.SpacingSurface,
            ),
            text = stringResource(string.since),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary,
        )

        ListItem(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onClick() },
            headlineContent = { Text(text = formattedDate) },
            supportingContent = { Text(text = stringResource(string.tap_to_select_date)) },
            leadingContent = {
                Icon(
                    imageVector = Icons.Outlined.CalendarToday,
                    contentDescription = stringResource(string.calendar)
                )
            },
            trailingContent = {
                if (since != null) {
                    IconButton(onClick = { onSinceChange(null) }) {
                        Icon(
                            imageVector = Icons.Outlined.Clear,
                            contentDescription = stringResource(string.clear_date)
                        )
                    }
                }
            },
            colors = ListItemDefaults.colors(
                containerColor = Color.Transparent
            )
        )
    }

}

@Composable
private fun SinceDataPickerDialog(
    modifier: Modifier = Modifier,
    since: Duration?,
    onDismissRequest: () -> Unit,
    onConfirmButtonClick: (timestamp: Duration?) -> Unit,
    onDismissButtonClick: () -> Unit,
    onCancelButtonClick: () -> Unit
) {
    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = since?.inWholeMilliseconds,
        yearRange = 2000..2030
    )

    DatePickerDialog(
        modifier = modifier,
        onDismissRequest = onDismissRequest,
        confirmButton = {
            TextButton(
                onClick = {
                    val seconds = datePickerState.selectedDateMillis?.let { (it / 1000).seconds }
                    onConfirmButtonClick(seconds)
                }
            ) {
                Text(
                    text = stringResource(string.ok),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        },
        dismissButton = {
            Row {
                if (since != null) {
                    TextButton(
                        onClick = onDismissButtonClick
                    ) {
                        Text(
                            text = stringResource(string.reset),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    Spacer(modifier = Modifier.width(Dimens.SpacingInternal))
                }
                TextButton(onClick = onCancelButtonClick) {
                    Text(
                        text = stringResource(string.cancel),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
    ) {
        DatePicker(state = datePickerState)
    }
}