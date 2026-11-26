package com.calmperson.library_screen.folder.feed

import android.widget.Toast
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import com.calmperson.library_screen.folder.ListItemSwipeToDismissBox
import com.calmperson.library_screen.model.FeedUiModel
import com.calmperson.typography.EmptyListPlaceholder
import com.calmperson.typography.R
import com.calmperson.typography.R.string
import com.calmperson.typography.theme.Dimens


@Composable
private fun EpisodesFolderButton(
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    ListItem(
        modifier = modifier.clickable { onClick.invoke() },
        leadingContent = {
            Box(
                modifier = Modifier
                    .size(Dimens.IconSizeS)
                    .border(
                        width = 2.dp,
                        color = MaterialTheme.colorScheme.onSurface,
                        shape = RoundedCornerShape(Dimens.RadiusM)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    modifier = Modifier.size(Dimens.IconSizeS / 2),
                    painter = painterResource(R.drawable.bookmark),
                    contentDescription = stringResource(R.string.episodes_folder_image),
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }
        },
        headlineContent = {
            Text(
                text = stringResource(R.string.episodes),
                style = MaterialTheme.typography.titleMedium,
                overflow = TextOverflow.Ellipsis,
                maxLines = 1
            )
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun FeedFolder(
    modifier: Modifier = Modifier,
    availableHeight: Dp,
    navigateToFeedView: (feedId: Long) -> Unit,
    onEpisodeFolderClick: () -> Unit,
    viewModel: FeedFolderViewModel
) {
    val list = viewModel.feedList.collectAsLazyPagingItems()
    val listFilterState by viewModel.feedListFilterState.collectAsState()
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
            Column(
                modifier = Modifier
                    .wrapContentHeight()
                    .fillMaxWidth()
                    .onGloballyPositioned { coordinates ->
                        stickyHeaderHeightPx = coordinates.size.height.toFloat()
                    }
            ) {
                FeedListFilterPane(
                    modifier = Modifier
                        .heightIn(min = Dimens.MinClickableItemSize)
                        .fillMaxWidth(),
                    filterState = listFilterState,
                    onClick = { isListFilterSheetOpen = true }
                )
                EpisodesFolderButton(onClick = onEpisodeFolderClick)
                HorizontalDivider(thickness = 1.dp)
            }
        }

        if (list.itemCount == 0) {
            item {
                EmptyListPlaceholder(
                    modifier = Modifier
                        .heightIn(min = availableHeight - stickyHeaderHeightDp)
                        .fillMaxWidth()
                        .padding(Dimens.SpacingL),
                    title = stringResource(string.empty_feed_folder_title),
                    description = stringResource(string.empty_feed_folder_description)
                )
            }
        } else {
            feedList(
                feeds = list,
                navigateToFeedView = navigateToFeedView,
                onDelete = { feedId ->
                    viewModel.deleteFeed(feedId)
                    Toast.makeText(context, string.deleted, Toast.LENGTH_SHORT).show()
                }
            )
        }
    }

    if (isListFilterSheetOpen) {
        FeedListFilterBottomSheet(
            sheetState = listFilterSheetState,
            filterState = listFilterState,
            onDescendChange = { isDescend ->
                viewModel.updateFeedListFilterState(
                    listFilterState.copy(
                        isDescend = isDescend
                    )
                )
            },
            onSortByChange = { sortBy ->
                viewModel.updateFeedListFilterState(
                    listFilterState.copy(
                        sortBy = sortBy
                    )
                )
            },
            onDismissRequest = { isListFilterSheetOpen = false }
        )
    }
}

private fun LazyListScope.feedList(
    feeds: LazyPagingItems<FeedUiModel>,
    navigateToFeedView: (feedId: Long) -> Unit,
    onDelete: (episodeId: Long) -> Unit = { }
) {
    items(
        count = feeds.itemCount,
        key = feeds.itemKey { it.id }
    ) { index ->
        val item = feeds[index] ?: return@items
        FeedListItem(
            modifier = Modifier
                .wrapContentHeight()
                .fillMaxWidth()
                .animateItem(),
            isHorizontalDividerVisible = index < feeds.itemCount - 1,
            data = item,
            navigateToFeedView = navigateToFeedView,
            onDelete = onDelete

        )
    }
}

@Composable
private fun FeedListItem(
    modifier: Modifier = Modifier,
    isHorizontalDividerVisible: Boolean,
    data: FeedUiModel,
    navigateToFeedView: (feedId: Long) -> Unit,
    onDelete: (episodeId: Long) -> Unit = { }
) {
    ListItemSwipeToDismissBox(
        modifier = modifier,
        onDismiss = { onDelete(data.id) }
    ) {
        Column {
            Feed(
                modifier = Modifier.wrapContentHeight().fillMaxWidth(),
                backgroundColor = MaterialTheme.colorScheme.surface,
                data = data,
                navigateToFeedView = navigateToFeedView
            )
            if (isHorizontalDividerVisible) {
                HorizontalDivider(thickness = 1.dp)
            }
        }
    }
}