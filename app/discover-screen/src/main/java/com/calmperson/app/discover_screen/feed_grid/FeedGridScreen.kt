package com.calmperson.app.discover_screen.feed_grid

import android.content.Context
import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import coil3.compose.SubcomposeAsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.calmperson.app.discover_screen.discover.search_bar.DiscoveryScreenSearchBar
import com.calmperson.app.discover_screen.model.FeedUiModel
import com.calmperson.typography.NetworkError
import com.calmperson.typography.NoImage
import com.calmperson.typography.R
import com.calmperson.typography.theme.Dimens
import com.calmperson.typography.ShimmerBox
import com.calmperson.typography.UiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TopAppBar(
    modifier: Modifier = Modifier,
    navigateToFeedView: (feedId: Long) -> Unit,
    popBackStack: () -> Unit
) {
    var isSearchBarExpanded by rememberSaveable { mutableStateOf(false) }

    Box(modifier = modifier.fillMaxWidth().padding(bottom = Dimens.SpacingSurface)) {
        TopAppBar(
            modifier = Modifier.wrapContentHeight().fillMaxWidth(),
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.surface,
                titleContentColor = MaterialTheme.colorScheme.onSurface
            ),
            title = {},
            navigationIcon = {
                IconButton(
                    modifier = Modifier
                        .padding(start = Dimens.SpacingInternal)
                        .size(Dimens.MinClickableItemSize)
                        .background(
                            MaterialTheme.colorScheme.surfaceContainerHighest,
                            shape = CircleShape
                        ),
                    onClick = popBackStack
                ) {
                    Icon(
                        modifier = Modifier.size(Dimens.MinClickableItemSize / 2),
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.return_back)
                    )
                }
            }
        )

        DiscoveryScreenSearchBar(
            modifier = Modifier.fillMaxWidth().align(Alignment.Center),
            onExpandedChange = { value -> isSearchBarExpanded = value },
            expanded = isSearchBarExpanded,
            navigateToFeedView = navigateToFeedView
        )
    }
}

@Composable
fun FeedGridScreen(
    modifier: Modifier = Modifier,
    viewModel: FeedGridViewModel = hiltViewModel(),
    navigateToFeedView: (feedId: Long) -> Unit,
    popBackStack: () -> Unit,
    bottomBar: @Composable (() -> Unit) = { },
    playerMiniControlPane: @Composable (modifier: Modifier) -> Unit,
    playerControlScreenBackHandler: @Composable () -> Unit
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                navigateToFeedView = navigateToFeedView,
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
                        )
                    }

                    is UiState.Error -> {
                        NetworkError(
                            modifier = Modifier
                                .wrapContentSize()
                                .padding(Dimens.SpacingSurface)
                                .align(Alignment.Center)
                        )
                    }

                    is UiState.Success<List<FeedUiModel>> -> {
                        FeedGrid(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(
                                    start = Dimens.SpacingSurface,
                                    end = Dimens.SpacingSurface,
                                    bottom = Dimens.SpacingSurface
                                ),
                            data = (state as UiState.Success<List<FeedUiModel>>).data,
                            navigateToFeedView = navigateToFeedView
                        )
                    }
                }
            }
            playerMiniControlPane(
                Modifier.fillMaxWidth().wrapContentHeight()
            )
        }
        playerControlScreenBackHandler()
    }
}

@Composable
private fun FeedGrid(
    modifier: Modifier,
    data: List<FeedUiModel>,
    navigateToFeedView: (feedId: Long) -> Unit
) {
    val context = LocalContext.current

    LazyVerticalGrid(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(Dimens.SpacingContent),
        horizontalArrangement = Arrangement.spacedBy(Dimens.SpacingContent),
        columns = GridCells.Fixed(2)
    ) {
        items(data) { item ->
            FeedGridItem(
                modifier = Modifier
                    .wrapContentHeight()
                    .clickable {
                        navigateToFeedView.invoke(item.id)
                    },
                context = context,
                data = item
            )
        }
    }
}

@Composable
private fun FeedGridItem(
    modifier: Modifier,
    context: Context,
    data: FeedUiModel
) {
    Column(
        modifier = modifier,
    ) {
        SubcomposeAsyncImage(
            modifier = Modifier
                .height(200.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(Dimens.RadiusM)),
            model = ImageRequest.Builder(context)
                .data(data.imageUrl)
                .crossfade(true)
                .build(),
            loading = { ShimmerBox() },
            error = { NoImage() },
            onError = { state -> Log.e("CoilError", "Error loading image", state.result.throwable) },
            contentScale = ContentScale.Crop,
            contentDescription = stringResource(R.string.podcast_artwork),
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