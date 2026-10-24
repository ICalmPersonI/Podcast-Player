package com.calmperson.podcastplayer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.tooling.preview.Preview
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
import com.calmperson.podcast_details_screen.PodcastDetailsScreen
import com.calmperson.typography.theme.Dimens
import com.calmperson.typography.theme.PodcastPlayerTheme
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
                    NavView()
                }
            }
        }
    }
}

@Composable
fun NavView(
    modifier: Modifier = Modifier
) {
    val navController = rememberNavController()
    Scaffold(
        modifier = modifier,
        bottomBar = { BottomBar(navController) }
    ) { innerPadding ->
        NavHost(
            modifier = Modifier.padding(innerPadding).consumeWindowInsets(innerPadding),
            navController = navController,
            startDestination = BottomBarItem.Discover
        ) {
            composable<BottomBarItem.Discover> {
                DiscoverScreen(
                    modifier = Modifier.padding(Dimens.SpacingSurface),
                    onFeedItemClick = { data ->
                        navController.navigate(PodcastDetails(data.id, data.title, data.author, data.imageUrl))
                    }
                )
            }
            composable<BottomBarItem.Library> {
                LibraryScreen(modifier = Modifier.padding(Dimens.SpacingSurface))
            }
            composable<PodcastDetails> { navController ->
                val route = navController.toRoute<PodcastDetails>()
                PodcastDetailsScreen(
                    modifier = Modifier.padding(Dimens.SpacingSurface),
                    imageUrl = route.imageUrl,
                    title = route.title,
                    author = route.author
                )
            }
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
        NavView()
    }
}