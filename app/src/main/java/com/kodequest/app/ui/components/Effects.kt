package com.kodequest.app.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kodequest.app.ui.theme.KQ
import com.kodequest.app.ui.theme.Mono
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/** Bar XP beranimasi dengan kilau yang berjalan. */
@Composable
fun XpBar(progress: Float, modifier: Modifier = Modifier, color: Color = KQ.Neon, height: Dp = 12.dp) {
    val animated by animateFloatAsState(progress.coerceIn(0f, 1f), tween(900, easing = FastOutSlowInEasing), label = "xp")
    val shimmer = rememberInfiniteTransition(label = "shimmer")
    val shift by shimmer.animateFloat(0f, 1f, infiniteRepeatable(tween(1800, easing = LinearEasing)), label = "shift")
    Box(
        modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(50))
            .background(KQ.SurfaceHigh)
            .drawBehind {
                val w = size.width * animated
                if (w <= 0f) return@drawBehind
                drawRoundRect(
                    Brush.horizontalGradient(listOf(color.copy(alpha = 0.7f), color)),
                    size = Size(w, size.height),
                    cornerRadius = CornerRadius(size.height / 2),
                )
                val x = -size.width * 0.3f + shift * size.width * 1.6f
                if (x < w) {
                    drawRoundRect(
                        Brush.horizontalGradient(listOf(Color.Transparent, Color.White.copy(alpha = 0.45f), Color.Transparent), startX = x, endX = x + size.width * 0.25f),
                        size = Size(w, size.height),
                        cornerRadius = CornerRadius(size.height / 2),
                    )
                }
            },
    )
}

/** Angka yang menghitung naik secara animasi. */
@Composable
fun CountUpText(value: Int, style: TextStyle, color: Color = KQ.Text, prefix: String = "", suffix: String = "", durationMs: Int = 900) {
    val animated by animateIntAsState(value, tween(durationMs, easing = FastOutSlowInEasing), label = "count")
    Text("$prefix$animated$suffix", style = style, color = color)
}

/** Cincin level dengan progres melingkar. */
@Composable
fun LevelRing(level: Int, progress: Float, modifier: Modifier = Modifier, size: Dp = 64.dp, color: Color = KQ.Neon) {
    val animated by animateFloatAsState(progress, tween(1000, easing = FastOutSlowInEasing), label = "ring")
    Box(modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val stroke = 6.dp.toPx()
            drawArc(KQ.SurfaceHigh, 0f, 360f, false, style = Stroke(stroke), topLeft = Offset(stroke / 2, stroke / 2), size = Size(this.size.width - stroke, this.size.height - stroke))
            drawArc(
                Brush.sweepGradient(listOf(KQ.Cyan, color, KQ.Cyan)),
                -90f, 360f * animated, false,
                style = Stroke(stroke, cap = StrokeCap.Round),
                topLeft = Offset(stroke / 2, stroke / 2),
                size = Size(this.size.width - stroke, this.size.height - stroke),
            )
        }
        Text("$level", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black), color = KQ.Text)
    }
}

/** Api streak yang berkedip. Abu-abu kalau streak 0. */
@Composable
fun StreakFlame(active: Boolean, modifier: Modifier = Modifier, size: Dp = 28.dp) {
    val t = rememberInfiniteTransition(label = "flame")
    val flicker by t.animateFloat(0.88f, 1.08f, infiniteRepeatable(tween(420), RepeatMode.Reverse), label = "flicker")
    Canvas(modifier.size(size).graphicsLayer { if (active) { scaleY = flicker; scaleX = 2f - flicker } }) {
        val w = this.size.width; val h = this.size.height
        fun flame(scale: Float, color: Color) {
            val p = Path().apply {
                moveTo(w / 2, h * (1 - 0.95f * scale))
                cubicTo(w * (0.5f + 0.45f * scale), h * (1 - 0.55f * scale), w * (0.5f + 0.4f * scale), h, w / 2, h)
                cubicTo(w * (0.5f - 0.4f * scale), h, w * (0.5f - 0.45f * scale), h * (1 - 0.5f * scale), w / 2, h * (1 - 0.95f * scale))
                close()
            }
            drawPath(p, color)
        }
        if (active) {
            flame(1f, KQ.Flame)
            flame(0.6f, KQ.Gold)
            flame(0.3f, Color(0xFFFFF4C2))
        } else {
            flame(1f, KQ.TextDim.copy(alpha = 0.5f))
        }
    }
}

/** Latar belakang "hujan biner" ala terminal. */
@Composable
fun BinaryRain(modifier: Modifier = Modifier, color: Color = KQ.Neon, columns: Int = 14) {
    val measurer = rememberTextMeasurer()
    val seeds = remember { List(columns) { Random.nextFloat() to (0.4f + Random.nextFloat() * 0.8f) } }
    val time = remember { mutableLongStateOf(0L) }
    LaunchedEffect(Unit) { while (true) withFrameMillis { time.longValue = it } }
    val style = remember { TextStyle(fontFamily = Mono, fontSize = 12.sp) }
    // Measure "0"/"1" once and draw the layouts directly. drawText(measurer, text, offset) limits the
    // text to the space left in the canvas, which goes negative near the bottom edge and crashes.
    val zero = remember(measurer) { measurer.measure("0", style) }
    val one = remember(measurer) { measurer.measure("1", style) }
    Canvas(modifier) {
        val t = time.longValue / 1000f
        val colW = size.width / columns
        val rowH = 14.dp.toPx()
        if (size.width <= 0f || size.height <= 0f) return@Canvas
        val rows = (size.height / rowH).toInt()
        seeds.forEachIndexed { c, (offset, speed) ->
            val head = ((t * speed * 6f + offset * rows) % (rows + 6))
            for (r in 0 until rows) {
                val dist = head - r
                if (dist < 0 || dist > 6) continue
                val alpha = (1f - dist / 6f) * 0.35f
                val bit = if (((r * 31 + c * 17 + (t * 2).toInt()) % 3) == 0) one else zero
                drawText(bit, color = color, topLeft = Offset(c * colW + colW / 3, r * rowH), alpha = alpha)
            }
        }
    }
}

private data class Particle(val x: Float, val y: Float, val vx: Float, val vy: Float, val color: Color, val size: Float, val spin: Float)

/** Ledakan confetti. Ganti [trigger] untuk meledakkan lagi. */
@Composable
fun Confetti(trigger: Any?, modifier: Modifier = Modifier, count: Int = 120) {
    val palette = listOf(KQ.Neon, KQ.Cyan, KQ.Gold, KQ.Flame, KQ.Purple, KQ.Danger)
    val particles = remember(trigger) {
        List(count) {
            val angle = Random.nextFloat() * 2 * PI.toFloat()
            val speed = 0.4f + Random.nextFloat() * 0.9f
            Particle(0.5f, 0.35f, cos(angle) * speed * 0.6f, sin(angle) * speed - 0.9f, palette.random(), 6f + Random.nextFloat() * 8f, Random.nextFloat() * 720f)
        }
    }
    val progress = remember(trigger) { Animatable(0f) }
    LaunchedEffect(trigger) {
        if (trigger != null) progress.animateTo(1f, tween(2400, easing = LinearEasing))
    }
    if (trigger == null || progress.value >= 1f) return
    Canvas(modifier.fillMaxSize()) {
        val t = progress.value * 2.4f
        particles.forEach { p ->
            val x = (p.x + p.vx * t) * size.width
            val y = (p.y + p.vy * t * 0.5f + 0.9f * t * t * 0.5f) * size.height
            val alpha = (1f - progress.value).coerceIn(0f, 1f)
            rotate(p.spin * t, Offset(x, y)) {
                drawRect(p.color.copy(alpha = alpha), topLeft = Offset(x, y), size = Size(p.size, p.size * 0.5f))
            }
        }
    }
}

/** Modifier untuk animasi goyang saat jawaban salah. */
@Composable
fun rememberShake(): Animatable<Float, *> = remember { Animatable(0f) }

suspend fun Animatable<Float, *>.shake() {
    for (v in listOf(18f, -16f, 12f, -8f, 4f, 0f)) animateTo(v, spring(stiffness = Spring.StiffnessHigh))
}

/** Denyut halus untuk node yang aktif. */
@Composable
fun rememberPulse(min: Float = 0.94f, max: Float = 1.06f, durationMs: Int = 900): Float {
    val t = rememberInfiniteTransition(label = "pulse")
    val v by t.animateFloat(min, max, infiniteRepeatable(tween(durationMs, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "pulseValue")
    return v
}
