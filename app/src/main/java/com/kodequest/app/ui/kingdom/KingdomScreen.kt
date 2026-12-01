package com.kodequest.app.ui.kingdom

import com.kodequest.app.data.tr
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kodequest.app.audio.MusicTrack
import com.kodequest.app.audio.Sfx
import com.kodequest.app.data.Progress
import com.kodequest.app.game.BuildingType
import com.kodequest.app.game.DialogLine
import com.kodequest.app.game.Dialogs
import com.kodequest.app.game.KingdomRules
import com.kodequest.app.game.KingdomRules.UpgradeCheck
import com.kodequest.app.game.Levels
import com.kodequest.app.game.NpcRole
import com.kodequest.app.ui.AppController
import com.kodequest.app.ui.LocalGameAudio
import com.kodequest.app.ui.pixel.Pal
import com.kodequest.app.ui.pixel.PixelImage
import com.kodequest.app.ui.pixel.Sprite
import com.kodequest.app.ui.pixel.Sprites
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

fun buildingSprite(id: String): Sprite = when (id) {
    "house" -> Sprites.HOUSE
    "farm" -> Sprites.FARM
    "road" -> Sprites.WALL.recolor('s' to 'h', 'S' to 'B')
    "wall" -> Sprites.WALL
    "library" -> Sprites.LIBRARY
    "market" -> Sprites.MARKET
    "tower" -> Sprites.TOWER
    "academy" -> Sprites.ACADEMY
    "forge" -> Sprites.FORGE
    "castle" -> Sprites.CASTLE
    "harbor" -> Sprites.HARBOR
    else -> Sprites.HUT
}

@Composable
fun KingdomScreen(controller: AppController, onBattle: () -> Unit) {
    val p by controller.progress.collectAsState()
    val audio = LocalGameAudio.current
    val scope = rememberCoroutineScope()
    val k = p.kingdom
    val tier = KingdomRules.tierFor(p.xp)
    val event = k.activeEvent?.let { KingdomRules.eventType(it) }
    val npcs = Dialogs.availableNpcs(p)

    var now by remember { mutableLongStateOf(controller.nowMillis()) }
    LaunchedEffect(Unit) { while (true) { now = controller.nowMillis(); delay(1000) } }
    LaunchedEffect(Unit) { controller.enterKingdom() }
    DisposableEffect(event != null) {
        audio.music(MusicTrack.KINGDOM)
        onDispose { audio.music(null) }
    }
    LaunchedEffect(event?.id) { if (event != null) audio.play(if (event.isDragon) Sfx.ROAR else Sfx.HURT) }

    var talking by remember { mutableStateOf<Pair<NpcRole, List<DialogLine>>?>(null) }
    // Penasihat menyapa saat pertama kali.
    // The advisor greets you once, the very first time. After that, tap him to hear the tutorial again.
    LaunchedEffect(k.introSeen) {
        if (!k.introSeen && k.buildings.isEmpty() && talking == null) {
            delay(600)
            talking = NpcRole.ADVISOR to Dialogs.talk(NpcRole.ADVISOR, p, now)
            controller.markIntroSeen()
        }
    }
    var coinPopup by remember { mutableIntStateOf(0) }
    val popupY = remember { Animatable(0f) }
    var renaming by remember { mutableStateOf(false) }

    Box(Modifier.fillMaxSize().background(Pal.c('k'))) {
        LazyColumn(contentPadding = PaddingValues(bottom = 24.dp)) {
            item { Hud(p, tier.emoji, tier.name, onRename = { renaming = true }, onToggleSound = { controller.setAudio(!p.soundOn, p.musicOn) }, onToggleMusic = { controller.setAudio(p.soundOn, !p.musicOn) }) }
            item {
                Box(Modifier.fillMaxWidth().aspectRatio(WORLD_W / WORLD_H)) {
                    KingdomScene(
                        kingdom = k,
                        tierIndex = tier.index,
                        npcs = npcs,
                        event = event,
                        modifier = Modifier.fillMaxSize(),
                        onTapNpc = { role ->
                            audio.play(Sfx.CLICK)
                            talking = role to Dialogs.talk(role, p, now)
                        },
                        onTapEnemy = onBattle,
                    )
                    if (coinPopup > 0) {
                        Row(
                            Modifier.align(Alignment.Center).offset { IntOffset(0, popupY.value.toInt()) }.alpha(1f - (-popupY.value / 160f).coerceIn(0f, 1f)),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            PixelImage(Sprites.COIN, pixel = 4.dp)
                            Text(" +$coinPopup", style = pixelText(22.sp, Pal.c('y')))
                        }
                    }
                    Text(
                        tr("Ketuk warga untuk mengobrol", "Tap a villager to chat"),
                        style = pixelText(10.sp, Pal.c('w').copy(alpha = 0.8f)),
                        modifier = Modifier.align(Alignment.BottomStart).padding(6.dp).background(Pal.c('k').copy(alpha = 0.5f)).padding(horizontal = 4.dp),
                    )
                }
            }
            event?.let { e ->
                item {
                    Column(Modifier.padding(12.dp).fillMaxWidth().pixelPanel(Pal.c('r'), Pal.c('k'))) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            PixelImage(enemySprite(e), pixel = 3.dp)
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text(e.name.uppercase(), style = pixelText(15.sp, Pal.c('y')))
                                Text(e.intro, style = pixelText(11.sp))
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        PixelButton(tr("⚔ LAWAN! (hadiah ${e.rewardCoins}+ koin)", "⚔ FIGHT! (reward ${e.rewardCoins}+ coins)"), Modifier.fillMaxWidth(), color = Pal.c('y'), sfx = Sfx.HIT, onClick = onBattle)
                    }
                }
            }
            item {
                val pending = KingdomRules.pendingIncome(k, now)
                Row(Modifier.padding(horizontal = 12.dp, vertical = 8.dp).fillMaxWidth().pixelPanel(), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(tr("PAJAK & PANEN", "TAXES & HARVEST"), style = pixelText(11.sp, Pal.c('s')))
                        Text(tr("+${KingdomRules.incomePerHour(k)} koin/jam · maks 12 jam", "+${KingdomRules.incomePerHour(k)} coins/h · max 12h"), style = pixelText(11.sp))
                    }
                    PixelButton(
                        tr("KUMPULKAN", "COLLECT") + " $pending",
                        color = Pal.c('y'),
                        enabled = pending > 0,
                        sfx = null,
                    ) {
                        scope.launch {
                            val got = controller.collectIncome()
                            if (got > 0) {
                                audio.play(Sfx.COIN)
                                coinPopup = got
                                popupY.snapTo(0f)
                                popupY.animateTo(-160f, tween(1200))
                                coinPopup = 0
                            }
                        }
                    }
                }
            }
            item { TierProgress(p) }
            item {
                Text(tr("🔨 BANGUN & TINGKATKAN", "🔨 BUILD & UPGRADE"), style = pixelText(13.sp, Pal.c('y')), modifier = Modifier.padding(start = 14.dp, top = 12.dp, bottom = 4.dp))
            }
            items(KingdomRules.buildings, key = { it.id }) { b ->
                BuildingRow(b, p) {
                    audio.play(Sfx.BUILD)
                    controller.upgradeBuilding(b.id)
                }
            }
            item {
                Column(Modifier.padding(12.dp).fillMaxWidth().pixelPanel(Pal.c('n'))) {
                    Text(tr("CARA DAPAT KOIN", "HOW TO GET COINS"), style = pixelText(12.sp, Pal.c('y')))
                    Text(
                        tr(
                            "• Jawaban benar: +${KingdomRules.COIN_PER_CORRECT} (+Akademi)\n" +
                                "• Lulus pelajaran: +${KingdomRules.COIN_LESSON_PASS}, sempurna +${KingdomRules.COIN_PERFECT}\n" +
                                "• Buka lab / video / catatan cyber: +${KingdomRules.COIN_SMALL_ACTION}\n" +
                                "• Pajak & panen otomatis tiap jam\n" +
                                "• Kalahkan musuh: hadiah besar!",
                            "• Right answer: +${KingdomRules.COIN_PER_CORRECT} (+Academy)\n" +
                                "• Pass a lesson: +${KingdomRules.COIN_LESSON_PASS}, perfect +${KingdomRules.COIN_PERFECT}\n" +
                                "• Open a lab / video / cyber note: +${KingdomRules.COIN_SMALL_ACTION}\n" +
                                "• Taxes & harvest roll in every hour\n" +
                                "• Beat enemies: big rewards!",
                        ),
                        style = pixelText(11.sp),
                    )
                }
            }
        }

        AnimatedVisibility(
            visible = talking != null,
            modifier = Modifier.align(Alignment.BottomCenter),
            enter = slideInVertically { it } + fadeIn(),
            exit = slideOutVertically { it } + fadeOut(),
        ) {
            talking?.let { (role, lines) -> DialogBox(role, lines) { talking = null } }
        }
    }

    if (renaming) {
        var name by remember { mutableStateOf(k.displayName) }
        AlertDialog(
            onDismissRequest = { renaming = false },
            title = { Text(tr("Nama wilayahmu", "Name your land")) },
            text = { OutlinedTextField(name, { name = it.take(24) }, singleLine = true) },
            confirmButton = { TextButton(onClick = { controller.renameKingdom(name); renaming = false }) { Text(tr("Simpan", "Save")) } },
            dismissButton = { TextButton(onClick = { renaming = false }) { Text(tr("Batal", "Cancel")) } },
        )
    }
}

@Composable
private fun Hud(p: Progress, tierEmoji: String, tierName: String, onRename: () -> Unit, onToggleSound: () -> Unit, onToggleMusic: () -> Unit) {
    val k = p.kingdom
    Column(Modifier.fillMaxWidth().background(Pal.c('n')).padding(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f).clickable(onClick = onRename)) {
                Text("$tierEmoji ${k.displayName.uppercase()} ✎", style = pixelText(16.sp, Pal.c('y')))
                Text(tierName.uppercase(), style = pixelText(11.sp, Pal.c('C')))
            }
            Text(if (p.soundOn) "🔊" else "🔇", modifier = Modifier.clickable(onClick = onToggleSound).padding(6.dp), fontSize = 20.sp)
            Text("🎵", modifier = Modifier.alpha(if (p.musicOn) 1f else 0.35f).clickable(onClick = onToggleMusic).padding(6.dp), fontSize = 20.sp)
        }
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                PixelImage(Sprites.COIN, pixel = 3.dp)
                Text(" ${p.coins}", style = pixelText(15.sp, Pal.c('y')))
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                PixelImage(Sprites.PERSON.recolor('1' to 'h', '2' to 'G', '3' to 'B', '4' to 'y'), pixel = 2.dp)
                Text(" ${KingdomRules.population(k)}", style = pixelText(14.sp))
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                PixelImage(Sprites.HEART, pixel = 3.dp)
                Text(" ${KingdomRules.villageHearts(k)}", style = pixelText(14.sp, Pal.c('o')))
            }
            Text("🛡${KingdomRules.defense(k)}", style = pixelText(14.sp, Pal.c('s')))
        }
    }
}

@Composable
private fun TierProgress(p: Progress) {
    val tier = KingdomRules.tierFor(p.xp)
    val next = KingdomRules.nextTier(tier)
    val level = Levels.levelFor(p.xp)
    Column(Modifier.padding(horizontal = 12.dp, vertical = 4.dp).fillMaxWidth().pixelPanel(Pal.c('t'))) {
        Text("${tier.emoji} ${tier.name.uppercase()} · LV $level", style = pixelText(12.sp, Pal.c('y')))
        Text(tier.blurb, style = pixelText(11.sp))
        if (next != null) {
            Spacer(Modifier.height(6.dp))
            val start = Levels.xpForLevel(tier.minLevel)
            val end = Levels.xpForLevel(next.minLevel)
            val frac = ((p.xp - start).toFloat() / (end - start)).coerceIn(0f, 1f)
            PixelBar(frac, Pal.c('g'))
            Text(tr("Menuju ${next.emoji} ${next.name} di Level ${next.minLevel} · kumpulkan XP dari pelajaran!", "Next: ${next.emoji} ${next.name} at Level ${next.minLevel} · earn XP from lessons!"), style = pixelText(10.sp, Pal.c('C')))
        }
    }
}

@Composable
fun PixelBar(frac: Float, color: Color, segments: Int = 20) {
    Row(Modifier.fillMaxWidth().background(Pal.c('k')).padding(2.dp), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
        val filled = (frac * segments).toInt()
        repeat(segments) { i ->
            Box(Modifier.weight(1f).height(10.dp).background(if (i < filled) color else Pal.c('z')))
        }
    }
}

@Composable
private fun BuildingRow(b: BuildingType, p: Progress, onUpgrade: () -> Unit) {
    val lvl = p.kingdom.level(b.id)
    val check = KingdomRules.canUpgrade(p, b)
    val tier = KingdomRules.tierFor(p.xp)
    Row(
        Modifier.padding(horizontal = 12.dp, vertical = 5.dp).fillMaxWidth().woodPanel().alpha(if (check is UpgradeCheck.Locked) 0.55f else 1f),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.width(58.dp), contentAlignment = Alignment.Center) {
            val s = buildingSprite(b.id)
            PixelImage(s, pixel = if (s.width > 16) 2.dp else 3.dp)
        }
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text("${b.name.uppercase()}  LV $lvl/${KingdomRules.maxLevelAt(b, tier)}", style = pixelText(12.sp, Pal.c('y')))
            Text(b.effect, style = pixelText(10.sp, Pal.c('w')))
            when (check) {
                is UpgradeCheck.Locked -> Text(tr("🔒 Terbuka di tahap ${check.tier.name}", "🔒 Unlocks at ${check.tier.name}"), style = pixelText(10.sp, Pal.c('o')))
                UpgradeCheck.MaxedForTier -> Text(tr("Naikkan tahap wilayah untuk level lebih tinggi", "Grow your land to unlock higher levels"), style = pixelText(10.sp, Pal.c('C')))
                else -> Unit
            }
        }
        Spacer(Modifier.width(8.dp))
        when (check) {
            UpgradeCheck.Maxed -> Text(tr("MAKS", "MAX"), style = pixelText(12.sp, Pal.c('g')))
            is UpgradeCheck.Locked, UpgradeCheck.MaxedForTier -> Unit
            else -> PixelButton(
                "🪙${KingdomRules.upgradeCost(b, lvl)}\n${if (lvl == 0) tr("BANGUN", "BUILD") else "UPGRADE"}",
                color = if (check == UpgradeCheck.Ok) Pal.c('g') else Pal.c('s'),
                enabled = check == UpgradeCheck.Ok,
                sfx = null,
                onClick = onUpgrade,
            )
        }
    }
}

/** Kotak dialog RPG dengan efek mesin ketik. */
@Composable
fun DialogBox(role: NpcRole, lines: List<DialogLine>, onClose: () -> Unit) {
    val audio = LocalGameAudio.current
    var index by remember(role, lines) { mutableIntStateOf(0) }
    var shown by remember(role, lines, index) { mutableIntStateOf(0) }
    val line = lines.getOrNull(index)?.text.orEmpty()
    LaunchedEffect(role, lines, index) {
        while (shown < line.length) {
            delay(22)
            // A tap can jump `shown` to the end while we're waiting, so never step past it.
            if (shown >= line.length) break
            shown++
            if (shown % 3 == 0 && line.getOrNull(shown - 1) != ' ') audio.play(Sfx.TALK)
        }
    }
    Column(
        Modifier
            .fillMaxWidth()
            .padding(10.dp)
            .woodPanel()
            .clickable(indication = null, interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }) {
                when {
                    shown < line.length -> shown = line.length
                    index < lines.lastIndex -> index++
                    else -> onClose()
                }
            },
    ) {
        Row(verticalAlignment = Alignment.Top) {
            Box(Modifier.pixelPanel(Pal.c('c'), Pal.c('k'), 2.dp)) { PixelImage(npcSprite(role), pixel = 6.dp) }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(role.npcName.uppercase(), style = pixelText(14.sp, Pal.c('y')))
                Text(role.title, style = pixelText(10.sp, Pal.c('C')))
                Spacer(Modifier.height(6.dp))
                Text(line.take(shown), style = pixelText(13.sp), modifier = Modifier.height(96.dp))
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            Text(
                if (shown < line.length) "..." else if (index < lines.lastIndex) tr("▶ LANJUT", "▶ NEXT") + " (${index + 1}/${lines.size})" else tr("✕ TUTUP", "✕ CLOSE"),
                style = pixelText(11.sp, Pal.c('y')),
            )
        }
    }
}
