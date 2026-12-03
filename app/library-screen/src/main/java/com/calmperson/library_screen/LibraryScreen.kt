package com.calmperson.library_screen

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.calmperson.library_screen.LibraryScreenTestTag.EPISODE_FOLDER
import com.calmperson.library_screen.LibraryScreenTestTag.FEED_FOLDER
import com.calmperson.library_screen.LibraryScreenTestTag.OPEN_EPISODE_FOLDER_BUTTON
import com.calmperson.library_screen.LibraryScreenTestTag.POP_BACK_STACK_BUTTON
import com.calmperson.library_screen.folder.Folder
import com.calmperson.library_screen.folder.episode.EpisodeFolder
import com.calmperson.library_screen.folder.episode.EpisodeFolderViewModel
import com.calmperson.library_screen.folder.feed.FeedFolder
import com.calmperson.library_screen.folder.feed.FeedFolderViewModel
import com.calmperson.library_screen.search_bar.LibraryScreenSearchBar
import com.calmperson.typography.R
import com.calmperson.typography.R.string
import com.calmperson.typography.theme.Dimens

internal object LibraryScreenTestTag {
    private const val PREFIX = "library_screen"

    const val FEED_FOLDER = "${PREFIX}_feed_folder"
    const val EPISODE_FOLDER = "${PREFIX}_episode_folder"

    const val OPEN_EPISODE_FOLDER_BUTTON = "${PREFIX}_open_episode_folder_button"

    const val POP_BACK_STACK_BUTTON = "${PREFIX}_pop_backstack_button"
}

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
                        ).testTag(POP_BACK_STACK_BUTTON),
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
    val viewModel = hiltViewModel<LibraryScreenViewModel>()

    val feedFolderViewModel = hiltViewModel<FeedFolderViewModel>()
    val episodeFolderViewModel = hiltViewModel<EpisodeFolderViewModel>()

    val folder by viewModel.folder.collectAsStateWithLifecycle()
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                navigateToFeedView = navigateToFeedView,
                folder = folder,
                onEpisodeClick = onEpisodeClick,
                popBackStack = {
                    if (folder is Folder.Episodes) {
                        viewModel.setFolder(Folder.Feeds)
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
            AnimatedVisibility(
                modifier = Modifier
                    .wrapContentHeight()
                    .fillMaxWidth(),
                visible = folder !is Folder.Episodes,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically(),
            ) {
                EpisodesFolderButton(
                    modifier = Modifier
                        .wrapContentHeight()
                        .fillMaxWidth()
                        .testTag(OPEN_EPISODE_FOLDER_BUTTON),
                    onClick = { viewModel.setFolder(Folder.Episodes) },
                )
            }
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
                            modifier = Modifier
                                .fillMaxSize()
                                .testTag(FEED_FOLDER),
                            availableHeight = maxHeight,
                            navigateToFeedView = navigateToFeedView,
                            viewModel = feedFolderViewModel
                        )
                        Folder.Episodes -> EpisodeFolder(
                            modifier = Modifier.fillMaxSize()
                                .testTag(EPISODE_FOLDER),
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
    BackHandler(enabled = folder !is Folder.Feeds) { viewModel.setFolder(Folder.Feeds) }
}

@Composable
private fun EpisodesFolderButton(
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier.clickable { onClick.invoke() }
    ) {
        ListItem(
            modifier = Modifier
                .wrapContentHeight()
                .fillMaxWidth(),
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
                        contentDescription = stringResource(string.episodes_folder_image),
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
            },
            headlineContent = {
                Text(
                    text = stringResource(string.episodes),
                    style = MaterialTheme.typography.titleMedium,
                    overflow = TextOverflow.Ellipsis,
                    maxLines = 1
                )
            }
        )
        HorizontalDivider(thickness = 1.dp)
    }
}