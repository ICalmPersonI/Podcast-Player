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
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.util.UnstableApi
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.calmperson.app.discover_screen.DiscoverScreen
import com.calmperson.library_screen.LibraryScreen
import com.calmperson.navigation.BottomBarItem
import com.calmperson.navigation.PodcastDetails
import com.calmperson.player.PlaybackService
import com.calmperson.player.PlayerControlScreen
import com.calmperson.player.PlayerMetadata
import com.calmperson.player.PlayerMiniControlPane
import com.calmperson.player.PlayerState
import com.calmperson.player.PlayerStateListener
import com.calmperson.podcast_details_screen.PodcastDetailsScreen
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
    val mediaController by mediaController.collectAsStateWithLifecycle()
    var playerState by remember { mutableStateOf<PlayerState>(PlayerState.Idle) }
    var playerMetadata by remember { mutableStateOf(PlayerMetadata()) }
    PlayerStateListener(
        player = mediaController,
        onStateChange = { state -> playerState = state },
        onChangeMetadata = { metadata -> playerMetadata = metadata }
    )

    var isPlayerScreenOpen by remember { mutableStateOf(false) }
    BackHandler(enabled = isPlayerScreenOpen) { isPlayerScreenOpen = false }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            if (!isPlayerScreenOpen) {
                BottomBar(navController)
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(
                    start = innerPadding.calculateStartPadding(LayoutDirection.Ltr),
                    end = innerPadding.calculateEndPadding(LayoutDirection.Ltr),
                    bottom = innerPadding.calculateBottomPadding()
                )
                .consumeWindowInsets(
                    WindowInsets(
                        left = innerPadding.calculateStartPadding(LayoutDirection.Ltr),
                        right = innerPadding.calculateEndPadding(LayoutDirection.Ltr),
                        bottom = innerPadding.calculateBottomPadding()
                    )
                )
        ) {
            if (!isPlayerScreenOpen) {
                NavView(
                    modifier = Modifier.weight(1f),
                    navController = navController,
                    mediaController = mediaController
                )
            }

            val isIdle = playerState is PlayerState.Idle
            AnimatedVisibility(
                visible = isPlayerScreenOpen && !isIdle,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically(),
            ) {
                PlayerControlScreen(
                    modifier = Modifier.padding(Dimens.SpacingSurface),
                    state = playerState,
                    metadata = playerMetadata,
                    player = mediaController!!,
                )
            }

            AnimatedVisibility(
                visible = !isPlayerScreenOpen && !isIdle,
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
        }
    }
}

@OptIn(UnstableApi::class)
@Composable
fun NavView(
    modifier: Modifier = Modifier,
    navController: NavHostController,
    mediaController: MediaController?
) {
    NavHost(
        modifier = modifier,
        navController = navController,
        startDestination = BottomBarItem.Discover
    ) {
        composable<BottomBarItem.Discover> {
            DiscoverScreen(
                modifier = Modifier.padding(Dimens.SpacingSurface),
                onFeedClick = { data ->
                    navController.navigate(
                        PodcastDetails(
                            data.id,
                            data.title,
                            data.author,
                            data.imageUrl
                        )
                    )
                }
            )
        }
        composable<BottomBarItem.Library> {
            LibraryScreen(modifier = Modifier.padding(Dimens.SpacingSurface))
        }
        composable<PodcastDetails> { navBackStack ->
            val route = navBackStack.toRoute<PodcastDetails>()
            PodcastDetailsScreen(
                modifier = Modifier.padding(Dimens.SpacingSurface),
                imageUrl = route.imageUrl,
                title = route.title,
                author = route.author,
                onEpisodeClick = { data ->
                    val mediaMetadata = MediaMetadata.Builder()
                        .setTitle(data.title)
                        .setAuthor(data.author)
                        .setDescription(data.description)
                        .setArtworkUri(data.artworkUri)
                        .build()
                    val mediaItem = MediaItem.Builder()
                        .setUri(data.sourceUri)
                        .setMediaMetadata(mediaMetadata)
                        .build()
                    mediaController?.setMediaItem(mediaItem)
                    mediaController?.prepare()
                }
            )
        }
    }
}

@Composable
fun BottomBar(navController: NavHostController) {
    NavigationBar {
        val navBackStackEntry by navController.currentBackStackEntryAsState()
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

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    PodcastPlayerTheme {
    }
}