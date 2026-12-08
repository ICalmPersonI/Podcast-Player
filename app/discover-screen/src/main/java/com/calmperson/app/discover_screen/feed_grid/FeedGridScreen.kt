package com.calmperson.app.discover_screen.feed_grid

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.calmperson.app.discover_screen.feed_grid.FeedGridScreenTestTag.EMPTY_GRID_PLACEHOLDER
import com.calmperson.app.discover_screen.feed_grid.FeedGridScreenTestTag.FEED_GRID
import com.calmperson.app.discover_screen.feed_grid.FeedGridScreenTestTag.MAIN_CONTENT
import com.calmperson.app.discover_screen.feed_grid.FeedGridScreenTestTag.NETWORK_ERROR_PLACEHOLDER
import com.calmperson.app.discover_screen.feed_grid.FeedGridScreenTestTag.POP_BACKSTACK_BUTTON
import com.calmperson.app.discover_screen.feed_grid.FeedGridScreenTestTag.PROGRESS_BAR
import com.calmperson.app.discover_screen.model.FeedUiModel
import com.calmperson.podcast_index.api.NetworkError
import com.calmperson.typography.AsyncImage
import com.calmperson.typography.EmptyListPlaceholder
import com.calmperson.typography.NetworkErrorPlaceholder
import com.calmperson.typography.R.string
import com.calmperson.typography.UiState
import com.calmperson.typography.theme.Dimens
import com.calmperson.typography.toAndroidUri

internal object FeedGridScreenTestTag {
    private const val PREFIX = "feed_grid_screen"

    const val PROGRESS_BAR = "${PREFIX}_progress_bar"
    const val NETWORK_ERROR_PLACEHOLDER = "${PREFIX}_network_error_place_holder"
    const val MAIN_CONTENT = "${PREFIX}_main_content"
    const val FEED_GRID = "${PREFIX}_feed_grid"
    const val EMPTY_GRID_PLACEHOLDER = "${PREFIX}_empty_grid_placeholder"
    const val POP_BACKSTACK_BUTTON = "${PREFIX}_pop_backstack_button"
}

@Composable
private fun TopAppBar(
    title: String,
    popBackStack: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.statusBars)
            .padding(Dimens.SpacingSurface),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(Dimens.MinClickableItemSize),
            contentAlignment = Alignment.Center
        ) {
            IconButton(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        MaterialTheme.colorScheme.surfaceContainerHighest,
                        shape = CircleShape
                    ).testTag(POP_BACKSTACK_BUTTON),
                onClick = popBackStack
            ) {
                Icon(
                    modifier = Modifier.size(Dimens.MinClickableItemSize / 2),
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(string.return_back)
                )
            }
        }

        Text(
            modifier = Modifier
                .padding(horizontal = Dimens.SpacingContent)
                .weight(1f),
            text = title,
            style = MaterialTheme.typography.titleLarge,
            overflow = TextOverflow.Ellipsis,
            maxLines = 1,
            textAlign = TextAlign.Center
        )

        Box(
            modifier = Modifier
                .size(Dimens.MinClickableItemSize),
            contentAlignment = Alignment.Center
        ) { }
    }
}

@Composable
fun FeedGridScreen(
    modifier: Modifier = Modifier,
    categoryId: Int,
    title: String,
    navigateToFeedView: (feedId: Long) -> Unit,
    popBackStack: () -> Unit,
    bottomBar: @Composable (() -> Unit) = { },
    playerMiniControlPane: @Composable () -> Unit,
    viewModel: FeedGridScreenViewModel = hiltViewModel<FeedGridScreenViewModel, FeedGridScreenViewModel.Factory>(
        creationCallback = { factory -> factory.create(categoryId) }
    )
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = title,
                popBackStack = popBackStack
            )
        },
        bottomBar = bottomBar
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                when (state) {
                    UiState.Idle,
                    UiState.Loading -> {
                        LinearProgressIndicator(
                            modifier = Modifier
                                .fillMaxWidth()
                                .wrapContentHeight()
                                .align(Alignment.TopCenter)
                                .testTag(PROGRESS_BAR)
                        )
                    }

                    is UiState.Error -> {
                        NetworkErrorPlaceholder(
                            modifier = Modifier.testTag(NETWORK_ERROR_PLACEHOLDER),
                            error = (state as UiState.Error<NetworkError>).error,
                            onRetry = { viewModel.loadFeeds() }
                        )
                    }

                    is UiState.Success<List<FeedUiModel>> -> {
                        val feeds = (state as UiState.Success<List<FeedUiModel>>).data
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(Dimens.SpacingL)
                                .testTag(MAIN_CONTENT)
                        ) {
                            if (feeds.isEmpty()) {
                                EmptyListPlaceholder(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .testTag(EMPTY_GRID_PLACEHOLDER),
                                    title = stringResource(string.empty_feed_list_title),
                                    description = stringResource(string.empty_feed_list_description)
                                )
                            } else {
                                FeedGrid(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .testTag(FEED_GRID),
                                    list = feeds,
                                    navigateToFeedView = navigateToFeedView
                                )
                            }
                        }
                    }
                }
            }
            Box(modifier = Modifier.fillMaxWidth().wrapContentHeight()) {
                playerMiniControlPane()
            }
        }
    }
}

@Composable
private fun FeedGrid(
    modifier: Modifier,
    list: List<FeedUiModel>,
    navigateToFeedView: (feedId: Long) -> Unit
) {
    LazyVerticalGrid(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(Dimens.SpacingContent),
        horizontalArrangement = Arrangement.spacedBy(Dimens.SpacingContent),
        columns = GridCells.Fixed(2),
        contentPadding = PaddingValues(
            top = Dimens.SpacingContent,
            bottom = Dimens.SpacingContent
        )
    ) {
        items(
            items = list,
            key = { item -> item.id }
        ) { item ->
            FeedGridItem(
                modifier = Modifier
                    .wrapContentHeight()
                    .clickable {
                        navigateToFeedView.invoke(item.id)
                    },
                data = item
            )
        }
    }
}

@Composable
private fun FeedGridItem(
    modifier: Modifier,
    data: FeedUiModel
) {
    Column(
        modifier = modifier,
    ) {
        AsyncImage(
            modifier = Modifier
                .height(200.dp)
                .fillMaxWidth(),
            imageUrl = data.imageUrl?.toAndroidUri()
        )
        Spacer(modifier = Modifier.height(Dimens.SpacingContent))
        Text(
            modifier = Modifier.wrapContentSize(),
            text = data.title,
            style = MaterialTheme.typography.titleLarge,
            overflow = TextOverflow.Ellipsis,
            maxLines = 2
        )
        Spacer(modifier = Modifier.height(Dimens.SpacingInternal))
        Text(
            modifier = Modifier.wrapContentSize(),
            text = data.author,
            style = MaterialTheme.typography.bodyMedium,
            overflow = TextOverflow.Ellipsis,
            maxLines = 1
        )
    }
}