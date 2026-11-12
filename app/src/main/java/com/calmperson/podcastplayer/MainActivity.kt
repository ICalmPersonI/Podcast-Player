package com.calmperson.podcastplayer

import android.content.ComponentName
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.OptIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.calmperson.app.discover_screen.discover.DiscoveryScreen
import com.calmperson.app.discover_screen.discover.search_bar.DiscoveryScreenSearchBar
import com.calmperson.app.discover_screen.feed_grid.FeedGridScreen
import com.calmperson.library_screen.LibraryScreen
import com.calmperson.library_screen.search_bar.LibraryScreenSearchBar
import com.calmperson.library_screen.search_bar.SearchBarMode
import com.calmperson.podcast_index.api.model.Episode
import com.calmperson.navigation.BottomBarItem
import com.calmperson.navigation.FeedView
import com.calmperson.navigation.FeedGrid
import com.calmperson.player.PlaybackService
import com.calmperson.player.player_control_screen.PlayerControlScreen
import com.calmperson.player.PlayerMetadata
import com.calmperson.player.mini_control_pane.PlayerMiniControlPane
import com.calmperson.player.PlayerState
import com.calmperson.player.PlayerStateListener
import com.calmperson.player.PlayerViewModel
import com.calmperson.podcast_details_screen.FeedViewScreen
import com.calmperson.podcast_details_screen.search_bar.FeedViewScreenSearchBar
import com.calmperson.typography.UiState
import com.calmperson.typography.theme.Dimens
import com.calmperson.typography.theme.PodcastPlayerTheme
import com.google.common.util.concurrent.ListenableFuture
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private var controllerFuture: ListenableFuture<MediaController>? = null
    private val _mediaController: MutableStateFlow<MediaController?> = MutableStateFlow(null)
    private val mediaController: StateFlow<MediaController?>
        get() = _mediaController.asStateFlow()

    override fun onStart() {
        super.onStart()

        val token = SessionToken(
            this,
            ComponentName(this, PlaybackService::class.java)
        )
        val future = MediaController.Builder(this, token).buildAsync()

        controllerFuture = future

        future.addListener(
            {
                if (controllerFuture !== future) return@addListener
                _mediaController.value = future.get()
            },
            ContextCompat.getMainExecutor(this)
        )
    }

    override fun onStop() {
        val future = controllerFuture

        controllerFuture = null
        _mediaController.value = null

        if (future != null) {
            MediaController.releaseFuture(future)
        }

        super.onStop()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PodcastPlayerTheme {
                val navController = rememberNavController()
                MainScreen(
                    navController = navController,
                    mediaController = mediaController
                )
            }
        }
    }
}

@Composable
fun MainScreen(
    navController: NavHostController,
    mediaController: StateFlow<MediaController?>
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()

    val playerViewModel: PlayerViewModel = hiltViewModel()
    val episode by playerViewModel.episode.collectAsStateWithLifecycle()
    val mediaController by mediaController.collectAsStateWithLifecycle()
    var playerState by remember { mutableStateOf<PlayerState>(PlayerState.Idle) }
    var playerMetadata by remember { mutableStateOf(PlayerMetadata()) }

    LaunchedEffect(episode) {
        when (episode) {
            UiState.Idle,
            UiState.Loading -> { }
            is UiState.Error -> { }
            is UiState.Success<Episode.Data> -> mediaController?.setEpisode((episode as UiState.Success<Episode.Data>).data)
        }
    }
    PlayerStateListener(
        player = mediaController,
        onStateChange = { state -> playerState = state },
        onChangeMetadata = { metadata -> playerMetadata = metadata }
    )

    var isPlayerScreenOpen by rememberSaveable { mutableStateOf(false) }


    var isLibraryScreenIsEpisodesFolderOpen by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            Box(modifier = Modifier.fillMaxWidth()) {
                val title = navBackStackEntry?.title()
                val dest = navBackStackEntry?.destination ?: return@Box

                var discoverScreenSearchBarExpanded by rememberSaveable { mutableStateOf(false) }
                var feedViewScreenSearchBarExpanded by rememberSaveable { mutableStateOf(false) }
                var libraryScreenSearchBarExpanded by rememberSaveable { mutableStateOf(false) }

                TopBar(
                    onNavigationButtonClick = {
                        when {
                            isPlayerScreenOpen -> isPlayerScreenOpen = false
                            isLibraryScreenIsEpisodesFolderOpen -> isLibraryScreenIsEpisodesFolderOpen = false
                            else -> navController.popBackStack()
                        }
                    },
                    isNavigationButtonEnabled = isPlayerScreenOpen || isLibraryScreenIsEpisodesFolderOpen || (!dest.hasRoute<BottomBarItem.Discover>() && !dest.hasRoute<BottomBarItem.Library>()),
                    title = title,
                    isTransparent = isPlayerScreenOpen || title == null,
                    actions = {
                        when {
                            dest.hasRoute<FeedView>() -> {
                                IconButton(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .padding(end = 8.dp)
                                        .background(
                                            MaterialTheme.colorScheme.surfaceContainerHighest,
                                            shape = CircleShape
                                        ),
                                    onClick = { feedViewScreenSearchBarExpanded = true },
                                ) {
                                    Icon(
                                        modifier = Modifier.size(24.dp),
                                        imageVector = Icons.Default.Search,
                                        contentDescription = "Search"
                                    )
                                }
                            }
                        }
                    }
                )

                if (isPlayerScreenOpen) return@Scaffold
                when {
                    dest.hasRoute<BottomBarItem.Discover>() -> {
                        DiscoveryScreenSearchBar(
                            modifier = Modifier.fillMaxWidth(),
                            onExpandedChange = { value -> discoverScreenSearchBarExpanded = value },
                            expanded = discoverScreenSearchBarExpanded,
                            navigateToFeedView = navController::openFeedViewScreen
                        )
                    }
                    dest.hasRoute<FeedView>() -> {
                        FeedViewScreenSearchBar(
                            modifier = Modifier.fillMaxWidth(),
                            onExpandedChange = { value -> feedViewScreenSearchBarExpanded = value},
                            expanded = feedViewScreenSearchBarExpanded,
                            onEpisodeClick = playerViewModel::requestEpisode
                        )
                    }
                    dest.hasRoute<BottomBarItem.Library>() -> {
                        LibraryScreenSearchBar(
                            modifier = Modifier.fillMaxWidth(),
                            mode = if (isLibraryScreenIsEpisodesFolderOpen) SearchBarMode.Episodes else SearchBarMode.Feeds,
                            navigateToFeedView = navController::openFeedViewScreen,
                            onEpisodeClick = playerViewModel::requestEpisode,
                            onExpandedChange = { value -> libraryScreenSearchBarExpanded = value},
                            expanded = libraryScreenSearchBarExpanded
                        )
                    }
                }
            }
        },
        bottomBar = {
            if (isPlayerScreenOpen) return@Scaffold
            BottomBar(
                navController = navController,
                navBackStackEntry = navBackStackEntry
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(
                    top = if (navBackStackEntry?.destination?.hasRoute<FeedView>() == true || isPlayerScreenOpen) 0.dp else innerPadding.calculateTopPadding(),
                    start = innerPadding.calculateStartPadding(LayoutDirection.Ltr),
                    end = innerPadding.calculateEndPadding(LayoutDirection.Ltr),
                    bottom = innerPadding.calculateBottomPadding()
                ).consumeWindowInsets(innerPadding)
        ) {
            if (!isPlayerScreenOpen) {
                NavView(
                    modifier = Modifier
                        .weight(1f)
                        .padding(Dimens.SpacingSurface),
                    navController = navController,

                    navigateToFeedView = navController::openFeedViewScreen,
                    onEpisodeClick = playerViewModel::requestEpisode,

                    isEpisodesFolderOpen = isLibraryScreenIsEpisodesFolderOpen,
                    openEpisodeFolder = { isLibraryScreenIsEpisodesFolderOpen = true }
                )
            }

            val withMedia = playerState is PlayerState.WithMedia
            AnimatedVisibility(
                visible = isPlayerScreenOpen && withMedia,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically(),
            ) {
                PlayerControlScreen(
                    modifier = Modifier.fillMaxSize().padding(Dimens.SpacingSurface),
                    playerState = playerState as PlayerState.WithMedia,
                    player = mediaController!!,
                    navigateToFeed = { feedId ->
                        isPlayerScreenOpen = false
                        navController.openFeedViewScreen(feedId)
                    }
                )
            }

            AnimatedVisibility(
                visible = !isPlayerScreenOpen && withMedia,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically(),
            ) {
                PlayerMiniControlPane(
                    modifier = Modifier
                        .wrapContentHeight()
                        .fillMaxWidth(),
                    state = playerState,
                    metadata = playerMetadata,
                    player = mediaController!!,
                    onClick = { isPlayerScreenOpen = true }
                )
            }

            BackHandler(enabled = isPlayerScreenOpen) { isPlayerScreenOpen = false }
            BackHandler(enabled = isLibraryScreenIsEpisodesFolderOpen) { isLibraryScreenIsEpisodesFolderOpen = false }
        }
    }
}

@kotlin.OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopBar(
    modifier: Modifier = Modifier,
    onNavigationButtonClick: () -> Unit,
    isNavigationButtonEnabled: Boolean,
    isTransparent: Boolean,
    title: String? = null,
    actions: @Composable (RowScope.() -> Unit) = {},
) {
    TopAppBar(
        modifier = modifier,
        colors = if (isTransparent) {
            TopAppBarDefaults.topAppBarColors(
                containerColor = Color.Transparent,
                scrolledContainerColor = Color.Transparent
            )
        } else {
            TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.surface,
                titleContentColor = MaterialTheme.colorScheme.onSurface
            )
        },
        navigationIcon = {
            if (isNavigationButtonEnabled) {
                IconButton(
                    modifier = Modifier
                        .padding(start = 8.dp)
                        .size(48.dp)
                        .background(
                            MaterialTheme.colorScheme.surfaceContainerHighest,
                            shape = CircleShape
                        ),
                    onClick = onNavigationButtonClick
                ) {
                    Icon(
                        modifier = Modifier.size(24.dp),
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back"
                    )
                }
            }
        },
        title = { },
        actions = actions
    )
}

@OptIn(UnstableApi::class)
@Composable
fun NavView(
    modifier: Modifier = Modifier,
    navController: NavHostController,

    navigateToFeedView: (feedId: Long) -> Unit,
    onEpisodeClick: (episodeId: Long) -> Unit,

    isEpisodesFolderOpen: Boolean,
    openEpisodeFolder: () -> Unit,
) {
    NavHost(
        modifier = modifier,
        navController = navController,
        startDestination = BottomBarItem.Discover
    ) {
        composable<BottomBarItem.Discover> {
            DiscoveryScreen(
                modifier = Modifier,
                onCategoryClick = { categoryId ->
                    navController.navigate(FeedGrid(categoryId))
                }
            )
        }
        composable<BottomBarItem.Library> {
            LibraryScreen(
                modifier = Modifier,
                isEpisodesFolderOpen = isEpisodesFolderOpen,
                openEpisodeFolder = openEpisodeFolder,
                navigateToFeedView = navigateToFeedView,
                onEpisodeClick = onEpisodeClick
            )
        }
        composable<FeedView> {
            FeedViewScreen(
                modifier = Modifier,
                onEpisodeClick = onEpisodeClick
            )
        }
        composable<FeedGrid> {
            FeedGridScreen(
                modifier = Modifier,
                navigateToFeedView = navigateToFeedView
            )
        }
    }
}

@Composable
fun BottomBar(
    navController: NavHostController,
    navBackStackEntry: NavBackStackEntry?
) {
    NavigationBar {
        val currentDestination = navBackStackEntry?.destination

        listOf(
            BottomBarItem.Discover,
            BottomBarItem.Library
        ).forEach { screen ->
            val isSelected =
                currentDestination?.hierarchy?.any { it.hasRoute(screen::class) } == true

            NavigationBarItem(
                icon = {
                    Icon(
                        imageVector = ImageVector.vectorResource(screen.iconResId),
                        contentDescription = screen.title
                    )
                },
                label = {
                    Text(
                        text = screen.title,
                        style = MaterialTheme.typography.labelMedium,
                        overflow = TextOverflow.Ellipsis,
                        maxLines = 1
                    )
                },
                selected = isSelected,
                onClick = {
                    navController.navigate(screen) {
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            )
        }
    }
}

private fun NavBackStackEntry.title(): String? {
    val dest = this.destination

    return when {
        dest.hasRoute<BottomBarItem.Discover>() -> this.toRoute<BottomBarItem.Discover>().title
        dest.hasRoute<BottomBarItem.Library>() -> this.toRoute<BottomBarItem.Library>().title
        else -> null
    }
}

private fun NavHostController.openFeedViewScreen(id: Long) {
    navigate(FeedView(feedId = id))
}

private fun Player.setEpisode(data: Episode.Data) {
    val mediaMetadata = MediaMetadata.Builder()
        .setTitle(data.title)
        .setDescription(data.description)
        .setArtworkUri(data.artworkUrl.toUri())
        .build()

    val mediaItem = MediaItem.Builder()
        .setMediaId(data.id.toString())
        .setUri(data.sourceUrl.toUri())
        .setMediaMetadata(mediaMetadata)
        .build()

    setMediaItem(mediaItem)
    prepare()
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    PodcastPlayerTheme {
    }
}