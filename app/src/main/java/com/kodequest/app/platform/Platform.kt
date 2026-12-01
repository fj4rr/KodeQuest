package com.kodequest.app.platform

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.ContextWrapper
import android.content.pm.ActivityInfo
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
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
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.listeners.FullscreenListener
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
    val fullscreen = remember(videoId) { FullscreenHost(context.findActivity()) }
    val playerView = remember(videoId) {
        YouTubePlayerView(context).apply {
            enableAutomaticInitialization = false
            addFullscreenListener(fullscreen)
            val options = IFramePlayerOptions.Builder(context)
                .controls(1)
                .fullscreen(if (fullscreen.activity != null) 1 else 0)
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
            fullscreen.exit()
            lifecycle.removeObserver(playerView)
            playerView.release()
        }
    }
    BackHandler(enabled = fullscreen.active.value) { fullscreen.exit() }
    AndroidView(factory = { playerView }, modifier = modifier)
}

/**
 * Shows the player's fullscreen view on top of the whole activity, in landscape with the system bars
 * hidden, and puts everything back when fullscreen ends (YouTube's own button, Back, or leaving the screen).
 */
private class FullscreenHost(val activity: Activity?) : FullscreenListener {
    val active = mutableStateOf(false)
    private var view: View? = null
    private var exitCallback: (() -> Unit)? = null
    private var savedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED

    override fun onEnterFullscreen(fullscreenView: View, exitFullscreen: () -> Unit) {
        val act = activity ?: return exitFullscreen()
        val root = act.findViewById<ViewGroup>(android.R.id.content) ?: return exitFullscreen()
        (fullscreenView.parent as? ViewGroup)?.removeView(fullscreenView)
        fullscreenView.setBackgroundColor(android.graphics.Color.BLACK)
        root.addView(fullscreenView, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT))
        view = fullscreenView
        exitCallback = exitFullscreen
        savedOrientation = act.requestedOrientation
        act.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        WindowCompat.getInsetsController(act.window, act.window.decorView).apply {
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            hide(WindowInsetsCompat.Type.systemBars())
        }
        active.value = true
    }

    override fun onExitFullscreen() = restore()

    /** Leave fullscreen from our side (Back, or the player going away). */
    fun exit() {
        val cb = exitCallback ?: return
        exitCallback = null
        runCatching { cb() }
        restore()
    }

    private fun restore() {
        val act = activity ?: return
        view?.let { v -> (v.parent as? ViewGroup)?.removeView(v) }
        view = null
        exitCallback = null
        if (!active.value) return
        act.requestedOrientation = savedOrientation
        WindowCompat.getInsetsController(act.window, act.window.decorView).show(WindowInsetsCompat.Type.systemBars())
        active.value = false
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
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
