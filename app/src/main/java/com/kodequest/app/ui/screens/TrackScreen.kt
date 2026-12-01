package com.kodequest.app.ui.screens

import com.kodequest.app.data.tr
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.kodequest.app.data.Lesson
import com.kodequest.app.data.TrackId
import com.kodequest.app.data.content.Catalog
import com.kodequest.app.ui.AppController
import com.kodequest.app.ui.components.RichText
import com.kodequest.app.ui.components.SectionLabel
import com.kodequest.app.ui.components.XpBar
import com.kodequest.app.ui.components.rememberPulse
import com.kodequest.app.ui.theme.KQ
import com.kodequest.app.ui.theme.Mono
import com.kodequest.app.ui.theme.trackColor
import com.kodequest.app.ui.theme.trackGradient
import kotlin.math.sin

private enum class NodeState { DONE, CURRENT, LOCKED }

@Composable
fun TrackScreen(controller: AppController, trackId: TrackId, onBack: () -> Unit, onOpenLesson: (String) -> Unit) {
    val track = Catalog.track(trackId)
    val p by controller.progress.collectAsState()
    val completed = p.completed.keys
    val color = trackColor(trackId)

    LazyColumn(contentPadding = PaddingValues(bottom = 40.dp)) {
        item {
            Column(
                Modifier
                    .fillMaxWidth()
                    .background(trackGradient(trackId))
                    .padding(start = 8.dp, end = 20.dp, top = 8.dp, bottom = 20.dp),
            ) {
                IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, tr("Kembali", "Back"), tint = Color.White) }
                Column(Modifier.padding(start = 12.dp)) {
                    Text(track.title, style = MaterialTheme.typography.headlineMedium, color = Color.White)
                    Text(track.tagline, style = MaterialTheme.typography.titleSmall, color = Color.White.copy(alpha = 0.85f))
                    Spacer(Modifier.height(10.dp))
                    RichText(track.description, style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.9f))
                    Spacer(Modifier.height(14.dp))
                    val done = track.lessons.count { it.id in completed }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        XpBar(done.toFloat() / track.lessons.size, Modifier.weight(1f), color = Color.White, height = 8.dp)
                        Spacer(Modifier.width(10.dp))
                        Text(tr("$done/${track.lessons.size} selesai", "$done/${track.lessons.size} done"), style = MaterialTheme.typography.labelLarge, color = Color.White)
                    }
                }
            }
        }
        track.modules.forEach { module ->
            item {
                SectionLabel(module.title, color = color, modifier = Modifier.padding(start = 24.dp, top = 24.dp, bottom = 4.dp))
            }
            module.lessons.forEach { lesson ->
                val i = track.lessons.indexOf(lesson)
                val state = when {
                    lesson.id in completed -> NodeState.DONE
                    Catalog.isUnlocked(track, lesson.id, completed) -> NodeState.CURRENT
                    else -> NodeState.LOCKED
                }
                item(key = lesson.id) {
                    PathNode(
                        lesson = lesson,
                        index = i,
                        state = state,
                        stars = p.completed[lesson.id] ?: 0,
                        color = color,
                        isLast = i == track.lessons.lastIndex,
                        onClick = { if (state != NodeState.LOCKED) onOpenLesson(lesson.id) },
                    )
                }
            }
        }
        item {
            Column(Modifier.padding(24.dp)) {
                SectionLabel(tr("Sumber terbuka jalur ini", "Open sources for this track"))
                track.sources.forEach {
                    Text("• ${it.title} (${it.license})", style = MaterialTheme.typography.bodySmall, color = KQ.TextDim, modifier = Modifier.padding(top = 4.dp))
                }
            }
        }
    }
}

@Composable
private fun PathNode(lesson: Lesson, index: Int, state: NodeState, stars: Int, color: Color, isLast: Boolean, onClick: () -> Unit) {
    val xOffset = (sin(index * 0.9) * 70).dp
    val nextOffset = (sin((index + 1) * 0.9) * 70).dp
    val pulse = if (state == NodeState.CURRENT) rememberPulse() else 1f
    Box(Modifier.fillMaxWidth().height(150.dp)) {
        if (!isLast) {
            Canvas(Modifier.fillMaxWidth().height(150.dp)) {
                val cx = size.width / 2
                val start = Offset(cx + xOffset.toPx(), 40.dp.toPx())
                val end = Offset(cx + nextOffset.toPx(), 150.dp.toPx() + 40.dp.toPx())
                drawLine(
                    if (state == NodeState.DONE) color.copy(alpha = 0.7f) else KQ.Outline,
                    start, end, strokeWidth = 6.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 14f)),
                )
            }
        }
        Column(
            Modifier.align(Alignment.TopCenter).offset(x = xOffset),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            val bg = when (state) {
                NodeState.DONE -> KQ.Gold
                NodeState.CURRENT -> color
                NodeState.LOCKED -> KQ.SurfaceHigh
            }
            Box(
                Modifier
                    .scale(pulse)
                    .size(80.dp)
                    .clip(CircleShape)
                    .background(bg.copy(alpha = 0.25f))
                    .padding(6.dp)
                    .clip(CircleShape)
                    .background(bg)
                    .border(3.dp, Color.White.copy(alpha = if (state == NodeState.LOCKED) 0.05f else 0.35f), CircleShape)
                    .clickable(enabled = state != NodeState.LOCKED, onClick = onClick),
                contentAlignment = Alignment.Center,
            ) {
                when (state) {
                    NodeState.DONE -> Icon(Icons.Filled.Check, null, tint = Color.Black, modifier = Modifier.size(34.dp))
                    NodeState.CURRENT -> Icon(Icons.Filled.PlayArrow, null, tint = Color.Black, modifier = Modifier.size(38.dp))
                    NodeState.LOCKED -> Icon(Icons.Filled.Lock, null, tint = KQ.TextDim, modifier = Modifier.size(28.dp))
                }
            }
            Spacer(Modifier.height(4.dp))
            if (state == NodeState.DONE) {
                Text("★".repeat(stars) + "☆".repeat(3 - stars), color = KQ.Gold, style = MaterialTheme.typography.labelMedium)
            }
            Text(
                lesson.title,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = if (state == NodeState.LOCKED) KQ.TextDim else KQ.Text,
                textAlign = TextAlign.Center,
                modifier = Modifier.width(150.dp),
            )
            Text("${lesson.minutes} " + tr("mnt", "min"), style = MaterialTheme.typography.labelSmall.copy(fontFamily = Mono), color = KQ.TextDim)
        }
    }
}

