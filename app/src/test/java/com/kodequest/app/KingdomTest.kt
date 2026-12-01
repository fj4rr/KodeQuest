package com.kodequest.app

import com.kodequest.app.audio.Chiptune
import com.kodequest.app.audio.MusicTrack
import com.kodequest.app.audio.Sfx
import com.kodequest.app.data.ActiveEvent
import com.kodequest.app.data.Challenge
import com.kodequest.app.data.KingdomState
import com.kodequest.app.data.Progress
import com.kodequest.app.data.content.Catalog
import com.kodequest.app.game.Dialogs
import com.kodequest.app.game.KingdomRules
import com.kodequest.app.game.KingdomRules.UpgradeCheck
import com.kodequest.app.game.Levels
import com.kodequest.app.game.NpcRole
import com.kodequest.app.game.Rewards
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class KingdomTest {
    private val tracks = Catalog.tracks

    @Test fun tierFollowsLevel() {
        assertEquals("Desa Kecil", KingdomRules.tierFor(0).name)
        assertEquals("Desa", KingdomRules.tierFor(Levels.xpForLevel(3)).name)
        assertEquals("Kerajaan", KingdomRules.tierFor(Levels.xpForLevel(12)).name)
        assertEquals("Kekaisaran", KingdomRules.tierFor(Levels.xpForLevel(30)).name)
    }

    @Test fun lessonsGiveCoins() {
        val first = tracks.first().lessons.first()
        val n = first.challenges.size
        val (p, r) = Rewards.finishLesson(Progress(), tracks, first.id, n, n, 50, 1)
        assertTrue(r.coinsEarned > 0)
        assertEquals(r.coinsEarned, p.coins)
        val (_, replay) = Rewards.finishLesson(p, tracks, first.id, n, n, 50, 1)
        assertTrue(replay.coinsEarned < r.coinsEarned)
    }

    @Test fun buildingCostsCoinsAndRespectsTier() {
        var p = Progress(coins = 1000)
        val house = KingdomRules.building("house")
        assertEquals(UpgradeCheck.Ok, KingdomRules.canUpgrade(p, house))
        p = KingdomRules.upgrade(p, "house")
        assertEquals(1, p.kingdom.level("house"))
        assertEquals(1000 - 30, p.coins)
        // tier 0 hanya boleh sampai level 2
        p = KingdomRules.upgrade(KingdomRules.upgrade(p, "house"), "house")
        assertEquals(2, p.kingdom.level("house"))
        assertEquals(UpgradeCheck.MaxedForTier, KingdomRules.canUpgrade(p, house))
        assertTrue(KingdomRules.canUpgrade(p, KingdomRules.building("castle")) is UpgradeCheck.Locked)
        assertTrue(KingdomRules.canUpgrade(Progress(coins = 0), house) is UpgradeCheck.NotEnoughCoins)
    }

    @Test fun incomeAccumulatesAndCaps() {
        val k = KingdomState(buildings = mapOf("farm" to 2), lastCollectAt = 0)
        val perHour = KingdomRules.incomePerHour(k)
        assertEquals(perHour, KingdomRules.pendingIncome(k, 3_600_000))
        assertEquals((perHour * 12.0).toInt(), KingdomRules.pendingIncome(k, 100 * 3_600_000L))
        val (p, got) = KingdomRules.collect(Progress(kingdom = k), 7_200_000)
        assertEquals(perHour * 2, got)
        assertEquals(7_200_000, p.kingdom.lastCollectAt)
        assertEquals(0, KingdomRules.pendingIncome(p.kingdom, 7_200_000))
    }

    @Test fun eventsSpawnOncePerDayAndBossOnTierUp() {
        val done = Progress(completed = mapOf(tracks.first().lessons.first().id to 3))
        val p1 = KingdomRules.maybeSpawnEvent(done, 10, Random(1))
        assertNotNull(p1.kingdom.activeEvent)
        // sudah ada event aktif → tidak berubah
        assertEquals(p1, KingdomRules.maybeSpawnEvent(p1, 10, Random(2)))
        // setelah dikalahkan, hari yang sama tidak muncul lagi
        val (afterWin, outcome) = KingdomRules.resolveBattle(p1, true, 10)
        assertTrue(outcome.won && outcome.coinsDelta > 0)
        assertNull(KingdomRules.maybeSpawnEvent(afterWin, 10, Random(3)).kingdom.activeEvent)
        assertNotNull(KingdomRules.maybeSpawnEvent(afterWin, 11, Random(3)).kingdom.activeEvent)
        // naik ke tier Desa → boss naga kuno
        val leveled = afterWin.copy(xp = Levels.xpForLevel(3))
        val boss = KingdomRules.maybeSpawnEvent(leveled, 10, Random(4)).kingdom.activeEvent
        assertTrue(boss!!.isBoss)
    }

    @Test fun losingCostsCoinsReducedByDefense() {
        val ev = ActiveEvent("dragon", 1)
        val weak = Progress(coins = 1000, kingdom = KingdomState(activeEvent = ev))
        val strong = Progress(coins = 1000, kingdom = KingdomState(activeEvent = ev, buildings = mapOf("wall" to 4, "tower" to 3)))
        val (_, lw) = KingdomRules.resolveBattle(weak, false, 1)
        val (_, ls) = KingdomRules.resolveBattle(strong, false, 1)
        assertFalse(lw.won)
        assertTrue(lw.coinsDelta < ls.coinsDelta)
        assertTrue(KingdomRules.villageHearts(strong.kingdom) > KingdomRules.villageHearts(weak.kingdom))
    }

    @Test fun battleQuestionsExcludeArrangeAndAreEnough() {
        val qs = KingdomRules.battleQuestions(Progress(), tracks, 42, 10)
        assertEquals(10, qs.size)
        assertTrue(qs.none { it is Challenge.Arrange })
        assertEquals(qs, KingdomRules.battleQuestions(Progress(), tracks, 42, 10))
    }

    @Test fun everyNpcHasDialog() {
        val rich = Progress(xp = Levels.xpForLevel(16), coins = 500, kingdom = KingdomState(buildings = KingdomRules.buildings.associate { it.id to 1 }, lastCollectAt = 0, activeEvent = ActiveEvent("dragon", 3)))
        NpcRole.entries.forEach { r ->
            val lines = Dialogs.talk(r, rich, 3_600_000)
            assertTrue("$r", lines.isNotEmpty() && lines.all { it.text.isNotBlank() })
        }
        assertEquals(NpcRole.entries.toSet(), Dialogs.availableNpcs(rich).toSet())
        assertTrue(Dialogs.talk(NpcRole.ADVISOR, Progress(), 0).size >= 3)   // tutorial
    }

    @Test fun audioSynthesisProducesSound() {
        Sfx.entries.forEach { s ->
            val pcm = Chiptune.sfx(s)
            assertTrue("$s kosong", pcm.size > 100 && pcm.any { it.toInt() != 0 })
        }
        MusicTrack.entries.forEach { m ->
            val pcm = Chiptune.music(m)
            assertTrue(pcm.size > Chiptune.RATE * 5)
        }
    }
}
