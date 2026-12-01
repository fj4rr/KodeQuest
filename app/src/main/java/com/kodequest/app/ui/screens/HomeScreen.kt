package com.kodequest.app.ui.screens

import com.kodequest.app.data.tr
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.kodequest.app.data.TrackId
import com.kodequest.app.data.VisualKind
import com.kodequest.app.data.content.Catalog
import com.kodequest.app.game.KingdomRules
import com.kodequest.app.game.Levels
import com.kodequest.app.ui.kingdom.enemySprite
import com.kodequest.app.ui.kingdom.pixelPanel
import com.kodequest.app.ui.kingdom.pixelText
import com.kodequest.app.ui.pixel.Pal
import com.kodequest.app.ui.pixel.PixelImage
import com.kodequest.app.ui.pixel.Sprites
import androidx.compose.ui.unit.sp
import com.kodequest.app.game.Streaks
import com.kodequest.app.ui.AppController
import com.kodequest.app.ui.components.QuestHeader
import com.kodequest.app.ui.components.CountUpText
import com.kodequest.app.ui.components.LevelRing
import com.kodequest.app.ui.components.SectionLabel
import com.kodequest.app.ui.components.StreakFlame
import com.kodequest.app.ui.components.XpBar
import com.kodequest.app.ui.theme.KQ
import com.kodequest.app.ui.theme.Mono
import com.kodequest.app.ui.theme.trackColor
import com.kodequest.app.ui.theme.trackGradient

@Composable
fun HomeScreen(
    controller: AppController,
    onOpenTrack: (TrackId) -> Unit,
    onOpenLesson: (String) -> Unit,
    onOpenLab: (VisualKind) -> Unit,
    onOpenKingdom: () -> Unit = {},
) {
    val p by controller.progress.collectAsState()
    val today = controller.todayEpochDay()
    val level = Levels.levelFor(p.xp)
    val streak = Streaks.displayStreak(p, today)
    val todayXp = p.dailyXp[today] ?: 0
    val completedIds = p.completed.keys

    // Pelajaran berikutnya: jalur dengan aktivitas terakhir yang belum tamat, default C.
    val continueTarget = remember(completedIds) {
        controller.tracks.asSequence()
            .sortedByDescending { t -> t.lessons.count { it.id in completedIds } }
            .mapNotNull { t -> Catalog.nextLesson(t, completedIds)?.let { t to it } }
            .firstOrNull()
    }

    val appear = remember { List(controller.tracks.size) { MutableTransitionState(false).apply { targetState = true } } }

    LazyColumn(contentPadding = PaddingValues(bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
        item {
            Column(Modifier.fillMaxWidth()) {
                // Scene banner: the illustration gets its own strip so nothing overlaps the stats below.
                Box(Modifier.fillMaxWidth().height(150.dp)) {
                    QuestHeader(Modifier.matchParentSize())
                    Row(Modifier.padding(start = 20.dp, end = 20.dp, top = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                        PixelImage(Sprites.EMBLEM, pixel = 2.5.dp)
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text("KodeQuest", style = pixelText(24.sp, Pal.c('y')), maxLines = 1)
                            Text("C · Python · Rust · ASM", style = pixelText(10.sp, Pal.c('s')), maxLines = 1)
                        }
                    }
                }
                Column(Modifier.padding(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 4.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        LevelRing(level, Levels.progressInLevel(p.xp), size = 72.dp)
                        Spacer(Modifier.width(16.dp))
                        Column(Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(Levels.rank(level), style = MaterialTheme.typography.titleLarge, color = KQ.Text, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Row(
                                    Modifier.clip(RoundedCornerShape(50)).background(KQ.Surface).padding(horizontal = 10.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    StreakFlame(active = streak > 0, size = 18.dp)
                                    Spacer(Modifier.width(4.dp))
                                    CountUpText(streak, MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black), color = if (streak > 0) KQ.Flame else KQ.TextDim)
                                }
                            }
                            Row(verticalAlignment = Alignment.Bottom) {
                                CountUpText(p.xp, MaterialTheme.typography.titleMedium.copy(fontFamily = Mono), color = KQ.Gold, suffix = " XP")
                                Text("  / ${Levels.xpForLevel(level + 1)} " + tr("ke", "to") + " Lv ${level + 1}", style = MaterialTheme.typography.bodySmall, color = KQ.TextDim, maxLines = 1)
                            }
                            Spacer(Modifier.height(8.dp))
                            XpBar(Levels.progressInLevel(p.xp))
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    DailyGoal(todayXp, p.dailyGoal)
                }
            }
        }

        continueTarget?.let { (track, lesson) ->
            item {
                Column(Modifier.padding(horizontal = 20.dp)) {
                    SectionLabel(tr("Lanjutkan misi", "Continue quest"))
                    Spacer(Modifier.height(8.dp))
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(trackGradient(track.id))
                            .clickable { onOpenLesson(lesson.id) }
                            .padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(track.title, style = MaterialTheme.typography.labelLarge, color = Color.White.copy(alpha = 0.85f))
                            Text(lesson.title, style = MaterialTheme.typography.titleLarge, color = Color.White)
                            Text(tr("${lesson.minutes} menit · ${lesson.challenges.size} tantangan", "${lesson.minutes} min · ${lesson.challenges.size} challenges"), style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.8f))
                        }
                        Box(Modifier.size(52.dp).clip(CircleShape).background(Color.White), contentAlignment = Alignment.Center) {
                            Icon(Icons.Filled.PlayArrow, contentDescription = tr("Mulai", "Start"), tint = Color.Black, modifier = Modifier.size(30.dp))
                        }
                    }
                }
            }
        }

        item {
            val tier = KingdomRules.tierFor(p.xp)
            val event = p.kingdom.activeEvent?.let { KingdomRules.eventType(it) }
            Row(
                Modifier
                    .padding(horizontal = 20.dp)
                    .fillMaxWidth()
                    .clickable(onClick = onOpenKingdom)
                    .pixelPanel(if (event != null) Pal.c('r') else Pal.c('n')),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                PixelImage(if (event != null) enemySprite(event) else if (p.kingdom.level("castle") > 0) Sprites.CASTLE else Sprites.HUT, pixel = 3.dp)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text("${tier.emoji} ${p.kingdom.displayName.uppercase()}", style = pixelText(14.sp, Pal.c('y')))
                    Text(
                        if (event != null) "${event.name} " + tr("Ketuk untuk bertahan!", "Tap to defend!") else tr("${tier.name} · ${KingdomRules.population(p.kingdom)} warga · ${KingdomRules.incomePerHour(p.kingdom)} koin/jam", "${tier.name} · ${KingdomRules.population(p.kingdom)} people · ${KingdomRules.incomePerHour(p.kingdom)} coins/h"),
                        style = pixelText(11.sp),
                    )
                }
                PixelImage(Sprites.COIN, pixel = 3.dp)
                Text(" ${p.coins}", style = pixelText(14.sp, Pal.c('y')))
            }
        }

        item { SectionLabel(tr("Jalur belajar", "Learning tracks"), modifier = Modifier.padding(horizontal = 20.dp)) }
        itemsIndexed(controller.tracks, key = { _, t -> t.id.name }) { index, track ->
            // State lives outside the lazy item, so scrolling away and back doesn't replay the entrance.
            val state = appear[index]
            AnimatedVisibility(
                visibleState = state,
                enter = fadeIn(tween(400, delayMillis = index * 90)) + slideInVertically(tween(400, delayMillis = index * 90)) { it / 3 },
            ) {
                val done = track.lessons.count { it.id in completedIds }
                TrackCard(
                    title = track.title,
                    tagline = track.tagline,
                    icon = track.icon,
                    color = trackColor(track.id),
                    gradient = trackGradient(track.id),
                    done = done,
                    total = track.lessons.size,
                    onClick = { onOpenTrack(track.id) },
                )
            }
        }

        item {
            Column {
                SectionLabel(tr("Lab visual", "Visual labs"), modifier = Modifier.padding(horizontal = 20.dp))
                Spacer(Modifier.height(8.dp))
                LazyRow(contentPadding = PaddingValues(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(VisualKind.entries) { kind ->
                        Column(
                            Modifier
                                .width(180.dp)
                                .height(150.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(KQ.Surface)
                                .border(1.dp, KQ.Outline, RoundedCornerShape(18.dp))
                                .clickable { onOpenLab(kind) }
                                .padding(14.dp),
                        ) {
                            Text(labEmoji(kind), style = MaterialTheme.typography.headlineMedium)
                            Spacer(Modifier.height(6.dp))
                            Text(kind.title, style = MaterialTheme.typography.titleSmall, color = KQ.Text, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            Text(kind.subtitle, style = MaterialTheme.typography.bodySmall, color = KQ.TextDim, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }
    }
}

fun labEmoji(kind: VisualKind) = when (kind) {
    VisualKind.POINTER -> "🧷"
    VisualKind.PY_REFERENCES -> "🐍"
    VisualKind.RUST_OWNERSHIP -> "🦀"
    VisualKind.X86_CPU -> "🖥️"
    VisualKind.BINARY -> "🔢"
    VisualKind.STACK_OVERFLOW -> "💥"
}

@Composable
private fun DailyGoal(todayXp: Int, goal: Int) {
    val reached = todayXp >= goal
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(KQ.Surface.copy(alpha = 0.85f))
            .padding(14.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(if (reached) tr("🎯 Target harian tercapai!", "🎯 Daily goal reached!") else tr("🎯 Target harian", "🎯 Daily goal"), style = MaterialTheme.typography.titleSmall, color = if (reached) KQ.Neon else KQ.Text, modifier = Modifier.weight(1f))
            Text("$todayXp / $goal XP", style = MaterialTheme.typography.labelLarge.copy(fontFamily = Mono), color = KQ.Gold)
        }
        Spacer(Modifier.height(8.dp))
        XpBar(todayXp.toFloat() / goal, color = KQ.Gold, height = 8.dp)
    }
}

@Composable
private fun TrackCard(
    title: String,
    tagline: String,
    icon: String,
    color: Color,
    gradient: Brush,
    done: Int,
    total: Int,
    onClick: () -> Unit,
) {
    Row(
        Modifier
            .padding(horizontal = 20.dp)
            .fillMaxWidth()
            .height(108.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(KQ.Surface)
            .border(1.dp, color.copy(alpha = 0.25f), RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(56.dp).clip(RoundedCornerShape(16.dp)).background(gradient), contentAlignment = Alignment.Center) {
            Text(icon, style = MaterialTheme.typography.titleMedium.copy(fontFamily = Mono, fontWeight = FontWeight.Black), color = Color.White)
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = KQ.Text, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(tagline, style = MaterialTheme.typography.bodySmall, color = KQ.TextDim, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                XpBar(if (total == 0) 0f else done.toFloat() / total, modifier = Modifier.weight(1f), color = color, height = 6.dp)
                Spacer(Modifier.width(8.dp))
                Text("$done/$total", style = MaterialTheme.typography.labelMedium.copy(fontFamily = Mono), color = KQ.TextDim)
            }
        }
        Spacer(Modifier.width(8.dp))
        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = KQ.TextDim)
    }
}

