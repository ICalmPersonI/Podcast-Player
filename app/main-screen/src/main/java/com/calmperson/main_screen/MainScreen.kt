package com.calmperson.main_screen

import android.widget.Toast
import androidx.annotation.OptIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.core.net.toUri
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.session.MediaController
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.calmperson.app.discover_screen.discover.DiscoverScreen
import com.calmperson.app.discover_screen.feed_grid.FeedGridScreen
import com.calmperson.feed_view_screen.FeedViewScreen
import com.calmperson.library_screen.LibraryScreen
import com.calmperson.main_screen.MainScreenTestTag.PLAYER_MINI_CONTROL_PANE
import com.calmperson.player.PlayerMediaMetadata
import com.calmperson.player.PlayerState
import com.calmperson.player.PlayerStateListener
import com.calmperson.player.PlayerViewModel
import com.calmperson.player.mini_control_pane.PlayerMiniControlPane
import com.calmperson.player.player_control_screen.PlayerControlScreen
import com.calmperson.typography.UiState

internal object MainScreenTestTag {
    private const val PREFIX = "main_screen"

    const val PLAYER_MINI_CONTROL_PANE = "${PREFIX}_player_mini_control_pane"
}

@Composable
fun MainScreen(
    navController: NavHostController,
    navBackStackEntry: NavBackStackEntry?,
    mediaController: MediaController?,
    playerViewModel: PlayerViewModel = hiltViewModel<PlayerViewModel>()
) {
    val playerMediaMetadata by playerViewModel.mediaMetadata.collectAsStateWithLifecycle()

    val context = LocalContext.current
    val playbackFailedMsg = stringResource(com.calmperson.typography.R.string.playback_failed_message)
    LaunchedEffect(playerMediaMetadata) {
        when (playerMediaMetadata) {
            UiState.Idle,
            UiState.Loading -> {
            }

            is UiState.Error -> {
                Toast.makeText(context, playbackFailedMsg, Toast.LENGTH_SHORT).show()
                mediaController?.stop()
                mediaController?.clearMediaItems()
            }

            is UiState.Success<PlayerMediaMetadata> -> {
                val metadata = (playerMediaMetadata as UiState.Success<PlayerMediaMetadata>).data
                if (mediaController?.currentMediaItem?.mediaId != metadata.mediaId.toString()) {
                    mediaController?.setEpisode(metadata)
                }
            }
        }
    }

    var playerState by remember { mutableStateOf<PlayerState>(PlayerState.Idle) }
    PlayerStateListener(
        player = mediaController,
        onStateChange = { state -> playerState = state }
    )

    Content(
        navController = navController,
        navBackStackEntry = navBackStackEntry,
        playerMediaMetadata = (playerMediaMetadata as? UiState.Success<PlayerMediaMetadata>)?.data,
        playerState = playerState,
        player = mediaController,
        setEpisode = playerViewModel::setEpisode,
        navigateToFeedView = { feedId ->
            navController.navigate(
                FeedViewScreen(feedId)
            )
        },
        navigateToFeedGrid = { categoryId, title ->
            navController.navigate(
                FeedGridScreen(categoryId, title)
            )
        },
        navigateToPlayerControlScreen = { episodeId ->
            navController.navigate(
                PlayerControlScreen(episodeId)
            )
        }
    )
}

@Composable
private fun Content(
    navController: NavHostController,
    navBackStackEntry: NavBackStackEntry?,
    playerMediaMetadata: PlayerMediaMetadata?,
    playerState: PlayerState,
    player: Player?,
    navigateToFeedView: (feedId: Long) -> Unit,
    navigateToFeedGrid: (categoryId: Int, title: String) -> Unit,
    navigateToPlayerControlScreen: (episodeId: Long) -> Unit,
    setEpisode: (episodeId: Long) -> Unit
) {
    val miniPlayerVisibilityState = remember {
        MutableTransitionState(false)
    }
    NavView(
        modifier = Modifier.fillMaxSize(),

        navController = navController,
        navBackStackEntry = navBackStackEntry,

        navigateToFeedView = navigateToFeedView,
        navigateToFeedGrid = navigateToFeedGrid,
        onEpisodeClick = setEpisode,

        playerState = playerState,
        player = player,

        playerMiniControlPane = {
            PlayerMiniControlPaneContainer(
                visibilityState = miniPlayerVisibilityState,
                playerMediaMetadata = playerMediaMetadata,
                playerState = playerState,
                player = player,
                navigateToPlayerControlScreen = {
                    val episodeId =
                        playerMediaMetadata?.mediaId ?: return@PlayerMiniControlPaneContainer
                    navigateToPlayerControlScreen(episodeId)
                }
            )
        }
    )
}

@OptIn(UnstableApi::class)
@Composable
private fun NavView(
    modifier: Modifier = Modifier,

    navController: NavHostController,
    navBackStackEntry: NavBackStackEntry?,

    navigateToFeedView: (feedId: Long) -> Unit,
    navigateToFeedGrid: (categoryId: Int, title: String) -> Unit,
    onEpisodeClick: (episodeId: Long) -> Unit,

    playerState: PlayerState,
    player: Player?,

    playerMiniControlPane: @Composable () -> Unit,
) {

    val bottomAppBar = @Composable {
        BottomBar(
            navController = navController,
            navBackStackEntry = navBackStackEntry
        )
    }

    NavHost(
        modifier = modifier,
        navController = navController,
        startDestination = BottomBarItem.DiscoverScreen,
        enterTransition = { slideInHorizontally(initialOffsetX = { it }) },
        exitTransition = { slideOutHorizontally(targetOffsetX = { -it }) },
        popEnterTransition = { slideInHorizontally(initialOffsetX = { -it }) },
        popExitTransition = { slideOutHorizontally(targetOffsetX = { it }) }
    ) {
        composable<BottomBarItem.DiscoverScreen> {
            DiscoverScreen(
                modifier = Modifier.fillMaxSize(),
                navigateToFeedView = navigateToFeedView,
                navigateToFeedGrid = navigateToFeedGrid,
                bottomBar = bottomAppBar,
                playerMiniControlPane = playerMiniControlPane
            )
        }
        composable<BottomBarItem.LibraryScreen> {
            LibraryScreen(
                modifier = Modifier.fillMaxSize(),
                navigateToFeedView = navigateToFeedView,
                onEpisodeClick = onEpisodeClick,
                bottomBar = bottomAppBar,
                playerMiniControlPane = playerMiniControlPane
            )
        }
        composable<PlayerControlScreen>(
            enterTransition = { slideInVertically(initialOffsetY = { -it }) },
            exitTransition = { slideOutVertically(targetOffsetY = { -it }) },
            popEnterTransition = { slideInVertically(initialOffsetY = { -it }) },
            popExitTransition = { slideOutVertically(targetOffsetY = { -it }) }
        ) { navBackStackEntry ->
            val route: PlayerControlScreen = navBackStackEntry.toRoute()
            PlayerControlScreen(
                modifier = Modifier.fillMaxSize(),
                episodeId = route.episodeId,
                playerState = playerState,
                player = player,
                navigateToFeedView = navigateToFeedView,
                popBackStack = { navController.popBackStack() }
            )
        }
        composable<FeedViewScreen> { navBackStackEntry ->
            val route: FeedViewScreen = navBackStackEntry.toRoute()
            FeedViewScreen(
                modifier = Modifier.fillMaxSize(),
                feedId = route.feedId,
                onEpisodeClick = onEpisodeClick,
                popBackStack = { navController.popBackStack() },
                playerMiniControlPane = playerMiniControlPane
            )
        }
        composable<FeedGridScreen> { navBackStackEntry ->
            val route: FeedGridScreen = navBackStackEntry.toRoute()
            FeedGridScreen(
                modifier = Modifier.fillMaxSize(),
                categoryId = route.categoryId,
                title = route.title,
                navigateToFeedView = navigateToFeedView,
                popBackStack = { navController.popBackStack() },
                playerMiniControlPane = playerMiniControlPane,
                bottomBar = bottomAppBar
            )
        }
    }
}

@Composable
private fun BottomBar(
    navController: NavHostController,
    navBackStackEntry: NavBackStackEntry?
) {
    NavigationBar {
        val currentDestination = navBackStackEntry?.destination

        listOf(
            BottomBarItem.DiscoverScreen,
            BottomBarItem.LibraryScreen
        ).forEach { screen ->
            val isSelected = currentDestination?.hierarchy?.any {
                it.hasRoute(screen::class)
            } == true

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

@Composable
internal fun PlayerMiniControlPaneContainer(
    modifier: Modifier = Modifier,
    visibilityState: MutableTransitionState<Boolean>,
    playerMediaMetadata: PlayerMediaMetadata?,
    playerState: PlayerState,
    player: Player?,
    navigateToPlayerControlScreen: () -> Unit
) {
    var displayedMetadata by remember {
        mutableStateOf<PlayerMediaMetadata?>(null)
    }

    LaunchedEffect(playerMediaMetadata) {
        if (playerMediaMetadata != null) {
            displayedMetadata = playerMediaMetadata
        }

        visibilityState.targetState = playerMediaMetadata != null
    }

    LaunchedEffect(visibilityState.isIdle, visibilityState.currentState) {
        if (visibilityState.isIdle && !visibilityState.currentState) {
            displayedMetadata = null
        }
    }

    AnimatedVisibility(
        modifier = modifier
            .wrapContentHeight()
            .fillMaxWidth(),
        visibleState = visibilityState,
        enter = fadeIn() + expandVertically(),
        exit = fadeOut() + shrinkVertically()
    ) {
        displayedMetadata?.let { metadata ->
            PlayerMiniControlPane(
                modifier = Modifier.testTag(PLAYER_MINI_CONTROL_PANE),
                playerMediaMetadata = metadata,
                playerState = playerState,
                player = player,
                navigateToPlayerControlScreen = navigateToPlayerControlScreen
            )
        }
    }
}

private fun Player.setEpisode(metadata: PlayerMediaMetadata) {
    val mediaMetadata = MediaMetadata.Builder()
        .setTitle(metadata.title)
        .setArtist(metadata.author)
        .setDescription(metadata.description)
        .setArtworkUri(metadata.artworkUrl.toString().toUri())
        .build()

    val mediaItem = MediaItem.Builder()
        .setMediaId(metadata.mediaId.toString())
        .setUri(metadata.sourceUrl.toString())
        .setMediaMetadata(mediaMetadata)
        .build()

    setMediaItem(mediaItem)
    prepare()
}