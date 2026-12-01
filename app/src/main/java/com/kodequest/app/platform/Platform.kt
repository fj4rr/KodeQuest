package com.kodequest.app.platform

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.PlayerConstants
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.YouTubePlayer as YtPlayer
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.listeners.AbstractYouTubePlayerListener
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.options.IFramePlayerOptions
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.views.YouTubePlayerView
import kotlinx.coroutines.delay

/**
 * Android-only bits live here so the rest of the UI stays portable (and can be checked on JVM/desktop).
 */
@Composable
fun PlatformBackHandler(enabled: Boolean, onBack: () -> Unit) = BackHandler(enabled, onBack)

/**
 * Embedded YouTube player (android-youtube-player, Apache-2.0).
 *
 * The player is initialized by hand with an explicit origin, because YouTube now refuses embeds that
 * arrive without a valid origin/referrer (errors 152/153), which showed up as a black box.
 * [onFailed] fires when YouTube reports an error or the player never gets ready, so the caller can
 * offer to open the video in the YouTube app instead.
 */
@Composable
fun YouTubePlayer(videoId: String, modifier: Modifier = Modifier, onFailed: () -> Unit = {}) {
    val context = LocalContext.current
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val failed by rememberUpdatedState(onFailed)
    val ready = remember(videoId) { mutableStateOf(false) }
    val playerView = remember(videoId) {
        YouTubePlayerView(context).apply {
            enableAutomaticInitialization = false
            val options = IFramePlayerOptions.Builder(context)
                .controls(1)
                .fullscreen(0)
                .rel(0)
                .origin("https://${context.packageName}")
                .build()
            initialize(object : AbstractYouTubePlayerListener() {
                override fun onReady(youTubePlayer: YtPlayer) {
                    ready.value = true
                    youTubePlayer.loadVideo(videoId, 0f)
                }

                override fun onError(youTubePlayer: YtPlayer, error: PlayerConstants.PlayerError) {
                    failed()
                }
            }, true, options)
        }
    }
    // If the IFrame API never comes up (no network, blocked WebView, ...), don't leave a black box forever.
    LaunchedEffect(videoId) {
        delay(15_000)
        if (!ready.value) failed()
    }
    DisposableEffect(playerView, lifecycle) {
        lifecycle.addObserver(playerView)
        onDispose {
            lifecycle.removeObserver(playerView)
            playerView.release()
        }
    }
    AndroidView(factory = { playerView }, modifier = modifier)
}

/** Returns a function that opens a video in the YouTube app, or in the browser if the app isn't installed. */
@Composable
fun rememberOpenYouTube(): (String) -> Unit {
    val context = LocalContext.current
    return remember(context) { { id: String -> openYouTube(context, id) } }
}

private fun openYouTube(context: Context, videoId: String) {
    val app = Intent(Intent.ACTION_VIEW, Uri.parse("vnd.youtube:$videoId")).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    val web = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com/watch?v=$videoId")).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    try {
        context.startActivity(app)
    } catch (_: ActivityNotFoundException) {
        runCatching { context.startActivity(web) }
    }
}
