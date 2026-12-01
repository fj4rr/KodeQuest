package com.kodequest.app.ui.kingdom

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kodequest.app.audio.Sfx
import com.kodequest.app.ui.LocalGameAudio
import com.kodequest.app.ui.pixel.Pal
import com.kodequest.app.ui.pixel.pixelFrame

val PixelFont = FontFamily.Monospace

fun pixelText(size: TextUnit = 14.sp, color: Color = Pal.c('w')) =
    TextStyle(fontFamily = PixelFont, fontWeight = FontWeight.Bold, fontSize = size, color = color, letterSpacing = 0.5.sp)

/** Panel dengan bingkai pixel berundak. */
fun Modifier.pixelPanel(fill: Color = Pal.c('z'), border: Color = Pal.c('k'), px: Dp = 3.dp): Modifier =
    drawBehind { pixelFrame(fill, border, px.toPx()) }.padding(px * 3)

/** Panel bergaya kayu (untuk papan toko dan dialog). */
fun Modifier.woodPanel(): Modifier = drawBehind {
    val p = 3.dp.toPx()
    pixelFrame(Pal.c('m'), Pal.c('k'), p)
    drawRect(Pal.c('B'), androidx.compose.ui.geometry.Offset(3 * p, 3 * p), androidx.compose.ui.geometry.Size(size.width - 6 * p, size.height - 6 * p))
    drawRect(Pal.c('h').copy(alpha = 0.25f), androidx.compose.ui.geometry.Offset(3 * p, 3 * p), androidx.compose.ui.geometry.Size(size.width - 6 * p, p))
}.padding(14.dp)

/** Tombol pixel yang "turun" saat ditekan dan berbunyi klik. */
@Composable
fun PixelButton(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = Pal.c('G'),
    textColor: Color = Pal.c('k'),
    enabled: Boolean = true,
    sfx: Sfx? = Sfx.CLICK,
    onClick: () -> Unit,
) {
    val audio = LocalGameAudio.current
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val px = 3.dp
    val drop = if (pressed && enabled) px else 0.dp
    Box(
        modifier
            .alpha(if (enabled) 1f else 0.45f)
            .clickable(interactionSource = source, indication = null, enabled = enabled) {
                sfx?.let(audio::play)
                onClick()
            }
            .drawBehind {
                val p = px.toPx()
                // bayangan bawah
                if (!pressed || !enabled) pixelFrame(Pal.c('k'), Pal.c('k'), p)
            }
            .offset(y = drop)
            .drawBehind {
                val p = px.toPx()
                val h = size.height - p
                drawRect(Pal.c('k'), androidx.compose.ui.geometry.Offset(p, 0f), androidx.compose.ui.geometry.Size(size.width - 2 * p, h))
                drawRect(Pal.c('k'), androidx.compose.ui.geometry.Offset(0f, p), androidx.compose.ui.geometry.Size(size.width, h - 2 * p))
                drawRect(color, androidx.compose.ui.geometry.Offset(p, p), androidx.compose.ui.geometry.Size(size.width - 2 * p, h - 2 * p))
                drawRect(Color.White.copy(alpha = 0.3f), androidx.compose.ui.geometry.Offset(p, p), androidx.compose.ui.geometry.Size(size.width - 2 * p, p))
            }
            .padding(horizontal = 14.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, style = pixelText(13.sp, textColor))
    }
}
