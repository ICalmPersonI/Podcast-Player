package com.calmperson.library_screen.folder.episode

import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import com.calmperson.library_screen.folder.ListItemSwipeToDismissBox
import com.calmperson.library_screen.folder.episode.EpisodeFolderTestTag.EMPTY_LIST_PLACEHOLDER
import com.calmperson.library_screen.folder.episode.EpisodeFolderTestTag.FILTER_BOTTOM_SHEET
import com.calmperson.library_screen.folder.episode.EpisodeFolderTestTag.FILTER_PANE
import com.calmperson.library_screen.model.EpisodeUiModel
import com.calmperson.typography.EmptyListPlaceholder
import com.calmperson.typography.R.string
import com.calmperson.typography.theme.Dimens

internal object EpisodeFolderTestTag {
    private const val PREFIX = "episode_folder"

    const val EMPTY_LIST_PLACEHOLDER = "${PREFIX}_empty_list_placeholder"

    const val FILTER_PANE = "${PREFIX}_filter_pane"
    const val FILTER_BOTTOM_SHEET = "${PREFIX}_filter_bottom_sheet"
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun EpisodeFolder(
    modifier: Modifier = Modifier,
    availableHeight: Dp,
    onEpisodeClick: (episodeId: Long) -> Unit,
    viewModel: EpisodeFolderViewModel
) {
    val list = viewModel.episodeList.collectAsLazyPagingItems()
    val listFilterState by viewModel.episodeListFilterState.collectAsState()
    val listFilterSheetState = rememberModalBottomSheetState()
    var isListFilterSheetOpen by remember { mutableStateOf(false) }

    var stickyHeaderHeightPx by remember { mutableFloatStateOf(0f) }
    val density = LocalDensity.current
    val stickyHeaderHeightDp = with(density) { stickyHeaderHeightPx.toDp() }

    val context = LocalContext.current
    LazyColumn(
        modifier = modifier
    ) {
        stickyHeader {
            EpisodeListFilterPane(
                modifier = Modifier
                    .heightIn(min = Dimens.MinClickableItemSize)
                    .fillMaxWidth()
                    .onGloballyPositioned { coordinates ->
                        stickyHeaderHeightPx = coordinates.size.height.toFloat()
                    }.testTag(FILTER_PANE),
                filterState = listFilterState,
                onClick = { isListFilterSheetOpen = true }
            )
        }

        if (list.itemCount == 0) {
            item {
                EmptyListPlaceholder(
                    modifier = Modifier
                        .heightIn(min = availableHeight - stickyHeaderHeightDp)
                        .fillMaxWidth()
                        .testTag(EMPTY_LIST_PLACEHOLDER),
                    title = stringResource(string.empty_episode_folder_title),
                    description = stringResource(string.empty_episode_folder_description)
                )
            }
        } else {
            episodeList(
                episodes = list,
                onEpisodeClick = onEpisodeClick,
                onDelete = { episodeId ->
                    viewModel.deleteEpisode(episodeId)
                    Toast.makeText(context, string.deleted, Toast.LENGTH_SHORT).show()
                }
            )
        }
    }

    if (isListFilterSheetOpen) {
        EpisodeListFilterBottomSheet(
            modifier = Modifier.testTag(FILTER_BOTTOM_SHEET),
            sheetState = listFilterSheetState,
            filterState = listFilterState,
            onDescendChange = { isDescend ->
                viewModel.updateEpisodeListFilterState(
                    listFilterState.copy(
                        isDescend = isDescend
                    )
                )
            },
            onSortByChange = { sortBy ->
                viewModel.updateEpisodeListFilterState(
                    listFilterState.copy(
                        sortBy = sortBy
                    )
                )
            },
            onDismissRequest = { isListFilterSheetOpen = false }
        )
    }

}

private fun LazyListScope.episodeList(
    episodes: LazyPagingItems<EpisodeUiModel>,
    onEpisodeClick: (episodeId: Long) -> Unit,
    onDelete: (episodeId: Long) -> Unit = { }
) {
    items(
        count = episodes.itemCount,
        key = episodes.itemKey { it.id }
    ) { index ->
        val item = episodes[index] ?: return@items

        EpisodeListItem(
            modifier = Modifier
                .wrapContentHeight()
                .fillMaxWidth()
                .animateItem(),
            isHorizontalDividerVisible = index < episodes.itemCount - 1,
            data = item,
            onEpisodeClick = onEpisodeClick,
            onDelete = onDelete
        )
    }
}

@Composable
private fun EpisodeListItem(
    modifier: Modifier = Modifier,
    isHorizontalDividerVisible: Boolean,
    data: EpisodeUiModel,
    onEpisodeClick: (episodeId: Long) -> Unit,
    onDelete: (episodeId: Long) -> Unit
) {
    ListItemSwipeToDismissBox(
        modifier = modifier,
        onDismiss = { onDelete(data.id) }
    ) {
        Column {
            Episode(
                modifier = Modifier.wrapContentHeight().fillMaxWidth(),
                backgroundColor = MaterialTheme.colorScheme.surface,
                data = data,
                onEpisodeClick = onEpisodeClick
            )
            if (isHorizontalDividerVisible) {
                HorizontalDivider(thickness = 1.dp)
            }
        }
    }
}