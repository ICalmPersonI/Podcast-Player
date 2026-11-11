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
import com.calmperson.library_screen.search_bar.SearchResult
import com.calmperson.local_persistence.api.model.Episode
import com.calmperson.local_persistence.api.model.Feed
import com.calmperson.navigation.BottomBarItem
import com.calmperson.navigation.FeedView
import com.calmperson.navigation.FeedGrid
import com.calmperson.player.PlaybackService
import com.calmperson.player.PlayerControlScreen
import com.calmperson.player.PlayerMetadata
import com.calmperson.player.PlayerMiniControlPane
import com.calmperson.player.PlayerState
import com.calmperson.player.PlayerStateListener
import com.calmperson.podcast_details_screen.FeedViewScreen
import com.calmperson.podcast_details_screen.search_bar.FeedViewScreenSearchBar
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

    val mediaController by mediaController.collectAsStateWithLifecycle()
    var playerState by remember { mutableStateOf<PlayerState>(PlayerState.Idle) }
    var playerMetadata by remember { mutableStateOf(PlayerMetadata()) }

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
                    onNavigationButtonClick = if (title == null) {
                        { navController.popBackStack() }
                    } else null,
                    title = title,
                    isTransparent = title == null,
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

                when {
                    dest.hasRoute<BottomBarItem.Discover>() -> {
                        DiscoveryScreenSearchBar(
                            modifier = Modifier.fillMaxWidth(),
                            onExpandedChange = { value -> discoverScreenSearchBarExpanded = value },
                            expanded = discoverScreenSearchBarExpanded,
                            onFeedClick = { data ->
                                navController.openFeedViewScreen(
                                    id = data.id,
                                    title = data.title,
                                    author = data.author,
                                    description = data.description,
                                    imageUrl = data.imageUrl
                                )
                            }
                        )
                    }
                    dest.hasRoute<FeedView>() -> {
                        val route = navBackStackEntry?.toRoute<FeedView>() ?: return@Box
                        FeedViewScreenSearchBar(
                            modifier = Modifier.fillMaxWidth(),
                            onExpandedChange = { value -> feedViewScreenSearchBarExpanded = value},
                            expanded = feedViewScreenSearchBarExpanded,
                            author = route.author,
                            onEpisodeClick = { data -> mediaController?.setEpisode(data) }
                        )
                    }
                    dest.hasRoute<BottomBarItem.Library>() -> {
                        LibraryScreenSearchBar(
                            modifier = Modifier.fillMaxWidth(),
                            mode = if (isLibraryScreenIsEpisodesFolderOpen) SearchBarMode.Episodes else SearchBarMode.Feeds,
                            onFeedClick = { data ->
                                navController.openFeedViewScreen(
                                    id = data.id,
                                    title = data.title,
                                    author = data.author,
                                    description = data.description,
                                    imageUrl = data.imageUrl
                                )
                            },
                            onEpisodeClick = { data -> mediaController?.setEpisode(data) },
                            onExpandedChange = { value -> libraryScreenSearchBarExpanded = value},
                            expanded = libraryScreenSearchBarExpanded ,
                        )
                    }
                }
            }
        },
        bottomBar = {
            if (!isPlayerScreenOpen) {
                BottomBar(
                    navController = navController,
                    navBackStackEntry = navBackStackEntry
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(
                    top = if (navBackStackEntry?.destination?.hasRoute<FeedView>() == true) 0.dp else innerPadding.calculateTopPadding(),
                    start = innerPadding.calculateStartPadding(LayoutDirection.Ltr),
                    end = innerPadding.calculateEndPadding(LayoutDirection.Ltr),
                    bottom = innerPadding.calculateBottomPadding()
                )
                .consumeWindowInsets(innerPadding)
        ) {
            if (!isPlayerScreenOpen) {
                NavView(
                    modifier = Modifier
                        .weight(1f)
                        .padding(Dimens.SpacingSurface),
                    navController = navController,

                    onFeedClick = { data ->
                        navController.openFeedViewScreen(
                            id = data.id,
                            title = data.title,
                            author = data.author,
                            description = data.description,
                            imageUrl = data.imageUrl
                        )
                    },
                    onEpisodeClick = { data ->
                        mediaController?.setEpisode(data)
                    },

                    isEpisodesFolderOpen = isLibraryScreenIsEpisodesFolderOpen,
                    onEpisodesFolderClick = { isLibraryScreenIsEpisodesFolderOpen = true }
                )
            }

            val withMedia = playerState is PlayerState.WithMedia
            AnimatedVisibility(
                visible = isPlayerScreenOpen && withMedia,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically(),
            ) {
                PlayerControlScreen(
                    modifier = Modifier.padding(Dimens.SpacingSurface),
                    state = playerState as PlayerState.WithMedia,
                    metadata = playerMetadata,
                    player = mediaController!!,
                    onHeaderClick = {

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
    onNavigationButtonClick: (() -> Unit)?,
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
            onNavigationButtonClick?.let { onClick ->
                IconButton(
                    modifier = Modifier
                        .padding(start = 8.dp)
                        .size(48.dp)
                        .background(
                            MaterialTheme.colorScheme.surfaceContainerHighest,
                            shape = CircleShape
                        ),
                    onClick = onClick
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

    onFeedClick: (data: Feed) -> Unit,
    onEpisodeClick: (data: Episode) -> Unit,

    isEpisodesFolderOpen: Boolean,
    onEpisodesFolderClick: () -> Unit,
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
                onEpisodesFolderClick = onEpisodesFolderClick,
                onFeedClick = onFeedClick,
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
                onFeedClick = onFeedClick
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

private fun NavHostController.openFeedViewScreen(
    id: Long,
    title: String,
    author: String,
    description: String,
    imageUrl: String,
) {
    navigate(
        FeedView(
            feedId = id,
            title = title,
            author = author,
            description = description,
            imageUrl = imageUrl
        )
    )
}

@OptIn(UnstableApi::class)
private fun Player.setEpisode(data: Episode) {
    val mediaMetadata = MediaMetadata.Builder()
        .setTitle(data.title)
        .setAuthor(data.author)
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