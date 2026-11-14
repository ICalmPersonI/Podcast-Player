package com.calmperson.library_screen

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.calmperson.library_screen.search_bar.LibraryScreenSearchBar
import com.calmperson.typography.R
import com.calmperson.typography.theme.Dimens

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TopAppBar(
    modifier: Modifier = Modifier,
    folder: Folder,
    navigateToFeedView: (feedId: Long) -> Unit,
    onEpisodeClick: (episodeId: Long) -> Unit,
    popBackStack: () -> Unit
) {
    var isSearchBarExpanded by rememberSaveable { mutableStateOf(false) }

    Box(modifier = modifier.fillMaxWidth()) {
        TopAppBar(
            modifier = modifier,
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.surface,
                titleContentColor = MaterialTheme.colorScheme.onSurface
            ),
            title = {},
            navigationIcon = {
                if (folder is Folder.Feeds) return@TopAppBar

                IconButton(
                    modifier = Modifier
                        .padding(start = 8.dp)
                        .size(48.dp)
                        .background(
                            MaterialTheme.colorScheme.surfaceContainerHighest,
                            shape = CircleShape
                        ),
                    onClick = popBackStack
                ) {
                    Icon(
                        modifier = Modifier.size(24.dp),
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back"
                    )
                }
            }
        )

        LibraryScreenSearchBar(
            modifier = Modifier.fillMaxWidth(),
            folder = folder,
            navigateToFeedView = navigateToFeedView,
            onEpisodeClick = onEpisodeClick,
            onExpandedChange = { value -> isSearchBarExpanded = value },
            expanded = isSearchBarExpanded
        )
    }
}


@Composable
fun LibraryScreen(
    modifier: Modifier = Modifier,
    navigateToFeedView: (feedId: Long) -> Unit,
    onEpisodeClick: (episodeId: Long) -> Unit,
    popBackStack: () -> Unit,
    bottomBar: @Composable (() -> Unit) = { },
    viewModel: LibraryScreenViewModel = hiltViewModel()
) {
    val context = LocalContext.current

    val feeds by viewModel.feeds.collectAsState()
    val episodes by viewModel.episodes.collectAsState()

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
        Box(
            modifier = Modifier
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
        ) {
            LazyColumn(
                modifier = modifier
            ) {
                if (folder is Folder.Episodes) {
                    episodeList(
                        episodes = episodes,
                        context = context,
                        onEpisodeClick = onEpisodeClick
                    )

                    return@LazyColumn
                }

                stickyHeader {
                    EpisodesFolder(onClick = { folder = Folder.Episodes })
                    HorizontalDivider(thickness = 1.dp)
                }

                feedList(
                    feeds = feeds,
                    context = context,
                    navigateToFeedView = navigateToFeedView
                )
            }
        }
    }

    BackHandler(enabled = folder is Folder.Episodes) { folder = Folder.Feeds }
}

@Composable
private fun EpisodesFolder(
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    ListItem(
        modifier = modifier.clickable { onClick.invoke() },
        leadingContent = {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .border(
                        width = 2.dp,
                        color = MaterialTheme.colorScheme.onSurface,
                        shape = RoundedCornerShape(Dimens.RadiusM)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    modifier = Modifier.size(24.dp),
                    painter = painterResource(R.drawable.bookmark),
                    contentDescription = null,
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