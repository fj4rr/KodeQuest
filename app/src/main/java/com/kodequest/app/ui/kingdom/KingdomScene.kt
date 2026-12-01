package com.kodequest.app.ui.kingdom

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.input.pointer.pointerInput
import com.kodequest.app.data.KingdomState
import com.kodequest.app.game.EventType
import com.kodequest.app.game.HatStyle
import com.kodequest.app.game.NpcRole
import com.kodequest.app.ui.pixel.Pal
import com.kodequest.app.ui.pixel.Sprite
import com.kodequest.app.ui.pixel.Sprites
import com.kodequest.app.ui.pixel.drawSpriteAnchored
import java.time.LocalTime
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/** Ukuran dunia dalam "piksel game". Kanvas diskalakan agar lebar = 160 px. */
const val WORLD_W = 160f
const val WORLD_H = 104f

fun npcSprite(role: NpcRole): Sprite {
    val base = when (role.hat) {
        HatStyle.CAP -> Sprites.PERSON
        HatStyle.WIDE -> Sprites.PERSON_WIDE_HAT
        HatStyle.TALL -> Sprites.PERSON_TALL_HAT
    }
    return base.recolor('1' to role.hatColor, '2' to role.shirtColor, '3' to role.pantsColor, '4' to role.accent)
}

fun enemySprite(e: EventType): Sprite = when (e.id) {
    "dragon", "ancient_dragon" -> Sprites.DRAGON
    "golem" -> Sprites.GOLEM
    "kraken" -> Sprites.KRAKEN
    "ransomware" -> Sprites.VIRUS
    "riddle" -> Sprites.PERSON_TALL_HAT.recolor('1' to 'p', '2' to 'p', '3' to 'd', '4' to 'y')
    else -> Sprites.PERSON.recolor('1' to 'k', '2' to 'z', '3' to 'k', '4' to 'r')
}

private val houseSpots = listOf(20f to 44f, 36f to 42f, 52f to 44f, 20f to 58f, 36f to 58f, 52f to 58f, 100f to 44f, 116f to 42f, 132f to 44f, 100f to 58f)
private val farmSpots = listOf(16f to 82f, 36f to 82f, 56f to 82f, 16f to 96f, 36f to 96f)
private val treeSpots = listOf(6f to 34f, 64f to 30f, 98f to 28f, 142f to 32f, 66f to 100f, 6f to 104f, 92f to 100f)

/** Posisi NPC (koordinat dunia, kaki) pada waktu t detik. */
fun npcPosition(role: NpcRole, t: Float): Offset {
    val i = role.ordinal
    val lanes = listOf(68f, 73f, 52f, 88f)
    val baseX = 24f + (i * 37f) % 110f
    val speed = 0.25f + (i % 4) * 0.08f
    val x = baseX + sin(t * speed + i) * (14f + i % 3 * 6f)
    return Offset(x.coerceIn(6f, 140f), lanes[i % lanes.size])
}

private fun npcFacingRight(role: NpcRole, t: Float): Boolean = cos(t * (0.25f + (role.ordinal % 4) * 0.08f) + role.ordinal) > 0

fun enemyPosition(t: Float): Offset = Offset(80f + sin(t * 0.5f) * 42f, 26f + sin(t * 2.2f) * 3f)

@Composable
fun KingdomScene(
    kingdom: KingdomState,
    tierIndex: Int,
    npcs: List<NpcRole>,
    event: EventType?,
    modifier: Modifier = Modifier,
    onTapNpc: (NpcRole) -> Unit,
    onTapEnemy: () -> Unit,
) {
    var time by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(Unit) {
        val start = withFrameMillis { it }
        while (true) withFrameMillis { time = (it - start) / 1000f }
    }
    // Animasi "pop" ketika bangunan baru dibangun / di-upgrade.
    var prev by remember { mutableStateOf(kingdom.buildings) }
    var popId by remember { mutableStateOf<String?>(null) }
    var popAt by remember { mutableFloatStateOf(-10f) }
    LaunchedEffect(kingdom.buildings) {
        val changed = kingdom.buildings.entries.firstOrNull { (k, v) -> v > (prev[k] ?: 0) }?.key
        if (changed != null) { popId = changed; popAt = time }
        prev = kingdom.buildings
    }
    val currentNpcs by rememberUpdatedState(npcs)
    val currentEvent by rememberUpdatedState(event)
    val hour = remember { LocalTime.now().hour }

    Canvas(
        modifier.pointerInput(Unit) {
            detectTapGestures { pos ->
                val px = size.width / WORLD_W
                val world = Offset(pos.x / px, pos.y / px)
                if (currentEvent != null && (world - enemyPosition(time)).getDistance() < 16f) { onTapEnemy(); return@detectTapGestures }
                currentNpcs.minByOrNull { (npcPosition(it, time) - Offset(0f, 6f) - world).getDistance() }
                    ?.takeIf { (npcPosition(it, time) - Offset(0f, 6f) - world).getDistance() < 10f }
                    ?.let(onTapNpc)
            }
        },
    ) {
        val px = size.width / WORLD_W
        fun w(x: Float, y: Float) = Offset(x * px, y * px)
        fun rect(color: Color, x: Float, y: Float, ww: Float, hh: Float) = drawRect(color, Offset(x * px, y * px), Size(ww * px, hh * px))
        fun squash(id: String): Float {
            if (popId != id) return 1f
            val dt = time - popAt
            return if (dt in 0f..0.7f) 1f + 0.35f * sin(dt * 18f) * (1f - dt / 0.7f) else 1f
        }

        drawSky(hour, time, px)
        // gunung
        for (i in 0 until 6) {
            val cx = 10f + i * 30f
            val hgt = 14f + (i * 7) % 10
            var yy = 30f - hgt
            var half = 1f
            while (yy < 32f) {
                rect(if (i % 2 == 0) Pal.c('S') else Pal.c('z'), cx - half, yy, half * 2, 1f)
                if (yy < 30f - hgt + 3 && hgt > 18) rect(Pal.c('w'), cx - half, yy, half * 2, 1f)
                yy += 1f; half += 1.3f
            }
        }
        // tanah
        rect(Pal.c('G'), 0f, 30f, WORLD_W, WORLD_H - 30f)
        for (i in 0 until 90) {
            val gx = (i * 37 % 157).toFloat()
            val gy = 32f + (i * 53 % 70)
            rect(Pal.c('g'), gx, gy, 1f, 1f)
        }
        // sungai berkilau
        for (y in 30 until WORLD_H.toInt()) {
            val x = 146f + sin(y * 0.25f) * 2f
            rect(Pal.c('b'), x, y.toFloat(), 14f, 1f)
            if ((y + (time * 6).toInt()) % 7 == 0) rect(Pal.c('C'), x + 3 + (y % 5), y.toFloat(), 3f, 1f)
        }
        // jalan
        val road = kingdom.level("road")
        val rw = if (road == 0) 3f else 4f + road
        val roadColor = if (road == 0) Pal.c('B').copy(alpha = 0.5f) else Pal.c('h')
        rect(roadColor, 0f, 64f - rw / 2, 146f, rw)
        rect(roadColor, 80f - rw / 2, 40f, rw, WORLD_H - 40f)
        if (road >= 3) for (x in 0 until 146 step 6) rect(Pal.c('y').copy(alpha = 0.5f), x.toFloat(), 64f, 2f, 0.6f)

        // daftar objek yang digambar urut y (kedalaman)
        data class Obj(val y: Float, val draw: DrawScope.() -> Unit)
        val objs = mutableListOf<Obj>()
        fun place(s: Sprite, x: Float, y: Float, id: String = "", alpha: Float = 1f) {
            objs += Obj(y) { drawSpriteAnchored(s, w(x, y), px, alpha, squash(id)) }
        }

        treeSpots.forEach { (x, y) -> place(Sprites.TREE, x, y) }
        if (kingdom.level("castle") > 0) place(Sprites.CASTLE, 80f, 40f, "castle")
        else {
            place(Sprites.HUT, 66f, 56f)
            val flick = if ((time * 8).toInt() % 2 == 0) 0f else 0.5f
            place(Sprites.CAMPFIRE, 92f, 58f + flick)
        }
        repeat(minOf(kingdom.level("house"), houseSpots.size)) { i -> val (x, y) = houseSpots[i]; place(Sprites.HOUSE, x, y, "house") }
        val farms = (kingdom.level("farm") + 1) / 2
        repeat(minOf(farms, farmSpots.size)) { i -> val (x, y) = farmSpots[i]; place(Sprites.FARM, x, y, "farm") }
        if (kingdom.level("library") > 0) place(Sprites.LIBRARY, 118f, 60f, "library")
        if (kingdom.level("academy") > 0) place(Sprites.ACADEMY, 136f, 60f, "academy")
        if (kingdom.level("market") > 0) place(Sprites.MARKET, 100f, 84f, "market")
        if (kingdom.level("forge") > 0) place(Sprites.FORGE, 120f, 84f, "forge")
        if (kingdom.level("tower") > 0) { place(Sprites.TOWER, 8f, 72f, "tower"); if (kingdom.level("tower") >= 2) place(Sprites.TOWER, 138f, 72f, "tower") }
        if (kingdom.level("harbor") > 0) place(Sprites.HARBOR, 152f + sin(time) * 1f, 98f, "harbor")

        // warga berjalan
        currentNpcs.forEach { role ->
            val pos = npcPosition(role, time)
            val bob = if ((time * 6 + role.ordinal).toInt() % 2 == 0) 0f else -0.6f
            val s = npcSprite(role).let { if (npcFacingRight(role, time)) it else it.flipped() }
            objs += Obj(pos.y) { drawSpriteAnchored(s, w(pos.x, pos.y + bob), px) }
        }

        objs.sortedBy { it.y }.forEach { it.draw(this) }

        // tembok depan
        if (kingdom.level("wall") > 0) {
            val wallTop = WORLD_H - 7f
            var x = 0f
            while (x < 146f) { drawSpriteAnchored(Sprites.WALL, w(x + 4f, WORLD_H), px); x += 8f }
            if (kingdom.level("wall") >= 4) for (gx in listOf(0f, 72f, 138f)) rect(Pal.c('S'), gx, wallTop - 3f, 8f, 3f)
        }

        // musuh
        event?.let { e ->
            val pos = enemyPosition(time)
            val s = enemySprite(e).let { if (cos(time * 0.5f) > 0) it.flipped() else it }
            drawRect(Pal.c('r').copy(alpha = 0.10f + 0.08f * abs(sin(time * 3f))))
            drawSpriteAnchored(s, w(pos.x, pos.y + 14f), px * if (e.id == "ancient_dragon") 1.3f else 1f)
            if (e.id == "dragon" || e.id == "ancient_dragon") {
                // api di ladang
                farmSpots.take(3).forEachIndexed { i, (fx, fy) ->
                    val fl = ((time * 10).toInt() + i) % 3
                    rect(Pal.c('o'), fx - 2f, fy - 6f - fl, 2f, 3f + fl)
                    rect(Pal.c('y'), fx - 1.5f, fy - 4f - fl, 1f, 2f)
                }
            }
        }

        // malam: gelapkan dan nyalakan jendela
        if (hour !in 6..18) drawRect(Pal.c('n').copy(alpha = 0.28f))
        // lampu jalan muncul sejak Kota Kecil
        if (tierIndex >= 2) {
            for (lx in listOf(12f, 36f, 60f, 100f, 124f)) {
                rect(Pal.c('z'), lx, 55f, 1f, 6f)
                rect(if (hour !in 6..18) Pal.c('y') else Pal.c('s'), lx - 1f, 54f, 3f, 2f)
                if (hour !in 6..18) drawCircle(Pal.c('y').copy(alpha = 0.18f), 6f * px, w(lx + 0.5f, 55f))
            }
        }
    }
}

private fun DrawScope.drawSky(hour: Int, t: Float, px: Float) {
    val bands = when (hour) {
        in 6..15 -> listOf('c', 'c', 'C', 'C', 'w')
        in 16..18 -> listOf('d', 'r', 'o', 'o', 'y')
        else -> listOf('k', 'k', 'n', 'n', 'z')
    }
    val bandH = 30f / bands.size
    bands.forEachIndexed { i, ch -> drawRect(Pal.c(ch), Offset(0f, i * bandH * px), Size(size.width, bandH * px + 1)) }
    val night = hour !in 6..18
    if (night) {
        for (i in 0 until 24) {
            val sx = (i * 47 % 160).toFloat(); val sy = (i * 13 % 22).toFloat()
            if ((t * 2 + i).toInt() % 5 != 0) drawRect(Pal.c('w'), Offset(sx * px, sy * px), Size(px, px))
        }
        drawCircleBlock(Offset(130f, 8f), 4, if (night) Pal.c('w') else Pal.c('y'), px)
    } else {
        drawCircleBlock(Offset(28f, 8f), 5, Pal.c('y'), px)
    }
    // awan
    for (i in 0 until 3) {
        val cx = ((t * (2f + i) + i * 60f) % 190f) - 15f
        val cy = 6f + i * 6f
        drawRect(Pal.c('w'), Offset((cx) * px, cy * px), Size(14f * px, 3f * px))
        drawRect(Pal.c('w'), Offset((cx + 3) * px, (cy - 2) * px), Size(7f * px, 2f * px))
    }
}

private fun DrawScope.drawCircleBlock(center: Offset, r: Int, color: Color, px: Float) {
    for (dy in -r..r) {
        val half = kotlin.math.sqrt((r * r - dy * dy).toFloat())
        drawRect(color, Offset((center.x - half) * px, (center.y + dy) * px), Size(half * 2 * px, px))
    }
}
