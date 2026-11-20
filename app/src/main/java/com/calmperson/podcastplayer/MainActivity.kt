package com.calmperson.podcastplayer

import android.content.ComponentName
import android.os.Bundle
import android.widget.Toast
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
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.content.ContextCompat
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
import com.calmperson.app.discover_screen.feed_grid.FeedGridScreen
import com.calmperson.library_screen.LibraryScreen
import com.calmperson.navigation.BottomBarItem
import com.calmperson.navigation.FeedView
import com.calmperson.navigation.FeedGrid
import com.calmperson.player.PlayerPlaybackService
import com.calmperson.player.player_control_screen.PlayerControlScreen
import com.calmperson.player.PlayerMetadata
import com.calmperson.player.mini_control_pane.PlayerMiniControlPane
import com.calmperson.player.PlayerState
import com.calmperson.player.PlayerStateListener
import com.calmperson.player.PlayerViewModel
import com.calmperson.podcast_details_screen.FeedViewScreen
import com.calmperson.typography.UiState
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
            ComponentName(this, PlayerPlaybackService::class.java)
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
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                MainScreen(
                    navController = navController,
                    mediaController = mediaController,
                    navBackStackEntry = navBackStackEntry
                )
            }
        }
    }
}

@Composable
fun MainScreen(
    navController: NavHostController,
    navBackStackEntry: NavBackStackEntry?,
    mediaController: StateFlow<MediaController?>
) {
    val context = LocalContext.current

    val playerViewModel: PlayerViewModel = hiltViewModel()
    val playerMetadataUiState by playerViewModel.metadataUiState.collectAsStateWithLifecycle()
    var playerMetadata by remember { mutableStateOf<PlayerMetadata?>(null) }
    val mediaController by mediaController.collectAsStateWithLifecycle()
    var playerState by remember { mutableStateOf<PlayerState>(PlayerState.Idle) }

    val playbackFailedMsg = stringResource(com.calmperson.typography.R.string.playback_failed_message)
    LaunchedEffect(playerMetadataUiState) {
        when (playerMetadataUiState) {
            UiState.Idle,
            UiState.Loading -> {}
            is UiState.Error -> {
                Toast.makeText(context, playbackFailedMsg, Toast.LENGTH_SHORT).show()
                mediaController?.stop()
                mediaController?.clearMediaItems()
            }
            is UiState.Success<PlayerMetadata> -> {
                val metadata = (playerMetadataUiState as UiState.Success<PlayerMetadata>).data
                playerMetadata = metadata
                if (mediaController?.currentMediaItem?.mediaId != metadata.id) {
                    mediaController?.setEpisode(metadata)
                }
            }
        }
    }
    PlayerStateListener(
        player = mediaController,
        onStateChange = { state -> playerState = state }
    )

    var isPlayerControlScreenOpen by rememberSaveable { mutableStateOf(false) }

    Box(
        modifier = Modifier.fillMaxSize(),
    ) {
        val withMedia = playerState is PlayerState.WithMedia

        NavView(
            modifier = Modifier.fillMaxSize(),
            navController = navController,
            navBackStackEntry = navBackStackEntry,
            navigateToFeedView = { feedId ->
                navController.navigate(FeedView(feedId))
            },
            onEpisodeClick = playerViewModel::setEpisode,
            playerMiniControlPane = { modifier ->
                AnimatedVisibility(
                    modifier = modifier,
                    visible = !isPlayerControlScreenOpen && withMedia && playerMetadata != null,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically(),
                ) {
                    PlayerMiniControlPane(
                        modifier = Modifier.wrapContentHeight().fillMaxWidth(),
                        state = playerState,
                        metadata = playerMetadata!!,
                        player = mediaController!!,
                        onClick = { isPlayerControlScreenOpen = true }
                    )
                }
            },
            playerControlScreenBackHandler = {
                BackHandler(enabled = isPlayerControlScreenOpen) { isPlayerControlScreenOpen = false }
            }
        )

        AnimatedVisibility(
            visible = isPlayerControlScreenOpen && withMedia,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically(),
        ) {
            PlayerControlScreen(
                modifier = Modifier.fillMaxSize(),
                playerState = playerState as PlayerState.WithMedia,
                player = mediaController!!,
                navigateToFeed = { feedId ->
                    isPlayerControlScreenOpen = false
                    navController.navigate(FeedView(feedId))
                },
                popBackStack = {
                    isPlayerControlScreenOpen = false
                }
            )
        }
    }

}

@OptIn(UnstableApi::class)
@Composable
fun NavView(
    modifier: Modifier = Modifier,

    navController: NavHostController,
    navBackStackEntry: NavBackStackEntry?,

    navigateToFeedView: (feedId: Long) -> Unit,
    onEpisodeClick: (episodeId: Long) -> Unit,

    playerMiniControlPane: @Composable (modifier: Modifier) -> Unit,
    playerControlScreenBackHandler: @Composable () -> Unit
) {
    NavHost(
        modifier = modifier,
        navController = navController,
        startDestination = BottomBarItem.Discover,
        enterTransition = { slideInHorizontally(initialOffsetX = { it }) },
        exitTransition = { slideOutHorizontally(targetOffsetX = { -it }) },
        popEnterTransition = { slideInHorizontally(initialOffsetX = { -it }) },
        popExitTransition = { slideOutHorizontally(targetOffsetX = { it }) }
    ) {
        composable<BottomBarItem.Discover> {
            DiscoveryScreen(
                modifier = Modifier,
                navigateToFeedView = navigateToFeedView,
                navigateToFeedGrid = { categoryId, title ->
                    navController.navigate(FeedGrid(categoryId, title))
                },
                bottomBar = {
                    BottomBar(
                        navController = navController,
                        navBackStackEntry = navBackStackEntry
                    )
                },
                playerMiniControlPane = playerMiniControlPane,
                playerControlScreenBackHandler = playerControlScreenBackHandler
            )
        }
        composable<BottomBarItem.Library> {
            LibraryScreen(
                modifier = Modifier,
                navigateToFeedView = navigateToFeedView,
                onEpisodeClick = onEpisodeClick,
                popBackStack = { navController.popBackStack() },
                bottomBar = {
                    BottomBar(
                        navController = navController,
                        navBackStackEntry = navBackStackEntry
                    )
                },
                playerMiniControlPane = playerMiniControlPane,
                playerControlScreenBackHandler = playerControlScreenBackHandler
            )
        }
        composable<FeedView> {
            FeedViewScreen(
                modifier = Modifier,
                onEpisodeClick = onEpisodeClick,
                popBackStack = { navController.popBackStack() },
                playerMiniControlPane = playerMiniControlPane,
                playerControlScreenBackHandler = playerControlScreenBackHandler
            )
        }
        composable<FeedGrid> { navBackStackEntry ->
            val route: FeedGrid = navBackStackEntry.toRoute()
            FeedGridScreen(
                modifier = Modifier,
                categoryId = route.categoryId,
                title = route.title,
                navigateToFeedView = navigateToFeedView,
                popBackStack = { navController.popBackStack() },
                playerMiniControlPane = playerMiniControlPane,
                playerControlScreenBackHandler = playerControlScreenBackHandler,
                bottomBar = {
                    BottomBar(
                        navController = navController,
                        navBackStackEntry = navBackStackEntry
                    )
                }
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

@OptIn(UnstableApi::class)
private fun Player.setEpisode(metadata: PlayerMetadata) {
    val mediaMetadata = MediaMetadata.Builder()
        .setTitle(metadata.title)
        .setAuthor(metadata.author)
        .setDescription(metadata.description)
        .setArtworkUri(metadata.artworkUri)
        .build()

    val mediaItem = MediaItem.Builder()
        .setMediaId(metadata.id)
        .setUri(metadata.sourceUri)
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