package com.kodequest.app.ui.screens

import com.kodequest.app.data.tr
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.kodequest.app.data.Block
import com.kodequest.app.data.CalloutKind
import com.kodequest.app.data.CyberNote
import com.kodequest.app.data.Lesson
import com.kodequest.app.data.SourceRef
import com.kodequest.app.data.Video
import com.kodequest.app.data.VisualKind
import com.kodequest.app.data.content.Catalog
import com.kodequest.app.platform.YouTubePlayer
import com.kodequest.app.platform.rememberOpenYouTube
import com.kodequest.app.ui.AppController
import com.kodequest.app.ui.components.CodeBlock
import com.kodequest.app.ui.components.RichText
import com.kodequest.app.ui.components.SectionLabel
import com.kodequest.app.ui.theme.KQ
import com.kodequest.app.ui.theme.trackColor
import com.kodequest.app.ui.theme.trackGradient
import com.kodequest.app.ui.viz.VisualHost

@Composable
fun LessonScreen(
    controller: AppController,
    lessonId: String,
    onBack: () -> Unit,
    onStartChallenge: () -> Unit,
    onOpenLab: (VisualKind) -> Unit,
) {
    val (track, lesson) = Catalog.lesson(lessonId) ?: return
    val p by controller.progress.collectAsState()
    val color = trackColor(track.id)
    val tabs = buildList {
        add(tr("📖 Materi", "📖 Read"))
        if (lesson.videos.isNotEmpty()) add("🎬 Video")
        if (lesson.cyber != null) add("🛡️ Cyber")
    }
    var tab by rememberSaveable(lessonId) { mutableIntStateOf(0) }

    Column(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxWidth().background(trackGradient(track.id)).padding(start = 4.dp, end = 16.dp, top = 4.dp, bottom = 14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, tr("Kembali", "Back"), tint = Color.White) }
                Text(track.title, style = MaterialTheme.typography.labelLarge, color = Color.White.copy(alpha = 0.85f))
                Spacer(Modifier.weight(1f))
                p.completed[lessonId]?.let { stars ->
                    Text("★".repeat(stars) + "☆".repeat(3 - stars), color = Color.White, style = MaterialTheme.typography.titleMedium)
                }
            }
            Column(Modifier.padding(start = 12.dp)) {
                Text(lesson.title, style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Black), color = Color.White)
                Text("${lesson.summary} · ${lesson.minutes} " + tr("menit", "min"), style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.85f))
            }
        }
        if (tabs.size > 1) {
            TabRow(
                selectedTabIndex = tab,
                containerColor = KQ.Surface,
                contentColor = color,
                indicator = { positions ->
                    TabRowDefaults.SecondaryIndicator(Modifier.tabIndicatorOffset(positions[tab]), color = color, height = 3.dp)
                },
            ) {
                tabs.forEachIndexed { i, title ->
                    Tab(selected = tab == i, onClick = { tab = i }, text = { Text(title, color = if (tab == i) KQ.Text else KQ.TextDim) })
                }
            }
        }
        Box(Modifier.weight(1f)) {
            AnimatedContent(targetState = tabs[tab], transitionSpec = { fadeIn() togetherWith fadeOut() }, label = "tab") { name ->
                when {
                    name.startsWith("📖") -> ReadingTab(lesson, onOpenLab, controller)
                    name.startsWith("🎬") -> VideoTab(lesson.videos, controller)
                    else -> CyberTab(lesson.cyber!!, lesson.id, controller)
                }
            }
        }
        Box(Modifier.fillMaxWidth().background(KQ.Surface).padding(16.dp)) {
            Button(
                onClick = onStartChallenge,
                modifier = Modifier.fillMaxWidth().height(54.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = color, contentColor = Color.Black),
            ) {
                val bank = lesson.challenges.size
                val n = minOf(bank, com.kodequest.app.game.QuizDeck.SESSION_SIZE)
                Text(
                    if (bank > n) tr("Mulai Tantangan · $n soal acak dari $bank", "Start Challenge · $n random of $bank")
                    else tr("Mulai Tantangan · $n soal", "Start Challenge · $n questions"),
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

@Composable
private fun ReadingTab(lesson: Lesson, onOpenLab: (VisualKind) -> Unit, controller: AppController) {
    LazyColumn(contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        items(lesson.blocks) { block -> BlockView(block, onOpenLab, controller) }
        item { SourcesFooter(lesson.sources) }
    }
}

@Composable
fun BlockView(block: Block, onOpenLab: (VisualKind) -> Unit, controller: AppController) {
    when (block) {
        is Block.Heading -> Text(block.text, style = MaterialTheme.typography.titleLarge, color = KQ.Text, modifier = Modifier.padding(top = 8.dp))
        is Block.Paragraph -> RichText(block.text)
        is Block.Code -> CodeBlock(block.code, block.lang, caption = block.caption)
        is Block.Bullets -> Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            block.items.forEach { item ->
                Row {
                    Box(Modifier.padding(top = 10.dp, end = 10.dp).size(6.dp).clip(CircleShape).background(KQ.Neon))
                    RichText(item, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
        is Block.Callout -> {
            val (emoji, label, c) = when (block.kind) {
                CalloutKind.TIP -> Triple("💡", tr("Tips", "Tip"), KQ.Neon)
                CalloutKind.WARNING -> Triple("⚠️", tr("Awas", "Careful"), KQ.Danger)
                CalloutKind.INFO -> Triple("🧠", "Info", KQ.Cyan)
                CalloutKind.FUN -> Triple("🎉", "Fun fact", KQ.Purple)
            }
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(c.copy(alpha = 0.1f))
                    .border(1.dp, c.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                    .padding(14.dp),
            ) {
                Text(emoji, style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.width(10.dp))
                Column {
                    Text(label, style = MaterialTheme.typography.labelLarge, color = c)
                    RichText(block.text, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
        is Block.Visual -> Column(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(KQ.Surface)
                .border(1.dp, KQ.Outline, RoundedCornerShape(18.dp))
                .padding(12.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("${labEmoji(block.kind)}  ${block.kind.title}", style = MaterialTheme.typography.titleSmall, color = KQ.Text, modifier = Modifier.weight(1f))
                TextButton(onClick = { onOpenLab(block.kind) }) { Text(tr("Layar penuh", "Fullscreen")) }
            }
            VisualHost(block.kind, compact = true, controller = controller)
        }
    }
}

@Composable
private fun SourcesFooter(sources: List<SourceRef>) {
    if (sources.isEmpty()) return
    val uri = LocalUriHandler.current
    Column(
        Modifier
            .fillMaxWidth()
            .padding(top = 12.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(KQ.Surface)
            .padding(14.dp),
    ) {
        SectionLabel(tr("Sumber & lisensi", "Sources & licenses"))
        Spacer(Modifier.height(6.dp))
        Text(
            tr("Materi ini adalah adaptasi berbahasa Indonesia dari sumber terbuka berikut:", "This lesson is adapted from the following open sources:"),
            style = MaterialTheme.typography.bodySmall,
            color = KQ.TextDim,
        )
        sources.forEach { s ->
            Text(
                "↗ ${s.title} · ${s.license}",
                style = MaterialTheme.typography.bodySmall,
                color = KQ.Cyan,
                modifier = Modifier.padding(top = 6.dp).clickable { runCatching { uri.openUri(s.url) } },
            )
        }
    }
}

@Composable
private fun VideoTab(videos: List<Video>, controller: AppController) {
    val openYouTube = rememberOpenYouTube()
    LazyColumn(contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
        items(videos, key = { it.youtubeId }) { v ->
            var playing by remember { mutableStateOf(false) }
            var failed by remember { mutableStateOf(false) }
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(KQ.Surface),
            ) {
                Box(Modifier.fillMaxWidth().aspectRatio(16f / 9f)) {
                    if (failed) {
                        Column(
                            Modifier.fillMaxSize().background(Color(0xFF14101C)).padding(16.dp),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(
                                tr("Video ini tidak bisa diputar di dalam aplikasi.", "This video can't play inside the app."),
                                style = MaterialTheme.typography.bodyMedium,
                                color = KQ.Text,
                            )
                            Spacer(Modifier.height(12.dp))
                            Button(
                                onClick = { openYouTube(v.youtubeId) },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF0033), contentColor = Color.White),
                            ) {
                                Icon(Icons.Filled.PlayArrow, null, modifier = Modifier.size(20.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(tr("Buka di YouTube", "Open in YouTube"))
                            }
                        }
                    } else if (playing) {
                        YouTubePlayer(v.youtubeId, Modifier.fillMaxSize(), onFailed = { failed = true })
                    } else {
                        Box(
                            Modifier
                                .fillMaxSize()
                                .background(Brush.linearGradient(listOf(Color(0xFF3A0B0B), Color(0xFF1B2433))))
                                .clickable {
                                    playing = true
                                    controller.watchVideo(v.youtubeId)
                                },
                            contentAlignment = Alignment.Center,
                        ) {
                            Box(Modifier.size(68.dp).clip(RoundedCornerShape(18.dp)).background(Color(0xFFFF0033)), contentAlignment = Alignment.Center) {
                                Icon(Icons.Filled.PlayArrow, "Putar", tint = Color.White, modifier = Modifier.size(40.dp))
                            }
                        }
                    }
                }
                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(v.title, style = MaterialTheme.typography.titleSmall, color = KQ.Text)
                        Text(v.channel, style = MaterialTheme.typography.bodySmall, color = KQ.TextDim)
                    }
                    IconButton(onClick = { openYouTube(v.youtubeId) }) {
                        Icon(Icons.AutoMirrored.Filled.OpenInNew, tr("Buka di YouTube", "Open in YouTube"), tint = KQ.TextDim)
                    }
                }
            }
        }
        item {
            Text(
                tr("Ketuk ⛶ di pojok kanan bawah pemutar untuk layar penuh (Back untuk keluar). Video disematkan dari YouTube dan tetap milik kreatornya. Jika pemutar tidak berjalan, ketuk ikon ↗ untuk membuka di aplikasi YouTube.", "Tap ⛶ in the bottom-right corner of the player for fullscreen (Back to exit). Videos are embedded from YouTube and belong to their creators. If the player doesn't work, tap ↗ to open it in the YouTube app."),
                style = MaterialTheme.typography.bodySmall,
                color = KQ.TextDim,
            )
        }
    }
}

@Composable
private fun CyberTab(note: CyberNote, lessonId: String, controller: AppController) {
    LaunchedEffect(lessonId) { controller.markCyberRead(lessonId) }
    var red by rememberSaveable { mutableStateOf(false) }
    val accent = if (red) KQ.Red else KQ.Blue
    LazyColumn(contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Text(
                tr("Bonus: bagaimana materi ini dipakai di dunia keamanan siber.", "Bonus: how this stuff gets used in cybersecurity."),
                style = MaterialTheme.typography.bodyMedium,
                color = KQ.TextDim,
            )
        }
        item {
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(50)).background(KQ.Surface).padding(4.dp),
            ) {
                listOf(false to "🛡️ Blue Team", true to "⚔️ Red Team").forEach { (isRed, label) ->
                    val selected = red == isRed
                    val c = if (isRed) KQ.Red else KQ.Blue
                    Box(
                        Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(50))
                            .background(if (selected) c else Color.Transparent)
                            .clickable { red = isRed }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(label, fontWeight = FontWeight.Bold, color = if (selected) Color.White else KQ.TextDim)
                    }
                }
            }
        }
        item {
            Text(
                if (red) tr("Ofensif: memahami cara penyerang berpikir untuk menguji sistem secara legal.", "Offense: think like an attacker to test systems legally.") else tr("Defensif: mendeteksi, mencegah, dan merespons serangan.", "Defense: detect, prevent, and respond to attacks."),
                style = MaterialTheme.typography.labelLarge,
                color = accent,
            )
        }
        items(if (red) note.red else note.blue) { text ->
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(accent.copy(alpha = 0.08f))
                    .border(1.dp, accent.copy(alpha = 0.3f), RoundedCornerShape(14.dp))
                    .padding(14.dp),
            ) {
                Box(Modifier.padding(top = 8.dp, end = 10.dp).size(8.dp).clip(CircleShape).background(accent))
                RichText(text, style = MaterialTheme.typography.bodyMedium)
            }
        }
        note.lab?.let { lab ->
            item {
                Text("🧪 $lab", style = MaterialTheme.typography.bodyMedium, color = KQ.Neon)
            }
        }
        if (red) {
            item {
                Text(
                    tr("⚖️ Etika: praktikkan teknik ofensif hanya pada sistem milikmu, lab/CTF resmi, atau dengan izin tertulis. Akses tanpa izin melanggar hukum (di Indonesia diatur UU ITE).", "⚖️ Ethics: only practice offensive techniques on your own systems, legit labs/CTFs, or with written permission. Unauthorized access is illegal pretty much everywhere."),
                    style = MaterialTheme.typography.bodySmall,
                    color = KQ.Gold,
                    modifier = Modifier.clip(RoundedCornerShape(12.dp)).background(KQ.Gold.copy(alpha = 0.08f)).padding(12.dp),
                )
            }
        }
    }
}
