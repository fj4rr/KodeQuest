package com.kodequest.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.kodequest.app.ui.pixel.Pal
import com.kodequest.app.ui.pixel.Sprites
import com.kodequest.app.ui.pixel.drawSpriteAnchored
import com.kodequest.app.ui.theme.KQ
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin

private const val WORLD_W = 160f

/**
 * Animated pixel-art backdrop for the Home header: a twilight sky over the mountains, a castle with a
 * waving banner, a knight walking off on a quest, fireflies, and now and then a dragon flying past.
 * Silent and purely decorative.
 */
@Composable
fun QuestHeader(modifier: Modifier = Modifier) {
    val time = remember { mutableLongStateOf(0L) }
    LaunchedEffect(Unit) {
        val start = withFrameMillis { it }
        while (true) withFrameMillis { time.longValue = it - start }
    }
    val stars = remember { List(28) { i -> Triple((i * 53 % 157).toFloat(), (i * 29 % 41).toFloat() + 2f, i * 0.7f) } }
    val knight = remember { Sprites.KNIGHT }
    val knightBack = remember { Sprites.KNIGHT.flipped() }
    val dragon = remember { Sprites.DRAGON }

    Canvas(modifier) {
        if (size.width <= 0f || size.height <= 0f) return@Canvas
        val t = time.longValue / 1000f
        val px = size.width / WORLD_W
        val worldH = size.height / px
        val horizon = worldH * 0.70f
        fun rect(c: Color, x: Float, y: Float, w: Float, h: Float, a: Float = 1f) =
            drawRect(c, Offset(x * px, y * px), Size(w * px, h * px), alpha = a)

        // Sky
        drawRect(Brush.verticalGradient(listOf(Color(0xFF0D1330), Pal.c('n'), Pal.c('d').copy(alpha = 0.9f)), endY = horizon * px))

        // Stars that twinkle
        stars.forEach { (x, y, seed) ->
            if (y < horizon - 14) {
                val a = 0.35f + 0.65f * ((sin(t * 1.7f + seed) + 1f) / 2f)
                rect(Pal.c('w'), x, y, 1f, 1f, a)
            }
        }

        // Moon (a chunky pixel disc with a crater)
        val mx = 136f; val my = 12f
        for (dy in -5..5) for (dx in -5..5) if (dx * dx + dy * dy <= 26) rect(Pal.c('y'), mx + dx, my + dy, 1f, 1f, 0.95f)
        rect(Pal.c('h'), mx - 2, my - 1, 2f, 2f, 0.5f); rect(Pal.c('h'), mx + 2, my + 2, 1f, 1f, 0.5f)

        // Mountains, two layers with slow parallax
        mountains(px, horizon, offset = t * 1.2f, height = 26f, color = Pal.c('z'), freq = 0.045f, seed = 1.3f)
        mountains(px, horizon, offset = t * 3f, height = 14f, color = Pal.c('t').copy(alpha = 0.85f), freq = 0.08f, seed = 4.1f)

        // Ground
        rect(Pal.c('G'), 0f, horizon, WORLD_W, 2f, 0.55f)
        rect(Color(0xFF14301F), 0f, horizon + 2f, WORLD_W, worldH - horizon - 2f)
        // Dirt road the knight walks on
        rect(Pal.c('m'), 0f, horizon + 6f, WORLD_W, 3f, 0.8f)

        // Castle on the right with a waving banner
        val cx = 120f
        drawSpriteAnchored(Sprites.CASTLE, Offset(cx * px, (horizon + 1f) * px), px)
        val poleX = cx + 0.5f; val poleTop = horizon - 22f - 9f
        rect(Pal.c('k'), poleX, poleTop, 1f, 9f)
        for (i in 0 until 7) {
            val wave = sin(t * 5f - i * 0.8f) * 1.2f
            rect(Pal.c('r'), poleX + 1 + i, poleTop + wave.coerceIn(-1f, 1f) + (if (i == 6) 1f else 0f), 1f, 3f - (if (i == 6) 1f else 0f))
        }
        rect(Pal.c('y'), poleX + 3, poleTop + 1 + sin(t * 5f - 2.4f).coerceIn(-1f, 1f), 1f, 1f)

        // Campfire glow by the road
        val fx = 70f; val fy = horizon + 5f
        val flicker = 0.12f + 0.05f * sin(t * 13f)
        drawCircle(Pal.c('o'), radius = 5f * px, center = Offset(fx * px, (fy - 1f) * px), alpha = flicker)
        drawSpriteAnchored(Sprites.CAMPFIRE, Offset(fx * px, (fy + 1f) * px), px)

        // Knight walking across (goes right, then turns back)
        val period = 26f
        val phase = (t % period) / period
        val goingRight = phase < 0.5f
        val kx = if (goingRight) -10f + phase * 2f * (WORLD_W + 20f) else WORLD_W + 10f - (phase - 0.5f) * 2f * (WORLD_W + 20f)
        val bob = if (((t * 6f).toInt() % 2) == 0) 0f else -0.5f
        drawSpriteAnchored(if (goingRight) knight else knightBack, Offset(kx * px, (horizon + 8f + bob) * px), px)

        // Fireflies
        for (i in 0 until 7) {
            val ffx = (i * 23f + sin(t * 0.7f + i) * 6f + t * 2f) % WORLD_W
            val ffy = horizon - 4f + sin(t * 1.3f + i * 1.9f) * 3f
            rect(Pal.c('g'), ffx, ffy, 1f, 1f, 0.4f + 0.6f * abs(sin(t * 2.2f + i)))
        }

        // A dragon flies past every 30 seconds
        val dPeriod = 30f
        val dt = t % dPeriod
        if (dt < 7f) {
            val p = dt / 7f
            val dx = WORLD_W + 30f - p * (WORLD_W + 60f)
            val dy = 22f + sin(p * PI.toFloat() * 3f) * 4f
            drawSpriteAnchored(dragon, Offset(dx * px, dy * px), px * 0.6f, alpha = 0.9f)
        }

        // Fade into the page so the header blends with the content below
        drawRect(Brush.verticalGradient(0.8f to Color.Transparent, 1f to KQ.Bg, startY = 0f, endY = size.height))
    }
}

/** A ridge of pixel columns, height from layered sine waves. */
private fun DrawScope.mountains(px: Float, horizon: Float, offset: Float, height: Float, color: Color, freq: Float, seed: Float) {
    var x = 0
    while (x < WORLD_W.toInt()) {
        val u = (x + offset) * freq
        val h = height * (0.55f + 0.3f * sin(u + seed) + 0.15f * sin(u * 2.7f + seed * 2f))
        val top = horizon - h.coerceAtLeast(2f)
        drawRect(color, Offset(x * px, top * px), Size(px + 0.5f, (horizon - top) * px))
        x++
    }
}
