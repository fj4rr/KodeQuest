package com.kodequest.app.ui.screens

import com.kodequest.app.data.tr
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.kodequest.app.data.content.Catalog
import com.kodequest.app.game.Badges
import com.kodequest.app.game.Levels
import com.kodequest.app.game.Streaks
import com.kodequest.app.ui.AppController
import com.kodequest.app.ui.components.CountUpText
import com.kodequest.app.ui.components.LevelRing
import com.kodequest.app.ui.components.SectionLabel
import com.kodequest.app.ui.components.StreakFlame
import com.kodequest.app.ui.components.XpBar
import com.kodequest.app.ui.components.rememberPulse
import com.kodequest.app.ui.theme.KQ
import com.kodequest.app.ui.theme.Mono
import com.kodequest.app.ui.theme.trackColor
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun ProfileScreen(controller: AppController) {
    val p by controller.progress.collectAsState()
    val today = controller.todayEpochDay()
    val level = Levels.levelFor(p.xp)
    var confirmReset by remember { mutableStateOf(false) }
    val badgePulse = rememberPulse(0.96f, 1.04f, 1400)

    LazyVerticalGrid(
        columns = GridCells.Fixed(3),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(20.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(span = { GridItemSpan(3) }) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                LevelRing(level, Levels.progressInLevel(p.xp), size = 88.dp, color = KQ.Gold)
                Spacer(Modifier.width(16.dp))
                Column {
                    Text(Levels.rank(level), style = MaterialTheme.typography.headlineSmall, color = KQ.Text)
                    CountUpText(p.xp, MaterialTheme.typography.titleMedium.copy(fontFamily = Mono), KQ.Gold, suffix = " XP total")
                    Text(tr("${p.completed.size}/${Catalog.totalLessons} pelajaran · ${p.correctAnswers} jawaban benar", "${p.completed.size}/${Catalog.totalLessons} lessons · ${p.correctAnswers} correct answers"), style = MaterialTheme.typography.bodySmall, color = KQ.TextDim)
                }
            }
        }
        item(span = { GridItemSpan(3) }) {
            Row(Modifier.height(androidx.compose.foundation.layout.IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Stat("Streak", Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        StreakFlame(Streaks.displayStreak(p, today) > 0)
                        Text(" ${Streaks.displayStreak(p, today)}", style = MaterialTheme.typography.titleLarge, color = KQ.Flame)
                    }
                }
                Stat(tr("Rekor", "Best"), Modifier.weight(1f)) { Text(tr("${p.longestStreak} hari", if (p.longestStreak == 1) "1 day" else "${p.longestStreak} days"), style = MaterialTheme.typography.titleLarge, color = KQ.Text, maxLines = 1, softWrap = false) }
                Stat(tr("Sempurna", "Perfect"), Modifier.weight(1f)) { Text("${p.perfectRuns}×", style = MaterialTheme.typography.titleLarge, color = KQ.Neon) }
            }
        }
        item(span = { GridItemSpan(3) }) { WeekChart(p.dailyXp, today, p.dailyGoal) }
        item(span = { GridItemSpan(3) }) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SectionLabel(tr("Progres per jalur", "Progress per track"))
                controller.tracks.forEach { t ->
                    val done = t.lessons.count { it.id in p.completed }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(t.title, modifier = Modifier.width(130.dp), style = MaterialTheme.typography.bodySmall, color = KQ.Text, maxLines = 1)
                        XpBar(done.toFloat() / t.lessons.size, Modifier.weight(1f), color = trackColor(t.id), height = 8.dp)
                        Text(" $done/${t.lessons.size}", style = MaterialTheme.typography.labelSmall.copy(fontFamily = Mono), color = KQ.TextDim)
                    }
                }
            }
        }
        item(span = { GridItemSpan(3) }) { SectionLabel("Badge · ${p.badges.size}/${Badges.all.size}") }
        items(Badges.all, key = { it.id }) { b ->
            val unlocked = b.id in p.badges
            Column(
                Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(if (unlocked) KQ.Gold.copy(alpha = 0.12f) else KQ.Surface)
                    .border(1.dp, if (unlocked) KQ.Gold.copy(alpha = 0.6f) else KQ.Outline, RoundedCornerShape(18.dp))
                    .padding(10.dp)
                    .alpha(if (unlocked) 1f else 0.45f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text(if (unlocked) b.icon else "🔒", style = MaterialTheme.typography.headlineMedium, modifier = if (unlocked) Modifier.scale(badgePulse) else Modifier)
                Text(b.title, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = KQ.Text, textAlign = TextAlign.Center, maxLines = 2, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
                Text(b.description, style = MaterialTheme.typography.labelSmall, color = KQ.TextDim, textAlign = TextAlign.Center, maxLines = 3, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
            }
        }
        item(span = { GridItemSpan(3) }) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SectionLabel("🌐 Bahasa / Language")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    com.kodequest.app.data.Lang.entries.forEach { l ->
                        val sel = com.kodequest.app.data.I18n.lang == l
                        Text(
                            "${l.flag}  ${l.label}",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (sel) KQ.Bg else KQ.Text,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (sel) KQ.Neon else KQ.Surface)
                                .clickable { controller.setLanguage(l) }
                                .padding(vertical = 12.dp),
                        )
                    }
                }
                Spacer(Modifier.height(4.dp))
                SectionLabel(tr("Target harian", "Daily goal"))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(30 to tr("Santai", "Chill"), 50 to "Normal", 100 to tr("Serius", "Serious"), 200 to "Hardcore").forEach { (goal, label) ->
                        val sel = p.dailyGoal == goal
                        Column(
                            Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (sel) KQ.Neon else KQ.Surface)
                                .clickable { controller.setDailyGoal(goal) }
                                .padding(vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(label, style = MaterialTheme.typography.labelMedium, color = if (sel) KQ.Bg else KQ.Text)
                            Text("$goal XP", style = MaterialTheme.typography.labelSmall, color = if (sel) KQ.Bg else KQ.TextDim)
                        }
                    }
                }
                TextButton(onClick = { confirmReset = true }) { Text(tr("Reset progres", "Reset progress"), color = KQ.Danger) }
            }
        }
    }

    if (confirmReset) {
        AlertDialog(
            onDismissRequest = { confirmReset = false },
            title = { Text(tr("Reset semua progres?", "Reset all progress?")) },
            text = { Text(tr("XP, streak, badge, dan pelajaran yang selesai akan dihapus. Tidak bisa dibatalkan.", "XP, streaks, badges, and finished lessons will be wiped. No undo.")) },
            confirmButton = { TextButton(onClick = { controller.resetProgress(); confirmReset = false }) { Text("Reset", color = KQ.Danger) } },
            dismissButton = { TextButton(onClick = { confirmReset = false }) { Text(tr("Batal", "Cancel")) } },
        )
    }
}

@Composable
private fun Stat(label: String, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Column(modifier.fillMaxHeight().clip(RoundedCornerShape(16.dp)).background(KQ.Surface).padding(12.dp)) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = KQ.TextDim)
        content()
    }
}

@Composable
private fun WeekChart(dailyXp: Map<Long, Int>, today: Long, goal: Int) {
    val days = (6 downTo 0).map { today - it }
    val max = maxOf(goal, days.maxOf { dailyXp[it] ?: 0 }, 1)
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(KQ.Surface).padding(16.dp)) {
        SectionLabel(tr("XP 7 hari terakhir", "XP, last 7 days"))
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth().height(110.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Bottom) {
            days.forEach { d ->
                val xp = dailyXp[d] ?: 0
                val frac by androidx.compose.animation.core.animateFloatAsState(xp.toFloat() / max, androidx.compose.animation.core.tween(800), label = "bar$d")
                Column(Modifier.weight(1f).fillMaxHeight(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Bottom) {
                    if (xp > 0) Text("$xp", style = MaterialTheme.typography.labelSmall, color = KQ.TextDim)
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .fillMaxHeight(frac.coerceAtLeast(0.03f) * 0.75f)
                            .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                            .background(if (xp >= goal) KQ.Neon else if (xp > 0) KQ.Cyan.copy(alpha = 0.7f) else KQ.SurfaceHigh),
                    )
                    Text(
                        LocalDate.ofEpochDay(d).dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.forLanguageTag(com.kodequest.app.data.I18n.lang.code)).take(3),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (d == today) KQ.Neon else KQ.TextDim,
                    )
                }
            }
        }
    }
}
