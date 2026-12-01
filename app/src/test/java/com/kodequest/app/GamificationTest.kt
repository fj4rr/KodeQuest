package com.kodequest.app

import com.kodequest.app.data.Progress
import com.kodequest.app.data.content.Catalog
import com.kodequest.app.game.Levels
import com.kodequest.app.game.Rewards
import com.kodequest.app.game.Streaks
import com.kodequest.app.game.XpRules
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GamificationTest {
    @Test fun levelCurve() {
        assertEquals(1, Levels.levelFor(0))
        assertEquals(1, Levels.levelFor(99))
        assertEquals(2, Levels.levelFor(100))
        assertEquals(3, Levels.levelFor(300))
        assertEquals(0f, Levels.progressInLevel(100), 0.001f)
        assertEquals("Newbie", Levels.rank(1))
    }

    @Test fun streakContinuesAndBreaks() {
        var p = Streaks.touch(Progress(), 100)
        assertEquals(1, p.streak)
        p = Streaks.touch(p, 100)
        assertEquals(1, p.streak)
        p = Streaks.touch(p, 101)
        assertEquals(2, p.streak)
        assertEquals(2, Streaks.displayStreak(p, 102))
        assertEquals(0, Streaks.displayStreak(p, 103))
        p = Streaks.touch(p, 105)
        assertEquals(1, p.streak)
        assertEquals(2, p.longestStreak)
    }

    @Test fun stars() {
        assertEquals(3, XpRules.stars(5, 5))
        assertEquals(2, XpRules.stars(4, 5))
        assertEquals(1, XpRules.stars(3, 5))
        assertEquals(0, XpRules.stars(2, 5))
    }

    @Test fun finishingLessonAwardsXpBadgesAndUnlocks() {
        val tracks = Catalog.tracks
        val first = tracks.first().lessons.first()
        val total = first.challenges.size
        val (p, r) = Rewards.finishLesson(Progress(), tracks, first.id, total, total, rawXp = 50, today = 10)
        assertTrue(r.passed && r.firstClear)
        assertEquals(50 + XpRules.LESSON_COMPLETE + XpRules.PERFECT_BONUS, r.earnedXp)
        assertEquals(r.earnedXp, p.xp)
        assertTrue("first_blood" in p.badges && "perfect" in p.badges)
        assertEquals(3, p.completed[first.id])
        assertEquals(1, p.streak)
        assertTrue(Catalog.isUnlocked(tracks.first(), tracks.first().lessons[1].id, p.completed.keys))

        // Mengulang hanya memberi sebagian XP
        val (_, replay) = Rewards.finishLesson(p, tracks, first.id, total, total, rawXp = 50, today = 10)
        assertFalse(replay.firstClear)
        assertTrue(replay.earnedXp < r.earnedXp)
    }

    @Test fun failingDoesNotComplete() {
        val tracks = Catalog.tracks
        val first = tracks.first().lessons.first()
        val (p, r) = Rewards.finishLesson(Progress(), tracks, first.id, 0, first.challenges.size, rawXp = 0, today = 1)
        assertFalse(r.passed)
        assertFalse(first.id in p.completed)
    }

    @Test fun progressJsonRoundTrip() {
        val p = Progress(xp = 123, completed = mapOf("c-hello" to 2), badges = setOf("perfect"), dailyXp = mapOf(5L to 10))
        assertEquals(p, Progress.fromJson(p.toJson()))
        assertEquals(Progress(), Progress.fromJson("rusak{"))
    }
}
