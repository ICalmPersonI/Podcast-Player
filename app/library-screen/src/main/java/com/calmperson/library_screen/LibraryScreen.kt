package com.calmperson.library_screen

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.calmperson.library_screen.folder.Folder
import com.calmperson.library_screen.folder.episode.EpisodeFolder
import com.calmperson.library_screen.folder.episode.EpisodeFolderViewModel
import com.calmperson.library_screen.folder.feed.FeedFolder
import com.calmperson.library_screen.folder.feed.FeedFolderViewModel
import com.calmperson.library_screen.search_bar.LibraryScreenSearchBar
import com.calmperson.typography.R
import com.calmperson.typography.theme.Dimens

@Composable
private fun TopAppBar(
    folder: Folder,
    navigateToFeedView: (feedId: Long) -> Unit,
    onEpisodeClick: (episodeId: Long) -> Unit,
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
            modifier = Modifier.size(Dimens.MinClickableItemSize),
            contentAlignment = Alignment.Center
        ) {
            if (folder !is Folder.Feeds) {
                IconButton(
                    modifier = Modifier
                        .fillMaxSize()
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
        }

        LibraryScreenSearchBar(
            modifier = Modifier
                .padding(horizontal = Dimens.SpacingContent)
                .weight(1f),
            folder = folder,
            navigateToFeedView = navigateToFeedView,
            onEpisodeClick = onEpisodeClick
        )

        Box(
            modifier = Modifier.size(Dimens.MinClickableItemSize),
            contentAlignment = Alignment.Center
        ) { }
    }
}

@Composable
fun LibraryScreen(
    modifier: Modifier = Modifier,
    navigateToFeedView: (feedId: Long) -> Unit,
    onEpisodeClick: (episodeId: Long) -> Unit,
    popBackStack: () -> Unit,
    bottomBar: @Composable (() -> Unit) = { },
    playerMiniControlPane: @Composable () -> Unit
) {
    val feedFolderViewModel = hiltViewModel<FeedFolderViewModel>()
    val episodeFolderViewModel = hiltViewModel<EpisodeFolderViewModel>()

    var folder by rememberSaveable { mutableStateOf<Folder>(Folder.Feeds) }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                navigateToFeedView = navigateToFeedView,
                folder = folder,
                onEpisodeClick = onEpisodeClick,
                popBackStack = {
                    if (folder is Folder.Episodes) {
                        folder = Folder.Feeds
                    } else {
                        popBackStack.invoke()
                    }
                }
            )
        },
        bottomBar = bottomBar
    ) { innerPadding ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
        ) {
            AnimatedContent(
                targetState = folder,
                modifier = Modifier.weight(1f),
                transitionSpec = {
                    val direction = if (targetState == Folder.Feeds) -1 else 1

                    val enter = slideInHorizontally(
                        animationSpec = tween(260, easing = FastOutSlowInEasing)
                    ) { it * direction } + fadeIn(tween(200))

                    val exit = slideOutHorizontally(
                        animationSpec = tween(260, easing = FastOutSlowInEasing)
                    ) { -it * direction } + fadeOut(tween(180))

                    enter togetherWith exit
                },
                label = "folder_tab_animation"
            ) { currentFolder ->
                BoxWithConstraints(
                    modifier = Modifier.fillMaxSize()
                ) {
                    when (currentFolder) {
                        Folder.Feeds -> FeedFolder(
                            modifier = Modifier.fillMaxSize(),
                            availableHeight = maxHeight,
                            navigateToFeedView = navigateToFeedView,
                            onEpisodeFolderClick = { folder = Folder.Episodes },
                            viewModel = feedFolderViewModel
                        )
                        Folder.Episodes -> EpisodeFolder(
                            modifier = Modifier.fillMaxSize(),
                            availableHeight = maxHeight,
                            onEpisodeClick = onEpisodeClick,
                            viewModel = episodeFolderViewModel
                        )
                    }
                }
            }
            Box(modifier = Modifier.fillMaxWidth().wrapContentHeight()) {
                playerMiniControlPane()
            }
        }
    }
    BackHandler(enabled = folder is Folder.Episodes) { folder = Folder.Feeds }
}