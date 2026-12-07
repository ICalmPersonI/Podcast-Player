package com.calmperson.podcastplayer

import android.content.ComponentName
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.calmperson.player.PlayerPlaybackService
import com.calmperson.main_screen.MainScreen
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
                val mediaController by mediaController.collectAsStateWithLifecycle()
                MainScreen(
                    navController = navController,
                    navBackStackEntry = navBackStackEntry,
                    mediaController = mediaController
                )
            }
        }
    }
}




