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
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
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
import com.calmperson.player.PlayerMiniControlPane
import com.calmperson.player.PlayerState
import com.calmperson.podcast_details_screen.PodcastDetailsScreen
import com.calmperson.typography.theme.Dimens
import com.calmperson.typography.theme.PodcastPlayerTheme
import com.google.common.util.concurrent.MoreExecutors
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PodcastPlayerTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()

                    val context = LocalContext.current
                    val lifecycleOwner = LocalLifecycleOwner.current

                    var controller by remember { mutableStateOf<MediaController?>(null) }
                    var playerControlPaneState by remember { mutableStateOf<PlayerState?>(null) }
                    var isPlayerScreenOpen by remember { mutableStateOf<Boolean>(false) }

                    DisposableEffect(lifecycleOwner) {
                        val sessionToken = SessionToken(context, ComponentName(context, PlaybackService::class.java))
                        val controllerFuture = MediaController.Builder(context, sessionToken).buildAsync()

                        val listener = object : Player.Listener {
                            @OptIn(UnstableApi::class)
                            override fun onEvents(
                                player: Player,
                                events: Player.Events
                            ) {
                                val hasMedia = player.currentMediaItem != null
                                val metaData = player.mediaMetadata

                                playerControlPaneState = if (hasMedia) {
                                    PlayerState(
                                        title = metaData.title.toString(),
                                        author = metaData.author.toString(),
                                        description = metaData.description.toString(),
                                        artwork = metaData.artworkUri,
                                        isPlaying = player.isPlaying,
                                        duration = player.duration
                                    )
                                } else {
                                    null
                                }
                            }
                        }

                        controllerFuture.addListener({
                            controller = controllerFuture.get()
                            controller?.addListener(listener)
                        }, MoreExecutors.directExecutor())


                        val observer = LifecycleEventObserver { _, event ->
                            if (event == Lifecycle.Event.ON_STOP) {
                            }
                        }
                        lifecycleOwner.lifecycle.addObserver(observer)

                        onDispose {
                            lifecycleOwner.lifecycle.removeObserver(observer)
                            MediaController.releaseFuture(controllerFuture)
                        }
                    }

                    BackHandler(enabled = isPlayerScreenOpen) { isPlayerScreenOpen = false }
                    if (!isPlayerScreenOpen) {
                        Scaffold(
                            modifier = Modifier,
                            bottomBar = { BottomBar(navController) }
                        ) { innerPadding ->
                            Column(
                                modifier = Modifier
                                    .padding(innerPadding)
                                    .consumeWindowInsets(innerPadding)
                            ) {
                                NavView(
                                    modifier = Modifier.weight(1f),
                                    navController = navController,
                                    mediaController = controller
                                )

                                if (!isPlayerScreenOpen && playerControlPaneState != null && controller != null) {
                                    PlayerMiniControlPane(
                                        modifier = Modifier.wrapContentHeight().fillMaxWidth(),
                                        state = playerControlPaneState!!,
                                        mediaController = controller!!,
                                        onClick = { isPlayerScreenOpen = true }
                                    )
                                }
                            }
                        }
                    }

                    AnimatedVisibility(
                        visible = isPlayerScreenOpen,
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically(),
                    ) {
                        Scaffold(
                            modifier = Modifier,
                        ) { innerPadding ->
                            Box(
                                modifier = Modifier
                                    .padding(innerPadding)
                                    .consumeWindowInsets(innerPadding)
                            ) {
                                PlayerControlScreen(
                                    modifier = Modifier.padding(Dimens.SpacingSurface),
                                    state = playerControlPaneState!!,
                                    mediaController = controller!!,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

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
                    navController.navigate(PodcastDetails(data.id, data.title, data.author, data.imageUrl))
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
                        .setArtist(data.author)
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
            val isSelected = currentDestination?.hierarchy?.any { it.hasRoute(screen::class) } == true

            NavigationBarItem(
                icon = {
                    Icon(
                        imageVector = ImageVector.vectorResource(screen.iconResId),
                        contentDescription = screen.title
                    )
                },
                label = { Text(screen.title) },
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