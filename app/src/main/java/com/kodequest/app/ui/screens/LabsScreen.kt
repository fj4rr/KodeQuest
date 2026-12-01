package com.kodequest.app.ui.screens

import com.kodequest.app.data.tr
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import com.kodequest.app.data.VisualKind
import com.kodequest.app.data.content.Sources
import com.kodequest.app.ui.AppController
import com.kodequest.app.ui.components.SectionLabel
import com.kodequest.app.ui.theme.KQ
import com.kodequest.app.ui.theme.Mono
import com.kodequest.app.ui.viz.VisualHost

@Composable
fun LabsScreen(controller: AppController, onOpen: (VisualKind) -> Unit) {
    val p by controller.progress.collectAsState()
    LazyColumn(contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Text(tr("Lab Visual", "Visual Labs"), style = MaterialTheme.typography.headlineMedium.copy(fontFamily = Mono), color = KQ.Neon)
            Text(tr("Eksperimen interaktif untuk konsep yang sulit dibayangkan. Buka lab baru untuk +10 XP.", "Interactive experiments for concepts that are hard to picture. Open a new lab for +10 XP."), style = MaterialTheme.typography.bodyMedium, color = KQ.TextDim)
        }
        items(VisualKind.entries) { kind ->
            val opened = kind.name in p.labsOpened
            Row(
                Modifier
                    .fillMaxWidth()
                    .height(96.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(KQ.Surface)
                    .border(1.dp, if (opened) KQ.Neon.copy(alpha = 0.3f) else KQ.Outline, RoundedCornerShape(18.dp))
                    .clickable { onOpen(kind) }
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(labEmoji(kind), style = MaterialTheme.typography.headlineLarge)
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text(kind.title, style = MaterialTheme.typography.titleMedium, color = KQ.Text, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
                    Text(kind.subtitle, style = MaterialTheme.typography.bodySmall, color = KQ.TextDim, maxLines = 2, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
                }
                Text(if (opened) "✓" else "+10", color = if (opened) KQ.Neon else KQ.Gold, style = MaterialTheme.typography.labelLarge.copy(fontFamily = Mono))
            }
        }
    }
}

@Composable
fun LabScreen(controller: AppController, kind: VisualKind, onBack: () -> Unit) {
    LaunchedEffect(kind) { controller.openLab(kind) }
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().background(KQ.Surface).padding(4.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, tr("Kembali", "Back"), tint = KQ.Text) }
            Text("${labEmoji(kind)}  ${kind.title}", style = MaterialTheme.typography.titleMedium, color = KQ.Text)
        }
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
            Text(kind.subtitle, style = MaterialTheme.typography.bodyMedium, color = KQ.TextDim)
            Spacer(Modifier.height(12.dp))
            VisualHost(kind, compact = false, controller = controller)
        }
    }
}

@Composable
fun AboutScreen() {
    val uri = LocalUriHandler.current
    LazyColumn(contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            Text(tr("Tentang KodeQuest", "About KodeQuest"), style = MaterialTheme.typography.headlineMedium.copy(fontFamily = Mono), color = KQ.Neon)
            Spacer(Modifier.height(6.dp))
            Text(
                tr("Aplikasi belajar C, Python, Rust, dan Assembly/Reverse Engineering dengan gamifikasi. Materi ditulis ulang dalam Bahasa Indonesia berdasarkan sumber terbuka di bawah ini. Konten materi dirilis di bawah CC BY-SA 4.0 dan kode aplikasi di bawah lisensi MIT.", "A gamified app for learning C, Python, Rust, and Assembly/Reverse Engineering. Lessons are rewritten from the open sources below. Lesson content is CC BY-SA 4.0 and the app code is MIT."),
                style = MaterialTheme.typography.bodyMedium,
                color = KQ.Text,
            )
        }
        item { SectionLabel(tr("Sumber terbuka", "Open sources"), modifier = Modifier.padding(top = 12.dp)) }
        items(Sources.all) { s ->
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(KQ.Surface)
                    .clickable { runCatching { uri.openUri(s.url) } }
                    .padding(14.dp),
            ) {
                Text(s.title, style = MaterialTheme.typography.titleSmall, color = KQ.Text)
                Text(s.license, style = MaterialTheme.typography.labelMedium, color = KQ.Gold)
                Text(s.url, style = MaterialTheme.typography.bodySmall.copy(fontFamily = Mono), color = KQ.Cyan)
            }
        }
        item {
            SectionLabel("Video", modifier = Modifier.padding(top = 12.dp))
            Text(
                tr("Video diputar lewat embed resmi YouTube dan tetap menjadi milik kreatornya masing-masing (freeCodeCamp.org, Fireship, CS50, dan lainnya).", "Videos play through YouTube's official embed and belong to their creators (freeCodeCamp.org, Fireship, CS50, and others)."),
                style = MaterialTheme.typography.bodySmall,
                color = KQ.TextDim,
            )
        }
        item {
            SectionLabel(tr("Etika keamanan", "Security ethics"), modifier = Modifier.padding(top = 12.dp))
            Text(
                tr("Materi red team disediakan untuk pendidikan dan pengujian yang sah. Selalu minta izin tertulis sebelum menguji sistem orang lain, dan gunakan lab legal seperti picoCTF, TryHackMe, HackTheBox, OverTheWire, dan pwn.college.", "Red team content is for learning and legit testing only. Always get written permission before testing someone else's system, and use legal labs like picoCTF, TryHackMe, HackTheBox, OverTheWire, and pwn.college."),
                style = MaterialTheme.typography.bodySmall,
                color = KQ.TextDim,
            )
        }
    }
}
