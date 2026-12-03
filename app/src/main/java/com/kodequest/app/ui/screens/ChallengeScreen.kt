package com.kodequest.app.ui.screens

import com.kodequest.app.data.tr
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.kodequest.app.data.Challenge
import com.kodequest.app.data.content.Catalog
import com.kodequest.app.game.Levels
import com.kodequest.app.game.SessionResult
import com.kodequest.app.game.XpRules
import com.kodequest.app.ui.AppController
import com.kodequest.app.ui.components.CodeBlock
import com.kodequest.app.ui.components.Confetti
import com.kodequest.app.ui.components.CountUpText
import com.kodequest.app.ui.components.RichText
import com.kodequest.app.ui.components.SectionLabel
import com.kodequest.app.ui.components.XpBar
import com.kodequest.app.ui.components.rememberPulse
import com.kodequest.app.ui.components.rememberShake
import com.kodequest.app.ui.components.shake
import com.kodequest.app.ui.theme.CodeStyle
import com.kodequest.app.ui.theme.KQ
import com.kodequest.app.ui.theme.Mono
import com.kodequest.app.ui.theme.trackColor
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/** Jawaban sementara yang sedang disusun user untuk satu tantangan. */
internal data class Draft(
    val choice: Int? = null,
    val text: String = "",
    val arranged: List<String> = emptyList(),
)

fun normalizeAnswer(s: String): String = s.lowercase().filterNot { it.isWhitespace() }.trimEnd('.')

internal fun isCorrect(c: Challenge, d: Draft): Boolean = when (c) {
    is Challenge.MultipleChoice -> d.choice == c.correct
    is Challenge.TrueFalse -> d.choice == (if (c.answer) 0 else 1)
    is Challenge.FillBlank -> d.choice == c.correct
    is Challenge.TypeAnswer -> c.accepted.any { normalizeAnswer(it) == normalizeAnswer(d.text) }
    is Challenge.Arrange -> d.arranged == c.lines
}

internal fun isReady(c: Challenge, d: Draft): Boolean = when (c) {
    is Challenge.TypeAnswer -> d.text.isNotBlank()
    is Challenge.Arrange -> d.arranged.size == c.lines.size
    else -> d.choice != null
}

internal fun correctAnswerText(c: Challenge): String = when (c) {
    is Challenge.MultipleChoice -> c.options[c.correct]
    is Challenge.TrueFalse -> if (c.answer) tr("Benar", "True") else tr("Salah", "False")
    is Challenge.FillBlank -> c.options[c.correct]
    is Challenge.TypeAnswer -> c.accepted.first()
    is Challenge.Arrange -> c.lines.joinToString("\n")
}

@Composable
fun ChallengeScreen(controller: AppController, lessonId: String, onExit: () -> Unit, onNextLesson: (String) -> Unit) {
    val (track, lesson) = Catalog.lesson(lessonId) ?: return
    val color = trackColor(track.id)
    var attempt by remember { mutableIntStateOf(0) }
    val items = remember(lessonId, attempt) { com.kodequest.app.game.QuizDeck.build(lesson.challenges) }
    val scope = rememberCoroutineScope()

    var index by remember { mutableIntStateOf(0) }
    var draft by remember { mutableStateOf(Draft()) }
    var checked by remember { mutableStateOf(false) }
    var lastCorrect by remember { mutableStateOf(false) }
    var correctCount by remember { mutableIntStateOf(0) }
    var combo by remember { mutableIntStateOf(0) }
    var rawXp by remember { mutableIntStateOf(0) }
    var lastGain by remember { mutableIntStateOf(0) }
    var result by remember { mutableStateOf<SessionResult?>(null) }
    val shake = rememberShake()
    val audio = com.kodequest.app.ui.LocalGameAudio.current

    result?.let { r ->
        val nextLesson = track.lessons.getOrNull(track.lessons.indexOf(lesson) + 1)
        ResultView(
            r, color,
            onRetry = {
                index = 0; draft = Draft(); checked = false; correctCount = 0; combo = 0; rawXp = 0; result = null; attempt += 1
            },
            onExit = onExit,
            onNext = if (r.passed && nextLesson != null) ({ onNextLesson(nextLesson.id) }) else null,
        )
        return
    }

    val current = items[index]

    Column(Modifier.fillMaxSize()) {
        // Header: tutup, progres, combo
        Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onExit) { Icon(Icons.Filled.Close, tr("Keluar", "Exit"), tint = KQ.TextDim) }
            XpBar((index + if (checked) 1 else 0).toFloat() / items.size, Modifier.weight(1f), color = color, height = 14.dp)
            Spacer(Modifier.width(12.dp))
            val comboScale by animateFloatAsState(if (combo >= 2) 1.15f else 1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy), label = "combo")
            Text(
                if (combo >= 2) "🔥x$combo" else "⚡${rawXp}",
                modifier = Modifier.scale(comboScale).padding(end = 8.dp),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black, fontFamily = Mono),
                color = if (combo >= 2) KQ.Flame else KQ.Gold,
            )
        }

        AnimatedContent(
            targetState = index,
            transitionSpec = { (slideInHorizontally { it } + fadeIn()) togetherWith (slideOutHorizontally { -it } + fadeOut()) },
            label = "q",
            modifier = Modifier.weight(1f),
        ) { i ->
            val c = items[i]
            Column(
                Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .offset { IntOffset(shake.value.roundToInt(), 0) }
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                SectionLabel(
                    when (c) {
                        is Challenge.TypeAnswer -> tr("Praktik · tebak output", "Practice · guess the output")
                        is Challenge.FillBlank -> tr("Praktik · lengkapi kode", "Practice · fill in the code")
                        is Challenge.Arrange -> tr("Praktik · susun kode", "Practice · arrange the code")
                        is Challenge.TrueFalse -> tr("Kuis · benar atau salah", "Quiz · true or false")
                        is Challenge.MultipleChoice -> if (c.isPractice) tr("Praktik · baca kode", "Practice · read the code") else tr("Kuis · pilihan ganda", "Quiz · multiple choice")
                    },
                    color = color,
                )
                RichText(c.prompt, style = MaterialTheme.typography.titleLarge)
                ChallengeInput(c, if (i == index) draft else Draft(), enabled = !checked, color = color, langHint = track.id.name.lowercase()) { draft = it }
            }
        }

        // Panel bawah: periksa / umpan balik
        val feedbackColor = if (lastCorrect) KQ.Neon else KQ.Danger
        Column(
            Modifier
                .fillMaxWidth()
                .background(if (checked) feedbackColor.copy(alpha = 0.12f) else KQ.Surface)
                .padding(16.dp),
        ) {
            AnimatedVisibility(checked, enter = slideInVertically { it } + fadeIn(), exit = slideOutVertically { it } + fadeOut()) {
                Column(Modifier.padding(bottom = 12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(if (lastCorrect) tr("✅ Mantap!", "✅ Nice!") else tr("❌ Belum tepat", "❌ Not quite"), style = MaterialTheme.typography.titleLarge, color = feedbackColor)
                        Spacer(Modifier.weight(1f))
                        if (lastCorrect) Text("+$lastGain XP", style = MaterialTheme.typography.titleMedium.copy(fontFamily = Mono), color = KQ.Gold)
                    }
                    if (!lastCorrect) {
                        Text(tr("Jawaban benar:", "Correct answer:"), style = MaterialTheme.typography.labelMedium, color = KQ.TextDim, modifier = Modifier.padding(top = 6.dp))
                        Text(correctAnswerText(current), style = CodeStyle.copy(color = KQ.Neon))
                    }
                    RichText(current.explanation, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 6.dp))
                }
            }
            Button(
                onClick = {
                    if (!checked) {
                        val ok = isCorrect(current, draft)
                        lastCorrect = ok
                        checked = true
                        audio.play(if (ok) com.kodequest.app.audio.Sfx.CORRECT else com.kodequest.app.audio.Sfx.WRONG)
                        if (ok) {
                            combo += 1
                            correctCount += 1
                            lastGain = XpRules.CORRECT + XpRules.comboBonus(combo)
                            rawXp += lastGain
                        } else {
                            combo = 0
                            lastGain = 0
                            scope.launch { shake.shake() }
                        }
                    } else if (index < items.lastIndex) {
                        index += 1
                        draft = Draft()
                        checked = false
                    } else {
                        scope.launch {
                            result = controller.finishLesson(lessonId, correctCount, items.size, rawXp)
                        }
                    }
                },
                enabled = checked || isReady(current, draft),
                modifier = Modifier.fillMaxWidth().height(54.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (checked) feedbackColor else color,
                    contentColor = Color.Black,
                    disabledContainerColor = KQ.SurfaceHigh,
                    disabledContentColor = KQ.TextDim,
                ),
            ) {
                Text(
                    when {
                        !checked -> tr("Periksa", "Check")
                        index < items.lastIndex -> tr("Lanjut", "Next")
                        else -> tr("Lihat hasil", "See results")
                    },
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun ChallengeInput(c: Challenge, draft: Draft, enabled: Boolean, color: Color, langHint: String, onChange: (Draft) -> Unit) {
    val lang = when (langHint) { "python" -> "python"; "rust" -> "rust"; "asm" -> "asm"; else -> "c" }
    when (c) {
        is Challenge.MultipleChoice -> {
            c.code?.let { CodeBlock(it, lang) }
            c.options.forEachIndexed { i, opt -> OptionCard(opt, draft.choice == i, enabled, color) { onChange(draft.copy(choice = i)) } }
        }
        is Challenge.TrueFalse -> Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            listOf(tr("✔ Benar", "✔ True"), tr("✘ Salah", "✘ False")).forEachIndexed { i, label ->
                Box(Modifier.weight(1f)) { OptionCard(label, draft.choice == i, enabled, color, center = true) { onChange(draft.copy(choice = i)) } }
            }
        }
        is Challenge.TypeAnswer -> {
            CodeBlock(c.code, if (c.code.startsWith("desimal") || c.code.startsWith("decimal") || c.code.startsWith("cmp (")) "text" else lang)
            OutlinedTextField(
                value = draft.text,
                onValueChange = { onChange(draft.copy(text = it)) },
                enabled = enabled,
                singleLine = true,
                label = { Text(tr("Output / jawaban", "Output / answer")) },
                textStyle = CodeStyle,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done, autoCorrectEnabled = false),
                keyboardActions = KeyboardActions(),
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = color, focusedLabelColor = color, cursorColor = color),
            )
        }
        is Challenge.FillBlank -> {
            val chosen = draft.choice?.let { c.options[it] }
            CodeBlock(c.code.replace("___", if (chosen != null) "⟦$chosen⟧" else "⟦ ? ⟧"), lang)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                c.options.forEachIndexed { i, opt -> Chip(opt, draft.choice == i, enabled, color) { onChange(draft.copy(choice = i)) } }
            }
        }
        is Challenge.Arrange -> {
            val shuffled = remember(c) {
                var s = c.lines.shuffled()
                if (s == c.lines) s = c.lines.reversed()
                s
            }
            Text(tr("Ketuk baris sesuai urutan. Ketuk lagi untuk mengembalikan.", "Tap the lines in order. Tap again to put one back."), style = MaterialTheme.typography.bodySmall, color = KQ.TextDim)
            Column(
                Modifier
                    .fillMaxWidth()
                    .heightIn(min = 120.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(KQ.CodeBg)
                    .border(1.dp, color.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                draft.arranged.forEachIndexed { n, line ->
                    CodeLine("${n + 1}", line, enabled) { onChange(draft.copy(arranged = draft.arranged - line)) }
                }
            }
            SectionLabel(tr("Potongan kode", "Code pieces"))
            shuffled.filter { it !in draft.arranged }.forEach { line ->
                CodeLine("+", line, enabled) { onChange(draft.copy(arranged = draft.arranged + line)) }
            }
        }
    }
}

@Composable
private fun OptionCard(text: String, selected: Boolean, enabled: Boolean, color: Color, center: Boolean = false, onClick: () -> Unit) {
    val border = if (selected) color else KQ.Outline
    Box(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(if (selected) color.copy(alpha = 0.15f) else KQ.Surface)
            .border(2.dp, border, RoundedCornerShape(16.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(16.dp),
        contentAlignment = if (center) Alignment.Center else Alignment.CenterStart,
    ) {
        RichText(text, style = MaterialTheme.typography.bodyLarge.copy(fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal))
    }
}

@Composable
private fun Chip(text: String, selected: Boolean, enabled: Boolean, color: Color, onClick: () -> Unit) {
    Text(
        text,
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) color else KQ.SurfaceHigh)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        style = CodeStyle.copy(color = if (selected) Color.Black else KQ.Text, fontWeight = FontWeight.Bold),
    )
}

@Composable
private fun CodeLine(prefix: String, line: String, enabled: Boolean, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(KQ.SurfaceHigh)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
    ) {
        Text(prefix, style = CodeStyle.copy(color = KQ.TextDim), modifier = Modifier.width(22.dp))
        Text(line, style = CodeStyle)
    }
}

@Composable
private fun ResultView(r: SessionResult, color: Color, onRetry: () -> Unit, onExit: () -> Unit, onNext: (() -> Unit)?) {
    var starsShown by remember { mutableIntStateOf(0) }
    val audio = com.kodequest.app.ui.LocalGameAudio.current
    LaunchedEffect(r) {
        audio.play(
            when {
                r.levelAfter > r.levelBefore -> com.kodequest.app.audio.Sfx.LEVEL_UP
                r.passed -> com.kodequest.app.audio.Sfx.VICTORY
                else -> com.kodequest.app.audio.Sfx.DEFEAT
            },
        )
        for (s in 1..r.stars) { kotlinx.coroutines.delay(350); starsShown = s }
    }
    val pulse = rememberPulse(0.97f, 1.03f, 1200)
    Box(Modifier.fillMaxSize()) {
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Spacer(Modifier.height(24.dp))
            Text(
                if (r.passed) (if (r.correct == r.total) tr("SEMPURNA!", "PERFECT!") else tr("MISI SELESAI!", "QUEST COMPLETE!")) else tr("HAMPIR!", "SO CLOSE!"),
                style = MaterialTheme.typography.headlineLarge.copy(fontFamily = Mono),
                color = if (r.passed) KQ.Neon else KQ.Flame,
                modifier = Modifier.scale(pulse),
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                for (s in 1..3) {
                    AnimatedVisibility(visible = true) {
                        val on = s <= starsShown
                        val scale by animateFloatAsState(if (on) 1f else 0.7f, spring(dampingRatio = 0.35f, stiffness = 300f), label = "star$s")
                        Text("★", style = MaterialTheme.typography.displayMedium, color = if (on) KQ.Gold else KQ.SurfaceHigh, modifier = Modifier.scale(scale))
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatTile("XP", Modifier.weight(1f)) { CountUpText(r.earnedXp, MaterialTheme.typography.headlineSmall.copy(fontFamily = Mono), KQ.Gold, prefix = "+", durationMs = 1400) }
                StatTile(tr("Koin", "Coins"), Modifier.weight(1f)) { CountUpText(r.coinsEarned, MaterialTheme.typography.headlineSmall.copy(fontFamily = Mono), KQ.Gold, prefix = "🪙", durationMs = 1400) }
                StatTile(tr("Akurasi", "Accuracy"), Modifier.weight(1f)) {
                    CountUpText(if (r.total == 0) 0 else r.correct * 100 / r.total, MaterialTheme.typography.headlineSmall.copy(fontFamily = Mono), KQ.Neon, suffix = "%", durationMs = 1400)
                }
            }
            if (!r.passed) {
                Text(tr("Butuh minimal ${(XpRules.PASS_RATIO * 100).toInt()}% benar untuk membuka pelajaran berikutnya. Baca ulang materinya lalu coba lagi!", "You need at least ${(XpRules.PASS_RATIO * 100).toInt()}% right to unlock the next lesson. Reread the lesson and try again!"), textAlign = TextAlign.Center, color = KQ.TextDim)
            }
            if (r.levelAfter > r.levelBefore) {
                AnimatedVisibility(true, enter = scaleIn(spring(dampingRatio = 0.4f)) + fadeIn(tween(400))) {
                    Column(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(KQ.Purple.copy(alpha = 0.15f)).border(1.dp, KQ.Purple, RoundedCornerShape(20.dp)).padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text("⬆️ LEVEL UP!", style = MaterialTheme.typography.titleLarge, color = KQ.Purple)
                        Text("Level ${r.levelAfter} · ${Levels.rank(r.levelAfter)}", color = KQ.Text)
                    }
                }
            }
            r.newBadges.forEach { b ->
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(KQ.Gold.copy(alpha = 0.12f)).padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(b.icon, style = MaterialTheme.typography.headlineMedium)
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(tr("Badge baru: ", "New badge: ") + b.title, style = MaterialTheme.typography.titleSmall, color = KQ.Gold)
                        Text(b.description, style = MaterialTheme.typography.bodySmall, color = KQ.TextDim)
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            if (onNext != null) {
                Button(onClick = onNext, modifier = Modifier.fillMaxWidth().height(54.dp), shape = RoundedCornerShape(16.dp), colors = ButtonDefaults.buttonColors(containerColor = color, contentColor = Color.Black)) {
                    Text(tr("Pelajaran berikutnya →", "Next lesson →"), fontWeight = FontWeight.Bold)
                }
            }
            OutlinedButton(onClick = onRetry, modifier = Modifier.fillMaxWidth().height(50.dp), shape = RoundedCornerShape(16.dp)) { Text(tr("Ulangi tantangan", "Retry challenge")) }
            OutlinedButton(onClick = onExit, modifier = Modifier.fillMaxWidth().height(50.dp), shape = RoundedCornerShape(16.dp)) { Text(tr("Kembali ke materi", "Back to lesson")) }
        }
        Confetti(trigger = if (r.passed) r else null)
    }
}

@Composable
private fun StatTile(label: String, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Column(
        modifier.clip(RoundedCornerShape(16.dp)).background(KQ.Surface).padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = KQ.TextDim)
        Spacer(Modifier.height(4.dp))
        content()
    }
}

