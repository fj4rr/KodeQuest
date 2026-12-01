package com.kodequest.app.ui.pixel

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas as GCanvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp

/** Palet Sweetie 16 (GrafxKid) + kayu & kulit. */
object Pal {
    val map: Map<Char, Color> = mapOf(
        'k' to Color(0xFF1A1C2C), 'd' to Color(0xFF5D275D), 'r' to Color(0xFFB13E53), 'o' to Color(0xFFEF7D57),
        'y' to Color(0xFFFFCD75), 'g' to Color(0xFFA7F070), 'G' to Color(0xFF38B764), 't' to Color(0xFF257179),
        'n' to Color(0xFF29366F), 'b' to Color(0xFF3B5DC9), 'c' to Color(0xFF41A6F6), 'C' to Color(0xFF73EFF7),
        'w' to Color(0xFFF4F4F4), 's' to Color(0xFF94B0C2), 'S' to Color(0xFF566C86), 'z' to Color(0xFF333C57),
        'B' to Color(0xFF8B5A2B), 'h' to Color(0xFFC28A4A), 'm' to Color(0xFF5A3416), 'f' to Color(0xFFF2C29B),
        'F' to Color(0xFFC68B65), 'p' to Color(0xFF9B5DE5),
    )
    fun c(ch: Char): Color = map.getValue(ch)
}

/** Sprite berbasis teks. Slot '1'..'4' diisi lewat [recolor]. */
class Sprite(val rows: List<String>) {
    val width: Int = rows.first().length
    val height: Int = rows.size

    init {
        require(rows.all { it.length == width }) { "Semua baris sprite harus selebar $width" }
    }

    fun recolor(vararg slots: Pair<Char, Char>): Sprite {
        val m = slots.toMap()
        return Sprite(rows.map { r -> r.map { m[it] ?: it }.joinToString("") })
    }

    fun flipped(): Sprite = Sprite(rows.map { it.reversed() })

    /** Dirender sekali ke ImageBitmap lalu di-cache. */
    val bitmap: ImageBitmap by lazy {
        val img = ImageBitmap(width, height)
        val canvas = GCanvas(img)
        val paint = Paint()
        rows.forEachIndexed { y, row ->
            row.forEachIndexed { x, ch ->
                val color = Pal.map[ch] ?: return@forEachIndexed
                paint.color = color
                canvas.drawRect(x.toFloat(), y.toFloat(), x + 1f, y + 1f, paint)
            }
        }
        img
    }
}

fun sprite(vararg rows: String) = Sprite(rows.toList())
fun template(vararg rows: String) = Sprite(rows.toList())

/** Gambar sprite dengan skala piksel tajam (nearest neighbour). */
fun DrawScope.drawSprite(s: Sprite, topLeft: Offset, pixel: Float, alpha: Float = 1f) {
    drawImage(
        s.bitmap,
        srcOffset = IntOffset.Zero,
        srcSize = IntSize(s.width, s.height),
        dstOffset = IntOffset(topLeft.x.toInt(), topLeft.y.toInt()),
        dstSize = IntSize((s.width * pixel).toInt(), (s.height * pixel).toInt()),
        alpha = alpha,
        filterQuality = FilterQuality.None,
    )
}

/** Gambar sprite dengan titik jangkar di tengah-bawah (cocok untuk bangunan & karakter). */
fun DrawScope.drawSpriteAnchored(s: Sprite, bottomCenter: Offset, pixel: Float, alpha: Float = 1f, squash: Float = 1f) {
    val w = s.width * pixel
    val h = s.height * pixel
    if (squash == 1f) {
        drawSprite(s, Offset(bottomCenter.x - w / 2, bottomCenter.y - h), pixel, alpha)
    } else {
        scale(1f / squash, squash, pivot = bottomCenter) {
            drawSprite(s, Offset(bottomCenter.x - w / 2, bottomCenter.y - h), pixel, alpha)
        }
    }
}

/** Sprite sebagai composable biasa (misalnya ikon atau potret). */
@Composable
fun PixelImage(s: Sprite, modifier: Modifier = Modifier, pixel: Dp = 4.dp) {
    val sprite = remember(s) { s }
    Canvas(modifier.size(pixel * sprite.width, pixel * sprite.height)) {
        drawSprite(sprite, Offset.Zero, size.width / sprite.width)
    }
}

/** Kotak dialog/panel bergaya pixel: bingkai tebal berundak. */
fun DrawScope.pixelFrame(fill: Color, border: Color, px: Float) {
    val w = size.width; val h = size.height
    drawRect(border, Offset(px, 0f), Size(w - 2 * px, h))
    drawRect(border, Offset(0f, px), Size(w, h - 2 * px))
    drawRect(fill, Offset(2 * px, px), Size(w - 4 * px, h - 2 * px))
    drawRect(fill, Offset(px, 2 * px), Size(w - 2 * px, h - 4 * px))
}
