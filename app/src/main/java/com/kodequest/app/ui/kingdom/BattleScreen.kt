package com.kodequest.app.ui.kingdom

import com.kodequest.app.data.tr
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kodequest.app.audio.MusicTrack
import com.kodequest.app.audio.Sfx
import com.kodequest.app.data.Challenge
import com.kodequest.app.game.BattleOutcome
import com.kodequest.app.game.KingdomRules
import com.kodequest.app.ui.AppController
import com.kodequest.app.ui.LocalGameAudio
import com.kodequest.app.ui.components.Confetti
import com.kodequest.app.ui.components.RichText
import com.kodequest.app.ui.pixel.Pal
import com.kodequest.app.ui.pixel.PixelImage
import com.kodequest.app.ui.pixel.Sprites
import com.kodequest.app.ui.pixel.drawSpriteAnchored
import com.kodequest.app.ui.screens.ChallengeInput
import com.kodequest.app.ui.screens.Draft
import com.kodequest.app.ui.screens.correctAnswerText
import com.kodequest.app.ui.screens.isCorrect
import com.kodequest.app.ui.screens.isReady
import com.kodequest.app.ui.theme.CodeStyle
import kotlinx.coroutines.launch
import kotlin.math.sin

@Composable
fun BattleScreen(controller: AppController, onExit: () -> Unit) {
    val p by controller.progress.collectAsState()
    val audio = LocalGameAudio.current
    val scope = rememberCoroutineScope()
    val active = remember { p.kingdom.activeEvent }
    if (active == null) {
        Column(Modifier.fillMaxSize().background(Pal.c('k')).padding(24.dp), verticalArrangement = Arrangement.Center) {
            Text(tr("Tidak ada musuh saat ini. Kerajaanmu aman!", "No enemies right now. Your kingdom is safe!"), style = pixelText(16.sp))
            Spacer(Modifier.height(12.dp))
            PixelButton(tr("KEMBALI", "BACK"), onClick = onExit)
        }
        return
    }
    val type = remember(active) { KingdomRules.eventType(active) }
    val maxHearts = remember { KingdomRules.villageHearts(p.kingdom) }
    val questions = remember(active) { KingdomRules.battleQuestions(p, controller.tracks, active.seed, type.enemyHp + maxHearts + 2) }

    DisposableEffect(Unit) {
        audio.music(MusicTrack.BATTLE)
        onDispose { audio.music(null) }
    }
    LaunchedEffect(Unit) { audio.play(if (type.isDragon) Sfx.ROAR else Sfx.HURT) }

    var enemyHp by remember { mutableIntStateOf(type.enemyHp) }
    var hearts by remember { mutableIntStateOf(maxHearts) }
    var qi by remember { mutableIntStateOf(0) }
    var draft by remember { mutableStateOf(Draft()) }
    var checked by remember { mutableStateOf(false) }
    var lastOk by remember { mutableStateOf(false) }
    var outcome by remember { mutableStateOf<BattleOutcome?>(null) }
    val enemyShake = remember { Animatable(0f) }
    val screenShake = remember { Animatable(0f) }
    val projectile = remember { Animatable(-1f) }
    var fireFrom by remember { mutableStateOf(false) }
    var flash by remember { mutableFloatStateOf(0f) }

    fun finish(won: Boolean) {
        scope.launch {
            audio.play(if (won) Sfx.VICTORY else Sfx.DEFEAT)
            outcome = controller.resolveBattle(won)
        }
    }

    val q: Challenge? = questions.getOrNull(qi)
    val trackOf = remember(questions) {
        questions.associateWith { c -> controller.tracks.firstOrNull { t -> t.lessons.any { c in it.challenges } }?.id?.name?.lowercase() ?: "c" }
    }

    Column(Modifier.fillMaxSize().background(Pal.c('k'))) {
        // --------- arena
        Box(Modifier.fillMaxWidth().height(230.dp).offset { IntOffset(screenShake.value.toInt(), 0) }) {
            Arena(type.id, enemyShake.value, projectile.value, fireFrom, flash, enemyHp <= 0)
            Column(Modifier.align(Alignment.TopStart).padding(10.dp)) {
                Text(type.name.uppercase(), style = pixelText(13.sp, Pal.c('y')))
                Spacer(Modifier.height(4.dp))
                Box(Modifier.fillMaxWidth(0.55f)) { PixelBar(enemyHp.toFloat() / type.enemyHp, Pal.c('r'), segments = type.enemyHp * 2) }
            }
            Row(Modifier.align(Alignment.BottomStart).padding(10.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                repeat(maxHearts) { i -> PixelImage(if (i < hearts) Sprites.HEART else Sprites.HEART_EMPTY, pixel = 3.dp) }
            }
            Text(
                tr("SOAL", "QUESTION") + " ${minOf(qi + 1, questions.size)}/${questions.size}",
                style = pixelText(11.sp),
                modifier = Modifier.align(Alignment.BottomEnd).padding(10.dp),
            )
        }

        // --------- soal / hasil
        val o = outcome
        if (o != null) {
            Box(Modifier.fillMaxSize()) {
                Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(if (o.won) tr("★ KEMENANGAN! ★", "★ VICTORY! ★") else tr("✖ KALAH...", "✖ DEFEAT..."), style = pixelText(24.sp, if (o.won) Pal.c('y') else Pal.c('r')))
                    Text(o.message, style = pixelText(13.sp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        PixelImage(Sprites.COIN, pixel = 4.dp)
                        Text(" ${if (o.coinsDelta >= 0) "+" else ""}${o.coinsDelta} " + tr("koin", "coins"), style = pixelText(16.sp, Pal.c('y')))
                        if (o.xpGained > 0) Text("   +${o.xpGained} XP", style = pixelText(16.sp, Pal.c('g')))
                    }
                    PixelButton(tr("KEMBALI KE KERAJAAN", "BACK TO KINGDOM"), Modifier.fillMaxWidth(), onClick = onExit)
                }
                Confetti(trigger = if (o.won) o else null)
            }
        } else if (q != null) {
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(tr("Jawab benar untuk menyerang! Salah = desa terkena serangan.", "Answer right to attack! Wrong = your village takes a hit."), style = pixelText(11.sp, Pal.c('s')))
                RichText(q.prompt, style = pixelText(15.sp))
                ChallengeInput(q, draft, enabled = !checked, color = Pal.c('y'), langHint = trackOf[q] ?: "c") { draft = it }
                if (checked) {
                    Column(Modifier.fillMaxWidth().pixelPanel(if (lastOk) Pal.c('G') else Pal.c('r'))) {
                        Text(if (lastOk) tr("TEPAT SASARAN!", "DIRECT HIT!") else tr("MELESET!", "MISSED!"), style = pixelText(14.sp, Pal.c('y')))
                        if (!lastOk) Text(tr("Jawaban: ", "Answer: ") + correctAnswerText(q), style = CodeStyle.copy(color = Pal.c('w')))
                        RichText(q.explanation, style = pixelText(11.sp))
                    }
                }
            }
            Box(Modifier.fillMaxWidth().padding(12.dp)) {
                PixelButton(
                    when {
                        !checked -> tr("⚔ SERANG", "⚔ ATTACK")
                        enemyHp <= 0 || hearts <= 0 || qi >= questions.lastIndex -> tr("LIHAT HASIL", "SEE RESULT")
                        else -> tr("LANJUT ▶", "NEXT ▶")
                    },
                    Modifier.fillMaxWidth(),
                    color = if (!checked) Pal.c('y') else Pal.c('g'),
                    enabled = checked || isReady(q, draft),
                    sfx = null,
                ) {
                    if (!checked) {
                        val ok = isCorrect(q, draft)
                        lastOk = ok
                        checked = true
                        scope.launch {
                            if (ok) {
                                audio.play(Sfx.CORRECT)
                                fireFrom = false
                                projectile.snapTo(0f); projectile.animateTo(1f, tween(350, easing = LinearEasing)); projectile.snapTo(-1f)
                                audio.play(Sfx.HIT)
                                enemyHp -= 1
                                flash = 1f
                                for (v in listOf(14f, -12f, 8f, -4f, 0f)) enemyShake.animateTo(v, tween(45))
                                flash = 0f
                            } else {
                                audio.play(Sfx.WRONG)
                                fireFrom = true
                                projectile.snapTo(0f); projectile.animateTo(1f, tween(450, easing = LinearEasing)); projectile.snapTo(-1f)
                                audio.play(Sfx.HURT)
                                hearts -= 1
                                for (v in listOf(18f, -16f, 10f, -6f, 0f)) screenShake.animateTo(v, tween(45))
                            }
                        }
                    } else {
                        when {
                            enemyHp <= 0 -> finish(true)
                            hearts <= 0 || qi >= questions.lastIndex -> finish(false)
                            else -> { qi++; draft = Draft(); checked = false }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Arena(enemyId: String, shake: Float, projectile: Float, fromEnemy: Boolean, flash: Float, defeated: Boolean) {
    var t by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(Unit) { val s = withFrameMillis { it }; while (true) withFrameMillis { t = (it - s) / 1000f } }
    val type = remember(enemyId) { KingdomRules.events.firstOrNull { it.id == enemyId } ?: KingdomRules.bossEvent }
    val sprite = remember(enemyId) { enemySprite(type) }
    Canvas(Modifier.fillMaxSize()) {
        val px = size.width / 120f
        // langit malam merah & tanah
        val bands = listOf('k', 'd', 'd', 'r', 'o')
        val skyH = size.height * 0.7f
        bands.forEachIndexed { i, ch -> drawRect(Pal.c(ch), Offset(0f, skyH / bands.size * i), Size(size.width, skyH / bands.size + 1)) }
        drawRect(Pal.c('G'), Offset(0f, skyH), Size(size.width, size.height - skyH))
        drawRect(Pal.c('z'), Offset(0f, skyH), Size(size.width, px * 2))
        // tembok desa di bawah
        var x = 0f
        while (x < size.width) { drawSpriteAnchored(Sprites.WALL, Offset(x + 4 * px, size.height), px); x += 8 * px }
        // musuh
        val bob = sin(t * 2.5f) * 3f * px
        val center = Offset(size.width / 2 + shake * px * 0.3f, skyH + bob)
        val scale = if (sprite.width > 20) px * 2.4f else px * 3.2f
        if (!defeated) {
            drawSpriteAnchored(sprite, center, scale)
            if (flash > 0f) drawRect(Pal.c('w').copy(alpha = 0.35f))
        } else {
            drawSpriteAnchored(sprite, center + Offset(0f, 20 * px), scale, alpha = 0.35f, squash = 0.5f)
        }
        // proyektil: panah dari desa, atau api dari musuh
        if (projectile >= 0f) {
            val enemyMid = Offset(size.width / 2, skyH - sprite.height * scale / 2)
            val village = Offset(size.width / 2, size.height - 6 * px)
            val (a, b) = if (fromEnemy) enemyMid to village else village to enemyMid
            val pos = a + (b - a) * projectile
            if (fromEnemy) {
                for (i in 0 until 6) {
                    val trail = a + (b - a) * (projectile - i * 0.04f).coerceAtLeast(0f)
                    drawRect(if (i % 2 == 0) Pal.c('o') else Pal.c('y'), trail - Offset(2 * px, 2 * px), Size(4 * px - i * 0.4f * px, 4 * px - i * 0.4f * px))
                }
            } else {
                drawRect(Pal.c('h'), pos - Offset(px * 0.5f, 6 * px), Size(px, 8 * px))
                drawRect(Pal.c('s'), pos - Offset(px, 7 * px), Size(px * 2, 2 * px))
            }
        }
    }
}
