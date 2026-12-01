package com.kodequest.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.kodequest.app.data.TrackId

object KQ {
    val Bg = Color(0xFF0B0F17)
    val Surface = Color(0xFF131A26)
    val SurfaceHigh = Color(0xFF1B2433)
    val Outline = Color(0xFF2A3547)
    val Text = Color(0xFFE6EDF3)
    val TextDim = Color(0xFF8B98A9)

    val Neon = Color(0xFF39E58C)     // hijau terminal
    val Cyan = Color(0xFF3DD6F5)
    val Gold = Color(0xFFFFC53D)
    val Flame = Color(0xFFFF7A2F)
    val Danger = Color(0xFFFF5470)
    val Purple = Color(0xFFB18CFF)

    val Blue = Color(0xFF4C8DFF)     // blue team
    val Red = Color(0xFFFF4D5E)      // red team

    val CodeBg = Color(0xFF0A0E14)
    val CodeKeyword = Color(0xFFFF7AB2)
    val CodeString = Color(0xFFA5E075)
    val CodeComment = Color(0xFF6A7A8C)
    val CodeNumber = Color(0xFFFFB86C)
    val CodeType = Color(0xFF6CD3FF)
}

fun trackColor(id: TrackId): Color = when (id) {
    TrackId.C -> Color(0xFF5C9DFF)
    TrackId.PYTHON -> Color(0xFFFFD43B)
    TrackId.RUST -> Color(0xFFFF7A45)
    TrackId.ASM -> Color(0xFF39E58C)
}

fun trackGradient(id: TrackId): Brush = when (id) {
    TrackId.C -> Brush.linearGradient(listOf(Color(0xFF2B5BD7), Color(0xFF5C9DFF)))
    TrackId.PYTHON -> Brush.linearGradient(listOf(Color(0xFF3776AB), Color(0xFFFFD43B)))
    TrackId.RUST -> Brush.linearGradient(listOf(Color(0xFFB7410E), Color(0xFFFFA45C)))
    TrackId.ASM -> Brush.linearGradient(listOf(Color(0xFF0F5132), Color(0xFF39E58C)))
}

val Mono = FontFamily.Monospace

private val colors = darkColorScheme(
    primary = KQ.Neon,
    onPrimary = Color(0xFF00210F),
    secondary = KQ.Cyan,
    tertiary = KQ.Gold,
    background = KQ.Bg,
    onBackground = KQ.Text,
    surface = KQ.Surface,
    onSurface = KQ.Text,
    surfaceVariant = KQ.SurfaceHigh,
    onSurfaceVariant = KQ.TextDim,
    surfaceContainer = KQ.Surface,
    surfaceContainerHigh = KQ.SurfaceHigh,
    outline = KQ.Outline,
    error = KQ.Danger,
)

private val typography = Typography().let { t ->
    t.copy(
        headlineLarge = t.headlineLarge.copy(fontWeight = FontWeight.Black),
        headlineMedium = t.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
        titleLarge = t.titleLarge.copy(fontWeight = FontWeight.Bold),
        titleMedium = t.titleMedium.copy(fontWeight = FontWeight.SemiBold),
        bodyLarge = t.bodyLarge.copy(lineHeight = 26.sp),
        bodyMedium = t.bodyMedium.copy(lineHeight = 22.sp),
    )
}

val CodeStyle = TextStyle(fontFamily = Mono, fontSize = 13.sp, lineHeight = 20.sp, color = KQ.Text)

@Composable
fun KodeQuestTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = colors, typography = typography, content = content)
}
